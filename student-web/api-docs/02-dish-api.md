# 菜品管理 API 开发文档

## 概述
菜品管理模块提供菜品浏览、搜索、分类、收藏等功能。

## API列表

### 1. 获取菜品列表
**接口地址：** `GET /api/dishes`

**请求参数：**
```
page: number (页码，默认1)
limit: number (每页数量，默认20)
category: number (分类ID)
window: number (窗口ID)
keyword: string (搜索关键词)
sort: string (排序方式: price_asc, price_desc, rating, sales)
```

**响应数据：**
```json
{
  "code": 200,
  "data": {
    "list": [
      {
        "id": "number",
        "name": "string",
        "description": "string",
        "price": "number",
        "originalPrice": "number",
        "image": "string",
        "images": ["string"],
        "categoryId": "number",
        "categoryName": "string",
        "windowId": "number",
        "windowName": "string",
        "rating": "number",
        "salesCount": "number",
        "stock": "number",
        "status": "number",
        "tags": ["string"],
        "isFavorite": "boolean"
      }
    ],
    "total": "number",
    "page": "number",
    "limit": "number"
  }
}
```

### 2. 获取菜品详情
**接口地址：** `GET /api/dishes/{id}`

**响应数据：**
```json
{
  "code": 200,
  "data": {
    "id": "number",
    "name": "string",
    "description": "string",
    "price": "number",
    "originalPrice": "number",
    "image": "string",
    "images": ["string"],
    "categoryId": "number",
    "categoryName": "string",
    "windowId": "number",
    "windowName": "string",
    "canteenId": "number",
    "canteenName": "string",
    "rating": "number",
    "salesCount": "number",
    "stock": "number",
    "status": "number",
    "tags": ["string"],
    "specifications": [
      {
        "name": "string",
        "options": ["string"]
      }
    ],
    "nutrition": {
      "calories": "number",
      "protein": "number",
      "fat": "number",
      "carbohydrate": "number"
    },
    "isFavorite": "boolean",
    "reviews": {
      "total": "number",
      "average": "number",
      "distribution": {
        "5": "number",
        "4": "number",
        "3": "number",
        "2": "number",
        "1": "number"
      }
    }
  }
}
```

### 3. 搜索菜品
**接口地址：** `GET /api/dishes/search`

**请求参数：**
```
q: string (搜索关键词)
category: number (分类筛选)
priceMin: number (最低价格)
priceMax: number (最高价格)
rating: number (最低评分)
page: number
limit: number
```

### 4. 获取菜品分类
**接口地址：** `GET /api/dishes/categories`

**响应数据：**
```json
{
  "code": 200,
  "data": [
    {
      "id": "number",
      "name": "string",
      "icon": "string",
      "sort": "number",
      "dishCount": "number"
    }
  ]
}
```

### 5. 收藏/取消收藏菜品
**接口地址：** `POST /api/dishes/{id}/favorite`
**接口地址：** `DELETE /api/dishes/{id}/favorite`

### 6. 获取热门菜品
**接口地址：** `GET /api/dishes/popular`

### 7. 获取推荐菜品
**接口地址：** `GET /api/dishes/recommended`

### 8. 获取菜品评价
**接口地址：** `GET /api/dishes/{id}/reviews`

**请求参数：**
```
page: number
limit: number
rating: number (评分筛选)
hasImage: boolean (是否有图片)
```

### 9. 添加浏览记录
**接口地址：** `POST /api/user/browse-history`

**请求参数：**
```json
{
  "dishId": "number"
}
```

### 10. 获取相似菜品
**接口地址：** `GET /api/dishes/{id}/similar`

## 错误码说明

| 错误码 | 说明 |
|--------|------|
| 50001 | 菜品不存在 |
| 50002 | 菜品已下架 |
| 50003 | 菜品库存不足 |
| 50004 | 分类不存在 |

## 数据库表结构

### dishes 表
```sql
CREATE TABLE `dishes` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `name` varchar(100) NOT NULL COMMENT '菜品名称',
  `description` text COMMENT '菜品描述',
  `price` decimal(8,2) NOT NULL COMMENT '现价',
  `original_price` decimal(8,2) DEFAULT NULL COMMENT '原价',
  `image` varchar(255) DEFAULT NULL COMMENT '主图',
  `images` json DEFAULT NULL COMMENT '图片列表',
  `category_id` bigint(20) NOT NULL COMMENT '分类ID',
  `window_id` bigint(20) NOT NULL COMMENT '窗口ID',
  `rating` decimal(3,2) DEFAULT '0.00' COMMENT '评分',
  `sales_count` int(11) DEFAULT '0' COMMENT '销量',
  `stock` int(11) DEFAULT '0' COMMENT '库存',
  `status` tinyint(1) DEFAULT '1' COMMENT '状态 1-上架 0-下架',
  `tags` json DEFAULT NULL COMMENT '标签',
  `specifications` json DEFAULT NULL COMMENT '规格选项',
  `nutrition` json DEFAULT NULL COMMENT '营养信息',
  `sort` int(11) DEFAULT '0' COMMENT '排序',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_category` (`category_id`),
  KEY `idx_window` (`window_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
```

### dish_categories 表
```sql
CREATE TABLE `dish_categories` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `name` varchar(50) NOT NULL COMMENT '分类名称',
  `icon` varchar(255) DEFAULT NULL COMMENT '分类图标',
  `sort` int(11) DEFAULT '0' COMMENT '排序',
  `status` tinyint(1) DEFAULT '1' COMMENT '状态',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
```

### user_dish_favorites 表
```sql
CREATE TABLE `user_dish_favorites` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `dish_id` bigint(20) NOT NULL COMMENT '菜品ID',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_dish` (`user_id`,`dish_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
``` 