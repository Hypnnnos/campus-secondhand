package com.campus.secondhand.security;

import com.campus.secondhand.common.BusinessException;

/**
 * 【文件职责】ThreadLocal 用户上下文：一次请求内随时取当前登录用户
 * 【所在层】安全组件（Security）
 * 【学习提示】重点看类上的注解、构造器注入，以及方法内部的 // 注释。
 */
public final class UserContext {

    private static final ThreadLocal<LoginUser> HOLDER = new ThreadLocal<>();

    private UserContext() {
    }

    public static void set(LoginUser user) {
        HOLDER.set(user);
    }

    public static LoginUser get() {
        return HOLDER.get();
    }

    public static LoginUser require() {
        LoginUser user = HOLDER.get();
        if (user == null) {
            throw new BusinessException(401, "请先登录");
        }
        return user;
    }

    public static Long userId() {
        return require().getId();
    }

    public static void clear() {
        HOLDER.remove();
    }
}
