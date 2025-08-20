# 订单管理API开发文档

## 概述

订单管理模块负责订单的全生命周期管理，包括订单创建、状态流转、支付处理、退款管理、统计分析等功能。

## API基础信息

- **模块名称**: 订单管理 (Order Management)
- **基础路径**: `/admin/orders`
- **认证方式**: Bearer Token
- **数据格式**: JSON

## API列表

### 1. 获取订单列表

**接口地址**: `GET /admin/orders`

**功能描述**: 获取订单列表信息，支持分页、筛选和搜索

**请求参数**:
```json
{
  "page": 1,                    // 页码，可选，默认1
  "limit": 20,                  // 每页数量，可选，默认20
  "keyword": "20241219001",     // 搜索关键词(订单号/用户手机号)，可选
  "status": "pending",          // 订单状态筛选，可选：pending, paid, preparing, ready, completed, cancelled, refunded
  "pay_status": "paid",         // 支付状态筛选，可选：unpaid, paid, refunding, refunded
  "user_id": 123,               // 用户ID筛选，可选
  "window_id": 1,               // 窗口ID筛选，可选
  "restaurant_id": 1,           // 餐厅ID筛选，可选
  "date_start": "2024-12-01",   // 开始日期，可选，格式YYYY-MM-DD
  "date_end": "2024-12-19",     // 结束日期，可选，格式YYYY-MM-DD
  "amount_min": 10.00,          // 最低金额，可选
  "amount_max": 100.00,         // 最高金额，可选
  "payment_method": "wechat",   // 支付方式筛选，可选：balance, alipay, wechat, bank_card
  "sort": "created_at",         // 排序字段，可选：created_at, pay_amount, pay_time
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
        "order_no": "20241219001",
        "user_id": 123,
        "user_info": {
          "id": 123,
          "nickname": "张同学",
          "phone": "138****1234",
          "avatar": "https://example.com/avatar.jpg"
        },
        "window_id": 1,
        "window_name": "特色炒菜",
        "restaurant_id": 1,
        "restaurant_name": "中央食堂一楼",
        "total_amount": 38.60,
        "discount_amount": 3.60,
        "pay_amount": 35.00,
        "status": "pending",
        "pay_status": "unpaid",
        "pay_method": null,
        "pay_time": null,
        "prepared_time": null,
        "picked_time": null,
        "estimated_time": 15,
        "queue_number": "A001",
        "items_count": 2,
        "remark": "少放辣椒",
        "rating": null,
        "created_at": "2024-12-19 12:30:00",
        "updated_at": "2024-12-19 12:30:00"
      }
    ],
    "total": 100,
    "page": 1,
    "limit": 20,
    "pages": 5,
    "statistics": {
      "total_amount": 15680.50,
      "total_orders": 100,
      "avg_amount": 156.81,
      "status_counts": {
        "pending": 15,
        "paid": 20,
        "preparing": 10,
        "ready": 5,
        "completed": 45,
        "cancelled": 3,
        "refunded": 2
      }
    }
  }
}
```

### 2. 获取订单详情

**接口地址**: `GET /admin/orders/{id}`

**功能描述**: 获取指定订单的详细信息

**路径参数**:
- `id`: 订单ID，必填，整数

