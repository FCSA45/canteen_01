# 评价系统 API 开发文档

## 概述
评价系统模块提供菜品评价、食堂评价、订单评价等完整评价功能。

## API列表

### 1. 提交菜品评价
**接口地址：** `POST /api/dishes/{dishId}/reviews`

**请求参数：**
```json
{
  "orderId": "number",
  "rating": "number",
  "content": "string",
  "images": ["string"],
  "tags": ["美味", "分量足", "性价比高"],
  "anonymous": "boolean"
}
```

**响应数据：**
```json
{
  "code": 200,
  "message": "评价成功",
  "data": {
    "reviewId": "number",
    "points": "number",
    "message": "感谢您的评价，获得5积分"
  }
}
```

### 2. 获取菜品评价列表
**接口地址：** `GET /api/dishes/{dishId}/reviews`

**请求参数：**
```
page: number
limit: number
rating: number (评分筛选 1-5)
hasImage: boolean (是否有图片)
sortBy: string (time|rating|like)
tag: string (标签筛选)
```

**响应数据：**
```json
{
  "code": 200,
  "data": {
    "summary": {
      "totalReviews": "number",
      "averageRating": "number",
      "ratingDistribution": {
        "5": "number",
        "4": "number", 
        "3": "number",
        "2": "number",
        "1": "number"
      },
      "popularTags": [
        {
          "tag": "美味",
          "count": "number"
        }
      ]
    },
    "reviews": [
      {
        "id": "number",
        "userId": "number",
        "username": "string",
        "avatar": "string",
        "rating": "number",
        "content": "string",
        "images": ["string"],
        "tags": ["string"],
        "likeCount": "number",
        "replyCount": "number",
        "isLiked": "boolean",
        "isAnonymous": "boolean",
        "createdAt": "string",
        "replies": [
          {
            "id": "number",
            "userId": "number",
            "username": "string",
            "content": "string",
            "createdAt": "string"
          }
        ]
      }
    ],
    "total": "number"
  }
}
```

### 3. 提交食堂评价
**接口地址：** `POST /api/canteens/{canteenId}/reviews`

### 4. 获取食堂评价列表
**接口地址：** `GET /api/canteens/{canteenId}/reviews`

### 5. 提交订单评价
**接口地址：** `POST /api/orders/{orderId}/reviews`

**请求参数：**
```json
{
  "overallRating": "number",
  "tasteRating": "number",
  "serviceRating": "number",
  "speedRating": "number",
  "content": "string",
  "images": ["string"],
  "dishReviews": [
    {
      "dishId": "number",
      "rating": "number",
      "tags": ["string"]
    }
  ],
  "suggestions": "string"
}
```

### 6. 获取我的评价列表
**接口地址：** `GET /api/user/reviews`

**请求参数：**
```
page: number
limit: number
type: string (dish|canteen|order)
status: string (published|pending|rejected)
```

### 7. 删除评价
**接口地址：** `DELETE /api/reviews/{reviewId}`

### 8. 点赞评价
**接口地址：** `POST /api/reviews/{reviewId}/like`

### 9. 取消点赞评价
**接口地址：** `DELETE /api/reviews/{reviewId}/like`

### 10. 举报评价
**接口地址：** `POST /api/reviews/{reviewId}/report`

**请求参数：**
```json
{
  "reason": "spam|inappropriate|fake|other",
  "description": "string"
}
```

### 11. 回复评价
**接口地址：** `POST /api/reviews/{reviewId}/reply`

**请求参数：**
```json
{
  "content": "string",
  "replyToUserId": "number"
}
```

### 12. 获取评价详情
**接口地址：** `GET /api/reviews/{reviewId}`

### 13. 上传评价图片
**接口地址：** `POST /api/reviews/upload-images`

**请求参数：**
```
Content-Type: multipart/form-data
images: File[]
```

**响应数据：**
```json
{
  "code": 200,
  "data": {
    "imageUrls": ["string"],
    "thumbnails": ["string"]
  }
}
```

### 14. 获取评价标签
**接口地址：** `GET /api/reviews/tags`

**响应数据：**
```json
{
  "code": 200,
  "data": {
    "positive": ["美味", "分量足", "性价比高", "服务好"],
    "negative": ["太咸", "分量少", "价格贵", "服务慢"],
    "neutral": ["普通", "还行", "一般"]
  }
}
```

