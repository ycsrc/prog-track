package com.project.management.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import cn.dev33.satoken.annotation.SaCheckRole;
import com.project.management.security.annotation.RequiresPermission;
import com.project.management.service.AuthService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.constraints.NotBlank;
import java.util.HashMap;
import java.util.Map;

/**
 * 认证控制器
 * 提供登录、登出、权限管理等接口
 */
@Slf4j
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Validated
public class AuthController {

    private final AuthService authService;

    /**
     * 用户登录接口
     *
     * @param request 登录请求
     * @return 登录结果，包含token信息
     */
    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody @Validated LoginRequest request) {
        log.info("登录请求: username={}", request.getUsername());
        
        try {
            Map<String, Object> result = authService.login(request.getUsername(), request.getPassword());
            return ResponseEntity.ok(buildSuccessResponse("登录成功", result));
        } catch (Exception e) {
            log.error("登录失败: username={}, error={}", request.getUsername(), e.getMessage());
            return ResponseEntity.badRequest().body(buildErrorResponse(e.getMessage()));
        }
    }

    /**
     * 用户登出接口
     *
     * @return 登出结果
     */
    @PostMapping("/logout")
    public ResponseEntity<Map<String, Object>> logout() {
        log.info("登出请求");
        
        try {
            authService.logout();
            return ResponseEntity.ok(buildSuccessResponse("登出成功", null));
        } catch (Exception e) {
            log.error("登出失败: error={}", e.getMessage());
            return ResponseEntity.badRequest().body(buildErrorResponse(e.getMessage()));
        }
    }

    /**
     * 获取当前登录用户信息
     *
     * @return 用户信息
     */
    @GetMapping("/current-user")
    public ResponseEntity<Map<String, Object>> getCurrentUser() {
        try {
            Map<String, Object> userInfo = authService.getCurrentUser();
            return ResponseEntity.ok(buildSuccessResponse("获取用户信息成功", userInfo));
        } catch (Exception e) {
            log.error("获取用户信息失败: error={}", e.getMessage());
            return ResponseEntity.badRequest().body(buildErrorResponse(e.getMessage()));
        }
    }

    /**
     * 刷新用户权限缓存
     * 需要管理员权限
     *
     * @param userId 用户ID
     * @return 刷新结果
     */
    @PostMapping("/refresh-cache/{userId}")
    @SaCheckRole("ADMIN")
    public ResponseEntity<Map<String, Object>> refreshPermissionCache(@PathVariable Long userId) {
        log.info("刷新权限缓存请求: userId={}", userId);
        
        try {
            authService.refreshPermissionCache(userId);
            return ResponseEntity.ok(buildSuccessResponse("权限缓存刷新成功", null));
        } catch (Exception e) {
            log.error("刷新权限缓存失败: userId={}, error={}", userId, e.getMessage());
            return ResponseEntity.badRequest().body(buildErrorResponse(e.getMessage()));
        }
    }

    /**
     * 检查用户权限
     * 示例：展示如何使用自定义注解进行权限校验
     *
     * @return 权限信息
     */
    @GetMapping("/check-permission")
    @RequiresPermission(value = {"project:view", "project:list"}, mode = RequiresPermission.Mode.OR)
    public ResponseEntity<Map<String, Object>> checkPermission() {
        Map<String, Object> data = new HashMap<>();
        data.put("hasProjectView", authService.hasPermission("project:view"));
        data.put("hasProjectEdit", authService.hasPermission("project:edit"));
        data.put("hasProjectDelete", authService.hasPermission("project:delete"));
        
        return ResponseEntity.ok(buildSuccessResponse("权限检查完成", data));
    }

    /**
     * 老板界面专用接口示例
     * 需要BOSS角色
     *
     * @return 数据
     */
    @GetMapping("/boss/dashboard")
    @SaCheckRole("BOSS")
    public ResponseEntity<Map<String, Object>> bossDashboard() {
        Map<String, Object> data = new HashMap<>();
        data.put("message", "老板界面数据");
        data.put("description", "只有BOSS角色可以访问");
        
        return ResponseEntity.ok(buildSuccessResponse("获取数据成功", data));
    }

    /**
     * 管理员界面专用接口示例
     * 需要ADMIN角色
     *
     * @return 数据
     */
    @GetMapping("/admin/dashboard")
    @SaCheckRole("ADMIN")
    public ResponseEntity<Map<String, Object>> adminDashboard() {
        Map<String, Object> data = new HashMap<>();
        data.put("message", "管理员界面数据");
        data.put("description", "只有ADMIN角色可以访问");
        
        return ResponseEntity.ok(buildSuccessResponse("获取数据成功", data));
    }

    /**
     * 项目编辑接口示例
     * 需要项目编辑权限
     *
     * @return 结果
     */
    @PostMapping("/project/edit")
    @SaCheckPermission("project:edit")
    public ResponseEntity<Map<String, Object>> editProject() {
        Map<String, Object> data = new HashMap<>();
        data.put("message", "项目编辑操作");
        data.put("description", "需要 project:edit 权限");
        
        return ResponseEntity.ok(buildSuccessResponse("操作成功", data));
    }

    /**
     * 构建成功响应
     */
    private Map<String, Object> buildSuccessResponse(String message, Object data) {
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", message);
        response.put("data", data);
        return response;
    }

    /**
     * 构建错误响应
     */
    private Map<String, Object> buildErrorResponse(String message) {
        Map<String, Object> response = new HashMap<>();
        response.put("success", false);
        response.put("message", message);
        response.put("data", null);
        return response;
    }

    /**
     * 登录请求DTO
     */
    @lombok.Data
    public static class LoginRequest {
        @NotBlank(message = "用户名不能为空")
        private String username;

        @NotBlank(message = "密码不能为空")
        private String password;
    }
}
