# 菜品管理API开发文档

## 概述

菜品管理模块负责菜品的增删改查、分类管理、库存控制、价格设置、窗口菜品关联等功能。

## API基础信息

- **模块名称**: 菜品管理 (Dish Management)
- **基础路径**: `/admin/dishes`
- **认证方式**: Bearer Token
- **数据格式**: JSON

## API列表

### 1. 获取菜品列表

**接口地址**: `GET /admin/dishes`

**功能描述**: 获取菜品列表信息，支持分页、筛选和搜索

**请求参数**:
```json
{
  "page": 1,                    // 页码，可选，默认1
  "limit": 10,                  // 每页数量，可选，默认10
  "keyword": "宫保鸡丁",        // 搜索关键词，可选
  "category_id": 1,             // 分类ID筛选，可选
  "window_id": 1,               // 窗口ID筛选，可选
  "status": "available",        // 状态筛选，可选：available, unavailable, discontinued
  "price_min": 10.00,           // 最低价格，可选
  "price_max": 50.00,           // 最高价格，可选
  "is_recommended": true,       // 是否推荐，可选
  "sort": "sales_count",        // 排序字段，可选：price, sales_count, rating, created_at
  "order": "desc"               // 排序方式，可选：asc, desc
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
      "code": "DISH001",
      "category_id": 1,
      "category_name": "川菜",
      "description": "经典川菜，麻辣鲜香",
      "image": "https://example.com/dish1.jpg",
      "images": [
        "https://example.com/dish1-1.jpg",
        "https://example.com/dish1-2.jpg"
      ],
      "price": 18.80,
      "original_price": 22.00,
      "cost_price": 12.50,
      "unit": "份",
      "stock": 50,
      "warning_stock": 10,
      "sales_count": 1258,
      "rating": 4.8,
      "rating_count": 156,
      "tags": ["辣", "经典", "下饭"],
      "status": "available",
      "is_recommended": true,
      "is_spicy": true,
      "calories": 320,
      "preparation_time": 8,
      "sort_order": 1,
      "window_id": 1,
      "window_name": "特色炒菜",
      "created_at": "2024-01-01 00:00:00",
      "updated_at": "2024-12-19 10:00:00"
    }
  ]
}
```

### 2. 获取菜品详情

**接口地址**: `GET /admin/dishes/{id}`

**功能描述**: 获取指定菜品的详细信息

**路径参数**:
- `id`: 菜品ID，必填，整数

**响应示例**:
```json
{
  "code": 200,
  "message": "获取成功",
  "data": {
    "id": 1,
    "name": "宫保鸡丁",
    "code": "DISH001",
    "category_id": 1,
    "category_name": "川菜",
    "description": "选用优质鸡胸肉，配以花生米、胡萝卜丁，采用传统川菜工艺精心烹制",
    "image": "https://example.com/dish1.jpg",
    "images": [
      "https://example.com/dish1-1.jpg",
      "https://example.com/dish1-2.jpg",
      "https://example.com/dish1-3.jpg"
    ],
    "price": 18.80,
    "original_price": 22.00,
    "cost_price": 12.50,
    "unit": "份",
    "stock": 50,
    "warning_stock": 10,
    "sales_count": 1258,
    "rating": 4.8,
    "rating_count": 156,
    "tags": ["辣", "经典", "下饭"],
    "status": "available",
    "is_recommended": true,
    "is_spicy": true,
    "calories": 320,
    "preparation_time": 8,
    "sort_order": 1,
    "ingredients": "鸡胸肉、花生米、胡萝卜、黄瓜、调料",
    "allergens": ["花生"],
    "nutrition": {
      "protein": 25.5,
      "fat": 12.3,
      "carbohydrate": 8.2,
      "fiber": 2.1
    },
    "windows": [
      {
        "id": 1,
        "name": "特色炒菜",
        "price": 18.80,
        "status": "available"
      }
    ],
    "reviews": [
      {
        "user_name": "张同学",
        "rating": 5,
        "content": "味道很好，分量足",
        "created_at": "2024-12-18 12:30:00"
      }
    ],
    "statistics": {
      "today_sales": 25,
      "week_sales": 180,
      "month_sales": 720
    },
    "created_at": "2024-01-01 00:00:00",
    "updated_at": "2024-12-19 10:00:00"
  }
}
```

### 3. 创建菜品

**接口地址**: `POST /admin/dishes`

**功能描述**: 创建新的菜品

