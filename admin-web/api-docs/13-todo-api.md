# 待办事项管理API开发文档

## 概述

待办事项管理模块提供任务管理功能，包括待办事项的创建、编辑、完成、删除等操作，支持优先级设置、截止日期管理、批量操作、筛选统计等功能，帮助管理员高效处理日常工作任务。

## API基础信息

- **模块名称**: 待办事项管理 (Todo Management)
- **基础路径**: `/admin/todos`
- **认证方式**: Bearer Token
- **数据格式**: JSON

## API列表

### 1. 获取待办事项列表

**接口地址**: `GET /admin/todos`

**功能描述**: 获取待办事项列表，支持分页、筛选和搜索

**请求参数**:
```json
{
  "page": 1,                    // 页码，可选，默认1
  "limit": 20,                  // 每页数量，可选，默认20
  "status": "pending",          // 状态筛选，可选：pending, completed, overdue
  "priority": "high",           // 优先级筛选，可选：low, normal, high, urgent
  "category": "system",         // 分类筛选，可选：system, order, inventory, maintenance
  "assignee_id": 1,             // 负责人ID筛选，可选
  "date_start": "2024-12-01",   // 开始日期，可选
  "date_end": "2024-12-31",     // 结束日期，可选
  "keyword": "库存",            // 搜索关键词(标题内容)，可选
  "sort": "created_at",         // 排序字段，可选：created_at, deadline, priority, updated_at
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
        "title": "检查库存预警商品",
        "content": "土豆、白菜等商品库存不足，需要及时补货",
        "category": "inventory",
        "category_name": "库存管理",
        "priority": "high",
        "priority_name": "高优先级",
        "status": "pending",
        "status_name": "待处理",
        "assignee_id": 1,
        "assignee_name": "张三",
        "creator_id": 2,
        "creator_name": "李四",
        "deadline": "2024-12-20 18:00:00",
        "is_overdue": false,
        "remaining_hours": 22.5,
        "tags": ["紧急", "库存"],
        "progress": 30,
        "created_at": "2024-12-19 10:30:00",
        "updated_at": "2024-12-19 15:45:00"
      },
      {
        "id": 2,
        "title": "处理客户投诉",
        "content": "窗口2有客户反映菜品质量问题，需要跟进处理",
        "category": "order",
        "category_name": "订单管理",
        "priority": "urgent",
        "priority_name": "紧急",
        "status": "completed",
        "status_name": "已完成",
        "assignee_id": 3,
        "assignee_name": "王五",
        "creator_id": 1,
        "creator_name": "管理员",
        "deadline": "2024-12-19 16:00:00",
        "is_overdue": false,
        "completed_at": "2024-12-19 15:30:00",
        "tags": ["投诉", "质量"],
        "progress": 100,
        "created_at": "2024-12-19 14:00:00",
        "updated_at": "2024-12-19 15:30:00"
      }
    ],
    "total": 45,
    "page": 1,
    "limit": 20,
    "pages": 3,
    "statistics": {
      "total_todos": 45,
      "pending_count": 25,
      "completed_count": 18,
      "overdue_count": 2,
      "urgent_count": 5,
      "completion_rate": 40.0
    }
  }
}
```

### 2. 获取待办事项详情

**接口地址**: `GET /admin/todos/{id}`

**功能描述**: 获取指定待办事项的详细信息

**路径参数**:
- `id`: 待办事项ID，必填，整数

**响应示例**:
```json
{
  "code": 200,
  "message": "获取成功",
  "data": {
    "id": 1,
    "title": "检查库存预警商品",
    "content": "土豆、白菜、胡萝卜等商品库存不足，需要及时补货。请联系供应商确认到货时间，并更新库存记录。",
    "category": "inventory",
    "priority": "high",
    "status": "pending",
    "assignee_id": 1,
    "assignee_name": "张三",
    "assignee_avatar": "https://example.com/avatar1.jpg",
    "creator_id": 2,
    "creator_name": "李四",
    "creator_avatar": "https://example.com/avatar2.jpg",
    "deadline": "2024-12-20 18:00:00",
    "is_overdue": false,
    "remaining_hours": 22.5,
    "tags": ["紧急", "库存", "补货"],
    "progress": 30,
    "attachments": [
      {
        "id": 1,
        "name": "库存报告.xlsx",
        "url": "https://example.com/files/inventory-report.xlsx",
        "size": 1024000,
        "uploaded_at": "2024-12-19 10:35:00"
      }
    ],
    "related_items": [
      {
        "type": "inventory",
        "id": 15,
        "title": "土豆库存记录",
        "url": "/admin/inventory/15"
      }
    ],
    "comments": [
      {
        "id": 1,
        "content": "已联系供应商，预计明天上午到货",
        "user_id": 1,
        "user_name": "张三",
        "created_at": "2024-12-19 15:45:00"
      }
    ],
    "logs": [
      {
        "action": "created",
        "description": "李四创建了此待办事项",
        "user_name": "李四",
        "created_at": "2024-12-19 10:30:00"
      },
      {
        "action": "assigned",
        "description": "分配给张三处理",
        "user_name": "李四",
        "created_at": "2024-12-19 10:32:00"
      }
    ],
    "created_at": "2024-12-19 10:30:00",
    "updated_at": "2024-12-19 15:45:00"
  }
}
```

