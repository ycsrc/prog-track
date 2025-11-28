# ProgTrack 开发指南

## 开发环境搭建

### 1. 环境要求

- JDK 17+
- Maven 3.6+
- MySQL 8.0+
- Redis 5.0+
- IDE (推荐 IntelliJ IDEA)

### 2. 数据库初始化

执行数据库初始化脚本：

```bash
mysql -u root -p < src/main/resources/db/migration/init.sql
```

或者在 MySQL 客户端中执行：

```sql
source src/main/resources/db/migration/init.sql;
```

### 3. 配置修改

编辑 `src/main/resources/application-dev.yml`：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/progtrack?...
    username: your_username
    password: your_password
  data:
    redis:
      host: localhost
      port: 6379
      password: your_redis_password
```

### 4. 启动项目

```bash
# 方式1：使用 Maven
mvn spring-boot:run

# 方式2：直接运行 jar
mvn clean package
java -jar target/progtrack-1.0.0-SNAPSHOT.jar

# 方式3：在 IDE 中运行
# 直接运行 ProgTrackApplication.main() 方法
```

## 项目结构说明

```
src/main/java/com/progtrack/
├── common/                      # 通用模块
│   ├── constants/              # 常量定义
│   │   ├── CommonConstants.java
│   │   ├── UserRole.java
│   │   └── ProjectStatus.java
│   ├── exception/              # 异常定义
│   │   ├── BaseException.java
│   │   ├── BusinessException.java
│   │   ├── UnauthorizedException.java
│   │   └── ResourceNotFoundException.java
│   └── response/               # 统一响应
│       ├── Result.java
│       └── PageResult.java
├── config/                     # 配置类
│   ├── GlobalExceptionHandler.java
│   ├── MyBatisPlusConfig.java
│   ├── RedisConfig.java
│   ├── SaTokenConfig.java
│   └── WebConfig.java
├── controller/                 # 控制器层
├── dto/                       # 数据传输对象
├── entity/                    # 实体类
├── mapper/                    # MyBatis Mapper
├── service/                   # 服务层
└── ProgTrackApplication.java  # 应用入口
```

## 开发规范

### 代码风格

1. **命名规范**
   - 类名：大驼峰（PascalCase）
   - 方法名：小驼峰（camelCase）
   - 常量：全大写+下划线（UPPER_CASE）
   - 包名：全小写

2. **注释规范**
   - 类和接口必须有注释
   - 公共方法必须有注释
   - 复杂业务逻辑必须有注释

3. **代码检查**
   ```bash
   mvn checkstyle:check
   ```

### 分层规范

1. **Controller 层**
   - 处理请求参数校验
   - 调用 Service 层业务逻辑
   - 返回统一格式的响应

2. **Service 层**
   - 实现业务逻辑
   - 事务控制
   - 调用 Mapper 层

3. **Mapper 层**
   - 数据库操作
   - 使用 MyBatis-Plus 简化 CRUD

### 异常处理

使用统一的异常处理：

```java
// 业务异常
throw new BusinessException("业务错误信息");

// 未授权异常
throw new UnauthorizedException("未授权访问");

// 资源不存在异常
throw new ResourceNotFoundException("资源不存在");
```

### 统一响应

所有接口统一返回 Result 格式：

```java
// 成功返回
return Result.success(data);

// 失败返回
return Result.fail("错误信息");
```

### 日志记录

```java
@Slf4j
public class ExampleService {
    public void doSomething() {
        log.debug("调试信息：{}", params);
        log.info("业务信息：{}", data);
        log.warn("警告信息：{}", warning);
        log.error("错误信息：{}", error, exception);
    }
}
```

## 常用命令

### Maven 命令

```bash
# 清理编译
mvn clean compile

# 运行测试
mvn test

# 打包
mvn clean package

# 跳过测试打包
mvn clean package -DskipTests

# 完整验证
mvn clean verify

# 代码检查
mvn checkstyle:check

# 运行应用
mvn spring-boot:run
```

## API 开发指南

### 1. 创建实体类

```java
@Data
@TableName("sys_user")
public class User {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String username;
    // ... 其他字段
}
```

### 2. 创建 Mapper

```java
public interface UserMapper extends BaseMapper<User> {
    // MyBatis-Plus 已提供基础 CRUD 方法
}
```

### 3. 创建 DTO

```java
@Data
public class UserDTO {
    private Long id;
    private String username;
    // ... 其他字段
}
```

### 4. 创建 Service

```java
@Service
@Slf4j
public class UserService {
    @Autowired
    private UserMapper userMapper;
    
    public UserDTO getUserById(Long id) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new ResourceNotFoundException("用户不存在");
        }
        // 使用 MapStruct 进行对象转换
        return UserConverter.INSTANCE.toDTO(user);
    }
}
```

### 5. 创建 Controller

```java
@RestController
@RequestMapping("/users")
@Slf4j
public class UserController {
    @Autowired
    private UserService userService;
    
    @GetMapping("/{id}")
    public Result<UserDTO> getUser(@PathVariable Long id) {
        return Result.success(userService.getUserById(id));
    }
}
```

## 调试技巧

### 1. 查看 SQL 日志

在 `application-dev.yml` 中已配置：

```yaml
logging:
  level:
    com.progtrack.mapper: DEBUG
```

### 2. 使用 Actuator 监控

访问：http://localhost:8080/api/actuator/health

### 3. 查看日志文件

日志文件位置：`logs/progtrack.log`

## 常见问题

### 1. 编译报错

检查 JDK 版本是否为 17+：
```bash
java --version
```

### 2. 数据库连接失败

- 检查 MySQL 服务是否启动
- 检查数据库配置是否正确
- 检查数据库是否已创建

### 3. Redis 连接失败

- 检查 Redis 服务是否启动
- 检查 Redis 连接信息是否正确

### 4. 启动失败

查看日志文件中的错误信息：
```bash
tail -f logs/progtrack.log
```

## 技术栈文档

- [Spring Boot](https://spring.io/projects/spring-boot)
- [Sa-Token](https://sa-token.cc/)
- [MyBatis-Plus](https://baomidou.com/)
- [Hutool](https://hutool.cn/)
- [MapStruct](https://mapstruct.org/)
