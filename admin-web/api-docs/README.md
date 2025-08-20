# 智慧食堂管理系统API开发文档

## 项目概述

智慧食堂管理系统是一个基于Vue 3 + Spring Boot的现代化校园食堂管理解决方案，提供完整的餐厅管理、菜品管理、订单处理、员工管理等功能。

## 技术架构

### 前端技术栈
- Vue 3 + Composition API
- Element Plus UI框架
- Vite构建工具
- Pinia + Vuex状态管理
- Axios HTTP客户端

### 后端技术栈
- Spring Boot 2.7+
- Spring Security
- MySQL 8.0+
- Redis
- JWT认证

## API模块列表

### 🔐 核心功能模块

| 模块名称 | 文档链接 | 负责功能 | 状态 |
|---------|----------|----------|------|
| 账户管理 | [01-account-api.md](./01-account-api.md) | 登录认证、账户信息管理 | ✅ 完成 |
| 餐厅管理 | [02-restaurant-api.md](./02-restaurant-api.md) | 餐厅、楼层、窗口管理 | ✅ 完成 |
| 菜品管理 | [03-dish-api.md](./03-dish-api.md) | 菜品CRUD、分类管理 | ✅ 完成 |
| 订单管理 | [04-order-api.md](./04-order-api.md) | 订单处理、状态管理 | ✅ 完成 |
| 员工管理 | [05-staff-api.md](./05-staff-api.md) | 员工信息、排班管理 | ✅ 完成 |

### 📊 业务支撑模块

| 模块名称 | 文档链接 | 负责功能 | 状态 |
|---------|----------|----------|------|
| 库存管理 | [06-inventory-api.md](./06-inventory-api.md) | 物料库存、进出库管理 | ✅ 完成 |
| 统计分析 | [07-statistics-api.md](./07-statistics-api.md) | 数据统计、报表生成 | ✅ 完成 |
| 客流监控 | [08-traffic-api.md](./08-traffic-api.md) | 客流量数据、分析 | ✅ 完成 |
| 菜单管理 | [09-menu-api.md](./09-menu-api.md) | 菜单配置、排期管理 | ✅ 完成 |
| 数据看板 | [10-dashboard-api.md](./10-dashboard-api.md) | 首页数据、实时监控 | ✅ 完成 |

### ⚙️ 系统功能模块

| 模块名称 | 文档链接 | 负责功能 | 状态 |
|---------|----------|----------|------|
| 系统设置 | [11-settings-api.md](./11-settings-api.md) | 系统配置、参数管理 | ✅ 完成 |
| 通知管理 | [12-notification-api.md](./12-notification-api.md) | 消息通知、推送 | ✅ 完成 |
| 待办事项 | [13-todo-api.md](./13-todo-api.md) | 任务管理、提醒 | ✅ 完成 |
| 窗口管理 | [14-window-api.md](./14-window-api.md) | 窗口详细管理 | ✅ 完成 |
| 食堂管理 | [15-canteen-api.md](./15-canteen-api.md) | 食堂基础信息 | ✅ 完成 |

## 数据库设计

### 数据库文件
- [数据库建表脚本](../database/campus-canteen-database.sql)
- [数据库关系图](../database/database-erd.md)
- [数据字典](../database/data-dictionary.md)

### 核心数据表

| 表名 | 用途 | 主要字段 |
|------|------|----------|
| admin_users | 管理员用户 | id, username, password, role |
| canteens | 食堂信息 | id, name, code, location |
| restaurants | 餐厅信息 | id, name, canteen_id, status |
| restaurant_floors | 楼层信息 | id, restaurant_id, name, level |
| windows | 窗口信息 | id, restaurant_id, floor_id, name |
| dish_categories | 菜品分类 | id, name, parent_id |
| dishes | 菜品信息 | id, name, category_id, price |
| window_dishes | 窗口菜品关联 | window_id, dish_id, price |
| users | 用户信息 | id, username, phone, balance |
| orders | 订单主表 | id, order_no, user_id, status |
| order_items | 订单详情 | id, order_id, dish_id, quantity |

## API统一规范

### 请求格式

```http
GET /admin/api/endpoint?param1=value1&param2=value2
POST /admin/api/endpoint
PUT /admin/api/endpoint/{id}
DELETE /admin/api/endpoint/{id}
```

### 请求头

```http
Authorization: Bearer {jwt_token}
Content-Type: application/json
Accept: application/json
```

### 响应格式

