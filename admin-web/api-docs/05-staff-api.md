# 员工管理API开发文档

## 概述

员工管理模块负责食堂员工的信息管理、角色权限分配、排班调度、考勤管理、绩效评估等功能。

## API基础信息

- **模块名称**: 员工管理 (Staff Management)
- **基础路径**: `/admin/staff`
- **认证方式**: Bearer Token
- **数据格式**: JSON

## API列表

### 1. 获取员工列表

**接口地址**: `GET /admin/staff`

**功能描述**: 获取员工列表信息，支持分页、筛选和搜索

**请求参数**:
```json
{
  "page": 1,                    // 页码，可选，默认1
  "limit": 10,                  // 每页数量，可选，默认10
  "keyword": "张三",            // 搜索关键词(姓名/手机号/邮箱)，可选
  "department_id": 1,           // 部门ID筛选，可选
  "role_id": 1,                 // 角色ID筛选，可选
  "window_id": 1,               // 窗口ID筛选，可选
  "status": "active",           // 状态筛选，可选：active, inactive, resigned
  "position": "chef",           // 职位筛选，可选：manager, chef, waiter, cashier
  "sort": "created_at",         // 排序字段，可选：created_at, name, join_date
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
        "name": "张三",
        "phone": "13800138001",
        "email": "zhangsan@example.com",
        "avatar": "https://example.com/avatar1.jpg",
        "employee_id": "EMP001",
        "department_id": 1,
        "department_name": "餐饮部",
        "role_id": 1,
        "role_name": "厨师",
        "position": "chef",
        "window_id": 1,
        "window_name": "特色炒菜",
        "restaurant_id": 1,
        "restaurant_name": "中央食堂一楼",
        "status": "active",
        "join_date": "2024-01-15",
        "salary": 4500.00,
        "emergency_contact": "13900139001",
        "last_login": "2024-12-19 08:30:00",
        "created_at": "2024-01-15 09:00:00",
        "updated_at": "2024-12-19 08:30:00"
      }
    ],
    "total": 50,
    "page": 1,
    "limit": 10,
    "pages": 5,
    "statistics": {
      "total_staff": 50,
      "active_staff": 45,
      "on_duty": 28,
      "departments_count": 5,
      "avg_salary": 4250.00
    }
  }
}
```

### 2. 获取员工详情

**接口地址**: `GET /admin/staff/{id}`

**功能描述**: 获取指定员工的详细信息

**路径参数**:
- `id`: 员工ID，必填，整数

**响应示例**:
```json
{
  "code": 200,
  "message": "获取成功",
  "data": {
    "id": 1,
    "name": "张三",
    "phone": "13800138001",
    "email": "zhangsan@example.com",
    "avatar": "https://example.com/avatar1.jpg",
    "employee_id": "EMP001",
    "id_card": "110101199001011234",
    "gender": "male",
    "birthday": "1990-01-01",
    "address": "北京市朝阳区xxx街道",
    "department_id": 1,
    "department_name": "餐饮部",
    "role_id": 1,
    "role_name": "厨师",
    "position": "chef",
    "window_id": 1,
    "window_name": "特色炒菜",
    "restaurant_id": 1,
    "restaurant_name": "中央食堂一楼",
    "status": "active",
    "join_date": "2024-01-15",
    "resignation_date": null,
    "salary": 4500.00,
    "emergency_contact": "13900139001",
    "emergency_name": "张四",
    "emergency_relation": "父亲",
    "skills": ["川菜", "炒菜", "刀工"],
    "certificates": ["厨师证", "健康证"],
    "work_experience": "5年厨师经验",
    "performance_rating": 4.5,
    "attendance_rate": 95.2,
    "last_login": "2024-12-19 08:30:00",
    "permissions": ["dish:manage", "order:view"],
    "schedule_info": {
      "current_shift": "早班",
      "work_hours": "06:00-14:00",
      "days_off": ["周日"]
    },
    "created_at": "2024-01-15 09:00:00",
    "updated_at": "2024-12-19 08:30:00"
  }
}
```

### 3. 创建员工