**请求参数**:
```json
{
  "name": "红烧肉",              // 菜品名称，必填，字符串，1-100字符
  "code": "DISH002",            // 菜品编码，可选，字符串，自动生成
  "category_id": 1,             // 分类ID，必填，整数
  "description": "经典红烧肉",   // 菜品描述，可选，字符串，最大500字符
  "image": "image_file",        // 主图片，可选，文件上传
  "images": ["file1", "file2"], // 多张图片，可选，文件数组
  "price": 25.80,               // 价格，必填，数字，大于0
  "original_price": 28.00,      // 原价，可选，数字
  "cost_price": 18.50,          // 成本价，可选，数字
  "unit": "份",                 // 单位，可选，字符串，默认"份"
  "stock": 30,                  // 库存数量，可选，整数，默认0
  "warning_stock": 5,           // 库存预警值，可选，整数，默认10
  "tags": ["经典", "下饭"],     // 标签，可选，字符串数组
  "is_recommended": false,      // 是否推荐，可选，布尔值，默认false
  "is_spicy": false,            // 是否辣，可选，布尔值，默认false
  "calories": 450,              // 卡路里，可选，整数
  "preparation_time": 12,       // 制作时间(分钟)，可选，整数
  "ingredients": "猪肉、调料",   // 配料，可选，字符串
  "allergens": [],              // 过敏原，可选，字符串数组
  "nutrition": {                // 营养成分，可选，对象
    "protein": 18.5,
    "fat": 28.3,
    "carbohydrate": 5.2
  }
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "创建成功",
  "data": {
    "id": 10,
    "name": "红烧肉",
    "code": "DISH002",
    "category_id": 1,
    "price": 25.80,
    "status": "available",
    "created_at": "2024-12-19 10:30:00"
  }
}
```

### 4. 更新菜品信息

**接口地址**: `PUT /admin/dishes/{id}`

**功能描述**: 更新指定菜品的信息

**路径参数**:
- `id`: 菜品ID，必填，整数

**请求参数**: (参数格式同创建菜品，所有字段均为可选)

**响应示例**:
```json
{
  "code": 200,
  "message": "更新成功",
  "data": {
    "id": 1,
    "name": "更新后的菜品名称",
    "updated_at": "2024-12-19 10:35:00"
  }
}
```

### 5. 删除菜品

**接口地址**: `DELETE /admin/dishes/{id}`

**功能描述**: 删除指定菜品（软删除）

**路径参数**:
- `id`: 菜品ID，必填，整数

**响应示例**:
```json
{
  "code": 200,
  "message": "删除成功",
  "data": null
}
```

### 6. 更新菜品状态

**接口地址**: `PUT /admin/dishes/{id}/status`

**功能描述**: 更新菜品可售状态

**路径参数**:
- `id`: 菜品ID，必填，整数

**请求参数**:
```json
{
  "status": "unavailable",     // 状态，必填，字符串：available, unavailable, discontinued
  "reason": "原料缺货"         // 状态变更原因，可选，字符串
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "状态更新成功",
  "data": {
    "id": 1,
    "status": "unavailable",
    "updated_at": "2024-12-19 10:40:00"
  }
}
```

### 7. 更新菜品库存

**接口地址**: `PUT /admin/dishes/{id}/stock`

**功能描述**: 更新菜品库存数量

**路径参数**:
- `id`: 菜品ID，必填，整数

**请求参数**:
```json
{
  "stock": 80,                 // 库存数量，必填，整数，>=0
  "warning_threshold": 15,     // 库存预警阈值，可选，整数
  "operation_type": "add",     // 操作类型，可选：add, subtract, set，默认set
  "reason": "补充库存"         // 操作原因，可选，字符串
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "库存更新成功",
  "data": {
    "id": 1,
    "stock": 80,
    "warning_threshold": 15,
    "updated_at": "2024-12-19 10:45:00"
  }
}
```

### 8. 获取菜品分类

**接口地址**: `GET /admin/dishes/categories`

**功能描述**: 获取菜品分类树形结构

**请求参数**:
```json
{
  "status": "1",              // 状态筛选，可选：1启用，0禁用
  "with_dishes_count": true   // 是否包含菜品数量，可选，默认false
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
      "name": "热菜",
      "parent_id": 0,
      "description": "各类热菜",
      "image": "https://example.com/category1.jpg",
      "sort_order": 1,
      "status": 1,
      "dishes_count": 25,
      "children": [
        {
          "id": 6,
          "name": "川菜",
          "parent_id": 1,
          "description": "川味菜品",
          "image": "https://example.com/category6.jpg",
          "sort_order": 1,
          "status": 1,
          "dishes_count": 8,
          "children": []
        }
      ]
    }
  ]
}
```

### 9. 管理窗口菜品

