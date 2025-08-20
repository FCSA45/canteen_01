# 数据看板API开发文档

## 概述

数据看板模块提供智慧食堂管理系统的核心数据可视化功能，包括实时数据监控、营业趋势分析、窗口排行统计、餐厅运营概览等，为管理者提供全面的运营数据支撑。

## API基础信息

- **模块名称**: 数据看板 (Dashboard)
- **基础路径**: `/admin/dashboard`
- **认证方式**: Bearer Token
- **数据格式**: JSON

## API列表

### 1. 获取总览数据

**接口地址**: `GET /admin/dashboard/overview`

**功能描述**: 获取系统总览数据，包括关键运营指标和实时统计

**请求参数**:
```json
{
  "date": "2024-12-19",           // 查询日期，可选，默认今天
  "restaurant_id": 1,             // 餐厅ID筛选，可选
  "compare_yesterday": true       // 是否对比昨日数据，可选，默认true
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "获取成功",
  "data": {
    "date": "2024-12-19",
    "last_updated": "2024-12-19 15:30:00",
    "key_metrics": {
      "total_revenue": {
        "value": 45680.50,
        "currency": "CNY",
        "change": 12.5,
        "trend": "up",
        "yesterday": 40595.20
      },
      "total_orders": {
        "value": 1568,
        "change": 8.3,
        "trend": "up",
        "yesterday": 1448
      },
      "total_customers": {
        "value": 3254,
        "change": 15.2,
        "trend": "up", 
        "yesterday": 2825
      },
      "avg_order_value": {
        "value": 29.13,
        "currency": "CNY",
        "change": 3.8,
        "trend": "up",
        "yesterday": 28.04
      }
    },
    "operational_status": {
      "active_restaurants": 5,
      "total_restaurants": 6,
      "active_windows": 28,
      "total_windows": 32,
      "active_dishes": 156,
      "total_dishes": 180,
      "system_health": "excellent"
    },
    "real_time_stats": {
      "current_customers": 245,
      "queue_length": 89,
      "serving_rate": 4.2,
      "avg_wait_time": 8.5,
      "peak_hour": "12:00-13:00",
      "busiest_window": "川菜窗口"
    },
    "today_highlights": [
      {
        "type": "achievement",
        "icon": "trophy",
        "title": "营业额创新高",
        "description": "今日营业额突破4.5万元，创历史新高"
      },
      {
        "type": "alert",
        "icon": "warning",
        "title": "库存预警",
        "description": "有3种物料库存不足，需要及时补货"
      },
      {
        "type": "info",
        "icon": "info",
        "title": "客流高峰",
        "description": "午餐时段客流量较昨日增长15.2%"
      }
    ]
  }
}
```

### 2. 获取营业趋势数据

**接口地址**: `GET /admin/dashboard/trends`

**功能描述**: 获取营业趋势分析数据，支持多种时间维度

**请求参数**:
```json
{
  "timeRange": "week",            // 时间范围，可选：today, week, month，默认week
  "startDate": "2024-12-13",      // 开始日期，可选
  "endDate": "2024-12-19",        // 结束日期，可选
  "metrics": ["revenue", "orders"], // 指标类型，可选：revenue, orders, customers
  "restaurant_id": 1,             // 餐厅ID筛选，可选
  "granularity": "hour"           // 数据粒度，可选：hour, day，默认根据时间范围自动选择
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "获取成功",
  "data": {
    "time_range": "2024-12-13 至 2024-12-19",
    "granularity": "day",
    "total_points": 7,
    "series": [
      {
        "name": "营业额",
        "type": "revenue",
        "unit": "元",
        "color": "#409EFF",
        "data": [
          {
            "date": "2024-12-13",
            "value": 38950.30,
            "formatted": "¥38,950.30"
          },
          {
            "date": "2024-12-14", 
            "value": 42380.60,
            "formatted": "¥42,380.60"
          },
          {
            "date": "2024-12-15",
            "value": 35620.80,
            "formatted": "¥35,620.80"
          },
          {
            "date": "2024-12-16",
            "value": 41250.90,
            "formatted": "¥41,250.90"
          },
          {
            "date": "2024-12-17",
            "value": 43680.20,
            "formatted": "¥43,680.20"
          },
          {
            "date": "2024-12-18",
            "value": 46850.70,
            "formatted": "¥46,850.70"
          },
          {
            "date": "2024-12-19",
            "value": 45680.50,
            "formatted": "¥45,680.50"
          }
        ]
      },
      {
        "name": "订单数",
        "type": "orders", 
        "unit": "单",
        "color": "#67C23A",
        "data": [
          {
            "date": "2024-12-13",
            "value": 1356
          },
          {
            "date": "2024-12-14",
            "value": 1489
          },
          {
            "date": "2024-12-15",
            "value": 1245
          },
          {
            "date": "2024-12-16",
            "value": 1456
          },
          {
            "date": "2024-12-17",
            "value": 1523
          },
          {
            "date": "2024-12-18",
            "value": 1687
          },
          {
            "date": "2024-12-19",
            "value": 1568
          }
        ]
      }
    ],
    "summary": {
      "total_revenue": 294913.50,
      "total_orders": 10324,
      "avg_daily_revenue": 42130.50,
      "avg_daily_orders": 1474.86,
      "growth_rate": 17.2,
      "peak_day": {
        "date": "2024-12-18",
        "revenue": 46850.70,
        "orders": 1687
      }
    },
    "insights": [
      {
        "type": "trend",
        "message": "本周营业额较上周增长17.2%"
      },
      {
        "type": "pattern",
        "message": "周末客流量显著高于工作日"
      }
    ]
  }
}
```

