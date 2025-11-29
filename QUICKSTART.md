# 快速开始指南

## 前置条件

在开始之前，请确保你的开发环境已安装：

- ☑️ JDK 11 或更高版本
- ☑️ Maven 3.6 或更高版本
- ☑️ Redis 5.0 或更高版本（可选，开发环境使用 H2）
- ☑️ MySQL 8.0 或更高版本（可选，开发环境使用 H2）

## 快速启动（开发环境）

### 1. 克隆项目

```bash
git clone <repository-url>
cd dual-interface-project-management
```

### 2. 启动 Redis（可选）

```bash
# 如果本地有 Redis，可以启动它
redis-server

# 检查 Redis 是否运行
redis-cli ping
# 输出: PONG
```

**注意**: 开发环境如果没有 Redis，系统会使用 H2 内存数据库，但部分功能可能受限。

### 3. 启动应用

使用 Maven 启动：

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

或者先打包再运行：

```bash
mvn clean package -DskipTests
java -jar target/dual-interface-project-management-1.0.0-SNAPSHOT.jar --spring.profiles.active=dev
```

### 4. 验证启动

访问以下地址确认应用启动成功：

- 应用地址: http://localhost:8080/api
- H2 控制台: http://localhost:8080/api/h2-console

**H2 数据库配置**:
- JDBC URL: `jdbc:h2:mem:testdb`
- User Name: `sa`
- Password: (留空)

### 5. 测试登录

应用启动时会自动初始化测试数据，可以使用以下账号登录：

#### 老板账号
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "boss",
    "password": "boss123"
  }'
```

#### 管理员账号
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "admin",
    "password": "admin123"
  }'
```

### 6. 查看日志

日志文件位于 `logs/` 目录：

```bash
# 查看应用日志
tail -f logs/project-management.log

# 查看审计日志
tail -f logs/project-management-audit.log

# 查看错误日志
tail -f logs/project-management-error.log
```

## 生产环境部署

### 1. 准备数据库

```bash
# 登录 MySQL
mysql -u root -p

# 创建数据库
CREATE DATABASE project_management CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

# 执行初始化脚本
USE project_management;
SOURCE src/main/resources/schema.sql;
```

### 2. 配置应用

编辑 `application.yml` 或创建 `application-prod.yml`:

```yaml
spring:
  datasource:
    url: jdbc:mysql://your-mysql-host:3306/project_management
    username: your-username
    password: your-password
  
  redis:
    host: your-redis-host
    port: 6379
    password: your-redis-password

sa-token:
  timeout: 7200
  activity-timeout: 1800
```

### 3. 打包部署

```bash
# 打包
mvn clean package -Pprod -DskipTests

# 运行
java -jar target/dual-interface-project-management-1.0.0-SNAPSHOT.jar \
  --spring.profiles.active=prod
```

### 4. 使用 systemd 管理（推荐）

创建 systemd 服务文件 `/etc/systemd/system/project-management.service`:

```ini
[Unit]
Description=Dual Interface Project Management System
After=syslog.target network.target

[Service]
Type=simple
User=app
WorkingDirectory=/opt/project-management
ExecStart=/usr/bin/java -jar /opt/project-management/dual-interface-project-management-1.0.0-SNAPSHOT.jar --spring.profiles.active=prod
SuccessExitStatus=143
Restart=always
RestartSec=10

[Install]
WantedBy=multi-user.target
```

启动服务：

```bash
# 重载配置
sudo systemctl daemon-reload

# 启动服务
sudo systemctl start project-management

# 开机自启
sudo systemctl enable project-management

# 查看状态
sudo systemctl status project-management

# 查看日志
sudo journalctl -u project-management -f
```

## Docker 部署（推荐）

### 1. 创建 Dockerfile

```dockerfile
FROM openjdk:11-jre-slim

WORKDIR /app

COPY target/dual-interface-project-management-1.0.0-SNAPSHOT.jar app.jar

EXPOSE 8080

ENV JAVA_OPTS="-Xms512m -Xmx1024m"

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar --spring.profiles.active=prod"]
```

### 2. 创建 docker-compose.yml

