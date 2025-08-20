# 食堂管理API开发文档

## 概述

食堂管理模块负责食堂基础信息的维护和管理，包括食堂创建、编辑、状态管理、统计数据查看等功能，为整个智慧食堂系统提供基础的场所管理服务。

## API基础信息

- **模块名称**: 食堂管理 (Canteen Management)
- **基础路径**: `/admin/canteens`
- **认证方式**: Bearer Token
- **数据格式**: JSON

## API列表

### 1. 获取食堂列表

**接口地址**: `GET /admin/canteens`

**功能描述**: 获取食堂列表，支持分页、筛选和搜索

**请求参数**:
```json
{
  "page": 1,                    // 页码，可选，默认1
  "limit": 10,                  // 每页数量，可选，默认10
  "status": "open",             // 状态筛选，可选：open, closed, renovation
  "keyword": "中央食堂",        // 搜索关键词（食堂名称），可选
  "sort": "created_at",         // 排序字段，可选：name, created_at, updated_at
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
        "name": "中央食堂一楼",
        "code": "CNT001",
        "description": "主校区中央食堂一楼，提供多样化餐饮服务",
        "address": "学校路123号中央食堂1楼",
        "manager": "张主任",
        "manager_phone": "13800138001",
        "open_time": "07:00:00",
        "close_time": "21:00:00",
        "capacity": 500,
        "status": "open",
        "status_name": "营业中",
        "floors_count": 1,
        "windows_count": 8,
        "dishes_count": 156,
        "staff_count": 25,
        "today_revenue": 18650.80,
        "today_orders": 642,
        "efficiency_score": 92.5,
        "created_at": "2024-01-01 00:00:00",
        "updated_at": "2024-12-19 16:30:00"
      },
      {
        "id": 2,
        "name": "中央食堂二楼",
        "code": "CNT002",
        "description": "主校区中央食堂二楼，精品餐饮区域",
        "address": "学校路123号中央食堂2楼",
        "manager": "李主任",
        "manager_phone": "13800138002",
        "open_time": "07:30:00",
        "close_time": "20:00:00",
        "capacity": 300,
        "status": "open",
        "status_name": "营业中",
        "floors_count": 1,
        "windows_count": 6,
        "dishes_count": 89,
        "staff_count": 18,
        "today_revenue": 12850.30,
        "today_orders": 456,
        "efficiency_score": 88.2,
        "created_at": "2024-01-01 00:00:00",
        "updated_at": "2024-12-19 16:30:00"
      }
    ],
    "total": 6,
    "page": 1,
    "limit": 10,
    "pages": 1,
    "statistics": {
      "total_canteens": 6,
      "open_canteens": 5,
      "closed_canteens": 0,
      "renovation_canteens": 1,
      "total_capacity": 2100,
      "total_windows": 32,
      "total_staff": 156
    }
  }
}
```

### 2. 获取食堂详情

**接口地址**: `GET /admin/canteens/{id}`

**功能描述**: 获取指定食堂的详细信息

**路径参数**:
- `id`: 食堂ID，必填，整数

**响应示例**:
```json
{
  "code": 200,
  "message": "获取成功",
  "data": {
    "id": 1,
    "name": "中央食堂一楼",
    "code": "CNT001",
    "description": "主校区中央食堂一楼，提供多样化餐饮服务",
    "address": "学校路123号中央食堂1楼",
    "manager": "张主任",
    "manager_phone": "13800138001",
    "open_time": "07:00:00",
    "close_time": "21:00:00",
    "capacity": 500,
    "area": 800.0,
    "status": "open",
    "facilities": [
      {
        "name": "空调系统",
        "status": "normal",
        "last_maintenance": "2024-11-15"
      },
      {
        "name": "音响系统",
        "status": "normal",
        "last_maintenance": "2024-10-20"
      },
      {
        "name": "消防系统",
        "status": "normal",
        "last_maintenance": "2024-12-01"
      }
    ],
    "floors": [
      {
        "id": 1,
        "name": "一楼",
        "windows_count": 8,
        "capacity": 500
      }
    ],
    "windows": [
      {
        "id": 1,
        "name": "川菜窗口",
        "position": "A01",
        "status": "open",
        "today_revenue": 8956.50
      },
      {
        "id": 2,
        "name": "粤菜窗口",
        "position": "A02",
        "status": "open",
        "today_revenue": 7650.30
      }
    ],
    "today_stats": {
      "revenue": 18650.80,
      "orders": 642,
      "customers": 1285,
      "avg_order_value": 29.05,
      "efficiency_score": 92.5,
      "peak_hour": "12:00-13:00",
      "occupancy_rate": 78.5
    },
    "certifications": [
      {
        "name": "食品经营许可证",
        "number": "SP123456789",
        "valid_until": "2025-12-31",
        "status": "valid"
      },
      {
        "name": "卫生许可证",
        "number": "WS987654321",
        "valid_until": "2025-06-30",
        "status": "valid"
      }
    ],
    "created_at": "2024-01-01 00:00:00",
    "updated_at": "2024-12-19 16:30:00"
  }
}
```

