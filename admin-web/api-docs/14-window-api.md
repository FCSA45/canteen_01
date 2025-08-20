# 窗口管理API开发文档

## 概述

窗口管理模块负责食堂各个售餐窗口的详细管理，包括窗口基础信息维护、营业时间设置、状态管理、统计分析、业务配置等功能，为窗口运营提供全面的管理支持。

## API基础信息

- **模块名称**: 窗口管理 (Window Management)
- **基础路径**: `/admin/windows`
- **认证方式**: Bearer Token
- **数据格式**: JSON

## API列表

### 1. 获取窗口列表

**接口地址**: `GET /admin/windows`

**功能描述**: 获取窗口列表，支持分页、筛选和搜索

**请求参数**:
```json
{
  "page": 1,                    // 页码，可选，默认1
  "limit": 10,                  // 每页数量，可选，默认10
  "restaurant_id": 1,           // 餐厅ID筛选，可选
  "floor_id": 1,                // 楼层ID筛选，可选
  "status": "active",           // 状态筛选，可选：active, inactive, maintenance
  "category": "chinese",        // 菜系分类筛选，可选
  "keyword": "川菜",            // 搜索关键词(窗口名称)，可选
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
        "name": "川菜窗口",
        "code": "WIN001",
        "restaurant_id": 1,
        "restaurant_name": "中央食堂一楼",
        "floor_id": 1,
        "floor_name": "一楼",
        "category": "chinese",
        "category_name": "中式菜系",
        "position": "A01",
        "capacity": 50,
        "status": "active",
        "status_name": "营业中",
        "manager": "张三",
        "phone": "13800138001",
        "business_hours": {
          "breakfast": "07:00-09:00",
          "lunch": "11:00-14:00",
          "dinner": "17:00-20:00"
        },
        "dishes_count": 25,
        "today_revenue": 8956.50,
        "today_orders": 298,
        "efficiency_score": 92.5,
        "created_at": "2024-01-15 00:00:00",
        "updated_at": "2024-12-19 15:30:00"
      }
    ],
    "total": 28,
    "page": 1,
    "limit": 10,
    "pages": 3,
    "statistics": {
      "total_windows": 28,
      "active_windows": 26,
      "inactive_windows": 1,
      "maintenance_windows": 1,
      "total_capacity": 1400,
      "total_dishes": 560
    }
  }
}
```

### 2. 获取窗口详情

**接口地址**: `GET /admin/windows/{id}`

**功能描述**: 获取指定窗口的详细信息

**路径参数**:
- `id`: 窗口ID，必填，整数

**响应示例**:
```json
{
  "code": 200,
  "message": "获取成功",
  "data": {
    "id": 1,
    "name": "川菜窗口",
    "code": "WIN001",
    "description": "提供正宗川菜，麻辣鲜香",
    "restaurant_id": 1,
    "restaurant_name": "中央食堂一楼",
    "floor_id": 1,
    "floor_name": "一楼",
    "category": "chinese",
    "category_name": "中式菜系",
    "position": "A01",
    "capacity": 50,
    "status": "active",
    "manager": "张三",
    "phone": "13800138001",
    "email": "zhangsan@example.com",
    "business_hours": {
      "breakfast": {
        "enabled": true,
        "start_time": "07:00",
        "end_time": "09:00"
      },
      "lunch": {
        "enabled": true,
        "start_time": "11:00",
        "end_time": "14:00"
      },
      "dinner": {
        "enabled": true,
        "start_time": "17:00",
        "end_time": "20:00"
      }
    },
    "equipment": [
      {
        "name": "炒菜炉",
        "model": "GH-800",
        "status": "normal",
        "last_maintenance": "2024-12-01"
      },
      {
        "name": "蒸饭柜",
        "model": "ZF-300",
        "status": "normal",
        "last_maintenance": "2024-11-15"
      }
    ],
    "staff": [
      {
        "id": 1,
        "name": "李四",
        "role": "chef",
        "phone": "13800138002"
      },
      {
        "id": 2,
        "name": "王五",
        "role": "assistant",
        "phone": "13800138003"
      }
    ],
    "today_stats": {
      "revenue": 8956.50,
      "orders": 298,
      "customers": 456,
      "avg_order_value": 30.05,
      "efficiency_score": 92.5,
      "peak_hour": "12:00-13:00",
      "avg_wait_time": 6.5
    },
    "dishes_count": 25,
    "created_at": "2024-01-15 00:00:00",
    "updated_at": "2024-12-19 15:30:00"
  }
}
```

### 3. 创建窗口