### 3. 获取窗口排行

**接口地址**: `GET /admin/dashboard/top-windows`

**功能描述**: 获取窗口营业排行榜数据

**请求参数**:
```json
{
  "timeRange": "today",           // 时间范围，可选：today, week, month，默认today
  "rankBy": "revenue",            // 排序依据，可选：revenue, orders, customers，默认revenue
  "restaurant_id": 1,             // 餐厅ID筛选，可选
  "limit": 10                     // 返回数量，可选，默认10
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "获取成功",
  "data": {
    "time_range": "今日",
    "rank_by": "revenue",
    "last_updated": "2024-12-19 15:30:00",
    "rankings": [
      {
        "rank": 1,
        "window_id": 1,
        "window_name": "川菜窗口",
        "restaurant_name": "中央食堂一楼",
        "floor_name": "一楼",
        "revenue": 8956.50,
        "revenue_formatted": "¥8,956.50",
        "orders": 298,
        "customers": 456,
        "avg_order_value": 30.05,
        "growth_rate": 15.8,
        "status": "operating",
        "efficiency_score": 92.5
      },
      {
        "rank": 2,
        "window_id": 5,
        "window_name": "粤菜窗口",
        "restaurant_name": "中央食堂一楼",
        "floor_name": "一楼",
        "revenue": 7650.30,
        "revenue_formatted": "¥7,650.30",
        "orders": 256,
        "customers": 398,
        "avg_order_value": 29.88,
        "growth_rate": 8.9,
        "status": "operating",
        "efficiency_score": 88.2
      },
      {
        "rank": 3,
        "window_id": 3,
        "window_name": "面食窗口",
        "restaurant_name": "中央食堂一楼",
        "floor_name": "一楼",
        "revenue": 6850.80,
        "revenue_formatted": "¥6,850.80",
        "orders": 412,
        "customers": 523,
        "avg_order_value": 16.63,
        "growth_rate": 12.3,
        "status": "operating",
        "efficiency_score": 85.7
      }
    ],
    "summary": {
      "total_windows": 28,
      "active_windows": 26,
      "top_3_revenue": 23457.60,
      "top_3_percentage": 51.3,
      "avg_efficiency": 88.8
    }
  }
}
```

### 4. 获取实时数据

**接口地址**: `GET /admin/dashboard/realtime`

**功能描述**: 获取实时运营数据，包括当前客流、订单状态等

**请求参数**:
```json
{
  "restaurant_id": 1,             // 餐厅ID筛选，可选
  "include_history": true         // 是否包含最近历史数据，可选，默认true
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "获取成功",
  "data": {
    "timestamp": "2024-12-19 15:30:00",
    "current_status": {
      "total_customers": 245,
      "total_queue": 89,
      "total_serving": 156,
      "system_load": 78.5,
      "avg_wait_time": 8.5,
      "service_efficiency": 92.3
    },
    "orders_real_time": {
      "pending_orders": 23,
      "preparing_orders": 45,
      "ready_orders": 12,
      "completed_orders": 1568,
      "cancelled_orders": 8,
      "hourly_rate": 156
    },
    "window_status": [
      {
        "window_id": 1,
        "window_name": "川菜窗口",
        "status": "busy",
        "current_queue": 15,
        "serving_rate": 4.2,
        "efficiency": 95.2
      },
      {
        "window_id": 2,
        "window_name": "粤菜窗口",
        "status": "normal",
        "current_queue": 8,
        "serving_rate": 3.8,
        "efficiency": 88.6
      }
    ],
    "recent_trends": [
      {
        "time": "15:00",
        "customers": 198,
        "orders": 142
      },
      {
        "time": "15:15",
        "customers": 225,
        "orders": 158
      },
      {
        "time": "15:30",
        "customers": 245,
        "orders": 167
      }
    ],
    "alerts": [
      {
        "type": "warning",
        "priority": "medium",
        "message": "川菜窗口排队人数较多，建议增加服务人员",
        "timestamp": "2024-12-19 15:25:00"
      },
      {
        "type": "info",
        "priority": "low",
        "message": "库存物料"土豆"即将用完",
        "timestamp": "2024-12-19 15:20:00"
      }
    ]
  }
}
```

