# 库存管理API开发文档

## 概述

库存管理模块负责食堂物料的全生命周期管理，包括物料信息维护、入出库操作、库存预警、补货管理、盘点统计等功能。

## API基础信息

- **模块名称**: 库存管理 (Inventory Management)
- **基础路径**: `/admin/inventory`
- **认证方式**: Bearer Token
- **数据格式**: JSON

## API列表

### 1. 获取库存列表

**接口地址**: `GET /admin/inventory`

**功能描述**: 获取库存物料列表，支持分页、筛选和搜索

**请求参数**:
```json
{
  "page": 1,                    // 页码，可选，默认1
  "limit": 10,                  // 每页数量，可选，默认10
  "keyword": "土豆",            // 搜索关键词(物料名称/编码)，可选
  "type": "vegetable",          // 物料类型筛选，可选：vegetable, meat, seasoning, staple
  "status": "sufficient",       // 库存状态筛选，可选：sufficient, warning, insufficient
  "restaurant_id": 1,           // 餐厅ID筛选，可选
  "supplier_id": 1,             // 供应商ID筛选，可选
  "stock_min": 0,               // 最低库存，可选
  "stock_max": 1000,            // 最高库存，可选
  "sort": "updated_at",         // 排序字段，可选：name, stock, threshold, updated_at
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
        "name": "土豆",
        "code": "MAT001",
        "type": "vegetable",
        "type_name": "蔬菜",
        "description": "新鲜土豆",
        "unit": "斤",
        "stock": 50,
        "threshold": 100,
        "warning_threshold": 20,
        "cost_price": 3.50,
        "supplier_id": 1,
        "supplier_name": "绿色农场",
        "restaurant_id": 1,
        "restaurant_name": "中央食堂一楼",
        "storage_location": "冷藏库A区",
        "shelf_life": 30,
        "status": "warning",
        "last_in_time": "2024-12-18 08:30:00",
        "last_out_time": "2024-12-19 09:15:00",
        "created_at": "2024-01-15 00:00:00",
        "updated_at": "2024-12-19 09:15:00"
      }
    ],
    "total": 50,
    "page": 1,
    "limit": 10,
    "pages": 5,
    "statistics": {
      "total_materials": 50,
      "sufficient_count": 30,
      "warning_count": 15,
      "insufficient_count": 5,
      "total_value": 15680.50
    }
  }
}
```

### 2. 获取库存详情

**接口地址**: `GET /admin/inventory/{id}`

**功能描述**: 获取指定物料的详细库存信息

**路径参数**:
- `id`: 物料ID，必填，整数

**响应示例**:
```json
{
  "code": 200,
  "message": "获取成功",
  "data": {
    "id": 1,
    "name": "土豆",
    "code": "MAT001",
    "type": "vegetable",
    "type_name": "蔬菜",
    "description": "优质新鲜土豆，产地山东",
    "specification": "中等大小",
    "unit": "斤",
    "stock": 50,
    "threshold": 100,
    "warning_threshold": 20,
    "cost_price": 3.50,
    "market_price": 4.20,
    "supplier_id": 1,
    "supplier_name": "绿色农场",
    "supplier_contact": "13800138001",
    "restaurant_id": 1,
    "restaurant_name": "中央食堂一楼",
    "storage_location": "冷藏库A区",
    "shelf_life": 30,
    "production_date": "2024-12-15",
    "expiry_date": "2025-01-14",
    "status": "warning",
    "image": "https://example.com/materials/potato.jpg",
    "last_in_time": "2024-12-18 08:30:00",
    "last_out_time": "2024-12-19 09:15:00",
    "total_in": 500,
    "total_out": 450,
    "safety_stock": 10,
    "procurement_cycle": 7,
    "recent_records": [
      {
        "id": 100,
        "type": "in",
        "quantity": 100,
        "unit_price": 3.50,
        "amount": 350.00,
        "operator": "张三",
        "remark": "正常采购",
        "created_at": "2024-12-18 08:30:00"
      }
    ],
    "created_at": "2024-01-15 00:00:00",
    "updated_at": "2024-12-19 09:15:00"
  }
}
```

### 3. 创建物料

**接口地址**: `POST /admin/inventory`

**功能描述**: 创建新的物料记录

