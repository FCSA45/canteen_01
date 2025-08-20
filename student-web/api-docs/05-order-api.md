# 订单管理 API 开发文档

## 概述
订单管理模块提供订单创建、状态跟踪、支付管理、评价等完整订单生命周期功能。

## API列表

### 1. 创建订单
**接口地址：** `POST /api/orders`

**请求参数：**
```json
{
  "cartItems": [
    {
      "dishId": "number",
      "quantity": "number",
      "specifications": "object",
      "price": "number"
    }
  ],
  "orderType": "number",
  "canteenId": "number",
  "deliveryAddress": {
    "addressId": "number",
    "name": "string",
    "phone": "string",
    "address": "string",
    "building": "string",
    "room": "string"
  },
  "pickupTime": "string",
  "paymentMethod": "string",
  "couponId": "number",
  "remark": "string",
  "usePoints": "number"
}
```

**响应数据：**
```json
{
  "code": 200,
  "message": "订单创建成功",
  "data": {
    "orderId": "number",
    "orderNo": "string",
    "totalAmount": "number",
    "actualAmount": "number",
    "estimatedTime": "number",
    "queueNumber": "string",
    "paymentInfo": {
      "paymentId": "number",
      "paymentMethod": "string",
      "needPay": "boolean",
      "paymentData": "object"
    }
  }
}
```

### 2. 获取订单列表
**接口地址：** `GET /api/orders`

**请求参数：**
```
page: number (页码，默认1)
limit: number (每页数量，默认20)
status: number (订单状态筛选)
type: number (订单类型筛选)
startDate: string (开始日期)
endDate: string (结束日期)
keyword: string (搜索关键词)
```

**响应数据：**
```json
{
  "code": 200,
  "data": {
    "list": [
      {
        "id": "number",
        "orderNo": "string",
        "type": "number",
        "typeText": "堂食|外卖",
        "status": "number",
        "statusText": "string",
        "canteenId": "number",
        "canteenName": "string",
        "totalAmount": "number",
        "actualAmount": "number",
        "discountAmount": "number",
        "itemCount": "number",
        "items": [
          {
            "dishId": "number",
            "dishName": "string",
            "dishImage": "string",
            "quantity": "number",
            "price": "number",
            "specifications": "object"
          }
        ],
        "queueNumber": "string",
        "estimatedTime": "number",
        "pickupTime": "string",
        "rating": "number",
        "canRate": "boolean",
        "canCancel": "boolean",
        "canRefund": "boolean",
        "createdAt": "string"
      }
    ],
    "total": "number",
    "page": "number",
    "limit": "number",
    "statusCounts": {
      "all": "number",
      "pending": "number",
      "paid": "number",
      "preparing": "number",
      "ready": "number",
      "completed": "number",
      "cancelled": "number"
    }
  }
}
```

### 3. 获取订单详情
**接口地址：** `GET /api/orders/{id}`

**响应数据：**
```json
{
  "code": 200,
  "data": {
    "id": "number",
    "orderNo": "string",
    "type": "number",
    "typeText": "string",
    "status": "number",
    "statusText": "string",
    "paymentStatus": "number",
    "paymentStatusText": "string",
    "canteenInfo": {
      "id": "number",
      "name": "string",
      "address": "string",
      "phone": "string"
    },
    "windowInfo": {
      "id": "number",
      "name": "string",
      "floor": "number",
      "position": "string"
    },
    "items": [
      {
        "id": "number",
        "dishId": "number",
        "dishName": "string",
        "dishImage": "string",
        "quantity": "number",
        "price": "number",
        "totalAmount": "number",
        "specifications": "object"
      }
    ],
    "amount": {
      "dishAmount": "number",
      "deliveryFee": "number",
      "discountAmount": "number",
      "totalAmount": "number",
      "actualAmount": "number",
      "pointsUsed": "number",
      "pointsEarned": "number"
    },
    "coupon": {
      "id": "number",
      "name": "string",
      "discountAmount": "number"
    },
    "deliveryAddress": {
      "name": "string",
      "phone": "string",
      "address": "string",
      "building": "string",
      "room": "string"
    },
    "timeline": [
      {
        "status": "string",
        "statusText": "string",
        "time": "string",
        "description": "string"
      }
    ],
    "queueInfo": {
      "queueNumber": "string",
      "currentNumber": "string",
      "waitingCount": "number",
      "estimatedTime": "number"
    },
    "pickupTime": "string",
    "remark": "string",
    "rating": "number",
    "reviewContent": "string",
    "cancelReason": "string",
    "actions": {
      "canPay": "boolean",
      "canCancel": "boolean",
      "canConfirm": "boolean",
      "canRate": "boolean",
      "canRefund": "boolean",
      "canReorder": "boolean",
      "canRemind": "boolean",
      "canComplain": "boolean"
    },
    "createdAt": "string",
    "paidAt": "string",
    "completedAt": "string"
  }
}
```

### 4. 取消订单
**接口地址：** `PUT /api/orders/{id}/cancel`

