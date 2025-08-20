# 客流监控API开发文档

## 概述

客流监控模块提供食堂客流的实时监控和历史分析功能，包括实时客流统计、高峰时段分析、热力图展示、预警设置等，帮助管理人员优化资源配置和服务质量。

## API基础信息

- **模块名称**: 客流监控 (Traffic Monitoring)
- **基础路径**: `/admin/traffic`
- **认证方式**: Bearer Token
- **数据格式**: JSON

## API列表

### 1. 获取实时客流

**接口地址**: `GET /admin/traffic/realtime`

**功能描述**: 获取当前实时客流数据

**请求参数**:
```json
{
  "restaurant_id": 1,           // 餐厅ID筛选，可选
  "window_id": 1,               // 窗口ID筛选，可选
  "include_history": true       // 是否包含最近历史数据，可选，默认false
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "获取成功",
  "data": {
    "timestamp": "2024-12-19 12:30:00",
    "overall": {
      "current_count": 245,
      "queue_count": 89,
      "serving_count": 156,
      "avg_wait_time": 8.5,
      "peak_capacity": 300,
      "utilization_rate": 81.67,
      "status": "busy"
    },
    "restaurants": [
      {
        "id": 1,
        "name": "中央食堂一楼",
        "current_count": 156,
        "queue_count": 56,
        "serving_count": 100,
        "capacity": 200,
        "utilization_rate": 78.0,
        "avg_wait_time": 6.5,
        "status": "normal",
        "windows": [
          {
            "id": 1,
            "name": "川菜窗口",
            "current_count": 25,
            "queue_count": 12,
            "serving_count": 13,
            "capacity": 30,
            "utilization_rate": 83.33,
            "avg_wait_time": 8.0,
            "status": "busy",
            "estimated_wait": 12
          }
        ]
      }
    ],
    "recent_trend": [
      {
        "time": "12:25:00",
        "count": 238
      },
      {
        "time": "12:30:00", 
        "count": 245
      }
    ],
    "predictions": {
      "next_30min": 280,
      "peak_time": "12:45:00",
      "trend": "increasing"
    }
  }
}
```

### 2. 获取历史客流

**接口地址**: `GET /admin/traffic/history`

**功能描述**: 获取历史客流统计数据

**请求参数**:
```json
{
  "date": "2024-12-19",         // 查询日期，可选，默认今天
  "startDate": "2024-12-13",    // 开始日期，可选
  "endDate": "2024-12-19",      // 结束日期，可选
  "timeRange": "today",         // 时间范围，可选：today, week, month
  "groupBy": "hour",            // 分组方式，可选：hour, day, week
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
    "period": "2024-12-19",
    "group_by": "hour",
    "total_visitors": 3254,
    "peak_count": 425,
    "peak_time": "12:00:00",
    "avg_hourly_visitors": 135.58,
    "hourly_data": [
      {
        "time": "07:00",
        "hour": 7,
        "visitors": 145,
        "queue_peak": 25,
        "avg_wait_time": 3.5,
        "satisfaction_score": 4.2,
        "throughput": 12.5
      },
      {
        "time": "08:00",
        "hour": 8,
        "visitors": 198,
        "queue_peak": 35,
        "avg_wait_time": 4.2,
        "satisfaction_score": 4.1,
        "throughput": 15.2
      },
      {
        "time": "12:00",
        "hour": 12,
        "visitors": 425,
        "queue_peak": 89,
        "avg_wait_time": 12.8,
        "satisfaction_score": 3.8,
        "throughput": 28.5
      }
    ],
    "meal_periods": [
      {
        "name": "早餐",
        "period": "07:00-09:00",
        "total_visitors": 543,
        "peak_count": 198,
        "avg_wait_time": 4.5,
        "percentage": 16.69
      },
      {
        "name": "午餐",
        "period": "11:00-14:00",
        "total_visitors": 1689,
        "peak_count": 425,
        "avg_wait_time": 9.8,
        "percentage": 51.91
      },
      {
        "name": "晚餐", 
        "period": "17:00-20:00",
        "total_visitors": 1022,
        "peak_count": 298,
        "avg_wait_time": 7.2,
        "percentage": 31.40
      }
    ],
    "statistics": {
      "total_time": 16,
      "service_hours": 14,
      "peak_hours": 3,
      "quiet_hours": 5,
      "efficiency_score": 78.5
    }
  }
}
```

