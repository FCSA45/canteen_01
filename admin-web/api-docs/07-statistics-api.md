# 统计分析API开发文档

## 概述

统计分析模块提供食堂运营的全方位数据分析，包括营业额趋势、订单统计、客流分析、菜品销量、成本分析等多维度数据统计和可视化展示。

## API基础信息

- **模块名称**: 统计分析 (Statistics & Analytics)
- **基础路径**: `/admin/statistics`
- **认证方式**: Bearer Token
- **数据格式**: JSON

## API列表

### 1. 获取统计概览

**接口地址**: `GET /admin/statistics/overview`

**功能描述**: 获取统计数据总览，包括关键指标和同比环比数据

**请求参数**:
```json
{
  "timeRange": "week",          // 时间范围，可选：today, week, month, quarter, year
  "startDate": "2024-12-01",    // 开始日期，可选，格式YYYY-MM-DD
  "endDate": "2024-12-19",      // 结束日期，可选，格式YYYY-MM-DD
  "restaurant_id": 1,           // 餐厅ID筛选，可选
  "compare_period": true        // 是否包含对比期数据，可选，默认true
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "获取成功",
  "data": {
    "current_period": {
      "start_date": "2024-12-13",
      "end_date": "2024-12-19",
      "revenue": 45680.50,
      "orders": 1568,
      "customers": 3254,
      "avg_order_value": 29.13,
      "dishes_sold": 4892,
      "refund_rate": 2.3,
      "satisfaction_rate": 4.7
    },
    "compare_period": {
      "start_date": "2024-12-06",
      "end_date": "2024-12-12",
      "revenue": 42350.80,
      "orders": 1456,
      "customers": 3018,
      "avg_order_value": 29.08,
      "dishes_sold": 4523,
      "refund_rate": 2.8,
      "satisfaction_rate": 4.6
    },
    "trends": {
      "revenue_trend": 7.86,
      "orders_trend": 7.69,
      "customers_trend": 7.82,
      "avg_order_trend": 0.17,
      "dishes_trend": 8.16,
      "refund_trend": -17.86,
      "satisfaction_trend": 2.17
    },
    "period_details": {
      "working_days": 7,
      "peak_day": {
        "date": "2024-12-18",
        "revenue": 8950.30,
        "orders": 298
      },
      "lowest_day": {
        "date": "2024-12-15",
        "revenue": 4230.60,
        "orders": 158
      }
    }
  }
}
```

### 2. 获取营业趋势

**接口地址**: `GET /admin/statistics/trends`

**功能描述**: 获取营业趋势数据，支持多种时间维度和指标

**请求参数**:
```json
{
  "timeRange": "month",         // 时间范围，可选：week, month, quarter, year
  "startDate": "2024-11-01",    // 开始日期，可选
  "endDate": "2024-12-19",      // 结束日期，可选
  "groupBy": "day",             // 分组方式，可选：hour, day, week, month
  "metrics": ["revenue", "orders"], // 指标类型，可选数组
  "restaurant_id": 1,           // 餐厅ID筛选，可选
  "window_id": 1                // 窗口ID筛选，可选
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "获取成功",
  "data": {
    "period_info": {
      "start_date": "2024-11-01",
      "end_date": "2024-12-19",
      "total_points": 49,
      "group_by": "day"
    },
    "series": [
      {
        "name": "营业额",
        "type": "revenue",
        "unit": "元",
        "data": [
          {
            "date": "2024-11-01",
            "value": 6850.30,
            "orders": 189,
            "customers": 412
          },
          {
            "date": "2024-11-02", 
            "value": 7230.60,
            "orders": 205,
            "customers": 438
          }
        ]
      },
      {
        "name": "订单数",
        "type": "orders",
        "unit": "单",
        "data": [
          {
            "date": "2024-11-01",
            "value": 189
          },
          {
            "date": "2024-11-02",
            "value": 205
          }
        ]
      }
    ],
    "summary": {
      "total_revenue": 315680.50,
      "total_orders": 8956,
      "avg_daily_revenue": 6442.46,
      "avg_daily_orders": 182.77,
      "highest_day": {
        "date": "2024-12-18",
        "revenue": 8950.30
      },
      "lowest_day": {
        "date": "2024-11-15",
        "revenue": 3250.80
      }
    }
  }
}
```

### 3. 获取收入构成分析

**接口地址**: `GET /admin/statistics/revenue-sources`

**功能描述**: 获取收入来源构成分析数据