### 15. 获取热门评价
**接口地址：** `GET /api/reviews/popular`

**请求参数：**
```
period: string (today|week|month)
type: string (dish|canteen)
limit: number
```

### 16. 获取最新评价
**接口地址：** `GET /api/reviews/latest`

### 17. 评价统计
**接口地址：** `GET /api/reviews/stats`

**响应数据：**
```json
{
  "code": 200,
  "data": {
    "myStats": {
      "totalReviews": "number",
      "totalLikes": "number",
      "averageRating": "number",
      "reviewDays": "number",
      "achievements": ["热心评价者", "美食达人"]
    },
    "systemStats": {
      "todayReviews": "number",
      "totalReviews": "number",
      "averageRating": "number",
      "activeReviewers": "number"
    }
  }
}
```

## 错误码说明

| 错误码 | 说明 |
|--------|------|
| 120001 | 评价内容不能为空 |
| 120002 | 评分必须在1-5之间 |
| 120003 | 已经评价过此订单 |
| 120004 | 订单未完成，无法评价 |
| 120005 | 评价图片上传失败 |
| 120006 | 评价不存在 |
| 120007 | 无权限删除此评价 |
| 120008 | 评价内容违规 |

## 数据库表结构

### reviews 表
```sql
CREATE TABLE `reviews` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `order_id` bigint(20) DEFAULT NULL COMMENT '订单ID',
  `dish_id` bigint(20) DEFAULT NULL COMMENT '菜品ID',
  `canteen_id` bigint(20) DEFAULT NULL COMMENT '食堂ID',
  `type` tinyint(1) NOT NULL COMMENT '评价类型 1-菜品评价 2-食堂评价 3-订单评价',
  `rating` tinyint(1) NOT NULL COMMENT '评分 1-5星',
  `taste_rating` tinyint(1) DEFAULT NULL COMMENT '口味评分',
  `service_rating` tinyint(1) DEFAULT NULL COMMENT '服务评分',
  `speed_rating` tinyint(1) DEFAULT NULL COMMENT '速度评分',
  `content` text COMMENT '评价内容',
  `images` json DEFAULT NULL COMMENT '评价图片',
  `tags` json DEFAULT NULL COMMENT '评价标签',
  `like_count` int(11) DEFAULT '0' COMMENT '点赞数',
  `reply_count` int(11) DEFAULT '0' COMMENT '回复数',
  `is_anonymous` tinyint(1) DEFAULT '0' COMMENT '是否匿名',
  `status` tinyint(1) DEFAULT '1' COMMENT '状态 1-正常 2-隐藏 3-删除',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_user` (`user_id`),
  KEY `idx_dish` (`dish_id`),
  KEY `idx_canteen` (`canteen_id`),
  KEY `idx_order` (`order_id`),
  KEY `idx_type_status` (`type`,`status`),
  KEY `idx_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
```

### review_likes 表
```sql
CREATE TABLE `review_likes` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `review_id` bigint(20) NOT NULL COMMENT '评价ID',
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_review_user` (`review_id`,`user_id`),
  KEY `idx_review` (`review_id`),
  KEY `idx_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
```

### review_replies 表
```sql
CREATE TABLE `review_replies` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `review_id` bigint(20) NOT NULL COMMENT '评价ID',
  `user_id` bigint(20) NOT NULL COMMENT '回复用户ID',
  `reply_to_user_id` bigint(20) DEFAULT NULL COMMENT '回复目标用户ID',
  `content` text NOT NULL COMMENT '回复内容',
  `status` tinyint(1) DEFAULT '1' COMMENT '状态',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_review` (`review_id`),
  KEY `idx_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
```

### review_reports 表
```sql
CREATE TABLE `review_reports` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `review_id` bigint(20) NOT NULL COMMENT '评价ID',
  `reporter_id` bigint(20) NOT NULL COMMENT '举报人ID',
  `reason` varchar(50) NOT NULL COMMENT '举报原因',
  `description` text COMMENT '举报描述',
  `status` tinyint(1) DEFAULT '1' COMMENT '处理状态 1-待处理 2-已处理 3-已驳回',
  `processed_at` timestamp NULL DEFAULT NULL COMMENT '处理时间',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_review` (`review_id`),
  KEY `idx_reporter` (`reporter_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
``` 