### 3. 获取客流热力图

**接口地址**: `GET /admin/traffic/heatmap`

**功能描述**: 获取客流分布热力图数据

**请求参数**:
```json
{
  "date": "2024-12-19",         // 查询日期，可选，默认今天
  "type": "hourly",             // 热力图类型，可选：hourly, weekly, area
  "restaurant_id": 1,           // 餐厅ID筛选，可选
  "metric": "visitors"          // 指标类型，可选：visitors, wait_time, satisfaction
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "获取成功",
  "data": {
    "type": "hourly",
    "date": "2024-12-19",
    "metric": "visitors",
    "max_value": 425,
    "min_value": 12,
    "avg_value": 135.58,
    "heatmap_data": [
      {
        "hour": 7,
        "value": 145,
        "level": "medium",
        "color": "#ffeb3b",
        "percentage": 34.12
      },
      {
        "hour": 8,
        "value": 198,
        "level": "medium",
        "color": "#ff9800",
        "percentage": 46.59
      },
      {
        "hour": 12,
        "value": 425,
        "level": "high",
        "color": "#f44336",
        "percentage": 100.0
      },
      {
        "hour": 15,
        "value": 23,
        "level": "low",
        "color": "#4caf50",
        "percentage": 5.41
      }
    ],
    "area_distribution": [
      {
        "area": "入口区域",
        "avg_density": 78.5,
        "peak_density": 156.2,
        "coordinates": [
          {"x": 10, "y": 10, "value": 45},
          {"x": 15, "y": 12, "value": 67}
        ]
      },
      {
        "area": "取餐区",
        "avg_density": 125.8,
        "peak_density": 298.6,
        "coordinates": [
          {"x": 25, "y": 15, "value": 89},
          {"x": 30, "y": 18, "value": 124}
        ]
      }
    ],
    "insights": [
      {
        "type": "peak_analysis",
        "message": "12:00-13:00是最繁忙时段，客流量达到425人"
      },
      {
        "type": "bottleneck",
        "message": "取餐区域在高峰期出现拥堵，建议优化流线"
      },
      {
        "type": "efficiency",
        "message": "15:00-16:00为低峰期，可安排设备维护"
      }
    ]
  }
}
```

### 4. 获取排队分析

**接口地址**: `GET /admin/traffic/queue-analysis`

**功能描述**: 获取排队情况分析数据