**接口地址**: `POST /admin/dishes/{id}/windows`

**功能描述**: 为菜品分配到窗口或更新窗口特价

**路径参数**:
- `id`: 菜品ID，必填，整数

**请求参数**:
```json
{
  "windows": [
    {
      "window_id": 1,           // 窗口ID，必填，整数
      "price": 18.80,           // 窗口特价，可选，为空时使用菜品原价
      "status": "available"     // 状态，可选：available, unavailable，默认available
    },
    {
      "window_id": 2,
      "price": 19.80,
      "status": "available"
    }
  ]
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "窗口菜品配置成功",
  "data": {
    "dish_id": 1,
    "windows": [
      {
        "window_id": 1,
        "window_name": "特色炒菜",
        "price": 18.80,
        "status": "available"
      },
      {
        "window_id": 2,
        "window_name": "快餐窗口",
        "price": 19.80,
        "status": "available"
      }
    ]
  }
}
```

### 10. 批量删除菜品

**接口地址**: `DELETE /admin/dishes/batch`

**功能描述**: 批量删除多个菜品

**请求参数**:
```json
{
  "ids": [1, 2, 3, 4, 5]       // 菜品ID数组，必填
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "批量删除成功",
  "data": {
    "deleted_count": 5,
    "failed_count": 0,
    "failed_items": []
  }
}
```

### 11. 上传菜品图片

**接口地址**: `POST /admin/dishes/upload`

**功能描述**: 上传菜品图片文件

**请求参数**: multipart/form-data
- `image`: 图片文件，必填，支持jpg、png、webp格式，最大5MB

**响应示例**:
```json
{
  "code": 200,
  "message": "上传成功",
  "data": {
    "url": "https://example.com/uploads/dishes/20241219/image.jpg",
    "filename": "image.jpg",
    "size": 245760,
    "mime_type": "image/jpeg"
  }
}
```

### 12. 获取菜品统计

**接口地址**: `GET /admin/dishes/statistics`

**功能描述**: 获取菜品相关统计数据

**请求参数**:
```json
{
  "date_start": "2024-12-01",  // 开始日期，可选
  "date_end": "2024-12-19",    // 结束日期，可选
  "category_id": 1,            // 分类ID筛选，可选
  "window_id": 1               // 窗口ID筛选，可选
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "获取成功",
  "data": {
    "total_dishes": 128,
    "available_dishes": 115,
    "unavailable_dishes": 8,
    "discontinued_dishes": 5,
    "low_stock_dishes": 12,
    "recommended_dishes": 25,
    "categories_count": 8,
    "avg_price": 22.50,
    "total_sales": 15680,
    "total_revenue": 352560.80,
    "hot_dishes": [
      {
        "id": 1,
        "name": "宫保鸡丁",
        "sales_count": 1258,
        "revenue": 23649.60
      }
    ],
    "category_stats": [
      {
        "category_id": 1,
        "category_name": "川菜",
        "dishes_count": 15,
        "sales_count": 2580,
        "revenue": 48960.00
      }
    ]
  }
}
```

### 13. 导出菜品数据

**接口地址**: `GET /admin/dishes/export`

**功能描述**: 导出菜品数据报表

**请求参数**:
```json
{
  "type": "excel",            // 导出类型，可选：excel, csv，默认excel
  "category_id": 1,           // 分类ID筛选，可选
  "window_id": 1,             // 窗口ID筛选，可选
  "status": "available",      // 状态筛选，可选
  "include": ["basic", "sales", "nutrition"] // 包含的数据类型，可选
}
```

**响应示例**: 文件下载

## 数据模型

### 菜品表 (dishes)