**请求参数**:
```json
{
  "timeRange": "month",         // 时间范围，可选：week, month, quarter, year
  "startDate": "2024-12-01",    // 开始日期，可选
  "endDate": "2024-12-19",      // 结束日期，可选
  "dimension": "category",      // 分析维度，可选：category, window, restaurant, dish
  "restaurant_id": 1,           // 餐厅ID筛选，可选
  "top_n": 10                   // 返回Top N数据，可选，默认10
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "获取成功",
  "data": {
    "total_revenue": 45680.50,
    "analysis_dimension": "category",
    "period": "2024-12-01 至 2024-12-19",
    "breakdown": [
      {
        "name": "热菜",
        "value": 18650.80,
        "percentage": 40.83,
        "orders": 1256,
        "avg_price": 14.85,
        "growth_rate": 12.5
      },
      {
        "name": "主食",
        "value": 12350.30,
        "percentage": 27.04,
        "orders": 2485,
        "avg_price": 4.97,
        "growth_rate": 8.3
      },
      {
        "name": "汤品",
        "value": 8950.20,
        "percentage": 19.59,
        "orders": 1789,
        "avg_price": 5.00,
        "growth_rate": -2.1
      },
      {
        "name": "饮品",
        "value": 3450.60,
        "percentage": 7.55,
        "orders": 1150,
        "avg_price": 3.00,
        "growth_rate": 15.8
      },
      {
        "name": "其他",
        "value": 2278.60,
        "percentage": 4.99,
        "orders": 456,
        "avg_price": 4.99,
        "growth_rate": 5.2
      }
    ],
    "insights": [
      {
        "type": "top_performer",
        "message": "热菜类别贡献最大营收，占比40.83%"
      },
      {
        "type": "growth_leader",
        "message": "饮品类别增长最快，增长率15.8%"
      },
      {
        "type": "attention_needed",
        "message": "汤品类别出现下降，需要关注"
      }
    ]
  }
}
```

### 4. 获取菜品销量排行

**接口地址**: `GET /admin/statistics/dish-ranking`

**功能描述**: 获取菜品销量和营收排行榜

**请求参数**:
```json
{
  "timeRange": "week",          // 时间范围，可选：today, week, month, quarter
  "startDate": "2024-12-13",    // 开始日期，可选
  "endDate": "2024-12-19",      // 结束日期，可选
  "rankBy": "revenue",          // 排序依据，可选：sales, revenue, profit
  "category_id": 1,             // 分类ID筛选，可选
  "restaurant_id": 1,           // 餐厅ID筛选，可选
  "window_id": 1,               // 窗口ID筛选，可选
  "limit": 20                   // 返回数量，可选，默认20
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "获取成功",
  "data": {
    "period": "2024-12-13 至 2024-12-19",
    "rank_by": "revenue",
    "total_dishes": 128,
    "rankings": [
      {
        "rank": 1,
        "dish_id": 1,
        "dish_name": "宫保鸡丁",
        "category_name": "川菜",
        "sales_quantity": 256,
        "revenue": 4812.80,
        "avg_price": 18.80,
        "profit": 1925.12,
        "profit_margin": 40.0,
        "growth_rate": 15.6,
        "rating": 4.8,
        "rating_count": 89,
        "image": "https://example.com/dish1.jpg"
      },
      {
        "rank": 2,
        "dish_id": 5,
        "dish_name": "红烧肉",
        "category_name": "经典菜",
        "sales_quantity": 198,
        "revenue": 3920.40,
        "avg_price": 19.80,
        "profit": 1568.16,
        "profit_margin": 40.0,
        "growth_rate": 8.9,
        "rating": 4.7,
        "rating_count": 67,
        "image": "https://example.com/dish5.jpg"
      }
    ],
    "summary": {
      "total_sales": 4892,
      "total_revenue": 45680.50,
      "avg_price": 9.34,
      "top_10_percentage": 68.5
    },
    "category_performance": [
      {
        "category_name": "川菜",
        "dishes_count": 3,
        "total_revenue": 8950.30,
        "percentage": 19.59
      }
    ]
  }
}
```

### 5. 获取时段分析

**接口地址**: `GET /admin/statistics/time-analysis`

**功能描述**: 获取不同时段的营业分析数据