**接口地址**: `POST /admin/staff`

**功能描述**: 创建新的员工记录

**请求参数**:
```json
{
  "name": "李四",               // 姓名，必填，字符串，1-20字符
  "phone": "13800138002",       // 手机号，必填，字符串，11位数字
  "email": "lisi@example.com",  // 邮箱，可选，字符串，有效邮箱格式
  "employee_id": "EMP002",      // 工号，可选，字符串，自动生成
  "id_card": "110101199101011234", // 身份证号，可选，字符串
  "gender": "female",           // 性别，可选：male, female, other
  "birthday": "1991-01-01",     // 生日，可选，日期格式YYYY-MM-DD
  "address": "详细地址",        // 地址，可选，字符串
  "department_id": 1,           // 部门ID，必填，整数
  "role_id": 2,                 // 角色ID，必填，整数
  "position": "waiter",         // 职位，必填：manager, chef, waiter, cashier
  "window_id": 2,               // 窗口ID，可选，整数
  "restaurant_id": 1,           // 餐厅ID，必填，整数
  "join_date": "2024-12-19",    // 入职日期，必填，日期格式
  "salary": 3800.00,            // 薪资，可选，数字
  "emergency_contact": "13900139002", // 紧急联系人电话，可选
  "emergency_name": "李五",     // 紧急联系人姓名，可选
  "emergency_relation": "母亲", // 紧急联系人关系，可选
  "skills": ["服务", "收银"],  // 技能列表，可选，字符串数组
  "certificates": ["健康证"],  // 证书列表，可选，字符串数组
  "work_experience": "工作经验描述", // 工作经验，可选，字符串
  "avatar": "avatar_file"       // 头像文件，可选，文件上传
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "创建成功",
  "data": {
    "id": 10,
    "name": "李四",
    "employee_id": "EMP002",
    "phone": "13800138002",
    "department_name": "餐饮部",
    "role_name": "服务员",
    "status": "active",
    "created_at": "2024-12-19 10:30:00"
  }
}
```

### 4. 更新员工信息

**接口地址**: `PUT /admin/staff/{id}`

**功能描述**: 更新指定员工的信息

**路径参数**:
- `id`: 员工ID，必填，整数

**请求参数**: (参数格式同创建员工，所有字段均为可选)

**响应示例**:
```json
{
  "code": 200,
  "message": "更新成功",
  "data": {
    "id": 1,
    "name": "更新后的姓名",
    "updated_at": "2024-12-19 10:35:00"
  }
}
```

### 5. 删除员工

**接口地址**: `DELETE /admin/staff/{id}`

**功能描述**: 删除指定员工（软删除，转为离职状态）

**路径参数**:
- `id`: 员工ID，必填，整数

**请求参数**:
```json
{
  "resignation_date": "2024-12-19", // 离职日期，可选，默认当前日期
  "reason": "个人原因"               // 离职原因，可选，字符串
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "员工离职处理成功",
  "data": {
    "id": 1,
    "status": "resigned",
    "resignation_date": "2024-12-19"
  }
}
```

### 6. 更新员工状态

**接口地址**: `PUT /admin/staff/{id}/status`

**功能描述**: 更新员工工作状态

**路径参数**:
- `id`: 员工ID，必填，整数

**请求参数**:
```json
{
  "status": "inactive",         // 状态，必填：active, inactive, resigned
  "reason": "请假"              // 状态变更原因，可选，字符串
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "状态更新成功",
  "data": {
    "id": 1,
    "status": "inactive",
    "updated_at": "2024-12-19 10:40:00"
  }
}
```

### 7. 获取部门列表

**接口地址**: `GET /admin/staff/departments`

**功能描述**: 获取所有部门信息

**响应示例**:
```json
{
  "code": 200,
  "message": "获取成功",
  "data": [
    {
      "id": 1,
      "name": "餐饮部",
      "description": "负责餐饮服务",
      "manager_id": 3,
      "manager_name": "王经理",
      "staff_count": 25,
      "status": "active",
      "created_at": "2024-01-01 00:00:00"
    },
    {
      "id": 2,
      "name": "管理部",
      "description": "负责整体管理",
      "manager_id": 1,
      "manager_name": "张总",
      "staff_count": 8,
      "status": "active",
      "created_at": "2024-01-01 00:00:00"
    }
  ]
}
```

