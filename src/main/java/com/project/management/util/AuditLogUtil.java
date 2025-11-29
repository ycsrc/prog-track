package com.project.management.util;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.json.JSONUtil;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

/**
 * 审计日志工具类
 * 用于记录关键操作的审计日志
 */
@Slf4j
public class AuditLogUtil {

    private static final Logger AUDIT_LOGGER = LoggerFactory.getLogger("AUDIT");
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /**
     * 记录审计日志
     *
     * @param operation 操作类型
     * @param description 操作描述
     * @param details 操作详情
     */
    public static void log(String operation, String description, Map<String, Object> details) {
        try {
            Map<String, Object> auditLog = buildAuditLog(operation, description, details);
            String logMessage = JSONUtil.toJsonStr(auditLog);
            AUDIT_LOGGER.info(logMessage);
        } catch (Exception e) {
            log.error("记录审计日志失败", e);
        }
    }

    /**
     * 记录登录审计日志
     *
     * @param username 用户名
     * @param success 是否成功
     * @param message 消息
     */
    public static void logLogin(String username, boolean success, String message) {
        Map<String, Object> details = new HashMap<>();
        details.put("username", username);
        details.put("success", success);
        details.put("message", message);
        
        log("LOGIN", "用户登录", details);
    }

    /**
     * 记录登出审计日志
     *
     * @param userId 用户ID
     * @param username 用户名
     */
    public static void logLogout(Long userId, String username) {
        Map<String, Object> details = new HashMap<>();
        details.put("userId", userId);
        details.put("username", username);
        
        log("LOGOUT", "用户登出", details);
    }

    /**
     * 记录权限变更审计日志
     *
     * @param userId 用户ID
     * @param operation 操作类型
     * @param details 详细信息
     */
    public static void logPermissionChange(Long userId, String operation, Map<String, Object> details) {
        if (details == null) {
            details = new HashMap<>();
        }
        details.put("userId", userId);
        
        log("PERMISSION_CHANGE", operation, details);
    }

    /**
     * 记录数据访问审计日志
     *
     * @param resourceType 资源类型
     * @param resourceId 资源ID
     * @param operation 操作类型
     */
    public static void logDataAccess(String resourceType, String resourceId, String operation) {
        Map<String, Object> details = new HashMap<>();
        details.put("resourceType", resourceType);
        details.put("resourceId", resourceId);
        details.put("operation", operation);
        
        log("DATA_ACCESS", "数据访问", details);
    }

    /**
     * 记录数据修改审计日志
     *
     * @param resourceType 资源类型
     * @param resourceId 资源ID
     * @param operation 操作类型
     * @param before 修改前数据
     * @param after 修改后数据
     */
    public static void logDataModification(String resourceType, String resourceId, String operation,
                                           Object before, Object after) {
        Map<String, Object> details = new HashMap<>();
        details.put("resourceType", resourceType);
        details.put("resourceId", resourceId);
        details.put("operation", operation);
        details.put("before", before);
        details.put("after", after);
        
        log("DATA_MODIFICATION", "数据修改", details);
    }

    /**
     * 记录敏感操作审计日志
     *
     * @param operation 操作类型
     * @param description 操作描述
     * @param details 详细信息
     */
    public static void logSensitiveOperation(String operation, String description, Map<String, Object> details) {
        log("SENSITIVE_OPERATION", description, details);
    }

    /**
     * 构建审计日志对象
     */
    private static Map<String, Object> buildAuditLog(String operation, String description, Map<String, Object> details) {
        Map<String, Object> auditLog = new HashMap<>();
        auditLog.put("timestamp", LocalDateTime.now().format(FORMATTER));
        auditLog.put("operation", operation);
        auditLog.put("description", description);
        
        // 获取当前登录用户信息
        try {
            Object loginId = StpUtil.getLoginIdDefaultNull();
            if (loginId != null) {
                auditLog.put("userId", loginId);
            }
        } catch (Exception e) {
            // 忽略异常，可能是未登录状态
        }
        
        if (details != null && !details.isEmpty()) {
            auditLog.put("details", details);
        }
        
        return auditLog;
    }
}
