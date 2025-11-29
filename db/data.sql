-- ============================================================================
-- 双界面项目管理系统 - 初始化数据脚本
-- 版本: 1.0
-- 描述: 初始化系统角色、权限和示例数据
-- ============================================================================

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ============================================================================
-- 1. 插入预定义角色
-- ============================================================================

-- 1.1 系统级角色
INSERT INTO `roles` (`id`, `name`, `code`, `description`, `role_type`, `is_system`, `status`, `created_at`) VALUES
(1, '老板', 'ROLE_BOSS', '企业决策层,拥有所有项目的查看权限,可查看项目概览、统计数据和报告', 'SYSTEM', 1, 'active', NOW()),
(2, '系统管理员', 'ROLE_SYSTEM_ADMIN', '系统管理员,拥有系统配置、用户管理、角色权限管理等完整权限', 'SYSTEM', 1, 'active', NOW());

-- 1.2 项目级角色
INSERT INTO `roles` (`id`, `name`, `code`, `description`, `role_type`, `is_system`, `status`, `created_at`) VALUES
(3, '项目管理员', 'ROLE_PROJECT_ADMIN', '项目管理员,对项目拥有完全控制权,可管理项目、任务、团队和文档', 'PROJECT', 1, 'active', NOW()),
(4, '项目经理', 'ROLE_PROJECT_MANAGER', '项目经理,负责项目的日常管理和协调,可管理任务和团队', 'PROJECT', 1, 'active', NOW()),
(5, '团队成员', 'ROLE_TEAM_MEMBER', '团队成员,可查看项目信息和更新分配给自己的任务', 'PROJECT', 1, 'active', NOW()),
(6, '项目观察者', 'ROLE_PROJECT_OBSERVER', '项目观察者,只能查看项目相关信息,无编辑权限', 'PROJECT', 1, 'active', NOW());

-- ============================================================================
-- 2. 插入预定义权限
-- ============================================================================

-- 2.1 系统级权限 - 项目相关
INSERT INTO `permissions` (`name`, `code`, `description`, `resource`, `action`, `scope`, `is_system`, `status`) VALUES
('查看所有项目', 'PROJECT:VIEW:SYSTEM', '查看系统中所有项目的权限', 'PROJECT', 'VIEW', 'SYSTEM', 1, 'active'),
('查看项目概览', 'PROJECT:VIEW_OVERVIEW:SYSTEM', '查看所有项目概览和汇总信息', 'PROJECT', 'VIEW_OVERVIEW', 'SYSTEM', 1, 'active'),
('查看项目统计', 'PROJECT:VIEW_STATS:SYSTEM', '查看项目统计数据和分析', 'PROJECT', 'VIEW_STATS', 'SYSTEM', 1, 'active'),
('创建项目', 'PROJECT:CREATE:SYSTEM', '创建新项目的权限', 'PROJECT', 'CREATE', 'SYSTEM', 1, 'active');

-- 2.2 系统级权限 - 报告相关
INSERT INTO `permissions` (`name`, `code`, `description`, `resource`, `action`, `scope`, `is_system`, `status`) VALUES
('查看报告', 'REPORT:VIEW:SYSTEM', '查看系统报告', 'REPORT', 'VIEW', 'SYSTEM', 1, 'active'),
('导出报告', 'REPORT:EXPORT:SYSTEM', '导出系统报告', 'REPORT', 'EXPORT', 'SYSTEM', 1, 'active'),
('创建报告', 'REPORT:CREATE:SYSTEM', '创建系统报告', 'REPORT', 'CREATE', 'SYSTEM', 1, 'active');

-- 2.3 系统级权限 - 仪表板相关
INSERT INTO `permissions` (`name`, `code`, `description`, `resource`, `action`, `scope`, `is_system`, `status`) VALUES
('查看仪表板', 'DASHBOARD:VIEW:SYSTEM', '查看系统仪表板', 'DASHBOARD', 'VIEW', 'SYSTEM', 1, 'active');

-- 2.4 系统级权限 - 用户管理
INSERT INTO `permissions` (`name`, `code`, `description`, `resource`, `action`, `scope`, `is_system`, `status`) VALUES
('查看用户', 'USER:VIEW:SYSTEM', '查看系统用户信息', 'USER', 'VIEW', 'SYSTEM', 1, 'active'),
('创建用户', 'USER:CREATE:SYSTEM', '创建新用户', 'USER', 'CREATE', 'SYSTEM', 1, 'active'),
('更新用户', 'USER:UPDATE:SYSTEM', '更新用户信息', 'USER', 'UPDATE', 'SYSTEM', 1, 'active'),
('删除用户', 'USER:DELETE:SYSTEM', '删除用户', 'USER', 'DELETE', 'SYSTEM', 1, 'active'),
('管理用户', 'USER:MANAGE:SYSTEM', '完整的用户管理权限', 'USER', 'MANAGE', 'SYSTEM', 1, 'active');