**请求参数**:
```json
{
  "date": "2024-12-19",         // 查询日期，可选，默认今天
  "startDate": "2024-12-13",    // 开始日期，可选
  "endDate": "2024-12-19",      // 结束日期，可选
  "restaurant_id": 1,           // 餐厅ID筛选，可选
  "window_id": 1,               // 窗口ID筛选，可选
  "analysis_type": "wait_time"  // 分析类型，可选：wait_time, queue_length, efficiency
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "获取成功",
  "data": {
    "period": "2024-12-19",
    "analysis_type": "wait_time",
    "overall_metrics": {
      "avg_wait_time": 8.5,
      "max_wait_time": 25.8,
      "min_wait_time": 1.2,
      "total_queue_time": 2856.5,
      "avg_queue_length": 15.8,
      "max_queue_length": 45,
      "service_efficiency": 78.5
    },
    "window_analysis": [
      {
        "window_id": 1,
        "window_name": "川菜窗口",
        "avg_wait_time": 12.5,
        "max_wait_time": 28.5,
        "avg_queue_length": 18.5,
        "max_queue_length": 45,
        "service_rate": 4.2,
        "efficiency_score": 75.8,
        "peak_periods": [
          {
            "start_time": "12:00:00",
            "end_time": "12:45:00",
            "avg_wait_time": 18.5,
            "max_queue_length": 35
          }
        ]
      }
    ],
    "time_distribution": [
      {
        "wait_time_range": "0-5分钟",
        "count": 1256,
        "percentage": 45.2,
        "satisfaction_rate": 4.8
      },
      {
        "wait_time_range": "5-10分钟",
        "count": 896,
        "percentage": 32.3,
        "satisfaction_rate": 4.2
      },
      {
        "wait_time_range": "10-15分钟",
        "count": 425,
        "percentage": 15.3,
        "satisfaction_rate": 3.6
      },
      {
        "wait_time_range": "15分钟以上",
        "count": 198,
        "percentage": 7.2,
        "satisfaction_rate": 2.8
      }
    ],
    "bottleneck_analysis": [
      {
        "location": "川菜窗口",
        "issue": "服务速度慢",
        "impact_score": 8.5,
        "suggested_actions": [
          "增加服务人员",
          "优化菜品准备流程",
          "设置快速通道"
        ]
      }
    ],
    "recommendations": [
      {
        "priority": "high",
        "action": "在11:30-12:30增加川菜窗口服务人员",
        "expected_improvement": "等待时间减少30%"
      },
      {
        "priority": "medium",
        "action": "设置预约取餐系统",
        "expected_improvement": "高峰期排队人数减少20%"
      }
    ]
  }
}
```

### 5. 获取客流预警设置

**接口地址**: `GET /admin/traffic/alert-settings`

**功能描述**: 获取客流预警相关配置

**响应示例**:
```json
{
  "code": 200,
  "message": "获取成功",
  "data": {
    "global_settings": {
      "enable_alerts": true,
      "check_frequency": 300,
      "alert_methods": ["email", "sms", "system"],
      "alert_recipients": [
        {
          "type": "email",
          "address": "manager@example.com"
        },
        {
          "type": "sms",
          "phone": "13800138001"
        }
      ]
    },
    "threshold_settings": {
      "capacity_warning": 80,
      "capacity_critical": 95,
      "wait_time_warning": 10,
      "wait_time_critical": 15,
      "queue_length_warning": 20,
      "queue_length_critical": 30
    },
    "alert_rules": [
      {
        "id": 1,
        "name": "容量预警",
        "condition": "capacity_rate > 80%",
        "message_template": "餐厅 {restaurant_name} 容量使用率达到 {capacity_rate}%",
        "enabled": true,
        "priority": "medium"
      },
      {
        "id": 2,
        "name": "等待时间预警",
        "condition": "avg_wait_time > 10 minutes",
        "message_template": "窗口 {window_name} 平均等待时间达到 {wait_time} 分钟",
        "enabled": true,
        "priority": "high"
      }
    ],
    "auto_actions": {
      "enable_auto_notice": true,
      "enable_staff_notification": true,
      "enable_customer_notification": false
    }
  }
}
```

### 6. 更新客流预警设置

**接口地址**: `PUT /admin/traffic/alert-settings`

**功能描述**: 更新客流预警配置

**请求参数**:
```json
{
  "global_settings": {
    "enable_alerts": true,       // 启用预警，必填，布尔值
    "check_frequency": 300,      // 检查频率(秒)，可选，整数
    "alert_methods": ["email", "sms"], // 预警方式，可选，数组
    "alert_recipients": [        // 预警接收人，可选，数组
      {
        "type": "email",
        "address": "manager@example.com"
      }
    ]
  },
  "threshold_settings": {
    "capacity_warning": 80,      // 容量预警阈值(%)，可选
    "capacity_critical": 95,     // 容量严重预警阈值(%)，可选
    "wait_time_warning": 10,     // 等待时间预警阈值(分钟)，可选
    "wait_time_critical": 15,    // 等待时间严重预警阈值(分钟)，可选
    "queue_length_warning": 20,  // 排队长度预警阈值，可选
    "queue_length_critical": 30  // 排队长度严重预警阈值，可选
  }
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "设置更新成功",
  "data": {
    "updated_at": "2024-12-19 12:35:00"
  }
}
```

