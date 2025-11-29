package com.project.management.security.annotation;

import java.lang.annotation.*;

/**
 * 自定义权限校验注解
 * 复用Sa-Token能力进行权限验证
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RequiresPermission {

    /**
     * 需要的权限码
     */
    String[] value() default {};

    /**
     * 验证模式：AND(所有权限都需要) 或 OR(满足任一权限即可)
     */
    Mode mode() default Mode.AND;

    enum Mode {
        /**
         * 需要所有权限
         */
        AND,
        /**
         * 满足任一权限即可
         */
        OR
    }
}