**请求参数**:
```json
{
  "name": "白菜",               // 物料名称，必填，字符串，1-50字符
  "code": "MAT002",             // 物料编码，可选，字符串，自动生成
  "type": "vegetable",          // 物料类型，必填：vegetable, meat, seasoning, staple
  "description": "新鲜白菜",    // 描述，可选，字符串，最大200字符
  "specification": "大棵",      // 规格，可选，字符串
  "unit": "斤",                 // 单位，必填，字符串
  "threshold": 50,              // 库存预警阈值，必填，整数，>0
  "warning_threshold": 10,      // 库存警告阈值，可选，整数
  "cost_price": 2.80,           // 成本价，可选，数字
  "market_price": 3.50,         // 市场价，可选，数字
  "supplier_id": 1,             // 供应商ID，可选，整数
  "restaurant_id": 1,           // 餐厅ID，必填，整数
  "storage_location": "冷藏库B区", // 存储位置，可选，字符串
  "shelf_life": 15,             // 保质期(天)，可选，整数
  "safety_stock": 5,            // 安全库存，可选，整数
  "procurement_cycle": 5,       // 采购周期(天)，可选，整数
  "image": "image_file"         // 物料图片，可选，文件上传
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "创建成功",
  "data": {
    "id": 10,
    "name": "白菜",
    "code": "MAT002",
    "type": "vegetable",
    "unit": "斤",
    "stock": 0,
    "threshold": 50,
    "status": "insufficient",
    "created_at": "2024-12-19 10:30:00"
  }
}
```

### 4. 更新物料信息

**接口地址**: `PUT /admin/inventory/{id}`

**功能描述**: 更新指定物料的基本信息

**路径参数**:
- `id`: 物料ID，必填，整数

**请求参数**: (参数格式同创建物料，所有字段均为可选)

**响应示例**:
```json
{
  "code": 200,
  "message": "更新成功",
  "data": {
    "id": 1,
    "name": "更新后的物料名称",
    "updated_at": "2024-12-19 10:35:00"
  }
}
```

### 5. 删除物料

**接口地址**: `DELETE /admin/inventory/{id}`

**功能描述**: 删除指定物料（软删除）

**路径参数**:
- `id`: 物料ID，必填，整数

**响应示例**:
```json
{
  "code": 200,
  "message": "删除成功",
  "data": null
}
```

### 6. 入库操作

**接口地址**: `POST /admin/inventory/{id}/stock-in`

**功能描述**: 物料入库操作

**路径参数**:
- `id`: 物料ID，必填，整数

**请求参数**:
```json
{
  "quantity": 100,             // 入库数量，必填，数字，>0
  "unit_price": 3.50,          // 单价，可选，数字
  "supplier_id": 1,            // 供应商ID，可选，整数
  "production_date": "2024-12-19", // 生产日期，可选，日期格式
  "expiry_date": "2025-01-18", // 到期日期，可选，日期格式
  "batch_no": "BATCH20241219", // 批次号，可选，字符串
  "storage_location": "冷藏库A区", // 存储位置，可选，字符串
  "remark": "正常采购入库",     // 备注，可选，字符串
  "receipt_no": "GRN20241219001" // 入库单号，可选，字符串
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "入库成功",
  "data": {
    "record_id": 100,
    "material_id": 1,
    "material_name": "土豆",
    "quantity": 100,
    "unit_price": 3.50,
    "amount": 350.00,
    "new_stock": 150,
    "operator": "张三",
    "operation_time": "2024-12-19 10:40:00"
  }
}
```

### 7. 出库操作

**接口地址**: `POST /admin/inventory/{id}/stock-out`

**功能描述**: 物料出库操作

**路径参数**:
- `id`: 物料ID，必填，整数

**请求参数**:
```json
{
  "quantity": 20,              // 出库数量，必填，数字，>0
  "purpose": "production",     // 出库用途，必填：production, sale, loss, transfer
  "cost_center": "厨房A",      // 成本中心，可选，字符串
  "recipient": "李四",         // 领用人，可选，字符串
  "dish_id": 1,                // 关联菜品ID，可选，整数
  "remark": "菜品制作用料",     // 备注，可选，字符串
  "issue_no": "ISS20241219001" // 出库单号，可选，字符串
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "出库成功",
  "data": {
    "record_id": 101,
    "material_id": 1,
    "material_name": "土豆",
    "quantity": 20,
    "unit_price": 3.50,
    "amount": 70.00,
    "new_stock": 30,
    "operator": "张三",
    "operation_time": "2024-12-19 10:45:00",
    "warning": "库存已低于预警阈值"
  }
}
```

### 8. 库存调整

