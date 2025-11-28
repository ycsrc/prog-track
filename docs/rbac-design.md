# 基于 RBAC 的权限设计说明

## 1. 概述

本文档描述双界面项目管理系统的权限设计方案,采用基于角色的访问控制(RBAC - Role-Based Access Control)模型,实现细粒度的权限管理和访问控制。

## 2. RBAC 模型架构

### 2.1 核心概念

RBAC 模型包含以下核心要素:

- **用户(User)**: 系统的使用者,可以是老板或管理员
- **角色(Role)**: 权限的集合,如"老板"、"管理员"、"项目经理"、"团队成员"等
- **权限(Permission)**: 对资源的操作许可,如"查看项目"、"编辑任务"等
- **项目成员授权(Project User Role)**: 用户在特定项目中的角色分配

### 2.2 权限模型关系图

```
用户 (User)
    ├── 系统级角色 (System Roles via user_roles)
    │   └── 角色权限 (Role Permissions)
    │       └── 权限 (Permissions)
    └── 项目级角色 (Project Roles via project_user_roles)
        └── 角色权限 (Role Permissions)
            └── 权限 (Permissions)
```

### 2.3 两级权限体系

#### 2.3.1 系统级权限
系统级权限控制用户对整个系统的访问和操作能力:
- **老板角色**: 拥有所有项目的只读权限,可查看项目概览、统计数据和报告
- **系统管理员**: 拥有系统配置、用户管理、全局设置等权限

#### 2.3.2 项目级权限
项目级权限控制用户对特定项目的访问和操作能力:
- **项目管理员**: 对特定项目拥有完全控制权
- **项目经理**: 对特定项目拥有管理权限,但不能删除项目
- **团队成员**: 对特定项目拥有有限的操作权限
- **项目观察者**: 对特定项目拥有只读权限

## 3. 数据模型设计

### 3.1 用户表 (users)

存储系统用户的基本信息。

| 字段名 | 类型 | 说明 | 约束 |
|--------|------|------|------|
| id | BIGINT | 用户ID | 主键,自增 |
| username | VARCHAR(50) | 用户名 | 唯一,非空 |
| email | VARCHAR(100) | 电子邮箱 | 唯一,非空 |
| password_hash | VARCHAR(255) | 密码哈希值 | 非空 |
| full_name | VARCHAR(100) | 用户全名 | 非空 |
| avatar_url | VARCHAR(500) | 头像URL | 可空 |
| phone | VARCHAR(20) | 联系电话 | 可空 |
| status | VARCHAR(20) | 账户状态 | 非空,默认'active' |
| last_login_at | TIMESTAMP | 最后登录时间 | 可空 |
| created_at | TIMESTAMP | 创建时间 | 非空,默认当前时间 |
| updated_at | TIMESTAMP | 更新时间 | 非空,自动更新 |
| created_by | BIGINT | 创建人ID | 可空 |
| updated_by | BIGINT | 更新人ID | 可空 |

**索引**:
- 主键: `id`
- 唯一索引: `username`, `email`
- 普通索引: `status`

### 3.2 角色表 (roles)

定义系统中的各种角色。

| 字段名 | 类型 | 说明 | 约束 |
|--------|------|------|------|
| id | BIGINT | 角色ID | 主键,自增 |
| name | VARCHAR(50) | 角色名称 | 唯一,非空 |
| code | VARCHAR(50) | 角色代码 | 唯一,非空 |
| description | TEXT | 角色描述 | 可空 |
| role_type | VARCHAR(20) | 角色类型 | 非空 |
| is_system | BOOLEAN | 是否系统角色 | 非空,默认false |
| status | VARCHAR(20) | 状态 | 非空,默认'active' |
| created_at | TIMESTAMP | 创建时间 | 非空,默认当前时间 |
| updated_at | TIMESTAMP | 更新时间 | 非空,自动更新 |
| created_by | BIGINT | 创建人ID | 可空 |
| updated_by | BIGINT | 更新人ID | 可空 |

**角色类型(role_type)**:
- `SYSTEM`: 系统级角色(如老板、系统管理员)
- `PROJECT`: 项目级角色(如项目管理员、团队成员)

**索引**:
- 主键: `id`
- 唯一索引: `name`, `code`
- 普通索引: `role_type`, `status`

### 3.3 权限表 (permissions)

定义系统中的所有权限点。

