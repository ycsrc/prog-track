# API 接口文档

## 基础信息

- **Base URL**: `http://localhost:8080/api`
- **认证方式**: Token 认证（请求头）
- **Content-Type**: `application/json`

## 认证说明

除登录、注册等公开接口外，所有接口都需要在请求头中携带 token：

```
Authorization: your-token-value
```

## 接口列表

### 1. 认证相关接口

#### 1.1 用户登录

**接口地址**: `POST /auth/login`

**请求参数**:
```json
{
  "username": "admin",
  "password": "admin123"
}
```

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| username | String | 是 | 用户名 |
| password | String | 是 | 密码 |

**响应示例**:
```json
{
  "success": true,
  "message": "登录成功",
  "data": {
    "userId": 1,
    "username": "admin",
    "nickname": "管理员",
    "tokenValue": "550e8400-e29b-41d4-a716-446655440000",
    "tokenName": "Authorization"
  }
}
```

**错误响应**:
```json
{
  "success": false,
  "message": "用户名或密码错误",
  "data": null
}
```

#### 1.2 用户登出

**接口地址**: `POST /auth/logout`

**请求头**:
```
Authorization: your-token-value
```

**响应示例**:
```json
{
  "success": true,
  "message": "登出成功",
  "data": null
}
```

#### 1.3 获取当前用户信息

**接口地址**: `GET /auth/current-user`

**请求头**:
```
Authorization: your-token-value
```

**响应示例**:
```json
{
  "success": true,
  "message": "获取用户信息成功",
  "data": {
    "userId": 1,
    "username": "admin",
    "nickname": "管理员",
    "email": "admin@example.com",
    "phone": "13800000002",
    "roles": ["ADMIN"],
    "permissions": [
      "project:view",
      "project:list",
      "project:create",
      "project:edit",
      "project:delete",
      "task:view",
      "task:create",
      "task:edit",
      "task:delete",
      "user:view",
      "user:manage"
    ]
  }
}
```

#### 1.4 刷新权限缓存

**接口地址**: `POST /auth/refresh-cache/{userId}`

**请求头**:
```
Authorization: your-token-value
```

**权限要求**: 需要 `ADMIN` 角色

**路径参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| userId | Long | 是 | 用户ID |

**响应示例**:
```json
{
  "success": true,
  "message": "权限缓存刷新成功",
  "data": null
}
```

### 2. 权限验证示例接口

#### 2.1 权限检查

**接口地址**: `GET /auth/check-permission`

**请求头**:
```
Authorization: your-token-value
```

**权限要求**: 需要 `project:view` 或 `project:list` 权限（OR 模式）

**响应示例**:
```json
{
  "success": true,
  "message": "权限检查完成",
  "data": {
    "hasProjectView": true,
    "hasProjectEdit": true,
    "hasProjectDelete": false
  }
}
```

#### 2.2 老板界面接口

**接口地址**: `GET /auth/boss/dashboard`

**请求头**:
```
Authorization: your-token-value
```

**权限要求**: 需要 `BOSS` 角色

**响应示例**:
```json
{
  "success": true,
  "message": "获取数据成功",
  "data": {
    "message": "老板界面数据",
    "description": "只有BOSS角色可以访问"
  }
}
```

#### 2.3 管理员界面接口

**接口地址**: `GET /auth/admin/dashboard`

**请求头**:
```
Authorization: your-token-value
```

**权限要求**: 需要 `ADMIN` 角色

**响应示例**:
```json
{
  "success": true,
  "message": "获取数据成功",
  "data": {
    "message": "管理员界面数据",
    "description": "只有ADMIN角色可以访问"
  }
}
```

#### 2.4 项目编辑接口

**接口地址**: `POST /auth/project/edit`

**请求头**:
```
Authorization: your-token-value
```

**权限要求**: 需要 `project:edit` 权限

**响应示例**:
```json
{
  "success": true,
  "message": "操作成功",
  "data": {
    "message": "项目编辑操作",
    "description": "需要 project:edit 权限"
  }
}
```

## 错误码说明

### HTTP 状态码

| 状态码 | 说明 |
|--------|------|
| 200 | 请求成功 |
| 400 | 请求参数错误 |
| 401 | 未登录或token失效 |
| 403 | 无权限访问 |
| 404 | 资源不存在 |
| 500 | 服务器内部错误 |

### 业务错误码

| 错误码 | 说明 |
|--------|------|
| USER_NOT_FOUND | 用户不存在 |
| INVALID_PASSWORD | 密码错误 |
| USER_DISABLED | 用户已禁用 |
| TOKEN_EXPIRED | token已过期 |
| PERMISSION_DENIED | 权限不足 |
| ROLE_NOT_FOUND | 角色不存在 |

## 测试账号

### 老板账号
- **用户名**: boss
- **密码**: boss123
- **角色**: BOSS
- **权限**: 
  - project:view（查看项目）
  - project:list（项目列表）
  - task:view（查看任务）

