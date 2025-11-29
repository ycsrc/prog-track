package com.project.management.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.project.management.common.exception.BusinessException;
import com.project.management.common.response.ResultCode;
import com.project.management.converter.PermissionConverter;
import com.project.management.converter.RoleConverter;
import com.project.management.dto.AssignPermissionDTO;
import com.project.management.dto.RoleDTO;
import com.project.management.dto.RoleUpdateDTO;
import com.project.management.entity.Permission;
import com.project.management.entity.Role;
import com.project.management.entity.RolePermission;
import com.project.management.mapper.PermissionMapper;
import com.project.management.mapper.RoleMapper;
import com.project.management.mapper.RolePermissionMapper;
import com.project.management.mapper.UserRoleMapper;
import com.project.management.service.IRoleService;
import com.project.management.vo.RoleVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 角色服务实现
 */
@Service
@RequiredArgsConstructor
public class RoleServiceImpl extends ServiceImpl<RoleMapper, Role> implements IRoleService {

    private final RoleMapper roleMapper;
    private final RolePermissionMapper rolePermissionMapper;
    private final PermissionMapper permissionMapper;
    private final UserRoleMapper userRoleMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createRole(RoleDTO dto) {
        Role existRole = roleMapper.selectByRoleCode(dto.getRoleCode());
        if (existRole != null) {
            throw new BusinessException(ResultCode.ROLE_CODE_EXIST);
        }

        Role role = RoleConverter.INSTANCE.toEntity(dto);
        if (role.getStatus() == null) {
            role.setStatus(1);
        }
        roleMapper.insert(role);
        return role.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateRole(RoleUpdateDTO dto) {
        Role role = roleMapper.selectById(dto.getId());
        if (role == null) {
            throw new BusinessException(ResultCode.ROLE_NOT_EXIST);
        }

        RoleConverter.INSTANCE.updateEntity(dto, role);
        roleMapper.updateById(role);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteRole(Long id) {
        Role role = roleMapper.selectById(id);
        if (role == null) {
            throw new BusinessException(ResultCode.ROLE_NOT_EXIST);
        }

        int count = userRoleMapper.countByRoleId(id);
        if (count > 0) {
            throw new BusinessException(ResultCode.ROLE_IN_USE);
        }

        roleMapper.deleteById(id);
        rolePermissionMapper.deleteByRoleId(id);
    }

    @Override
    public RoleVO getRoleById(Long id) {
        Role role = roleMapper.selectById(id);
        if (role == null) {
            throw new BusinessException(ResultCode.ROLE_NOT_EXIST);
        }

        RoleVO roleVO = RoleConverter.INSTANCE.toVO(role);
        
        List<Permission> permissions = permissionMapper.selectByRoleId(id);
        roleVO.setPermissions(PermissionConverter.INSTANCE.toVOList(permissions));

        return roleVO;
    }

    @Override
    public Page<RoleVO> getRolePage(Long current, Long size, String roleName, Integer status) {
        LambdaQueryWrapper<Role> wrapper = new LambdaQueryWrapper<>();
        
        if (StringUtils.hasText(roleName)) {
            wrapper.like(Role::getRoleName, roleName);
        }
        if (status != null) {
            wrapper.eq(Role::getStatus, status);
        }
        
        wrapper.orderByDesc(Role::getCreateTime);

        Page<Role> page = new Page<>(current, size);
        page = roleMapper.selectPage(page, wrapper);

        Page<RoleVO> voPage = new Page<>(page.getCurrent(), page.getSize(), page.getTotal());
        List<RoleVO> voList = RoleConverter.INSTANCE.toVOList(page.getRecords());
        
        voList.forEach(roleVO -> {
            List<Permission> permissions = permissionMapper.selectByRoleId(roleVO.getId());
            roleVO.setPermissions(PermissionConverter.INSTANCE.toVOList(permissions));
        });
        
        voPage.setRecords(voList);
        return voPage;
    }

    @Override
    public List<RoleVO> getAllRoles() {
        LambdaQueryWrapper<Role> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Role::getStatus, 1);
        wrapper.orderByDesc(Role::getCreateTime);
        
        List<Role> roles = roleMapper.selectList(wrapper);
        return RoleConverter.INSTANCE.toVOList(roles);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void assignPermissions(AssignPermissionDTO dto) {
        Role role = roleMapper.selectById(dto.getRoleId());
        if (role == null) {
            throw new BusinessException(ResultCode.ROLE_NOT_EXIST);
        }

        rolePermissionMapper.deleteByRoleId(dto.getRoleId());

        List<RolePermission> rolePermissions = dto.getPermissionIds().stream().map(permissionId -> {
            RolePermission rolePermission = new RolePermission();
            rolePermission.setRoleId(dto.getRoleId());
            rolePermission.setPermissionId(permissionId);
            rolePermission.setCreateTime(LocalDateTime.now());
            return rolePermission;
        }).collect(Collectors.toList());

        rolePermissions.forEach(rolePermissionMapper::insert);
    }

    @Override
    public Role getRoleByRoleCode(String roleCode) {
        return roleMapper.selectByRoleCode(roleCode);
    }
}