### 3. 创建食堂

**接口地址**: `POST /admin/canteens`

**功能描述**: 创建新的食堂

**请求参数**:
```json
{
  "name": "东区食堂",              // 食堂名称，必填，字符串，1-100字符
  "code": "CNT006",              // 食堂编码，可选，字符串，自动生成
  "description": "东区学生食堂",   // 描述，可选，字符串，最大500字符
  "address": "东区宿舍楼下",      // 地址，必填，字符串，最大200字符
  "manager": "王主任",           // 负责人，必填，字符串，最大50字符
  "manager_phone": "13800138006", // 联系电话，必填，字符串
  "contact_email": "wang@example.com", // 邮箱，可选，字符串
  "capacity": 200,               // 容量，必填，整数，>0
  "area": 300.0,                 // 面积（平方米），可选，小数
  "open_time": "07:00:00",       // 开始营业时间，必填，时间格式HH:mm:ss
  "close_time": "20:00:00",      // 结束营业时间，必填，时间格式HH:mm:ss
  "business_hours": {            // 营业时间，可选
    "breakfast": {
      "enabled": true,
      "start_time": "07:00:00",
      "end_time": "09:00:00"
    },
    "lunch": {
      "enabled": true,
      "start_time": "11:30:00",
      "end_time": "13:30:00"
    },
    "dinner": {
      "enabled": false
    }
  },
  "facilities": [                // 设施列表，可选
    {
      "name": "空调系统",
      "status": "normal"
    }
  ]
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "创建成功",
  "data": {
    "id": 6,
    "name": "东区食堂",
    "code": "CNT006",
    "address": "东区宿舍楼下",
    "capacity": 200,
    "status": "open",
    "created_at": "2024-12-19 17:00:00"
  }
}
```

### 4. 更新食堂信息

**接口地址**: `PUT /admin/canteens/{id}`

**功能描述**: 更新指定食堂的基本信息

**路径参数**:
- `id`: 食堂ID，必填，整数

**请求参数**: (参数格式同创建食堂，所有字段均为可选)

**响应示例**:
```json
{
  "code": 200,
  "message": "更新成功",
  "data": {
    "id": 1,
    "name": "中央食堂一楼（更新后）",
    "updated_at": "2024-12-19 17:05:00"
  }
}
```

### 5. 删除食堂

**接口地址**: `DELETE /admin/canteens/{id}`

**功能描述**: 删除指定食堂（软删除）

**路径参数**:
- `id`: 食堂ID，必填，整数

**响应示例**:
```json
{
  "code": 200,
  "message": "删除成功",
  "data": null
}
```

### 6. 获取食堂统计数据

**接口地址**: `GET /admin/canteens/{id}/statistics`

**功能描述**: 获取指定食堂的统计分析数据

**路径参数**:
- `id`: 食堂ID，必填，整数