-- 2.5 系统级权限 - 角色管理
INSERT INTO `permissions` (`name`, `code`, `description`, `resource`, `action`, `scope`, `is_system`, `status`) VALUES
('查看角色', 'ROLE:VIEW:SYSTEM', '查看系统角色信息', 'ROLE', 'VIEW', 'SYSTEM', 1, 'active'),
('创建角色', 'ROLE:CREATE:SYSTEM', '创建新角色', 'ROLE', 'CREATE', 'SYSTEM', 1, 'active'),
('更新角色', 'ROLE:UPDATE:SYSTEM', '更新角色信息', 'ROLE', 'UPDATE', 'SYSTEM', 1, 'active'),
('删除角色', 'ROLE:DELETE:SYSTEM', '删除角色', 'ROLE', 'DELETE', 'SYSTEM', 1, 'active'),
('管理角色', 'ROLE:MANAGE:SYSTEM', '完整的角色管理权限', 'ROLE', 'MANAGE', 'SYSTEM', 1, 'active');

-- 2.6 系统级权限 - 权限管理
INSERT INTO `permissions` (`name`, `code`, `description`, `resource`, `action`, `scope`, `is_system`, `status`) VALUES
('查看权限', 'PERMISSION:VIEW:SYSTEM', '查看系统权限信息', 'PERMISSION', 'VIEW', 'SYSTEM', 1, 'active'),
('管理权限', 'PERMISSION:MANAGE:SYSTEM', '管理系统权限', 'PERMISSION', 'MANAGE', 'SYSTEM', 1, 'active');

-- 2.7 系统级权限 - 系统配置
INSERT INTO `permissions` (`name`, `code`, `description`, `resource`, `action`, `scope`, `is_system`, `status`) VALUES
('系统配置', 'SYSTEM:CONFIGURE:SYSTEM', '配置系统参数和设置', 'SYSTEM', 'CONFIGURE', 'SYSTEM', 1, 'active');

-- 2.8 项目级权限 - 项目操作
INSERT INTO `permissions` (`name`, `code`, `description`, `resource`, `action`, `scope`, `is_system`, `status`) VALUES
('查看项目', 'PROJECT:VIEW:PROJECT', '查看项目详细信息', 'PROJECT', 'VIEW', 'PROJECT', 1, 'active'),
('更新项目', 'PROJECT:UPDATE:PROJECT', '更新项目信息', 'PROJECT', 'UPDATE', 'PROJECT', 1, 'active'),
('删除项目', 'PROJECT:DELETE:PROJECT', '删除项目', 'PROJECT', 'DELETE', 'PROJECT', 1, 'active'),
('管理项目', 'PROJECT:MANAGE:PROJECT', '完整的项目管理权限', 'PROJECT', 'MANAGE', 'PROJECT', 1, 'active');

-- 2.9 项目级权限 - 任务操作
INSERT INTO `permissions` (`name`, `code`, `description`, `resource`, `action`, `scope`, `is_system`, `status`) VALUES
('查看任务', 'TASK:VIEW:PROJECT', '查看项目任务', 'TASK', 'VIEW', 'PROJECT', 1, 'active'),
('创建任务', 'TASK:CREATE:PROJECT', '创建新任务', 'TASK', 'CREATE', 'PROJECT', 1, 'active'),
('更新任务', 'TASK:UPDATE:PROJECT', '更新任务信息', 'TASK', 'UPDATE', 'PROJECT', 1, 'active'),
('删除任务', 'TASK:DELETE:PROJECT', '删除任务', 'TASK', 'DELETE', 'PROJECT', 1, 'active'),
('分配任务', 'TASK:ASSIGN:PROJECT', '分配任务给团队成员', 'TASK', 'ASSIGN', 'PROJECT', 1, 'active');

-- 2.10 项目级权限 - 团队管理
INSERT INTO `permissions` (`name`, `code`, `description`, `resource`, `action`, `scope`, `is_system`, `status`) VALUES
('查看团队', 'TEAM:VIEW:PROJECT', '查看项目团队成员', 'TEAM', 'VIEW', 'PROJECT', 1, 'active'),
('管理团队', 'TEAM:MANAGE:PROJECT', '管理项目团队成员和角色', 'TEAM', 'MANAGE', 'PROJECT', 1, 'active');

