# 通知管理API开发文档

## 概述

通知管理模块负责系统内消息通知的管理和推送，包括通知的创建、发送、查看、配置管理等功能，支持多种通知类型和推送渠道，为用户提供及时的信息反馈服务。

## API基础信息

- **模块名称**: 通知管理 (Notification Management)
- **基础路径**: `/admin/notifications`
- **认证方式**: Bearer Token
- **数据格式**: JSON

## API列表

### 1. 获取通知列表

**接口地址**: `GET /admin/notifications`

**功能描述**: 获取通知列表，支持分页、筛选和搜索

**请求参数**:
```json
{
  "page": 1,                    // 页码，可选，默认1
  "limit": 20,                  // 每页数量，可选，默认20
  "type": "system",             // 通知类型筛选，可选：system, order, promotion, maintenance
  "status": "sent",             // 状态筛选，可选：draft, sent, failed, cancelled
  "priority": "high",           // 优先级筛选，可选：low, normal, high, urgent
  "receiver_type": "all",       // 接收者类型筛选，可选：all, user, admin, group
  "date_start": "2024-12-01",   // 开始日期，可选
  "date_end": "2024-12-19",     // 结束日期，可选
  "keyword": "订单",            // 搜索关键词(标题内容)，可选
  "sort": "created_at",         // 排序字段，可选：created_at, sent_at, priority
  "order": "desc"               // 排序方式，可选：asc, desc
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "获取成功",
  "data": {
    "list": [
      {
        "id": 1,
        "title": "系统维护通知",
        "content": "系统将于今晚23:00-24:00进行维护升级",
        "type": "system",
        "type_name": "系统通知",
        "priority": "high",
        "priority_name": "高优先级",
        "status": "sent",
        "status_name": "已发送",
        "receiver_type": "all",
        "receiver_count": 1256,
        "read_count": 892,
        "read_rate": 71.0,
        "channels": ["push", "email"],
        "sender": "系统管理员",
        "scheduled_at": "2024-12-19 15:00:00",
        "sent_at": "2024-12-19 15:00:00",
        "created_at": "2024-12-19 14:30:00",
        "updated_at": "2024-12-19 15:00:00"
      },
      {
        "id": 2,
        "title": "新菜品上线通知",
        "content": "川菜窗口新增麻辣香锅等5款菜品，欢迎品尝",
        "type": "promotion",
        "type_name": "促销活动",
        "priority": "normal",
        "priority_name": "普通",
        "status": "sent",
        "status_name": "已发送",
        "receiver_type": "user",
        "receiver_count": 3254,
        "read_count": 2156,
        "read_rate": 66.3,
        "channels": ["push"],
        "sender": "营销部",
        "scheduled_at": "2024-12-19 12:00:00",
        "sent_at": "2024-12-19 12:00:00",
        "created_at": "2024-12-19 11:45:00",
        "updated_at": "2024-12-19 12:00:00"
      }
    ],
    "total": 156,
    "page": 1,
    "limit": 20,
    "pages": 8,
    "statistics": {
      "total_notifications": 156,
      "sent_count": 134,
      "draft_count": 12,
      "failed_count": 8,
      "cancelled_count": 2,
      "total_receivers": 45620,
      "total_reads": 31284,
      "avg_read_rate": 68.5
    }
  }
}
```

### 2. 获取通知详情

**接口地址**: `GET /admin/notifications/{id}`

**功能描述**: 获取指定通知的详细信息

**路径参数**:
- `id`: 通知ID，必填，整数

