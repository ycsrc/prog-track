# 数据库初始化指南

本目录包含双界面项目管理系统的数据库架构和初始化脚本。

## 目录结构

```
db/
├── schema.sql                    # 完整数据库架构(包含所有表结构)
├── data.sql                      # 初始化数据(角色、权限、示例用户和项目)
├── flyway.conf                   # Flyway 配置文件
├── liquibase.properties          # Liquibase 配置文件
├── changelog-master.xml          # Liquibase 主变更日志
├── migrations/                   # 迁移脚本目录
│   ├── V1__create_schema.sql     # 创建表结构
│   └── V2__insert_initial_data.sql  # 插入初始数据
└── README.md                     # 本文件
```

## 快速开始

### 方法一: 直接执行 SQL 脚本(最简单)

```bash
# 1. 创建数据库
mysql -u root -p -e "CREATE DATABASE IF NOT EXISTS project_management CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;"

# 2. 执行架构脚本
mysql -u root -p project_management < schema.sql

# 3. 执行初始化数据脚本
mysql -u root -p project_management < data.sql
```

### 方法二: 使用 Flyway(推荐用于生产环境)

```bash
# 1. 安装 Flyway
brew install flyway  # macOS
# 或从 https://flywaydb.org/download 下载

# 2. 创建数据库
mysql -u root -p -e "CREATE DATABASE IF NOT EXISTS project_management CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;"

# 3. 配置数据库连接
# 编辑 flyway.conf 文件,修改数据库连接信息

# 4. 执行迁移
cd db
flyway -configFiles=flyway.conf migrate

# 5. 查看迁移状态
flyway -configFiles=flyway.conf info
```

### 方法三: 使用 Liquibase(可选)

```bash
# 1. 安装 Liquibase
brew install liquibase  # macOS
# 或从 https://www.liquibase.org/download 下载

# 2. 下载 MySQL JDBC 驱动
# 下载 mysql-connector-java 并放入 lib/ 目录

# 3. 创建数据库
mysql -u root -p -e "CREATE DATABASE IF NOT EXISTS project_management CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;"

# 4. 配置数据库连接
# 编辑 liquibase.properties 文件,修改数据库连接信息

# 5. 执行更新
liquibase --defaults-file=liquibase.properties update

# 6. 查看状态
liquibase --defaults-file=liquibase.properties status
```

## 数据库表说明

### 核心表

| 表名 | 说明 | 记录数(初始) |
|------|------|--------------|
| users | 用户表 | 5 |
| roles | 角色表 | 6 |
| permissions | 权限表 | 46 |
| role_permissions | 角色权限关联表 | ~150 |
| user_roles | 用户角色关联表 | 2 |
| projects | 项目表 | 5 |
| project_user_roles | 项目用户角色关联表 | 8 |
| audit_logs | 审计日志表 | 4 |
| sessions | 会话表 | 0 |

### 表关系

```
users ──┬── user_roles ──── roles ──── role_permissions ──── permissions
        │
        └── project_user_roles ──┬── roles
                                 │
                                 └── projects
```

## 默认用户

所有默认用户密码均为: `password123` (⚠️ 生产环境请务必修改!)

| 用户名 | 角色 | 邮箱 | 权限说明 |
|--------|------|------|----------|
| admin | 系统管理员 | admin@example.com | 完整的系统管理权限 |
| boss | 老板 | boss@example.com | 所有项目的查看权限 |
| project_admin | 项目管理员 | padmin@example.com | 项目1、2 的完整管理权限 |
| manager | 项目经理 | manager@example.com | 项目1、3 的管理权限 |
| member | 团队成员 | member@example.com | 项目1、2、4 的基本访问权限 |

## 示例项目

| 项目名称 | 代码 | 状态 | 进度 |
|---------|------|------|------|
| 双界面项目管理系统 | PM-2024-001 | 进行中 | 35.5% |
| 企业门户网站升级 | PM-2024-002 | 进行中 | 60.0% |
| 移动应用开发 | PM-2024-003 | 计划中 | 0.0% |
| 数据分析平台 | PM-2024-004 | 延期 | 45.0% |
| 客户服务系统优化 | PM-2024-005 | 已完成 | 100.0% |

## 验证安装

执行以下 SQL 查询验证数据库初始化是否成功:

