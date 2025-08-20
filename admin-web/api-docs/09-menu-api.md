# 菜单管理API开发文档

## 概述

菜单管理模块负责食堂日常菜单的编排、发布、管理等功能，包括菜单配置、窗口菜品分配、菜单模板管理、发布流程控制、菜单复制等核心业务功能。

## API基础信息

- **模块名称**: 菜单管理 (Menu Management)
- **基础路径**: `/admin/menus`
- **认证方式**: Bearer Token
- **数据格式**: JSON

## API列表

### 1. 获取菜单列表

**接口地址**: `GET /admin/menus`

**功能描述**: 获取菜单列表，支持分页、筛选和搜索

**请求参数**:
```json
{
  "page": 1,                    // 页码，可选，默认1
  "limit": 10,                  // 每页数量，可选，默认10
  "date_start": "2024-12-01",   // 开始日期，可选
  "date_end": "2024-12-31",     // 结束日期，可选
  "restaurant_id": 1,           // 餐厅ID筛选，可选
  "window_id": 1,               // 窗口ID筛选，可选
  "status": "published",        // 发布状态筛选，可选：draft, published, expired
  "meal_period": "lunch",       // 餐次筛选，可选：breakfast, lunch, dinner
  "sort": "date",               // 排序字段，可选：date, created_at, updated_at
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
        "date": "2024-12-19",
        "restaurant_id": 1,
        "restaurant_name": "中央食堂一楼",
        "status": "published",
        "status_name": "已发布",
        "meal_periods": ["breakfast", "lunch", "dinner"],
        "total_dishes": 45,
        "total_windows": 8,
        "published_at": "2024-12-18 18:00:00",
        "publisher": "张三",
        "created_at": "2024-12-18 16:30:00",
        "updated_at": "2024-12-18 18:00:00"
      }
    ],
    "total": 30,
    "page": 1,
    "limit": 10,
    "pages": 3,
    "statistics": {
      "total_menus": 30,
      "published_count": 25,
      "draft_count": 3,
      "expired_count": 2
    }
  }
}
```

### 2. 获取指定日期菜单

**接口地址**: `GET /admin/menus/date/{date}`

**功能描述**: 获取指定日期的菜单详情

**路径参数**:
- `date`: 日期，必填，格式YYYY-MM-DD

**请求参数**:
```json
{
  "restaurant_id": 1,           // 餐厅ID筛选，可选
  "include_dishes": true        // 是否包含菜品详情，可选，默认true
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "获取成功",
  "data": {
    "date": "2024-12-19",
    "restaurant_id": 1,
    "restaurant_name": "中央食堂一楼",
    "status": "published",
    "published_at": "2024-12-18 18:00:00",
    "publisher": "张三",
    "windows": [
      {
        "window_id": 1,
        "window_name": "川菜窗口",
        "floor_name": "一楼",
        "meal_periods": [
          {
            "period": "lunch",
            "period_name": "午餐",
            "time_range": "11:00-14:00",
            "dishes": [
              {
                "id": 1,
                "name": "宫保鸡丁",
                "category": "川菜",
                "price": 18.80,
                "original_price": 18.80,
                "discount": 0.0,
                "stock": 100,
                "sold": 25,
                "status": "available",
                "image": "https://example.com/dish1.jpg",
                "description": "经典川菜，香辣可口",
                "nutrition_info": {
                  "calories": 320,
                  "protein": 25,
                  "carbs": 15,
                  "fat": 18
                }
              }
            ]
          }
        ]
      }
    ],
    "summary": {
      "total_windows": 8,
      "total_dishes": 45,
      "total_stock": 2500,
      "total_sold": 356
    }
  }
}
```

### 3. 创建/保存菜单

**接口地址**: `POST /admin/menus`

**功能描述**: 创建或保存菜单配置

**请求参数**:
```json
{
  "date": "2024-12-20",         // 菜单日期，必填
  "restaurant_id": 1,           // 餐厅ID，必填
  "status": "draft",            // 状态，可选：draft, published，默认draft
  "windows": [                  // 窗口菜单配置，必填
    {
      "window_id": 1,
      "meal_periods": [
        {
          "period": "lunch",
          "dishes": [
            {
              "dish_id": 1,
              "price": 18.80,
              "stock": 100,
              "discount": 0.0,
              "sort_order": 1
            }
          ]
        }
      ]
    }
  ],
  "notes": "菜单备注信息"         // 备注，可选
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "菜单保存成功",
  "data": {
    "id": 1,
    "date": "2024-12-20",
    "status": "draft",
    "total_dishes": 12,
    "total_windows": 3,
    "created_at": "2024-12-19 15:30:00"
  }
}
```

