# 双界面项目管理系统 - 认证与缓存配置

## 项目概述

本项目是一个双界面项目管理系统，集成了 Sa-Token、Redis、Hutool 和审计日志功能，提供完整的认证、授权和缓存解决方案。系统基于RBAC权限模型，支持灵活的角色权限管理。

## 技术栈

### 核心框架
- **Spring Boot 2.7.18** - 应用框架
- **Sa-Token 1.37.0** - 认证授权框架
- **Spring Data JPA** - 数据持久化
- **Redis** - 会话与权限缓存
- **Hutool 5.8.23** - Java工具库
- **Logback** - 日志框架（支持审计日志）

### 数据库
- **MySQL 8.0.33** - 生产环境数据库
- **H2 Database** - 测试环境内存数据库

### 测试框架
- **JUnit 5 (Jupiter)** - 单元测试框架
- **Mockito** - Mock测试框架
- **AssertJ** - 流式断言库
- **Spring Boot Test** - Spring集成测试
- **Embedded Redis** - 内嵌Redis测试服务

## 核心功能

### 1. Sa-Token 认证授权

- ✅ 自定义 `StpInterface` 实现，从数据库/缓存加载角色与权限
- ✅ 配置登录拦截器，自动拦截未登录请求
- ✅ 会话超时配置（默认2小时，无操作30分钟超时）
- ✅ 基于注解的权限控制（`@SaCheckRole`、`@SaCheckPermission`）
- ✅ 自定义权限注解 `@RequiresPermission`，支持 AND/OR 模式

### 2. Redis 缓存

- ✅ Redis 作为 Sa-Token 会话存储
- ✅ 权限与角色缓存（1小时过期）
- ✅ Jackson 序列化配置，支持对象序列化
- ✅ 连接池配置优化

### 3. Hutool 工具封装

- ✅ `CacheService` - 通用缓存操作封装
- ✅ `PermissionCacheService` - 权限缓存专用服务
- ✅ 支持对象、列表、批量操作
- ✅ 自动过期时间管理

### 4. 审计日志

- ✅ Logback 多文件日志配置
- ✅ 独立审计日志文件（保留90天）
- ✅ `AuditLogUtil` 工具类记录关键操作
- ✅ 登录、登出、权限变更自动审计

## 项目结构

```
src/main/java/com/project/management/
├── ProjectManagementApplication.java   # 主应用程序
├── config/                             # 配置类
│   ├── RedisConfig.java               # Redis配置
│   └── SaTokenConfig.java             # Sa-Token配置
├── security/                           # 安全相关
│   ├── StpInterfaceImpl.java         # Sa-Token权限接口实现
│   ├── annotation/
│   │   └── RequiresPermission.java   # 自定义权限注解
│   └── aspect/
│       └── PermissionAspect.java     # 权限校验切面
├── cache/                              # 缓存服务
│   ├── CacheService.java             # 通用缓存服务
│   └── PermissionCacheService.java   # 权限缓存服务
├── controller/                         # 控制器
│   └── AuthController.java           # 认证控制器
├── service/                            # 业务服务
│   ├── AuthService.java              # 认证服务
│   └── UserService.java              # 用户服务
├── entity/                             # 实体类
│   ├── User.java                     # 用户实体
│   ├── Role.java                     # 角色实体
│   └── Permission.java               # 权限实体
├── repository/                         # 数据访问层
│   ├── UserRepository.java
│   ├── RoleRepository.java
│   └── PermissionRepository.java
└── util/                               # 工具类
    └── AuditLogUtil.java             # 审计日志工具

src/main/resources/
├── application.yml                     # 主配置文件
├── application-dev.yml                 # 开发环境配置
└── logback-spring.xml                  # 日志配置
```

## 快速开始

### 1. 环境要求

- JDK 11+
- Maven 3.6+
- MySQL 8.0+ 或 H2（开发环境）
- Redis 5.0+

### 2. 配置数据库

**生产环境（MySQL）：**

```yaml
# application.yml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/project_management
    username: root
    password: your_password
```

**开发环境（H2）：**

```yaml
# application-dev.yml
spring:
  datasource:
    url: jdbc:h2:mem:testdb
    driver-class-name: org.h2.Driver
```

### 3. 配置 Redis

```yaml
spring:
  redis:
    host: localhost
    port: 6379
    password: 
    database: 0
```

### 4. 启动应用

```bash
# 使用开发环境配置启动
mvn spring-boot:run -Dspring-boot.run.profiles=dev

# 或者打包后运行
mvn clean package
java -jar target/dual-interface-project-management-1.0.0-SNAPSHOT.jar --spring.profiles.active=dev
```

