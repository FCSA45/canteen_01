# 通知系统 API 开发文档

## 概述
通知系统模块提供消息推送、系统公告、订阅管理等功能。

## API列表

### 1. 获取通知列表
**接口地址：** `GET /api/notifications`

**请求参数：**
```
page: number (页码，默认1)
limit: number (每页数量，默认20)
type: string (order|system|promotion|activity)
isRead: boolean (是否已读)
priority: string (high|normal|low)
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
        "type": "order",
        "typeText": "订单通知",
        "title": "string",
        "content": "string",
        "data": {
          "orderId": "number",
          "orderNo": "string",
          "amount": "number"
        },
        "priority": "normal",
        "isRead": "boolean",
        "avatar": "string",
        "actionType": "link|modal|none",
        "actionUrl": "string",
        "createdAt": "string",
        "readAt": "string"
      }
    ],
    "total": "number",
    "unreadCount": "number",
    "summary": {
      "order": "number",
      "system": "number",
      "promotion": "number",
      "activity": "number"
    }
  }
}
```

### 2. 获取未读通知数量
**接口地址：** `GET /api/notifications/unread-count`

**响应数据：**
```json
{
  "code": 200,
  "data": {
    "totalUnread": "number",
    "byType": {
      "order": "number",
      "system": "number",
      "promotion": "number",
      "activity": "number"
    },
    "urgent": "number"
  }
}
```

### 3. 标记通知已读
**接口地址：** `PUT /api/notifications/{id}/read`

**响应数据：**
```json
{
  "code": 200,
  "message": "标记成功",
  "data": {
    "readAt": "string",
    "remainingUnread": "number"
  }
}
```

### 4. 批量标记已读
**接口地址：** `PUT /api/notifications/read-all`

**请求参数：**
```json
{
  "type": "string",
  "ids": ["number"]
}
```

### 5. 删除通知
**接口地址：** `DELETE /api/notifications/{id}`

### 6. 批量删除通知
**接口地址：** `DELETE /api/notifications/batch`

**请求参数：**
```json
{
  "ids": ["number"],
  "type": "string",
  "beforeDate": "string"
}
```

### 7. 获取系统公告
**接口地址：** `GET /api/notifications/announcements`

**请求参数：**
```
type: string (system|maintenance|promotion|event)
status: string (active|archived)
sticky: boolean (是否置顶)
```

**响应数据：**
```json
{
  "code": 200,
  "data": [
    {
      "id": "number",
      "type": "system",
      "title": "string",
      "content": "string",
      "summary": "string",
      "coverImage": "string",
      "priority": "high",
      "isSticky": "boolean",
      "startTime": "string",
      "endTime": "string",
      "readCount": "number",
      "likeCount": "number",
      "isRead": "boolean",
      "isLiked": "boolean",
      "tags": ["string"],
      "publishTime": "string"
    }
  ]
}
```

### 8. 订阅推送
**接口地址：** `POST /api/notifications/subscribe`

**请求参数：**
```json
{
  "endpoint": "string",
  "keys": {
    "p256dh": "string",
    "auth": "string"
  },
  "deviceType": "web|ios|android",
  "deviceToken": "string",
  "topics": ["order", "promotion", "system"]
}
```

### 9. 取消订阅推送
**接口地址：** `POST /api/notifications/unsubscribe`

**请求参数：**
```json
{
  "endpoint": "string",
  "deviceToken": "string",
  "topics": ["string"]
}
```

### 10. 获取推送设置
**接口地址：** `GET /api/notifications/push-settings`

**响应数据：**
```json
{
  "code": 200,
  "data": {
    "globalEnabled": "boolean",
    "types": {
      "order": {
        "enabled": "boolean",
        "sound": "boolean",
        "vibration": "boolean",
        "timeRange": {
          "start": "08:00",
          "end": "22:00"
        }
      },
      "system": {
        "enabled": "boolean",
        "sound": "boolean",
        "vibration": "boolean"
      },
      "promotion": {
        "enabled": "boolean",
        "frequency": "all|daily|weekly"
      }
    },
    "deviceSettings": {
      "webPush": "boolean",
      "mobilePush": "boolean",
      "sms": "boolean",
      "email": "boolean"
    }
  }
}
```

### 11. 更新推送设置
**接口地址：** `PUT /api/notifications/push-settings`

