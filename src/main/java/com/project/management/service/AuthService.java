package com.project.management.service;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.crypto.digest.BCrypt;
import com.project.management.cache.PermissionCacheService;
import com.project.management.entity.User;
import com.project.management.util.AuditLogUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * 认证服务
 * 提供登录、登出、权限刷新等功能
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserService userService;
    private final PermissionCacheService permissionCacheService;

    /**
     * 用户登录
     *
     * @param username 用户名
     * @param password 密码
     * @return 登录结果
     */
    public Map<String, Object> login(String username, String password) {
        log.info("用户登录: username={}", username);

        // 查找用户
        Optional<User> userOpt = userService.findByUsernameAndStatus(username, "ACTIVE");
        if (!userOpt.isPresent()) {
            log.warn("用户不存在或已禁用: username={}", username);
            AuditLogUtil.logLogin(username, false, "用户不存在或已禁用");
            throw new RuntimeException("用户名或密码错误");
        }

        User user = userOpt.get();

        // 验证密码
        if (!BCrypt.checkpw(password, user.getPassword())) {
            log.warn("密码错误: username={}", username);
            AuditLogUtil.logLogin(username, false, "密码错误");
            throw new RuntimeException("用户名或密码错误");
        }

        // 执行Sa-Token登录
        StpUtil.login(user.getId());
        
        // 记录审计日志
        log.info("用户登录成功: userId={}, username={}", user.getId(), username);
        AuditLogUtil.logLogin(username, true, "登录成功");

        // 返回登录信息
        Map<String, Object> result = new HashMap<>();
        result.put("userId", user.getId());
        result.put("username", user.getUsername());
        result.put("nickname", user.getNickname());
        result.put("tokenValue", StpUtil.getTokenValue());
        result.put("tokenName", StpUtil.getTokenName());

        return result;
    }

    /**
     * 用户登出
     */
    public void logout() {
        Object loginId = StpUtil.getLoginIdDefaultNull();
        if (loginId != null) {
            Long userId = Long.valueOf(String.valueOf(loginId));
            
            // 获取用户信息用于审计
            Optional<User> userOpt = userService.findById(userId);
            String username = userOpt.map(User::getUsername).orElse("unknown");
            
            // 清除权限缓存
            permissionCacheService.refreshUserCache(userId);
            
            // 执行Sa-Token登出
            StpUtil.logout();
            
            // 记录审计日志
            log.info("用户登出成功: userId={}", userId);
            AuditLogUtil.logLogout(userId, username);
        }
    }

    /**
     * 刷新用户权限缓存
     *
     * @param userId 用户ID
     */
    public void refreshPermissionCache(Long userId) {
        log.info("刷新用户权限缓存: userId={}", userId);
        permissionCacheService.refreshUserCache(userId);
        
        // 记录审计日志
        Map<String, Object> details = new HashMap<>();
        details.put("targetUserId", userId);
        AuditLogUtil.logPermissionChange(userId, "刷新权限缓存", details);
    }

    /**
     * 获取当前登录用户信息
     *
     * @return 用户信息
     */
    public Map<String, Object> getCurrentUser() {
        Object loginId = StpUtil.getLoginIdDefaultNull();
        if (loginId == null) {
            throw new RuntimeException("用户未登录");
        }

        Long userId = Long.valueOf(String.valueOf(loginId));
        Optional<User> userOpt = userService.findById(userId);
        
        if (!userOpt.isPresent()) {
            throw new RuntimeException("用户不存在");
        }

        User user = userOpt.get();
        Map<String, Object> result = new HashMap<>();
        result.put("userId", user.getId());
        result.put("username", user.getUsername());
        result.put("nickname", user.getNickname());
        result.put("email", user.getEmail());
        result.put("phone", user.getPhone());
        result.put("roles", StpUtil.getRoleList());
        result.put("permissions", StpUtil.getPermissionList());

        return result;
    }

    /**
     * 检查用户是否有指定权限
     *
     * @param permission 权限码
     * @return 是否有权限
     */
    public boolean hasPermission(String permission) {
        return StpUtil.hasPermission(permission);
    }

    /**
     * 检查用户是否有指定角色
     *
     * @param role 角色码
     * @return 是否有角色
     */
    public boolean hasRole(String role) {
        return StpUtil.hasRole(role);
    }
}
