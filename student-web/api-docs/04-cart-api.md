# 购物车 API 开发文档

## 概述
购物车模块提供商品管理、库存检查、优惠计算、结算等核心电商功能。

## API列表

### 1. 获取购物车列表
**接口地址：** `GET /api/cart`

**响应数据：**
```json
{
  "code": 200,
  "data": {
    "items": [
      {
        "id": "number",
        "dishId": "number",
        "dishName": "string",
        "dishImage": "string",
        "price": "number",
        "originalPrice": "number",
        "quantity": "number",
        "specifications": {
          "size": "大份",
          "taste": "微辣"
        },
        "subtotal": "number",
        "canteenId": "number",
        "canteenName": "string",
        "windowId": "number",
        "windowName": "string",
        "stock": "number",
        "isAvailable": "boolean",
        "unavailableReason": "string"
      }
    ],
    "summary": {
      "totalItems": "number",
      "totalAmount": "number",
      "totalOriginalAmount": "number",
      "discountAmount": "number",
      "deliveryFee": "number",
      "finalAmount": "number",
      "availableItems": "number",
      "unavailableItems": "number"
    },
    "coupon": {
      "id": "number",
      "name": "string",
      "discountAmount": "number",
      "canUse": "boolean",
      "reason": "string"
    },
    "deliveryInfo": {
      "addressId": "number",
      "address": "string",
      "deliveryFee": "number",
      "freeDeliveryThreshold": "number",
      "estimatedTime": "number"
    }
  }
}
```

### 2. 添加商品到购物车
**接口地址：** `POST /api/cart/items`

**请求参数：**
```json
{
  "dishId": "number",
  "quantity": "number",
  "specifications": {
    "size": "string",
    "taste": "string"
  },
  "remark": "string"
}
```

**响应数据：**
```json
{
  "code": 200,
  "message": "添加成功",
  "data": {
    "itemId": "number",
    "cartItemCount": "number",
    "totalAmount": "number"
  }
}
```

### 3. 更新购物车商品数量
**接口地址：** `PUT /api/cart/items/{itemId}`

**请求参数：**
```json
{
  "quantity": "number"
}
```

### 4. 删除购物车商品
**接口地址：** `DELETE /api/cart/items/{itemId}`

### 5. 批量删除购物车商品
**接口地址：** `DELETE /api/cart/items/batch`

**请求参数：**
```json
{
  "itemIds": ["number"]
}
```

### 6. 清空购物车
**接口地址：** `DELETE /api/cart/clear`

**请求参数：**
```json
{
  "canteenId": "number"
}
```

### 7. 获取购物车统计
**接口地址：** `GET /api/cart/summary`

**响应数据：**
```json
{
  "code": 200,
  "data": {
    "totalItems": "number",
    "totalAmount": "number",
    "availableItems": "number",
    "unavailableItems": "number",
    "canteenGroups": [
      {
        "canteenId": "number",
        "canteenName": "string",
        "itemCount": "number",
        "amount": "number"
      }
    ]
  }
}
```

### 8. 检查库存
**接口地址：** `POST /api/cart/check-stock`

**请求参数：**
```json
{
  "itemIds": ["number"]
}
```

**响应数据：**
```json
{
  "code": 200,
  "data": {
    "allAvailable": "boolean",
    "items": [
      {
        "itemId": "number",
        "dishId": "number",
        "isAvailable": "boolean",
        "stock": "number",
        "requestQuantity": "number",
        "availableQuantity": "number",
        "reason": "string"
      }
    ],
    "message": "string"
  }
}
```

### 9. 购物车同步
**接口地址：** `POST /api/cart/sync`

**请求参数：**
```json
{
  "localCart": [
    {
      "dishId": "number",
      "quantity": "number",
      "specifications": "object",
      "timestamp": "number"
    }
  ]
}
```

### 10. 合并购物车
**接口地址：** `POST /api/cart/merge`

**请求参数：**
```json
{
  "guestCart": [
    {
      "dishId": "number",
      "quantity": "number",
      "specifications": "object"
    }
  ],
  "mergeStrategy": "add|replace|ask"
}
```

### 11. 获取推荐商品
**接口地址：** `GET /api/cart/recommendations`

**请求参数：**
```
type: string (related|complement|popular)
limit: number (默认10)
```

**响应数据：**
```json
{
  "code": 200,
  "data": [
    {
      "id": "number",
      "name": "string",
      "price": "number",
      "image": "string",
      "rating": "number",
      "salesCount": "number",
      "reason": "经常一起购买|营养搭配|热门推荐"
    }
  ]
}
```