| 字段名 | 类型 | 长度 | 是否必填 | 默认值 | 描述 |
|--------|------|------|----------|--------|------|
| id | int | 11 | 是 | AUTO_INCREMENT | 主键ID |
| name | varchar | 100 | 是 | - | 菜品名称 |
| code | varchar | 20 | 是 | - | 菜品编码，唯一 |
| category_id | int | 11 | 是 | - | 分类ID |
| description | text | - | 否 | NULL | 菜品描述 |
| image | varchar | 255 | 否 | NULL | 主图片URL |
| images | json | - | 否 | NULL | 多张图片JSON数组 |
| price | decimal | 10,2 | 是 | - | 价格 |
| original_price | decimal | 10,2 | 否 | NULL | 原价 |
| cost_price | decimal | 10,2 | 否 | NULL | 成本价 |
| unit | varchar | 20 | 否 | '份' | 单位 |
| stock | int | 11 | 否 | 0 | 库存数量 |
| warning_stock | int | 11 | 否 | 10 | 库存预警值 |
| sales_count | int | 11 | 否 | 0 | 销量 |
| rating | decimal | 3,2 | 否 | 5.00 | 评分 |
| rating_count | int | 11 | 否 | 0 | 评分人数 |
| tags | json | - | 否 | NULL | 标签JSON数组 |
| status | varchar | 20 | 是 | 'available' | 状态 |
| is_recommended | tinyint | 1 | 否 | 0 | 是否推荐 |
| is_spicy | tinyint | 1 | 否 | 0 | 是否辣 |
| calories | int | 11 | 否 | NULL | 卡路里 |
| preparation_time | int | 11 | 否 | 0 | 制作时间(分钟) |
| sort_order | int | 11 | 是 | 0 | 排序顺序 |
| deleted_at | datetime | - | 否 | NULL | 软删除时间 |
| created_at | datetime | - | 是 | CURRENT_TIMESTAMP | 创建时间 |
| updated_at | datetime | - | 是 | CURRENT_TIMESTAMP | 更新时间 |

### 菜品分类表 (dish_categories)

| 字段名 | 类型 | 长度 | 是否必填 | 默认值 | 描述 |
|--------|------|------|----------|--------|------|
| id | int | 11 | 是 | AUTO_INCREMENT | 主键ID |
| name | varchar | 50 | 是 | - | 分类名称 |
| parent_id | int | 11 | 否 | 0 | 父分类ID，0为顶级分类 |
| description | varchar | 200 | 否 | NULL | 分类描述 |
| image | varchar | 255 | 否 | NULL | 分类图片 |
| sort_order | int | 11 | 是 | 0 | 排序顺序 |
| status | tinyint | 1 | 是 | 1 | 状态：1启用，0禁用 |
| created_at | datetime | - | 是 | CURRENT_TIMESTAMP | 创建时间 |
| updated_at | datetime | - | 是 | CURRENT_TIMESTAMP | 更新时间 |

## 错误码说明

| 错误码 | 描述 | 解决方案 |
|--------|------|----------|
| 3001 | 菜品不存在 | 检查菜品ID是否正确 |
| 3002 | 菜品名称已存在 | 使用不同的菜品名称 |
| 3003 | 菜品编码已存在 | 使用不同的菜品编码 |
| 3004 | 分类不存在 | 检查分类ID是否正确 |
| 3005 | 价格格式错误 | 确保价格为正数且格式正确 |
| 3006 | 库存数量不能为负数 | 检查库存数量 |
| 3007 | 图片格式不支持 | 支持jpg、png、webp格式 |
| 3008 | 图片大小超出限制 | 图片大小不能超过5MB |
| 3009 | 菜品已在窗口销售，无法删除 | 先从窗口移除菜品 |
| 3010 | 窗口不存在 | 检查窗口ID是否正确 |

## 业务逻辑说明

### 菜品状态管理
- `available`: 可售，正常销售状态
- `unavailable`: 暂时不可售，临时缺货等
- `discontinued`: 已下架，不再销售

### 库存管理
- 库存为0时自动设置为不可售状态
- 库存低于预警值时发送提醒
- 支持库存增减和设置操作

### 价格管理
- 支持原价、成本价、售价设置
- 窗口可设置特殊价格
- 价格变动记录历史

### 图片管理
- 支持主图和多图上传
- 自动生成缩略图和压缩图
- 图片URL生成CDN地址

## 测试用例

```bash
# 获取菜品列表
curl -X GET "http://localhost:8080/admin/dishes?page=1&limit=10&category_id=1" \
  -H "Authorization: Bearer {token}"

# 创建菜品
curl -X POST "http://localhost:8080/admin/dishes" \
  -H "Authorization: Bearer {token}" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "麻婆豆腐",
    "category_id": 6,
    "price": 12.80,
    "description": "经典川菜",
    "is_spicy": true
  }'

# 更新菜品状态
curl -X PUT "http://localhost:8080/admin/dishes/1/status" \
  -H "Authorization: Bearer {token}" \
  -H "Content-Type: application/json" \
  -d '{
    "status": "unavailable",
    "reason": "原料缺货"
  }'

# 更新库存
curl -X PUT "http://localhost:8080/admin/dishes/1/stock" \
  -H "Authorization: Bearer {token}" \
  -H "Content-Type: application/json" \
  -d '{
    "stock": 50,
    "warning_threshold": 10,
    "operation_type": "set"
  }'
```

## 更新日志

- v1.0.0 (2024-12-19): 初始版本
- 计划添加菜品营养成分分析
- 计划添加菜品推荐算法
- 计划添加菜品评价管理 