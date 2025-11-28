# 快速开始指南

这是双界面项目管理系统数据库的快速安装指南。

## 前置要求

- MySQL 5.7+ 或 MariaDB 10.3+
- 数据库管理工具或命令行访问权限

## 快速安装(5 分钟)

### 第一步: 创建数据库

```bash
mysql -u root -p -e "CREATE DATABASE IF NOT EXISTS project_management CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;"
```

### 第二步: 执行数据库脚本

```bash
# 执行架构脚本(创建所有表)
mysql -u root -p project_management < db/schema.sql

# 执行初始化数据脚本(插入角色、权限和示例数据)
mysql -u root -p project_management < db/data.sql
```

### 第三步: 验证安装

```bash
mysql -u root -p project_management -e "SELECT COUNT(*) AS table_count FROM information_schema.tables WHERE table_schema = 'project_management';"
```

预期输出: 9 个表

## 测试登录

使用以下账户测试系统(密码均为 `password123`):

| 用户名 | 角色 | 用途 |
|--------|------|------|
| boss | 老板 | 测试老板界面 |
| admin | 系统管理员 | 测试管理功能 |
| project_admin | 项目管理员 | 测试项目管理 |

## 完整文档

- [数据库详细说明](db/README.md)
- [RBAC 权限设计](docs/rbac-design.md)
- [业务需求文档](docs/requirements.md)
- [项目 README](README.md)

## 重要提示

⚠️ **默认密码仅供开发测试使用,生产环境部署前请务必修改所有默认密码!**

## 常见问题

**Q: 执行脚本时出现权限错误?**  
A: 确保 MySQL 用户有创建数据库和表的权限。

**Q: 字符集问题?**  
A: 确保数据库和表都使用 `utf8mb4` 字符集。

**Q: 如何重置数据库?**  
A: 执行 `DROP DATABASE project_management;` 然后重新执行安装步骤。

---

遇到问题? 查看 [完整 README](README.md) 或联系项目组。