-- 2.11 项目级权限 - 文档管理
INSERT INTO `permissions` (`name`, `code`, `description`, `resource`, `action`, `scope`, `is_system`, `status`) VALUES
('查看文档', 'DOCUMENT:VIEW:PROJECT', '查看项目文档', 'DOCUMENT', 'VIEW', 'PROJECT', 1, 'active'),
('创建文档', 'DOCUMENT:CREATE:PROJECT', '创建项目文档', 'DOCUMENT', 'CREATE', 'PROJECT', 1, 'active'),
('更新文档', 'DOCUMENT:UPDATE:PROJECT', '更新项目文档', 'DOCUMENT', 'UPDATE', 'PROJECT', 1, 'active'),
('删除文档', 'DOCUMENT:DELETE:PROJECT', '删除项目文档', 'DOCUMENT', 'DELETE', 'PROJECT', 1, 'active');

-- 2.12 项目级权限 - 报告操作
INSERT INTO `permissions` (`name`, `code`, `description`, `resource`, `action`, `scope`, `is_system`, `status`) VALUES
('查看项目报告', 'REPORT:VIEW:PROJECT', '查看项目报告', 'REPORT', 'VIEW', 'PROJECT', 1, 'active'),
('创建项目报告', 'REPORT:CREATE:PROJECT', '创建项目报告', 'REPORT', 'CREATE', 'PROJECT', 1, 'active'),
('导出项目报告', 'REPORT:EXPORT:PROJECT', '导出项目报告', 'REPORT', 'EXPORT', 'PROJECT', 1, 'active');

-- ============================================================================
-- 3. 角色权限关联
-- ============================================================================

-- 3.1 老板角色权限 (ROLE_BOSS)
INSERT INTO `role_permissions` (`role_id`, `permission_id`, `created_at`) 
SELECT 1, id, NOW() FROM `permissions` WHERE `code` IN (
    'PROJECT:VIEW:SYSTEM',
    'PROJECT:VIEW_OVERVIEW:SYSTEM',
    'PROJECT:VIEW_STATS:SYSTEM',
    'REPORT:VIEW:SYSTEM',
    'REPORT:EXPORT:SYSTEM',
    'DASHBOARD:VIEW:SYSTEM'
);

-- 3.2 系统管理员角色权限 (ROLE_SYSTEM_ADMIN) - 继承老板权限 + 管理权限
INSERT INTO `role_permissions` (`role_id`, `permission_id`, `created_at`)
SELECT 2, id, NOW() FROM `permissions` WHERE `code` IN (
    'PROJECT:VIEW:SYSTEM',
    'PROJECT:VIEW_OVERVIEW:SYSTEM',
    'PROJECT:VIEW_STATS:SYSTEM',
    'PROJECT:CREATE:SYSTEM',
    'REPORT:VIEW:SYSTEM',
    'REPORT:EXPORT:SYSTEM',
    'REPORT:CREATE:SYSTEM',
    'DASHBOARD:VIEW:SYSTEM',
    'USER:VIEW:SYSTEM',
    'USER:CREATE:SYSTEM',
    'USER:UPDATE:SYSTEM',
    'USER:DELETE:SYSTEM',
    'USER:MANAGE:SYSTEM',
    'ROLE:VIEW:SYSTEM',
    'ROLE:CREATE:SYSTEM',
    'ROLE:UPDATE:SYSTEM',
    'ROLE:DELETE:SYSTEM',
    'ROLE:MANAGE:SYSTEM',
    'PERMISSION:VIEW:SYSTEM',
    'PERMISSION:MANAGE:SYSTEM',
    'SYSTEM:CONFIGURE:SYSTEM'
);

-- 3.3 项目管理员角色权限 (ROLE_PROJECT_ADMIN)
INSERT INTO `role_permissions` (`role_id`, `permission_id`, `created_at`)
SELECT 3, id, NOW() FROM `permissions` WHERE `code` IN (
    'PROJECT:VIEW:PROJECT',
    'PROJECT:UPDATE:PROJECT',
    'PROJECT:DELETE:PROJECT',
    'PROJECT:MANAGE:PROJECT',
    'TASK:VIEW:PROJECT',
    'TASK:CREATE:PROJECT',
    'TASK:UPDATE:PROJECT',
    'TASK:DELETE:PROJECT',
    'TASK:ASSIGN:PROJECT',
    'TEAM:VIEW:PROJECT',
    'TEAM:MANAGE:PROJECT',
    'DOCUMENT:VIEW:PROJECT',
    'DOCUMENT:CREATE:PROJECT',
    'DOCUMENT:UPDATE:PROJECT',
    'DOCUMENT:DELETE:PROJECT',
    'REPORT:VIEW:PROJECT',
    'REPORT:CREATE:PROJECT',
    'REPORT:EXPORT:PROJECT'
);

