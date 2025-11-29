# ProgTrack 快速开始

## 1分钟快速启动

### 前置条件
```bash
# 检查环境
java --version    # 需要 Java 17+
mvn --version     # 需要 Maven 3.6+
mysql --version   # 需要 MySQL 8.0+
redis-server --version  # 需要 Redis 5.0+
```

### 快速启动步骤

```bash
# 1. 启动 MySQL 和 Redis（如果未启动）
sudo systemctl start mysql
sudo systemctl start redis

# 2. 初始化数据库
mysql -u root -p < src/main/resources/db/migration/init.sql

# 3. 修改配置（可选，使用默认配置可以跳过）
vim src/main/resources/application-dev.yml

# 4. 启动应用
mvn spring-boot:run

# 5. 测试应用
curl http://localhost:8080/api/health
```

## 常用命令

```bash
# 编译
mvn clean compile

# 测试
mvn test

# 打包
mvn clean package

# 运行
mvn spring-boot:run

# 或者
java -jar target/progtrack-1.0.0-SNAPSHOT.jar

# 完整验证
mvn clean verify

# 代码检查
mvn checkstyle:check
```

## 默认配置

- **端口**: 8080
- **Context Path**: /api
- **数据库**: localhost:3306/progtrack
- **Redis**: localhost:6379
- **默认用户**: 
  - boss/123456 (老板角色)
  - admin/123456 (管理员角色)

## 访问地址

- 健康检查: http://localhost:8080/api/health
- Actuator: http://localhost:8080/api/actuator/health

## 项目文档

- [README.md](README.md) - 项目说明
- [SETUP_SUMMARY.md](SETUP_SUMMARY.md) - 初始化总结
- [docs/DEVELOPMENT.md](docs/DEVELOPMENT.md) - 开发指南
- [docs/API.md](docs/API.md) - API文档
- [docs/requirements.md](docs/requirements.md) - 业务需求

## 故障排查

### 数据库连接失败
```bash
# 检查 MySQL 服务
sudo systemctl status mysql

# 检查数据库是否创建
mysql -u root -p -e "SHOW DATABASES LIKE 'progtrack';"
```

### Redis 连接失败
```bash
# 检查 Redis 服务
sudo systemctl status redis

# 测试 Redis 连接
redis-cli ping
```

### 编译失败
```bash
# 清理缓存
mvn clean

# 更新依赖
mvn dependency:purge-local-repository

# 重新编译
mvn compile
```

## 技术支持

如遇问题，请查看：
1. 日志文件: `logs/progtrack.log`
2. 错误日志: `logs/progtrack-error.log`
3. 开发文档: `docs/DEVELOPMENT.md`
