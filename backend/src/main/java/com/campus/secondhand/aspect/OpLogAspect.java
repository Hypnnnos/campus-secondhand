package com.campus.secondhand.aspect;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.campus.secondhand.entity.OperationLog;
import com.campus.secondhand.mapper.OperationLogMapper;
import com.campus.secondhand.security.LoginUser;
import com.campus.secondhand.security.UserContext;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.LocalDateTime;

/**
 * 【文件职责】AOP 切面：在 @OpLog 方法执行后写入 operation_log
 * 【所在层】切面（AOP）
 * 【学习提示】重点看类上的注解、构造器注入，以及方法内部的 // 注释。
 */
@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class OpLogAspect {

    private final OperationLogMapper operationLogMapper;

    /**
     * 环绕通知：包住所有标了 @OpLog 的方法。
     * 先执行原方法，再在 finally 里写日志；日志失败只打警告，不影响业务。
     */
    @Around("@annotation(opLog)")
    public Object around(ProceedingJoinPoint joinPoint, OpLog opLog) throws Throwable {
        long start = System.currentTimeMillis();
        try {
            return joinPoint.proceed();
        } finally {
            try {
                saveLog(joinPoint, opLog, System.currentTimeMillis() - start);
            } catch (Exception e) {
                log.warn("操作日志记录失败: {}", e.getMessage());
            }
        }
    }

    /** 组装操作日志：操作人、模块、方法、参数、IP、耗时。 */
    private void saveLog(ProceedingJoinPoint joinPoint, OpLog opLog, long cost) {
        OperationLog entity = new OperationLog();
        LoginUser user = UserContext.get();
        if (user != null) {
            entity.setUserId(user.getId());
            entity.setUsername(user.getUsername());
        }
        entity.setModule(opLog.module());
        entity.setOperation(opLog.operation());
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        entity.setMethod(signature.getDeclaringTypeName() + "." + signature.getName());
        try {
            entity.setParams(StrUtil.sub(JSONUtil.toJsonStr(joinPoint.getArgs()), 0, 2000));
        } catch (Exception ignored) {
            entity.setParams("参数序列化失败");
        }
        entity.setIp(currentIp());
        entity.setCostTime(cost);
        entity.setCreateTime(LocalDateTime.now());
        operationLogMapper.insert(entity);
    }

    private String currentIp() {
        ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attrs == null) {
            return "";
        }
        HttpServletRequest request = attrs.getRequest();
        String ip = request.getHeader("X-Forwarded-For");
        return StrUtil.isBlank(ip) ? request.getRemoteAddr() : ip;
    }
}