**接口地址**: `PUT /admin/inventory/{id}/adjust`

**功能描述**: 库存数量调整操作

**路径参数**:
- `id`: 物料ID，必填，整数

**请求参数**:
```json
{
  "adjust_type": "set",        // 调整类型，必填：set, add, subtract
  "quantity": 80,              // 调整数量，必填，数字
  "reason": "盘点差异",        // 调整原因，必填，字符串
  "remark": "盘点发现库存不符", // 备注，可选，字符串
  "reference_no": "ADJ20241219001" // 调整单号，可选，字符串
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "库存调整成功",
  "data": {
    "record_id": 102,
    "material_id": 1,
    "material_name": "土豆",
    "old_stock": 30,
    "new_stock": 80,
    "adjust_quantity": 50,
    "adjust_type": "set",
    "operator": "张三",
    "operation_time": "2024-12-19 10:50:00"
  }
}
```

### 9. 获取库存记录

**接口地址**: `GET /admin/inventory/{id}/records`

**功能描述**: 获取指定物料的库存变动记录

**路径参数**:
- `id`: 物料ID，必填，整数

**请求参数**:
```json
{
  "page": 1,                   // 页码，可选，默认1
  "limit": 20,                 // 每页数量，可选，默认20
  "type": "in",                // 记录类型筛选，可选：in, out, adjust
  "date_start": "2024-12-01",  // 开始日期，可选
  "date_end": "2024-12-19",    // 结束日期，可选
  "operator": "张三"           // 操作人筛选，可选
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
        "id": 100,
        "type": "in",
        "type_name": "入库",
        "quantity": 100,
        "unit_price": 3.50,
        "amount": 350.00,
        "before_stock": 50,
        "after_stock": 150,
        "supplier_name": "绿色农场",
        "purpose": "采购入库",
        "batch_no": "BATCH20241219",
        "receipt_no": "GRN20241219001",
        "operator": "张三",
        "remark": "正常采购入库",
        "created_at": "2024-12-18 08:30:00"
      }
    ],
    "total": 25,
    "page": 1,
    "limit": 20,
    "pages": 2,
    "summary": {
      "total_in": 500,
      "total_out": 350,
      "total_adjust": 10,
      "current_value": 560.00
    }
  }
}
```

### 10. 获取库存预警设置

**接口地址**: `GET /admin/inventory/alert-settings`

**功能描述**: 获取库存预警相关设置

**响应示例**:
```json
{
  "code": 200,
  "message": "获取成功",
  "data": {
    "global_settings": {
      "enable_alerts": true,
      "check_frequency": 60,
      "alert_methods": ["email", "system"],
      "alert_recipients": [
        {
          "type": "email",
          "address": "manager@example.com"
        }
      ]
    },
    "threshold_settings": {
      "default_warning_ratio": 0.3,
      "default_critical_ratio": 0.1,
      "auto_reorder": false,
      "reorder_quantity_ratio": 1.5
    },
    "notification_rules": [
      {
        "condition": "below_warning",
        "message_template": "物料 {name} 库存不足，当前库存 {stock} {unit}",
        "enabled": true
      },
      {
        "condition": "below_critical", 
        "message_template": "紧急：物料 {name} 库存严重不足，当前库存 {stock} {unit}",
        "enabled": true
      }
    ]
  }
}
```

### 11. 更新库存预警设置

**接口地址**: `PUT /admin/inventory/alert-settings`

**功能描述**: 更新库存预警配置

**请求参数**:
```json
{
  "global_settings": {
    "enable_alerts": true,       // 启用预警，必填，布尔值
    "check_frequency": 30,       // 检查频率(分钟)，可选，整数
    "alert_methods": ["email", "system"], // 预警方式，可选，数组
    "alert_recipients": [        // 预警接收人，可选，数组
      {
        "type": "email",
        "address": "manager@example.com"
      }
    ]
  },
  "threshold_settings": {
    "default_warning_ratio": 0.2, // 默认预警比例，可选，数字0-1
    "default_critical_ratio": 0.05, // 默认严重预警比例，可选，数字0-1
    "auto_reorder": true,        // 自动补货，可选，布尔值
    "reorder_quantity_ratio": 2.0 // 补货数量比例，可选，数字
  }
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "设置更新成功",
  "data": {
    "updated_at": "2024-12-19 10:55:00"
  }
}
```

### 12. 批量导入物料

**接口地址**: `POST /admin/inventory/batch-import`

**功能描述**: 批量导入物料数据

