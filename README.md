# 双界面项目管理系统

一个面向企业决策层和执行层的双界面项目管理系统,提供项目概览和详细管理功能。

## 项目简介

本系统专为企业项目管理设计,提供两个独立的用户界面:

- **老板界面**: 为企业决策层提供高层次的项目概览和决策支持
- **管理员界面**: 为项目执行层提供详细的项目管理和操作功能

系统采用基于角色的访问控制(RBAC)模型,实现细粒度的权限管理和访问控制。

## 文档结构

```
project-management/
├── docs/
│   ├── requirements.md           # 业务需求文档
│   └── rbac-design.md            # RBAC 权限设计说明
├── db/
│   ├── schema.sql                # 数据库架构(完整版)
│   ├── data.sql                  # 初始化数据(完整版)
│   ├── flyway.conf               # Flyway 配置文件
│   └── migrations/               # Flyway 迁移脚本目录
│       ├── V1__create_schema.sql     # 创建数据库表结构
│       └── V2__insert_initial_data.sql   # 插入初始数据
└── README.md                     # 项目说明文档
```

## 数据库设计

### 数据库架构

系统数据库采用 RBAC 权限模型设计,包含以下核心表:

#### 核心表结构

1. **用户表 (users)**: 存储系统用户基本信息
2. **角色表 (roles)**: 定义系统角色(系统级和项目级)
3. **权限表 (permissions)**: 定义所有权限点
4. **角色权限关联表 (role_permissions)**: 角色和权限的多对多关系
5. **用户角色关联表 (user_roles)**: 用户和系统级角色的关联
6. **项目表 (projects)**: 存储项目基本信息
7. **项目用户角色关联表 (project_user_roles)**: 用户在项目中的角色分配
8. **审计日志表 (audit_logs)**: 记录系统关键操作
9. **会话表 (sessions)**: 存储用户会话信息

### 预定义角色

#### 系统级角色

- **老板 (ROLE_BOSS)**: 拥有所有项目的查看权限
- **系统管理员 (ROLE_SYSTEM_ADMIN)**: 拥有完整的系统管理权限

#### 项目级角色

- **项目管理员 (ROLE_PROJECT_ADMIN)**: 对项目拥有完全控制权
- **项目经理 (ROLE_PROJECT_MANAGER)**: 负责项目日常管理和协调
- **团队成员 (ROLE_TEAM_MEMBER)**: 可查看项目信息和更新分配的任务
- **项目观察者 (ROLE_PROJECT_OBSERVER)**: 只能查看项目相关信息

### 示例数据

系统初始化时会创建以下示例用户(默认密码均为 `password123`):

| 用户名 | 角色 | 邮箱 | 说明 |
|--------|------|------|------|
| admin | 系统管理员 | admin@example.com | 系统管理员账户 |
| boss | 老板 | boss@example.com | 企业决策层账户 |
| project_admin | 项目管理员 | padmin@example.com | 项目管理员账户 |
| manager | 项目经理 | manager@example.com | 项目经理账户 |
| member | 团队成员 | member@example.com | 团队成员账户 |

系统还会创建 5 个示例项目,展示不同的项目状态(计划中、进行中、延期、已完成)。

## 数据库初始化

### 前置要求

- MySQL 5.7+ 或 MariaDB 10.3+
- 数据库管理工具(MySQL Workbench, Navicat, DBeaver 等)或命令行工具

### 方法一: 使用完整脚本(推荐快速部署)

1. **创建数据库**

```bash
mysql -u root -p -e "CREATE DATABASE IF NOT EXISTS project_management CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;"
```

2. **执行架构脚本**

```bash
mysql -u root -p project_management < db/schema.sql
```

3. **执行初始化数据脚本**

```bash
mysql -u root -p project_management < db/data.sql
```

### 方法二: 使用 Flyway 迁移(推荐生产环境)

Flyway 是一个开源的数据库迁移工具,支持版本化管理和自动化迁移。

#### 安装 Flyway

**macOS:**
```bash
brew install flyway
```

**Linux:**
```bash
wget -qO- https://repo1.maven.org/maven2/org/flywaydb/flyway-commandline/9.22.0/flyway-commandline-9.22.0-linux-x64.tar.gz | tar xvz && sudo ln -s `pwd`/flyway-9.22.0/flyway /usr/local/bin
```