**接口地址**: `POST /admin/windows`

**功能描述**: 创建新的窗口

**请求参数**:
```json
{
  "name": "湘菜窗口",            // 窗口名称，必填，字符串，1-50字符
  "code": "WIN005",             // 窗口编码，可选，字符串，自动生成
  "description": "正宗湘菜",     // 描述，可选，字符串，最大200字符
  "restaurant_id": 1,           // 餐厅ID，必填，整数
  "floor_id": 1,                // 楼层ID，必填，整数
  "category": "chinese",        // 菜系分类，必填，字符串
  "position": "A05",            // 位置编号，必填，字符串
  "capacity": 60,               // 容量，必填，整数，>0
  "manager": "赵六",            // 负责人，可选，字符串
  "phone": "13800138005",       // 联系电话，可选，字符串
  "email": "zhaoliu@example.com", // 邮箱，可选，字符串
  "business_hours": {           // 营业时间，可选
    "breakfast": {
      "enabled": true,
      "start_time": "07:00",
      "end_time": "09:00"
    },
    "lunch": {
      "enabled": true,
      "start_time": "11:00",
      "end_time": "14:00"
    },
    "dinner": {
      "enabled": true,
      "start_time": "17:00",
      "end_time": "20:00"
    }
  }
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "创建成功",
  "data": {
    "id": 5,
    "name": "湘菜窗口",
    "code": "WIN005",
    "restaurant_id": 1,
    "floor_id": 1,
    "position": "A05",
    "status": "active",
    "created_at": "2024-12-19 16:00:00"
  }
}
```

### 4. 更新窗口信息

**接口地址**: `PUT /admin/windows/{id}`

**功能描述**: 更新指定窗口的基本信息

**路径参数**:
- `id`: 窗口ID，必填，整数

**请求参数**: (参数格式同创建窗口，所有字段均为可选)

**响应示例**:
```json
{
  "code": 200,
  "message": "更新成功",
  "data": {
    "id": 1,
    "name": "川菜窗口（更新后）",
    "updated_at": "2024-12-19 16:05:00"
  }
}
```

### 5. 删除窗口

**接口地址**: `DELETE /admin/windows/{id}`

**功能描述**: 删除指定窗口（软删除）

**路径参数**:
- `id`: 窗口ID，必填，整数

**响应示例**:
```json
{
  "code": 200,
  "message": "删除成功",
  "data": null
}
```

### 6. 获取窗口统计数据

**接口地址**: `GET /admin/windows/{id}/statistics`

**功能描述**: 获取指定窗口的统计分析数据

**路径参数**:
- `id`: 窗口ID，必填，整数

**请求参数**:
```json
{
  "timeRange": "week",          // 时间范围，可选：today, week, month，默认week
  "startDate": "2024-12-13",    // 开始日期，可选
  "endDate": "2024-12-19",      // 结束日期，可选
  "metrics": ["revenue", "orders"] // 统计指标，可选
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "获取成功",
  "data": {
    "window_id": 1,
    "window_name": "川菜窗口",
    "time_range": "2024-12-13 至 2024-12-19",
    "summary": {
      "total_revenue": 58950.30,
      "total_orders": 1956,
      "total_customers": 3254,
      "avg_order_value": 30.12,
      "efficiency_score": 91.8,
      "growth_rate": 15.6
    },
    "daily_stats": [
      {
        "date": "2024-12-13",
        "revenue": 7850.50,
        "orders": 256,
        "customers": 412,
        "efficiency": 89.5
      },
      {
        "date": "2024-12-14",
        "revenue": 8650.30,
        "orders": 289,
        "customers": 456,
        "efficiency": 92.1
      },
      {
        "date": "2024-12-15",
        "revenue": 6950.80,
        "orders": 225,
        "customers": 358,
        "efficiency": 87.3
      }
    ],
    "peak_analysis": {
      "best_day": {
        "date": "2024-12-18",
        "revenue": 9856.90,
        "orders": 325
      },
      "best_hour": {
        "time": "12:00-13:00",
        "avg_orders": 45,
        "avg_revenue": 1356.80
      },
      "busiest_period": "lunch"
    },
    "dish_performance": [
      {
        "dish_name": "宫保鸡丁",
        "sales": 156,
        "revenue": 2932.80,
        "percentage": 4.97
      },
      {
        "dish_name": "麻婆豆腐",
        "sales": 134,
        "revenue": 2010.00,
        "percentage": 3.41
      }
    ]
  }
}
```

### 7. 更新窗口状态

**接口地址**: `PUT /admin/windows/{id}/status`