**响应示例**:
```json
{
  "code": 200,
  "message": "获取成功",
  "data": {
    "id": 1,
    "title": "系统维护通知",
    "content": "系统将于今晚23:00-24:00进行维护升级，期间可能影响正常使用，请提前完成相关操作。",
    "type": "system",
    "priority": "high",
    "status": "sent",
    "receiver_type": "all",
    "receiver_filters": {
      "user_groups": ["all"],
      "user_roles": ["student", "teacher", "staff"],
      "restaurants": [1, 2, 3]
    },
    "channels": ["push", "email", "sms"],
    "channel_settings": {
      "push": {
        "enabled": true,
        "title": "系统维护通知",
        "body": "系统将于今晚23:00-24:00进行维护升级"
      },
      "email": {
        "enabled": true,
        "subject": "【智慧食堂】系统维护通知",
        "template": "system_maintenance"
      },
      "sms": {
        "enabled": true,
        "content": "智慧食堂系统将于今晚23:00-24:00维护，请提前完成操作。"
      }
    },
    "attachments": [
      {
        "name": "维护说明.pdf",
        "url": "https://example.com/files/maintenance.pdf",
        "size": 1024000
      }
    ],
    "sender_id": 1,
    "sender_name": "系统管理员",
    "scheduled_at": "2024-12-19 15:00:00",
    "sent_at": "2024-12-19 15:00:00",
    "statistics": {
      "total_receivers": 1256,
      "sent_count": 1256,
      "delivered_count": 1248,
      "read_count": 892,
      "clicked_count": 234,
      "failed_count": 8,
      "read_rate": 71.0,
      "click_rate": 18.6,
      "delivery_rate": 99.4
    },
    "created_at": "2024-12-19 14:30:00",
    "updated_at": "2024-12-19 15:00:00"
  }
}
```

### 3. 创建通知

**接口地址**: `POST /admin/notifications`

**功能描述**: 创建新的通知

**请求参数**:
```json
{
  "title": "新菜品推荐",          // 通知标题，必填，字符串，1-100字符
  "content": "川菜窗口新增多款美味菜品，欢迎品尝", // 通知内容，必填，字符串，最大2000字符
  "type": "promotion",          // 通知类型，必填：system, order, promotion, maintenance
  "priority": "normal",         // 优先级，可选：low, normal, high, urgent，默认normal
  "receiver_type": "user",      // 接收者类型，必填：all, user, admin, group
  "receiver_filters": {         // 接收者筛选条件，可选
    "user_groups": ["student"],
    "user_roles": ["student"],
    "restaurants": [1, 2],
    "user_ids": [123, 456]
  },
  "channels": ["push", "email"], // 推送渠道，必填，数组
  "channel_settings": {         // 渠道设置，可选
    "push": {
      "title": "新菜品推荐",
      "body": "川菜窗口新增多款美味菜品"
    },
    "email": {
      "subject": "【智慧食堂】新菜品推荐",
      "template": "promotion"
    }
  },
  "scheduled_at": "2024-12-20 12:00:00", // 定时发送时间，可选
  "attachments": [              // 附件，可选
    {
      "name": "菜品介绍.pdf",
      "url": "https://example.com/files/dishes.pdf"
    }
  ]
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "通知创建成功",
  "data": {
    "id": 3,
    "title": "新菜品推荐",
    "type": "promotion",
    "status": "draft",
    "estimated_receivers": 2156,
    "scheduled_at": "2024-12-20 12:00:00",
    "created_at": "2024-12-19 18:30:00"
  }
}
```

### 4. 更新通知

**接口地址**: `PUT /admin/notifications/{id}`

**功能描述**: 更新指定通知的信息（仅限草稿状态）

**路径参数**:
- `id`: 通知ID，必填，整数

**请求参数**: (参数格式同创建通知，所有字段均为可选)

**响应示例**:
```json
{
  "code": 200,
  "message": "通知更新成功",
  "data": {
    "id": 3,
    "title": "新菜品推荐（已更新）",
    "estimated_receivers": 2256,
    "updated_at": "2024-12-19 18:35:00"
  }
}
```

### 5. 发送通知

**接口地址**: `POST /admin/notifications/{id}/send`

**功能描述**: 立即发送指定通知

**路径参数**:
- `id`: 通知ID，必填，整数

**请求参数**:
```json
{
  "confirm": true,              // 确认发送，必填，布尔值
  "test_mode": false            // 测试模式，可选，默认false
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "通知发送成功",
  "data": {
    "id": 3,
    "status": "sent",
    "sent_at": "2024-12-19 18:40:00",
    "total_receivers": 2156,
    "estimated_completion": "2024-12-19 18:45:00",
    "job_id": "notification_job_20241219_184000"
  }
}
```

### 6. 批量操作通知

**接口地址**: `POST /admin/notifications/batch`

**功能描述**: 批量操作多个通知

