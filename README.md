# 双界面项目管理系统 - RBAC模块

## 项目简介

本项目是双界面项目管理系统的RBAC(基于角色的访问控制)模块实现,提供用户、角色、权限的完整管理功能。

## 技术栈

- **框架**: Spring Boot 2.7.18
- **ORM**: MyBatis-Plus 3.5.5
- **对象映射**: MapStruct 1.5.5
- **数据库**: MySQL 8.0
- **API文档**: Knife4j 3.0.3 (Swagger增强)
- **构建工具**: Maven
- **Java版本**: 1.8

## 项目结构

```
src/main/java/com/project/management/
├── entity/                 # 实体类
│   ├── User.java
│   ├── Role.java
│   ├── Permission.java
│   ├── UserRole.java
│   └── RolePermission.java
├── dto/                    # 数据传输对象(请求)
│   ├── UserDTO.java
│   ├── UserUpdateDTO.java
│   ├── RoleDTO.java
│   ├── RoleUpdateDTO.java
│   ├── PermissionDTO.java
│   ├── PermissionUpdateDTO.java
│   ├── AssignRoleDTO.java
│   └── AssignPermissionDTO.java
├── vo/                     # 视图对象(响应)
│   ├── UserVO.java
│   ├── RoleVO.java
│   └── PermissionVO.java
├── mapper/                 # MyBatis-Plus Mapper
│   ├── UserMapper.java
│   ├── RoleMapper.java
│   ├── PermissionMapper.java
│   ├── UserRoleMapper.java
│   └── RolePermissionMapper.java
├── service/                # 服务层
│   ├── IUserService.java
│   ├── IRoleService.java
│   ├── IPermissionService.java
│   └── impl/
│       ├── UserServiceImpl.java
│       ├── RoleServiceImpl.java
│       └── PermissionServiceImpl.java
├── controller/             # 控制器层
│   ├── UserController.java
│   ├── RoleController.java
│   └── PermissionController.java
├── converter/              # MapStruct转换器
│   ├── UserConverter.java
│   ├── RoleConverter.java
│   └── PermissionConverter.java
├── common/                 # 公共类
│   ├── response/           # 统一响应
│   │   ├── Result.java
│   │   ├── ResultCode.java
│   │   └── PageResult.java
│   └── exception/          # 异常处理
│       ├── BusinessException.java
│       └── GlobalExceptionHandler.java
└── config/                 # 配置类
    ├── Knife4jConfig.java
    └── MyBatisPlusConfig.java
```

## 数据库设计

### 主要表结构

1. **sys_user** - 用户表
2. **sys_role** - 角色表
3. **sys_permission** - 权限表
4. **sys_user_role** - 用户角色关联表
5. **sys_role_permission** - 角色权限关联表

详细的SQL脚本见: `src/main/resources/schema.sql`

## 功能特性

### 用户管理
- ✅ 创建用户
- ✅ 更新用户信息
- ✅ 删除用户
- ✅ 查询用户详情
- ✅ 分页查询用户列表
- ✅ 为用户分配角色
- ✅ 用户名唯一性校验
- ✅ 参数校验(邮箱、手机号格式等)

### 角色管理
- ✅ 创建角色
- ✅ 更新角色信息
- ✅ 删除角色(带使用检查)
- ✅ 查询角色详情
- ✅ 分页查询角色列表
- ✅ 查询所有启用角色
- ✅ 为角色分配权限
- ✅ 角色编码唯一性校验

### 权限管理
- ✅ 创建权限
- ✅ 更新权限信息
- ✅ 删除权限(带使用检查)
- ✅ 查询权限详情
- ✅ 分页查询权限列表
- ✅ 查询所有权限
- ✅ 根据用户ID查询权限
- ✅ 权限编码唯一性校验

## 快速开始

### 1. 环境要求

- JDK 1.8+
- Maven 3.6+
- MySQL 8.0+

### 2. 数据库配置