### 4. 获取窗口菜品列表

**接口地址**: `GET /admin/menus/windows/{windowId}/dishes`

**功能描述**: 获取指定窗口的菜品列表

**路径参数**:
- `windowId`: 窗口ID，必填，整数

**请求参数**:
```json
{
  "date": "2024-12-19",         // 日期，可选，默认今天
  "meal_period": "lunch",       // 餐次，可选
  "status": "available"         // 状态筛选，可选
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
    "date": "2024-12-19",
    "dishes": [
      {
        "id": 1,
        "name": "宫保鸡丁",
        "category": "川菜",
        "price": 18.80,
        "stock": 100,
        "sold": 25,
        "remaining": 75,
        "status": "available",
        "meal_period": "lunch",
        "sort_order": 1,
        "image": "https://example.com/dish1.jpg"
      }
    ],
    "summary": {
      "total_dishes": 12,
      "available_dishes": 10,
      "sold_out_dishes": 2,
      "total_stock": 1200,
      "total_sold": 189
    }
  }
}
```

### 5. 更新窗口菜单

**接口地址**: `PUT /admin/menus/windows/{windowId}`

**功能描述**: 更新指定窗口的菜单配置

**路径参数**:
- `windowId`: 窗口ID，必填，整数

**请求参数**:
```json
{
  "date": "2024-12-19",         // 日期，必填
  "meal_period": "lunch",       // 餐次，必填
  "dishes": [                   // 菜品列表，必填
    {
      "dish_id": 1,
      "price": 18.80,
      "stock": 100,
      "discount": 0.0,
      "sort_order": 1
    }
  ]
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "窗口菜单更新成功",
  "data": {
    "window_id": 1,
    "date": "2024-12-19",
    "updated_dishes": 8,
    "updated_at": "2024-12-19 16:30:00"
  }
}
```

### 6. 发布菜单

**接口地址**: `POST /admin/menus/date/{date}/publish`

**功能描述**: 发布指定日期的菜单

**路径参数**:
- `date`: 日期，必填，格式YYYY-MM-DD

**请求参数**:
```json
{
  "restaurant_id": 1,           // 餐厅ID，可选
  "notify_customers": true,     // 是否通知客户，可选，默认true
  "publish_time": "2024-12-18 18:00:00" // 发布时间，可选，默认当前时间
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "菜单发布成功",
  "data": {
    "date": "2024-12-19",
    "status": "published",
    "published_at": "2024-12-18 18:00:00",
    "publisher": "张三",
    "total_dishes": 45,
    "affected_windows": 8,
    "notification_sent": true
  }
}
```

### 7. 取消发布菜单

**接口地址**: `POST /admin/menus/date/{date}/unpublish`

**功能描述**: 取消发布指定日期的菜单

**路径参数**:
- `date`: 日期，必填，格式YYYY-MM-DD

**请求参数**:
```json
{
  "restaurant_id": 1,           // 餐厅ID，可选
  "reason": "菜品调整"          // 取消原因，可选
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "菜单取消发布成功",
  "data": {
    "date": "2024-12-19",
    "status": "draft",
    "unpublished_at": "2024-12-19 16:45:00",
    "operator": "张三",
    "reason": "菜品调整"
  }
}
```

### 8. 复制菜单

**接口地址**: `POST /admin/menus/copy`

**功能描述**: 复制菜单到指定日期

**请求参数**:
```json
{
  "source_date": "2024-12-19",  // 源日期，必填
  "target_date": "2024-12-20",  // 目标日期，必填
  "restaurant_id": 1,           // 餐厅ID，可选
  "copy_options": [             // 复制选项，可选
    "dishes",
    "prices",
    "stock"
  ],
  "window_ids": [1, 2, 3],      // 指定窗口，可选，为空则复制所有
  "overwrite": false            // 是否覆盖已存在，可选，默认false
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "菜单复制成功",
  "data": {
    "source_date": "2024-12-19",
    "target_date": "2024-12-20",
    "copied_windows": 8,
    "copied_dishes": 45,
    "skipped_dishes": 2,
    "operation_time": "2024-12-19 17:00:00"
  }
}
```

### 9. 获取菜单模板

**接口地址**: `GET /admin/menus/templates`

**功能描述**: 获取菜单模板列表