```yaml
version: '3.8'

services:
  app:
    build: .
    ports:
      - "8080:8080"
    environment:
      - SPRING_PROFILES_ACTIVE=prod
      - SPRING_DATASOURCE_URL=jdbc:mysql://mysql:3306/project_management
      - SPRING_DATASOURCE_USERNAME=root
      - SPRING_DATASOURCE_PASSWORD=root
      - SPRING_REDIS_HOST=redis
      - SPRING_REDIS_PORT=6379
    depends_on:
      - mysql
      - redis
    restart: always

  mysql:
    image: mysql:8.0
    environment:
      - MYSQL_ROOT_PASSWORD=root
      - MYSQL_DATABASE=project_management
    volumes:
      - mysql-data:/var/lib/mysql
      - ./src/main/resources/schema.sql:/docker-entrypoint-initdb.d/schema.sql
    ports:
      - "3306:3306"
    restart: always

  redis:
    image: redis:6.2-alpine
    ports:
      - "6379:6379"
    restart: always
    command: redis-server --appendonly yes
    volumes:
      - redis-data:/data

volumes:
  mysql-data:
  redis-data:
```

### 3. 启动容器

```bash
# 构建并启动
docker-compose up -d

# 查看日志
docker-compose logs -f app

# 停止
docker-compose down

# 完全清理（包括数据）
docker-compose down -v
```

## 常见问题

### Q1: 端口被占用

```bash
# 修改端口
export SERVER_PORT=8081
java -jar target/dual-interface-project-management-1.0.0-SNAPSHOT.jar --server.port=8081
```

### Q2: Redis 连接失败

检查 Redis 是否运行：
```bash
redis-cli ping
```

如果 Redis 未安装，可以使用 Docker 快速启动：
```bash
docker run -d -p 6379:6379 redis:6.2-alpine
```

### Q3: MySQL 连接失败

检查数据库连接配置：
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/project_management?useSSL=false&serverTimezone=Asia/Shanghai
    username: root
    password: your-password
```

### Q4: 日志文件权限问题

```bash
# 创建日志目录并设置权限
mkdir -p logs
chmod 755 logs
```

### Q5: 内存不足

调整 JVM 参数：
```bash
java -Xms512m -Xmx1024m -jar target/dual-interface-project-management-1.0.0-SNAPSHOT.jar
```

## 验证清单

启动应用后，请验证以下功能：

- [ ] 应用成功启动，无错误日志
- [ ] 可以访问 http://localhost:8080/api
- [ ] 老板账号可以登录（boss/boss123）
- [ ] 管理员账号可以登录（admin/admin123）
- [ ] 可以获取当前用户信息
- [ ] 权限控制正常工作
- [ ] 登出功能正常
- [ ] 审计日志正常记录

## 下一步

✅ 查看 [README.md](README.md) 了解项目详情

✅ 查看 [API_DOCUMENTATION.md](docs/API_DOCUMENTATION.md) 了解接口使用

✅ 查看 [ARCHITECTURE.md](docs/ARCHITECTURE.md) 了解系统架构

## 获取帮助

如遇到问题，请：

1. 查看日志文件 `logs/project-management.log`
2. 查看错误日志 `logs/project-management-error.log`
3. 检查配置文件是否正确
4. 联系项目维护团队

## 开发提示

### 热重载开发

使用 Spring DevTools 实现热重载：

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-devtools</artifactId>
    <optional>true</optional>
</dependency>
```

### 调试模式

```bash
# Maven 调试模式启动
mvnDebug spring-boot:run -Dspring-boot.run.profiles=dev

# 然后在 IDE 中配置远程调试，端口 8000
```

### API 测试工具

推荐使用以下工具测试 API：

- Postman
- Insomnia
- cURL
- HTTPie

## 性能优化建议

生产环境建议：

1. **JVM 参数优化**
```bash
java -Xms2g -Xmx4g \
     -XX:+UseG1GC \
     -XX:MaxGCPauseMillis=200 \
     -jar app.jar
```

2. **数据库连接池**
```yaml
spring:
  datasource:
    hikari:
      maximum-pool-size: 50
      minimum-idle: 10
```

3. **Redis 连接池**
```yaml
spring:
  redis:
    lettuce:
      pool:
        max-active: 20
        max-idle: 10
```

祝你使用愉快！🎉