### 3. 创建待办事项

**接口地址**: `POST /admin/todos`

**功能描述**: 创建新的待办事项

**请求参数**:
```json
{
  "title": "处理设备维修",         // 标题，必填，字符串，1-100字符
  "content": "川菜窗口炒菜炉需要维修", // 内容，可选，字符串，最大2000字符
  "category": "maintenance",     // 分类，必填：system, order, inventory, maintenance, other
  "priority": "normal",          // 优先级，可选：low, normal, high, urgent，默认normal
  "assignee_id": 1,              // 负责人ID，可选，整数
  "deadline": "2024-12-25 17:00:00", // 截止时间，可选
  "tags": ["设备", "维修"],       // 标签，可选，字符串数组
  "attachments": [               // 附件，可选
    {
      "name": "设备照片.jpg",
      "url": "https://example.com/files/equipment.jpg"
    }
  ],
  "related_items": [             // 关联项，可选
    {
      "type": "window",
      "id": 1,
      "title": "川菜窗口"
    }
  ]
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "创建成功",
  "data": {
    "id": 3,
    "title": "处理设备维修",
    "category": "maintenance",
    "priority": "normal",
    "status": "pending",
    "assignee_id": 1,
    "deadline": "2024-12-25 17:00:00",
    "created_at": "2024-12-19 16:30:00"
  }
}
```

### 4. 更新待办事项

**接口地址**: `PUT /admin/todos/{id}`

**功能描述**: 更新指定待办事项的信息

**路径参数**:
- `id`: 待办事项ID，必填，整数

**请求参数**: (参数格式同创建待办事项，所有字段均为可选)

**响应示例**:
```json
{
  "code": 200,
  "message": "更新成功",
  "data": {
    "id": 1,
    "title": "检查库存预警商品（已更新）",
    "progress": 60,
    "updated_at": "2024-12-19 16:35:00"
  }
}
```

### 5. 完成待办事项

**接口地址**: `PUT /admin/todos/{id}/complete`

**功能描述**: 标记指定待办事项为已完成

**路径参数**:
- `id`: 待办事项ID，必填，整数

**请求参数**:
```json
{
  "comment": "库存补货已完成，更新了库存记录" // 完成备注，可选，字符串
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "任务已完成",
  "data": {
    "id": 1,
    "status": "completed",
    "progress": 100,
    "completed_at": "2024-12-19 16:40:00"
  }
}
```

### 6. 删除待办事项

**接口地址**: `DELETE /admin/todos/{id}`

**功能描述**: 删除指定待办事项

**路径参数**:
- `id`: 待办事项ID，必填，整数

**响应示例**:
```json
{
  "code": 200,
  "message": "删除成功",
  "data": null
}
```

### 7. 批量操作待办事项

**接口地址**: `POST /admin/todos/batch`

**功能描述**: 批量操作多个待办事项

**请求参数**:
```json
{
  "action": "complete",          // 操作类型，必填：complete, delete, assign, priority
  "todo_ids": [1, 2, 3],         // 待办事项ID列表，必填
  "params": {                    // 操作参数，可选
    "assignee_id": 2,            // 分配操作时的负责人ID
    "priority": "high",          // 优先级操作时的新优先级
    "comment": "批量处理完成"     // 操作备注
  }
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "批量操作完成",
  "data": {
    "action": "complete",
    "total_count": 3,
    "success_count": 3,
    "failed_count": 0,
    "results": [
      {
        "id": 1,
        "status": "completed",
        "message": "完成成功"
      },
      {
        "id": 2,
        "status": "completed",
        "message": "完成成功"
      },
      {
        "id": 3,
        "status": "completed",
        "message": "完成成功"
      }
    ]
  }
}
```

### 8. 获取待办事项统计

**接口地址**: `GET /admin/todos/statistics`

**功能描述**: 获取待办事项统计数据