| 字段名 | 类型 | 说明 | 约束 |
|--------|------|------|------|
| id | BIGINT | 权限ID | 主键,自增 |
| name | VARCHAR(100) | 权限名称 | 唯一,非空 |
| code | VARCHAR(100) | 权限代码 | 唯一,非空 |
| description | TEXT | 权限描述 | 可空 |
| resource | VARCHAR(50) | 资源类型 | 非空 |
| action | VARCHAR(50) | 操作类型 | 非空 |
| scope | VARCHAR(20) | 权限范围 | 非空 |
| is_system | BOOLEAN | 是否系统权限 | 非空,默认false |
| status | VARCHAR(20) | 状态 | 非空,默认'active' |
| created_at | TIMESTAMP | 创建时间 | 非空,默认当前时间 |
| updated_at | TIMESTAMP | 更新时间 | 非空,自动更新 |
| created_by | BIGINT | 创建人ID | 可空 |
| updated_by | BIGINT | 更新人ID | 可空 |

**资源类型(resource)** 示例:
- `PROJECT`: 项目
- `TASK`: 任务
- `USER`: 用户
- `TEAM`: 团队
- `DOCUMENT`: 文档
- `REPORT`: 报告

**操作类型(action)** 示例:
- `VIEW`: 查看
- `CREATE`: 创建
- `UPDATE`: 更新
- `DELETE`: 删除
- `MANAGE`: 管理
- `ASSIGN`: 分配

**权限范围(scope)**:
- `SYSTEM`: 系统级权限
- `PROJECT`: 项目级权限

**索引**:
- 主键: `id`
- 唯一索引: `code`
- 复合索引: `(resource, action)`, `(scope, status)`

### 3.4 角色权限关联表 (role_permissions)

关联角色和权限的多对多关系。

| 字段名 | 类型 | 说明 | 约束 |
|--------|------|------|------|
| id | BIGINT | 关联ID | 主键,自增 |
| role_id | BIGINT | 角色ID | 外键,非空 |
| permission_id | BIGINT | 权限ID | 外键,非空 |
| created_at | TIMESTAMP | 创建时间 | 非空,默认当前时间 |
| created_by | BIGINT | 创建人ID | 可空 |

**外键约束**:
- `role_id` → `roles(id)` ON DELETE CASCADE
- `permission_id` → `permissions(id)` ON DELETE CASCADE

**索引**:
- 主键: `id`
- 唯一索引: `(role_id, permission_id)`
- 普通索引: `role_id`, `permission_id`

### 3.5 用户角色关联表 (user_roles)

关联用户和系统级角色。

| 字段名 | 类型 | 说明 | 约束 |
|--------|------|------|------|
| id | BIGINT | 关联ID | 主键,自增 |
| user_id | BIGINT | 用户ID | 外键,非空 |
| role_id | BIGINT | 角色ID | 外键,非空 |
| assigned_at | TIMESTAMP | 分配时间 | 非空,默认当前时间 |
| assigned_by | BIGINT | 分配人ID | 可空 |
| expires_at | TIMESTAMP | 过期时间 | 可空 |
| status | VARCHAR(20) | 状态 | 非空,默认'active' |
| created_at | TIMESTAMP | 创建时间 | 非空,默认当前时间 |
| updated_at | TIMESTAMP | 更新时间 | 非空,自动更新 |

**外键约束**:
- `user_id` → `users(id)` ON DELETE CASCADE
- `role_id` → `roles(id)` ON DELETE CASCADE
- `assigned_by` → `users(id)` ON DELETE SET NULL

**索引**:
- 主键: `id`
- 唯一索引: `(user_id, role_id)`
- 普通索引: `user_id`, `role_id`, `status`

### 3.6 项目表 (projects)

存储项目基本信息(简化版,仅用于权限关联)。

| 字段名 | 类型 | 说明 | 约束 |
|--------|------|------|------|
| id | BIGINT | 项目ID | 主键,自增 |
| name | VARCHAR(200) | 项目名称 | 非空 |
| code | VARCHAR(50) | 项目代码 | 唯一,非空 |
| description | TEXT | 项目描述 | 可空 |
| status | VARCHAR(20) | 项目状态 | 非空,默认'planned' |
| start_date | DATE | 开始日期 | 可空 |
| end_date | DATE | 结束日期 | 可空 |
| created_at | TIMESTAMP | 创建时间 | 非空,默认当前时间 |
| updated_at | TIMESTAMP | 更新时间 | 非空,自动更新 |
| created_by | BIGINT | 创建人ID | 可空 |
| updated_by | BIGINT | 更新人ID | 可空 |