**响应示例**:
```json
{
  "code": 200,
  "message": "获取成功",
  "data": {
    "id": 1,
    "order_no": "20241219001",
    "user_id": 123,
    "user_info": {
      "id": 123,
      "nickname": "张同学",
      "phone": "13800138000",
      "email": "zhang@example.com",
      "student_id": "2021001",
      "avatar": "https://example.com/avatar.jpg",
      "balance": 156.80
    },
    "window_id": 1,
    "window_name": "特色炒菜",
    "restaurant_id": 1,
    "restaurant_name": "中央食堂一楼",
    "total_amount": 38.60,
    "discount_amount": 3.60,
    "pay_amount": 35.00,
    "status": "pending",
    "pay_status": "unpaid",
    "pay_method": null,
    "pay_time": null,
    "prepared_time": null,
    "picked_time": null,
    "estimated_time": 15,
    "queue_number": "A001",
    "remark": "少放辣椒",
    "cancel_reason": null,
    "refund_reason": null,
    "rating": null,
    "rating_content": null,
    "rating_time": null,
    "items": [
      {
        "id": 1,
        "dish_id": 1,
        "dish_name": "宫保鸡丁",
        "dish_image": "https://example.com/dish1.jpg",
        "price": 18.80,
        "quantity": 1,
        "amount": 18.80,
        "specifications": "中辣"
      },
      {
        "id": 2,
        "dish_id": 2,
        "dish_name": "红烧肉",
        "dish_image": "https://example.com/dish2.jpg",
        "price": 19.80,
        "quantity": 1,
        "amount": 19.80,
        "specifications": "正常"
      }
    ],
    "timeline": [
      {
        "status": "pending",
        "title": "订单创建",
        "description": "用户下单成功",
        "time": "2024-12-19 12:30:00",
        "operator": "系统"
      }
    ],
    "payment_info": {
      "method": null,
      "transaction_id": null,
      "pay_time": null,
      "refund_time": null,
      "refund_amount": 0.00
    },
    "created_at": "2024-12-19 12:30:00",
    "updated_at": "2024-12-19 12:30:00"
  }
}
```

### 3. 更新订单状态

**接口地址**: `PUT /admin/orders/{id}/status`

**功能描述**: 更新订单状态（如接单、制作完成等）

**路径参数**:
- `id`: 订单ID，必填，整数

**请求参数**:
```json
{
  "status": "preparing",        // 订单状态，必填：pending, paid, preparing, ready, completed, cancelled
  "remark": "开始制作",         // 操作备注，可选，字符串
  "estimated_time": 10          // 预计完成时间(分钟)，可选，整数
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "订单状态更新成功",
  "data": {
    "id": 1,
    "order_no": "20241219001",
    "status": "preparing",
    "estimated_time": 10,
    "updated_at": "2024-12-19 12:35:00"
  }
}
```

### 4. 取消订单

**接口地址**: `PUT /admin/orders/{id}/cancel`

**功能描述**: 取消指定订单

**路径参数**:
- `id`: 订单ID，必填，整数

**请求参数**:
```json
{
  "reason": "食材缺货",         // 取消原因，必填，字符串
  "remark": "暂时缺货，建议选择其他菜品", // 备注说明，可选，字符串
  "refund": true                // 是否退款，可选，布尔值，默认true
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "订单取消成功",
  "data": {
    "id": 1,
    "order_no": "20241219001",
    "status": "cancelled",
    "cancel_reason": "食材缺货",
    "refund_amount": 35.00,
    "updated_at": "2024-12-19 12:40:00"
  }
}
```

### 5. 处理退款

**接口地址**: `POST /admin/orders/{id}/refund`

**功能描述**: 处理订单退款申请

**路径参数**:
- `id`: 订单ID，必填，整数

**请求参数**:
```json
{
  "refund_amount": 35.00,       // 退款金额，必填，数字，>0且<=订单金额
  "refund_reason": "用户申请退款", // 退款原因，必填，字符串
  "remark": "特殊情况退款"      // 操作备注，可选，字符串
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "退款处理成功",
  "data": {
    "id": 1,
    "order_no": "20241219001",
    "refund_amount": 35.00,
    "refund_time": "2024-12-19 12:45:00",
    "status": "refunded"
  }
}
```

### 6. 批量更新订单状态

**接口地址**: `PUT /admin/orders/batch-status`

**功能描述**: 批量更新多个订单的状态

**请求参数**:
```json
{
  "ids": [1, 2, 3, 4, 5],       // 订单ID数组，必填
  "status": "preparing",        // 目标状态，必填
  "remark": "批量接单"          // 操作备注，可选
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "批量操作成功",
  "data": {
    "success_count": 4,
    "failed_count": 1,
    "failed_items": [
      {
        "id": 3,
        "reason": "订单状态不允许该操作"
      }
    ]
  }
}
```