**请求参数**:
```json
{
  "page": 1,                    // 页码，可选，默认1
  "limit": 10,                  // 每页数量，可选，默认10
  "restaurant_id": 1,           // 餐厅ID筛选，可选
  "template_type": "weekly",    // 模板类型，可选：daily, weekly, monthly
  "keyword": "川菜"             // 搜索关键词，可选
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
        "name": "川菜周模板",
        "description": "川菜窗口一周菜单模板",
        "template_type": "weekly",
        "restaurant_id": 1,
        "restaurant_name": "中央食堂一楼",
        "total_dishes": 35,
        "usage_count": 12,
        "creator": "张三",
        "created_at": "2024-12-01 10:00:00",
        "last_used": "2024-12-18 15:30:00"
      }
    ],
    "total": 15,
    "page": 1,
    "limit": 10,
    "pages": 2
  }
}
```

### 10. 保存菜单模板

**接口地址**: `POST /admin/menus/templates`

**功能描述**: 保存菜单模板

**请求参数**:
```json
{
  "name": "川菜周模板",          // 模板名称，必填
  "description": "川菜窗口一周菜单模板", // 描述，可选
  "template_type": "weekly",    // 模板类型，必填：daily, weekly, monthly
  "restaurant_id": 1,           // 餐厅ID，必填
  "template_data": {            // 模板数据，必填
    "windows": [
      {
        "window_id": 1,
        "meal_periods": [
          {
            "period": "lunch",
            "dishes": [
              {
                "dish_id": 1,
                "price": 18.80,
                "default_stock": 100
              }
            ]
          }
        ]
      }
    ]
  }
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "模板保存成功",
  "data": {
    "id": 1,
    "name": "川菜周模板",
    "template_type": "weekly",
    "total_dishes": 35,
    "created_at": "2024-12-19 17:30:00"
  }
}
```

### 11. 应用菜单模板

**接口地址**: `POST /admin/menus/templates/{templateId}/apply`

**功能描述**: 应用菜单模板到指定日期

**路径参数**:
- `templateId`: 模板ID，必填，整数

**请求参数**:
```json
{
  "target_date": "2024-12-20",  // 目标日期，必填
  "restaurant_id": 1,           // 餐厅ID，可选
  "apply_options": [            // 应用选项，可选
    "dishes",
    "prices",
    "stock"
  ],
  "overwrite": false            // 是否覆盖已存在，可选，默认false
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "模板应用成功",
  "data": {
    "template_id": 1,
    "template_name": "川菜周模板",
    "target_date": "2024-12-20",
    "applied_windows": 8,
    "applied_dishes": 35,
    "operation_time": "2024-12-19 17:45:00"
  }
}
```

### 12. 批量发布菜单

**接口地址**: `POST /admin/menus/batch-publish`

**功能描述**: 批量发布多个日期的菜单

**请求参数**:
```json
{
  "dates": [                    // 日期列表，必填
    "2024-12-20",
    "2024-12-21",
    "2024-12-22"
  ],
  "restaurant_id": 1,           // 餐厅ID，可选
  "publish_time": "2024-12-19 18:00:00", // 发布时间，可选
  "notify_customers": true      // 是否通知客户，可选，默认true
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "批量发布成功",
  "data": {
    "total_dates": 3,
    "success_count": 3,
    "failed_count": 0,
    "results": [
      {
        "date": "2024-12-20",
        "status": "published",
        "dishes_count": 45
      },
      {
        "date": "2024-12-21",
        "status": "published",
        "dishes_count": 42
      },
      {
        "date": "2024-12-22",
        "status": "published",
        "dishes_count": 48
      }
    ],
    "published_at": "2024-12-19 18:00:00"
  }
}
```

### 13. 批量取消发布菜单

**接口地址**: `POST /admin/menus/batch-unpublish`

**功能描述**: 批量取消发布多个日期的菜单

**请求参数**:
```json
{
  "dates": [                    // 日期列表，必填
    "2024-12-20",
    "2024-12-21"
  ],
  "restaurant_id": 1,           // 餐厅ID，可选
  "reason": "菜品调整"          // 取消原因，可选
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "批量取消发布成功",
  "data": {
    "total_dates": 2,
    "success_count": 2,
    "failed_count": 0,
    "results": [
      {
        "date": "2024-12-20",
        "status": "draft"
      },
      {
        "date": "2024-12-21",
        "status": "draft"
      }
    ],
    "unpublished_at": "2024-12-19 18:15:00"
  }
}
```

### 14. 获取窗口列表

**接口地址**: `GET /admin/windows`

**功能描述**: 获取窗口列表（菜单管理专用）

