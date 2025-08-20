# 智慧食堂管理系统数据库关系图

## 概述

本文档展示了智慧食堂管理系统的完整数据库结构设计，包括实体关系图、表结构说明和业务关系。

## 数据库架构概览

```
智慧食堂管理系统数据库
├── 用户管理模块
│   ├── admin_users (管理员用户)
│   └── users (普通用户)
├── 场所管理模块
│   ├── canteens (食堂)
│   ├── restaurants (餐厅)
│   ├── restaurant_floors (楼层)
│   └── windows (窗口)
├── 菜品管理模块
│   ├── dish_categories (菜品分类)
│   ├── dishes (菜品)
│   └── window_dishes (窗口菜品关联)
├── 订单管理模块
│   ├── orders (订单主表)
│   └── order_items (订单详情)
├── 员工管理模块
│   ├── staff (员工信息)
│   ├── staff_departments (部门)
│   ├── staff_roles (角色)
│   └── staff_schedules (排班)
├── 库存管理模块
│   ├── materials (物料)
│   ├── material_categories (物料分类)
│   └── material_records (出入库记录)
├── 统计分析模块
│   ├── traffic_records (客流记录)
│   ├── sales_statistics (销售统计)
│   └── revenue_reports (营收报表)
└── 系统功能模块
    ├── notifications (通知)
    ├── todos (待办事项)
    └── system_settings (系统设置)
```

## 核心实体关系图

### 场所管理关系

```mermaid
erDiagram
    CANTEENS ||--o{ RESTAURANTS : contains
    RESTAURANTS ||--o{ RESTAURANT_FLOORS : has
    RESTAURANTS ||--o{ WINDOWS : contains
    RESTAURANT_FLOORS ||--o{ WINDOWS : located_on
    
    CANTEENS {
        int id PK
        string name
        string code UK
        string location
        string status
        time open_time
        time close_time
    }
    
    RESTAURANTS {
        int id PK
        string name
        int canteen_id FK
        string location
        string status
        time open_time
        time close_time
    }
    
    RESTAURANT_FLOORS {
        int id PK
        int restaurant_id FK
        string name
        int level
        string status
    }
    
    WINDOWS {
        int id PK
        string name
        string code UK
        int restaurant_id FK
        int floor_id FK
        string status
    }
```

### 菜品管理关系

```mermaid
erDiagram
    DISH_CATEGORIES ||--o{ DISHES : categorizes
    DISH_CATEGORIES ||--o{ DISH_CATEGORIES : parent_child
    DISHES ||--o{ WINDOW_DISHES : served_at
    WINDOWS ||--o{ WINDOW_DISHES : serves
    
    DISH_CATEGORIES {
        int id PK
        string name
        int parent_id FK
        string description
        int sort_order
    }
    
    DISHES {
        int id PK
        string name
        string code UK
        int category_id FK
        decimal price
        int stock
        string status
    }
    
    WINDOW_DISHES {
        int id PK
        int window_id FK
        int dish_id FK
        decimal price
        string status
    }
```

### 订单管理关系

```mermaid
erDiagram
    USERS ||--o{ ORDERS : places
    WINDOWS ||--o{ ORDERS : receives
    RESTAURANTS ||--o{ ORDERS : serves
    ORDERS ||--o{ ORDER_ITEMS : contains
    DISHES ||--o{ ORDER_ITEMS : ordered
    
    USERS {
        int id PK
        string username UK
        string phone UK
        string student_id UK
        decimal balance
        string status
    }
    
    ORDERS {
        int id PK
        string order_no UK
        int user_id FK
        int window_id FK
        int restaurant_id FK
        decimal total_amount
        string status
        string pay_status
    }
    
    ORDER_ITEMS {
        int id PK
        int order_id FK
        int dish_id FK
        string dish_name
        decimal price
        int quantity
        decimal amount
    }
```

### 员工管理关系

```mermaid
erDiagram
    STAFF_DEPARTMENTS ||--o{ STAFF : employs
    STAFF_ROLES ||--o{ STAFF : assigns
    RESTAURANTS ||--o{ STAFF : works_at
    STAFF ||--o{ STAFF_SCHEDULES : scheduled
    
    STAFF_DEPARTMENTS {
        int id PK
        string name
        string description
    }
    
    STAFF_ROLES {
        int id PK
        string name
        string description
        json permissions
    }
    
    STAFF {
        int id PK
        string name
        string phone UK
        string email UK
        int department_id FK
        int role_id FK
        int restaurant_id FK
        string status
    }
    
    STAFF_SCHEDULES {
        int id PK
        int staff_id FK
        date work_date
        time start_time
        time end_time
        string shift_type
    }
```

## 完整数据库结构

### 1. 管理层数据表

| 表名 | 用途 | 关键字段 | 关联关系 |
|------|------|----------|----------|
| admin_users | 管理员账户 | id, username, role | - |
| system_settings | 系统配置 | id, key, value | - |
| notifications | 系统通知 | id, title, content, type | - |
| todos | 待办事项 | id, title, status, assignee | - |

### 2. 场所管理数据表

| 表名 | 用途 | 关键字段 | 关联关系 |
|------|------|----------|----------|
| canteens | 食堂信息 | id, name, code | 1:N restaurants |
| restaurants | 餐厅信息 | id, name, canteen_id | N:1 canteens, 1:N floors, 1:N windows |
| restaurant_floors | 楼层信息 | id, restaurant_id, level | N:1 restaurants, 1:N windows |
| windows | 窗口信息 | id, restaurant_id, floor_id | N:1 restaurants, N:1 floors |

### 3. 菜品管理数据表

