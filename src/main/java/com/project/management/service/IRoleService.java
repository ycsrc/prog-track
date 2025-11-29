package com.project.management.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.project.management.dto.AssignPermissionDTO;
import com.project.management.dto.RoleDTO;
import com.project.management.dto.RoleUpdateDTO;
import com.project.management.entity.Role;
import com.project.management.vo.RoleVO;

import java.util.List;

/**
 * 角色服务接口
 */
public interface IRoleService extends IService<Role> {

    /**
     * 创建角色
     */
    Long createRole(RoleDTO dto);

    /**
     * 更新角色
     */
    void updateRole(RoleUpdateDTO dto);

    /**
     * 删除角色
     */
    void deleteRole(Long id);

    /**
     * 根据ID查询角色
     */
    RoleVO getRoleById(Long id);

    /**
     * 分页查询角色
     */
    Page<RoleVO> getRolePage(Long current, Long size, String roleName, Integer status);

    /**
     * 查询所有角色
     */
    List<RoleVO> getAllRoles();

    /**
     * 为角色分配权限
     */
    void assignPermissions(AssignPermissionDTO dto);

    /**
     * 根据角色编码查询角色
     */
    Role getRoleByRoleCode(String roleCode);
}