**请求参数**:
```json
{
  "restaurant_id": 1,           // 餐厅ID筛选，可选
  "floor_id": 1,                // 楼层ID筛选，可选
  "status": "active"            // 状态筛选，可选
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "获取成功",
  "data": [
    {
      "id": 1,
      "name": "川菜窗口",
      "restaurant_id": 1,
      "restaurant_name": "中央食堂一楼",
      "floor_id": 1,
      "floor_name": "一楼",
      "status": "active",
      "business_hours": {
        "breakfast": "07:00-09:00",
        "lunch": "11:00-14:00",
        "dinner": "17:00-20:00"
      }
    }
  ]
}
```

### 15. 获取菜品列表

**接口地址**: `GET /admin/dishes`

**功能描述**: 获取可用菜品列表（菜单管理专用）

**请求参数**:
```json
{
  "category_id": 1,             // 分类ID筛选，可选
  "status": "active",           // 状态筛选，可选
  "keyword": "宫保鸡丁"         // 搜索关键词，可选
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "获取成功",
  "data": [
    {
      "id": 1,
      "name": "宫保鸡丁",
      "category_id": 1,
      "category_name": "川菜",
      "price": 18.80,
      "cost_price": 12.50,
      "status": "active",
      "image": "https://example.com/dish1.jpg",
      "description": "经典川菜，香辣可口"
    }
  ]
}
```

### 16. 导出菜单

**接口地址**: `GET /admin/menus/date/{date}/export`

**功能描述**: 导出指定日期的菜单数据

**路径参数**:
- `date`: 日期，必填，格式YYYY-MM-DD

**请求参数**:
```json
{
  "format": "excel",            // 导出格式，可选：excel, pdf, csv，默认excel
  "restaurant_id": 1,           // 餐厅ID筛选，可选
  "include_prices": true,       // 是否包含价格，可选，默认true
  "include_nutrition": false    // 是否包含营养信息，可选，默认false
}
```

**响应示例**: 文件下载

### 17. 获取餐厅列表

**接口地址**: `GET /admin/canteens`

**功能描述**: 获取餐厅列表（菜单管理专用）

**响应示例**:
```json
{
  "code": 200,
  "message": "获取成功",
  "data": [
    {
      "id": 1,
      "name": "中央食堂一楼",
      "status": "active",
      "windows_count": 8
    }
  ]
}
```

## 数据模型

### 菜单主表 (menus)

| 字段名 | 类型 | 长度 | 是否必填 | 默认值 | 描述 |
|--------|------|------|----------|--------|------|
| id | int | 11 | 是 | AUTO_INCREMENT | 主键ID |
| date | date | - | 是 | - | 菜单日期 |
| restaurant_id | int | 11 | 是 | - | 餐厅ID |
| status | varchar | 20 | 是 | 'draft' | 状态：draft, published, expired |
| published_at | datetime | - | 否 | NULL | 发布时间 |
| publisher_id | int | 11 | 否 | NULL | 发布人ID |
| publisher_name | varchar | 50 | 否 | NULL | 发布人姓名 |
| notes | text | - | 否 | NULL | 备注信息 |
| total_dishes | int | 11 | 否 | 0 | 总菜品数 |
| total_windows | int | 11 | 否 | 0 | 总窗口数 |
| created_at | datetime | - | 是 | CURRENT_TIMESTAMP | 创建时间 |
| updated_at | datetime | - | 是 | CURRENT_TIMESTAMP | 更新时间 |

### 菜单明细表 (menu_items)

| 字段名 | 类型 | 长度 | 是否必填 | 默认值 | 描述 |
|--------|------|------|----------|--------|------|
| id | int | 11 | 是 | AUTO_INCREMENT | 主键ID |
| menu_id | int | 11 | 是 | - | 菜单ID |
| window_id | int | 11 | 是 | - | 窗口ID |
| dish_id | int | 11 | 是 | - | 菜品ID |
| meal_period | varchar | 20 | 是 | - | 餐次：breakfast, lunch, dinner |
| price | decimal | 10,2 | 是 | - | 价格 |
| original_price | decimal | 10,2 | 否 | NULL | 原价 |
| discount | decimal | 5,2 | 否 | 0.00 | 折扣 |
| stock | int | 11 | 是 | 0 | 库存数量 |
| sold | int | 11 | 否 | 0 | 已售数量 |
| status | varchar | 20 | 是 | 'available' | 状态：available, sold_out, disabled |
| sort_order | int | 11 | 否 | 0 | 排序 |
| created_at | datetime | - | 是 | CURRENT_TIMESTAMP | 创建时间 |
| updated_at | datetime | - | 是 | CURRENT_TIMESTAMP | 更新时间 |

### 菜单模板表 (menu_templates)