### 7. 获取客流趋势预测

**接口地址**: `GET /admin/traffic/prediction`

**功能描述**: 获取客流趋势预测数据

**请求参数**:
```json
{
  "prediction_type": "hourly",  // 预测类型，可选：hourly, daily, weekly
  "prediction_hours": 6,        // 预测小时数，可选，1-24
  "restaurant_id": 1,           // 餐厅ID筛选，可选
  "based_on_days": 7,           // 基于历史天数，可选，默认7
  "include_weather": true,      // 是否考虑天气因素，可选，默认false
  "include_events": true        // 是否考虑特殊活动，可选，默认false
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "获取成功",
  "data": {
    "prediction_type": "hourly",
    "prediction_hours": 6,
    "base_time": "2024-12-19 12:35:00",
    "predictions": [
      {
        "time": "13:00:00",
        "predicted_visitors": 380,
        "confidence": 0.87,
        "queue_estimate": 25,
        "wait_time_estimate": 8.5,
        "confidence_interval": {
          "lower": 342,
          "upper": 418
        }
      },
      {
        "time": "14:00:00",
        "predicted_visitors": 298,
        "confidence": 0.85,
        "queue_estimate": 15,
        "wait_time_estimate": 5.2,
        "confidence_interval": {
          "lower": 268,
          "upper": 328
        }
      }
    ],
    "peak_prediction": {
      "time": "13:00:00",
      "visitors": 380,
      "description": "预计下午1点将迎来高峰"
    },
    "trend_analysis": {
      "overall_trend": "decreasing",
      "peak_duration": 45,
      "expected_total": 1856,
      "vs_yesterday": -12.5
    },
    "factors": [
      {
        "factor": "historical_pattern",
        "weight": 0.6,
        "description": "历史客流规律"
      },
      {
        "factor": "weather_condition",
        "weight": 0.2,
        "description": "天气情况：晴天"
      },
      {
        "factor": "special_events",
        "weight": 0.2,
        "description": "无特殊活动"
      }
    ],
    "recommendations": [
      {
        "time": "12:50:00",
        "action": "提前准备川菜窗口，预计高峰即将到来",
        "priority": "high"
      },
      {
        "time": "14:30:00",
        "action": "可安排部分员工休息，预计客流减少",
        "priority": "medium"
      }
    ]
  }
}
```

### 8. 获取客流统计报表

**接口地址**: `GET /admin/traffic/report`

**功能描述**: 获取客流统计分析报表

