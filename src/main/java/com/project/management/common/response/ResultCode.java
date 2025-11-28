package com.project.management.common.response;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 响应状态码枚举
 */
@Getter
@AllArgsConstructor
public enum ResultCode {

    /**
     * 成功
     */
    SUCCESS(200, "操作成功"),

    /**
     * 失败
     */
    ERROR(500, "操作失败"),

    /**
     * 参数错误
     */
    PARAM_ERROR(400, "参数错误"),

    /**
     * 未授权
     */
    UNAUTHORIZED(401, "未授权"),

    /**
     * 禁止访问
     */
    FORBIDDEN(403, "禁止访问"),

    /**
     * 资源不存在
     */
    NOT_FOUND(404, "资源不存在"),

    /**
     * 用户名已存在
     */
    USERNAME_EXIST(1001, "用户名已存在"),

    /**
     * 用户不存在
     */
    USER_NOT_EXIST(1002, "用户不存在"),

    /**
     * 角色编码已存在
     */
    ROLE_CODE_EXIST(2001, "角色编码已存在"),

    /**
     * 角色不存在
     */
    ROLE_NOT_EXIST(2002, "角色不存在"),

    /**
     * 角色已被使用
     */
    ROLE_IN_USE(2003, "角色已被使用,无法删除"),

    /**
     * 权限编码已存在
     */
    PERMISSION_CODE_EXIST(3001, "权限编码已存在"),

    /**
     * 权限不存在
     */
    PERMISSION_NOT_EXIST(3002, "权限不存在"),

    /**
     * 权限已被使用
     */
    PERMISSION_IN_USE(3003, "权限已被使用,无法删除");

    private final Integer code;
    private final String message;
}