### 7. 获取订单统计数据

**接口地址**: `GET /admin/orders/statistics`

**功能描述**: 获取订单相关统计数据

**请求参数**:
```json
{
  "date_start": "2024-12-01",   // 开始日期，可选
  "date_end": "2024-12-19",     // 结束日期，可选
  "restaurant_id": 1,           // 餐厅ID筛选，可选
  "window_id": 1,               // 窗口ID筛选，可选
  "group_by": "day"             // 分组方式，可选：hour, day, week, month
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "获取成功",
  "data": {
    "overview": {
      "total_orders": 1568,
      "total_amount": 45678.90,
      "avg_amount": 29.13,
      "completed_orders": 1320,
      "cancelled_orders": 48,
      "refunded_orders": 12,
      "completion_rate": 84.18,
      "cancel_rate": 3.06
    },
    "status_distribution": {
      "pending": 25,
      "paid": 45,
      "preparing": 32,
      "ready": 18,
      "completed": 1320,
      "cancelled": 48,
      "refunded": 12
    },
    "payment_methods": {
      "wechat": 658,
      "alipay": 542,
      "balance": 298,
      "bank_card": 70
    },
    "trend_data": [
      {
        "date": "2024-12-01",
        "orders": 65,
        "amount": 1889.50
      },
      {
        "date": "2024-12-02",
        "orders": 78,
        "amount": 2156.80
      }
    ],
    "hourly_distribution": [
      {
        "hour": 7,
        "orders": 12,
        "amount": 356.80
      },
      {
        "hour": 11,
        "orders": 89,
        "amount": 2567.90
      },
      {
        "hour": 17,
        "orders": 95,
        "amount": 2789.60
      }
    ],
    "popular_dishes": [
      {
        "dish_id": 1,
        "dish_name": "宫保鸡丁",
        "orders": 158,
        "amount": 2970.40
      }
    ]
  }
}
```

### 8. 获取仪表盘统计

**接口地址**: `GET /admin/orders/dashboard-stats`

**功能描述**: 获取订单管理仪表盘统计数据

**响应示例**:
```json
{
  "code": 200,
  "message": "获取成功",
  "data": {
    "today_orders": 156,
    "today_amount": 4567.80,
    "pending_orders": 25,
    "preparing_orders": 18,
    "ready_orders": 12,
    "completed_orders": 89,
    "cancelled_orders": 3,
    "refunded_orders": 1,
    "growth_rate": {
      "orders": 12.5,
      "amount": 8.9
    },
    "avg_preparation_time": 12.5,
    "avg_wait_time": 8.3,
    "peak_hours": [
      {
        "hour": 11,
        "orders": 45
      },
      {
        "hour": 17,
        "orders": 52
      }
    ]
  }
}
```

### 9. 添加订单备注

**接口地址**: `POST /admin/orders/{id}/notes`

**功能描述**: 为订单添加管理备注

**路径参数**:
- `id`: 订单ID，必填，整数

**请求参数**:
```json
{
  "note": "用户要求加急处理",     // 备注内容，必填，字符串
  "type": "urgent"              // 备注类型，可选：normal, urgent, warning
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "备注添加成功",
  "data": {
    "id": 10,
    "order_id": 1,
    "note": "用户要求加急处理",
    "type": "urgent",
    "operator": "管理员",
    "created_at": "2024-12-19 12:50:00"
  }
}
```

### 10. 更新订单优先级

**接口地址**: `PUT /admin/orders/{id}/priority`

**功能描述**: 更新订单优先级

**路径参数**:
- `id`: 订单ID，必填，整数

**请求参数**:
```json
{
  "priority": "high",           // 优先级，必填：low, normal, high, urgent
  "reason": "VIP用户"           // 调整原因，可选，字符串
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "优先级更新成功",
  "data": {
    "id": 1,
    "order_no": "20241219001",
    "priority": "high",
    "updated_at": "2024-12-19 12:55:00"
  }
}
```

