-- 初始化数据库脚本
-- 创建数据库
CREATE DATABASE IF NOT EXISTS progtrack DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE progtrack;

-- 用户表（示例）
CREATE TABLE IF NOT EXISTS sys_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(128) NOT NULL COMMENT '密码',
    nickname VARCHAR(50) COMMENT '昵称',
    role VARCHAR(20) NOT NULL COMMENT '角色：boss, admin',
    email VARCHAR(100) COMMENT '邮箱',
    phone VARCHAR(20) COMMENT '手机号',
    avatar VARCHAR(255) COMMENT '头像URL',
    status TINYINT DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
    deleted TINYINT DEFAULT 0 COMMENT '删除标记：0-未删除，1-已删除',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_username (username),
    INDEX idx_role (role)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- 插入默认用户（密码：123456，实际使用时应加密）
INSERT INTO sys_user (username, password, nickname, role) VALUES 
('boss', '123456', '老板', 'boss'),
('admin', '123456', '管理员', 'admin')
ON DUPLICATE KEY UPDATE username=username;
