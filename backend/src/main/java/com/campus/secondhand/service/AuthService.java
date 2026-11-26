package com.campus.secondhand.service;

import cn.hutool.captcha.CaptchaUtil;
import cn.hutool.captcha.LineCaptcha;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.crypto.digest.BCrypt;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campus.secondhand.common.BusinessException;
import com.campus.secondhand.dto.LoginDTO;
import com.campus.secondhand.dto.MerchantRegisterDTO;
import com.campus.secondhand.dto.RegisterDTO;
import com.campus.secondhand.entity.MerchantApply;
import com.campus.secondhand.entity.User;
import com.campus.secondhand.entity.Wallet;
import com.campus.secondhand.mapper.MerchantApplyMapper;
import com.campus.secondhand.mapper.UserMapper;
import com.campus.secondhand.mapper.WalletMapper;
import com.campus.secondhand.security.JwtUtil;
import com.campus.secondhand.security.UserContext;
import com.campus.secondhand.vo.LoginVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserMapper userMapper;
    private final MerchantApplyMapper merchantApplyMapper;
    private final WalletMapper walletMapper;
    private final JwtUtil jwtUtil;

    /** 验证码存在服务端内存中，key 返回给前端，有效期 5 分钟 */
    private final Map<String, CaptchaItem> captchaStore = new ConcurrentHashMap<>();

    private record CaptchaItem(String code, long expireAt) {
    }

    public Map<String, Object> captcha() {
        LineCaptcha captcha = CaptchaUtil.createLineCaptcha(130, 48, 4, 30);
        String key = IdUtil.fastSimpleUUID();
        captchaStore.put(key, new CaptchaItem(captcha.getCode(), System.currentTimeMillis() + 5 * 60 * 1000L));
        cleanExpired();
        Map<String, Object> result = new HashMap<>();
        result.put("key", key);
        result.put("image", captcha.getImageBase64Data());
        return result;
    }

    private void cleanExpired() {
        long now = System.currentTimeMillis();
        captchaStore.entrySet().removeIf(e -> e.getValue().expireAt() < now);
    }

    private void checkCaptcha(String key, String code) {
        CaptchaItem item = captchaStore.remove(key);
        if (item == null) {
            throw new BusinessException("验证码已失效，请刷新");
        }
        if (item.expireAt() < System.currentTimeMillis()) {
            throw new BusinessException("验证码已过期，请刷新");
        }
        if (!item.code().equalsIgnoreCase(code)) {
            throw new BusinessException("验证码错误");
        }
    }

    @Transactional
    public void register(RegisterDTO dto) {
        checkCaptcha(dto.getCaptchaKey(), dto.getCaptchaCode());
        checkUsername(dto.getUsername());
        User user = new User();
        BeanUtil.copyProperties(dto, user);
        user.setPassword(BCrypt.hashpw(dto.getPassword()));
        user.setRole("USER");
        user.setStatus(0);
        user.setPoints(0);
        user.setMerchantLevel(1);
        user.setSatisfaction(new BigDecimal("100.00"));
        user.setBuyerRate(new BigDecimal("100.00"));
        user.setTotalSales(BigDecimal.ZERO);
        user.setShopStatus(0);
        userMapper.insert(user);
        createWallet(user.getId());
    }

    @Transactional
    public void registerMerchant(MerchantRegisterDTO dto) {
        checkCaptcha(dto.getCaptchaKey(), dto.getCaptchaCode());
        checkUsername(dto.getUsername());
        User user = new User();
        BeanUtil.copyProperties(dto, user);
        user.setPassword(BCrypt.hashpw(dto.getPassword()));
        user.setRole("MERCHANT");
        user.setStatus(0);
        user.setPoints(0);
        user.setMerchantLevel(1);
        user.setSatisfaction(new BigDecimal("100.00"));
        user.setBuyerRate(new BigDecimal("100.00"));
        user.setTotalSales(BigDecimal.ZERO);
        user.setShopStatus(0);
        userMapper.insert(user);

        MerchantApply apply = new MerchantApply();
        apply.setUserId(user.getId());
        apply.setShopName(dto.getShopName());
        apply.setBusinessLicense(dto.getBusinessLicense());
        apply.setIdCard(dto.getIdCard());
        apply.setStatus(0);
        merchantApplyMapper.insert(apply);
        createWallet(user.getId());
    }

    private void checkUsername(String username) {
        Long count = userMapper.selectCount(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, username));
        if (count > 0) {
            throw new BusinessException("该账号已被注册");
        }
    }

    private void createWallet(Long userId) {
        Wallet wallet = new Wallet();
        wallet.setUserId(userId);
        wallet.setBalance(BigDecimal.ZERO);
        walletMapper.insert(wallet);
    }

    public LoginVO login(LoginDTO dto) {
        User user = userMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, dto.getUsername()));
        if (user == null || !BCrypt.checkpw(dto.getPassword(), user.getPassword())) {
            throw new BusinessException("账号或密码错误");
        }
        if (user.getStatus() == 0) {
            throw new BusinessException("账号正在审核中，请等待管理员审核");
        }
        if (user.getStatus() == 2) {
            throw new BusinessException("账号审核未通过：" + (user.getRejectReason() == null ? "请联系管理员" : user.getRejectReason()));
        }
        if (user.getStatus() == 3) {
            throw new BusinessException("账号已被封禁，请联系管理员");
        }
        String token = jwtUtil.createToken(user.getId(), user.getUsername(), user.getRole());
        user.setPassword(null);
        return new LoginVO(token, user);
    }

    public User me() {
        User user = userMapper.selectById(UserContext.userId());
        if (user == null) {
            throw new BusinessException(401, "登录已失效");
        }
        return user;
    }

    public User findById(Long id) {
        return userMapper.selectById(id);
    }
}