### 8. 获取角色列表

**接口地址**: `GET /admin/staff/roles`

**功能描述**: 获取所有角色信息

**响应示例**:
```json
{
  "code": 200,
  "message": "获取成功",
  "data": [
    {
      "id": 1,
      "name": "厨师",
      "description": "负责菜品制作",
      "permissions": [
        "dish:view",
        "order:view",
        "order:update_status"
      ],
      "staff_count": 15,
      "created_at": "2024-01-01 00:00:00"
    },
    {
      "id": 2,
      "name": "服务员",
      "description": "负责前台服务",
      "permissions": [
        "order:view",
        "customer:service"
      ],
      "staff_count": 20,
      "created_at": "2024-01-01 00:00:00"
    }
  ]
}
```

### 9. 员工排班管理

**接口地址**: `GET /admin/staff/{id}/schedule`

**功能描述**: 获取员工排班信息

**路径参数**:
- `id`: 员工ID，必填，整数

**请求参数**:
```json
{
  "year": 2024,                 // 年份，可选，默认当前年
  "month": 12                   // 月份，可选，默认当前月
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "获取成功",
  "data": {
    "staff_id": 1,
    "staff_name": "张三",
    "year": 2024,
    "month": 12,
    "schedule": [
      {
        "date": "2024-12-01",
        "shift": "早班",
        "start_time": "06:00",
        "end_time": "14:00",
        "window_id": 1,
        "window_name": "特色炒菜",
        "status": "scheduled"
      },
      {
        "date": "2024-12-02",
        "shift": "晚班",
        "start_time": "14:00",
        "end_time": "22:00",
        "window_id": 1,
        "window_name": "特色炒菜",
        "status": "scheduled"
      }
    ],
    "statistics": {
      "total_days": 30,
      "work_days": 26,
      "rest_days": 4,
      "total_hours": 208,
      "overtime_hours": 12
    }
  }
}
```

### 10. 更新员工排班

**接口地址**: `PUT /admin/staff/{id}/schedule`

**功能描述**: 更新员工排班信息

**路径参数**:
- `id`: 员工ID，必填，整数

**请求参数**:
```json
{
  "year": 2024,                 // 年份，必填，整数
  "month": 12,                  // 月份，必填，整数
  "schedules": [
    {
      "date": "2024-12-01",     // 日期，必填，格式YYYY-MM-DD
      "shift": "早班",          // 班次，必填：早班, 中班, 晚班, 休息
      "start_time": "06:00",    // 开始时间，可选，格式HH:mm
      "end_time": "14:00",      // 结束时间，可选，格式HH:mm
      "window_id": 1            // 窗口ID，可选，整数
    }
  ]
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "排班更新成功",
  "data": {
    "staff_id": 1,
    "updated_count": 30,
    "updated_at": "2024-12-19 10:45:00"
  }
}
```

### 11. 员工考勤打卡

**接口地址**: `POST /admin/staff/{id}/attendance`

**功能描述**: 记录员工考勤打卡

**路径参数**:
- `id`: 员工ID，必填，整数

**请求参数**:
```json
{
  "type": "check_in",           // 打卡类型，必填：check_in, check_out
  "location": "餐厅前台",       // 打卡地点，可选，字符串
  "remark": "正常上班"          // 备注，可选，字符串
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "打卡成功",
  "data": {
    "id": 100,
    "staff_id": 1,
    "staff_name": "张三",
    "type": "check_in",
    "time": "2024-12-19 08:00:00",
    "location": "餐厅前台",
    "status": "normal"
  }
}
```

### 12. 获取考勤记录

**接口地址**: `GET /admin/staff/{id}/attendance`

**功能描述**: 获取员工考勤记录

**路径参数**:
- `id`: 员工ID，必填，整数