### 12. 计算配送费
**接口地址：** `POST /api/cart/delivery-fee`

**请求参数：**
```json
{
  "addressId": "number",
  "canteenId": "number",
  "amount": "number"
}
```

**响应数据：**
```json
{
  "code": 200,
  "data": {
    "deliveryFee": "number",
    "distance": "number",
    "estimatedTime": "number",
    "freeDeliveryThreshold": "number",
    "needAmount": "number"
  }
}
```

### 13. 应用优惠券
**接口地址：** `POST /api/cart/apply-coupon`

**请求参数：**
```json
{
  "couponId": "number"
}
```

**响应数据：**
```json
{
  "code": 200,
  "data": {
    "couponId": "number",
    "discountAmount": "number",
    "finalAmount": "number",
    "savings": "number"
  }
}
```

### 14. 移除优惠券
**接口地址：** `DELETE /api/cart/remove-coupon`

### 15. 获取可用优惠券
**接口地址：** `GET /api/cart/available-coupons`

**响应数据：**
```json
{
  "code": 200,
  "data": [
    {
      "id": "number",
      "name": "string",
      "type": "number",
      "discountValue": "number",
      "minAmount": "number",
      "maxDiscount": "number",
      "canUse": "boolean",
      "reason": "string",
      "expireTime": "string",
      "estimatedSavings": "number"
    }
  ]
}
```

### 16. 预下单验证
**接口地址：** `POST /api/cart/pre-order`

**请求参数：**
```json
{
  "itemIds": ["number"],
  "addressId": "number",
  "couponId": "number",
  "paymentMethod": "string",
  "orderType": "number",
  "pickupTime": "string",
  "remark": "string"
}
```

**响应数据：**
```json
{
  "code": 200,
  "data": {
    "canOrder": "boolean",
    "errors": [
      {
        "type": "stock|address|coupon|payment",
        "message": "string",
        "itemId": "number"
      }
    ],
    "orderPreview": {
      "dishAmount": "number",
      "deliveryFee": "number",
      "discountAmount": "number",
      "finalAmount": "number",
      "estimatedTime": "number"
    }
  }
}
```

### 17. 选择配送地址
**接口地址：** `POST /api/cart/delivery-address`

**请求参数：**
```json
{
  "addressId": "number"
}
```

### 18. 设置备注信息
**接口地址：** `POST /api/cart/remark`

**请求参数：**
```json
{
  "remark": "string",
  "itemId": "number"
}
```

## 错误码说明

| 错误码 | 说明 |
|--------|------|
| 70001 | 购物车为空 |
| 70002 | 商品不存在 |
| 70003 | 库存不足 |
| 70004 | 商品已下架 |
| 70005 | 超出限购数量 |
| 70006 | 不同食堂商品不能同时下单 |
| 70007 | 优惠券不可用 |
| 70008 | 配送地址超出范围 |

## 数据库表结构

### cart_items 表
```sql
CREATE TABLE `cart_items` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `dish_id` bigint(20) NOT NULL COMMENT '菜品ID',
  `quantity` int(11) NOT NULL DEFAULT '1' COMMENT '数量',
  `specifications` json DEFAULT NULL COMMENT '选择的规格',
  `price` decimal(8,2) NOT NULL COMMENT '加入时的价格',
  `remark` varchar(255) DEFAULT NULL COMMENT '备注',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_dish_spec` (`user_id`,`dish_id`,`specifications`(255)),
  KEY `idx_user` (`user_id`),
  KEY `idx_dish` (`dish_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
```

### cart_coupons 表
```sql
CREATE TABLE `cart_coupons` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `coupon_id` bigint(20) NOT NULL COMMENT '优惠券ID',
  `is_applied` tinyint(1) DEFAULT '0' COMMENT '是否已应用',
  `applied_at` timestamp NULL DEFAULT NULL COMMENT '应用时间',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_coupon` (`user_id`,`coupon_id`),
  KEY `idx_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
```

### cart_recommendations 表  
```sql
CREATE TABLE `cart_recommendations` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `dish_id` bigint(20) NOT NULL COMMENT '推荐菜品ID',
  `reason_type` varchar(50) NOT NULL COMMENT '推荐原因类型',
  `reason_text` varchar(255) DEFAULT NULL COMMENT '推荐原因文本',
  `score` decimal(5,2) DEFAULT '0.00' COMMENT '推荐分数',
  `clicked` tinyint(1) DEFAULT '0' COMMENT '是否已点击',
  `added_to_cart` tinyint(1) DEFAULT '0' COMMENT '是否已加入购物车',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_user_score` (`user_id`,`score`),
  KEY `idx_dish` (`dish_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
``` 