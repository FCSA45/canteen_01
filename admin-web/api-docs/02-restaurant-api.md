# 餐厅管理API开发文档

## 概述

餐厅管理模块负责食堂餐厅的基础信息管理、楼层管理、窗口管理等功能。

## API基础信息

- **模块名称**: 餐厅管理 (Restaurant Management)
- **基础路径**: `/admin/restaurants`
- **认证方式**: Bearer Token
- **数据格式**: JSON

## API列表

### 1. 获取餐厅列表

**接口地址**: `GET /admin/restaurants`

**功能描述**: 获取餐厅列表信息，支持分页和筛选

**请求参数**:
```json
{
  "page": 1,                    // 页码，可选，默认1
  "limit": 10,                  // 每页数量，可选，默认10
  "keyword": "search_text",     // 搜索关键词，可选
  "status": "open",             // 营业状态筛选，可选：open, closed, renovation
  "canteen_id": 1               // 食堂ID筛选，可选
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
        "canteen_id": 1,
        "canteen_name": "中央食堂",
        "location": "教学楼A座一楼",
        "description": "提供各类中式菜品",
        "image": "https://example.com/restaurant1.jpg",
        "status": "open",
        "open_time": "06:30:00",
        "close_time": "21:30:00",
        "openTime": "06:30:00",
        "closeTime": "21:30:00",
        "floors": 2,
        "windows": 8,
        "staff_count": 15,
        "staffCount": 15,
        "capacity": 200,
        "phone": "0571-12345678",
        "manager": "张经理",
        "created_at": "2024-01-01 00:00:00",
        "updated_at": "2024-12-19 10:00:00"
      }
    ],
    "total": 50,
    "page": 1,
    "limit": 10,
    "pages": 5
  }
}
```

### 2. 获取餐厅详情

**接口地址**: `GET /admin/restaurants/{id}`

**功能描述**: 获取指定餐厅的详细信息

**路径参数**:
- `id`: 餐厅ID，必填，整数

**响应示例**:
```json
{
  "code": 200,
  "message": "获取成功",
  "data": {
    "id": 1,
    "name": "中央食堂一楼",
    "canteen_id": 1,
    "canteen_name": "中央食堂",
    "location": "教学楼A座一楼",
    "description": "提供各类中式菜品，环境舒适，价格实惠",
    "image": "https://example.com/restaurant1.jpg",
    "images": [
      "https://example.com/restaurant1-1.jpg",
      "https://example.com/restaurant1-2.jpg"
    ],
    "status": "open",
    "open_time": "06:30:00",
    "close_time": "21:30:00",
    "openTime": "06:30:00",
    "closeTime": "21:30:00",
    "capacity": 200,
    "phone": "0571-12345678",
    "manager": "张经理",
    "manager_phone": "13800138000",
    "address": "杭州市西湖区教学楼A座一楼",
    "floors": [
      {
        "id": 1,
        "name": "一楼大厅",
        "level": 1,
        "windows_count": 6
      },
      {
        "id": 2,
        "name": "二楼雅座",
        "level": 2,
        "windows_count": 2
      }
    ],
    "windows": [
      {
        "id": 1,
        "name": "特色炒菜",
        "floor_id": 1,
        "floor_name": "一楼大厅",
        "status": "open"
      }
    ],
    "statistics": {
      "today_orders": 156,
      "today_revenue": 8932.50,
      "month_orders": 4521,
      "month_revenue": 245678.90
    },
    "created_at": "2024-01-01 00:00:00",
    "updated_at": "2024-12-19 10:00:00"
  }
}
```

### 3. 创建餐厅

**接口地址**: `POST /admin/restaurants`

**功能描述**: 创建新的餐厅

**请求参数**:
```json
{
  "name": "新餐厅名称",           // 餐厅名称，必填，字符串，1-100字符
  "canteen_id": 1,             // 食堂ID，必填，整数
  "location": "具体位置",       // 位置描述，必填，字符串，1-200字符
  "description": "餐厅描述",    // 餐厅描述，可选，字符串，最大500字符
  "image": "image_file",       // 主图片，可选，文件上传
  "images": ["file1", "file2"], // 多张图片，可选，文件数组
  "open_time": "06:30:00",        // 开始营业时间，必填，时间格式HH:mm:ss
  "close_time": "21:30:00",       // 结束营业时间，必填，时间格式HH:mm:ss
  "capacity": 200,             // 容纳人数，可选，整数
  "phone": "0571-12345678",    // 联系电话，可选，字符串
  "manager": "负责人姓名",      // 负责人，可选，字符串，1-50字符
  "manager_phone": "13800138000", // 负责人电话，可选，字符串
  "address": "详细地址"        // 详细地址，可选，字符串，最大200字符
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "创建成功",
  "data": {
    "id": 10,
    "name": "新餐厅名称",
    "canteen_id": 1,
    "location": "具体位置",
    "status": "open",
    "created_at": "2024-12-19 10:30:00"
  }
}
```

