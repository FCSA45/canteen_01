# 推荐系统 API 开发文档

## 概述
智能推荐系统模块提供个性化推荐、热门推荐、协同过滤等多种推荐算法。

## API列表

### 1. 获取个性化推荐
**接口地址：** `GET /api/recommendations/personalized`

**请求参数：**
```
limit: number (返回数量，默认10)
scene: string (推荐场景: homepage|cart|order|detail)
excludeIds: string[] (排除的菜品ID)
```

**响应数据：**
```json
{
  "code": 200,
  "data": [
    {
      "dishId": "number",
      "dishName": "string",
      "dishImage": "string",
      "price": "number",
      "originalPrice": "number",
      "rating": "number",
      "salesCount": "number",
      "canteenName": "string",
      "windowName": "string",
      "reason": "基于您的偏好|经常购买|营养搭配",
      "reasonType": "preference|history|nutrition",
      "score": "number",
      "tags": ["热销", "推荐"],
      "discount": "number"
    }
  ]
}
```

### 2. 获取热门推荐
**接口地址：** `GET /api/recommendations/popular`

**请求参数：**
```
period: string (时间段: today|week|month)
category: number (分类筛选)
canteen: number (食堂筛选)
limit: number
```

### 3. 获取基于历史的推荐
**接口地址：** `GET /api/recommendations/history-based`

**请求参数：**
```
type: string (similar|complement|reorder)
limit: number
```

### 4. 获取协同过滤推荐
**接口地址：** `GET /api/recommendations/collaborative`

**请求参数：**
```
algorithm: string (user_cf|item_cf|matrix_factorization)
limit: number
```

### 5. 获取相似用户推荐
**接口地址：** `GET /api/recommendations/similar-users`

### 6. 获取时段推荐
**接口地址：** `GET /api/recommendations/time-based`

**请求参数：**
```
timeSlot: string (breakfast|lunch|dinner|snack)
weekday: number (1-7, 1为周一)
```

**响应数据：**
```json
{
  "code": 200,
  "data": {
    "timeSlot": "lunch",
    "timeSlotText": "午餐时段",
    "recommendations": [
      {
        "dishId": "number",
        "dishName": "string",
        "dishImage": "string",
        "price": "number",
        "reason": "午餐时段热门选择",
        "popularity": "number",
        "estimatedTime": "number"
      }
    ],
    "tips": "建议提前15分钟下单，避开用餐高峰"
  }
}
```

### 7. 获取营养均衡推荐
**接口地址：** `GET /api/recommendations/nutrition`

**请求参数：**
```
currentDishes: number[] (当前已选菜品)
nutritionGoal: string (balanced|low_fat|high_protein|vegetarian)
```

**响应数据：**
```json
{
  "code": 200,
  "data": {
    "nutritionAnalysis": {
      "currentNutrition": {
        "calories": "number",
        "protein": "number",
        "fat": "number",
        "carbohydrate": "number"
      },
      "recommendedNutrition": {
        "calories": "number",
        "protein": "number",
        "fat": "number",
        "carbohydrate": "number"
      },
      "gap": {
        "calories": "number",
        "protein": "number",
        "fat": "number",
        "carbohydrate": "number"
      }
    },
    "recommendations": [
      {
        "dishId": "number",
        "dishName": "string",
        "reason": "补充蛋白质|平衡营养|减少热量",
        "nutritionScore": "number",
        "nutritionBenefit": "高蛋白低脂肪"
      }
    ]
  }
}
```

### 8. 获取价格优惠推荐
**接口地址：** `GET /api/recommendations/discount`

**请求参数：**
```
maxPrice: number (最高价格)
discountType: string (percentage|amount)
minDiscount: number (最低优惠)
```

### 9. 上报用户行为
**接口地址：** `POST /api/recommendations/behavior`

