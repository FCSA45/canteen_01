# 用户中心 API 开发文档

## 概述
用户中心模块提供个人信息管理、账户余额、积分系统、地址管理、设置等功能。

## API列表

### 1. 获取用户信息
**接口地址：** `GET /api/user/profile`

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
    "gender": "number",
    "birthday": "string",
    "college": "string",
    "major": "string",
    "grade": "string",
    "isVerified": "boolean",
    "level": "number",
    "levelName": "string",
    "nextLevelPoints": "number",
    "progress": "number",
    "registeredDays": "number",
    "lastLoginAt": "string"
  }
}
```

### 2. 更新用户信息
**接口地址：** `PUT /api/user/profile`

**请求参数：**
```json
{
  "nickname": "string",
  "gender": "number",
  "birthday": "string",
  "college": "string",
  "major": "string",
  "grade": "string",
  "signature": "string"
}
```

### 3. 上传头像
**接口地址：** `POST /api/user/avatar`

**请求参数：**
```
Content-Type: multipart/form-data
avatar: File
```

**响应数据：**
```json
{
  "code": 200,
  "message": "头像上传成功",
  "data": {
    "avatarUrl": "string",
    "thumbnail": "string"
  }
}
```

### 4. 获取账户余额
**接口地址：** `GET /api/user/balance`

**响应数据：**
```json
{
  "code": 200,
  "data": {
    "balance": "number",
    "frozenAmount": "number",
    "totalRecharge": "number",
    "totalConsume": "number",
    "todayConsume": "number",
    "monthlyConsume": "number",
    "canWithdraw": "boolean",
    "withdrawableAmount": "number",
    "lastRechargeTime": "string",
    "rechargeCount": "number"
  }
}
```

### 5. 获取余额变动记录
**接口地址：** `GET /api/user/balance/history`

**请求参数：**
```
page: number (页码)
limit: number (每页数量)
type: number (类型筛选 1-充值 2-消费 3-退款 4-提现)
startDate: string (开始日期)
endDate: string (结束日期)
```

**响应数据：**
```json
{
  "code": 200,
  "data": {
    "list": [
      {
        "id": "number",
        "type": "number",
        "typeText": "充值|消费|退款|提现",
        "amount": "number",
        "reason": "string",
        "relatedType": "string",
        "relatedId": "number",
        "balanceBefore": "number",
        "balanceAfter": "number",
        "createdAt": "string"
      }
    ],
    "total": "number",
    "statistics": {
      "totalIn": "number",
      "totalOut": "number",
      "netAmount": "number"
    }
  }
}
```

### 6. 账户充值
**接口地址：** `POST /api/user/balance/recharge`

**请求参数：**
```json
{
  "amount": "number",
  "paymentMethod": "alipay|wechat|bank_card",
  "returnUrl": "string"
}
```

**响应数据：**
```json
{
  "code": 200,
  "data": {
    "rechargeId": "number",
    "amount": "number",
    "paymentData": "object",
    "paymentUrl": "string"
  }
}
```

### 7. 获取积分信息
**接口地址：** `GET /api/user/points`

**响应数据：**
```json
{
  "code": 200,
  "data": {
    "points": "number",
    "totalEarned": "number",
    "totalUsed": "number",
    "todayEarned": "number",
    "level": "number",
    "levelName": "string",
    "nextLevelPoints": "number",
    "progress": "number",
    "expirePoints": "number",
    "expireDate": "string",
    "checkinStreak": "number",
    "canCheckin": "boolean"
  }
}
```

### 8. 获取积分历史
**接口地址：** `GET /api/user/points/history`

**请求参数：**
```
page: number
limit: number
type: number (1-获得 2-消费)
```

**响应数据：**
```json
{
  "code": 200,
  "data": {
    "list": [
      {
        "id": "number",
        "type": "number",
        "typeText": "获得|消费",
        "points": "number",
        "reason": "string",
        "relatedType": "string",
        "relatedId": "number",
        "balanceBefore": "number",
        "balanceAfter": "number",
        "createdAt": "string"
      }
    ],
    "total": "number"
  }
}
```

### 9. 每日签到
**接口地址：** `POST /api/user/checkin`

**响应数据：**
```json
{
  "code": 200,
  "data": {
    "points": "number",
    "streak": "number",
    "totalPoints": "number",
    "bonus": "boolean",
    "bonusPoints": "number",
    "nextBonus": "number",
    "message": "string"
  }
}
```

### 10. 获取签到状态
**接口地址：** `GET /api/user/checkin/status`

**响应数据：**
```json
{
  "code": 200,
  "data": {
    "canCheckin": "boolean",
    "streak": "number",
    "todayChecked": "boolean",
    "checkinTime": "string",
    "nextBonusDay": "number",
    "calendar": [
      {
        "date": "string",
        "checked": "boolean",
        "points": "number"
      }
    ]
  }
}
```

### 11. 获取收货地址列表
**接口地址：** `GET /api/user/addresses`

**响应数据：**
```json
{
  "code": 200,
  "data": [
    {
      "id": "number",
      "name": "string",
      "phone": "string",
      "address": "string",
      "building": "string",
      "room": "string",
      "latitude": "number",
      "longitude": "number",
      "isDefault": "boolean",
      "tag": "宿舍|教学楼|图书馆|其他"
    }
  ]
}
```

### 12. 添加收货地址
**接口地址：** `POST /api/user/addresses`

**请求参数：**
```json
{
  "name": "string",
  "phone": "string",
  "address": "string",
  "building": "string",
  "room": "string",
  "latitude": "number",
  "longitude": "number",
  "isDefault": "boolean",
  "tag": "string"
}
```

### 13. 更新收货地址
**接口地址：** `PUT /api/user/addresses/{id}`

### 14. 删除收货地址
**接口地址：** `DELETE /api/user/addresses/{id}`

### 15. 设置默认地址
**接口地址：** `PUT /api/user/addresses/{id}/default`

### 16. 获取优惠券列表
**接口地址：** `GET /api/user/coupons`

**请求参数：**
```
status: number (1-未使用 2-已使用 3-已过期)
page: number
limit: number
```

**响应数据：**
```json
{
  "code": 200,
  "data": {
    "list": [
      {
        "id": "number",
        "couponId": "number",
        "name": "string",
        "type": "number",
        "discountType": "number",
        "discountValue": "number",
        "minAmount": "number",
        "maxDiscount": "number",
        "status": "number",
        "statusText": "未使用|已使用|已过期",
        "expireAt": "string",
        "usedAt": "string",
        "applicableCanteens": ["string"],
        "canUse": "boolean"
      }
    ],
    "total": "number",
    "statusCounts": {
      "unused": "number",
      "used": "number",
      "expired": "number"
    }
  }
}
```

### 17. 领取优惠券
**接口地址：** `POST /api/user/coupons/{id}/receive`

### 18. 获取消息通知
**接口地址：** `GET /api/user/notifications`

**请求参数：**
```
page: number
limit: number
type: string (order|system|promotion)
isRead: boolean
```

### 19. 标记消息已读
**接口地址：** `PUT /api/user/notifications/{id}/read`

### 20. 全部标记已读
**接口地址：** `PUT /api/user/notifications/read-all`

### 21. 获取设置信息
**接口地址：** `GET /api/user/settings`

**响应数据：**
```json
{
  "code": 200,
  "data": {
    "privacy": {
      "showProfile": "boolean",
      "showOrderHistory": "boolean",
      "allowRecommendation": "boolean"
    },
    "notification": {
      "orderUpdate": "boolean",
      "promotion": "boolean",
      "systemMessage": "boolean",
      "soundEnabled": "boolean",
      "vibrationEnabled": "boolean"
    },
    "display": {
      "theme": "light|dark|auto",
      "language": "zh|en",
      "fontSize": "small|medium|large"
    },
    "payment": {
      "defaultMethod": "string",
      "passwordRequired": "boolean",
      "biometricEnabled": "boolean"
    }
  }
}
```

### 22. 更新设置信息
**接口地址：** `PUT /api/user/settings`

### 23. 获取等级信息
**接口地址：** `GET /api/user/level`

**响应数据：**
```json
{
  "code": 200,
  "data": {
    "currentLevel": "number",
    "levelName": "string",
    "points": "number",
    "nextLevel": "number",
    "nextLevelName": "string",
    "nextLevelPoints": "number",
    "progress": "number",
    "privileges": [
      {
        "name": "string",
        "description": "string",
        "unlocked": "boolean"
      }
    ],
    "levelHistory": [
      {
        "level": "number",
        "levelName": "string",
        "unlockedAt": "string"
      }
    ]
  }
}
```

### 24. 获取成就列表
**接口地址：** `GET /api/user/achievements`

### 25. 提交反馈
**接口地址：** `POST /api/user/feedback`

**请求参数：**
```json
{
  "type": "bug|suggestion|complaint|other",
  "title": "string",
  "content": "string",
  "images": ["string"],
  "contact": "string"
}
```

### 26. 获取用户统计
**接口地址：** `GET /api/user/stats`

**响应数据：**
```json
{
  "code": 200,
  "data": {
    "orderStats": {
      "totalOrders": "number",
      "completedOrders": "number",
      "totalAmount": "number",
      "avgAmount": "number",
      "favoriteCanteen": "string",
      "favoriteCanteenOrders": "number"
    },
    "pointsStats": {
      "totalEarned": "number",
      "totalUsed": "number",
      "checkinDays": "number",
      "maxStreak": "number"
    },
    "timeStats": {
      "registeredDays": "number",
      "lastOrderDate": "string",
      "mostActiveHour": "number",
      "avgOrdersPerWeek": "number"
    }
  }
}
```

## 错误码说明

| 错误码 | 说明 |
|--------|------|
| 90001 | 用户信息不存在 |
| 90002 | 头像上传失败 |
| 90003 | 余额不足 |
| 90004 | 积分不足 |
| 90005 | 今日已签到 |
| 90006 | 地址超出配送范围 |
| 90007 | 优惠券已领完 |
| 90008 | 优惠券已过期 |
| 90009 | 每日领取次数限制 |

## 数据库表结构

### user_addresses 表
```sql
CREATE TABLE `user_addresses` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `name` varchar(50) NOT NULL COMMENT '收货人姓名',
  `phone` varchar(20) NOT NULL COMMENT '收货人电话',
  `address` varchar(255) NOT NULL COMMENT '详细地址',
  `building` varchar(100) DEFAULT NULL COMMENT '楼栋',
  `room` varchar(50) DEFAULT NULL COMMENT '房间号',
  `latitude` decimal(10,7) DEFAULT NULL COMMENT '纬度',
  `longitude` decimal(10,7) DEFAULT NULL COMMENT '经度',
  `tag` varchar(20) DEFAULT NULL COMMENT '地址标签',
  `is_default` tinyint(1) DEFAULT '0' COMMENT '是否默认地址',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