**请求参数**:
```json
{
  "action": "send",             // 操作类型，必填：send, cancel, delete
  "notification_ids": [3, 4, 5], // 通知ID列表，必填
  "confirm": true               // 确认操作，必填，布尔值
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "批量操作完成",
  "data": {
    "action": "send",
    "total_count": 3,
    "success_count": 3,
    "failed_count": 0,
    "results": [
      {
        "id": 3,
        "status": "sent",
        "message": "发送成功"
      },
      {
        "id": 4,
        "status": "sent",
        "message": "发送成功"
      },
      {
        "id": 5,
        "status": "sent",
        "message": "发送成功"
      }
    ],
    "processed_at": "2024-12-19 18:45:00"
  }
}
```

### 7. 获取通知配置

**接口地址**: `GET /admin/notifications/settings`

**功能描述**: 获取通知系统配置

**响应示例**:
```json
{
  "code": 200,
  "message": "获取成功",
  "data": {
    "channels": {
      "push": {
        "enabled": true,
        "provider": "firebase",
        "daily_limit": 10000,
        "rate_limit": 100
      },
      "email": {
        "enabled": true,
        "provider": "smtp",
        "daily_limit": 5000,
        "rate_limit": 50
      },
      "sms": {
        "enabled": true,
        "provider": "aliyun",
        "daily_limit": 1000,
        "rate_limit": 10
      }
    },
    "templates": [
      {
        "id": "system_maintenance",
        "name": "系统维护通知模板",
        "type": "system",
        "channels": ["push", "email"],
        "variables": ["maintenance_time", "duration"]
      },
      {
        "id": "promotion",
        "name": "促销活动通知模板",
        "type": "promotion",
        "channels": ["push", "email"],
        "variables": ["product_name", "discount"]
      }
    ],
    "rules": {
      "max_daily_notifications": 20,
      "min_send_interval": 300,
      "auto_retry_failed": true,
      "max_retry_attempts": 3,
      "priority_queue_enabled": true
    },
    "statistics": {
      "today_sent": 234,
      "today_limit": 10000,
      "usage_rate": 2.34,
      "success_rate": 97.8
    }
  }
}
```

### 8. 更新通知配置

**接口地址**: `PUT /admin/notifications/settings`

**功能描述**: 更新通知系统配置

**请求参数**:
```json
{
  "channels": {                 // 渠道配置，可选
    "push": {
      "enabled": true,
      "daily_limit": 10000,
      "rate_limit": 100
    },
    "email": {
      "enabled": true,
      "daily_limit": 5000
    }
  },
  "rules": {                    // 规则配置，可选
    "max_daily_notifications": 25,
    "min_send_interval": 300,
    "auto_retry_failed": true,
    "max_retry_attempts": 3
  }
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "配置更新成功",
  "data": {
    "updated_sections": ["channels", "rules"],
    "updated_at": "2024-12-19 18:50:00",
    "restart_required": false
  }
}
```

## 数据模型

### 通知表 (notifications)

| 字段名 | 类型 | 长度 | 是否必填 | 默认值 | 描述 |
|--------|------|------|----------|--------|------|
| id | int | 11 | 是 | AUTO_INCREMENT | 主键ID |
| title | varchar | 100 | 是 | - | 通知标题 |
| content | text | - | 是 | - | 通知内容 |
| type | varchar | 20 | 是 | - | 通知类型：system, order, promotion, maintenance |
| priority | varchar | 20 | 是 | 'normal' | 优先级：low, normal, high, urgent |
| status | varchar | 20 | 是 | 'draft' | 状态：draft, sent, failed, cancelled |
| receiver_type | varchar | 20 | 是 | - | 接收者类型：all, user, admin, group |
| receiver_filters | json | - | 否 | NULL | 接收者筛选条件 |
| channels | json | - | 是 | - | 推送渠道列表 |
| channel_settings | json | - | 否 | NULL | 渠道设置 |
| attachments | json | - | 否 | NULL | 附件信息 |
| sender_id | int | 11 | 是 | - | 发送人ID |
| sender_name | varchar | 50 | 是 | - | 发送人姓名 |
| scheduled_at | datetime | - | 否 | NULL | 定时发送时间 |
| sent_at | datetime | - | 否 | NULL | 实际发送时间 |
| receiver_count | int | 11 | 否 | 0 | 接收者数量 |
| read_count | int | 11 | 否 | 0 | 已读数量 |
| clicked_count | int | 11 | 否 | 0 | 点击数量 |
| created_at | datetime | - | 是 | CURRENT_TIMESTAMP | 创建时间 |
| updated_at | datetime | - | 是 | CURRENT_TIMESTAMP | 更新时间 |