**请求参数：**
```json
{
  "action": "view|click|add_cart|purchase|favorite|share",
  "targetType": "dish|canteen|window",
  "targetId": "number",
  "context": {
    "scene": "homepage|search|detail|recommendation",
    "position": "number",
    "sourceType": "recommendation|search|category",
    "duration": "number"
  },
  "timestamp": "number"
}
```

### 10. 反馈推荐结果
**接口地址：** `POST /api/recommendations/feedback`

**请求参数：**
```json
{
  "recommendationId": "string",
  "dishId": "number",
  "action": "like|dislike|not_interested|purchased",
  "reason": "string",
  "rating": "number"
}
```

### 11. 获取推荐解释
**接口地址：** `GET /api/recommendations/{id}/explanation`

**响应数据：**
```json
{
  "code": 200,
  "data": {
    "recommendationId": "string",
    "dishId": "number",
    "algorithm": "collaborative_filtering",
    "explanation": {
      "primaryReason": "基于您的历史偏好",
      "detailReasons": [
        "您经常购买川菜类菜品",
        "与您喜好相似的用户也喜欢这道菜",
        "这道菜在您常去的食堂很受欢迎"
      ],
      "confidence": "0.85",
      "similarUsers": "142位用户",
      "popularityRank": "3"
    }
  }
}
```

### 12. 刷新推荐
**接口地址：** `POST /api/recommendations/refresh`

**请求参数：**
```json
{
  "scene": "homepage|personal",
  "algorithm": "string",
  "forceRefresh": "boolean"
}
```

## 错误码说明

| 错误码 | 说明 |
|--------|------|
| 110001 | 推荐数据不足 |
| 110002 | 用户行为数据不足 |
| 110003 | 推荐算法错误 |
| 110004 | 推荐参数无效 |
| 110005 | 推荐服务不可用 |

## 数据库表结构

### user_behaviors 表
```sql
CREATE TABLE `user_behaviors` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `action` varchar(50) NOT NULL COMMENT '行为类型',
  `target_type` varchar(50) DEFAULT NULL COMMENT '目标类型',
  `target_id` bigint(20) DEFAULT NULL COMMENT '目标ID',
  `context` json DEFAULT NULL COMMENT '上下文信息',
  `score` decimal(5,2) DEFAULT '1.00' COMMENT '行为权重',
  `ip` varchar(45) DEFAULT NULL COMMENT 'IP地址',
  `user_agent` varchar(500) DEFAULT NULL COMMENT '用户代理',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_user_action` (`user_id`,`action`),
  KEY `idx_target` (`target_type`,`target_id`),
  KEY `idx_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
```

### recommendation_logs 表
```sql
CREATE TABLE `recommendation_logs` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `recommendation_id` varchar(64) NOT NULL COMMENT '推荐ID',
  `algorithm` varchar(50) NOT NULL COMMENT '推荐算法',
  `scene` varchar(50) DEFAULT NULL COMMENT '推荐场景',
  `dish_ids` json NOT NULL COMMENT '推荐菜品ID列表',
  `scores` json DEFAULT NULL COMMENT '推荐分数',
  `clicked_ids` json DEFAULT NULL COMMENT '点击的菜品ID',
  `purchased_ids` json DEFAULT NULL COMMENT '购买的菜品ID',
  `feedback` json DEFAULT NULL COMMENT '用户反馈',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_user` (`user_id`),
  KEY `idx_recommendation_id` (`recommendation_id`),
  KEY `idx_algorithm` (`algorithm`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
```

### user_preferences 表
```sql
CREATE TABLE `user_preferences` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `category_preferences` json DEFAULT NULL COMMENT '分类偏好',
  `taste_preferences` json DEFAULT NULL COMMENT '口味偏好',
  `price_preferences` json DEFAULT NULL COMMENT '价格偏好',
  `time_preferences` json DEFAULT NULL COMMENT '时间偏好',
  `nutrition_preferences` json DEFAULT NULL COMMENT '营养偏好',
  `last_updated` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
``` 