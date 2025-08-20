# 食堂信息 API 开发文档

## 概述
食堂信息模块提供食堂查询、窗口信息、营业状态、地图导航等功能。

## API列表

### 1. 获取食堂列表
**接口地址：** `GET /api/canteens`

**请求参数：**
```
page: number (页码，默认1)
limit: number (每页数量，默认20)
keyword: string (搜索关键词)
status: number (营业状态 1-营业 0-停业)
sort: string (排序方式: distance, rating, name)
latitude: number (用户纬度，用于距离排序)
longitude: number (用户经度，用于距离排序)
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
        "address": "string",
        "latitude": "number",
        "longitude": "number",
        "phone": "string",
        "images": ["string"],
        "businessHours": {
          "breakfast": "07:00-09:00",
          "lunch": "11:00-13:30",
          "dinner": "17:00-19:30"
        },
        "floorCount": "number",
        "capacity": "number",
        "rating": "number",
        "status": "number",
        "distance": "number",
        "crowdLevel": "string",
        "windowCount": "number",
        "isFavorite": "boolean"
      }
    ],
    "total": "number",
    "page": "number",
    "limit": "number"
  }
}
```

### 2. 获取食堂详情
**接口地址：** `GET /api/canteens/{id}`

**响应数据：**
```json
{
  "code": 200,
  "data": {
    "id": "number",
    "name": "string",
    "description": "string",
    "address": "string",
    "latitude": "number",
    "longitude": "number",
    "phone": "string",
    "images": ["string"],
    "businessHours": {
      "breakfast": "07:00-09:00",
      "lunch": "11:00-13:30",
      "dinner": "17:00-19:30"
    },
    "floorCount": "number",
    "capacity": "number",
    "rating": "number",
    "status": "number",
    "facilities": ["WiFi", "空调", "座椅"],
    "crowdLevel": {
      "level": "normal",
      "text": "正常",
      "color": "#67C23A"
    },
    "floors": [
      {
        "floor": "number",
        "windows": [
          {
            "id": "number",
            "name": "string",
            "position": "string",
            "rating": "number",
            "queueCount": "number",
            "status": "number",
            "dishCount": "number"
          }
        ]
      }
    ],
    "announcements": [
      {
        "id": "number",
        "title": "string",
        "content": "string",
        "publishTime": "string"
      }
    ],
    "isFavorite": "boolean"
  }
}
```

### 3. 获取食堂营业状态
**接口地址：** `GET /api/canteens/{id}/status`

**响应数据：**
```json
{
  "code": 200,
  "data": {
    "canteenId": "number",
    "status": "number",
    "currentMealTime": "breakfast|lunch|dinner|none",
    "nextMealTime": "string",
    "crowdLevel": {
      "level": "low|normal|high|full",
      "text": "string",
      "percentage": "number"
    },
    "openWindows": "number",
    "totalWindows": "number"
  }
}
```

### 4. 获取食堂窗口列表
**接口地址：** `GET /api/canteens/{id}/windows`

**请求参数：**
```
floor: number (楼层筛选)
status: number (状态筛选)
```

**响应数据：**
```json
{
  "code": 200,
  "data": [
    {
      "id": "number",
      "name": "string",
      "description": "string",
      "floor": "number",
      "position": "string",
      "businessHours": {
        "breakfast": "07:00-09:00",
        "lunch": "11:00-13:30",
        "dinner": "17:00-19:30"
      },
      "contactPhone": "string",
      "rating": "number",
      "queueCount": "number",
      "status": "number",
      "dishCount": "number",
      "popularDishes": [
        {
          "id": "number",
          "name": "string",
          "price": "number",
          "image": "string"
        }
      ]
    }
  ]
}
```

### 5. 获取窗口详情
**接口地址：** `GET /api/windows/{id}`

### 6. 获取食堂拥挤度
**接口地址：** `GET /api/canteens/{id}/crowd-level`

**响应数据：**
```json
{
  "code": 200,
  "data": {
    "level": "low|normal|high|full",
    "text": "空闲|正常|拥挤|爆满",
    "percentage": "number",
    "estimatedWaitTime": "number",
    "trend": "rising|stable|falling",
    "updateTime": "string"
  }
}
```

### 7. 获取附近食堂
**接口地址：** `GET /api/canteens/nearby`

**请求参数：**
```
latitude: number (必需)
longitude: number (必需)
radius: number (搜索半径，单位km，默认5)
limit: number (返回数量，默认10)
```

### 8. 搜索食堂
**接口地址：** `GET /api/canteens/search`