```

### user_settings 表
```sql
CREATE TABLE `user_settings` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `privacy_settings` json DEFAULT NULL COMMENT '隐私设置',
  `notification_settings` json DEFAULT NULL COMMENT '通知设置',
  `display_settings` json DEFAULT NULL COMMENT '显示设置',
  `payment_settings` json DEFAULT NULL COMMENT '支付设置',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
```

### user_checkins 表
```sql
CREATE TABLE `user_checkins` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `checkin_date` date NOT NULL COMMENT '签到日期',
  `points` int(11) NOT NULL COMMENT '获得积分',
  `streak` int(11) DEFAULT '1' COMMENT '连续签到天数',
  `is_bonus` tinyint(1) DEFAULT '0' COMMENT '是否奖励签到',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_date` (`user_id`,`checkin_date`),
  KEY `idx_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
```

### user_levels 表
```sql
CREATE TABLE `user_levels` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `level` int(11) NOT NULL COMMENT '等级',
  `name` varchar(50) NOT NULL COMMENT '等级名称',
  `min_points` int(11) NOT NULL COMMENT '最低积分',
  `max_points` int(11) DEFAULT NULL COMMENT '最高积分',
  `privileges` json DEFAULT NULL COMMENT '特权列表',
  `icon` varchar(255) DEFAULT NULL COMMENT '等级图标',
  `color` varchar(20) DEFAULT NULL COMMENT '等级颜色',
  `description` varchar(255) DEFAULT NULL COMMENT '等级描述',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_level` (`level`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
``` 