**项目状态(status)**:
- `planned`: 计划中
- `in_progress`: 进行中
- `paused`: 暂停
- `delayed`: 延期
- `completed`: 已完成
- `archived`: 已归档

**索引**:
- 主键: `id`
- 唯一索引: `code`
- 普通索引: `status`, `start_date`, `end_date`

### 3.7 项目用户角色关联表 (project_user_roles)

关联用户、项目和项目级角色,实现项目级别的权限控制。

| 字段名 | 类型 | 说明 | 约束 |
|--------|------|------|------|
| id | BIGINT | 关联ID | 主键,自增 |
| project_id | BIGINT | 项目ID | 外键,非空 |
| user_id | BIGINT | 用户ID | 外键,非空 |
| role_id | BIGINT | 角色ID | 外键,非空 |
| assigned_at | TIMESTAMP | 分配时间 | 非空,默认当前时间 |
| assigned_by | BIGINT | 分配人ID | 可空 |
| expires_at | TIMESTAMP | 过期时间 | 可空 |
| status | VARCHAR(20) | 状态 | 非空,默认'active' |
| created_at | TIMESTAMP | 创建时间 | 非空,默认当前时间 |
| updated_at | TIMESTAMP | 更新时间 | 非空,自动更新 |

**外键约束**:
- `project_id` → `projects(id)` ON DELETE CASCADE
- `user_id` → `users(id)` ON DELETE CASCADE
- `role_id` → `roles(id)` ON DELETE CASCADE
- `assigned_by` → `users(id)` ON DELETE SET NULL

**索引**:
- 主键: `id`
- 唯一索引: `(project_id, user_id, role_id)`
- 普通索引: `project_id`, `user_id`, `role_id`, `status`
- 复合索引: `(project_id, user_id)`, `(user_id, status)`

## 4. 预定义角色与权限

### 4.1 系统级角色

#### 4.1.1 老板角色 (BOSS)
**角色代码**: `ROLE_BOSS`  
**角色类型**: `SYSTEM`  
**权限清单**:
- `PROJECT:VIEW:SYSTEM` - 查看所有项目
- `PROJECT:VIEW_OVERVIEW:SYSTEM` - 查看项目概览
- `PROJECT:VIEW_STATS:SYSTEM` - 查看项目统计
- `REPORT:VIEW:SYSTEM` - 查看报告
- `REPORT:EXPORT:SYSTEM` - 导出报告
- `DASHBOARD:VIEW:SYSTEM` - 查看仪表板

#### 4.1.2 系统管理员角色 (SYSTEM_ADMIN)
**角色代码**: `ROLE_SYSTEM_ADMIN`  
**角色类型**: `SYSTEM`  
**权限清单**:
- 所有老板角色的权限
- `USER:VIEW:SYSTEM` - 查看用户
- `USER:CREATE:SYSTEM` - 创建用户
- `USER:UPDATE:SYSTEM` - 更新用户
- `USER:DELETE:SYSTEM` - 删除用户
- `USER:MANAGE:SYSTEM` - 管理用户
- `ROLE:VIEW:SYSTEM` - 查看角色
- `ROLE:CREATE:SYSTEM` - 创建角色
- `ROLE:UPDATE:SYSTEM` - 更新角色
- `ROLE:DELETE:SYSTEM` - 删除角色
- `ROLE:MANAGE:SYSTEM` - 管理角色
- `PERMISSION:VIEW:SYSTEM` - 查看权限
- `PERMISSION:MANAGE:SYSTEM` - 管理权限
- `SYSTEM:CONFIGURE:SYSTEM` - 系统配置

### 4.2 项目级角色