**请求参数**:
```json
{
  "timeRange": "week",           // 时间范围，可选：today, week, month，默认week
  "assignee_id": 1,              // 负责人筛选，可选
  "category": "inventory"        // 分类筛选，可选
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "获取成功",
  "data": {
    "time_range": "本周",
    "summary": {
      "total_todos": 45,
      "pending_count": 25,
      "completed_count": 18,
      "overdue_count": 2,
      "completion_rate": 40.0,
      "avg_completion_time": 2.5
    },
    "priority_distribution": [
      {
        "priority": "urgent",
        "priority_name": "紧急",
        "count": 5,
        "completed": 3,
        "completion_rate": 60.0
      },
      {
        "priority": "high",
        "priority_name": "高",
        "count": 12,
        "completed": 8,
        "completion_rate": 66.7
      },
      {
        "priority": "normal",
        "priority_name": "普通",
        "count": 20,
        "completed": 6,
        "completion_rate": 30.0
      },
      {
        "priority": "low",
        "priority_name": "低",
        "count": 8,
        "completed": 1,
        "completion_rate": 12.5
      }
    ],
    "category_distribution": [
      {
        "category": "inventory",
        "category_name": "库存管理",
        "count": 15,
        "completed": 8
      },
      {
        "category": "order",
        "category_name": "订单管理",
        "count": 12,
        "completed": 6
      },
      {
        "category": "maintenance",
        "category_name": "设备维护",
        "count": 10,
        "completed": 3
      },
      {
        "category": "system",
        "category_name": "系统管理",
        "count": 8,
        "completed": 1
      }
    ],
    "assignee_performance": [
      {
        "assignee_id": 1,
        "assignee_name": "张三",
        "total_assigned": 15,
        "completed": 10,
        "completion_rate": 66.7,
        "avg_completion_time": 2.1
      },
      {
        "assignee_id": 2,
        "assignee_name": "李四",
        "total_assigned": 12,
        "completed": 5,
        "completion_rate": 41.7,
        "avg_completion_time": 3.2
      }
    ],
    "trends": [
      {
        "date": "2024-12-13",
        "created": 8,
        "completed": 5
      },
      {
        "date": "2024-12-14",
        "created": 6,
        "completed": 7
      },
      {
        "date": "2024-12-15",
        "created": 4,
        "completed": 3
      }
    ]
  }
}
```

### 9. 添加待办事项评论

**接口地址**: `POST /admin/todos/{id}/comments`

**功能描述**: 为待办事项添加评论

**路径参数**:
- `id`: 待办事项ID，必填，整数

**请求参数**:
```json
{
  "content": "已联系供应商，预计明天上午到货" // 评论内容，必填，字符串，最大500字符
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "评论添加成功",
  "data": {
    "id": 2,
    "content": "已联系供应商，预计明天上午到货",
    "user_id": 1,
    "user_name": "张三",
    "created_at": "2024-12-19 16:45:00"
  }
}
```

### 10. 更新待办事项进度

**接口地址**: `PUT /admin/todos/{id}/progress`

**功能描述**: 更新待办事项的完成进度

**路径参数**:
- `id`: 待办事项ID，必填，整数

**请求参数**:
```json
{
  "progress": 75,               // 进度百分比，必填，整数，0-100
  "comment": "大部分工作已完成" // 进度说明，可选，字符串
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "进度更新成功",
  "data": {
    "id": 1,
    "progress": 75,
    "updated_at": "2024-12-19 16:50:00"
  }
}
```

## 数据模型

### 待办事项表 (todos)

| 字段名 | 类型 | 长度 | 是否必填 | 默认值 | 描述 |
|--------|------|------|----------|--------|------|
| id | int | 11 | 是 | AUTO_INCREMENT | 主键ID |
| title | varchar | 100 | 是 | - | 待办事项标题 |
| content | text | - | 否 | NULL | 详细内容 |
| category | varchar | 20 | 是 | - | 分类：system, order, inventory, maintenance, other |
| priority | varchar | 20 | 是 | 'normal' | 优先级：low, normal, high, urgent |
| status | varchar | 20 | 是 | 'pending' | 状态：pending, completed, cancelled |
| assignee_id | int | 11 | 否 | NULL | 负责人ID |
| assignee_name | varchar | 50 | 否 | NULL | 负责人姓名 |
| creator_id | int | 11 | 是 | - | 创建人ID |
| creator_name | varchar | 50 | 是 | - | 创建人姓名 |
| deadline | datetime | - | 否 | NULL | 截止时间 |
| completed_at | datetime | - | 否 | NULL | 完成时间 |
| progress | int | 3 | 否 | 0 | 完成进度(0-100) |
| tags | json | - | 否 | NULL | 标签列表 |
| attachments | json | - | 否 | NULL | 附件信息 |
| related_items | json | - | 否 | NULL | 关联项目 |
| created_at | datetime | - | 是 | CURRENT_TIMESTAMP | 创建时间 |
| updated_at | datetime | - | 是 | CURRENT_TIMESTAMP | 更新时间 |

### 待办事项评论表 (todo_comments)

