package com.project.management.cache;

import cn.hutool.core.collection.CollUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 权限缓存服务
 * 管理用户权限和角色的缓存
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PermissionCacheService {

    private final CacheService cacheService;

    /**
     * 权限缓存前缀
     */
    private static final String PERMISSION_CACHE_PREFIX = "auth:permission:";

    /**
     * 角色缓存前缀
     */
    private static final String ROLE_CACHE_PREFIX = "auth:role:";

    /**
     * 权限缓存过期时间（秒）- 1小时
     */
    private static final long PERMISSION_EXPIRE_TIME = 60 * 60;

    /**
     * 缓存用户权限
     *
     * @param userId      用户ID
     * @param permissions 权限列表
     */
    public void cacheUserPermissions(Long userId, List<String> permissions) {
        if (userId == null || CollUtil.isEmpty(permissions)) {
            log.warn("用户ID或权限列表为空，跳过缓存");
            return;
        }
        
        String key = buildPermissionKey(userId);
        cacheService.setList(key, permissions, PERMISSION_EXPIRE_TIME);
        log.debug("缓存用户权限: userId={}, permissions={}", userId, permissions);
    }

    /**
     * 获取用户权限缓存
     *
     * @param userId 用户ID
     * @return 权限列表
     */
    public List<String> getUserPermissions(Long userId) {
        if (userId == null) {
            return null;
        }
        
        String key = buildPermissionKey(userId);
        List<String> permissions = cacheService.getList(key);
        log.debug("获取用户权限缓存: userId={}, permissions={}", userId, permissions);
        return permissions;
    }

    /**
     * 删除用户权限缓存
     *
     * @param userId 用户ID
     */
    public void deleteUserPermissions(Long userId) {
        if (userId == null) {
            return;
        }
        
        String key = buildPermissionKey(userId);
        cacheService.delete(key);
        log.debug("删除用户权限缓存: userId={}", userId);
    }

    /**
     * 缓存用户角色
     *
     * @param userId 用户ID
     * @param roles  角色列表
     */
    public void cacheUserRoles(Long userId, List<String> roles) {
        if (userId == null || CollUtil.isEmpty(roles)) {
            log.warn("用户ID或角色列表为空，跳过缓存");
            return;
        }
        
        String key = buildRoleKey(userId);
        cacheService.setList(key, roles, PERMISSION_EXPIRE_TIME);
        log.debug("缓存用户角色: userId={}, roles={}", userId, roles);
    }

    /**
     * 获取用户角色缓存
     *
     * @param userId 用户ID
     * @return 角色列表
     */
    public List<String> getUserRoles(Long userId) {
        if (userId == null) {
            return null;
        }
        
        String key = buildRoleKey(userId);
        List<String> roles = cacheService.getList(key);
        log.debug("获取用户角色缓存: userId={}, roles={}", userId, roles);
        return roles;
    }

    /**
     * 删除用户角色缓存
     *
     * @param userId 用户ID
     */
    public void deleteUserRoles(Long userId) {
        if (userId == null) {
            return;
        }
        
        String key = buildRoleKey(userId);
        cacheService.delete(key);
        log.debug("删除用户角色缓存: userId={}", userId);
    }

    /**
     * 刷新用户权限缓存
     * 删除用户的权限和角色缓存，下次访问时重新加载
     *
     * @param userId 用户ID
     */
    public void refreshUserCache(Long userId) {
        if (userId == null) {
            return;
        }
        
        deleteUserPermissions(userId);
        deleteUserRoles(userId);
        log.info("刷新用户权限缓存: userId={}", userId);
    }

    /**
     * 清空所有权限缓存
     */
    public void clearAllPermissionCache() {
        cacheService.deletePattern(PERMISSION_CACHE_PREFIX + "*");
        cacheService.deletePattern(ROLE_CACHE_PREFIX + "*");
        log.info("清空所有权限缓存");
    }

    /**
     * 构建权限缓存键
     *
     * @param userId 用户ID
     * @return 缓存键
     */
    private String buildPermissionKey(Long userId) {
        return PERMISSION_CACHE_PREFIX + userId;
    }

    /**
     * 构建角色缓存键
     *
     * @param userId 用户ID
     * @return 缓存键
     */
    private String buildRoleKey(Long userId) {
        return ROLE_CACHE_PREFIX + userId;
    }
}