**Windows:**
下载 Flyway 并解压到指定目录,然后添加到系统 PATH。

#### 配置 Flyway

1. **编辑配置文件**

编辑 `db/flyway.conf` 文件,修改数据库连接信息:

```properties
flyway.url=jdbc:mysql://localhost:3306/project_management?useUnicode=true&characterEncoding=utf8mb4&useSSL=false&serverTimezone=Asia/Shanghai
flyway.user=root
flyway.password=your_password
```

2. **创建数据库**

```bash
mysql -u root -p -e "CREATE DATABASE IF NOT EXISTS project_management CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;"
```

3. **执行迁移**

```bash
cd db
flyway -configFiles=flyway.conf migrate
```

#### Flyway 常用命令

```bash
# 查看迁移状态
flyway -configFiles=flyway.conf info

# 验证迁移
flyway -configFiles=flyway.conf validate

# 清理数据库(慎用,会删除所有数据)
flyway -configFiles=flyway.conf clean

# 修复迁移记录
flyway -configFiles=flyway.conf repair
```

### 方法三: 使用数据库管理工具

1. 使用数据库管理工具(如 MySQL Workbench)连接到 MySQL 服务器
2. 创建数据库 `project_management`,字符集设置为 `utf8mb4`
3. 依次执行以下脚本:
   - `db/schema.sql`: 创建表结构
   - `db/data.sql`: 插入初始数据

### 验证安装

执行以下 SQL 查询验证数据初始化是否成功:

```sql
-- 验证角色表
SELECT COUNT(*) AS role_count FROM roles;
-- 应返回: 6

-- 验证权限表
SELECT COUNT(*) AS permission_count FROM permissions;
-- 应返回: 46

-- 验证用户表
SELECT COUNT(*) AS user_count FROM users;
-- 应返回: 5

-- 验证项目表
SELECT COUNT(*) AS project_count FROM projects;
-- 应返回: 5

-- 验证角色权限关联
SELECT r.name AS role_name, COUNT(rp.permission_id) AS permission_count
FROM roles r
LEFT JOIN role_permissions rp ON r.id = rp.role_id
GROUP BY r.id, r.name
ORDER BY r.id;
```

## 权限系统说明

### 权限代码格式

权限代码采用三段式格式: `RESOURCE:ACTION:SCOPE`

- **RESOURCE**: 资源类型(PROJECT, TASK, USER, TEAM, DOCUMENT, REPORT 等)
- **ACTION**: 操作类型(VIEW, CREATE, UPDATE, DELETE, MANAGE, ASSIGN 等)
- **SCOPE**: 权限范围(SYSTEM-系统级, PROJECT-项目级)

示例:
- `PROJECT:VIEW:SYSTEM`: 查看系统中所有项目
- `TASK:UPDATE:PROJECT`: 更新项目任务
- `USER:MANAGE:SYSTEM`: 管理系统用户

### 权限验证流程

#### 系统级权限验证
```
用户请求 → 身份认证 → 获取用户系统角色 → 获取角色权限 → 权限匹配 → 允许/拒绝访问
```

#### 项目级权限验证
```
用户请求 → 身份认证 → 识别目标项目 → 获取用户在项目中的角色 → 获取角色权限 → 权限匹配 → 允许/拒绝访问
```

### 权限规则

- 系统管理员拥有所有项目的所有权限
- 老板拥有所有项目的查看权限
- 项目级权限仅在特定项目内有效
- 权限采用"或"逻辑,满足任一条件即可

## 安全注意事项

### 密码安全

⚠️ **重要**: 示例数据中的默认密码仅供开发和测试使用,生产环境部署前必须修改!

1. **修改默认密码**

```sql
-- 修改用户密码(需要使用 bcrypt 哈希)
UPDATE users SET password_hash = '新的bcrypt哈希值' WHERE username = 'admin';
```

2. **密码哈希生成**

使用 bcrypt 或 Argon2 等安全哈希算法生成密码哈希:

```bash
# 使用 Node.js bcrypt
npm install -g bcrypt-cli
bcrypt-cli hash "your_secure_password" 10

# 使用 Python bcrypt
python -c "import bcrypt; print(bcrypt.hashpw(b'your_secure_password', bcrypt.gensalt()).decode())"
```

### 数据库安全

