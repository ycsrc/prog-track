# ProgTrack API 文档

## 基础信息

- **Base URL**: `http://localhost:8080/api`
- **认证方式**: Bearer Token (使用 Sa-Token)
- **响应格式**: JSON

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
  "code": 400,
  "message": "错误信息",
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
    "total": 100,
    "pageNum": 1,
    "pageSize": 10,
    "pages": 10,
    "records": []
  },
  "timestamp": 1234567890123
}
```

## 状态码说明

| 状态码 | 说明 |
|--------|------|
| 200 | 请求成功 |
| 400 | 请求参数错误 |
| 401 | 未登录或登录已过期 |
| 403 | 无权限访问 |
| 404 | 资源不存在 |
| 500 | 服务器内部错误 |

## 健康检查接口

### 系统健康检查

**接口**: `GET /health`

**描述**: 检查系统运行状态

**认证**: 不需要

**请求示例**:
```bash
curl http://localhost:8080/api/health
```

**响应示例**:
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "status": "UP",
    "application": "ProgTrack",
    "version": "1.0.0"
  },
  "timestamp": 1234567890123
}
```

## 认证接口

### 用户登录

**接口**: `POST /auth/login`

**描述**: 用户登录获取 Token

**认证**: 不需要

**请求参数**:
```json
{
  "username": "admin",
  "password": "123456"
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "登录成功",
  "data": {
    "token": "Bearer xxxxxx-xxxx-xxxx-xxxx-xxxxxxxxxxxx",
    "userInfo": {
      "id": 1,
      "username": "admin",
      "nickname": "管理员",
      "role": "admin"
    }
  }
}
```

### 用户登出

**接口**: `POST /auth/logout`

**描述**: 用户登出

**认证**: 需要

**请求头**:
```
Authorization: Bearer xxxxxx-xxxx-xxxx-xxxx-xxxxxxxxxxxx
```

**响应示例**:
```json
{
  "code": 200,
  "message": "登出成功",
  "data": null
}
```

## 用户角色说明

### 老板（Boss）角色

- 权限标识: `boss`
- 主要功能:
  - 查看所有项目概览
  - 查看项目统计数据
  - 查看项目甘特图
  - 查看项目状态分布
  - 无编辑权限

### 管理员（Admin）角色

- 权限标识: `admin`
- 主要功能:
  - 完整的项目管理权限
  - 创建、编辑、删除项目
  - 管理项目任务
  - 管理团队成员
  - 上传和管理文档
  - 生成项目报告

## 项目状态说明

| 状态值 | 说明 | 描述 |
|--------|------|------|
| planning | 计划中 | 项目处于计划阶段 |
| in_progress | 进行中 | 项目正在执行中 |
| paused | 暂停 | 项目暂时停止 |
| delayed | 延期 | 项目进度延期 |
| completed | 已完成 | 项目已经完成 |

## 使用示例

### 使用 curl

```bash
# 登录获取 Token
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"123456"}'

# 使用 Token 访问接口
curl http://localhost:8080/api/projects \
  -H "Authorization: Bearer your-token-here"
```

### 使用 JavaScript (Fetch)

```javascript
// 登录
fetch('http://localhost:8080/api/auth/login', {
  method: 'POST',
  headers: {
    'Content-Type': 'application/json'
  },
  body: JSON.stringify({
    username: 'admin',
    password: '123456'
  })
})
.then(res => res.json())
.then(data => {
  console.log(data);
  // 保存 token
  localStorage.setItem('token', data.data.token);
});

// 访问需要认证的接口
fetch('http://localhost:8080/api/projects', {
  headers: {
    'Authorization': localStorage.getItem('token')
  }
})
.then(res => res.json())
.then(data => console.log(data));
```

## 错误处理

所有错误都会返回统一格式的错误响应，客户端应根据 `code` 字段判断错误类型：

```javascript
fetch(url, options)
  .then(res => res.json())
  .then(data => {
    if (data.code === 200) {
      // 处理成功响应
    } else if (data.code === 401) {
      // 跳转到登录页
    } else {
      // 显示错误信息
      alert(data.message);
    }
  })
  .catch(err => {
    // 网络错误
    console.error(err);
  });
```

## 注意事项

1. 所有需要认证的接口都必须在请求头中携带 `Authorization` 字段
2. Token 有效期为 24 小时，过期后需要重新登录
3. 分页参数默认：`pageNum=1, pageSize=10`
4. 时间格式统一使用：`yyyy-MM-dd HH:mm:ss`
5. 所有接口都返回统一的 Result 格式