**请求参数：**
```json
{
  "globalEnabled": "boolean",
  "types": {
    "order": {
      "enabled": "boolean",
      "sound": "boolean",
      "vibration": "boolean",
      "timeRange": {
        "start": "string",
        "end": "string"
      }
    }
  },
  "deviceSettings": {
    "webPush": "boolean",
    "mobilePush": "boolean",
    "sms": "boolean",
    "email": "boolean"
  }
}
```

## 错误码说明

| 错误码 | 说明 |
|--------|------|
| 130001 | 通知不存在 |
| 130002 | 通知已删除 |
| 130003 | 推送订阅失败 |
| 130004 | 设备令牌无效 |
| 130005 | 推送频率限制 |
| 130006 | 通知权限不足 |

## 数据库表结构

### notifications 表
```sql
CREATE TABLE `notifications` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL COMMENT '用户ID，为空表示系统通知',
  `type` varchar(50) NOT NULL COMMENT '通知类型',
  `title` varchar(255) NOT NULL COMMENT '通知标题',
  `content` text NOT NULL COMMENT '通知内容',
  `summary` varchar(500) DEFAULT NULL COMMENT '通知摘要',
  `data` json DEFAULT NULL COMMENT '额外数据',
  `priority` varchar(20) DEFAULT 'normal' COMMENT '优先级 high|normal|low',
  `action_type` varchar(20) DEFAULT 'none' COMMENT '动作类型 link|modal|none',
  `action_url` varchar(500) DEFAULT NULL COMMENT '动作链接',
  `avatar` varchar(255) DEFAULT NULL COMMENT '头像',
  `is_read` tinyint(1) DEFAULT '0' COMMENT '是否已读',
  `read_at` timestamp NULL DEFAULT NULL COMMENT '阅读时间',
  `is_deleted` tinyint(1) DEFAULT '0' COMMENT '是否删除',
  `deleted_at` timestamp NULL DEFAULT NULL COMMENT '删除时间',
  `expire_at` timestamp NULL DEFAULT NULL COMMENT '过期时间',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_user_read` (`user_id`,`is_read`),
  KEY `idx_type` (`type`),
  KEY `idx_created_at` (`created_at`),
  KEY `idx_priority` (`priority`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
```

### push_subscriptions 表
```sql
CREATE TABLE `push_subscriptions` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `endpoint` varchar(500) NOT NULL COMMENT '推送端点',
  `p256dh_key` varchar(255) NOT NULL COMMENT 'P256DH密钥',
  `auth_key` varchar(255) NOT NULL COMMENT '认证密钥',
  `device_type` varchar(20) NOT NULL COMMENT '设备类型',
  `device_token` varchar(255) DEFAULT NULL COMMENT '设备令牌',
  `topics` json DEFAULT NULL COMMENT '订阅主题',
  `is_active` tinyint(1) DEFAULT '1' COMMENT '是否激活',
  `last_used` timestamp NULL DEFAULT NULL COMMENT '最后使用时间',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_endpoint` (`user_id`,`endpoint`(255)),
  KEY `idx_user` (`user_id`),
  KEY `idx_device_token` (`device_token`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
```

### notification_settings 表
```sql
CREATE TABLE `notification_settings` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `global_enabled` tinyint(1) DEFAULT '1' COMMENT '全局开关',
  `order_enabled` tinyint(1) DEFAULT '1' COMMENT '订单通知',
  `order_sound` tinyint(1) DEFAULT '1' COMMENT '订单声音',
  `order_vibration` tinyint(1) DEFAULT '1' COMMENT '订单震动',
  `order_time_start` time DEFAULT '08:00:00' COMMENT '订单通知开始时间',
  `order_time_end` time DEFAULT '22:00:00' COMMENT '订单通知结束时间',
  `system_enabled` tinyint(1) DEFAULT '1' COMMENT '系统通知',
  `system_sound` tinyint(1) DEFAULT '1' COMMENT '系统声音',
  `system_vibration` tinyint(1) DEFAULT '0' COMMENT '系统震动',
  `promotion_enabled` tinyint(1) DEFAULT '1' COMMENT '促销通知',
  `promotion_frequency` varchar(20) DEFAULT 'daily' COMMENT '促销频率',
  `web_push` tinyint(1) DEFAULT '1' COMMENT 'Web推送',
  `mobile_push` tinyint(1) DEFAULT '1' COMMENT '移动推送',
  `sms_enabled` tinyint(1) DEFAULT '0' COMMENT '短信通知',
  `email_enabled` tinyint(1) DEFAULT '0' COMMENT '邮件通知',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
``` 