#### 4.2.1 项目管理员角色 (PROJECT_ADMIN)
**角色代码**: `ROLE_PROJECT_ADMIN`  
**角色类型**: `PROJECT`  
**权限清单**:
- `PROJECT:VIEW:PROJECT` - 查看项目
- `PROJECT:UPDATE:PROJECT` - 更新项目
- `PROJECT:DELETE:PROJECT` - 删除项目
- `PROJECT:MANAGE:PROJECT` - 管理项目
- `TASK:VIEW:PROJECT` - 查看任务
- `TASK:CREATE:PROJECT` - 创建任务
- `TASK:UPDATE:PROJECT` - 更新任务
- `TASK:DELETE:PROJECT` - 删除任务
- `TASK:ASSIGN:PROJECT` - 分配任务
- `TEAM:VIEW:PROJECT` - 查看团队
- `TEAM:MANAGE:PROJECT` - 管理团队成员
- `DOCUMENT:VIEW:PROJECT` - 查看文档
- `DOCUMENT:CREATE:PROJECT` - 创建文档
- `DOCUMENT:UPDATE:PROJECT` - 更新文档
- `DOCUMENT:DELETE:PROJECT` - 删除文档
- `REPORT:VIEW:PROJECT` - 查看报告
- `REPORT:CREATE:PROJECT` - 创建报告
- `REPORT:EXPORT:PROJECT` - 导出报告

#### 4.2.2 项目经理角色 (PROJECT_MANAGER)
**角色代码**: `ROLE_PROJECT_MANAGER`  
**角色类型**: `PROJECT`  
**权限清单**:
- `PROJECT:VIEW:PROJECT` - 查看项目
- `PROJECT:UPDATE:PROJECT` - 更新项目
- `TASK:VIEW:PROJECT` - 查看任务
- `TASK:CREATE:PROJECT` - 创建任务
- `TASK:UPDATE:PROJECT` - 更新任务
- `TASK:DELETE:PROJECT` - 删除任务
- `TASK:ASSIGN:PROJECT` - 分配任务
- `TEAM:VIEW:PROJECT` - 查看团队
- `DOCUMENT:VIEW:PROJECT` - 查看文档
- `DOCUMENT:CREATE:PROJECT` - 创建文档
- `DOCUMENT:UPDATE:PROJECT` - 更新文档
- `REPORT:VIEW:PROJECT` - 查看报告
- `REPORT:CREATE:PROJECT` - 创建报告

#### 4.2.3 团队成员角色 (TEAM_MEMBER)
**角色代码**: `ROLE_TEAM_MEMBER`  
**角色类型**: `PROJECT`  
**权限清单**:
- `PROJECT:VIEW:PROJECT` - 查看项目
- `TASK:VIEW:PROJECT` - 查看任务
- `TASK:UPDATE:PROJECT` - 更新任务(仅限分配给自己的任务)
- `DOCUMENT:VIEW:PROJECT` - 查看文档
- `REPORT:VIEW:PROJECT` - 查看报告

#### 4.2.4 项目观察者角色 (PROJECT_OBSERVER)
**角色代码**: `ROLE_PROJECT_OBSERVER`  
**角色类型**: `PROJECT`  
**权限清单**:
- `PROJECT:VIEW:PROJECT` - 查看项目
- `TASK:VIEW:PROJECT` - 查看任务
- `DOCUMENT:VIEW:PROJECT` - 查看文档
- `REPORT:VIEW:PROJECT` - 查看报告

## 5. 权限验证流程

### 5.1 系统级权限验证

```
用户请求 → 身份认证 → 获取用户系统角色 → 获取角色权限 → 权限匹配 → 允许/拒绝访问
```

**验证步骤**:
1. 验证用户身份(JWT Token 或 Session)
2. 从 `user_roles` 表查询用户的系统级角色
3. 从 `role_permissions` 表查询角色关联的权限
4. 检查请求的操作是否在权限列表中
5. 返回验证结果

### 5.2 项目级权限验证

```
用户请求 → 身份认证 → 识别目标项目 → 获取用户在项目中的角色 → 获取角色权限 → 权限匹配 → 允许/拒绝访问
```

**验证步骤**:
1. 验证用户身份(JWT Token 或 Session)
2. 从请求中识别目标项目ID
3. 从 `project_user_roles` 表查询用户在该项目中的角色
4. 从 `role_permissions` 表查询角色关联的权限
5. 检查请求的操作是否在权限列表中
6. 返回验证结果

### 5.3 组合权限验证

对于某些操作,需要同时验证系统级和项目级权限:

```
用户请求 → 身份认证 → 系统级权限验证 → 项目级权限验证 → 权限合并 → 允许/拒绝访问
```

**规则**:
- 系统管理员拥有所有项目的所有权限
- 老板拥有所有项目的查看权限
- 项目级权限仅在特定项目内有效
- 权限采用"或"逻辑,满足任一条件即可