-- 3.4 项目经理角色权限 (ROLE_PROJECT_MANAGER)
INSERT INTO `role_permissions` (`role_id`, `permission_id`, `created_at`)
SELECT 4, id, NOW() FROM `permissions` WHERE `code` IN (
    'PROJECT:VIEW:PROJECT',
    'PROJECT:UPDATE:PROJECT',
    'TASK:VIEW:PROJECT',
    'TASK:CREATE:PROJECT',
    'TASK:UPDATE:PROJECT',
    'TASK:DELETE:PROJECT',
    'TASK:ASSIGN:PROJECT',
    'TEAM:VIEW:PROJECT',
    'DOCUMENT:VIEW:PROJECT',
    'DOCUMENT:CREATE:PROJECT',
    'DOCUMENT:UPDATE:PROJECT',
    'REPORT:VIEW:PROJECT',
    'REPORT:CREATE:PROJECT',
    'REPORT:EXPORT:PROJECT'
);

-- 3.5 团队成员角色权限 (ROLE_TEAM_MEMBER)
INSERT INTO `role_permissions` (`role_id`, `permission_id`, `created_at`)
SELECT 5, id, NOW() FROM `permissions` WHERE `code` IN (
    'PROJECT:VIEW:PROJECT',
    'TASK:VIEW:PROJECT',
    'TASK:UPDATE:PROJECT',
    'DOCUMENT:VIEW:PROJECT',
    'REPORT:VIEW:PROJECT'
);

-- 3.6 项目观察者角色权限 (ROLE_PROJECT_OBSERVER)
INSERT INTO `role_permissions` (`role_id`, `permission_id`, `created_at`)
SELECT 6, id, NOW() FROM `permissions` WHERE `code` IN (
    'PROJECT:VIEW:PROJECT',
    'TASK:VIEW:PROJECT',
    'DOCUMENT:VIEW:PROJECT',
    'REPORT:VIEW:PROJECT'
);

-- ============================================================================
-- 4. 插入示例用户
-- 注意: 密码为 'password123' 的 bcrypt 哈希值
-- 实际部署时请使用更安全的密码和哈希算法
-- ============================================================================
INSERT INTO `users` (`id`, `username`, `email`, `password_hash`, `full_name`, `phone`, `status`, `created_at`) VALUES
(1, 'admin', 'admin@example.com', '$2a$10$N9qo8uLOickgx2ZMRZoMye.xXWjJcbvMh1gx1cVvE2a5/7h8WS.xO', '系统管理员', '13800138000', 'active', NOW()),
(2, 'boss', 'boss@example.com', '$2a$10$N9qo8uLOickgx2ZMRZoMye.xXWjJcbvMh1gx1cVvE2a5/7h8WS.xO', '张总', '13800138001', 'active', NOW()),
(3, 'project_admin', 'padmin@example.com', '$2a$10$N9qo8uLOickgx2ZMRZoMye.xXWjJcbvMh1gx1cVvE2a5/7h8WS.xO', '李项目经理', '13800138002', 'active', NOW()),
(4, 'manager', 'manager@example.com', '$2a$10$N9qo8uLOickgx2ZMRZoMye.xXWjJcbvMh1gx1cVvE2a5/7h8WS.xO', '王经理', '13800138003', 'active', NOW()),
(5, 'member', 'member@example.com', '$2a$10$N9qo8uLOickgx2ZMRZoMye.xXWjJcbvMh1gx1cVvE2a5/7h8WS.xO', '赵员工', '13800138004', 'active', NOW());

-- ============================================================================
-- 5. 分配系统级角色给用户
-- ============================================================================
INSERT INTO `user_roles` (`user_id`, `role_id`, `assigned_at`, `assigned_by`, `status`) VALUES
(1, 2, NOW(), NULL, 'active'),  -- admin 用户拥有系统管理员角色
(2, 1, NOW(), 1, 'active');     -- boss 用户拥有老板角色