**请求参数**:
```json
{
  "date_start": "2024-12-01",   // 开始日期，可选
  "date_end": "2024-12-19",     // 结束日期，可选
  "page": 1,                    // 页码，可选，默认1
  "limit": 20                   // 每页数量，可选，默认20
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
        "id": 100,
        "date": "2024-12-19",
        "check_in_time": "08:00:00",
        "check_out_time": "16:30:00",
        "work_hours": 8.5,
        "overtime_hours": 0.5,
        "status": "normal",
        "remark": null
      }
    ],
    "total": 19,
    "statistics": {
      "total_work_days": 19,
      "normal_days": 17,
      "late_days": 1,
      "early_leave_days": 1,
      "absent_days": 0,
      "total_work_hours": 152.5,
      "total_overtime_hours": 8.5
    }
  }
}
```

### 13. 批量导入员工

**接口地址**: `POST /admin/staff/import`

**功能描述**: 批量导入员工数据

**请求参数**: multipart/form-data
- `file`: Excel文件，必填，支持.xlsx格式

**响应示例**:
```json
{
  "code": 200,
  "message": "导入成功",
  "data": {
    "total_rows": 50,
    "success_count": 48,
    "failed_count": 2,
    "failed_rows": [
      {
        "row": 3,
        "name": "张XX",
        "error": "手机号已存在"
      },
      {
        "row": 15,
        "name": "李XX",
        "error": "部门ID不存在"
      }
    ]
  }
}
```

### 14. 导出员工数据

**接口地址**: `GET /admin/staff/export`

**功能描述**: 导出员工数据报表

**请求参数**:
```json
{
  "type": "excel",             // 导出类型，可选：excel, csv，默认excel
  "department_id": 1,          // 部门ID筛选，可选
  "status": "active",          // 状态筛选，可选
  "include": ["basic", "contact", "salary"] // 包含的数据类型，可选
}
```

**响应示例**: 文件下载

## 数据模型

### 员工表 (staff)

| 字段名 | 类型 | 长度 | 是否必填 | 默认值 | 描述 |
|--------|------|------|----------|--------|------|
| id | int | 11 | 是 | AUTO_INCREMENT | 主键ID |
| name | varchar | 20 | 是 | - | 姓名 |
| phone | varchar | 20 | 是 | - | 手机号，唯一 |
| email | varchar | 100 | 否 | NULL | 邮箱地址 |
| avatar | varchar | 255 | 否 | NULL | 头像URL |
| employee_id | varchar | 20 | 是 | - | 工号，唯一 |
| id_card | varchar | 18 | 否 | NULL | 身份证号 |
| gender | varchar | 10 | 否 | NULL | 性别 |
| birthday | date | - | 否 | NULL | 生日 |
| address | varchar | 200 | 否 | NULL | 地址 |
| department_id | int | 11 | 是 | - | 部门ID |
| role_id | int | 11 | 是 | - | 角色ID |
| position | varchar | 20 | 是 | - | 职位 |
| window_id | int | 11 | 否 | NULL | 窗口ID |
| restaurant_id | int | 11 | 是 | - | 餐厅ID |
| status | varchar | 20 | 是 | 'active' | 状态 |
| join_date | date | - | 是 | - | 入职日期 |
| resignation_date | date | - | 否 | NULL | 离职日期 |
| salary | decimal | 10,2 | 否 | NULL | 薪资 |
| emergency_contact | varchar | 20 | 否 | NULL | 紧急联系人电话 |
| emergency_name | varchar | 20 | 否 | NULL | 紧急联系人姓名 |
| emergency_relation | varchar | 20 | 否 | NULL | 紧急联系人关系 |
| skills | json | - | 否 | NULL | 技能列表 |
| certificates | json | - | 否 | NULL | 证书列表 |
| work_experience | text | - | 否 | NULL | 工作经验 |
| performance_rating | decimal | 3,2 | 否 | NULL | 绩效评分 |
| last_login | datetime | - | 否 | NULL | 最后登录时间 |
| created_at | datetime | - | 是 | CURRENT_TIMESTAMP | 创建时间 |
| updated_at | datetime | - | 是 | CURRENT_TIMESTAMP | 更新时间 |

