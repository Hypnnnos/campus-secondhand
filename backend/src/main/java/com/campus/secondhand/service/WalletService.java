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

@Service
@RequiredArgsConstructor
public class WalletService {

    private final WalletMapper walletMapper;
    private final WalletLogMapper walletLogMapper;
    private final PointsLogMapper pointsLogMapper;
    private final UserMapper userMapper;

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

    @Transactional
    public void add(Long userId, BigDecimal amount, String type, Long orderId, String remark) {
        getOrCreate(userId);
        walletMapper.addBalance(userId, amount);
        saveLog(userId, type, amount, orderId, remark);
    }

    @Transactional
    public void deduct(Long userId, BigDecimal amount, String type, Long orderId, String remark) {
        getOrCreate(userId);
        if (walletMapper.deductBalance(userId, amount) == 0) {
            throw new BusinessException("钱包余额不足，请先充值");
        }
        saveLog(userId, type, amount.negate(), orderId, remark);
    }

    /** 强制扣减（允许出现负数，用于退货时向商家追回已结算货款） */
    @Transactional
    public void forceDeduct(Long userId, BigDecimal amount, String type, Long orderId, String remark) {
        getOrCreate(userId);
        walletMapper.addBalance(userId, amount.negate());
        saveLog(userId, type, amount.negate(), orderId, remark);
    }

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

    public IPage<WalletLog> walletLogs(Long userId, long page, long size) {
        return walletLogMapper.selectPage(new Page<>(page, size),
                new LambdaQueryWrapper<WalletLog>()
                        .eq(WalletLog::getUserId, userId)
                        .orderByDesc(WalletLog::getCreateTime));
    }

    public IPage<PointsLog> pointsLogs(Long userId, long page, long size) {
        return pointsLogMapper.selectPage(new Page<>(page, size),
                new LambdaQueryWrapper<PointsLog>()
                        .eq(PointsLog::getUserId, userId)
                        .orderByDesc(PointsLog::getCreateTime));
    }
}
