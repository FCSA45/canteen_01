# 系统设置API开发文档

## 概述

系统设置模块提供智慧食堂管理系统的全局配置管理功能，包括系统参数配置、主题外观设置、数据备份恢复、日志管理、安全设置等，为系统管理员提供完整的系统维护工具。

## API基础信息

- **模块名称**: 系统设置 (System Settings)
- **基础路径**: `/admin/settings`
- **认证方式**: Bearer Token
- **数据格式**: JSON

## API列表

### 1. 获取系统配置

**接口地址**: `GET /admin/settings/system`

**功能描述**: 获取系统基本配置信息

**请求参数**:
```json
{
  "category": "basic",          // 配置分类，可选：basic, security, notification, payment
  "include_sensitive": false    // 是否包含敏感信息，可选，默认false
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "获取成功",
  "data": {
    "basic": {
      "system_name": "智慧食堂管理系统",
      "system_version": "v2.1.0",
      "system_logo": "https://example.com/logo.png",
      "system_description": "基于云端的智慧食堂综合管理平台",
      "timezone": "Asia/Shanghai",
      "date_format": "YYYY-MM-DD",
      "time_format": "HH:mm:ss",
      "language": "zh-CN",
      "currency": "CNY",
      "currency_symbol": "¥",
      "decimal_places": 2
    },
    "business": {
      "default_tax_rate": 0.06,
      "order_timeout": 1800,
      "max_order_items": 50,
      "min_order_amount": 5.00,
      "max_order_amount": 1000.00,
      "refund_timeout": 86400,
      "auto_cancel_timeout": 3600
    },
    "notification": {
      "email_enabled": true,
      "sms_enabled": true,
      "push_enabled": true,
      "order_notifications": true,
      "inventory_alerts": true,
      "system_alerts": true
    },
    "maintenance": {
      "maintenance_mode": false,
      "maintenance_message": "系统维护中，请稍后再试",
      "allowed_ips": ["192.168.1.100"],
      "last_backup": "2024-12-19 02:00:00",
      "next_backup": "2024-12-20 02:00:00"
    }
  }
}
```

### 2. 更新系统配置

**接口地址**: `PUT /admin/settings/system`

**功能描述**: 更新系统基本配置信息

**请求参数**:
```json
{
  "basic": {                    // 基础配置，可选
    "system_name": "智慧食堂管理系统",
    "system_description": "基于云端的智慧食堂综合管理平台",
    "timezone": "Asia/Shanghai",
    "language": "zh-CN",
    "currency": "CNY"
  },
  "business": {                 // 业务配置，可选
    "default_tax_rate": 0.06,
    "order_timeout": 1800,
    "max_order_items": 50,
    "min_order_amount": 5.00
  },
  "notification": {             // 通知配置，可选
    "email_enabled": true,
    "sms_enabled": true,
    "order_notifications": true
  }
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "配置更新成功",
  "data": {
    "updated_categories": ["basic", "business"],
    "updated_at": "2024-12-19 17:20:00",
    "restart_required": false
  }
}
```

### 3. 获取主题设置

**接口地址**: `GET /admin/settings/theme`

**功能描述**: 获取系统主题外观设置

**响应示例**:
```json
{
  "code": 200,
  "message": "获取成功",
  "data": {
    "current_theme": "light",
    "primary_color": "#409EFF",
    "secondary_color": "#67C23A",
    "accent_color": "#E6A23C",
    "background_color": "#FFFFFF",
    "text_color": "#303133",
    "border_color": "#DCDFE6",
    "custom_css": "",
    "logo_settings": {
      "logo_url": "https://example.com/logo.png",
      "logo_width": 120,
      "logo_height": 40,
      "show_text": true
    },
    "layout_settings": {
      "sidebar_width": 200,
      "header_height": 60,
      "content_padding": 20,
      "border_radius": 4
    },
    "available_themes": [
      {
        "id": "light",
        "name": "浅色主题",
        "preview": "https://example.com/theme-light.png"
      },
      {
        "id": "dark",
        "name": "深色主题",
        "preview": "https://example.com/theme-dark.png"
      },
      {
        "id": "blue",
        "name": "蓝色主题",
        "preview": "https://example.com/theme-blue.png"
      }
    ]
  }
}
```

### 4. 更新主题设置

**接口地址**: `PUT /admin/settings/theme`

**功能描述**: 更新系统主题外观设置