**请求参数**:
```json
{
  "report_type": "summary",     // 报表类型，可选：summary, detailed, comparison
  "timeRange": "week",          // 时间范围，可选：day, week, month, quarter
  "startDate": "2024-12-13",    // 开始日期，可选
  "endDate": "2024-12-19",      // 结束日期，可选
  "restaurant_id": 1,           // 餐厅ID筛选，可选
  "include_predictions": true,  // 是否包含预测数据，可选，默认false
  "format": "json"              // 数据格式，可选：json, excel, pdf
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "获取成功",
  "data": {
    "report_type": "summary",
    "period": "2024-12-13 至 2024-12-19",
    "generated_at": "2024-12-19 12:40:00",
    "summary": {
      "total_visitors": 18526,
      "daily_average": 2646.57,
      "peak_day": {
        "date": "2024-12-18",
        "visitors": 3254,
        "peak_hour": 12
      },
      "quietest_day": {
        "date": "2024-12-15",
        "visitors": 1956,
        "reason": "周日客流较少"
      }
    },
    "performance_metrics": {
      "avg_wait_time": 7.8,
      "max_wait_time": 25.6,
      "service_efficiency": 82.3,
      "customer_satisfaction": 4.2,
      "capacity_utilization": 76.8
    },
    "trend_analysis": {
      "vs_last_week": {
        "visitors_change": 8.5,
        "wait_time_change": -12.3,
        "efficiency_change": 5.2
      },
      "weekly_pattern": [
        {"day": "周一", "avg_visitors": 2856, "trend": "normal"},
        {"day": "周二", "avg_visitors": 2954, "trend": "up"},
        {"day": "周三", "avg_visitors": 2742, "trend": "normal"}
      ]
    },
    "restaurant_breakdown": [
      {
        "restaurant_id": 1,
        "restaurant_name": "中央食堂一楼",
        "visitors": 11250,
        "percentage": 60.74,
        "avg_wait_time": 6.5,
        "efficiency_score": 85.2
      }
    ],
    "peak_hours_analysis": {
      "breakfast": {
        "period": "07:00-09:00",
        "avg_visitors": 456,
        "peak_hour": 8,
        "efficiency": 78.5
      },
      "lunch": {
        "period": "11:00-14:00", 
        "avg_visitors": 1254,
        "peak_hour": 12,
        "efficiency": 68.9
      },
      "dinner": {
        "period": "17:00-20:00",
        "avg_visitors": 936,
        "peak_hour": 18,
        "efficiency": 82.1
      }
    },
    "recommendations": [
      {
        "category": "人员配置",
        "items": [
          "建议在11:30-12:30增加川菜窗口人员",
          "周二客流较高，建议提前安排充足人手"
        ]
      },
      {
        "category": "流程优化",
        "items": [
          "午餐高峰期可实施分时段就餐",
          "优化取餐流线，减少拥堵"
        ]
      }
    ]
  }
}
```

### 9. 导出客流数据

**接口地址**: `GET /admin/traffic/export`

**功能描述**: 导出客流监控数据

**请求参数**:
```json
{
  "export_type": "complete",    // 导出类型，可选：realtime, history, complete
  "format": "excel",            // 导出格式，可选：excel, csv, pdf
  "timeRange": "week",          // 时间范围，可选：day, week, month
  "startDate": "2024-12-13",    // 开始日期，可选
  "endDate": "2024-12-19",      // 结束日期，可选
  "restaurant_id": 1,           // 餐厅ID筛选，可选
  "include_heatmap": true,      // 是否包含热力图，可选，默认false
  "include_analysis": true      // 是否包含分析报告，可选，默认true
}
```

**响应示例**: 文件下载

## 数据模型

### 客流记录表 (traffic_records)

| 字段名 | 类型 | 长度 | 是否必填 | 默认值 | 描述 |
|--------|------|------|----------|--------|------|
| id | int | 11 | 是 | AUTO_INCREMENT | 主键ID |
| restaurant_id | int | 11 | 是 | - | 餐厅ID |
| window_id | int | 11 | 否 | NULL | 窗口ID |
| record_time | datetime | - | 是 | - | 记录时间 |
| visitor_count | int | 11 | 是 | 0 | 客流人数 |
| queue_count | int | 11 | 是 | 0 | 排队人数 |
| serving_count | int | 11 | 是 | 0 | 服务中人数 |
| avg_wait_time | decimal | 5,2 | 否 | NULL | 平均等待时间(分钟) |
| max_wait_time | decimal | 5,2 | 否 | NULL | 最大等待时间(分钟) |
| service_rate | decimal | 5,2 | 否 | NULL | 服务速率(人/分钟) |
| capacity_utilization | decimal | 5,2 | 否 | NULL | 容量利用率(%) |
| satisfaction_score | decimal | 3,2 | 否 | NULL | 满意度评分 |
| weather_condition | varchar | 50 | 否 | NULL | 天气情况 |
| special_event | varchar | 100 | 否 | NULL | 特殊活动 |
| created_at | datetime | - | 是 | CURRENT_TIMESTAMP | 创建时间 |