### 管理员账号
- **用户名**: admin
- **密码**: admin123
- **角色**: ADMIN
- **权限**: 所有权限

## 接口调用示例

### cURL 示例

#### 登录
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "admin",
    "password": "admin123"
  }'
```

#### 获取当前用户信息
```bash
curl -X GET http://localhost:8080/api/auth/current-user \
  -H "Authorization: your-token-value"
```

#### 登出
```bash
curl -X POST http://localhost:8080/api/auth/logout \
  -H "Authorization: your-token-value"
```

### JavaScript 示例

```javascript
// 登录
async function login(username, password) {
  const response = await fetch('http://localhost:8080/api/auth/login', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json'
    },
    body: JSON.stringify({ username, password })
  });
  
  const result = await response.json();
  if (result.success) {
    // 保存 token
    localStorage.setItem('token', result.data.tokenValue);
    return result.data;
  } else {
    throw new Error(result.message);
  }
}

// 获取当前用户信息
async function getCurrentUser() {
  const token = localStorage.getItem('token');
  const response = await fetch('http://localhost:8080/api/auth/current-user', {
    method: 'GET',
    headers: {
      'Authorization': token
    }
  });
  
  const result = await response.json();
  return result.data;
}

// 登出
async function logout() {
  const token = localStorage.getItem('token');
  const response = await fetch('http://localhost:8080/api/auth/logout', {
    method: 'POST',
    headers: {
      'Authorization': token
    }
  });
  
  localStorage.removeItem('token');
  return response.json();
}
```

### Python 示例

```python
import requests

BASE_URL = "http://localhost:8080/api"

# 登录
def login(username, password):
    response = requests.post(
        f"{BASE_URL}/auth/login",
        json={"username": username, "password": password}
    )
    result = response.json()
    if result["success"]:
        return result["data"]["tokenValue"]
    else:
        raise Exception(result["message"])

# 获取当前用户信息
def get_current_user(token):
    response = requests.get(
        f"{BASE_URL}/auth/current-user",
        headers={"Authorization": token}
    )
    return response.json()["data"]

# 登出
def logout(token):
    response = requests.post(
        f"{BASE_URL}/auth/logout",
        headers={"Authorization": token}
    )
    return response.json()

# 使用示例
token = login("admin", "admin123")
user = get_current_user(token)
print(f"当前用户: {user['username']}")
logout(token)
```

## 权限说明

### 角色定义

#### BOSS（老板）
- 只能查看项目概览和统计数据
- 不能进行任何修改操作
- 权限列表：
  - project:view
  - project:list
  - task:view

#### ADMIN（管理员）
- 拥有完整的项目管理权限
- 可以执行所有操作
- 权限列表：所有权限

### 权限列表

| 权限代码 | 权限名称 | 说明 |
|----------|----------|------|
| project:view | 查看项目 | 查看项目详情 |
| project:list | 项目列表 | 查看项目列表 |
| project:create | 创建项目 | 创建新项目 |
| project:edit | 编辑项目 | 编辑项目信息 |
| project:delete | 删除项目 | 删除项目 |
| task:view | 查看任务 | 查看任务详情 |
| task:create | 创建任务 | 创建新任务 |
| task:edit | 编辑任务 | 编辑任务信息 |
| task:delete | 删除任务 | 删除任务 |
| user:view | 查看用户 | 查看用户信息 |
| user:manage | 管理用户 | 管理用户权限 |

## 注意事项

1. **Token 过期**: token 默认有效期为 2 小时，无操作超时为 30 分钟
2. **并发登录**: 系统允许同一账号在多个设备同时登录
3. **权限缓存**: 权限信息会缓存 1 小时，修改权限后需要刷新缓存或重新登录
4. **密码加密**: 密码使用 BCrypt 加密存储，不可逆
5. **审计日志**: 所有登录、登出、权限变更操作都会记录审计日志

## 常见问题

### Q1: 如何延长 token 有效期？

修改 `application.yml` 中的 `sa-token.timeout` 配置：

```yaml
sa-token:
  timeout: 14400  # 4小时，单位秒
```

### Q2: 如何添加新的权限？

1. 在数据库 `sys_permission` 表中添加新权限
2. 在 `sys_role_permission` 表中关联权限到角色
3. 调用刷新缓存接口更新用户权限缓存

### Q3: 忘记密码怎么办？

可以直接在数据库中更新密码：

```sql
-- 使用 BCrypt 加密后的密码
UPDATE sys_user 
SET password = '$2a$10$...' 
WHERE username = 'admin';
```

或使用 Java 代码生成加密密码：

```java
String hashedPassword = BCrypt.hashpw("newPassword", BCrypt.gensalt());
```

## 更新日志

### v1.0.0 (2024-11-29)
- ✅ 实现基础认证功能
- ✅ 集成 Sa-Token
- ✅ 配置 Redis 缓存
- ✅ 实现权限控制
- ✅ 添加审计日志