**请求参数：**
```
q: string (搜索关键词)
latitude: number (用户位置)
longitude: number (用户位置)
radius: number (搜索半径)
rating: number (最低评分)
features: string[] (设施特色)
```

### 9. 收藏/取消收藏食堂
**接口地址：** `POST /api/canteens/{id}/favorite`
**接口地址：** `DELETE /api/canteens/{id}/favorite`

### 10. 获取食堂公告
**接口地址：** `GET /api/canteens/{id}/announcements`

### 11. 获取食堂地图信息
**接口地址：** `GET /api/canteens/{id}/map`

**响应数据：**
```json
{
  "code": 200,
  "data": {
    "canteenId": "number",
    "mapData": {
      "floors": [
        {
          "floor": "number",
          "floorPlan": "string",
          "windows": [
            {
              "id": "number",
              "name": "string",
              "x": "number",
              "y": "number",
              "width": "number",
              "height": "number"
            }
          ],
          "facilities": [
            {
              "type": "restroom|elevator|stairs|cashier",
              "x": "number",
              "y": "number"
            }
          ]
        }
      ]
    }
  }
}
```

### 12. 预约取餐时间
**接口地址：** `POST /api/canteens/reserve-pickup`

**请求参数：**
```json
{
  "canteenId": "number",
  "windowId": "number",
  "pickupTime": "string",
  "dishIds": ["number"],
  "remark": "string"
}
```

## 错误码说明

| 错误码 | 说明 |
|--------|------|
| 60001 | 食堂不存在 |
| 60002 | 食堂已停业 |
| 60003 | 窗口不存在 |
| 60004 | 窗口已停业 |
| 60005 | 预约时间无效 |
| 60006 | 超出预约范围 |

## 数据库表结构

### canteens 表
```sql
CREATE TABLE `canteens` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `name` varchar(100) NOT NULL COMMENT '食堂名称',
  `description` text COMMENT '食堂描述',
  `address` varchar(255) DEFAULT NULL COMMENT '食堂地址',
  `latitude` decimal(10,7) DEFAULT NULL COMMENT '纬度',
  `longitude` decimal(10,7) DEFAULT NULL COMMENT '经度',
  `phone` varchar(20) DEFAULT NULL COMMENT '联系电话',
  `images` json DEFAULT NULL COMMENT '食堂图片',
  `business_hours` json DEFAULT NULL COMMENT '营业时间',
  `floor_count` int(11) DEFAULT '1' COMMENT '楼层数',
  `capacity` int(11) DEFAULT '0' COMMENT '容纳人数',
  `rating` decimal(3,2) DEFAULT '0.00' COMMENT '评分',
  `status` tinyint(1) DEFAULT '1' COMMENT '状态 1-营业 0-停业',
  `sort` int(11) DEFAULT '0' COMMENT '排序',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_status` (`status`),
  KEY `idx_location` (`latitude`,`longitude`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
```

### windows 表
```sql
CREATE TABLE `windows` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `canteen_id` bigint(20) NOT NULL COMMENT '食堂ID',
  `name` varchar(100) NOT NULL COMMENT '窗口名称',
  `description` text COMMENT '窗口描述',
  `floor` int(11) DEFAULT '1' COMMENT '所在楼层',
  `position` varchar(50) DEFAULT NULL COMMENT '位置描述',
  `business_hours` json DEFAULT NULL COMMENT '营业时间',
  `contact_phone` varchar(20) DEFAULT NULL COMMENT '联系电话',
  `rating` decimal(3,2) DEFAULT '0.00' COMMENT '评分',
  `queue_count` int(11) DEFAULT '0' COMMENT '排队人数',
  `status` tinyint(1) DEFAULT '1' COMMENT '状态 1-营业 0-停业',
  `sort` int(11) DEFAULT '0' COMMENT '排序',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_canteen` (`canteen_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
```

### canteen_announcements 表
```sql
CREATE TABLE `canteen_announcements` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `canteen_id` bigint(20) NOT NULL COMMENT '食堂ID',
  `title` varchar(255) NOT NULL COMMENT '公告标题',
  `content` text NOT NULL COMMENT '公告内容',
  `type` tinyint(1) DEFAULT '1' COMMENT '公告类型 1-普通 2-重要 3-紧急',
  `status` tinyint(1) DEFAULT '1' COMMENT '状态 1-发布 0-草稿',
  `publish_time` timestamp NULL DEFAULT NULL COMMENT '发布时间',
  `expire_time` timestamp NULL DEFAULT NULL COMMENT '过期时间',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_canteen` (`canteen_id`),
  KEY `idx_status_time` (`status`,`publish_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
``` 