1. **限制数据库访问**
   - 使用强密码
   - 限制远程访问
   - 定期更新数据库软件

2. **定期备份**
   ```bash
   # 备份数据库
   mysqldump -u root -p project_management > backup_$(date +%Y%m%d_%H%M%S).sql
   
   # 恢复数据库
   mysql -u root -p project_management < backup_20240101_120000.sql
   ```

3. **启用审计日志**
   - 系统已内置审计日志表 `audit_logs`
   - 记录所有关键操作以便追溯

### 部署建议

1. **使用环境变量存储敏感信息**
   - 数据库连接字符串
   - 密码和密钥
   - API 密钥

2. **实施访问控制**
   - 启用防火墙
   - 配置 SSL/TLS
   - 实施 IP 白名单

3. **定期安全审查**
   - 审查用户权限
   - 检查审计日志
   - 更新安全补丁

## 数据库表详细说明

### 表特性

所有表均包含以下审计字段:

- `created_at`: 记录创建时间(自动填充)
- `updated_at`: 记录更新时间(自动更新)
- `created_by`: 创建人 ID(外键关联 users 表)
- `updated_by`: 更新人 ID(外键关联 users 表)

### 索引设计

- **主键索引**: 所有表都有自增主键 `id`
- **唯一索引**: 用于保证数据唯一性(如 username, email, code)
- **外键索引**: 自动为外键创建索引,优化关联查询
- **业务索引**: 根据常用查询条件创建(如 status, created_at)
- **复合索引**: 用于多条件查询优化(如 project_id + user_id)

### 外键约束

系统使用外键约束保证数据完整性:

- `ON DELETE CASCADE`: 级联删除(如删除项目时删除相关的项目成员记录)
- `ON DELETE SET NULL`: 设置为 NULL(如删除用户时保留审计记录但清空用户引用)

## 扩展性

### 添加自定义角色

```sql
-- 创建自定义项目级角色
INSERT INTO roles (name, code, description, role_type, is_system, status)
VALUES ('高级开发者', 'ROLE_SENIOR_DEVELOPER', '高级开发者角色', 'PROJECT', 0, 'active');

-- 为自定义角色分配权限
INSERT INTO role_permissions (role_id, permission_id)
SELECT (SELECT id FROM roles WHERE code = 'ROLE_SENIOR_DEVELOPER'), id
FROM permissions
WHERE code IN ('PROJECT:VIEW:PROJECT', 'TASK:VIEW:PROJECT', 'TASK:UPDATE:PROJECT');
```

### 添加新权限

```sql
-- 添加新权限
INSERT INTO permissions (name, code, description, resource, action, scope, is_system, status)
VALUES ('导出任务', 'TASK:EXPORT:PROJECT', '导出项目任务数据', 'TASK', 'EXPORT', 'PROJECT', 0, 'active');

-- 将新权限分配给角色
INSERT INTO role_permissions (role_id, permission_id)
VALUES ((SELECT id FROM roles WHERE code = 'ROLE_PROJECT_MANAGER'),
        (SELECT id FROM permissions WHERE code = 'TASK:EXPORT:PROJECT'));
```

## 技术栈建议

虽然本项目当前处于业务需求和数据库设计阶段,以下是推荐的技术栈:

### 后端
- **语言**: Java (Spring Boot) / Node.js (Express) / Python (Django/FastAPI)
- **数据库**: MySQL 8.0+ / MariaDB 10.5+
- **缓存**: Redis
- **认证**: JWT / OAuth 2.0

### 前端
- **框架**: Vue.js 3 / React
- **UI 组件库**: Element Plus / Ant Design
- **图表**: ECharts / Chart.js
- **甘特图**: dhtmlx-gantt / frappe-gantt

### 运维
- **容器化**: Docker / Docker Compose
- **CI/CD**: GitLab CI / GitHub Actions
- **监控**: Prometheus + Grafana

## 开发路线图

- [x] 业务需求分析
- [x] RBAC 权限设计
- [x] 数据库架构设计
- [ ] 后端 API 开发
- [ ] 老板界面开发
- [ ] 管理员界面开发
- [ ] 测试与优化
- [ ] 部署与上线

## 许可证

待定

## 联系方式

如有问题或建议,请联系项目组。

---

**更新时间**: 2024  
**版本**: 1.0