**请求参数**:
```json
{
  "timeRange": "week",          // 时间范围，可选：today, week, month，默认week
  "startDate": "2024-12-13",    // 开始日期，可选
  "endDate": "2024-12-19",      // 结束日期，可选
  "metrics": ["revenue", "orders", "customers"] // 统计指标，可选
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "获取成功",
  "data": {
    "canteen_id": 1,
    "canteen_name": "中央食堂一楼",
    "time_range": "2024-12-13 至 2024-12-19",
    "summary": {
      "total_revenue": 125680.50,
      "total_orders": 4256,
      "total_customers": 8954,
      "avg_order_value": 29.52,
      "avg_daily_revenue": 17954.36,
      "occupancy_rate": 76.8,
      "efficiency_score": 91.3,
      "growth_rate": 18.5
    },
    "daily_stats": [
      {
        "date": "2024-12-13",
        "revenue": 16850.30,
        "orders": 578,
        "customers": 1248,
        "occupancy_rate": 72.5,
        "efficiency": 89.2
      },
      {
        "date": "2024-12-14",
        "revenue": 18950.60,
        "orders": 642,
        "customers": 1356,
        "occupancy_rate": 79.8,
        "efficiency": 92.1
      }
    ],
    "window_performance": [
      {
        "window_id": 1,
        "window_name": "川菜窗口",
        "revenue": 58950.30,
        "orders": 1956,
        "percentage": 46.9,
        "efficiency": 94.2
      },
      {
        "window_id": 2,
        "window_name": "粤菜窗口",
        "revenue": 42650.80,
        "orders": 1428,
        "percentage": 33.9,
        "efficiency": 89.6
      }
    ],
    "peak_analysis": {
      "best_day": {
        "date": "2024-12-18",
        "revenue": 21850.90,
        "orders": 758,
        "occupancy_rate": 85.6
      },
      "best_hour": {
        "time": "12:00-13:00",
        "avg_customers": 245,
        "avg_revenue": 3856.80
      },
      "busiest_period": "lunch"
    },
    "trends": {
      "revenue_trend": "up",
      "customer_trend": "up",
      "efficiency_trend": "stable"
    }
  }
}
```

### 7. 更新食堂状态

**接口地址**: `PUT /admin/canteens/{id}/status`

**功能描述**: 更新指定食堂的营业状态

**路径参数**:
- `id`: 食堂ID，必填，整数

**请求参数**:
```json
{
  "status": "renovation",       // 状态，必填：open, closed, renovation
  "reason": "设施维护",          // 状态变更原因，可选，字符串
  "expected_resume": "2024-12-21 07:00:00" // 预期恢复时间，可选
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "状态更新成功",
  "data": {
    "id": 1,
    "status": "renovation",
    "reason": "设施维护",
    "expected_resume": "2024-12-21 07:00:00",
    "updated_at": "2024-12-19 17:10:00"
  }
}
```

### 8. 导出食堂数据

**接口地址**: `GET /admin/canteens/export`

**功能描述**: 导出食堂数据报表

**请求参数**:
```json
{
  "format": "excel",            // 导出格式，可选：excel, csv, pdf，默认excel
  "status": "open",             // 状态筛选，可选
  "include_statistics": true,   // 是否包含统计数据，可选，默认false
  "time_range": "month",        // 统计时间范围，可选：week, month
  "fields": [                   // 导出字段，可选
    "basic_info",
    "business_hours",
    "statistics",
    "facilities"
  ]
}
```

**响应示例**: 文件下载

## 数据模型

### 食堂表 (canteens)

| 字段名 | 类型 | 长度 | 是否必填 | 默认值 | 描述 |
|--------|------|------|----------|--------|------|
| id | int | 11 | 是 | AUTO_INCREMENT | 主键ID |
| name | varchar | 100 | 是 | - | 食堂名称 |
| code | varchar | 20 | 是 | - | 食堂编码，唯一 |
| description | varchar | 500 | 否 | NULL | 食堂描述 |
| address | varchar | 200 | 是 | - | 地址 |
| manager | varchar | 50 | 是 | - | 负责人 |
| manager_phone | varchar | 20 | 是 | - | 联系电话 |
| contact_email | varchar | 100 | 否 | NULL | 邮箱 |
| capacity | int | 11 | 是 | - | 容量 |
| area | decimal | 10,2 | 否 | NULL | 面积（平方米） |
| status | varchar | 20 | 是 | 'open' | 状态：open, closed, renovation |
| business_hours | json | - | 否 | NULL | 营业时间配置 |
| facilities | json | - | 否 | NULL | 设施信息 |
| certifications | json | - | 否 | NULL | 资质证书 |
| deleted_at | datetime | - | 否 | NULL | 软删除时间 |
| created_at | datetime | - | 是 | CURRENT_TIMESTAMP | 创建时间 |
| updated_at | datetime | - | 是 | CURRENT_TIMESTAMP | 更新时间 |