| 表名 | 用途 | 关键字段 | 关联关系 |
|------|------|----------|----------|
| dish_categories | 菜品分类 | id, name, parent_id | 自关联, 1:N dishes |
| dishes | 菜品信息 | id, name, category_id, price | N:1 categories, N:M windows |
| window_dishes | 窗口菜品关联 | window_id, dish_id, price | N:1 windows, N:1 dishes |

### 4. 用户订单数据表

| 表名 | 用途 | 关键字段 | 关联关系 |
|------|------|----------|----------|
| users | 用户信息 | id, username, phone, balance | 1:N orders |
| orders | 订单主表 | id, order_no, user_id, status | N:1 users, 1:N order_items |
| order_items | 订单详情 | id, order_id, dish_id, quantity | N:1 orders, N:1 dishes |

### 5. 员工管理数据表

| 表名 | 用途 | 关键字段 | 关联关系 |
|------|------|----------|----------|
| staff_departments | 部门信息 | id, name | 1:N staff |
| staff_roles | 角色信息 | id, name, permissions | 1:N staff |
| staff | 员工信息 | id, name, department_id, role_id | N:1 departments, N:1 roles |
| staff_schedules | 员工排班 | id, staff_id, work_date | N:1 staff |

### 6. 库存管理数据表

| 表名 | 用途 | 关键字段 | 关联关系 |
|------|------|----------|----------|
| material_categories | 物料分类 | id, name | 1:N materials |
| materials | 物料信息 | id, name, category_id, stock | N:1 categories |
| material_records | 出入库记录 | id, material_id, type, quantity | N:1 materials |

### 7. 统计分析数据表

| 表名 | 用途 | 关键字段 | 关联关系 |
|------|------|----------|----------|
| traffic_records | 客流记录 | id, restaurant_id, count, hour | N:1 restaurants |
| sales_statistics | 销售统计 | id, date, restaurant_id, amount | N:1 restaurants |
| revenue_reports | 营收报表 | id, period, type, data | - |

## 索引设计

### 主要索引

```sql
-- 性能优化索引
CREATE INDEX idx_orders_user_id ON orders(user_id);
CREATE INDEX idx_orders_status ON orders(status);
CREATE INDEX idx_orders_created_at ON orders(created_at);
CREATE INDEX idx_order_items_order_id ON order_items(order_id);
CREATE INDEX idx_dishes_category_id ON dishes(category_id);
CREATE INDEX idx_dishes_status ON dishes(status);
CREATE INDEX idx_window_dishes_window_id ON window_dishes(window_id);
CREATE INDEX idx_staff_restaurant_id ON staff(restaurant_id);
CREATE INDEX idx_traffic_records_date ON traffic_records(record_date);

-- 复合索引
CREATE INDEX idx_orders_user_status ON orders(user_id, status);
CREATE INDEX idx_dishes_category_status ON dishes(category_id, status);
CREATE INDEX idx_windows_restaurant_status ON windows(restaurant_id, status);
```

### 唯一约束

```sql
-- 业务唯一性约束
ALTER TABLE canteens ADD CONSTRAINT uk_canteens_code UNIQUE(code);
ALTER TABLE restaurants ADD CONSTRAINT uk_restaurants_name_canteen UNIQUE(name, canteen_id);
ALTER TABLE windows ADD CONSTRAINT uk_windows_code UNIQUE(code);
ALTER TABLE dishes ADD CONSTRAINT uk_dishes_code UNIQUE(code);
ALTER TABLE orders ADD CONSTRAINT uk_orders_order_no UNIQUE(order_no);
ALTER TABLE users ADD CONSTRAINT uk_users_phone UNIQUE(phone);
ALTER TABLE users ADD CONSTRAINT uk_users_student_id UNIQUE(student_id);
```

## 数据字典

### 状态枚举值

**餐厅/窗口状态**:
- `open`: 正常营业
- `closed`: 临时关闭
- `renovation`: 装修中
- `maintenance`: 维护中

**菜品状态**:
- `available`: 可售
- `unavailable`: 暂时不可售
- `discontinued`: 已下架

**订单状态**:
- `pending`: 待支付
- `paid`: 已支付
- `preparing`: 制作中
- `ready`: 待取餐
- `completed`: 已完成
- `cancelled`: 已取消
- `refunded`: 已退款

**支付状态**:
- `unpaid`: 未支付
- `paid`: 已支付
- `refunding`: 退款中
- `refunded`: 已退款

**用户身份类型**:
- `student`: 学生
- `teacher`: 教师
- `staff`: 教职工

### 业务规则

1. **层级关系**: 食堂 → 餐厅 → 楼层 → 窗口
2. **菜品销售**: 菜品通过窗口销售，可设置窗口特价
3. **订单流程**: 下单 → 支付 → 制作 → 取餐 → 完成
4. **库存管理**: 菜品库存与物料库存分别管理
5. **权限控制**: 基于角色的权限管理
6. **软删除**: 重要数据使用软删除机制

## 性能优化建议

### 查询优化

1. **订单查询**: 按用户ID、状态、时间范围建立复合索引
2. **菜品查询**: 按分类、状态、价格范围优化查询
3. **统计查询**: 建立专门的统计表，避免实时计算
4. **分页查询**: 使用limit offset优化，考虑游标分页

### 存储优化

1. **JSON字段**: 合理使用JSON存储复杂数据结构
2. **图片存储**: 数据库只存储URL，文件存储在对象存储
3. **历史数据**: 考虑分表或归档策略
4. **缓存策略**: Redis缓存热点数据

### 扩展性设计

1. **分库分表**: 按食堂或时间维度分表
2. **读写分离**: 主从架构支持读写分离
3. **微服务拆分**: 按业务模块拆分数据库
4. **数据同步**: 异步消息队列处理数据同步

---

**文档版本**: v1.0.0  
**创建时间**: 2024-12-19  
**数据库版本**: MySQL 8.0+ 