| 字段名 | 类型 | 长度 | 是否必填 | 默认值 | 描述 |
|--------|------|------|----------|--------|------|
| id | int | 11 | 是 | AUTO_INCREMENT | 主键ID |
| todo_id | int | 11 | 是 | - | 待办事项ID |
| user_id | int | 11 | 是 | - | 用户ID |
| user_name | varchar | 50 | 是 | - | 用户姓名 |
| content | varchar | 500 | 是 | - | 评论内容 |
| created_at | datetime | - | 是 | CURRENT_TIMESTAMP | 创建时间 |

### 待办事项日志表 (todo_logs)

| 字段名 | 类型 | 长度 | 是否必填 | 默认值 | 描述 |
|--------|------|------|----------|--------|------|
| id | int | 11 | 是 | AUTO_INCREMENT | 主键ID |
| todo_id | int | 11 | 是 | - | 待办事项ID |
| action | varchar | 50 | 是 | - | 操作类型 |
| description | varchar | 200 | 是 | - | 操作描述 |
| user_id | int | 11 | 是 | - | 操作人ID |
| user_name | varchar | 50 | 是 | - | 操作人姓名 |
| old_value | json | - | 否 | NULL | 旧值 |
| new_value | json | - | 否 | NULL | 新值 |
| created_at | datetime | - | 是 | CURRENT_TIMESTAMP | 创建时间 |

## 错误码说明

| 错误码 | 描述 | 解决方案 |
|--------|------|----------|
| 13001 | 待办事项不存在 | 检查待办事项ID是否正确 |
| 13002 | 待办事项标题不能为空 | 提供有效的标题 |
| 13003 | 待办事项分类无效 | 使用有效的分类值 |
| 13004 | 优先级无效 | 使用有效的优先级值 |
| 13005 | 负责人不存在 | 检查负责人ID是否正确 |
| 13006 | 截止时间不能早于当前时间 | 设置正确的截止时间 |
| 13007 | 待办事项已完成，无法修改 | 只能修改未完成的待办事项 |
| 13008 | 进度值必须在0-100之间 | 设置正确的进度值 |
| 13009 | 批量操作参数错误 | 检查批量操作的参数 |
| 13010 | 评论内容不能为空 | 提供有效的评论内容 |
| 13011 | 附件上传失败 | 检查附件格式和大小 |
| 13012 | 权限不足 | 检查待办事项管理权限 |
| 13013 | 关联项目不存在 | 检查关联项目的有效性 |
| 13014 | 标签格式错误 | 检查标签数组格式 |
| 13015 | 操作类型不支持 | 使用支持的批量操作类型 |

## 业务逻辑说明

### 状态流转
- `pending`: 待处理状态，可以修改和分配
- `completed`: 已完成状态，不可修改
- `cancelled`: 已取消状态，不可修改

### 优先级处理
- `urgent`: 紧急任务，需要立即处理
- `high`: 高优先级，优先处理
- `normal`: 普通优先级，按序处理
- `low`: 低优先级，有空再处理

### 截止时间管理
- 超过截止时间的待办事项自动标记为过期
- 系统会发送提醒通知给负责人
- 过期任务在列表中会特殊标识

### 权限控制
- 创建者可以修改自己创建的待办事项
- 负责人可以更新进度和完成任务
- 管理员可以操作所有待办事项

## 测试用例

```bash
# 获取待办事项列表
curl -X GET "http://localhost:8080/admin/todos?page=1&limit=20&status=pending" \
  -H "Authorization: Bearer {token}"

# 获取待办事项详情
curl -X GET "http://localhost:8080/admin/todos/1" \
  -H "Authorization: Bearer {token}"

# 创建待办事项
curl -X POST "http://localhost:8080/admin/todos" \
  -H "Authorization: Bearer {token}" \
  -H "Content-Type: application/json" \
  -d '{
    "title": "处理设备维修",
    "content": "川菜窗口炒菜炉需要维修",
    "category": "maintenance",
    "priority": "high",
    "assignee_id": 1,
    "deadline": "2024-12-25 17:00:00"
  }'

# 完成待办事项
curl -X PUT "http://localhost:8080/admin/todos/1/complete" \
  -H "Authorization: Bearer {token}" \
  -H "Content-Type: application/json" \
  -d '{
    "comment": "维修已完成，设备运行正常"
  }'

# 批量操作
curl -X POST "http://localhost:8080/admin/todos/batch" \
  -H "Authorization: Bearer {token}" \
  -H "Content-Type: application/json" \
  -d '{
    "action": "assign",
    "todo_ids": [1, 2, 3],
    "params": {
      "assignee_id": 2
    }
  }'

# 获取统计数据
curl -X GET "http://localhost:8080/admin/todos/statistics?timeRange=week" \
  -H "Authorization: Bearer {token}"
```

## 更新日志

- v1.0.0 (2024-12-19): 初始版本
- 计划添加定时提醒功能
- 计划添加任务模板功能
- 计划添加工作流程管理功能 