### 5. 获取营业额趋势数据

**接口地址**: `GET /admin/dashboard/revenue-trend`

**功能描述**: 获取详细的营业额趋势分析数据

**请求参数**:
```json
{
  "timeRange": "month",           // 时间范围，可选：week, month, quarter，默认month
  "startDate": "2024-11-19",      // 开始日期，可选
  "endDate": "2024-12-19",        // 结束日期，可选
  "restaurant_id": 1,             // 餐厅ID筛选，可选
  "breakdown": "category"         // 分解维度，可选：category, window, time，默认category
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "获取成功",
  "data": {
    "time_range": "2024-11-19 至 2024-12-19",
    "breakdown": "category",
    "total_revenue": 1356850.30,
    "daily_average": 43769.04,
    "growth_info": {
      "vs_last_period": 18.5,
      "vs_last_year": 25.3,
      "trend": "upward"
    },
    "category_breakdown": [
      {
        "category": "川菜",
        "revenue": 425680.50,
        "percentage": 31.4,
        "growth": 22.1,
        "color": "#FF6B6B"
      },
      {
        "category": "粤菜",
        "revenue": 358920.80,
        "percentage": 26.5,
        "growth": 15.8,
        "color": "#4ECDC4"
      },
      {
        "category": "面食",
        "revenue": 298650.30,
        "percentage": 22.0,
        "growth": 18.9,
        "color": "#45B7D1"
      },
      {
        "category": "汤品",
        "revenue": 156850.20,
        "percentage": 11.6,
        "growth": 12.3,
        "color": "#96CEB4"
      },
      {
        "category": "其他",
        "revenue": 116748.50,
        "percentage": 8.5,
        "growth": 8.7,
        "color": "#FFEAA7"
      }
    ],
    "time_series": [
      {
        "date": "2024-11-19",
        "revenue": 38950.30,
        "orders": 1356
      },
      {
        "date": "2024-11-20",
        "revenue": 42380.60,
        "orders": 1489
      }
    ],
    "peak_analysis": {
      "best_day": {
        "date": "2024-12-18",
        "revenue": 56850.90,
        "growth": 28.5
      },
      "best_week": {
        "week": "2024-12-16 至 2024-12-22",
        "revenue": 315680.50,
        "growth": 22.3
      },
      "best_month": {
        "month": "2024-12",
        "revenue": 1356850.30,
        "growth": 18.5
      }
    }
  }
}
```

### 6. 获取餐厅统计数据

**接口地址**: `GET /admin/dashboard/canteen-stats`

**功能描述**: 获取各餐厅的统计对比数据