### 通知发送记录表 (notification_logs)

| 字段名 | 类型 | 长度 | 是否必填 | 默认值 | 描述 |
|--------|------|------|----------|--------|------|
| id | int | 11 | 是 | AUTO_INCREMENT | 主键ID |
| notification_id | int | 11 | 是 | - | 通知ID |
| user_id | int | 11 | 是 | - | 用户ID |
| channel | varchar | 20 | 是 | - | 推送渠道 |
| status | varchar | 20 | 是 | - | 状态：sent, delivered, read, clicked, failed |
| error_message | varchar | 500 | 否 | NULL | 错误信息 |
| delivered_at | datetime | - | 否 | NULL | 送达时间 |
| read_at | datetime | - | 否 | NULL | 阅读时间 |
| clicked_at | datetime | - | 否 | NULL | 点击时间 |
| created_at | datetime | - | 是 | CURRENT_TIMESTAMP | 创建时间 |

## 错误码说明

| 错误码 | 描述 | 解决方案 |
|--------|------|----------|
| 12001 | 通知不存在 | 检查通知ID是否正确 |
| 12002 | 通知状态不允许操作 | 检查通知当前状态 |
| 12003 | 通知类型无效 | 使用有效的通知类型 |
| 12004 | 优先级无效 | 使用有效的优先级 |
| 12005 | 接收者类型无效 | 使用有效的接收者类型 |
| 12006 | 推送渠道无效 | 检查推送渠道配置 |
| 12007 | 定时发送时间无效 | 设置正确的未来时间 |
| 12008 | 接收者数量为0 | 检查接收者筛选条件 |
| 12009 | 推送渠道未启用 | 启用相应的推送渠道 |
| 12010 | 发送频率超限 | 降低发送频率或提升限额 |
| 12011 | 日发送量超限 | 等待次日或提升限额 |
| 12012 | 通知内容过长 | 缩短通知内容 |
| 12013 | 附件大小超限 | 减小附件大小 |
| 12014 | 模板不存在 | 检查模板ID是否正确 |
| 12015 | 权限不足 | 检查通知管理权限 |

## 业务逻辑说明

### 通知状态流转
- `draft`: 草稿状态，可编辑修改
- `sent`: 已发送状态，不可修改
- `failed`: 发送失败状态
- `cancelled`: 已取消状态

### 优先级处理
- `urgent`: 紧急通知，立即发送
- `high`: 高优先级，优先队列处理
- `normal`: 普通优先级，正常队列处理
- `low`: 低优先级，闲时发送

### 推送渠道管理
- 支持多渠道同时推送
- 各渠道独立配置和限流
- 失败自动重试机制

### 接收者筛选
- 支持按用户组、角色、餐厅筛选
- 支持指定用户ID列表
- 动态计算接收者数量

## 测试用例

```bash
# 获取通知列表
curl -X GET "http://localhost:8080/admin/notifications?page=1&limit=20&type=system" \
  -H "Authorization: Bearer {token}"

# 获取通知详情
curl -X GET "http://localhost:8080/admin/notifications/1" \
  -H "Authorization: Bearer {token}"

# 创建通知
curl -X POST "http://localhost:8080/admin/notifications" \
  -H "Authorization: Bearer {token}" \
  -H "Content-Type: application/json" \
  -d '{
    "title": "新菜品推荐",
    "content": "川菜窗口新增多款美味菜品，欢迎品尝",
    "type": "promotion",
    "receiver_type": "user",
    "channels": ["push", "email"]
  }'

# 发送通知
curl -X POST "http://localhost:8080/admin/notifications/3/send" \
  -H "Authorization: Bearer {token}" \
  -H "Content-Type: application/json" \
  -d '{
    "confirm": true
  }'

# 批量操作
curl -X POST "http://localhost:8080/admin/notifications/batch" \
  -H "Authorization: Bearer {token}" \
  -H "Content-Type: application/json" \
  -d '{
    "action": "send",
    "notification_ids": [3, 4, 5],
    "confirm": true
  }'
```

## 更新日志

- v1.0.0 (2024-12-19): 初始版本
- 计划添加个性化推荐通知功能
- 计划添加A/B测试功能
- 计划添加通知效果分析功能 