**功能描述**: 更新指定窗口的营业状态

**路径参数**:
- `id`: 窗口ID，必填，整数

**请求参数**:
```json
{
  "status": "inactive",         // 状态，必填：active, inactive, maintenance
  "reason": "设备维修",         // 状态变更原因，可选，字符串
  "expected_resume": "2024-12-20 09:00:00" // 预期恢复时间，可选
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "状态更新成功",
  "data": {
    "id": 1,
    "status": "maintenance",
    "reason": "设备维修",
    "expected_resume": "2024-12-20 09:00:00",
    "updated_at": "2024-12-19 16:10:00"
  }
}
```

### 8. 获取窗口营业时间

**接口地址**: `GET /admin/windows/{id}/business-hours`

**功能描述**: 获取指定窗口的营业时间配置

**路径参数**:
- `id`: 窗口ID，必填，整数

**响应示例**:
```json
{
  "code": 200,
  "message": "获取成功",
  "data": {
    "window_id": 1,
    "window_name": "川菜窗口",
    "business_hours": {
      "breakfast": {
        "enabled": true,
        "start_time": "07:00",
        "end_time": "09:00",
        "description": "早餐时段"
      },
      "lunch": {
        "enabled": true,
        "start_time": "11:00",
        "end_time": "14:00",
        "description": "午餐时段"
      },
      "dinner": {
        "enabled": true,
        "start_time": "17:00",
        "end_time": "20:00",
        "description": "晚餐时段"
      }
    },
    "special_hours": [
      {
        "date": "2024-12-25",
        "type": "holiday",
        "description": "圣诞节特殊营业时间",
        "hours": {
          "lunch": {
            "enabled": true,
            "start_time": "11:30",
            "end_time": "13:30"
          }
        }
      }
    ],
    "timezone": "Asia/Shanghai",
    "updated_at": "2024-12-19 16:15:00"
  }
}
```

### 9. 更新窗口营业时间

**接口地址**: `PUT /admin/windows/{id}/business-hours`

**功能描述**: 更新指定窗口的营业时间配置

**路径参数**:
- `id`: 窗口ID，必填，整数

**请求参数**:
```json
{
  "business_hours": {           // 营业时间，必填
    "breakfast": {
      "enabled": true,
      "start_time": "07:30",
      "end_time": "09:30"
    },
    "lunch": {
      "enabled": true,
      "start_time": "11:00",
      "end_time": "14:00"
    },
    "dinner": {
      "enabled": false
    }
  },
  "special_hours": [            // 特殊营业时间，可选
    {
      "date": "2024-12-25",
      "type": "holiday",
      "description": "圣诞节特殊营业时间",
      "hours": {
        "lunch": {
          "enabled": true,
          "start_time": "11:30",
          "end_time": "13:30"
        }
      }
    }
  ]
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "营业时间更新成功",
  "data": {
    "window_id": 1,
    "updated_periods": ["breakfast", "dinner"],
    "special_hours_count": 1,
    "updated_at": "2024-12-19 16:20:00"
  }
}
```

### 10. 导出窗口数据

**接口地址**: `GET /admin/windows/export`

**功能描述**: 导出窗口数据报表

**请求参数**:
```json
{
  "format": "excel",            // 导出格式，可选：excel, csv, pdf，默认excel
  "restaurant_id": 1,           // 餐厅ID筛选，可选
  "status": "active",           // 状态筛选，可选
  "include_statistics": true,   // 是否包含统计数据，可选，默认false
  "time_range": "month",        // 统计时间范围，可选：week, month
  "fields": [                   // 导出字段，可选
    "basic_info",
    "business_hours", 
    "statistics"
  ]
}
```

**响应示例**: 文件下载

## 数据模型

### 窗口表 (windows)

| 字段名 | 类型 | 长度 | 是否必填 | 默认值 | 描述 |
|--------|------|------|----------|--------|------|
| id | int | 11 | 是 | AUTO_INCREMENT | 主键ID |
| name | varchar | 50 | 是 | - | 窗口名称 |
| code | varchar | 20 | 是 | - | 窗口编码，唯一 |
| description | varchar | 200 | 否 | NULL | 窗口描述 |
| restaurant_id | int | 11 | 是 | - | 餐厅ID |
| floor_id | int | 11 | 是 | - | 楼层ID |
| category | varchar | 50 | 是 | - | 菜系分类 |
| position | varchar | 20 | 是 | - | 位置编号 |
| capacity | int | 11 | 是 | - | 容量 |
| status | varchar | 20 | 是 | 'active' | 状态：active, inactive, maintenance |
| manager | varchar | 50 | 否 | NULL | 负责人 |
| phone | varchar | 20 | 否 | NULL | 联系电话 |
| email | varchar | 100 | 否 | NULL | 邮箱 |
| business_hours | json | - | 否 | NULL | 营业时间配置 |
| equipment | json | - | 否 | NULL | 设备信息 |
| staff_ids | json | - | 否 | NULL | 员工ID列表 |
| deleted_at | datetime | - | 否 | NULL | 软删除时间 |
| created_at | datetime | - | 是 | CURRENT_TIMESTAMP | 创建时间 |
| updated_at | datetime | - | 是 | CURRENT_TIMESTAMP | 更新时间 |

