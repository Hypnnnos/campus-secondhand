package com.campus.secondhand.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.secondhand.common.BusinessException;
import com.campus.secondhand.entity.PointsLog;
import com.campus.secondhand.entity.User;
import com.campus.secondhand.entity.Wallet;
import com.campus.secondhand.entity.WalletLog;
import com.campus.secondhand.mapper.PointsLogMapper;
import com.campus.secondhand.mapper.UserMapper;
import com.campus.secondhand.mapper.WalletLogMapper;
import com.campus.secondhand.mapper.WalletMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 【文件职责】钱包与积分业务：余额/积分变更、流水记录、原子扣款
 * 【所在层】业务层（Service）
 * 【学习提示】重点看类上的注解、构造器注入，以及方法内部的 // 注释。
 */
@Service
@RequiredArgsConstructor
public class WalletService {

    private final WalletMapper walletMapper;
    private final WalletLogMapper walletLogMapper;
    private final PointsLogMapper pointsLogMapper;
    private final UserMapper userMapper;

    /**
     * 查钱包；没有就新建一个余额为0的钱包。
     * 注册时已经建过，这里兜底，防止历史数据缺失。
     */
    public Wallet getOrCreate(Long userId) {
        Wallet wallet = walletMapper.selectOne(new LambdaQueryWrapper<Wallet>()
                .eq(Wallet::getUserId, userId));
        if (wallet == null) {
            wallet = new Wallet();
            wallet.setUserId(userId);
            wallet.setBalance(BigDecimal.ZERO);
            walletMapper.insert(wallet);
        }
        return wallet;
    }

    /**
     * 加钱：充值、退款、商家结算都走这里。
     * 加完立刻查一次余额，写进流水，保证流水里的 balance_after 是准确的。
     */
    @Transactional
    public void add(Long userId, BigDecimal amount, String type, Long orderId, String remark) {
        getOrCreate(userId);
        walletMapper.addBalance(userId, amount);
        saveLog(userId, type, amount, orderId, remark);
    }

    /**
     * 扣钱：条件更新 UPDATE wallet SET balance=balance-? WHERE user_id=? AND balance>=?
     * 影响0行说明余额不足，抛业务异常让上层事务回滚。
     */
    @Transactional
    public void deduct(Long userId, BigDecimal amount, String type, Long orderId, String remark) {
        getOrCreate(userId);
        // 条件更新返回0行 = 余额不足
        if (walletMapper.deductBalance(userId, amount) == 0) {
            throw new BusinessException("钱包余额不足，请先充值");
        }
        saveLog(userId, type, amount.negate(), orderId, remark);
    }

    /** 强制扣减（允许出现负数，用于退货时向商家追回已结算货款） */
    /**
     * 强制扣款：允许扣成负数，专门用于退货时向商家追回已结算货款。
     * 商家可能已经把结算款提走，所以不能用普通 deduct。
     */
    @Transactional
    public void forceDeduct(Long userId, BigDecimal amount, String type, Long orderId, String remark) {
        getOrCreate(userId);
        walletMapper.addBalance(userId, amount.negate());
        saveLog(userId, type, amount.negate(), orderId, remark);
    }

    /** 写钱包流水：type、金额、变动后余额、关联订单、备注。 */
    private void saveLog(Long userId, String type, BigDecimal amount, Long orderId, String remark) {
        Wallet wallet = getOrCreate(userId);
        WalletLog log = new WalletLog();
        log.setUserId(userId);
        log.setType(type);
        log.setAmount(amount);
        log.setBalanceAfter(wallet.getBalance());
        log.setOrderId(orderId);
        log.setRemark(remark);
        log.setCreateTime(LocalDateTime.now());
        walletLogMapper.insert(log);
    }

    /**
     * 加/扣积分：delta 正数获得、负数扣减；扣到负数时 addPoints 返回0行，抛“积分不足”。
     */
    @Transactional
    public void addPoints(Long userId, int delta, String type, Long orderId, String remark) {
        if (delta == 0) {
            return;
        }
        int rows = userMapper.addPoints(userId, delta);
        if (rows == 0) {
            throw new BusinessException("积分不足");
        }
        User user = userMapper.selectById(userId);
        PointsLog log = new PointsLog();
        log.setUserId(userId);
        log.setType(type);
        log.setPoints(delta);
        log.setBalanceAfter(user.getPoints());
        log.setOrderId(orderId);
        log.setRemark(remark);
        log.setCreateTime(LocalDateTime.now());
        pointsLogMapper.insert(log);
    }

    /** 扣积分失败时不抛异常（用于退货追回赠送积分） */
    /**
     * 安静的积分变更：失败不抛异常。
     * 退货时“扣回赠送积分”可能不够扣，不能因此让整个退货失败。
     */
    @Transactional
    public void addPointsQuiet(Long userId, int delta, String type, Long orderId, String remark) {
        if (delta == 0) {
            return;
        }
        if (userMapper.addPoints(userId, delta) == 0) {
            return;
        }
        User user = userMapper.selectById(userId);
        PointsLog log = new PointsLog();
        log.setUserId(userId);
        log.setType(type);
        log.setPoints(delta);
        log.setBalanceAfter(user.getPoints());
        log.setOrderId(orderId);
        log.setRemark(remark);
        log.setCreateTime(LocalDateTime.now());
        pointsLogMapper.insert(log);
    }

    /** 钱包流水分页：按时间倒序，前端“钱包流水”页用。 */
    public IPage<WalletLog> walletLogs(Long userId, long page, long size) {
        return walletLogMapper.selectPage(new Page<>(page, size),
                new LambdaQueryWrapper<WalletLog>()
                        .eq(WalletLog::getUserId, userId)
                        .orderByDesc(WalletLog::getCreateTime));
    }

    /** 积分流水分页：前端“积分流水”页用。 */
    public IPage<PointsLog> pointsLogs(Long userId, long page, long size) {
        return pointsLogMapper.selectPage(new Page<>(page, size),
                new LambdaQueryWrapper<PointsLog>()
                        .eq(PointsLog::getUserId, userId)
                        .orderByDesc(PointsLog::getCreateTime));
    }
}