**请求参数**: multipart/form-data
- `file`: Excel文件，必填，支持.xlsx格式
- `update_existing`: 是否更新已存在物料，可选，布尔值，默认false

**响应示例**:
```json
{
  "code": 200,
  "message": "导入成功",
  "data": {
    "total_rows": 100,
    "success_count": 95,
    "failed_count": 5,
    "updated_count": 10,
    "created_count": 85,
    "failed_rows": [
      {
        "row": 15,
        "name": "无效物料",
        "error": "物料类型不支持"
      },
      {
        "row": 23,
        "name": "重复编码",
        "error": "物料编码已存在"
      }
    ],
    "import_summary": {
      "import_time": "2024-12-19 11:00:00",
      "operator": "张三",
      "file_name": "materials_20241219.xlsx"
    }
  }
}
```

### 13. 导出库存数据

**接口地址**: `GET /admin/inventory/export`

**功能描述**: 导出库存数据报表

**请求参数**:
```json
{
  "type": "excel",             // 导出类型，可选：excel, csv，默认excel
  "format": "current",         // 导出格式，可选：current, detailed, summary
  "restaurant_id": 1,          // 餐厅ID筛选，可选
  "material_type": "vegetable", // 物料类型筛选，可选
  "status": "warning",         // 状态筛选，可选
  "include_records": true,     // 是否包含出入库记录，可选，默认false
  "date_start": "2024-12-01",  // 开始日期，可选
  "date_end": "2024-12-19"     // 结束日期，可选
}
```

**响应示例**: 文件下载

## 数据模型

### 库存物料表 (inventory_materials)

| 字段名 | 类型 | 长度 | 是否必填 | 默认值 | 描述 |
|--------|------|------|----------|--------|------|
| id | int | 11 | 是 | AUTO_INCREMENT | 主键ID |
| name | varchar | 50 | 是 | - | 物料名称 |
| code | varchar | 20 | 是 | - | 物料编码，唯一 |
| type | varchar | 20 | 是 | - | 物料类型 |
| description | varchar | 200 | 否 | NULL | 物料描述 |
| specification | varchar | 100 | 否 | NULL | 规格说明 |
| unit | varchar | 20 | 是 | - | 计量单位 |
| stock | decimal | 12,3 | 是 | 0.000 | 当前库存 |
| threshold | decimal | 12,3 | 是 | - | 库存预警阈值 |
| warning_threshold | decimal | 12,3 | 否 | NULL | 库存警告阈值 |
| cost_price | decimal | 10,3 | 否 | NULL | 成本价 |
| market_price | decimal | 10,3 | 否 | NULL | 市场价 |
| supplier_id | int | 11 | 否 | NULL | 供应商ID |
| restaurant_id | int | 11 | 是 | - | 餐厅ID |
| storage_location | varchar | 100 | 否 | NULL | 存储位置 |
| shelf_life | int | 11 | 否 | NULL | 保质期(天) |
| safety_stock | decimal | 12,3 | 否 | 0.000 | 安全库存 |
| procurement_cycle | int | 11 | 否 | 7 | 采购周期(天) |
| image | varchar | 255 | 否 | NULL | 物料图片 |
| status | varchar | 20 | 是 | 'sufficient' | 状态 |
| last_in_time | datetime | - | 否 | NULL | 最后入库时间 |
| last_out_time | datetime | - | 否 | NULL | 最后出库时间 |
| total_in | decimal | 15,3 | 否 | 0.000 | 累计入库量 |
| total_out | decimal | 15,3 | 否 | 0.000 | 累计出库量 |
| deleted_at | datetime | - | 否 | NULL | 软删除时间 |
| created_at | datetime | - | 是 | CURRENT_TIMESTAMP | 创建时间 |
| updated_at | datetime | - | 是 | CURRENT_TIMESTAMP | 更新时间 |

### 库存记录表 (inventory_records)