### 4. 更新餐厅信息

**接口地址**: `PUT /admin/restaurants/{id}`

**功能描述**: 更新指定餐厅的信息

**路径参数**:
- `id`: 餐厅ID，必填，整数

**请求参数**: (参数格式同创建餐厅，所有字段均为可选)

**响应示例**:
```json
{
  "code": 200,
  "message": "更新成功",
  "data": {
    "id": 1,
    "name": "更新后的餐厅名称",
    "updated_at": "2024-12-19 10:35:00"
  }
}
```

### 5. 删除餐厅

**接口地址**: `DELETE /admin/restaurants/{id}`

**功能描述**: 删除指定餐厅（软删除）

**路径参数**:
- `id`: 餐厅ID，必填，整数

**响应示例**:
```json
{
  "code": 200,
  "message": "删除成功",
  "data": null
}
```

### 6. 更新餐厅状态

**接口地址**: `PUT /admin/restaurants/{id}/status`

**功能描述**: 更新餐厅营业状态

**路径参数**:
- `id`: 餐厅ID，必填，整数

**请求参数**:
```json
{
  "status": "closed",          // 状态，必填，字符串：open, closed, renovation
  "reason": "设备维护"         // 状态变更原因，可选，字符串
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "状态更新成功",
  "data": {
    "id": 1,
    "status": "closed",
    "updated_at": "2024-12-19 10:40:00"
  }
}
```

### 7. 获取餐厅楼层列表

**接口地址**: `GET /admin/restaurants/{id}/floors`

**功能描述**: 获取指定餐厅的楼层列表

**路径参数**:
- `id`: 餐厅ID，必填，整数

**响应示例**:
```json
{
  "code": 200,
  "message": "获取成功",
  "data": [
    {
      "id": 1,
      "name": "一楼大厅",
      "level": 1,
      "description": "主要用餐区域",
      "capacity": 150,
      "windows_count": 6,
      "status": "open",
      "created_at": "2024-01-01 00:00:00"
    },
    {
      "id": 2,
      "name": "二楼雅座",
      "level": 2,
      "description": "包厢区域",
      "capacity": 50,
      "windows_count": 2,
      "status": "open",
      "created_at": "2024-01-01 00:00:00"
    }
  ]
}
```

### 8. 创建楼层

**接口地址**: `POST /admin/restaurants/{id}/floors`

**功能描述**: 为指定餐厅创建新楼层

**路径参数**:
- `id`: 餐厅ID，必填，整数

**请求参数**:
```json
{
  "name": "三楼包厢",          // 楼层名称，必填，字符串，1-50字符
  "level": 3,                 // 楼层级别，必填，整数，1-10
  "description": "VIP包厢区域", // 楼层描述，可选，字符串，最大200字符
  "capacity": 80              // 容纳人数，可选，整数
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "创建成功",
  "data": {
    "id": 10,
    "name": "三楼包厢",
    "level": 3,
    "restaurant_id": 1,
    "status": "open",
    "created_at": "2024-12-19 10:30:00"
  }
}
```

### 9. 获取餐厅窗口列表

**接口地址**: `GET /admin/restaurants/{id}/windows`

**功能描述**: 获取指定餐厅的窗口列表

**路径参数**:
- `id`: 餐厅ID，必填，整数

**请求参数**:
```json
{
  "floor_id": 1,              // 楼层ID筛选，可选
  "status": "open"            // 状态筛选，可选：open, closed, maintenance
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
      "name": "特色炒菜",
      "code": "W001",
      "floor_id": 1,
      "floor_name": "一楼大厅",
      "description": "提供各种炒菜",
      "image": "https://example.com/window1.jpg",
      "status": "open",
      "business_hours": "06:30-21:30",
      "staff_count": 3,
      "dishes_count": 25,
      "today_orders": 45,
      "avg_wait_time": 8,
      "created_at": "2024-01-01 00:00:00"
    }
  ]
}
```

### 10. 导出餐厅数据

**接口地址**: `GET /admin/restaurants/{id}/export`

**功能描述**: 导出指定餐厅的数据报表

**路径参数**:
- `id`: 餐厅ID，必填，整数