**请求参数**:
```json
{
  "theme_id": "dark",           // 主题ID，可选
  "primary_color": "#409EFF",   // 主色调，可选
  "secondary_color": "#67C23A", // 辅助色，可选
  "custom_css": "",             // 自定义CSS，可选
  "logo_settings": {            // Logo设置，可选
    "logo_url": "https://example.com/new-logo.png",
    "logo_width": 140,
    "show_text": false
  },
  "layout_settings": {          // 布局设置，可选
    "sidebar_width": 220,
    "header_height": 65
  }
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "主题设置更新成功",
  "data": {
    "theme_id": "dark",
    "updated_at": "2024-12-19 17:25:00",
    "css_cache_cleared": true
  }
}
```

### 5. 获取安全设置

**接口地址**: `GET /admin/settings/security`

**功能描述**: 获取系统安全相关设置

**响应示例**:
```json
{
  "code": 200,
  "message": "获取成功",
  "data": {
    "password_policy": {
      "min_length": 8,
      "require_uppercase": true,
      "require_lowercase": true,
      "require_numbers": true,
      "require_symbols": false,
      "password_expiry_days": 90,
      "password_history_count": 5
    },
    "login_security": {
      "max_login_attempts": 5,
      "lockout_duration": 1800,
      "session_timeout": 7200,
      "force_logout_inactive": true,
      "two_factor_enabled": false,
      "allow_multiple_sessions": false
    },
    "ip_restrictions": {
      "enabled": false,
      "whitelist": [],
      "blacklist": ["192.168.1.999"]
    },
    "audit_settings": {
      "log_login_attempts": true,
      "log_data_changes": true,
      "log_admin_actions": true,
      "log_retention_days": 90
    }
  }
}
```

### 6. 更新安全设置

**接口地址**: `PUT /admin/settings/security`

**功能描述**: 更新系统安全相关设置

**请求参数**:
```json
{
  "password_policy": {          // 密码策略，可选
    "min_length": 10,
    "require_uppercase": true,
    "require_symbols": true,
    "password_expiry_days": 60
  },
  "login_security": {           // 登录安全，可选
    "max_login_attempts": 3,
    "lockout_duration": 3600,
    "session_timeout": 7200,
    "two_factor_enabled": true
  },
  "ip_restrictions": {          // IP限制，可选
    "enabled": true,
    "whitelist": ["192.168.1.0/24"]
  }
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "安全设置更新成功",
  "data": {
    "updated_policies": ["password_policy", "login_security"],
    "updated_at": "2024-12-19 17:30:00",
    "restart_required": true
  }
}
```

### 7. 获取邮件设置

**接口地址**: `GET /admin/settings/email`

**功能描述**: 获取邮件服务配置

**响应示例**:
```json
{
  "code": 200,
  "message": "获取成功",
  "data": {
    "smtp_settings": {
      "host": "smtp.example.com",
      "port": 587,
      "encryption": "tls",
      "username": "noreply@example.com",
      "password": "********",
      "from_name": "智慧食堂系统",
      "from_email": "noreply@example.com"
    },
    "email_templates": [
      {
        "type": "order_confirmation",
        "name": "订单确认邮件",
        "subject": "您的订单已确认",
        "enabled": true
      },
      {
        "type": "password_reset",
        "name": "密码重置邮件",
        "subject": "密码重置链接",
        "enabled": true
      }
    ],
    "test_email": {
      "last_test": "2024-12-19 16:00:00",
      "last_result": "success",
      "last_error": null
    }
  }
}
```

### 8. 更新邮件设置

**接口地址**: `PUT /admin/settings/email`

**功能描述**: 更新邮件服务配置

**请求参数**:
```json
{
  "smtp_settings": {            // SMTP设置，可选
    "host": "smtp.example.com",
    "port": 587,
    "encryption": "tls",
    "username": "noreply@example.com",
    "password": "newpassword",
    "from_name": "智慧食堂系统"
  }
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "邮件设置更新成功",
  "data": {
    "updated_at": "2024-12-19 17:35:00",
    "test_required": true
  }
}
```

### 9. 测试邮件配置

**接口地址**: `POST /admin/settings/email/test`

**功能描述**: 测试邮件配置是否正常

**请求参数**:
```json
{
  "test_email": "admin@example.com" // 测试邮箱，必填
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "测试邮件发送成功",
  "data": {
    "test_email": "admin@example.com",
    "sent_at": "2024-12-19 17:40:00",
    "delivery_time": 1.23,
    "message_id": "abc123def456"
  }
}
```

### 10. 创建数据备份

**接口地址**: `POST /admin/settings/backup`

**功能描述**: 创建系统数据备份