### 5. 访问应用

- 应用地址: http://localhost:8080/api
- H2控制台（开发环境）: http://localhost:8080/api/h2-console

## API 接口示例

### 认证接口

#### 1. 用户登录

```bash
POST /api/auth/login
Content-Type: application/json

{
  "username": "admin",
  "password": "password123"
}
```

响应示例：
```json
{
  "success": true,
  "message": "登录成功",
  "data": {
    "userId": 1,
    "username": "admin",
    "nickname": "管理员",
    "tokenValue": "uuid-token-value",
    "tokenName": "Authorization"
  }
}
```

#### 2. 获取当前用户信息

```bash
GET /api/auth/current-user
Authorization: uuid-token-value
```

#### 3. 用户登出

```bash
POST /api/auth/logout
Authorization: uuid-token-value
```

#### 4. 刷新权限缓存

```bash
POST /api/auth/refresh-cache/{userId}
Authorization: uuid-token-value
```

需要 `ADMIN` 角色权限。

### 权限控制示例

#### 老板界面（需要 BOSS 角色）

```bash
GET /api/auth/boss/dashboard
Authorization: uuid-token-value
```

#### 管理员界面（需要 ADMIN 角色）

```bash
GET /api/auth/admin/dashboard
Authorization: uuid-token-value
```

#### 项目编辑（需要 project:edit 权限）

```bash
POST /api/auth/project/edit
Authorization: uuid-token-value
```

## 权限配置说明

### 1. 数据库表结构

系统使用以下表存储权限信息：

- `sys_user` - 用户表
- `sys_role` - 角色表
- `sys_permission` - 权限表
- `sys_user_role` - 用户角色关联表
- `sys_role_permission` - 角色权限关联表

### 2. 角色定义

- **BOSS** - 老板角色，只能查看项目概览和统计数据
- **ADMIN** - 管理员角色，拥有完整的项目管理权限

### 3. 权限定义示例

```
project:view      - 查看项目
project:list      - 项目列表
project:create    - 创建项目
project:edit      - 编辑项目
project:delete    - 删除项目
task:view         - 查看任务
task:create       - 创建任务
task:edit         - 编辑任务
task:delete       - 删除任务
```

### 4. 使用注解进行权限控制

**使用 Sa-Token 注解：**

```java
@SaCheckRole("ADMIN")
public void adminMethod() {
    // 需要ADMIN角色
}

@SaCheckPermission("project:edit")
public void editProject() {
    // 需要project:edit权限
}
```

**使用自定义注解：**

```java
@RequiresPermission(value = {"project:view", "project:edit"}, mode = RequiresPermission.Mode.AND)
public void complexOperation() {
    // 需要同时拥有 project:view 和 project:edit 权限
}

@RequiresPermission(value = {"project:view", "project:list"}, mode = RequiresPermission.Mode.OR)
public void viewOperation() {
    // 拥有 project:view 或 project:list 任一权限即可
}
```

## 缓存策略

### 1. 会话缓存

- 存储位置：Redis
- 过期时间：2小时（可配置）
- 无操作超时：30分钟（可配置）

### 2. 权限缓存

- 存储位置：Redis
- 过期时间：1小时
- 缓存键格式：
  - 权限：`auth:permission:{userId}`
  - 角色：`auth:role:{userId}`

### 3. 缓存刷新

权限缓存在以下情况会自动刷新：

1. 用户首次登录
2. 缓存过期
3. 手动调用刷新接口
4. 用户登出时清除

### 4. 缓存操作示例

```java
// 使用 CacheService
cacheService.set("key", value, 3600);  // 缓存1小时
Object value = cacheService.get("key");
cacheService.delete("key");

// 使用 PermissionCacheService
permissionCacheService.cacheUserPermissions(userId, permissions);
List<String> permissions = permissionCacheService.getUserPermissions(userId);
permissionCacheService.refreshUserCache(userId);
```

## 审计日志

### 1. 日志文件

- `logs/project-management.log` - 应用日志
- `logs/project-management-error.log` - 错误日志
- `logs/project-management-audit.log` - 审计日志（保留90天）
- `logs/project-management-performance.log` - 性能日志

### 2. 审计日志内容

审计日志记录以下关键操作：

- ✅ 用户登录/登出
- ✅ 权限变更
- ✅ 数据访问
- ✅ 数据修改
- ✅ 敏感操作

### 3. 审计日志格式