#### 成功响应
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    // 具体数据
  },
  "timestamp": "2024-12-19T10:30:00Z"
}
```

#### 分页响应
```json
{
  "code": 200,
  "message": "获取成功",
  "data": {
    "list": [...],
    "total": 100,
    "page": 1,
    "limit": 10,
    "pages": 10
  }
}
```

#### 错误响应
```json
{
  "code": 400,
  "message": "请求参数错误",
  "errors": {
    "field_name": ["错误信息1", "错误信息2"]
  },
  "timestamp": "2024-12-19T10:30:00Z"
}
```

### 状态码说明

| HTTP状态码 | 业务码 | 描述 | 场景 |
|-----------|--------|------|------|
| 200 | 200 | 成功 | 正常请求 |
| 400 | 400 | 请求参数错误 | 参数验证失败 |
| 401 | 401 | 未授权 | 未登录或token过期 |
| 403 | 403 | 权限不足 | 没有访问权限 |
| 404 | 404 | 资源不存在 | 请求的资源不存在 |
| 422 | 422 | 业务逻辑错误 | 业务规则验证失败 |
| 500 | 500 | 服务器错误 | 服务器内部错误 |

### 分页参数

| 参数名 | 类型 | 默认值 | 描述 |
|--------|------|--------|------|
| page | int | 1 | 页码，从1开始 |
| limit | int | 10 | 每页数量，1-100 |
| sort | string | created_at | 排序字段 |
| order | string | desc | 排序方式：asc, desc |

### 时间格式

- 日期：`YYYY-MM-DD`
- 时间：`HH:mm:ss`
- 日期时间：`YYYY-MM-DD HH:mm:ss`
- ISO格式：`YYYY-MM-DDTHH:mm:ssZ`

## 开发环境配置

### 环境要求

**后端环境**：
- JDK 11+
- Maven 3.6+
- MySQL 8.0+
- Redis 6.0+

**前端环境**：
- Node.js 16+
- npm/yarn/pnpm

### 环境变量

**开发环境** (`.env.development`)：
```env
# 数据库配置
DB_HOST=localhost
DB_PORT=3306
DB_NAME=campus_canteen
DB_USERNAME=root
DB_PASSWORD=password

# Redis配置
REDIS_HOST=localhost
REDIS_PORT=6379
REDIS_PASSWORD=

# JWT配置
JWT_SECRET=your-secret-key
JWT_EXPIRE=7200

# 文件上传
UPLOAD_PATH=/uploads
MAX_FILE_SIZE=10MB
```

**生产环境** (`.env.production`)：
```env
# 数据库配置
DB_HOST=${DB_HOST}
DB_PORT=${DB_PORT}
DB_NAME=${DB_NAME}
DB_USERNAME=${DB_USERNAME}
DB_PASSWORD=${DB_PASSWORD}

# Redis配置
REDIS_HOST=${REDIS_HOST}
REDIS_PORT=${REDIS_PORT}
REDIS_PASSWORD=${REDIS_PASSWORD}

# JWT配置
JWT_SECRET=${JWT_SECRET}
JWT_EXPIRE=7200

# 文件上传
UPLOAD_PATH=/app/uploads
MAX_FILE_SIZE=10MB
```

## 安全规范

### 认证授权
- 使用JWT进行身份认证
- Token有效期2小时，支持刷新
- 基于角色的权限控制(RBAC)

### 数据安全
- 敏感数据加密存储
- SQL注入防护
- XSS攻击防护
- CSRF攻击防护

### 接口安全
- 请求频率限制
- 参数验证和过滤
- 错误信息脱敏
- 访问日志记录

## 测试指南

### 单元测试

```bash
# 后端测试
mvn test

# 前端测试
npm run test
```

### 接口测试

推荐使用以下工具：
- Postman
- Apifox
- Swagger UI
- curl命令

### 测试环境

- 测试数据库：`campus_canteen_test`
- 测试Redis：Database 1
- Mock服务：内置Mock数据

## 部署指南

### 本地开发

```bash
# 启动后端服务
mvn spring-boot:run

# 启动前端服务
npm run dev
```

### 生产部署

```bash
# 后端构建
mvn clean package

# 前端构建
npm run build

# Docker部署
docker-compose up -d
```

## API变更日志

### v1.2.0 (2024-12-19)
- 🆕 新增餐厅管理完整API
- 🆕 新增账户管理API
- 🔧 优化响应格式统一规范
- 📝 完善API文档结构

### v1.1.0 (2024-12-01)
- 🆕 新增订单管理API
- 🆕 新增菜品管理API
- 🔧 优化数据库结构
- 🐛 修复已知问题

### v1.0.0 (2024-11-01)
- 🎉 项目初始版本
- ✅ 基础架构搭建
- ✅ 核心功能实现

## 贡献指南

### 开发流程
1. Fork项目仓库
2. 创建功能分支
3. 开发并测试
4. 提交Pull Request
5. 代码审查
6. 合并到主分支

### 代码规范
- 遵循项目代码风格
- 编写单元测试
- 更新相关文档
- 提交清晰的commit message

### 文档贡献
- API文档使用Markdown格式
- 包含完整的请求/响应示例
- 提供详细的错误码说明
- 添加业务逻辑说明

## 联系方式

- **项目维护者**：开发团队
- **技术支持**：通过Issue或内部沟通渠道
- **文档更新**：与项目版本同步更新

---

**文档版本**：v1.2.0  
**最后更新**：2024-12-19  
**适用版本**：campus-canteen v1.0.0+ 