**请求参数**:
```json
{
  "backup_type": "full",        // 备份类型，可选：full, incremental, custom，默认full
  "include_files": true,        // 是否包含文件，可选，默认true
  "include_logs": false,        // 是否包含日志，可选，默认false
  "description": "手动全量备份", // 备份描述，可选
  "compress": true              // 是否压缩，可选，默认true
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "备份任务已启动",
  "data": {
    "backup_id": "backup_20241219_174500",
    "backup_type": "full",
    "status": "in_progress",
    "started_at": "2024-12-19 17:45:00",
    "estimated_time": 1800,
    "progress_url": "/admin/settings/backup/backup_20241219_174500/progress"
  }
}
```

### 11. 获取备份列表

**接口地址**: `GET /admin/settings/backups`

**功能描述**: 获取系统备份文件列表

**请求参数**:
```json
{
  "page": 1,                    // 页码，可选，默认1
  "limit": 10,                  // 每页数量，可选，默认10
  "backup_type": "full",        // 备份类型筛选，可选
  "date_start": "2024-12-01",   // 开始日期，可选
  "date_end": "2024-12-19"      // 结束日期，可选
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
        "id": "backup_20241219_174500",
        "type": "full",
        "description": "手动全量备份",
        "size": 256789123,
        "size_formatted": "244.8 MB",
        "status": "completed",
        "created_at": "2024-12-19 17:45:00",
        "completed_at": "2024-12-19 18:15:30",
        "duration": 1830,
        "file_count": 15678,
        "download_url": "/admin/settings/backup/backup_20241219_174500/download",
        "can_restore": true
      }
    ],
    "total": 15,
    "page": 1,
    "limit": 10,
    "pages": 2,
    "statistics": {
      "total_backups": 15,
      "total_size": 3892456789,
      "total_size_formatted": "3.6 GB",
      "last_backup": "2024-12-19 17:45:00",
      "success_rate": 96.7
    }
  }
}
```

### 12. 恢复数据备份

**接口地址**: `POST /admin/settings/backup/{backupId}/restore`

**功能描述**: 从指定备份恢复系统数据

**路径参数**:
- `backupId`: 备份ID，必填，字符串

**请求参数**:
```json
{
  "restore_type": "full",       // 恢复类型，可选：full, database_only, files_only，默认full
  "confirm": true,              // 确认恢复，必填，布尔值
  "backup_current": true        // 恢复前是否备份当前数据，可选，默认true
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "数据恢复任务已启动",
  "data": {
    "restore_id": "restore_20241219_180000",
    "backup_id": "backup_20241218_020000",
    "status": "in_progress",
    "started_at": "2024-12-19 18:00:00",
    "estimated_time": 2400,
    "current_backup_id": "backup_20241219_175900",
    "progress_url": "/admin/settings/restore/restore_20241219_180000/progress"
  }
}
```

### 13. 获取系统日志

**接口地址**: `GET /admin/settings/logs`

**功能描述**: 获取系统操作日志

**请求参数**:
```json
{
  "page": 1,                    // 页码，可选，默认1
  "limit": 20,                  // 每页数量，可选，默认20
  "level": "info",              // 日志级别筛选，可选：debug, info, warning, error
  "category": "system",         // 日志分类筛选，可选：system, user, order, security
  "user_id": 1,                 // 用户ID筛选，可选
  "date_start": "2024-12-19",   // 开始日期，可选
  "date_end": "2024-12-19",     // 结束日期，可选
  "keyword": "登录"             // 搜索关键词，可选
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
        "id": 1001,
        "level": "info",
        "category": "user",
        "action": "user_login",
        "message": "用户登录成功",
        "user_id": 1,
        "user_name": "admin",
        "ip_address": "192.168.1.100",
        "user_agent": "Mozilla/5.0 Chrome/120.0.0.0",
        "request_data": {
          "username": "admin",
          "login_method": "password"
        },
        "response_data": {
          "success": true,
          "token_expires": "2024-12-20 17:50:00"
        },
        "created_at": "2024-12-19 17:50:00"
      }
    ],
    "total": 5678,
    "page": 1,
    "limit": 20,
    "pages": 284,
    "statistics": {
      "total_logs": 5678,
      "error_count": 12,
      "warning_count": 45,
      "info_count": 5621,
      "last_error": "2024-12-19 15:30:00"
    }
  }
}
```

### 14. 清理系统日志

**接口地址**: `DELETE /admin/settings/logs/clean`

**功能描述**: 清理过期的系统日志

**请求参数**:
```json
{
  "days": 30,                   // 保留天数，可选，默认30
  "levels": ["debug", "info"],  // 要清理的日志级别，可选
  "categories": ["system"],     // 要清理的日志分类，可选
  "confirm": true               // 确认清理，必填，布尔值
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "日志清理完成",
  "data": {
    "deleted_count": 1234,
    "freed_space": 15678901,
    "freed_space_formatted": "14.9 MB",
    "remaining_count": 4444,
    "cleaned_at": "2024-12-19 18:05:00"
  }
}
```