### 窗口状态记录表 (window_status_logs)

| 字段名 | 类型 | 长度 | 是否必填 | 默认值 | 描述 |
|--------|------|------|----------|--------|------|
| id | int | 11 | 是 | AUTO_INCREMENT | 主键ID |
| window_id | int | 11 | 是 | - | 窗口ID |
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
| 14001 | 窗口不存在 | 检查窗口ID是否正确 |
| 14002 | 窗口名称已存在 | 使用不同的窗口名称 |
| 14003 | 窗口编码已存在 | 使用不同的窗口编码 |
| 14004 | 餐厅不存在 | 检查餐厅ID是否正确 |
| 14005 | 楼层不存在 | 检查楼层ID是否正确 |
| 14006 | 位置编号已被占用 | 使用不同的位置编号 |
| 14007 | 营业时间格式错误 | 检查时间格式（HH:mm） |
| 14008 | 窗口状态无效 | 使用有效的状态值 |
| 14009 | 容量必须大于0 | 设置正确的容量值 |
| 14010 | 窗口正在营业中，无法删除 | 先停止营业再删除 |
| 14011 | 导出参数无效 | 检查导出格式和字段 |
| 14012 | 权限不足 | 检查窗口管理权限 |
| 14013 | 营业时间冲突 | 检查时间段是否重叠 |
| 14014 | 特殊营业时间格式错误 | 检查特殊时间配置 |
| 14015 | 窗口关联数据存在，无法删除 | 先处理关联的菜品和订单数据 |

## 业务逻辑说明

### 窗口状态管理
- `active`: 正常营业状态
- `inactive`: 暂停营业状态
- `maintenance`: 维护状态，不可接单

### 营业时间配置
- 支持早、中、晚三个时段配置
- 每个时段可独立启用/禁用
- 支持特殊日期的营业时间覆盖
- 时间格式为24小时制（HH:mm）

### 位置编号规则
- 格式：字母+数字（如A01, B15）
- 同一楼层内位置编号不能重复
- 便于现场管理和导航

### 容量管理
- 表示窗口最大同时服务人数
- 用于客流控制和排队管理
- 影响效率评分计算

## 测试用例

```bash
# 获取窗口列表
curl -X GET "http://localhost:8080/admin/windows?page=1&limit=10&status=active" \
  -H "Authorization: Bearer {token}"

# 获取窗口详情
curl -X GET "http://localhost:8080/admin/windows/1" \
  -H "Authorization: Bearer {token}"

# 创建窗口
curl -X POST "http://localhost:8080/admin/windows" \
  -H "Authorization: Bearer {token}" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "湘菜窗口",
    "restaurant_id": 1,
    "floor_id": 1,
    "category": "chinese",
    "position": "A05",
    "capacity": 60,
    "manager": "赵六"
  }'

# 更新窗口状态
curl -X PUT "http://localhost:8080/admin/windows/1/status" \
  -H "Authorization: Bearer {token}" \
  -H "Content-Type: application/json" \
  -d '{
    "status": "maintenance",
    "reason": "设备维修",
    "expected_resume": "2024-12-20 09:00:00"
  }'

# 更新营业时间
curl -X PUT "http://localhost:8080/admin/windows/1/business-hours" \
  -H "Authorization: Bearer {token}" \
  -H "Content-Type: application/json" \
  -d '{
    "business_hours": {
      "breakfast": {
        "enabled": true,
        "start_time": "07:30",
        "end_time": "09:30"
      },
      "lunch": {
        "enabled": true,
        "start_time": "11:00",
        "end_time": "14:00"
      },
      "dinner": {
        "enabled": false
      }
    }
  }'
```

## 更新日志

- v1.0.0 (2024-12-19): 初始版本
- 计划添加窗口设备管理集成
- 计划添加智能排队系统
- 计划添加窗口绩效分析功能 