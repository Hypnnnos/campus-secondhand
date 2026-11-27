package com.campus.secondhand.security;

import cn.hutool.jwt.JWT;
import cn.hutool.jwt.JWTUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * 【文件职责】JWT 工具：签发 token、验签、解析 userId/role
 * 【所在层】安全组件（Security）
 * 【学习提示】重点看类上的注解、构造器注入，以及方法内部的 // 注释。
 */
@Component
public class JwtUtil {

    @Value("${app.jwt.secret}")
    private String secret;

    @Value("${app.jwt.expire-hours}")
    private long expireHours;

    private byte[] key() {
        return secret.getBytes(StandardCharsets.UTF_8);
    }

    public String createToken(Long userId, String username, String role) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("userId", userId);
        payload.put("username", username);
        payload.put("role", role);
        payload.put("exp", System.currentTimeMillis() + expireHours * 3600_000L);
        return JWTUtil.createToken(payload, key());
    }

    public LoginUser parse(String token) {
        try {
            if (!JWTUtil.verify(token, key())) {
                return null;
            }
            JWT jwt = JWTUtil.parseToken(token);
            Number id = (Number) jwt.getPayload("userId");
            if (id == null) {
                return null;
            }
            return new LoginUser(id.longValue(),
                    String.valueOf(jwt.getPayload("username")),
                    String.valueOf(jwt.getPayload("role")));
        } catch (Exception e) {
            return null;
        }
    }
}