### 15. 获取系统信息

**接口地址**: `GET /admin/settings/system-info`

**功能描述**: 获取系统运行状态和环境信息

**响应示例**:
```json
{
  "code": 200,
  "message": "获取成功",
  "data": {
    "system": {
      "os": "Linux Ubuntu 20.04",
      "php_version": "8.1.12",
      "database": "MySQL 8.0.33",
      "web_server": "Nginx 1.18.0",
      "memory_limit": "512M",
      "max_execution_time": 300,
      "upload_max_filesize": "100M"
    },
    "performance": {
      "cpu_usage": 15.6,
      "memory_usage": 68.3,
      "disk_usage": 45.2,
      "database_size": 234567890,
      "database_size_formatted": "223.7 MB",
      "cache_hit_rate": 94.2,
      "average_response_time": 245
    },
    "services": [
      {
        "name": "Database",
        "status": "running",
        "uptime": 259200,
        "last_check": "2024-12-19 18:10:00"
      },
      {
        "name": "Redis Cache",
        "status": "running",
        "uptime": 259200,
        "last_check": "2024-12-19 18:10:00"
      }
    ],
    "storage": {
      "total_space": 107374182400,
      "used_space": 48547651584,
      "free_space": 58826530816,
      "usage_percentage": 45.2
    }
  }
}
```

## 错误码说明

| 错误码 | 描述 | 解决方案 |
|--------|------|----------|
| 11001 | 配置项不存在 | 检查配置项名称是否正确 |
| 11002 | 配置值格式错误 | 检查配置值的数据类型和格式 |
| 11003 | 主题不存在 | 检查主题ID是否正确 |
| 11004 | 邮件配置无效 | 检查SMTP服务器设置 |
| 11005 | 邮件发送失败 | 检查网络连接和邮件服务器状态 |
| 11006 | 备份任务失败 | 检查磁盘空间和文件权限 |
| 11007 | 恢复任务失败 | 检查备份文件完整性 |
| 11008 | 日志清理失败 | 检查文件权限和磁盘空间 |
| 11009 | 权限不足 | 检查系统管理员权限 |
| 11010 | 系统维护模式 | 当前系统处于维护模式 |
| 11011 | IP访问受限 | 当前IP不在白名单中 |
| 11012 | 密码策略不符 | 密码不符合安全策略要求 |
| 11013 | 会话已过期 | 重新登录系统 |
| 11014 | 备份文件不存在 | 检查备份文件是否存在 |
| 11015 | 系统资源不足 | 检查系统资源使用情况 |

## 业务逻辑说明

### 配置管理规则
- 敏感配置信息需要特殊权限才能查看
- 配置更新后可能需要重启服务生效
- 配置变更会记录到系统日志中

### 主题管理规则
- 主题更新后立即生效
- 自定义CSS会覆盖默认样式
- 主题配置会缓存，更新后自动清理缓存

### 备份恢复策略
- 自动备份每日凌晨2点执行
- 备份文件保留30天
- 恢复前强制创建当前数据备份
- 大型恢复任务异步执行

### 日志管理策略
- 系统日志按级别和分类存储
- 敏感信息在日志中脱敏处理
- 日志文件自动轮转和压缩

## 测试用例

```bash
# 获取系统配置
curl -X GET "http://localhost:8080/admin/settings/system?category=basic" \
  -H "Authorization: Bearer {token}"

# 更新主题设置
curl -X PUT "http://localhost:8080/admin/settings/theme" \
  -H "Authorization: Bearer {token}" \
  -H "Content-Type: application/json" \
  -d '{
    "theme_id": "dark",
    "primary_color": "#409EFF"
  }'

# 测试邮件配置
curl -X POST "http://localhost:8080/admin/settings/email/test" \
  -H "Authorization: Bearer {token}" \
  -H "Content-Type: application/json" \
  -d '{
    "test_email": "admin@example.com"
  }'

# 创建数据备份
curl -X POST "http://localhost:8080/admin/settings/backup" \
  -H "Authorization: Bearer {token}" \
  -H "Content-Type: application/json" \
  -d '{
    "backup_type": "full",
    "description": "手动全量备份"
  }'

# 获取系统日志
curl -X GET "http://localhost:8080/admin/settings/logs?level=error&page=1&limit=20" \
  -H "Authorization: Bearer {token}"
```

## 更新日志

- v1.0.0 (2024-12-19): 初始版本
- 计划添加多语言配置功能
- 计划添加插件管理功能
- 计划添加系统监控告警功能 