## 6. 安全考虑

### 6.1 密码安全
- 使用强哈希算法(如 bcrypt, Argon2)存储密码
- 强制密码复杂度要求
- 支持密码过期和定期更换策略

### 6.2 会话管理
- 使用安全的会话令牌(JWT 或加密的 Session ID)
- 设置合理的会话超时时间
- 支持单点登录(SSO)和多因素认证(MFA)

### 6.3 审计日志
- 记录所有关键操作的审计日志
- 审计日志包含:操作人、操作时间、操作类型、操作对象、操作结果
- 定期归档和备份审计日志

### 6.4 数据隔离
- 项目数据严格按项目隔离
- 用户只能访问被授权的项目数据
- 数据查询时必须包含项目ID过滤条件

### 6.5 防护措施
- 防止SQL注入:使用参数化查询
- 防止XSS攻击:对输出进行转义
- 防止CSRF攻击:使用CSRF Token
- 实施访问频率限制,防止暴力破解

## 7. 扩展性设计

### 7.1 自定义角色
系统支持创建自定义角色:
- 管理员可以创建新的项目级角色
- 自定义角色可以选择性地分配权限
- 系统角色不允许修改和删除

### 7.2 动态权限
支持在运行时动态添加新权限:
- 新功能开发时可添加新的权限点
- 权限采用资源+操作的组合方式,易于扩展
- 支持权限的层级和继承关系

### 7.3 多租户支持
预留多租户架构的扩展空间:
- 在表中添加 `tenant_id` 字段
- 实现租户级别的数据隔离
- 支持租户级别的角色和权限定制

## 8. 实施建议

### 8.1 初始化步骤
1. 创建数据库表结构(`schema.sql`)
2. 初始化预定义角色和权限(`data.sql`)
3. 创建系统管理员账户
4. 配置老板账户

### 8.2 开发规范
- 在代码中使用权限代码(如 `PROJECT:VIEW`)进行权限验证
- 权限验证应在业务逻辑层统一处理
- 使用装饰器或中间件简化权限验证代码
- 权限变更需要经过审核流程

### 8.3 测试要点
- 测试各角色的权限边界
- 测试权限的正确授予和回收
- 测试权限过期机制
- 测试跨项目访问的隔离性
- 进行安全渗透测试

## 9. 数据库表关系图

```
┌─────────────┐         ┌─────────────┐         ┌─────────────┐
│   users     │         │    roles    │         │ permissions │
│             │         │             │         │             │
│ id (PK)     │         │ id (PK)     │         │ id (PK)     │
│ username    │         │ name        │         │ name        │
│ email       │         │ code        │         │ code        │
│ ...         │         │ role_type   │         │ resource    │
└─────────────┘         └─────────────┘         │ action      │
       │                       │                 │ scope       │
       │                       │                 └─────────────┘
       │                       │                        │
       │                       └───────┬────────────────┘
       │                               │
       │                      ┌────────▼─────────┐
       │                      │ role_permissions │
       │                      │                  │
       │                      │ id (PK)          │
       │                      │ role_id (FK)     │
       │                      │ permission_id(FK)│
       │                      └──────────────────┘
       │                               │
       ├───────────┬───────────────────┘
       │           │
       │           │
┌──────▼──────┐   │         ┌─────────────┐
│ user_roles  │   │         │  projects   │
│             │   │         │             │
│ id (PK)     │   │         │ id (PK)     │
│ user_id(FK) │   │         │ name        │
│ role_id(FK) │   │         │ code        │
└─────────────┘   │         │ status      │
                  │         └─────────────┘
                  │                │
                  │                │
                  │         ┌──────▼────────────────┐
                  │         │ project_user_roles    │
                  │         │                       │
                  │         │ id (PK)               │
                  └─────────┤ user_id (FK)          │
                            │ role_id (FK)          │
                            │ project_id (FK)       │
                            └───────────────────────┘
```

## 10. 版本历史

| 版本 | 日期 | 修改内容 | 修改人 |
|------|------|----------|--------|
| 1.0 | 2024 | 初始版本创建 | 项目组 |

---

**文档说明**:
本文档描述了双界面项目管理系统的 RBAC 权限设计方案,包括数据模型、角色定义、权限清单和实施建议。本文档将作为数据库设计和权限系统开发的基础依据。
