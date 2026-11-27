package com.campus.secondhand.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;

/**
 * 【文件职责】登录拦截器：解析 token、放入 UserContext、校验 @RequireRole
 * 【所在层】安全组件（Security）
 * 【学习提示】重点看类上的注解、构造器注入，以及方法内部的 // 注释。
 */
@Component
@RequiredArgsConstructor
public class AuthInterceptor implements HandlerInterceptor {

    private final JwtUtil jwtUtil;

    /**
     * 请求进入 Controller 之前的统一检查。
     * 1. 放行浏览器的 OPTIONS 预检请求；
     * 2. 解析 Authorization 头里的 JWT，把用户放进 UserContext；
     * 3. 如果方法/类上有 @RequireRole，就校验角色：未登录 401，角色不对 403。
     */
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 浏览器跨域预检请求直接放行
        if (HttpMethod.OPTIONS.matches(request.getMethod())) {
            return true;
        }

        // 前端 Axios 会把 token 放在 Authorization: Bearer xxx 里
        String auth = request.getHeader("Authorization");
        if (auth != null && auth.startsWith("Bearer ")) {
            LoginUser user = jwtUtil.parse(auth.substring(7));
            if (user != null) {
                UserContext.set(user);
            }
        }

        // 不是 Controller 方法（比如静态资源）就不做权限校验
        if (!(handler instanceof HandlerMethod method)) {
            return true;
        }

        // 先看方法上有没有 @RequireRole，没有再看类上有没有
        RequireRole requireRole = method.getMethodAnnotation(RequireRole.class);
        if (requireRole == null) {
            requireRole = method.getBeanType().getAnnotation(RequireRole.class);
        }
        if (requireRole == null) {
            return true;
        }

        LoginUser user = UserContext.get();
        // 没登录：401
        if (user == null) {
            writeJson(response, 401, "请先登录");
            return false;
        }
        // 登录了但角色不匹配：403（比如普通用户访问管理员接口）
        if (!Arrays.asList(requireRole.value()).contains(user.getRole())) {
            writeJson(response, 403, "没有操作权限");
            return false;
        }
        return true;
    }

    /**
     * 请求结束后一定要清理 ThreadLocal，避免线程池复用线程时把上一个用户带进来。
     */
    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        UserContext.clear();
    }

    private void writeJson(HttpServletResponse response, int code, String message) throws Exception {
        response.setStatus(code);
        response.setContentType("application/json;charset=UTF-8");
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.getWriter().write("{\"code\":" + code + ",\"message\":\"" + message + "\",\"data\":null}");
    }
}
