package com.campus.secondhand.service;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.secondhand.common.BusinessException;
import com.campus.secondhand.dto.PasswordDTO;
import com.campus.secondhand.dto.ProfileDTO;
import com.campus.secondhand.entity.MerchantApply;
import com.campus.secondhand.entity.Product;
import com.campus.secondhand.entity.User;
import com.campus.secondhand.mapper.MerchantApplyMapper;
import com.campus.secondhand.mapper.ProductMapper;
import com.campus.secondhand.mapper.UserMapper;
import com.campus.secondhand.security.UserContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import cn.hutool.crypto.digest.BCrypt;

import java.time.LocalDateTime;

/**
 * 【文件职责】用户业务：资料、密码、审核、等级、充值、封禁、关店
 * 【所在层】业务层（Service）
 * 【学习提示】重点看类上的注解、构造器注入，以及方法内部的 // 注释。
 */
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserMapper userMapper;
    private final MerchantApplyMapper merchantApplyMapper;
    private final ProductMapper productMapper;
    private final WalletService walletService;

    public User profile(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        return user;
    }

    public User updateProfile(ProfileDTO dto) {
        User user = profile(UserContext.userId());
        BeanUtil.copyProperties(dto, user, "id", "username", "password", "role", "status");
        userMapper.updateById(user);
        return user;
    }

    public void changePassword(PasswordDTO dto) {
        User user = profile(UserContext.userId());
        if (!BCrypt.checkpw(dto.getOldPassword(), user.getPassword())) {
            throw new BusinessException("原密码不正确");
        }
        user.setPassword(BCrypt.hashpw(dto.getNewPassword()));
        userMapper.updateById(user);
    }

    public IPage<User> page(String keyword, String role, Integer status, long page, long size) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        if (StrUtil.isNotBlank(keyword)) {
            wrapper.and(w -> w.like(User::getUsername, keyword)
                    .or().like(User::getRealName, keyword)
                    .or().like(User::getPhone, keyword));
        }
        wrapper.eq(StrUtil.isNotBlank(role), User::getRole, role);
        wrapper.eq(status != null, User::getStatus, status);
        wrapper.orderByDesc(User::getCreateTime);
        return userMapper.selectPage(new Page<>(page, size), wrapper);
    }

    @Transactional
    public void audit(Long userId, boolean pass, String remark) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        user.setStatus(pass ? 1 : 2);
        user.setRejectReason(pass ? null : remark);
        userMapper.updateById(user);

        if ("MERCHANT".equals(user.getRole())) {
            MerchantApply apply = merchantApplyMapper.selectOne(new LambdaQueryWrapper<MerchantApply>()
                    .eq(MerchantApply::getUserId, userId)
                    .orderByDesc(MerchantApply::getCreateTime)
                    .last("LIMIT 1"));
            if (apply != null) {
                apply.setStatus(pass ? 1 : 2);
                apply.setAuditRemark(remark);
                apply.setAuditTime(LocalDateTime.now());
                merchantApplyMapper.updateById(apply);
            }
        }
    }

    public void delete(Long userId) {
        userMapper.deleteById(userId);
    }

    public void setLevel(Long userId, Integer level) {
        if (level == null || level < 1 || level > 5) {
            throw new BusinessException("商家等级必须为 1-5");
        }
        User user = userMapper.selectById(userId);
        if (user == null || !"MERCHANT".equals(user.getRole())) {
            throw new BusinessException("该用户不是商家");
        }
        user.setMerchantLevel(level);
        userMapper.updateById(user);
    }

    public void recharge(Long userId, java.math.BigDecimal amount) {
        walletService.add(userId, amount, "RECHARGE", null, "管理员充值");
    }

    public void ban(Long userId, Integer days, String reason) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        user.setBanUntil(LocalDateTime.now().plusDays(days == null ? 3 : days));
        userMapper.updateById(user);
    }

    @Transactional
    public void closeShop(Long merchantId) {
        User user = userMapper.selectById(merchantId);
        if (user == null || !"MERCHANT".equals(user.getRole())) {
            throw new BusinessException("该用户不是商家");
        }
        user.setShopStatus(1);
        userMapper.updateById(user);
        productMapper.update(null, new LambdaUpdateWrapper<Product>()
                .eq(Product::getMerchantId, merchantId)
                .in(Product::getStatus, 1, 2)
                .set(Product::getStatus, 4));
    }
}
