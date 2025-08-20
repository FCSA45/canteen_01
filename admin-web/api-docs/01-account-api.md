# 账户管理API开发文档

## 概述

账户管理模块负责管理员的登录认证、账户信息管理、权限控制等功能。

## API基础信息

- **模块名称**: 账户管理 (Account Management)
- **基础路径**: `/admin`
- **认证方式**: Bearer Token
- **数据格式**: JSON

## API列表

### 1. 管理员登录

**接口地址**: `POST /admin/login`

**功能描述**: 管理员账户登录认证

**请求参数**:
```json
{
  "username": "admin",           // 用户名，必填，字符串，3-50字符
  "password": "password123",     // 密码，必填，字符串，6-20字符
  "userType": "admin",           // 用户类型，必填，字符串，固定为admin
  "captcha": "ABCD",            // 验证码，可选，字符串，4位
  "captcha_key": "uuid-key"     // 验证码标识，可选，字符串
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "登录成功",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "userInfo": {
      "id": 1,
      "username": "admin",
      "nickname": "系统管理员",
      "email": "admin@example.com",
      "avatar": "https://example.com/avatar.jpg",
      "role": "super_admin",
      "permissions": ["user:read", "user:write", "order:read"],
      "last_login": "2024-12-19 10:30:00"
    },
    "expires_in": 7200
  }
}
```

### 2. 获取账户信息

**接口地址**: `GET /admin/user-info`

**功能描述**: 获取当前登录管理员的账户信息

**请求头**:
```
Authorization: Bearer {token}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "获取成功",
  "data": {
    "id": 1,
    "username": "admin",
    "nickname": "系统管理员",
    "email": "admin@example.com",
    "phone": "13800138000",
    "avatar": "https://example.com/avatar.jpg",
    "role": "super_admin",
    "permissions": ["user:read", "user:write"],
    "created_at": "2024-01-01 00:00:00",
    "last_login": "2024-12-19 10:30:00"
  }
}
```

### 3. 更新账户信息

**接口地址**: `PUT /admin/account/info`

**功能描述**: 更新当前登录管理员的账户信息

**请求参数**:
```json
{
  "nickname": "新昵称",          // 昵称，可选，字符串，1-50字符
  "email": "new@example.com",   // 邮箱，可选，字符串，有效邮箱格式
  "phone": "13900139000",       // 手机号，可选，字符串，11位数字
  "avatar": "avatar_file"       // 头像文件，可选，文件上传
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "更新成功",
  "data": {
    "id": 1,
    "username": "admin",
    "nickname": "新昵称",
    "email": "new@example.com",
    "phone": "13900139000",
    "avatar": "https://example.com/new-avatar.jpg"
  }
}
```

### 4. 修改密码

**接口地址**: `PUT /admin/account/password`

**功能描述**: 修改当前登录管理员的密码

**请求参数**:
```json
{
  "old_password": "oldpass123",    // 原密码，必填，字符串
  "new_password": "newpass123",    // 新密码，必填，字符串，6-20字符
  "confirm_password": "newpass123" // 确认密码，必填，字符串，需与新密码一致
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "密码修改成功",
  "data": null
}
```

### 5. 退出登录

**接口地址**: `POST /admin/logout`

**功能描述**: 管理员退出登录，清除token

**响应示例**:
```json
{
  "code": 200,
  "message": "退出成功",
  "data": null
}
```

### 6. 刷新Token

**接口地址**: `POST /admin/refresh-token`

**功能描述**: 刷新访问令牌

**响应示例**:
```json
{
  "code": 200,
  "message": "刷新成功",
  "data": {
    "token": "new_token_here",
    "expires_in": 7200
  }
}
```

### 7. 获取验证码

**接口地址**: `GET /admin/captcha`

**功能描述**: 获取登录验证码

**响应示例**:
```json
{
  "code": 200,
  "message": "获取成功",
  "data": {
    "captcha_key": "uuid-key",
    "captcha_image": "data:image/png;base64,iVBORw0KGgoAAAANSUhEUgA..."
  }
}
```

### 8. 发送手机验证码

**接口地址**: `POST /admin/send-sms-code`

**功能描述**: 发送手机验证码

**请求参数**:
```json
{
  "phone": "13900139000"
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "验证码发送成功",
  "data": null
}
```

## 数据模型

### 管理员表 (admin_users)

| 字段名 | 类型 | 长度 | 是否必填 | 默认值 | 描述 |
|--------|------|------|----------|--------|------|
| id | int | 11 | 是 | AUTO_INCREMENT | 主键ID |
| username | varchar | 50 | 是 | - | 用户名，唯一 |
| password | varchar | 255 | 是 | - | 密码哈希值 |
| nickname | varchar | 50 | 否 | NULL | 昵称 |
| email | varchar | 100 | 否 | NULL | 邮箱地址 |
| phone | varchar | 20 | 否 | NULL | 手机号 |
| avatar | varchar | 255 | 否 | NULL | 头像URL |
| role | varchar | 20 | 是 | 'admin' | 角色：super_admin, admin, operator |
| status | tinyint | 1 | 是 | 1 | 状态：1启用，0禁用 |
| last_login | datetime | - | 否 | NULL | 最后登录时间 |
| created_at | datetime | - | 是 | CURRENT_TIMESTAMP | 创建时间 |
| updated_at | datetime | - | 是 | CURRENT_TIMESTAMP | 更新时间 |

## 错误码说明

| 错误码 | 描述 | 解决方案 |
|--------|------|----------|
| 401 | 未授权 | 检查token是否有效 |
| 403 | 权限不足 | 检查用户权限 |
| 422 | 参数验证失败 | 检查请求参数格式 |
| 429 | 请求频率限制 | 降低请求频率 |
| 1001 | 用户名或密码错误 | 检查登录凭据 |
| 1002 | 验证码错误 | 重新获取验证码 |
| 1003 | 账户已被禁用 | 联系管理员 |
| 1004 | 原密码错误 | 检查原密码 |
| 1005 | 两次密码不一致 | 确保密码一致 |
| 1007 | 发送短信验证码失败 | 检查网络连接和第三方服务 |

## 业务逻辑说明

### 登录流程
1. 客户端请求验证码
2. 用户输入用户名、密码、验证码
3. 服务端验证用户信息
4. 生成JWT token返回
5. 后续请求携带token访问

### 权限控制
- 使用基于角色的权限控制(RBAC)
- 支持细粒度的功能权限
- Token包含用户权限信息

### 安全措施
- 密码使用bcrypt哈希存储
- 登录失败限制和账户锁定
- Token有效期控制
- 敏感操作日志记录

## 测试用例

### 登录测试
```bash
# 正常登录
curl -X POST http://localhost:8080/admin/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "admin",
    "password": "password123",
    "userType": "admin",
    "captcha": "ABCD",
    "captcha_key": "test-key"
  }'

# 错误密码
curl -X POST http://localhost:8080/admin/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "admin",
    "password": "wrongpass",
    "userType": "admin",
    "captcha": "ABCD",
    "captcha_key": "test-key"
  }'
```