package com.project.management.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.project.management.common.exception.BusinessException;
import com.project.management.common.response.ResultCode;
import com.project.management.converter.PermissionConverter;
import com.project.management.dto.PermissionDTO;
import com.project.management.dto.PermissionUpdateDTO;
import com.project.management.entity.Permission;
import com.project.management.mapper.PermissionMapper;
import com.project.management.mapper.RolePermissionMapper;
import com.project.management.service.IPermissionService;
import com.project.management.vo.PermissionVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 权限服务实现
 */
@Service
@RequiredArgsConstructor
public class PermissionServiceImpl extends ServiceImpl<PermissionMapper, Permission> implements IPermissionService {

    private final PermissionMapper permissionMapper;
    private final RolePermissionMapper rolePermissionMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createPermission(PermissionDTO dto) {
        Permission existPermission = permissionMapper.selectByPermissionCode(dto.getPermissionCode());
        if (existPermission != null) {
            throw new BusinessException(ResultCode.PERMISSION_CODE_EXIST);
        }

        Permission permission = PermissionConverter.INSTANCE.toEntity(dto);
        if (permission.getParentId() == null) {
            permission.setParentId(0L);
        }
        if (permission.getSortOrder() == null) {
            permission.setSortOrder(0);
        }
        permissionMapper.insert(permission);
        return permission.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updatePermission(PermissionUpdateDTO dto) {
        Permission permission = permissionMapper.selectById(dto.getId());
        if (permission == null) {
            throw new BusinessException(ResultCode.PERMISSION_NOT_EXIST);
        }

        PermissionConverter.INSTANCE.updateEntity(dto, permission);
        permissionMapper.updateById(permission);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deletePermission(Long id) {
        Permission permission = permissionMapper.selectById(id);
        if (permission == null) {
            throw new BusinessException(ResultCode.PERMISSION_NOT_EXIST);
        }

        int count = rolePermissionMapper.countByPermissionId(id);
        if (count > 0) {
            throw new BusinessException(ResultCode.PERMISSION_IN_USE);
        }

        permissionMapper.deleteById(id);
    }

    @Override
    public PermissionVO getPermissionById(Long id) {
        Permission permission = permissionMapper.selectById(id);
        if (permission == null) {
            throw new BusinessException(ResultCode.PERMISSION_NOT_EXIST);
        }

        return PermissionConverter.INSTANCE.toVO(permission);
    }

    @Override
    public Page<PermissionVO> getPermissionPage(Long current, Long size, String permissionName, String resourceType) {
        LambdaQueryWrapper<Permission> wrapper = new LambdaQueryWrapper<>();
        
        if (StringUtils.hasText(permissionName)) {
            wrapper.like(Permission::getPermissionName, permissionName);
        }
        if (StringUtils.hasText(resourceType)) {
            wrapper.eq(Permission::getResourceType, resourceType);
        }
        
        wrapper.orderByAsc(Permission::getSortOrder)
               .orderByDesc(Permission::getCreateTime);

        Page<Permission> page = new Page<>(current, size);
        page = permissionMapper.selectPage(page, wrapper);

        Page<PermissionVO> voPage = new Page<>(page.getCurrent(), page.getSize(), page.getTotal());
        voPage.setRecords(PermissionConverter.INSTANCE.toVOList(page.getRecords()));
        return voPage;
    }

    @Override
    public List<PermissionVO> getAllPermissions() {
        LambdaQueryWrapper<Permission> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(Permission::getSortOrder)
               .orderByDesc(Permission::getCreateTime);
        
        List<Permission> permissions = permissionMapper.selectList(wrapper);
        return PermissionConverter.INSTANCE.toVOList(permissions);
    }

    @Override
    public Permission getPermissionByPermissionCode(String permissionCode) {
        return permissionMapper.selectByPermissionCode(permissionCode);
    }

    @Override
    public List<PermissionVO> getPermissionsByUserId(Long userId) {
        List<Permission> permissions = permissionMapper.selectByUserId(userId);
        return PermissionConverter.INSTANCE.toVOList(permissions);
    }
}
