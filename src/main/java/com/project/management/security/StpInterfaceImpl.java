package com.project.management.security;

import cn.dev33.satoken.stp.StpInterface;
import com.project.management.cache.PermissionCacheService;
import com.project.management.entity.Permission;
import com.project.management.entity.Role;
import com.project.management.entity.User;
import com.project.management.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Sa-Token权限认证接口实现
 * 从数据库/缓存加载角色与权限
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class StpInterfaceImpl implements StpInterface {

    private final UserRepository userRepository;
    private final PermissionCacheService permissionCacheService;

    /**
     * 返回指定账号id所拥有的权限码集合
     *
     * @param loginId  账号id
     * @param loginType 账号类型
     * @return 权限码集合
     */
    @Override
    public List<String> getPermissionList(Object loginId, String loginType) {
        log.debug("获取用户权限列表: userId={}, loginType={}", loginId, loginType);
        
        Long userId = Long.valueOf(String.valueOf(loginId));
        
        // 先从缓存获取
        List<String> cachedPermissions = permissionCacheService.getUserPermissions(userId);
        if (cachedPermissions != null && !cachedPermissions.isEmpty()) {
            log.debug("从缓存获取到用户权限: userId={}, permissions={}", userId, cachedPermissions);
            return cachedPermissions;
        }
        
        // 缓存未命中，从数据库加载
        Optional<User> userOpt = userRepository.findById(userId);
        if (!userOpt.isPresent()) {
            log.warn("用户不存在: userId={}", userId);
            return new ArrayList<>();
        }
        
        User user = userOpt.get();
        Set<Role> roles = user.getRoles();
        
        List<String> permissions = roles.stream()
            .flatMap(role -> role.getPermissions().stream())
            .map(Permission::getPermissionCode)
            .distinct()
            .collect(Collectors.toList());
        
        // 将权限列表存入缓存
        permissionCacheService.cacheUserPermissions(userId, permissions);
        
        log.debug("从数据库加载用户权限: userId={}, permissions={}", userId, permissions);
        return permissions;
    }

    /**
     * 返回指定账号id所拥有的角色标识集合
     *
     * @param loginId  账号id
     * @param loginType 账号类型
     * @return 角色标识集合
     */
    @Override
    public List<String> getRoleList(Object loginId, String loginType) {
        log.debug("获取用户角色列表: userId={}, loginType={}", loginId, loginType);
        
        Long userId = Long.valueOf(String.valueOf(loginId));
        
        // 先从缓存获取
        List<String> cachedRoles = permissionCacheService.getUserRoles(userId);
        if (cachedRoles != null && !cachedRoles.isEmpty()) {
            log.debug("从缓存获取到用户角色: userId={}, roles={}", userId, cachedRoles);
            return cachedRoles;
        }
        
        // 缓存未命中，从数据库加载
        Optional<User> userOpt = userRepository.findById(userId);
        if (!userOpt.isPresent()) {
            log.warn("用户不存在: userId={}", userId);
            return new ArrayList<>();
        }
        
        User user = userOpt.get();
        List<String> roles = user.getRoles().stream()
            .map(Role::getRoleCode)
            .collect(Collectors.toList());
        
        // 将角色列表存入缓存
        permissionCacheService.cacheUserRoles(userId, roles);
        
        log.debug("从数据库加载用户角色: userId={}, roles={}", userId, roles);
        return roles;
    }
}