```json
{
  "timestamp": "2024-11-29 12:00:00",
  "operation": "LOGIN",
  "description": "用户登录",
  "userId": 1,
  "details": {
    "username": "admin",
    "success": true,
    "message": "登录成功"
  }
}
```

### 4. 使用审计日志工具

```java
// 记录登录
AuditLogUtil.logLogin(username, true, "登录成功");

// 记录登出
AuditLogUtil.logLogout(userId, username);

// 记录权限变更
Map<String, Object> details = new HashMap<>();
details.put("targetUserId", userId);
AuditLogUtil.logPermissionChange(userId, "刷新权限缓存", details);

// 记录数据修改
AuditLogUtil.logDataModification("project", "123", "UPDATE", beforeData, afterData);
```

## Sa-Token 配置详解

### 核心配置

```yaml
sa-token:
  token-name: Authorization           # token名称
  timeout: 7200                       # token有效期（秒）
  activity-timeout: 1800              # 无操作超时（秒）
  is-concurrent: true                 # 允许并发登录
  is-share: false                     # 每次登录生成新token
  token-style: uuid                   # token风格
  is-log: true                        # 输出操作日志
  is-read-cookie: false               # 不从cookie读取
  is-read-header: true                # 从请求头读取
```

### 拦截器配置

登录拦截器会拦截所有请求，除以下路径：

- `/auth/login` - 登录接口
- `/auth/logout` - 登出接口
- `/auth/register` - 注册接口
- `/error` - 错误页面
- `/h2-console/**` - H2控制台
- `/static/**` - 静态资源
- `/public/**` - 公共资源

## 测试

### 测试框架和工具

项目集成了完整的测试框架，支持单元测试和集成测试：

| 框架/工具 | 版本 | 用途 |
|-----------|------|------|
| JUnit 5 | 5.8.x | 单元测试框架 |
| Mockito | 4.x | Mock测试框架 |
| AssertJ | 3.x | 流式断言库 |
| Spring Boot Test | 2.7.18 | Spring集成测试 |
| H2 Database | - | 测试用内存数据库 |
| Embedded Redis | 0.7.3 | 测试用嵌入式Redis |

### 运行测试

#### 运行所有测试

```bash
# 运行所有单元测试和集成测试
mvn clean verify

# 仅运行单元测试
mvn test

# 仅运行集成测试
mvn failsafe:integration-test

# 跳过测试
mvn clean package -DskipTests
```

#### 运行特定测试

```bash
# 运行特定测试类
mvn test -Dtest=RoleServiceTest

# 运行特定测试方法
mvn test -Dtest=RoleServiceTest#testCreateRole

# 运行多个测试类
mvn test -Dtest=RoleServiceTest,PermissionServiceTest

# 运行集成测试
mvn test -Dtest=*IntegrationTest
```

### 测试覆盖

#### 单元测试

项目包含以下核心模块的单元测试：

1. **Service层测试**：
   - `RoleServiceTest` - 角色CRUD操作测试
   - `PermissionServiceTest` - 权限CRUD操作测试
   - `UserServiceTest` - 用户CRUD操作测试
   - `AuthServiceTest` - 认证服务测试
   - `PermissionCacheServiceTest` - 权限缓存服务测试

2. **Mapper层测试**：
   - `RoleMapperTest` - 角色数据访问测试
   - `PermissionMapperTest` - 权限数据访问测试
   - `UserMapperTest` - 用户数据访问测试

#### 集成测试

1. **AuthenticationIntegrationTest** - 认证集成测试
   - 完整登录流程测试
   - 登出流程测试
   - Token验证测试
   - 权限缓存刷新测试
   - 会话保持测试

2. **RBACIntegrationTest** - RBAC权限集成测试
   - 角色CRUD完整流程测试
   - 权限缓存读写删除测试
   - 角色权限关联测试
   - 数据库持久化验证

### 测试配置

测试环境使用独立配置文件 `src/test/resources/application-test.yml`：

```yaml
spring:
  datasource:
    driver-class-name: org.h2.Driver
    url: jdbc:h2:mem:test
  data:
    redis:
      host: localhost
      port: 6370  # 嵌入式Redis使用不同端口
```

特点：
- 使用H2内存数据库，无需外部MySQL
- 使用嵌入式Redis，测试时自动启动
- 每次测试后自动清理数据
- 快速执行，不依赖外部服务

### 测试示例

#### 单元测试示例（使用Mockito）