**请求参数：**
```json
{
  "reason": "string",
  "reasonType": "string"
}
```

### 5. 确认收货
**接口地址：** `PUT /api/orders/{id}/confirm`

**请求参数：**
```json
{
  "confirmType": "pickup|delivery",
  "photos": ["string"]
}
```

### 6. 申请退款
**接口地址：** `POST /api/orders/{id}/refund`

**请求参数：**
```json
{
  "reason": "string",
  "reasonType": "string",
  "amount": "number",
  "photos": ["string"],
  "description": "string"
}
```

### 7. 重新下单
**接口地址：** `POST /api/orders/{id}/reorder`

**响应数据：**
```json
{
  "code": 200,
  "data": {
    "cartItems": [
      {
        "dishId": "number",
        "quantity": "number",
        "specifications": "object",
        "available": "boolean",
        "reason": "string"
      }
    ],
    "unavailableItems": ["number"],
    "canProceed": "boolean",
    "message": "string"
  }
}
```

### 8. 获取订单状态
**接口地址：** `GET /api/orders/{id}/status`

**响应数据：**
```json
{
  "code": 200,
  "data": {
    "orderId": "number",
    "status": "number",
    "statusText": "string",
    "queueNumber": "string",
    "currentNumber": "string",
    "waitingCount": "number",
    "estimatedTime": "number",
    "lastUpdated": "string"
  }
}
```

### 9. 获取物流信息
**接口地址：** `GET /api/orders/{id}/logistics`

**响应数据：**
```json
{
  "code": 200,
  "data": {
    "orderId": "number",
    "deliveryStatus": "string",
    "deliveryMan": {
      "name": "string",
      "phone": "string",
      "avatar": "string"
    },
    "estimatedTime": "number",
    "realTimeLocation": {
      "latitude": "number",
      "longitude": "number",
      "lastUpdated": "string"
    },
    "timeline": [
      {
        "status": "string",
        "time": "string",
        "description": "string",
        "location": "string"
      }
    ]
  }
}
```

### 10. 订单评价
**接口地址：** `POST /api/orders/{id}/rate`

**请求参数：**
```json
{
  "rating": "number",
  "content": "string",
  "images": ["string"],
  "tags": ["string"],
  "dishRatings": [
    {
      "dishId": "number",
      "rating": "number",
      "tags": ["string"]
    }
  ],
  "deliveryRating": "number",
  "serviceRating": "number"
}
```

### 11. 催单
**接口地址：** `POST /api/orders/{id}/remind`

**响应数据：**
```json
{
  "code": 200,
  "data": {
    "canRemind": "boolean",
    "nextRemindTime": "string",
    "remindCount": "number",
    "maxRemindCount": "number",
    "message": "string"
  }
}
```

### 12. 获取订单统计
**接口地址：** `GET /api/orders/stats`

**请求参数：**
```
period: string (week|month|year)
```

**响应数据：**
```json
{
  "code": 200,
  "data": {
    "totalOrders": "number",
    "totalAmount": "number",
    "avgAmount": "number",
    "completedOrders": "number",
    "cancelledOrders": "number",
    "favoriteCanteen": {
      "id": "number",
      "name": "string",
      "orderCount": "number"
    },
    "favoriteDishes": [
      {
        "dishId": "number",
        "dishName": "string",
        "orderCount": "number"
      }
    ],
    "monthlyTrend": [
      {
        "month": "string",
        "orders": "number",
        "amount": "number"
      }
    ]
  }
}
```

### 13. 获取排队信息
**接口地址：** `GET /api/orders/{id}/queue`

### 14. 预估配送时间
**接口地址：** `POST /api/orders/estimate-delivery`

**请求参数：**
```json
{
  "canteenId": "number",
  "addressId": "number",
  "orderTime": "string",
  "dishCount": "number"
}
```

### 15. 获取订单小票
**接口地址：** `GET /api/orders/{id}/receipt`

**响应数据：**
```json
{
  "code": 200,
  "data": {
    "orderId": "number",
    "orderNo": "string",
    "receiptUrl": "string",
    "receiptData": {
      "qrCode": "string",
      "items": "array",
      "amount": "object",
      "timestamp": "string"
    }
  }
}
```

### 16. 申请发票
**接口地址：** `POST /api/orders/{id}/invoice`

**请求参数：**
```json
{
  "type": "personal|company",
  "title": "string",
  "taxNumber": "string",
  "email": "string",
  "phone": "string",
  "address": "string",
  "bank": "string",
  "bankAccount": "string"
}
```

### 17. 分享订单
**接口地址：** `POST /api/orders/{id}/share`

### 18. 投诉订单
**接口地址：** `POST /api/orders/{id}/complain`

**请求参数：**
```json
{
  "type": "string",
  "reason": "string",
  "description": "string",
  "images": ["string"],
  "phone": "string"
}
```

### 19. 订单延时配送
**接口地址：** `PUT /api/orders/{id}/delay`