**请求参数**:
```json
{
  "type": "excel",            // 导出类型，可选：excel, pdf，默认excel
  "date_start": "2024-12-01", // 开始日期，可选，格式YYYY-MM-DD
  "date_end": "2024-12-19",   // 结束日期，可选，格式YYYY-MM-DD
  "include": ["orders", "revenue", "dishes"] // 包含的数据类型，可选
}
```

**响应示例**: 文件下载

## 数据模型

### 餐厅表 (restaurants)

| 字段名 | 类型 | 长度 | 是否必填 | 默认值 | 描述 |
|--------|------|------|----------|--------|------|
| id | int | 11 | 是 | AUTO_INCREMENT | 主键ID |
| name | varchar | 100 | 是 | - | 餐厅名称 |
| canteen_id | int | 11 | 是 | - | 所属食堂ID |
| location | varchar | 200 | 是 | - | 位置描述 |
| description | text | - | 否 | NULL | 餐厅描述 |
| image | varchar | 255 | 否 | NULL | 主图片URL |
| images | json | - | 否 | NULL | 多张图片JSON数组 |
| status | varchar | 20 | 是 | 'open' | 状态：open, closed, renovation |
| open_time | time | - | 是 | - | 开始营业时间 |
| close_time | time | - | 是 | - | 结束营业时间 |
| capacity | int | 11 | 否 | NULL | 容纳人数 |
| phone | varchar | 20 | 否 | NULL | 联系电话 |
| manager | varchar | 50 | 否 | NULL | 负责人 |
| manager_phone | varchar | 20 | 否 | NULL | 负责人电话 |
| address | varchar | 200 | 否 | NULL | 详细地址 |
| sort_order | int | 11 | 是 | 0 | 排序顺序 |
| deleted_at | datetime | - | 否 | NULL | 软删除时间 |
| created_at | datetime | - | 是 | CURRENT_TIMESTAMP | 创建时间 |
| updated_at | datetime | - | 是 | CURRENT_TIMESTAMP | 更新时间 |

### 楼层表 (restaurant_floors)

| 字段名 | 类型 | 长度 | 是否必填 | 默认值 | 描述 |
|--------|------|------|----------|--------|------|
| id | int | 11 | 是 | AUTO_INCREMENT | 主键ID |
| restaurant_id | int | 11 | 是 | - | 餐厅ID |
| name | varchar | 50 | 是 | - | 楼层名称 |
| level | int | 2 | 是 | - | 楼层级别 |
| description | varchar | 200 | 否 | NULL | 楼层描述 |
| capacity | int | 11 | 否 | NULL | 容纳人数 |
| status | varchar | 20 | 是 | 'open' | 状态：open, closed, maintenance |
| sort_order | int | 11 | 是 | 0 | 排序顺序 |
| created_at | datetime | - | 是 | CURRENT_TIMESTAMP | 创建时间 |
| updated_at | datetime | - | 是 | CURRENT_TIMESTAMP | 更新时间 |

## 错误码说明

| 错误码 | 描述 | 解决方案 |
|--------|------|----------|
| 2001 | 餐厅不存在 | 检查餐厅ID是否正确 |
| 2002 | 餐厅名称已存在 | 使用不同的餐厅名称 |
| 2003 | 食堂不存在 | 检查食堂ID是否正确 |
| 2004 | 营业时间格式错误 | 使用HH:mm格式 |
| 2005 | 结束时间必须晚于开始时间 | 检查营业时间设置 |
| 2006 | 餐厅下有窗口，无法删除 | 先删除所有窗口 |
| 2007 | 楼层不存在 | 检查楼层ID是否正确 |
| 2008 | 楼层级别已存在 | 使用不同的楼层级别 |

## 业务逻辑说明

### 餐厅状态管理
- `open`: 正常营业
- `closed`: 临时关闭
- `renovation`: 装修中

### 营业时间验证
- 开始时间必须早于结束时间
- 支持跨天营业（如：22:00-02:00）
- 时间格式：HH:mm

### 删除机制
- 使用软删除，保留历史数据
- 删除前检查是否有关联的窗口和楼层
- 提供数据恢复功能

## 测试用例

```bash
# 获取餐厅列表
curl -X GET "http://localhost:8080/admin/restaurants?page=1&limit=10" \
  -H "Authorization: Bearer {token}"

# 创建餐厅
curl -X POST "http://localhost:8080/admin/restaurants" \
  -H "Authorization: Bearer {token}" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "测试餐厅",
    "canteen_id": 1,
    "location": "测试位置",
    "open_time": "06:30",
    "close_time": "21:30"
  }'
```

## 更新日志

- v1.0.0 (2024-12-19): 初始版本
- 计划添加餐厅评价功能
- 计划添加餐厅营收统计 