**请求参数**:
```json
{
  "timeRange": "week",          // 时间范围，可选：week, month
  "startDate": "2024-12-13",    // 开始日期，可选
  "endDate": "2024-12-19",      // 结束日期，可选
  "restaurant_id": 1,           // 餐厅ID筛选，可选
  "analysis_type": "hourly"     // 分析类型，可选：hourly, meal_period
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "获取成功",
  "data": {
    "period": "2024-12-13 至 2024-12-19",
    "analysis_type": "hourly",
    "hourly_data": [
      {
        "hour": 7,
        "orders": 145,
        "revenue": 1250.60,
        "customers": 298,
        "avg_order_value": 8.62,
        "peak_level": "low"
      },
      {
        "hour": 11,
        "orders": 389,
        "revenue": 7856.90,
        "customers": 756,
        "avg_order_value": 20.20,
        "peak_level": "high"
      },
      {
        "hour": 17,
        "orders": 425,
        "revenue": 8956.50,
        "customers": 823,
        "avg_order_value": 21.08,
        "peak_level": "high"
      }
    ],
    "meal_periods": [
      {
        "name": "早餐",
        "time_range": "07:00-09:00",
        "orders": 298,
        "revenue": 2850.30,
        "percentage": 6.24,
        "avg_order_value": 9.57
      },
      {
        "name": "午餐",
        "time_range": "11:00-14:00",
        "orders": 1256,
        "revenue": 28950.80,
        "percentage": 63.39,
        "avg_order_value": 23.05
      },
      {
        "name": "晚餐",
        "time_range": "17:00-20:00",
        "orders": 1014,
        "revenue": 13879.40,
        "percentage": 30.37,
        "avg_order_value": 13.69
      }
    ],
    "peak_analysis": {
      "busiest_hour": {
        "hour": 17,
        "orders": 425,
        "description": "下午5点是最繁忙时段"
      },
      "quietest_hour": {
        "hour": 15,
        "orders": 23,
        "description": "下午3点是最清闲时段"
      },
      "recommendations": [
        "建议在11-12点和17-18点增加人手",
        "下午3-4点可以安排员工休息或设备维护"
      ]
    }
  }
}
```

### 6. 获取客户分析

**接口地址**: `GET /admin/statistics/customer-analysis`

**功能描述**: 获取用户行为和消费分析数据

**请求参数**:
```json
{
  "timeRange": "month",         // 时间范围，可选：week, month, quarter
  "startDate": "2024-11-01",    // 开始日期，可选
  "endDate": "2024-12-19",      // 结束日期，可选
  "restaurant_id": 1,           // 餐厅ID筛选，可选
  "analysis_dimension": "consumption" // 分析维度，可选：consumption, frequency, preference
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "获取成功",
  "data": {
    "period": "2024-11-01 至 2024-12-19",
    "total_customers": 3254,
    "new_customers": 456,
    "returning_customers": 2798,
    "customer_segments": [
      {
        "segment": "高消费用户",
        "criteria": "月消费>500元",
        "count": 125,
        "percentage": 3.84,
        "avg_order_value": 45.60,
        "total_revenue": 28950.80,
        "revenue_percentage": 63.39
      },
      {
        "segment": "中消费用户", 
        "criteria": "月消费100-500元",
        "count": 1256,
        "percentage": 38.61,
        "avg_order_value": 23.80,
        "total_revenue": 14856.20,
        "revenue_percentage": 32.51
      },
      {
        "segment": "低消费用户",
        "criteria": "月消费<100元",
        "count": 1873,
        "percentage": 57.55,
        "avg_order_value": 8.95,
        "total_revenue": 1873.50,
        "revenue_percentage": 4.10
      }
    ],
    "consumption_distribution": [
      {
        "range": "0-50元",
        "count": 1245,
        "percentage": 38.26
      },
      {
        "range": "50-100元",
        "count": 986,
        "percentage": 30.30
      },
      {
        "range": "100-200元",
        "count": 654,
        "percentage": 20.09
      },
      {
        "range": "200元以上",
        "count": 369,
        "percentage": 11.35
      }
    ],
    "frequency_analysis": {
      "daily_visitors": 158,
      "weekly_visitors": 892,
      "monthly_visitors": 1204,
      "one_time_visitors": 1000,
      "loyalty_rate": 69.26
    },
    "insights": [
      {
        "type": "segment_insight",
        "message": "高消费用户虽然仅占3.84%，但贡献了63.39%的营收"
      },
      {
        "type": "frequency_insight", 
        "message": "客户忠诚度为69.26%，回头客比例较高"
      }
    ]
  }
}
```

### 7. 获取财务分析

**接口地址**: `GET /admin/statistics/financial-analysis`

**功能描述**: 获取财务相关的统计分析数据