### 部门表 (staff_departments)

| 字段名 | 类型 | 长度 | 是否必填 | 默认值 | 描述 |
|--------|------|------|----------|--------|------|
| id | int | 11 | 是 | AUTO_INCREMENT | 主键ID |
| name | varchar | 50 | 是 | - | 部门名称 |
| description | varchar | 200 | 否 | NULL | 部门描述 |
| manager_id | int | 11 | 否 | NULL | 部门经理ID |
| status | varchar | 20 | 是 | 'active' | 状态 |
| created_at | datetime | - | 是 | CURRENT_TIMESTAMP | 创建时间 |
| updated_at | datetime | - | 是 | CURRENT_TIMESTAMP | 更新时间 |

### 角色表 (staff_roles)

| 字段名 | 类型 | 长度 | 是否必填 | 默认值 | 描述 |
|--------|------|------|----------|--------|------|
| id | int | 11 | 是 | AUTO_INCREMENT | 主键ID |
| name | varchar | 50 | 是 | - | 角色名称 |
| description | varchar | 200 | 否 | NULL | 角色描述 |
| permissions | json | - | 否 | NULL | 权限列表 |
| created_at | datetime | - | 是 | CURRENT_TIMESTAMP | 创建时间 |
| updated_at | datetime | - | 是 | CURRENT_TIMESTAMP | 更新时间 |

## 错误码说明

| 错误码 | 描述 | 解决方案 |
|--------|------|----------|
| 5001 | 员工不存在 | 检查员工ID是否正确 |
| 5002 | 手机号已存在 | 使用不同的手机号 |
| 5003 | 工号已存在 | 使用不同的工号 |
| 5004 | 部门不存在 | 检查部门ID是否正确 |
| 5005 | 角色不存在 | 检查角色ID是否正确 |
| 5006 | 窗口不存在 | 检查窗口ID是否正确 |
| 5007 | 员工状态不允许该操作 | 检查员工当前状态 |
| 5008 | 导入文件格式错误 | 使用正确的Excel模板 |
| 5009 | 排班时间冲突 | 检查排班时间安排 |
| 5010 | 权限不足 | 检查操作权限 |

## 业务逻辑说明

### 员工状态管理
- `active`: 在职正常工作
- `inactive`: 暂时不工作（请假、停职等）
- `resigned`: 已离职

### 排班规则
- 早班：06:00-14:00
- 中班：10:00-18:00  
- 晚班：14:00-22:00
- 每月工作时间不超过规定标准
- 支持调班和代班

### 权限管理
- 基于角色的权限控制
- 支持细粒度权限分配
- 权限继承和覆盖机制

### 考勤管理
- 支持上下班打卡
- 自动计算工作时间和加班时间
- 异常考勤标记和处理

## 测试用例

```bash
# 获取员工列表
curl -X GET "http://localhost:8080/admin/staff?page=1&limit=10&department_id=1" \
  -H "Authorization: Bearer {token}"

# 创建员工
curl -X POST "http://localhost:8080/admin/staff" \
  -H "Authorization: Bearer {token}" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "李四",
    "phone": "13800138002",
    "department_id": 1,
    "role_id": 2,
    "position": "waiter",
    "restaurant_id": 1,
    "join_date": "2024-12-19"
  }'

# 更新员工状态
curl -X PUT "http://localhost:8080/admin/staff/1/status" \
  -H "Authorization: Bearer {token}" \
  -H "Content-Type: application/json" \
  -d '{
    "status": "inactive",
    "reason": "请假"
  }'

# 员工打卡
curl -X POST "http://localhost:8080/admin/staff/1/attendance" \
  -H "Authorization: Bearer {token}" \
  -H "Content-Type: application/json" \
  -d '{
    "type": "check_in",
    "location": "餐厅前台"
  }'
```

## 更新日志

- v1.0.0 (2024-12-19): 初始版本
- 计划添加员工培训管理
- 计划添加绩效考核系统
- 计划添加工资计算功能 