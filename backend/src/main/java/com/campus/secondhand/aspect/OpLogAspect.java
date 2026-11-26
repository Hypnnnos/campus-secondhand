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

@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class OpLogAspect {

    private final OperationLogMapper operationLogMapper;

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