### 11. 发送催单提醒

**接口地址**: `POST /admin/orders/{id}/remind`

**功能描述**: 发送催单提醒给厨房

**路径参数**:
- `id`: 订单ID，必填，整数

**请求参数**:
```json
{
  "message": "用户催单，请加快制作速度" // 提醒消息，可选，字符串
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "催单提醒发送成功",
  "data": {
    "order_id": 1,
    "remind_time": "2024-12-19 13:00:00",
    "message": "用户催单，请加快制作速度"
  }
}
```

### 12. 获取热门菜品

**接口地址**: `GET /admin/orders/hot-dishes`

**功能描述**: 获取热门菜品统计

**请求参数**:
```json
{
  "date_start": "2024-12-01",   // 开始日期，可选
  "date_end": "2024-12-19",     // 结束日期，可选
  "window_id": 1,               // 窗口ID筛选，可选
  "limit": 10                   // 返回数量，可选，默认10
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "获取成功",
  "data": [
    {
      "dish_id": 1,
      "dish_name": "宫保鸡丁",
      "dish_image": "https://example.com/dish1.jpg",
      "category_name": "川菜",
      "orders_count": 158,
      "total_quantity": 195,
      "total_amount": 2970.40,
      "avg_price": 18.80,
      "growth_rate": 12.5
    },
    {
      "dish_id": 2,
      "dish_name": "红烧肉",
      "dish_image": "https://example.com/dish2.jpg",
      "category_name": "经典菜",
      "orders_count": 134,
      "total_quantity": 148,
      "total_amount": 2970.40,
      "avg_price": 19.80,
      "growth_rate": 8.2
    }
  ]
}
```

### 13. 导出订单数据

**接口地址**: `GET /admin/orders/export`

**功能描述**: 导出订单数据报表

**请求参数**:
```json
{
  "type": "excel",             // 导出类型，可选：excel, csv，默认excel
  "date_start": "2024-12-01",  // 开始日期，可选
  "date_end": "2024-12-19",    // 结束日期，可选
  "status": "completed",       // 状态筛选，可选
  "restaurant_id": 1,          // 餐厅ID筛选，可选
  "include": ["basic", "items", "payment"] // 包含的数据类型，可选
}
```

**响应示例**: 文件下载

## 数据模型

### 订单表 (orders)

| 字段名 | 类型 | 长度 | 是否必填 | 默认值 | 描述 |
|--------|------|------|----------|--------|------|
| id | int | 11 | 是 | AUTO_INCREMENT | 主键ID |
| order_no | varchar | 32 | 是 | - | 订单号，唯一 |
| user_id | int | 11 | 是 | - | 用户ID |
| window_id | int | 11 | 是 | - | 窗口ID |
| restaurant_id | int | 11 | 是 | - | 餐厅ID |
| total_amount | decimal | 10,2 | 是 | - | 订单总金额 |
| discount_amount | decimal | 10,2 | 否 | 0.00 | 优惠金额 |
| pay_amount | decimal | 10,2 | 是 | - | 实付金额 |
| status | varchar | 20 | 是 | 'pending' | 订单状态 |
| pay_status | varchar | 20 | 是 | 'unpaid' | 支付状态 |
| pay_method | varchar | 20 | 否 | NULL | 支付方式 |
| pay_time | datetime | - | 否 | NULL | 支付时间 |
| prepared_time | datetime | - | 否 | NULL | 制作完成时间 |
| picked_time | datetime | - | 否 | NULL | 取餐时间 |
| estimated_time | int | 11 | 否 | NULL | 预计等待时间(分钟) |
| queue_number | varchar | 10 | 否 | NULL | 排队号码 |
| remark | text | - | 否 | NULL | 订单备注 |
| cancel_reason | varchar | 200 | 否 | NULL | 取消原因 |
| refund_reason | varchar | 200 | 否 | NULL | 退款原因 |
| rating | tinyint | 1 | 否 | NULL | 评分：1-5 |
| rating_content | text | - | 否 | NULL | 评价内容 |
| rating_time | datetime | - | 否 | NULL | 评价时间 |
| created_at | datetime | - | 是 | CURRENT_TIMESTAMP | 创建时间 |
| updated_at | datetime | - | 是 | CURRENT_TIMESTAMP | 更新时间 |