### 食堂状态记录表 (canteen_status_logs)

| 字段名 | 类型 | 长度 | 是否必填 | 默认值 | 描述 |
|--------|------|------|----------|--------|------|
| id | int | 11 | 是 | AUTO_INCREMENT | 主键ID |
| canteen_id | int | 11 | 是 | - | 食堂ID |
| old_status | varchar | 20 | 否 | NULL | 旧状态 |
| new_status | varchar | 20 | 是 | - | 新状态 |
| reason | varchar | 200 | 否 | NULL | 变更原因 |
| expected_resume | datetime | - | 否 | NULL | 预期恢复时间 |
| operator_id | int | 11 | 是 | - | 操作人ID |
| operator_name | varchar | 50 | 是 | - | 操作人姓名 |
| created_at | datetime | - | 是 | CURRENT_TIMESTAMP | 创建时间 |

## 错误码说明

| 错误码 | 描述 | 解决方案 |
|--------|------|----------|
| 15001 | 食堂不存在 | 检查食堂ID是否正确 |
| 15002 | 食堂名称已存在 | 使用不同的食堂名称 |
| 15003 | 食堂编码已存在 | 使用不同的食堂编码 |
| 15004 | 联系电话格式错误 | 检查电话号码格式 |
| 15005 | 邮箱格式错误 | 检查邮箱地址格式 |
| 15006 | 容量必须大于0 | 设置正确的容量值 |
| 15007 | 营业时间格式错误 | 检查时间格式（HH:mm:ss） |
| 15008 | 食堂状态无效 | 使用有效的状态值 |
| 15009 | 面积必须大于0 | 设置正确的面积值 |
| 15010 | 食堂正在营业中，无法删除 | 先停止营业再删除 |
| 15011 | 导出参数无效 | 检查导出格式和字段 |
| 15012 | 权限不足 | 检查食堂管理权限 |
| 15013 | 营业时间冲突 | 检查时间段是否重叠 |
| 15014 | 设施信息格式错误 | 检查设施配置格式 |
| 15015 | 食堂关联数据存在，无法删除 | 先处理关联的窗口和订单数据 |

## 业务逻辑说明

### 食堂状态管理
- `open`: 正常营业状态，所有功能可用
- `closed`: 暂停营业状态，不接受新订单
- `renovation`: 维护状态，系统维护中

### 营业时间配置
- 支持早、中、晚三个时段配置
- 每个时段可独立启用/禁用
- 影响下属窗口的营业时间
- 时间格式为24小时制（HH:mm:ss）

### 容量管理
- 表示食堂最大接待人数
- 用于客流控制和安全管理
- 影响占有率计算

### 编码规则
- 格式：CNT + 三位数字（如CNT001）
- 全系统唯一标识
- 便于系统集成和数据对接

## 测试用例

```bash
# 获取食堂列表
curl -X GET "http://localhost:8080/admin/canteens?page=1&limit=10&status=open" \
  -H "Authorization: Bearer {token}"

# 获取食堂详情
curl -X GET "http://localhost:8080/admin/canteens/1" \
  -H "Authorization: Bearer {token}"

# 创建食堂
curl -X POST "http://localhost:8080/admin/canteens" \
  -H "Authorization: Bearer {token}" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "东区食堂",
    "address": "东区宿舍楼下",
    "manager": "王主任",
    "manager_phone": "13800138006",
    "capacity": 200,
    "area": 300.0,
    "open_time": "07:00:00",
    "close_time": "20:00:00"
  }'

# 更新食堂状态
curl -X PUT "http://localhost:8080/admin/canteens/1/status" \
  -H "Authorization: Bearer {token}" \
  -H "Content-Type: application/json" \
  -d '{
    "status": "renovation",
    "reason": "设施维护",
    "expected_resume": "2024-12-21 07:00:00"
  }'

# 获取食堂统计
curl -X GET "http://localhost:8080/admin/canteens/1/statistics?timeRange=week&metrics[]=revenue&metrics[]=orders" \
  -H "Authorization: Bearer {token}"
```

## 更新日志

- v1.0.0 (2024-12-19): 初始版本
- 计划添加食堂设施管理功能
- 计划添加资质证书管理功能
- 计划添加食堂评估体系功能 