**请求参数**:
```json
{
  "timeRange": "month",         // 时间范围，可选：week, month, quarter, year
  "startDate": "2024-12-01",    // 开始日期，可选
  "endDate": "2024-12-19",      // 结束日期，可选
  "restaurant_id": 1,           // 餐厅ID筛选，可选
  "include_cost": true,         // 是否包含成本分析，可选，默认true
  "currency": "CNY"             // 货币单位，可选，默认CNY
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "获取成功",
  "data": {
    "period": "2024-12-01 至 2024-12-19",
    "revenue_summary": {
      "gross_revenue": 45680.50,
      "net_revenue": 44236.89,
      "discount_amount": 1443.61,
      "refund_amount": 892.35,
      "discount_rate": 3.16,
      "refund_rate": 1.95
    },
    "cost_analysis": {
      "total_cost": 18950.30,
      "material_cost": 15680.25,
      "labor_cost": 2450.00,
      "overhead_cost": 820.05,
      "cost_ratio": 41.49,
      "gross_profit": 26730.20,
      "gross_profit_margin": 58.51
    },
    "payment_methods": [
      {
        "method": "微信支付",
        "amount": 25890.30,
        "percentage": 56.68,
        "transaction_count": 892
      },
      {
        "method": "支付宝",
        "amount": 15620.80,
        "percentage": 34.19,
        "transaction_count": 546
      },
      {
        "method": "余额支付",
        "amount": 3458.95,
        "percentage": 7.57,
        "transaction_count": 198
      },
      {
        "method": "银行卡",
        "amount": 710.45,
        "percentage": 1.56,
        "transaction_count": 28
      }
    ],
    "daily_breakdown": [
      {
        "date": "2024-12-01",
        "revenue": 2456.80,
        "cost": 1025.35,
        "profit": 1431.45,
        "profit_margin": 58.26
      }
    ],
    "financial_kpis": {
      "arpu": 14.04,              // 平均用户收入
      "aov": 29.13,               // 平均订单价值
      "customer_lifetime_value": 156.80,
      "cost_per_order": 12.09,
      "revenue_per_day": 2404.24,
      "break_even_point": 1850.30
    }
  }
}
```

### 8. 获取比较分析

**接口地址**: `GET /admin/statistics/comparison`

**功能描述**: 获取不同时期、餐厅、窗口的对比分析数据

**请求参数**:
```json
{
  "comparison_type": "period",  // 对比类型，必填：period, restaurant, window
  "base_period": {              // 基准期，comparison_type为period时必填
    "start_date": "2024-12-01",
    "end_date": "2024-12-19"
  },
  "compare_period": {           // 对比期，comparison_type为period时必填
    "start_date": "2024-11-01",
    "end_date": "2024-11-19"
  },
  "restaurant_ids": [1, 2],     // 餐厅ID数组，comparison_type为restaurant时必填
  "window_ids": [1, 2, 3],      // 窗口ID数组，comparison_type为window时必填
  "metrics": ["revenue", "orders", "customers"] // 对比指标，可选
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "获取成功",
  "data": {
    "comparison_type": "period",
    "base_info": {
      "period": "2024-12-01 至 2024-12-19",
      "description": "本期"
    },
    "compare_info": {
      "period": "2024-11-01 至 2024-11-19", 
      "description": "上期"
    },
    "metrics_comparison": [
      {
        "metric": "revenue",
        "name": "营业额",
        "base_value": 45680.50,
        "compare_value": 38950.30,
        "difference": 6730.20,
        "growth_rate": 17.28,
        "trend": "up"
      },
      {
        "metric": "orders",
        "name": "订单数",
        "base_value": 1568,
        "compare_value": 1398,
        "difference": 170,
        "growth_rate": 12.16,
        "trend": "up"
      },
      {
        "metric": "customers",
        "name": "客流量",
        "base_value": 3254,
        "compare_value": 2856,
        "difference": 398,
        "growth_rate": 13.93,
        "trend": "up"
      }
    ],
    "detailed_analysis": {
      "best_performing": {
        "metric": "revenue",
        "growth_rate": 17.28,
        "description": "营业额增长最显著"
      },
      "needs_attention": [],
      "overall_trend": "positive",
      "summary": "本期各项指标均呈现良好增长态势"
    },
    "charts_data": {
      "daily_comparison": [
        {
          "date": "2024-12-01",
          "base_revenue": 2456.80,
          "compare_revenue": 2156.50
        }
      ]
    }
  }
}
```

### 9. 获取预测分析

**接口地址**: `GET /admin/statistics/prediction`

**功能描述**: 获取基于历史数据的预测分析

