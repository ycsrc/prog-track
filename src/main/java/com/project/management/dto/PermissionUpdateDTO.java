package com.project.management.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.io.Serializable;

/**
 * 权限更新DTO
 */
@Data
public class PermissionUpdateDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 权限ID
     */
    @NotNull(message = "权限ID不能为空")
    private Long id;

    /**
     * 权限名称
     */
    @Size(max = 50, message = "权限名称长度不能超过50个字符")
    private String permissionName;

    /**
     * 资源类型:menu-菜单,button-按钮,api-接口
     */
    @Size(max = 20, message = "资源类型长度不能超过20个字符")
    private String resourceType;

    /**
     * 资源路径
     */
    @Size(max = 200, message = "资源路径长度不能超过200个字符")
    private String resourcePath;

    /**
     * 请求方法:GET,POST,PUT,DELETE
     */
    @Size(max = 10, message = "请求方法长度不能超过10个字符")
    private String method;

    /**
     * 权限描述
     */
    @Size(max = 200, message = "权限描述长度不能超过200个字符")
    private String description;

    /**
     * 父权限ID
     */
    private Long parentId;

    /**
     * 排序
     */
    private Integer sortOrder;
}