```java
@ExtendWith(MockitoExtension.class)
class AuthServiceTest {
    
    @Mock
    private UserService userService;
    
    @Mock
    private PermissionCacheService permissionCacheService;
    
    @InjectMocks
    private AuthService authService;
    
    @Test
    @DisplayName("用户登录 - 成功")
    void testLogin_Success() {
        // Given
        when(userService.findByUsernameAndStatus("testuser", "ACTIVE"))
            .thenReturn(Optional.of(testUser));
        
        // When
        Map<String, Object> result = authService.login("testuser", "password");
        
        // Then
        assertThat(result).isNotNull();
        assertThat(result).containsKey("tokenValue");
    }
}
```

#### 集成测试示例（使用Spring Boot Test）

```java
@SpringBootTest
@ActiveProfiles("test")
@Import(EmbeddedRedisConfig.class)
class AuthenticationIntegrationTest {
    
    @Autowired
    private AuthService authService;
    
    @Test
    @DisplayName("用户登录 - 完整流程测试")
    void testLoginFlow() {
        // When - 执行登录
        Map<String, Object> loginResult = authService.login("testuser", "password");
        
        // Then - 验证登录结果
        assertThat(loginResult).isNotNull();
        assertThat(loginResult).containsKey("userId");
        assertThat(loginResult).containsKey("tokenValue");
        assertThat(StpUtil.isLogin()).isTrue();
    }
}
```

### 查看测试报告

测试完成后，报告位于：
- **单元测试报告**: `target/surefire-reports/`
- **集成测试报告**: `target/failsafe-reports/`

```bash
# 在浏览器中查看HTML报告
open target/surefire-reports/index.html     # macOS
xdg-open target/surefire-reports/index.html # Linux
start target/surefire-reports/index.html    # Windows
```

### CI/CD集成

项目配置了Maven插件支持CI/CD流程：

```bash
# CI命令（包含所有测试）
mvn clean verify

# 成功条件
# - 所有单元测试通过
# - 所有集成测试通过
# - 代码编译成功
```

Maven配置：
- `maven-surefire-plugin` - 运行单元测试
- `maven-failsafe-plugin` - 运行集成测试
- 测试失败会终止构建

## 开发建议

### 1. 密码加密

使用 BCrypt 进行密码加密：

```java
import cn.hutool.crypto.digest.BCrypt;

// 加密密码
String hashedPassword = BCrypt.hashpw(plainPassword, BCrypt.gensalt());

// 验证密码
boolean isValid = BCrypt.checkpw(plainPassword, hashedPassword);
```

### 2. 异常处理

建议创建全局异常处理器：

```java
@RestControllerAdvice
public class GlobalExceptionHandler {
    
    @ExceptionHandler(NotLoginException.class)
    public ResponseEntity<?> handleNotLoginException(NotLoginException e) {
        // 处理未登录异常
    }
    
    @ExceptionHandler(NotPermissionException.class)
    public ResponseEntity<?> handleNotPermissionException(NotPermissionException e) {
        // 处理无权限异常
    }
}
```

### 3. 测试数据初始化

建议创建 `DataInitializer` 类在启动时初始化测试数据：

```java
@Component
public class DataInitializer implements ApplicationRunner {
    @Override
    public void run(ApplicationArguments args) {
        // 初始化角色、权限、用户等测试数据
    }
}
```

## 常见问题

### 1. Redis 连接失败

确保 Redis 服务已启动：

```bash
# 启动 Redis
redis-server

# 检查连接
redis-cli ping
```

### 2. token 无效

检查请求头是否包含正确的 token：

```
Authorization: your-token-value
```

### 3. 权限缓存不更新

手动刷新权限缓存：

```bash
POST /api/auth/refresh-cache/{userId}
```

## 后续扩展

### 1. 短信验证码登录

可集成短信服务，实现手机号+验证码登录。

### 2. OAuth2 第三方登录

可集成微信、QQ、微博等第三方登录。

### 3. 多租户支持

扩展权限模型，支持多租户隔离。

### 4. 动态权限管理

实现运行时动态添加/修改权限配置。

## 文档

项目提供了完整的文档支持：

- 📘 [RBAC权限设计与用例](docs/RBAC权限设计与用例.md) - 详细的权限模型设计和使用说明
- 🚀 [项目启动说明](docs/项目启动说明.md) - 完整的环境配置和启动指南
- 📋 [业务需求文档](docs/requirements.md) - 系统业务需求和功能说明

## 贡献指南

欢迎提交 Issue 和 Pull Request！

提交代码前请确保：
1. 所有测试通过：`mvn clean verify`
2. 代码符合规范（如配置Checkstyle）
3. 添加必要的单元测试
4. 更新相关文档

## 许可证

本项目采用 MIT 许可证。

## 联系方式

如有问题，请联系项目维护团队。