**请求参数**:
```json
{
  "prediction_type": "revenue", // 预测类型，必填：revenue, orders, customers
  "prediction_period": 7,       // 预测天数，必填，1-30
  "based_on_days": 30,          // 基于历史天数，可选，默认30
  "restaurant_id": 1,           // 餐厅ID筛选，可选
  "confidence_level": 0.95      // 置信度，可选，默认0.95
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "获取成功",
  "data": {
    "prediction_type": "revenue",
    "prediction_period": 7,
    "base_period": "2024-11-20 至 2024-12-19",
    "prediction_start": "2024-12-20",
    "prediction_end": "2024-12-26",
    "confidence_level": 95,
    "predictions": [
      {
        "date": "2024-12-20",
        "predicted_value": 2850.30,
        "confidence_interval": {
          "lower": 2565.27,
          "upper": 3135.33
        },
        "confidence": 0.95
      },
      {
        "date": "2024-12-21",
        "predicted_value": 3200.50,
        "confidence_interval": {
          "lower": 2880.45,
          "upper": 3520.55
        },
        "confidence": 0.95
      }
    ],
    "summary": {
      "total_predicted": 21850.60,
      "daily_average": 3121.51,
      "growth_trend": "stable",
      "accuracy_note": "基于过去30天数据预测，准确率约85%"
    },
    "factors": [
      {
        "factor": "historical_average",
        "weight": 0.4,
        "description": "历史平均值"
      },
      {
        "factor": "seasonal_pattern",
        "weight": 0.3,
        "description": "季节性规律"
      },
      {
        "factor": "weekly_pattern",
        "weight": 0.3,
        "description": "周期性规律"
      }
    ]
  }
}
```

### 10. 导出统计报表

**接口地址**: `GET /admin/statistics/export`

**功能描述**: 导出统计分析报表

**请求参数**:
```json
{
  "report_type": "comprehensive", // 报表类型，必填：overview, trends, financial, comprehensive
  "format": "excel",            // 导出格式，可选：excel, pdf, csv，默认excel
  "timeRange": "month",         // 时间范围，可选：week, month, quarter, year
  "startDate": "2024-12-01",    // 开始日期，可选
  "endDate": "2024-12-19",      // 结束日期，可选
  "restaurant_id": 1,           // 餐厅ID筛选，可选
  "include_charts": true,       // 是否包含图表，可选，默认true
  "language": "zh-CN"           // 语言，可选，默认zh-CN
}
```

**响应示例**: 文件下载

## 错误码说明

| 错误码 | 描述 | 解决方案 |
|--------|------|----------|
| 7001 | 时间范围参数无效 | 检查时间范围格式和有效性 |
| 7002 | 开始日期晚于结束日期 | 确保日期范围正确 |
| 7003 | 日期范围超出限制 | 缩小查询日期范围 |
| 7004 | 餐厅不存在 | 检查餐厅ID是否正确 |
| 7005 | 窗口不存在 | 检查窗口ID是否正确 |
| 7006 | 指标类型不支持 | 使用支持的指标类型 |
| 7007 | 数据量过大 | 缩小查询范围或使用分页 |
| 7008 | 报表生成失败 | 检查报表参数和系统状态 |
| 7009 | 预测参数无效 | 检查预测类型和周期参数 |
| 7010 | 权限不足 | 检查统计查看权限 |

## 业务逻辑说明

### 统计时间范围
- `today`: 今日数据
- `week`: 最近7天数据
- `month`: 最近30天数据
- `quarter`: 最近90天数据
- `year`: 最近365天数据

### 同比环比计算
- 同比：与去年同期比较
- 环比：与上个周期比较
- 增长率 = (当期值 - 对比期值) / 对比期值 × 100%

### 数据聚合规则
- 小时级：按小时聚合数据
- 日级：按天聚合数据
- 周级：按自然周聚合数据
- 月级：按自然月聚合数据

### 预测算法
- 基于历史数据的移动平均
- 考虑季节性和周期性因素
- 提供置信区间和准确度评估

## 测试用例

```bash
# 获取统计概览
curl -X GET "http://localhost:8080/admin/statistics/overview?timeRange=week" \
  -H "Authorization: Bearer {token}"

# 获取营业趋势
curl -X GET "http://localhost:8080/admin/statistics/trends?timeRange=month&groupBy=day&metrics[]=revenue&metrics[]=orders" \
  -H "Authorization: Bearer {token}"

# 获取菜品销量排行
curl -X GET "http://localhost:8080/admin/statistics/dish-ranking?timeRange=week&rankBy=revenue&limit=10" \
  -H "Authorization: Bearer {token}"

# 导出统计报表
curl -X GET "http://localhost:8080/admin/statistics/export?report_type=comprehensive&format=excel&timeRange=month" \
  -H "Authorization: Bearer {token}"
```

## 更新日志

- v1.0.0 (2024-12-19): 初始版本
- 计划添加机器学习预测模型
- 计划添加异常检测功能
- 计划添加自定义报表配置 