| 字段名 | 类型 | 长度 | 是否必填 | 默认值 | 描述 |
|--------|------|------|----------|--------|------|
| id | int | 11 | 是 | AUTO_INCREMENT | 主键ID |
| name | varchar | 100 | 是 | - | 模板名称 |
| description | varchar | 200 | 否 | NULL | 模板描述 |
| template_type | varchar | 20 | 是 | - | 模板类型：daily, weekly, monthly |
| restaurant_id | int | 11 | 是 | - | 餐厅ID |
| template_data | json | - | 是 | - | 模板数据 |
| usage_count | int | 11 | 否 | 0 | 使用次数 |
| creator_id | int | 11 | 是 | - | 创建人ID |
| creator_name | varchar | 50 | 是 | - | 创建人姓名 |
| last_used_at | datetime | - | 否 | NULL | 最后使用时间 |
| created_at | datetime | - | 是 | CURRENT_TIMESTAMP | 创建时间 |
| updated_at | datetime | - | 是 | CURRENT_TIMESTAMP | 更新时间 |

## 错误码说明

| 错误码 | 描述 | 解决方案 |
|--------|------|----------|
| 9001 | 菜单不存在 | 检查菜单ID或日期是否正确 |
| 9002 | 菜单已发布，无法修改 | 先取消发布再进行修改 |
| 9003 | 菜单日期无效 | 检查日期格式和有效性 |
| 9004 | 窗口不存在 | 检查窗口ID是否正确 |
| 9005 | 菜品不存在 | 检查菜品ID是否正确 |
| 9006 | 餐厅不存在 | 检查餐厅ID是否正确 |
| 9007 | 菜单已存在 | 该日期已有菜单，请选择其他日期 |
| 9008 | 发布时间不能早于当前时间 | 设置正确的发布时间 |
| 9009 | 菜单模板不存在 | 检查模板ID是否正确 |
| 9010 | 模板名称已存在 | 使用不同的模板名称 |
| 9011 | 菜单状态错误 | 检查菜单当前状态 |
| 9012 | 权限不足 | 检查菜单管理权限 |
| 9013 | 批量操作部分失败 | 检查失败项的具体错误 |
| 9014 | 菜单数据格式错误 | 检查请求数据格式 |
| 9015 | 复制源菜单不存在 | 检查源日期菜单是否存在 |

## 业务逻辑说明

### 菜单状态流转
- `draft`: 草稿状态，可编辑修改
- `published`: 已发布状态，客户可见，不可编辑
- `expired`: 过期状态，自动设置

### 发布流程控制
- 只有草稿状态的菜单可以发布
- 发布后菜单不可修改，需先取消发布
- 支持定时发布功能
- 发布时可选择是否通知客户

### 菜单模板管理
- 支持日、周、月模板类型
- 模板可重复应用到不同日期
- 记录模板使用次数和最后使用时间
- 支持模板导入导出功能

### 菜品库存管理
- 实时更新库存和销量
- 库存为0时自动设置为售罄状态
- 支持库存预警功能

## 测试用例

```bash
# 获取菜单列表
curl -X GET "http://localhost:8080/admin/menus?page=1&limit=10&status=published" \
  -H "Authorization: Bearer {token}"

# 获取指定日期菜单
curl -X GET "http://localhost:8080/admin/menus/date/2024-12-19?include_dishes=true" \
  -H "Authorization: Bearer {token}"

# 创建菜单
curl -X POST "http://localhost:8080/admin/menus" \
  -H "Authorization: Bearer {token}" \
  -H "Content-Type: application/json" \
  -d '{
    "date": "2024-12-20",
    "restaurant_id": 1,
    "windows": [
      {
        "window_id": 1,
        "meal_periods": [
          {
            "period": "lunch",
            "dishes": [
              {
                "dish_id": 1,
                "price": 18.80,
                "stock": 100
              }
            ]
          }
        ]
      }
    ]
  }'

# 发布菜单
curl -X POST "http://localhost:8080/admin/menus/date/2024-12-20/publish" \
  -H "Authorization: Bearer {token}" \
  -H "Content-Type: application/json" \
  -d '{
    "restaurant_id": 1,
    "notify_customers": true
  }'

# 复制菜单
curl -X POST "http://localhost:8080/admin/menus/copy" \
  -H "Authorization: Bearer {token}" \
  -H "Content-Type: application/json" \
  -d '{
    "source_date": "2024-12-19",
    "target_date": "2024-12-21",
    "restaurant_id": 1,
    "copy_options": ["dishes", "prices"]
  }'
```

## 更新日志

- v1.0.0 (2024-12-19): 初始版本
- 计划添加智能菜单推荐功能
- 计划添加营养分析功能
- 计划添加菜单评价反馈系统 