### 客流预警表 (traffic_alerts)

| 字段名 | 类型 | 长度 | 是否必填 | 默认值 | 描述 |
|--------|------|------|----------|--------|------|
| id | int | 11 | 是 | AUTO_INCREMENT | 主键ID |
| restaurant_id | int | 11 | 是 | - | 餐厅ID |
| window_id | int | 11 | 否 | NULL | 窗口ID |
| alert_type | varchar | 50 | 是 | - | 预警类型 |
| alert_level | varchar | 20 | 是 | - | 预警级别 |
| trigger_value | decimal | 10,2 | 是 | - | 触发值 |
| threshold_value | decimal | 10,2 | 是 | - | 阈值 |
| message | text | - | 是 | - | 预警消息 |
| status | varchar | 20 | 是 | 'active' | 状态 |
| handled_at | datetime | - | 否 | NULL | 处理时间 |
| handler_id | int | 11 | 否 | NULL | 处理人ID |
| created_at | datetime | - | 是 | CURRENT_TIMESTAMP | 创建时间 |

## 错误码说明

| 错误码 | 描述 | 解决方案 |
|--------|------|----------|
| 8001 | 餐厅不存在 | 检查餐厅ID是否正确 |
| 8002 | 窗口不存在 | 检查窗口ID是否正确 |
| 8003 | 时间范围参数无效 | 检查时间范围格式和有效性 |
| 8004 | 预测参数无效 | 检查预测类型和参数 |
| 8005 | 热力图数据获取失败 | 检查数据源和参数 |
| 8006 | 预警设置更新失败 | 检查预警配置参数 |
| 8007 | 实时数据获取失败 | 检查监控设备连接状态 |
| 8008 | 导出数据失败 | 检查导出参数和权限 |
| 8009 | 数据量过大 | 缩小查询时间范围 |
| 8010 | 权限不足 | 检查客流监控查看权限 |

## 业务逻辑说明

### 客流状态定义
- `normal`: 正常状态，容量利用率 < 60%
- `busy`: 繁忙状态，60% <= 容量利用率 < 80%
- `crowded`: 拥挤状态，80% <= 容量利用率 < 95%
- `overflow`: 超载状态，容量利用率 >= 95%

### 预警级别
- `info`: 信息提醒
- `warning`: 警告级别
- `critical`: 严重级别
- `emergency`: 紧急级别

### 数据采集规则
- 实时数据每5分钟更新一次
- 历史数据按小时聚合存储
- 热力图数据按区域坐标记录
- 预测数据基于历史规律和外部因素

### 容量计算
- 容量利用率 = 当前人数 / 最大容量 × 100%
- 等待时间 = 排队人数 / 服务速率
- 服务效率 = 实际服务人数 / 理论最大服务人数 × 100%

## 测试用例

```bash
# 获取实时客流
curl -X GET "http://localhost:8080/admin/traffic/realtime?restaurant_id=1" \
  -H "Authorization: Bearer {token}"

# 获取历史客流
curl -X GET "http://localhost:8080/admin/traffic/history?date=2024-12-19&groupBy=hour" \
  -H "Authorization: Bearer {token}"

# 获取客流热力图
curl -X GET "http://localhost:8080/admin/traffic/heatmap?date=2024-12-19&type=hourly" \
  -H "Authorization: Bearer {token}"

# 获取客流预测
curl -X GET "http://localhost:8080/admin/traffic/prediction?prediction_type=hourly&prediction_hours=6" \
  -H "Authorization: Bearer {token}"
```

## 更新日志

- v1.0.0 (2024-12-19): 初始版本
- 计划添加AI智能预测算法
- 计划添加视频监控集成
- 计划添加移动设备客流统计 