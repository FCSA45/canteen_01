# 用户认证 API 开发文档

## 概述
用户认证模块提供学生端的登录、注册、身份验证等核心功能。

## API列表

### 1. 学生登录
**接口地址：** `POST /student/auth/login`

**请求参数：**
```json
{
  "username": "string", // 用户名/学号/手机号
  "password": "string", // 密码
  "remember": "boolean" // 是否记住登录状态
}
```

**响应数据：**
```json
{
  "code": 200,
  "message": "登录成功",
  "data": {
    "token": "string",
    "refreshToken": "string",
    "user": {
      "id": "number",
      "username": "string",
      "nickname": "string",
      "avatar": "string",
      "studentId": "string",
      "isVerified": "boolean"
    }
  }
}
```

### 2. 学生注册
**接口地址：** `POST /student/auth/register`

**请求参数：**
```json
{
  "username": "string",
  "password": "string",
  "confirmPassword": "string",
  "phone": "string",
  "smsCode": "string",
  "studentId": "string",
  "realName": "string"
}
```

**响应数据：**
```json
{
  "code": 200,
  "message": "注册成功",
  "data": {
    "userId": "number"
  }
}
```

### 3. 发送验证码
**接口地址：** `POST /student/auth/send-sms`

**请求参数：**
```json
{
  "phone": "string",
  "type": "string" // login|register|forgot
}
```

**响应数据：**
```json
{
  "code": 200,
  "message": "验证码发送成功",
  "data": {
    "expireTime": "number"
  }
}
```

### 4. 验证码登录
**接口地址：** `POST /student/auth/sms-login`

**请求参数：**
```json
{
  "phone": "string",
  "smsCode": "string"
}
```



### 6. 刷新Token
**接口地址：** `POST /student/auth/refresh-token`

**请求头：**
```
Authorization: Bearer {refreshToken}
```

### 7. 退出登录
**接口地址：** `POST /student/auth/logout`

### 8. 忘记密码
**接口地址：** `POST /student/auth/forgot-password`

**请求参数：**
```json
{
  "phone": "string",
  "smsCode": "string",
  "newPassword": "string"
}
```

### 9. 修改密码
**接口地址：** `POST /student/auth/change-password`

**请求参数：**
```json
{
  "oldPassword": "string",
  "newPassword": "string"
}
```

### 10. 获取用户信息
**接口地址：** `GET /student/auth/user-info`

**响应数据：**
```json
{
  "code": 200,
  "data": {
    "id": "number",
    "username": "string",
    "nickname": "string",
    "avatar": "string",
    "phone": "string",
    "email": "string",
    "studentId": "string",
    "realName": "string",
    "isVerified": "boolean",
    "level": "number",
    "points": "number",
    "balance": "number"
  }
}
```

## 错误码说明

| 错误码 | 说明 |
|--------|------|
| 40001 | 用户名或密码错误 |
| 40002 | 验证码错误或已过期 |
| 40003 | 用户已存在 |
| 40004 | 用户未找到 |
| 40005 | Token已过期 |
| 40006 | 账号已被禁用 |

## 数据库表结构

### users 表
```sql
CREATE TABLE `users` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `username` varchar(50) NOT NULL COMMENT '用户名',
  `password` varchar(255) NOT NULL COMMENT '密码',
  `nickname` varchar(50) DEFAULT NULL COMMENT '昵称',
  `avatar` varchar(255) DEFAULT NULL COMMENT '头像',
  `phone` varchar(20) DEFAULT NULL COMMENT '手机号',
  `email` varchar(100) DEFAULT NULL COMMENT '邮箱',
  `student_id` varchar(20) DEFAULT NULL COMMENT '学号',
  `real_name` varchar(50) DEFAULT NULL COMMENT '真实姓名',
  `is_verified` tinyint(1) DEFAULT '0' COMMENT '是否实名认证',
  `status` tinyint(1) DEFAULT '1' COMMENT '状态 1-正常 0-禁用',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `username` (`username`),
  UNIQUE KEY `phone` (`phone`),
  UNIQUE KEY `student_id` (`student_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
```

## 安全注意事项

1. 密码需要进行哈希加密存储
2. Token需要设置合理的过期时间
3. 登录失败次数限制
4. 验证码有效期和使用次数限制
5. 敏感操作需要二次验证 