### 订单详情表 (order_items)

| 字段名 | 类型 | 长度 | 是否必填 | 默认值 | 描述 |
|--------|------|------|----------|--------|------|
| id | int | 11 | 是 | AUTO_INCREMENT | 主键ID |
| order_id | int | 11 | 是 | - | 订单ID |
| dish_id | int | 11 | 是 | - | 菜品ID |
| dish_name | varchar | 100 | 是 | - | 菜品名称 |
| dish_image | varchar | 255 | 否 | NULL | 菜品图片 |
| price | decimal | 10,2 | 是 | - | 单价 |
| quantity | int | 11 | 是 | - | 数量 |
| amount | decimal | 10,2 | 是 | - | 小计金额 |
| specifications | text | - | 否 | NULL | 规格要求 |
| created_at | datetime | - | 是 | CURRENT_TIMESTAMP | 创建时间 |

## 错误码说明

| 错误码 | 描述 | 解决方案 |
|--------|------|----------|
| 4001 | 订单不存在 | 检查订单ID是否正确 |
| 4002 | 订单状态不允许该操作 | 检查订单当前状态 |
| 4003 | 支付金额不匹配 | 检查支付金额 |
| 4004 | 退款金额超出可退金额 | 检查退款金额 |
| 4005 | 订单已经支付 | 订单不能重复支付 |
| 4006 | 订单已经取消 | 已取消订单不能操作 |
| 4007 | 用户不存在 | 检查用户ID |
| 4008 | 窗口不存在或已关闭 | 检查窗口状态 |
| 4009 | 菜品库存不足 | 检查菜品库存 |
| 4010 | 退款处理失败 | 联系支付服务商 |

## 业务逻辑说明

### 订单状态流转
```
pending -> paid -> preparing -> ready -> completed
   ↓         ↓         ↓
cancelled  cancelled  cancelled
   ↓         ↓         ↓
refunded   refunded   refunded
```

### 支付流程
1. 用户下单（状态：pending）
2. 支付成功（状态：paid）
3. 商家接单（状态：preparing）
4. 制作完成（状态：ready）
5. 用户取餐（状态：completed）

### 退款规则
- 未支付订单：直接取消
- 已支付订单：可申请退款
- 制作中订单：需要商家同意退款
- 已完成订单：不允许退款

### 优先级管理
- `urgent`: 紧急订单，优先处理
- `high`: 高优先级（VIP用户等）
- `normal`: 普通优先级
- `low`: 低优先级

## 测试用例

```bash
# 获取订单列表
curl -X GET "http://localhost:8080/admin/orders?page=1&limit=20&status=pending" \
  -H "Authorization: Bearer {token}"

# 更新订单状态
curl -X PUT "http://localhost:8080/admin/orders/1/status" \
  -H "Authorization: Bearer {token}" \
  -H "Content-Type: application/json" \
  -d '{
    "status": "preparing",
    "remark": "开始制作",
    "estimated_time": 10
  }'

# 取消订单
curl -X PUT "http://localhost:8080/admin/orders/1/cancel" \
  -H "Authorization: Bearer {token}" \
  -H "Content-Type: application/json" \
  -d '{
    "reason": "食材缺货",
    "refund": true
  }'

# 批量更新状态
curl -X PUT "http://localhost:8080/admin/orders/batch-status" \
  -H "Authorization: Bearer {token}" \
  -H "Content-Type: application/json" \
  -d '{
    "ids": [1, 2, 3],
    "status": "preparing",
    "remark": "批量接单"
  }'
```

## 更新日志

- v1.0.0 (2024-12-19): 初始版本
- 计划添加订单预约功能
- 计划添加订单评价分析
- 计划添加智能排队算法 