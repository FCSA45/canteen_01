# 提现功能 API 开发文档

## 概述
提现功能模块提供余额提现、银行卡绑定、提现记录等功能。

## API列表

### 1. 申请提现
**接口地址：** `POST /api/withdraw/apply`

**请求参数：**
```json
{
  "amount": "number",
  "withdrawType": "alipay|wechat|bank_card",
  "accountInfo": {
    "alipay": {
      "account": "string",
      "realName": "string"
    },
    "wechat": {
      "openid": "string",
      "nickname": "string"
    },
    "bank_card": {
      "cardId": "number",
      "bankName": "string",
      "cardNumber": "string",
      "cardHolder": "string"
    }
  },
  "remark": "string",
  "password": "string"
}
```

**响应数据：**
```json
{
  "code": 200,
  "message": "提现申请成功",
  "data": {
    "withdrawId": "number",
    "withdrawNo": "string",
    "amount": "number",
    "fee": "number",
    "actualAmount": "number",
    "expectedArrival": "string",
    "status": "pending"
  }
}
```

### 2. 获取提现记录
**接口地址：** `GET /api/withdraw/records`

**请求参数：**
```
page: number (页码，默认1)
limit: number (每页数量，默认20)
status: string (pending|processing|success|failed|cancelled)
startDate: string (开始日期)
endDate: string (结束日期)
type: string (all|alipay|wechat|bank_card)
```

**响应数据：**
```json
{
  "code": 200,
  "data": {
    "records": [
      {
        "id": "number",
        "withdrawNo": "string",
        "amount": "number",
        "fee": "number",
        "actualAmount": "number",
        "type": "alipay",
        "typeText": "支付宝",
        "accountInfo": {
          "account": "string",
          "maskedAccount": "138****8888"
        },
        "status": "success",
        "statusText": "提现成功",
        "applyTime": "string",
        "processTime": "string",
        "completeTime": "string",
        "remark": "string",
        "failReason": "string"
      }
    ],
    "total": "number",
    "summary": {
      "totalAmount": "number",
      "successAmount": "number",
      "pendingAmount": "number",
      "totalFee": "number"
    }
  }
}
```

### 3. 获取提现详情
**接口地址：** `GET /api/withdraw/{id}`

**响应数据：**
```json
{
  "code": 200,
  "data": {
    "id": "number",
    "withdrawNo": "string",
    "amount": "number",
    "fee": "number",
    "actualAmount": "number",
    "type": "alipay",
    "accountInfo": {
      "account": "string",
      "realName": "string"
    },
    "status": "success",
    "statusText": "提现成功",
    "timeline": [
      {
        "status": "pending",
        "statusText": "申请提现",
        "time": "string",
        "description": "提现申请已提交"
      },
      {
        "status": "processing",
        "statusText": "处理中",
        "time": "string",
        "description": "正在处理提现请求"
      },
      {
        "status": "success",
        "statusText": "提现成功",
        "time": "string",
        "description": "已转账到指定账户"
      }
    ],
    "remark": "string",
    "applyTime": "string",
    "expectedTime": "string",
    "completeTime": "string"
  }
}
```

### 4. 取消提现
**接口地址：** `PUT /api/withdraw/{id}/cancel`

**请求参数：**
```json
{
  "reason": "string",
  "password": "string"
}
```

### 5. 获取提现配置
**接口地址：** `GET /api/withdraw/config`

**响应数据：**
```json
{
  "code": 200,
  "data": {
    "minAmount": "number",
    "maxAmount": "number",
    "dailyLimit": "number",
    "monthlyLimit": "number",
    "fees": {
      "alipay": {
        "rate": "0.001",
        "min": "0.1",
        "max": "25"
      },
      "wechat": {
        "rate": "0.001",
        "min": "0.1",
        "max": "25"
      },
      "bank_card": {
        "rate": "0.002",
        "min": "2",
        "max": "50"
      }
    },
    "supportedTypes": [
      {
        "type": "alipay",
        "name": "支付宝",
        "icon": "string",
        "enabled": "boolean",
        "description": "实时到账"
      }
    ],
    "workingHours": {
      "start": "09:00",
      "end": "18:00",
      "weekends": "boolean"
    }
  }
}
```

### 6. 获取银行卡列表
**接口地址：** `GET /api/withdraw/bank-cards`

**响应数据：**
```json
{
  "code": 200,
  "data": [
    {
      "id": "number",
      "bankName": "string",
      "bankCode": "string",
      "cardNumber": "string",
      "maskedCardNumber": "****1234",
      "cardHolder": "string",
      "cardType": "debit",
      "cardTypeText": "储蓄卡",
      "isDefault": "boolean",
      "status": "active",
      "bindTime": "string"
    }
  ]
}
```

### 7. 绑定银行卡
**接口地址：** `POST /api/withdraw/bank-cards`

**请求参数：**
```json
{
  "cardNumber": "string",
  "cardHolder": "string",
  "bankName": "string",
  "bankCode": "string",
  "cardType": "debit|credit",
  "phone": "string",
  "idCard": "string",
  "smsCode": "string",
  "isDefault": "boolean"
}
```