创建数据库:
```sql
CREATE DATABASE project_management DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

执行初始化脚本:
```bash
mysql -u root -p project_management < src/main/resources/schema.sql
```

### 3. 配置文件

修改 `src/main/resources/application.yml` 中的数据库连接信息:
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/project_management?useUnicode=true&characterEncoding=utf-8&useSSL=false&serverTimezone=Asia/Shanghai
    username: root
    password: your_password
```

### 4. 编译运行

```bash
# 编译项目
mvn clean compile

# 运行测试
mvn test

# 打包
mvn clean package

# 运行应用
mvn spring-boot:run
```

### 5. 访问API文档

应用启动后,访问 Knife4j API文档:

```
http://localhost:8080/api/doc.html
```

## API接口

### 用户接口

- `POST /api/user` - 创建用户
- `PUT /api/user` - 更新用户
- `DELETE /api/user/{id}` - 删除用户
- `GET /api/user/{id}` - 查询用户详情
- `GET /api/user/page` - 分页查询用户
- `POST /api/user/assign-roles` - 分配角色

### 角色接口

- `POST /api/role` - 创建角色
- `PUT /api/role` - 更新角色
- `DELETE /api/role/{id}` - 删除角色
- `GET /api/role/{id}` - 查询角色详情
- `GET /api/role/page` - 分页查询角色
- `GET /api/role/all` - 查询所有角色
- `POST /api/role/assign-permissions` - 分配权限

### 权限接口

- `POST /api/permission` - 创建权限
- `PUT /api/permission` - 更新权限
- `DELETE /api/permission/{id}` - 删除权限
- `GET /api/permission/{id}` - 查询权限详情
- `GET /api/permission/page` - 分页查询权限
- `GET /api/permission/all` - 查询所有权限
- `GET /api/permission/user/{userId}` - 查询用户权限

## 统一响应格式

### 成功响应

```json
{
  "code": 200,
  "message": "操作成功",
  "data": {},
  "timestamp": 1234567890123
}
```

### 失败响应

```json
{
  "code": 500,
  "message": "操作失败",
  "data": null,
  "timestamp": 1234567890123
}
```

### 分页响应

```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "records": [],
    "total": 100,
    "current": 1,
    "size": 10,
    "pages": 10
  },
  "timestamp": 1234567890123
}
```

## 测试

项目包含完整的单元测试:

- **Service层测试**: 测试业务逻辑
- **Mapper层测试**: 测试数据访问层

运行测试:
```bash
mvn test
```

查看测试覆盖率:
```bash
mvn clean test jacoco:report
```

## 异常处理

系统实现了全局异常处理:

- **BusinessException**: 业务异常
- **MethodArgumentNotValidException**: 参数校验异常
- **ConstraintViolationException**: 约束校验异常
- **Exception**: 其他未知异常

## 参数校验

使用 JSR-303 Bean Validation 进行参数校验:

- `@NotBlank`: 非空校验
- `@NotNull`: 非null校验
- `@Email`: 邮箱格式校验
- `@Pattern`: 正则表达式校验
- `@Size`: 长度校验

## 开发规范

1. **代码风格**: 遵循阿里巴巴Java开发手册
2. **注释规范**: 使用JavaDoc注释所有公共类和方法
3. **异常处理**: 使用统一的业务异常和全局异常处理
4. **日志记录**: 使用SLF4J进行日志记录
5. **测试覆盖**: 确保核心业务逻辑有完整的单元测试

## 注意事项

1. 密码字段在实际生产环境应进行加密存储(如使用BCrypt)
2. 建议为敏感操作添加操作日志记录
3. 生产环境需要配置合适的数据库连接池参数
4. 建议集成Spring Security进行认证和授权
5. 注意SQL注入、XSS等安全问题

## 后续计划

- [ ] 集成Spring Security
- [ ] 添加登录认证功能
- [ ] 添加操作日志记录
- [ ] 实现数据权限控制
- [ ] 添加密码加密功能
- [ ] 实现JWT Token认证
- [ ] 添加验证码功能
- [ ] 实现在线用户管理

## 许可证

本项目采用 MIT 许可证。

## 联系方式

如有问题,请联系项目团队。
