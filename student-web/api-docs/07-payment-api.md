# 支付系统 API 开发文档

## 概述
支付系统模块提供多种支付方式、退款处理、账单管理等完整支付解决方案。

## API列表

### 1. 创建支付订单
**接口地址：** `POST /api/payment/create`

**请求参数：**
```json
{
  "orderId": "number",
  "method": "alipay|wechat|balance|bank_card|hybrid",
  "amount": "number",
  "returnUrl": "string",
  "notifyUrl": "string",
  "clientType": "web|app|mini"
}
```

**响应数据：**
```json
{
  "code": 200,
  "data": {
    "paymentId": "number",
    "paymentNo": "string",
    "method": "string",
    "amount": "number",
    "paymentData": {
      "alipay": {
        "orderString": "string",
        "qrCode": "string"
      },
      "wechat": {
        "prepayId": "string",
        "qrCode": "string",
        "jsapi": "object"
      }
    },
    "paymentUrl": "string",
    "expireTime": "string"
  }
}
```

### 2. 支付宝支付
**接口地址：** `POST /api/payment/alipay`

**请求参数：**
```json
{
  "orderId": "number",
  "amount": "number",
  "subject": "string",
  "returnUrl": "string",
  "notifyUrl": "string"
}
```

### 3. 微信支付
**接口地址：** `POST /api/payment/wechat`

**请求参数：**
```json
{
  "orderId": "number", 
  "amount": "number",
  "description": "string",
  "openid": "string",
  "notifyUrl": "string"
}
```

### 4. 余额支付
**接口地址：** `POST /api/payment/balance`

**请求参数：**
```json
{
  "orderId": "number",
  "amount": "number",
  "password": "string"
}
```

### 5. 银行卡支付
**接口地址：** `POST /api/payment/bank-card`

**请求参数：**
```json
{
  "orderId": "number",
  "amount": "number",
  "cardId": "number",
  "cvv": "string",
  "password": "string"
}
```

### 6. 混合支付
**接口地址：** `POST /api/payment/hybrid`

**请求参数：**
```json
{
  "orderId": "number",
  "totalAmount": "number",
  "methods": [
    {
      "method": "balance",
      "amount": "number"
    },
    {
      "method": "alipay",
      "amount": "number"
    }
  ]
}
```

### 7. 查询支付状态
**接口地址：** `GET /api/payment/{id}/status`

**响应数据：**
```json
{
  "code": 200,
  "data": {
    "paymentId": "number",
    "paymentNo": "string",
    "orderId": "number",
    "status": "number",
    "statusText": "待支付|支付成功|支付失败|已退款",
    "amount": "number",
    "method": "string",
    "thirdPartyNo": "string",
    "paidAt": "string",
    "failReason": "string"
  }
}
```

### 8. 取消支付
**接口地址：** `PUT /api/payment/{id}/cancel`

### 9. 申请退款
**接口地址：** `POST /api/payment/refund`

**请求参数：**
```json
{
  "paymentId": "number",
  "orderId": "number",
  "amount": "number",
  "reason": "string",
  "refundType": "full|partial"
}
```

### 10. 查询退款状态
**接口地址：** `GET /api/payment/refund/{id}/status`

### 11. 获取支付方式列表
**接口地址：** `GET /api/payment/methods`

**响应数据：**
```json
{
  "code": 200,
  "data": [
    {
      "method": "alipay",
      "name": "支付宝",
      "icon": "string",
      "enabled": "boolean",
      "fee": "number",
      "description": "string",
      "limits": {
        "min": "number",
        "max": "number",
        "daily": "number"
      }
    }
  ]
}
```

### 12. 绑定银行卡
**接口地址：** `POST /api/payment/bank-cards`

**请求参数：**
```json
{
  "cardNumber": "string",
  "cardHolder": "string",
  "bankName": "string",
  "cardType": "debit|credit",
  "phone": "string",
  "smsCode": "string"
}
```

### 13. 获取银行卡列表
**接口地址：** `GET /api/payment/bank-cards`

### 14. 删除银行卡
**接口地址：** `DELETE /api/payment/bank-cards/{id}`

### 15. 设置支付密码
**接口地址：** `POST /api/payment/set-password`

**请求参数：**
```json
{
  "password": "string",
  "confirmPassword": "string",
  "smsCode": "string"
}
```

### 16. 验证支付密码
**接口地址：** `POST /api/payment/verify-password`

### 17. 获取支付记录
**接口地址：** `GET /api/payment/history`

**请求参数：**
```
page: number
limit: number
status: number
method: string
startDate: string
endDate: string
```

### 18. 获取账单
**接口地址：** `GET /api/payment/bill`

**请求参数：**
```
year: number
month: number
type: string (all|income|expense)
```

**响应数据：**
```json
{
  "code": 200,
  "data": {
    "summary": {
      "totalIncome": "number",
      "totalExpense": "number",
      "netAmount": "number",
      "transactionCount": "number"
    },
    "transactions": [
      {
        "id": "number",
        "type": "income|expense",
        "amount": "number",
        "method": "string",
        "description": "string",
        "orderId": "number",
        "createdAt": "string"
      }
    ],
    "dailyStats": [
      {
        "date": "string",
        "income": "number",
        "expense": "number"
      }
    ]
  }
}
```

### 19. 导出账单
**接口地址：** `POST /api/payment/export-bill`

### 20. 获取支付限额
**接口地址：** `GET /api/payment/limits`

### 21. 获取支付统计
**接口地址：** `GET /api/payment/stats`

## 错误码说明

| 错误码 | 说明 |
|--------|------|
| 100001 | 支付金额不能为空 |
| 100002 | 支付金额超出限制 |
| 100003 | 支付密码错误 |
| 100004 | 余额不足 |
| 100005 | 银行卡信息错误 |
| 100006 | 支付超时 |
| 100007 | 退款金额超出限制 |
| 100008 | 不支持退款 |

## 数据库表结构

### payments 表
```sql
CREATE TABLE `payments` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `payment_no` varchar(32) NOT NULL COMMENT '支付单号',
  `order_id` bigint(20) NOT NULL COMMENT '订单ID',
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `method` varchar(20) NOT NULL COMMENT '支付方式',
  `amount` decimal(10,2) NOT NULL COMMENT '支付金额',
  `status` tinyint(1) NOT NULL DEFAULT '0' COMMENT '支付状态',
  `third_party_no` varchar(64) DEFAULT NULL COMMENT '第三方支付单号',
  `callback_data` json DEFAULT NULL COMMENT '回调数据',
  `paid_at` timestamp NULL DEFAULT NULL COMMENT '支付完成时间',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `payment_no` (`payment_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
``` 