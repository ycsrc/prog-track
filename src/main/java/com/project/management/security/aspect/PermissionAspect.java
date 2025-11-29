package com.project.management.security.aspect;

import cn.dev33.satoken.stp.StpUtil;
import com.project.management.security.annotation.RequiresPermission;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;

/**
 * 权限校验切面
 * 处理@RequiresPermission注解，复用Sa-Token能力
 */
@Slf4j
@Aspect
@Component
@Order(100)
public class PermissionAspect {

    /**
     * 方法执行前进行权限校验
     */
    @Before("@annotation(com.project.management.security.annotation.RequiresPermission)")
    public void checkPermission(JoinPoint joinPoint) {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        RequiresPermission annotation = method.getAnnotation(RequiresPermission.class);

        if (annotation == null) {
            return;
        }

        String[] permissions = annotation.value();
        if (permissions.length == 0) {
            log.warn("权限注解未指定权限码: method={}", method.getName());
            return;
        }

        // 获取当前登录用户ID
        Object loginId = StpUtil.getLoginIdDefaultNull();
        if (loginId == null) {
            log.warn("用户未登录，权限校验失败");
            StpUtil.checkLogin();
            return;
        }

        // 根据模式进行权限校验
        RequiresPermission.Mode mode = annotation.mode();
        
        try {
            if (mode == RequiresPermission.Mode.AND) {
                // AND模式：需要拥有所有权限
                StpUtil.checkPermissionAnd(permissions);
                log.debug("权限校验通过(AND模式): userId={}, permissions={}", loginId, permissions);
            } else {
                // OR模式：拥有任一权限即可
                StpUtil.checkPermissionOr(permissions);
                log.debug("权限校验通过(OR模式): userId={}, permissions={}", loginId, permissions);
            }
        } catch (Exception e) {
            log.warn("权限校验失败: userId={}, permissions={}, mode={}, error={}", 
                loginId, permissions, mode, e.getMessage());
            throw e;
        }
    }
}