| 字段名 | 类型 | 长度 | 是否必填 | 默认值 | 描述 |
|--------|------|------|----------|--------|------|
| id | int | 11 | 是 | AUTO_INCREMENT | 主键ID |
| material_id | int | 11 | 是 | - | 物料ID |
| type | varchar | 20 | 是 | - | 记录类型：in, out, adjust |
| quantity | decimal | 12,3 | 是 | - | 变动数量 |
| unit_price | decimal | 10,3 | 否 | NULL | 单价 |
| amount | decimal | 12,2 | 否 | NULL | 金额 |
| before_stock | decimal | 12,3 | 是 | - | 变动前库存 |
| after_stock | decimal | 12,3 | 是 | - | 变动后库存 |
| purpose | varchar | 50 | 否 | NULL | 用途/原因 |
| supplier_id | int | 11 | 否 | NULL | 供应商ID |
| batch_no | varchar | 50 | 否 | NULL | 批次号 |
| production_date | date | - | 否 | NULL | 生产日期 |
| expiry_date | date | - | 否 | NULL | 到期日期 |
| receipt_no | varchar | 50 | 否 | NULL | 单据号 |
| cost_center | varchar | 50 | 否 | NULL | 成本中心 |
| recipient | varchar | 50 | 否 | NULL | 领用人 |
| dish_id | int | 11 | 否 | NULL | 关联菜品ID |
| operator_id | int | 11 | 是 | - | 操作人ID |
| operator_name | varchar | 50 | 是 | - | 操作人姓名 |
| remark | text | - | 否 | NULL | 备注 |
| created_at | datetime | - | 是 | CURRENT_TIMESTAMP | 创建时间 |

## 错误码说明

| 错误码 | 描述 | 解决方案 |
|--------|------|----------|
| 6001 | 物料不存在 | 检查物料ID是否正确 |
| 6002 | 物料名称已存在 | 使用不同的物料名称 |
| 6003 | 物料编码已存在 | 使用不同的物料编码 |
| 6004 | 库存数量不足 | 检查当前库存是否充足 |
| 6005 | 入库数量必须大于0 | 确保入库数量为正数 |
| 6006 | 出库数量必须大于0 | 确保出库数量为正数 |
| 6007 | 出库数量超过当前库存 | 减少出库数量或增加库存 |
| 6008 | 供应商不存在 | 检查供应商ID是否正确 |
| 6009 | 餐厅不存在 | 检查餐厅ID是否正确 |
| 6010 | 预警阈值设置无效 | 确保阈值大于0且合理 |
| 6011 | 导入文件格式错误 | 使用正确的Excel模板 |
| 6012 | 批次号已存在 | 使用不同的批次号 |
| 6013 | 保质期已过期 | 检查物料是否过期 |
| 6014 | 存储位置不存在 | 检查存储位置配置 |
| 6015 | 权限不足 | 检查操作权限 |

## 业务逻辑说明

### 库存状态管理
- `sufficient`: 库存充足，库存量 > 预警阈值
- `warning`: 库存预警，预警阈值 >= 库存量 > 警告阈值  
- `insufficient`: 库存不足，库存量 <= 警告阈值

### 自动预警规则
- 库存低于预警阈值时发送预警通知
- 库存低于警告阈值时发送紧急通知
- 支持邮件、系统消息等多种通知方式
- 可配置检查频率和通知模板

### 出入库业务流程
- 入库：更新库存数量，记录入库信息，检查预警状态
- 出库：检查库存充足性，更新库存数量，记录出库信息
- 调整：盘点差异调整，记录调整原因和数量

### 成本计算
- 支持加权平均成本法
- 记录每次入库的单价和批次
- 出库时按加权平均价计算成本

## 测试用例

```bash
# 获取库存列表
curl -X GET "http://localhost:8080/admin/inventory?page=1&limit=10&type=vegetable" \
  -H "Authorization: Bearer {token}"

# 创建物料
curl -X POST "http://localhost:8080/admin/inventory" \
  -H "Authorization: Bearer {token}" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "胡萝卜",
    "type": "vegetable",
    "unit": "斤",
    "threshold": 30,
    "cost_price": 2.50,
    "restaurant_id": 1
  }'

# 入库操作
curl -X POST "http://localhost:8080/admin/inventory/1/stock-in" \
  -H "Authorization: Bearer {token}" \
  -H "Content-Type: application/json" \
  -d '{
    "quantity": 100,
    "unit_price": 3.50,
    "supplier_id": 1,
    "remark": "正常采购入库"
  }'

# 出库操作
curl -X POST "http://localhost:8080/admin/inventory/1/stock-out" \
  -H "Authorization: Bearer {token}" \
  -H "Content-Type: application/json" \
  -d '{
    "quantity": 20,
    "purpose": "production",
    "dish_id": 1,
    "remark": "菜品制作用料"
  }'
```

## 更新日志

- v1.0.0 (2024-12-19): 初始版本
- 计划添加自动补货功能
- 计划添加供应商管理集成
- 计划添加成本分析报表 