**请求参数**:
```json
{
  "timeRange": "today",           // 时间范围，可选：today, week, month，默认today
  "metrics": ["revenue", "orders", "customers"], // 统计指标，可选
  "compare_mode": "ranking"       // 对比模式，可选：ranking, percentage，默认ranking
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "获取成功",
  "data": {
    "time_range": "今日",
    "last_updated": "2024-12-19 15:30:00",
    "total_summary": {
      "total_revenue": 45680.50,
      "total_orders": 1568,
      "total_customers": 3254,
      "active_restaurants": 5
    },
    "restaurant_stats": [
      {
        "rank": 1,
        "restaurant_id": 1,
        "restaurant_name": "中央食堂一楼",
        "revenue": 18650.80,
        "revenue_percentage": 40.83,
        "orders": 642,
        "orders_percentage": 40.94,
        "customers": 1285,
        "customers_percentage": 39.49,
        "windows_count": 8,
        "avg_order_value": 29.05,
        "efficiency_score": 92.5,
        "status": "excellent"
      },
      {
        "rank": 2,
        "restaurant_id": 2,
        "restaurant_name": "中央食堂二楼",
        "revenue": 12850.30,
        "revenue_percentage": 28.14,
        "orders": 456,
        "orders_percentage": 29.08,
        "customers": 958,
        "customers_percentage": 29.44,
        "windows_count": 6,
        "avg_order_value": 28.18,
        "efficiency_score": 88.2,
        "status": "good"
      },
      {
        "rank": 3,
        "restaurant_id": 3,
        "restaurant_name": "东区食堂",
        "revenue": 8950.60,
        "revenue_percentage": 19.59,
        "orders": 298,
        "orders_percentage": 19.01,
        "customers": 645,
        "customers_percentage": 19.82,
        "windows_count": 5,
        "avg_order_value": 30.04,
        "efficiency_score": 85.7,
        "status": "good"
      },
      {
        "rank": 4,
        "restaurant_id": 4,
        "restaurant_name": "西区食堂",
        "revenue": 3850.90,
        "revenue_percentage": 8.43,
        "orders": 132,
        "orders_percentage": 8.42,
        "customers": 256,
        "customers_percentage": 7.87,
        "windows_count": 3,
        "avg_order_value": 29.17,
        "efficiency_score": 78.9,
        "status": "average"
      },
      {
        "rank": 5,
        "restaurant_id": 5,
        "restaurant_name": "南区食堂",
        "revenue": 1372.90,
        "revenue_percentage": 3.01,
        "orders": 40,
        "orders_percentage": 2.55,
        "customers": 110,
        "customers_percentage": 3.38,
        "windows_count": 2,
        "avg_order_value": 34.32,
        "efficiency_score": 72.3,
        "status": "needs_attention"
      }
    ],
    "insights": [
      {
        "type": "performance",
        "message": "中央食堂一楼表现最佳，贡献了40.83%的营业额"
      },
      {
        "type": "efficiency",
        "message": "南区食堂虽然订单量少，但客单价最高"
      },
      {
        "type": "attention",
        "message": "南区食堂需要关注，效率评分较低"
      }
    ]
  }
}
```

## 错误码说明

| 错误码 | 描述 | 解决方案 |
|--------|------|----------|
| 10001 | 时间范围参数无效 | 检查时间范围格式和有效性 |
| 10002 | 开始日期晚于结束日期 | 确保日期范围正确 |
| 10003 | 日期范围超出限制 | 缩小查询日期范围（最大90天） |
| 10004 | 餐厅不存在 | 检查餐厅ID是否正确 |
| 10005 | 指标类型不支持 | 使用支持的指标类型 |
| 10006 | 数据获取失败 | 检查数据源连接状态 |
| 10007 | 实时数据更新延迟 | 稍后重试或检查数据同步状态 |
| 10008 | 权限不足 | 检查数据看板查看权限 |
| 10009 | 数据处理超时 | 缩小查询范围或使用异步请求 |
| 10010 | 排序参数无效 | 检查排序字段和方式 |

## 业务逻辑说明

### 数据更新频率
- 实时数据：每30秒更新一次
- 趋势数据：每5分钟更新一次
- 统计数据：每小时更新一次
- 总览数据：每15分钟更新一次

### 数据计算规则
- 营业额：已完成订单的实际支付金额
- 客流量：去重后的实际用户数
- 平均客单价：总营业额 / 总订单数
- 增长率：(当期值 - 对比期值) / 对比期值 × 100%

### 状态等级定义
- `excellent`: 效率评分 >= 90
- `good`: 80 <= 效率评分 < 90
- `average`: 70 <= 效率评分 < 80
- `needs_attention`: 效率评分 < 70

### 趋势分析算法
- 基于历史数据的移动平均算法
- 考虑季节性和周期性因素
- 异常值检测和平滑处理

## 测试用例

```bash
# 获取总览数据
curl -X GET "http://localhost:8080/admin/dashboard/overview?date=2024-12-19&compare_yesterday=true" \
  -H "Authorization: Bearer {token}"

# 获取营业趋势
curl -X GET "http://localhost:8080/admin/dashboard/trends?timeRange=week&metrics[]=revenue&metrics[]=orders" \
  -H "Authorization: Bearer {token}"

# 获取窗口排行
curl -X GET "http://localhost:8080/admin/dashboard/top-windows?timeRange=today&rankBy=revenue&limit=10" \
  -H "Authorization: Bearer {token}"

# 获取实时数据
curl -X GET "http://localhost:8080/admin/dashboard/realtime?restaurant_id=1&include_history=true" \
  -H "Authorization: Bearer {token}"

# 获取营业额趋势
curl -X GET "http://localhost:8080/admin/dashboard/revenue-trend?timeRange=month&breakdown=category" \
  -H "Authorization: Bearer {token}"

# 获取餐厅统计
curl -X GET "http://localhost:8080/admin/dashboard/canteen-stats?timeRange=today&compare_mode=ranking" \
  -H "Authorization: Bearer {token}"
```

## 更新日志

- v1.0.0 (2024-12-19): 初始版本
- 计划添加预测分析功能
- 计划添加自定义仪表盘配置
- 计划添加数据导出和报表订阅功能 