### 8. 删除银行卡
**接口地址：** `DELETE /api/withdraw/bank-cards/{id}`

### 9. 设置默认银行卡
**接口地址：** `PUT /api/withdraw/bank-cards/{id}/default`

### 10. 验证提现密码
**接口地址：** `POST /api/withdraw/verify-password`

**请求参数：**
```json
{
  "password": "string"
}
```

### 11. 获取提现统计
**接口地址：** `GET /api/withdraw/statistics`

**响应数据：**
```json
{
  "code": 200,
  "data": {
    "today": {
      "count": "number",
      "amount": "number",
      "fee": "number"
    },
    "thisMonth": {
      "count": "number",
      "amount": "number",
      "fee": "number"
    },
    "total": {
      "count": "number",
      "amount": "number",
      "fee": "number"
    },
    "chartData": [
      {
        "date": "string",
        "amount": "number",
        "count": "number"
      }
    ]
  }
}
```

### 12. 获取支持的银行列表
**接口地址：** `GET /api/withdraw/banks`

**响应数据：**
```json
{
  "code": 200,
  "data": [
    {
      "code": "ICBC",
      "name": "中国工商银行",
      "icon": "string",
      "color": "string",
      "enabled": "boolean",
      "fee": {
        "rate": "0.002",
        "min": "2",
        "max": "50"
      }
    }
  ]
}
```

### 13. 计算提现手续费
**接口地址：** `POST /api/withdraw/calculate-fee`

**请求参数：**
```json
{
  "amount": "number",
  "type": "alipay|wechat|bank_card"
}
```

**响应数据：**
```json
{
  "code": 200,
  "data": {
    "amount": "number",
    "fee": "number",
    "actualAmount": "number",
    "feeRate": "string"
  }
}
```

## 错误码说明

| 错误码 | 说明 |
|--------|------|
| 140001 | 提现金额不能为空 |
| 140002 | 提现金额不能小于最低限额 |
| 140003 | 提现金额超出每日限额 |
| 140004 | 提现金额超出每月限额 |
| 140005 | 余额不足 |
| 140006 | 提现密码错误 |
| 140007 | 银行卡信息错误 |
| 140008 | 提现申请不存在 |
| 140009 | 提现状态不允许取消 |
| 140010 | 非工作时间暂停提现 |
| 140011 | 账户被冻结，无法提现 |
| 140012 | 实名信息不匹配 |

## 数据库表结构

### withdrawals 表
```sql
CREATE TABLE `withdrawals` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `withdraw_no` varchar(32) NOT NULL COMMENT '提现单号',
  `amount` decimal(10,2) NOT NULL COMMENT '提现金额',
  `fee` decimal(10,2) DEFAULT '0.00' COMMENT '手续费',
  `actual_amount` decimal(10,2) NOT NULL COMMENT '实际到账金额',
  `type` varchar(20) NOT NULL COMMENT '提现方式',
  `account_info` json NOT NULL COMMENT '账户信息',
  `status` tinyint(1) NOT NULL DEFAULT '1' COMMENT '状态 1-待处理 2-处理中 3-成功 4-失败 5-已取消',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `fail_reason` varchar(500) DEFAULT NULL COMMENT '失败原因',
  `third_party_no` varchar(64) DEFAULT NULL COMMENT '第三方单号',
  `processed_at` timestamp NULL DEFAULT NULL COMMENT '处理时间',
  `completed_at` timestamp NULL DEFAULT NULL COMMENT '完成时间',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `withdraw_no` (`withdraw_no`),
  KEY `idx_user_status` (`user_id`,`status`),
  KEY `idx_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
```

### withdraw_bank_cards 表
```sql
CREATE TABLE `withdraw_bank_cards` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `bank_name` varchar(100) NOT NULL COMMENT '银行名称',
  `bank_code` varchar(20) NOT NULL COMMENT '银行代码',
  `card_number` varchar(32) NOT NULL COMMENT '银行卡号',
  `card_holder` varchar(50) NOT NULL COMMENT '持卡人姓名',
  `card_type` varchar(20) NOT NULL COMMENT '卡类型',
  `phone` varchar(20) DEFAULT NULL COMMENT '预留手机号',
  `id_card` varchar(20) DEFAULT NULL COMMENT '身份证号',
  `is_default` tinyint(1) DEFAULT '0' COMMENT '是否默认',
  `status` tinyint(1) DEFAULT '1' COMMENT '状态 1-正常 2-禁用',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_user` (`user_id`),
  KEY `idx_card_number` (`card_number`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
```

### withdraw_logs 表
```sql
CREATE TABLE `withdraw_logs` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `withdraw_id` bigint(20) NOT NULL COMMENT '提现ID',
  `status` tinyint(1) NOT NULL COMMENT '状态',
  `description` varchar(500) NOT NULL COMMENT '状态描述',
  `operator_id` bigint(20) DEFAULT NULL COMMENT '操作人ID',
  `operator_type` varchar(20) DEFAULT 'system' COMMENT '操作人类型',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_withdraw` (`withdraw_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
``` 