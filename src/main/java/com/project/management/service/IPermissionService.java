package com.project.management.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.project.management.dto.PermissionDTO;
import com.project.management.dto.PermissionUpdateDTO;
import com.project.management.entity.Permission;
import com.project.management.vo.PermissionVO;

import java.util.List;

/**
 * 权限服务接口
 */
public interface IPermissionService extends IService<Permission> {

    /**
     * 创建权限
     */
    Long createPermission(PermissionDTO dto);

    /**
     * 更新权限
     */
    void updatePermission(PermissionUpdateDTO dto);

    /**
     * 删除权限
     */
    void deletePermission(Long id);

    /**
     * 根据ID查询权限
     */
    PermissionVO getPermissionById(Long id);

    /**
     * 分页查询权限
     */
    Page<PermissionVO> getPermissionPage(Long current, Long size, String permissionName, String resourceType);

    /**
     * 查询所有权限
     */
    List<PermissionVO> getAllPermissions();

    /**
     * 根据权限编码查询权限
     */
    Permission getPermissionByPermissionCode(String permissionCode);

    /**
     * 根据用户ID查询权限列表
     */
    List<PermissionVO> getPermissionsByUserId(Long userId);
}