**请求参数：**
```json
{
  "delayMinutes": "number",
  "reason": "string"
}
```

### 20. 修改配送地址
**接口地址：** `PUT /api/orders/{id}/delivery-address`

**请求参数：**
```json
{
  "addressId": "number",
  "reason": "string"
}
```

## 错误码说明

| 错误码 | 说明 |
|--------|------|
| 80001 | 订单不存在 |
| 80002 | 订单状态不允许此操作 |
| 80003 | 订单已支付，无法取消 |
| 80004 | 订单未支付，无法确认 |
| 80005 | 超出退款时限 |
| 80006 | 催单过于频繁 |
| 80007 | 配送地址超出范围 |
| 80008 | 库存不足，无法重新下单 |

## 数据库表结构

### orders 表
```sql
CREATE TABLE `orders` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `order_no` varchar(32) NOT NULL COMMENT '订单号',
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `canteen_id` bigint(20) NOT NULL COMMENT '食堂ID',
  `window_id` bigint(20) DEFAULT NULL COMMENT '主要窗口ID',
  `type` tinyint(1) NOT NULL DEFAULT '1' COMMENT '订单类型 1-堂食 2-外卖',
  `status` tinyint(1) NOT NULL DEFAULT '1' COMMENT '订单状态 1-待支付 2-已支付 3-制作中 4-待取餐 5-已完成 6-已取消 7-退款中 8-已退款',
  `payment_status` tinyint(1) DEFAULT '0' COMMENT '支付状态 0-未支付 1-已支付 2-退款中 3-已退款',
  `total_amount` decimal(10,2) NOT NULL COMMENT '订单总金额',
  `dish_amount` decimal(10,2) NOT NULL COMMENT '菜品金额',
  `delivery_fee` decimal(8,2) DEFAULT '0.00' COMMENT '配送费',
  `discount_amount` decimal(8,2) DEFAULT '0.00' COMMENT '优惠金额',
  `actual_amount` decimal(10,2) NOT NULL COMMENT '实际支付金额',
  `points_used` int(11) DEFAULT '0' COMMENT '使用积分',
  `points_earned` int(11) DEFAULT '0' COMMENT '获得积分',
  `coupon_id` bigint(20) DEFAULT NULL COMMENT '使用的优惠券ID',
  `delivery_address` json DEFAULT NULL COMMENT '配送地址',
  `pickup_time` datetime DEFAULT NULL COMMENT '预约取餐时间',
  `remark` varchar(255) DEFAULT NULL COMMENT '备注',
  `queue_number` varchar(20) DEFAULT NULL COMMENT '排队号',
  `estimated_time` int(11) DEFAULT '0' COMMENT '预计制作时间(分钟)',
  `rating` decimal(3,2) DEFAULT NULL COMMENT '订单评分',
  `review_content` text COMMENT '订单评价',
  `cancel_reason` varchar(255) DEFAULT NULL COMMENT '取消原因',
  `paid_at` timestamp NULL DEFAULT NULL COMMENT '支付时间',
  `completed_at` timestamp NULL DEFAULT NULL COMMENT '完成时间',
  `cancelled_at` timestamp NULL DEFAULT NULL COMMENT '取消时间',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `order_no` (`order_no`),
  KEY `idx_user` (`user_id`),
  KEY `idx_canteen` (`canteen_id`),
  KEY `idx_status` (`status`),
  KEY `idx_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
```

### order_items 表
```sql
CREATE TABLE `order_items` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `order_id` bigint(20) NOT NULL COMMENT '订单ID',
  `dish_id` bigint(20) NOT NULL COMMENT '菜品ID',
  `dish_name` varchar(100) NOT NULL COMMENT '菜品名称',
  `dish_image` varchar(255) DEFAULT NULL COMMENT '菜品图片',
  `quantity` int(11) NOT NULL COMMENT '数量',
  `price` decimal(8,2) NOT NULL COMMENT '单价',
  `specifications` json DEFAULT NULL COMMENT '规格信息',
  `total_amount` decimal(10,2) NOT NULL COMMENT '小计金额',
  `rating` tinyint(1) DEFAULT NULL COMMENT '菜品评分',
  `rating_tags` json DEFAULT NULL COMMENT '评分标签',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_order` (`order_id`),
  KEY `idx_dish` (`dish_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
```

### order_status_logs 表
```sql
CREATE TABLE `order_status_logs` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `order_id` bigint(20) NOT NULL COMMENT '订单ID',
  `old_status` tinyint(1) DEFAULT NULL COMMENT '原状态',
  `new_status` tinyint(1) NOT NULL COMMENT '新状态',
  `remark` varchar(255) DEFAULT NULL COMMENT '备注',
  `operator_type` varchar(20) DEFAULT 'system' COMMENT '操作类型 user|admin|system',
  `operator_id` bigint(20) DEFAULT NULL COMMENT '操作人ID',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_order` (`order_id`),
  KEY `idx_status` (`new_status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
``` 