```sql
-- 检查表是否创建
SHOW TABLES;

-- 检查角色数量
SELECT COUNT(*) AS role_count FROM roles;
-- 预期结果: 6

-- 检查权限数量
SELECT COUNT(*) AS permission_count FROM permissions;
-- 预期结果: 46

-- 检查用户数量
SELECT COUNT(*) AS user_count FROM users;
-- 预期结果: 5

-- 检查项目数量
SELECT COUNT(*) AS project_count FROM projects;
-- 预期结果: 5

-- 查看角色权限分配情况
SELECT r.name AS role_name, COUNT(rp.permission_id) AS permission_count
FROM roles r
LEFT JOIN role_permissions rp ON r.id = rp.role_id
GROUP BY r.id, r.name
ORDER BY r.id;
```

## 常见问题

### Q: 如何修改默认密码?

A: 使用 bcrypt 生成新的密码哈希,然后更新数据库:

```sql
UPDATE users SET password_hash = '新的bcrypt哈希值' WHERE username = 'admin';
```

生成 bcrypt 哈希:

```bash
# 使用 Python
python -c "import bcrypt; print(bcrypt.hashpw(b'your_password', bcrypt.gensalt()).decode())"

# 使用 Node.js
npm install -g bcrypt-cli
bcrypt-cli hash "your_password" 10
```

### Q: 如何重置数据库?

A: 删除数据库并重新执行初始化脚本:

```bash
mysql -u root -p -e "DROP DATABASE IF EXISTS project_management;"
mysql -u root -p -e "CREATE DATABASE project_management CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;"
mysql -u root -p project_management < schema.sql
mysql -u root -p project_management < data.sql
```

### Q: 如何备份数据库?

A: 使用 mysqldump:

```bash
# 备份
mysqldump -u root -p project_management > backup_$(date +%Y%m%d_%H%M%S).sql

# 恢复
mysql -u root -p project_management < backup_20240101_120000.sql
```

### Q: 支持其他数据库吗?

A: 当前脚本针对 MySQL 8.0+ / MariaDB 10.5+ 优化。如需使用 PostgreSQL 或其他数据库,需要调整 SQL 语法。

### Q: 如何添加新的权限?

A: 插入新权限并分配给角色:

```sql
-- 添加新权限
INSERT INTO permissions (name, code, description, resource, action, scope, is_system, status)
VALUES ('导出任务', 'TASK:EXPORT:PROJECT', '导出项目任务数据', 'TASK', 'EXPORT', 'PROJECT', 0, 'active');

-- 分配给角色
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id FROM roles r, permissions p
WHERE r.code = 'ROLE_PROJECT_MANAGER' AND p.code = 'TASK:EXPORT:PROJECT';
```

## 性能优化建议

### 索引优化

数据库已创建必要的索引,包括:
- 主键索引
- 唯一索引(username, email, code)
- 外键索引
- 业务查询索引(status, created_at)
- 复合索引(project_id + user_id)

### 查询优化

1. **使用索引字段进行查询**
   ```sql
   -- 好: 使用索引字段
   SELECT * FROM projects WHERE status = 'in_progress';
   
   -- 避免: 函数会导致索引失效
   SELECT * FROM projects WHERE UPPER(status) = 'IN_PROGRESS';
   ```

2. **避免 SELECT ***
   ```sql
   -- 好: 只查询需要的字段
   SELECT id, name, status FROM projects;
   
   -- 避免: 查询所有字段
   SELECT * FROM projects;
   ```

3. **使用分页查询**
   ```sql
   SELECT * FROM projects LIMIT 10 OFFSET 0;
   ```

### 定期维护

```sql
-- 分析表
ANALYZE TABLE users, roles, permissions, projects;

-- 优化表
OPTIMIZE TABLE users, roles, permissions, projects;

-- 检查表
CHECK TABLE users, roles, permissions, projects;
```

## 安全建议

1. ✅ 使用强密码
2. ✅ 限制数据库远程访问
3. ✅ 定期备份数据
4. ✅ 启用审计日志
5. ✅ 使用参数化查询防止 SQL 注入
6. ✅ 定期更新数据库软件
7. ✅ 使用环境变量存储敏感信息

## 技术支持

如有问题或建议,请查看主 README 文件或联系项目组。

---

**更新时间**: 2024  
**版本**: 1.0