-- ============================================================================
-- 6. 插入示例项目
-- ============================================================================
INSERT INTO `projects` (`id`, `name`, `code`, `description`, `status`, `priority`, `start_date`, `end_date`, `progress`, `created_by`, `created_at`) VALUES
(1, '双界面项目管理系统', 'PM-2024-001', '开发一个面向老板和管理员的双界面项目管理系统,提供项目概览和详细管理功能', 'in_progress', 'high', '2024-01-01', '2024-06-30', 35.50, 1, NOW()),
(2, '企业门户网站升级', 'PM-2024-002', '升级企业官方网站,优化用户体验和性能', 'in_progress', 'medium', '2024-02-01', '2024-05-31', 60.00, 1, NOW()),
(3, '移动应用开发', 'PM-2024-003', '开发企业移动应用,支持iOS和Android平台', 'planned', 'high', '2024-03-01', '2024-09-30', 0.00, 1, NOW()),
(4, '数据分析平台', 'PM-2024-004', '构建企业数据分析和商业智能平台', 'delayed', 'critical', '2024-01-15', '2024-04-30', 45.00, 1, NOW()),
(5, '客户服务系统优化', 'PM-2024-005', '优化现有客户服务系统,提升响应速度', 'completed', 'medium', '2023-11-01', '2024-01-31', 100.00, 1, NOW());

-- ============================================================================
-- 7. 分配项目级角色给用户
-- ============================================================================
INSERT INTO `project_user_roles` (`project_id`, `user_id`, `role_id`, `assigned_at`, `assigned_by`, `status`) VALUES
-- 项目1: 双界面项目管理系统
(1, 3, 3, NOW(), 1, 'active'),  -- 李项目经理 作为 项目管理员
(1, 4, 4, NOW(), 3, 'active'),  -- 王经理 作为 项目经理
(1, 5, 5, NOW(), 3, 'active'),  -- 赵员工 作为 团队成员

-- 项目2: 企业门户网站升级
(2, 3, 3, NOW(), 1, 'active'),  -- 李项目经理 作为 项目管理员
(2, 5, 5, NOW(), 3, 'active'),  -- 赵员工 作为 团队成员

-- 项目3: 移动应用开发
(3, 4, 3, NOW(), 1, 'active'),  -- 王经理 作为 项目管理员

-- 项目4: 数据分析平台
(4, 3, 4, NOW(), 1, 'active'),  -- 李项目经理 作为 项目经理
(4, 5, 5, NOW(), 3, 'active');  -- 赵员工 作为 团队成员

-- ============================================================================
-- 8. 插入示例审计日志
-- ============================================================================
INSERT INTO `audit_logs` (`user_id`, `username`, `action`, `resource_type`, `resource_id`, `resource_name`, `description`, `ip_address`, `status`, `created_at`) VALUES
(1, 'admin', 'CREATE', 'USER', 2, 'boss', '创建用户: boss', '127.0.0.1', 'success', NOW()),
(1, 'admin', 'CREATE', 'PROJECT', 1, '双界面项目管理系统', '创建项目: 双界面项目管理系统', '127.0.0.1', 'success', NOW()),
(2, 'boss', 'VIEW', 'PROJECT', 1, '双界面项目管理系统', '查看项目概览', '127.0.0.1', 'success', NOW()),
(3, 'project_admin', 'ASSIGN', 'TEAM', 1, '双界面项目管理系统', '分配团队成员角色', '127.0.0.1', 'success', NOW());

-- ============================================================================
-- 设置完成
-- ============================================================================
SET FOREIGN_KEY_CHECKS = 1;

-- ============================================================================
-- 初始化数据说明
-- ============================================================================
-- 
-- 1. 系统角色
--    - 老板 (ROLE_BOSS): 拥有查看所有项目的权限
--    - 系统管理员 (ROLE_SYSTEM_ADMIN): 拥有完整的系统管理权限
--    - 项目管理员 (ROLE_PROJECT_ADMIN): 项目级完全控制权
--    - 项目经理 (ROLE_PROJECT_MANAGER): 项目级管理权限(不含删除)
--    - 团队成员 (ROLE_TEAM_MEMBER): 基本项目访问和任务更新权限
--    - 项目观察者 (ROLE_PROJECT_OBSERVER): 只读权限
--
-- 2. 示例用户 (所有用户密码均为: password123)
--    - admin: 系统管理员
--    - boss: 老板
--    - project_admin: 项目管理员
--    - manager: 项目经理
--    - member: 团队成员
--
-- 3. 示例项目
--    - 5个不同状态的项目,用于演示系统功能
--
-- 4. 权限分配
--    - 每个角色已预配置相应的权限
--    - 用户已分配到相应的项目和角色
--
-- 注意事项:
-- - 实际部署时请修改默认密码
-- - 建议使用环境变量存储敏感信息
-- - 定期审查和更新用户权限
-- - 启用审计日志以追踪系统操作
-- 
-- ============================================================================
