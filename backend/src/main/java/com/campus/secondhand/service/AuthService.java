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

/**
 * 【文件职责】认证业务：验证码、注册、BCrypt 密码、JWT 签发
 * 【所在层】业务层（Service）
 * 【学习提示】重点看类上的注解、构造器注入，以及方法内部的 // 注释。
 */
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

    /**
     * 生成图片验证码：key 返回给前端，code 存在服务端内存 Map 里，5分钟过期。
     * 前后端分离没有 Session，所以用 key + code 的方式校验。
     */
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

    /** 顺手清理过期验证码，避免 Map 越来越大。 */
    private void cleanExpired() {
        long now = System.currentTimeMillis();
        captchaStore.entrySet().removeIf(e -> e.getValue().expireAt() < now);
    }

    /**
     * 校验验证码：先 remove，保证一个验证码只能用一次；再判断是否过期、是否匹配。
     */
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

    /**
     * 普通用户注册：验证码 → 账号唯一 → 密码 BCrypt → 状态0待审核 → 建钱包。
     * 注意：注册成功后不能直接登录，必须管理员审核通过（status=1）。
     */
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

    /**
     * 商家入驻：在普通用户信息之外，多存店铺名、营业执照、身份证，
     * 同时写一条 merchant_apply 申请记录，管理员审核申请后商家才能用。
     */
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

    /** 账号唯一校验：数据库 username 有唯一索引，这里提前查一次给友好提示。 */
    private void checkUsername(String username) {
        Long count = userMapper.selectCount(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, username));
        if (count > 0) {
            throw new BusinessException("该账号已被注册");
        }
    }

    /** 新用户注册时同时建钱包，余额初始为 0。 */
    private void createWallet(Long userId) {
        Wallet wallet = new Wallet();
        wallet.setUserId(userId);
        wallet.setBalance(BigDecimal.ZERO);
        walletMapper.insert(wallet);
    }

    /**
     * 登录：BCrypt 比对密码 → 检查账号状态 → 签发 JWT。
     * 状态：0 待审核、1 正常、2 驳回、3 封禁；只有 1 能登录。
     */
    public LoginVO login(LoginDTO dto) {
        User user = userMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, dto.getUsername()));
        if (user == null || !BCrypt.checkpw(dto.getPassword(), user.getPassword())) {
            throw new BusinessException("账号或密码错误");
        }
        // 0 待审核：提示等待管理员
        if (user.getStatus() == 0) {
            throw new BusinessException("账号正在审核中，请等待管理员审核");
        }
        // 2 审核驳回：把驳回原因带给前端
        if (user.getStatus() == 2) {
            throw new BusinessException("账号审核未通过：" + (user.getRejectReason() == null ? "请联系管理员" : user.getRejectReason()));
        }
        // 3 封禁：不允许登录
        if (user.getStatus() == 3) {
            throw new BusinessException("账号已被封禁，请联系管理员");
        }
        // 签发 JWT：payload 里放 userId、username、role、过期时间
        String token = jwtUtil.createToken(user.getId(), user.getUsername(), user.getRole());
        user.setPassword(null);
        return new LoginVO(token, user);
    }

    /** 取当前登录用户：userId 来自拦截器放进 UserContext 的登录信息。 */
    public User me() {
        User user = userMapper.selectById(UserContext.userId());
        if (user == null) {
            throw new BusinessException(401, "登录已失效");
        }
        return user;
    }

    /** 按 id 查用户，供其他 Service 复用。 */
    public User findById(Long id) {
        return userMapper.selectById(id);
    }
}
