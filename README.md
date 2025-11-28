# ProgTrack - 双界面项目管理系统

## 项目简介

ProgTrack 是一个基于 Spring Boot 的项目管理系统，提供双界面（老板界面和管理员界面）的项目管理解决方案。

## 技术栈

- **Java**: 17
- **Spring Boot**: 3.2.1
- **认证授权**: Sa-Token 1.37.0
- **ORM框架**: MyBatis-Plus 3.5.5
- **数据库**: MySQL 8.0.33
- **缓存**: Redis + Lettuce
- **工具库**: Hutool 5.8.24
- **代码简化**: Lombok 1.18.30
- **对象映射**: MapStruct 1.5.5
- **日志框架**: 美团MZ日志框架 1.0.5
- **代码规范**: Checkstyle 10.12.5

## 项目结构

```
progtrack/
├── src/
│   ├── main/
│   │   ├── java/com/progtrack/
│   │   │   ├── common/           # 公共模块
│   │   │   │   ├── constants/    # 常量定义
│   │   │   │   ├── exception/    # 异常定义
│   │   │   │   └── response/     # 统一响应体
│   │   │   ├── config/           # 配置类
│   │   │   ├── controller/       # 控制器层
│   │   │   ├── dto/              # 数据传输对象
│   │   │   ├── entity/           # 实体类
│   │   │   ├── mapper/           # MyBatis Mapper
│   │   │   ├── service/          # 服务层
│   │   │   └── ProgTrackApplication.java
│   │   └── resources/
│   │       ├── application.yml
│   │       └── application-dev.yml
│   └── test/                     # 测试代码
├── docs/                         # 项目文档
├── checkstyle.xml               # Checkstyle配置
├── .editorconfig                # 编辑器配置
├── pom.xml                      # Maven配置
└── README.md
```

## 环境要求

- JDK 17+
- Maven 3.6+
- MySQL 8.0+
- Redis 5.0+

## 快速开始

### 1. 配置数据库

创建数据库：

```sql
CREATE DATABASE progtrack DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

### 2. 修改配置

编辑 `src/main/resources/application-dev.yml`，修改数据库和Redis连接信息：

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

### 3. 编译运行

```bash
# 编译项目
mvn clean compile

# 运行测试
mvn test

# 打包
mvn clean package

# 运行应用
mvn spring-boot:run

# 或者直接运行jar包
java -jar target/progtrack-1.0.0-SNAPSHOT.jar
```

### 4. 验证

访问健康检查接口：

```bash
curl http://localhost:8080/api/health
```

## 开发指南

### 代码规范

项目使用 Checkstyle 进行代码规范检查，执行以下命令进行检查：

```bash
mvn checkstyle:check
```

### 编码风格

- 使用 4 个空格缩进（Java、XML）
- 使用 2 个空格缩进（YAML）
- UTF-8 编码
- LF 行结束符

### 日志规范

使用 SLF4J + Logback 进行日志记录：

```java
@Slf4j
public class ExampleService {
    public void doSomething() {
        log.debug("调试信息");
        log.info("业务信息");
        log.warn("警告信息");
        log.error("错误信息", exception);
    }
}
```

### 统一响应格式

所有API接口返回统一格式：

```json
{
  "code": 200,
  "message": "操作成功",
  "data": {},
  "timestamp": 1234567890
}
```

使用 `Result` 类包装返回值：

```java
@RestController
public class ExampleController {
    @GetMapping("/example")
    public Result<String> example() {
        return Result.success("示例数据");
    }
}
```

## 核心功能

### 用户角色

- **老板（Boss）**: 决策层用户，查看项目概览和关键指标
- **管理员（Admin）**: 执行层用户，负责项目日常管理

### 项目状态

- `planning`: 计划中
- `in_progress`: 进行中
- `paused`: 暂停
- `delayed`: 延期
- `completed`: 已完成

## API文档

启动应用后，访问以下地址查看API文档：

- Actuator健康检查: http://localhost:8080/api/actuator/health
- 应用健康检查: http://localhost:8080/api/health

## 配置说明

### Sa-Token 配置

- Token名称: `Authorization`
- Token前缀: `Bearer`
- 超时时间: 86400秒（24小时）
- Token风格: UUID

### MyBatis-Plus 配置

- 主键策略: 自增
- 逻辑删除: 启用
- 分页插件: 启用

### Redis 配置

- 序列化方式: Jackson2Json
- 连接池: Lettuce

## 常见问题

### 1. 数据库连接失败

检查MySQL服务是否启动，数据库是否创建，用户名密码是否正确。

### 2. Redis连接失败

检查Redis服务是否启动，连接信息是否正确。

### 3. 编译错误

确保JDK版本为17+，Maven版本为3.6+。

## 许可证

本项目采用 MIT 许可证。

## 联系方式

如有问题，请联系项目维护团队。
