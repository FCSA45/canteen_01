/*
 Navicat Premium Dump SQL

 Source Server         : campus_canteen
 Source Server Type    : MySQL
 Source Server Version : 80200 (8.2.0)
 Source Host           : localhost:3306
 Source Schema         : canteen_new

 Target Server Type    : MySQL
 Target Server Version : 80200 (8.2.0)
 File Encoding         : 65001

 Date: 17/08/2025 15:23:35
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for admin_notes
-- ----------------------------
DROP TABLE IF EXISTS `admin_notes`;
CREATE TABLE `admin_notes`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `user_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT 'admin' COMMENT '用户类型：campus, window_staff, admin',
  `title` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '便签标题',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '便签内容',
  `category` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT 'general' COMMENT '便签分类：general, important, reminder, todo',
  `priority` tinyint(1) NULL DEFAULT 1 COMMENT '优先级：1-低，2-中，3-高',
  `color` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '#409EFF' COMMENT '便签颜色',
  `is_pinned` tinyint(1) NULL DEFAULT 0 COMMENT '是否置顶 1-是 0-否',
  `remind_time` timestamp NULL DEFAULT NULL COMMENT '提醒时间',
  `is_reminded` tinyint(1) NULL DEFAULT 0 COMMENT '是否已提醒 1-是 0-否',
  `status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT 'active' COMMENT '状态：active, completed, archived',
  `completed_at` timestamp NULL DEFAULT NULL COMMENT '完成时间',
  `sort` int NULL DEFAULT 0 COMMENT '排序权重，数字越大排序越靠前',
  `tags` json NULL COMMENT '标签列表，存储为JSON数组',
  `attachments` json NULL COMMENT '附件信息，存储文件路径和名称',
  `shared_with` json NULL COMMENT '分享给其他用户的ID列表',
  `last_modified_by` bigint NULL DEFAULT NULL COMMENT '最后修改人ID',
  `view_count` int NULL DEFAULT 0 COMMENT '查看次数',
  `last_viewed_at` timestamp NULL DEFAULT NULL COMMENT '最后查看时间',
  `deleted_at` timestamp NULL DEFAULT NULL COMMENT '软删除时间',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user`(`user_id` ASC) USING BTREE,
  INDEX `idx_user_type`(`user_type` ASC) USING BTREE,
  INDEX `idx_category`(`category` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE,
  INDEX `idx_is_pinned`(`is_pinned` ASC) USING BTREE,
  INDEX `idx_priority`(`priority` ASC) USING BTREE,
  INDEX `idx_remind_time`(`remind_time` ASC) USING BTREE,
  INDEX `idx_created_at`(`created_at` ASC) USING BTREE,
  INDEX `idx_user_category`(`user_id` ASC, `category` ASC) USING BTREE,
  INDEX `idx_user_status`(`user_id` ASC, `status` ASC) USING BTREE,
  INDEX `idx_admin_notes_user_type_status`(`user_type` ASC, `status` ASC) USING BTREE,
  INDEX `idx_admin_notes_sort_pinned`(`sort` ASC, `is_pinned` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 12 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '管理员便签表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of admin_notes
-- ----------------------------

-- ----------------------------
-- Table structure for admin_users
-- ----------------------------
DROP TABLE IF EXISTS `admin_users`;
CREATE TABLE `admin_users`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `username` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '用户名',
  `password` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '密码',
  `nickname` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '昵称',
  `avatar` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '头像',
  `phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '手机号',
  `email` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '邮箱',
  `admin_id` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '管理员工号',
  `real_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '真实姓名',
  `gender` tinyint(1) NULL DEFAULT NULL COMMENT '性别 1-男 2-女',
  `birthday` date NULL DEFAULT NULL COMMENT '生日',
  `id_card` varchar(18) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '身份证号',
  `department` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '所属部门',
  `position` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '职位',
  `role` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT 'admin' COMMENT '角色：super_admin, admin, operator',
  `admin_permissions` json NULL COMMENT '管理权限',
  `canteen_permissions` json NULL COMMENT '食堂权限（可管理的食堂ID列表）',
  `status` tinyint(1) NULL DEFAULT 1 COMMENT '状态 1-正常 0-禁用',
  `last_login_at` timestamp NULL DEFAULT NULL COMMENT '最后登录时间',
  `last_login_ip` varchar(45) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '最后登录IP',
  `login_count` int NULL DEFAULT 0 COMMENT '登录次数',
  `hire_date` date NULL DEFAULT NULL COMMENT '入职日期',
  `deleted_at` timestamp NULL DEFAULT NULL COMMENT '软删除时间',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `username`(`username` ASC) USING BTREE,
  UNIQUE INDEX `phone`(`phone` ASC) USING BTREE,
  UNIQUE INDEX `admin_id`(`admin_id` ASC) USING BTREE,
  INDEX `idx_role`(`role` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE,
  INDEX `idx_admin_users_department`(`department` ASC) USING BTREE,
  INDEX `idx_admin_users_role`(`role` ASC) USING BTREE,
  INDEX `idx_admin_users_status`(`status` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 6 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '后台管理员用户表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of admin_users
-- ----------------------------
INSERT INTO `admin_users` VALUES (5, '2200580121', '$2a$10$LedKVMU9za3Cu9lAX4OXOeA2kE11EXY7E2NM5C.n0/UD9dtCfuoFC', '2200580123', NULL, NULL, '3292113898@qq.com', NULL, '陆踩踩', NULL, NULL, NULL, NULL, NULL, 'admin', NULL, NULL, 1, '2025-08-16 10:09:27', NULL, 2, NULL, NULL, '2025-08-16 09:48:18', '2025-08-16 09:48:18');

-- ----------------------------
-- Table structure for ai_detection_stats
-- ----------------------------
DROP TABLE IF EXISTS `ai_detection_stats`;
CREATE TABLE `ai_detection_stats`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `date` date NOT NULL COMMENT '统计日期',
  `hour` int NULL DEFAULT NULL COMMENT '小时(0-23)，为空表示全天',
  `restaurant_id` bigint NULL DEFAULT NULL COMMENT '餐厅ID，为空表示全部',
  `floor_id` bigint NULL DEFAULT NULL COMMENT '楼层ID，为空表示全部',
  `camera_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '摄像头ID，为空表示全部',
  `total_detections` int NULL DEFAULT 0 COMMENT '总检测次数',
  `avg_person_count` decimal(8, 2) NULL DEFAULT 0.00 COMMENT '平均人数',
  `max_person_count` int NULL DEFAULT 0 COMMENT '最大人数',
  `min_person_count` int NULL DEFAULT 0 COMMENT '最小人数',
  `avg_usage_percentage` decimal(5, 2) NULL DEFAULT 0.00 COMMENT '平均使用率',
  `max_usage_percentage` decimal(5, 2) NULL DEFAULT 0.00 COMMENT '最大使用率',
  `avg_confidence` decimal(5, 2) NULL DEFAULT 0.00 COMMENT '平均置信度',
  `peak_time` time NULL DEFAULT NULL COMMENT '高峰时间',
  `quiet_time` time NULL DEFAULT NULL COMMENT '低峰时间',
  `busy_duration` int NULL DEFAULT 0 COMMENT '繁忙时长(分钟)',
  `free_duration` int NULL DEFAULT 0 COMMENT '空闲时长(分钟)',
  `error_count` int NULL DEFAULT 0 COMMENT '错误次数',
  `processing_time_avg` decimal(8, 2) NULL DEFAULT 0.00 COMMENT '平均处理时间(毫秒)',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_date_hour_camera`(`date` ASC, `hour` ASC, `restaurant_id` ASC, `floor_id` ASC, `camera_id` ASC) USING BTREE,
  INDEX `idx_date`(`date` ASC) USING BTREE,
  INDEX `idx_canteen_floor`(`restaurant_id` ASC, `floor_id` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = 'AI检测统计表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of ai_detection_stats
-- ----------------------------

-- ----------------------------
-- Table structure for ai_model_configs
-- ----------------------------
DROP TABLE IF EXISTS `ai_model_configs`;
CREATE TABLE `ai_model_configs`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '模型名称',
  `version` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '模型版本',
  `model_path` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '模型文件路径',
  `config_path` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '配置文件路径',
  `input_size` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '640x640' COMMENT '输入尺寸',
  `confidence_threshold` decimal(3, 2) NULL DEFAULT 0.50 COMMENT '置信度阈值',
  `nms_threshold` decimal(3, 2) NULL DEFAULT 0.60 COMMENT 'NMS阈值',
  `max_detections` int NULL DEFAULT 100 COMMENT '最大检测数量',
  `accuracy` decimal(5, 2) NULL DEFAULT NULL COMMENT '模型准确率(%)',
  `speed_ms` int NULL DEFAULT NULL COMMENT '平均处理速度(毫秒)',
  `memory_usage_mb` int NULL DEFAULT NULL COMMENT '内存使用量(MB)',
  `gpu_required` tinyint(1) NULL DEFAULT 1 COMMENT '是否需要GPU',
  `is_active` tinyint(1) NULL DEFAULT 1 COMMENT '是否启用',
  `priority` int NULL DEFAULT 1 COMMENT '优先级，数字越大优先级越高',
  `description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '模型描述',
  `training_dataset` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '训练数据集',
  `framework` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT 'PyTorch' COMMENT '深度学习框架',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_name_version`(`name` ASC, `version` ASC) USING BTREE,
  INDEX `idx_is_active`(`is_active` ASC) USING BTREE,
  INDEX `idx_priority`(`priority` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 5 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = 'AI模型配置表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of ai_model_configs
-- ----------------------------

-- ----------------------------
-- Table structure for ai_service_monitors
-- ----------------------------
DROP TABLE IF EXISTS `ai_service_monitors`;
CREATE TABLE `ai_service_monitors`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `service_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '服务名称',
  `service_version` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '服务版本',
  `host` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '主机地址',
  `port` int NOT NULL COMMENT '端口号',
  `status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT 'unknown' COMMENT '状态: online, offline, error, starting',
  `cpu_usage` decimal(5, 2) NULL DEFAULT NULL COMMENT 'CPU使用率(%)',
  `memory_usage` decimal(5, 2) NULL DEFAULT NULL COMMENT '内存使用率(%)',
  `gpu_usage` decimal(5, 2) NULL DEFAULT NULL COMMENT 'GPU使用率(%)',
  `disk_usage` decimal(5, 2) NULL DEFAULT NULL COMMENT '磁盘使用率(%)',
  `active_connections` int NULL DEFAULT 0 COMMENT '活跃连接数',
  `total_requests` bigint NULL DEFAULT 0 COMMENT '总请求数',
  `successful_requests` bigint NULL DEFAULT 0 COMMENT '成功请求数',
  `failed_requests` bigint NULL DEFAULT 0 COMMENT '失败请求数',
  `avg_response_time` decimal(8, 2) NULL DEFAULT 0.00 COMMENT '平均响应时间(毫秒)',
  `last_request_time` timestamp NULL DEFAULT NULL COMMENT '最后请求时间',
  `start_time` timestamp NULL DEFAULT NULL COMMENT '启动时间',
  `last_heartbeat` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '最后心跳时间',
  `error_message` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '错误信息',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_service_host_port`(`service_name` ASC, `host` ASC, `port` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE,
  INDEX `idx_last_heartbeat`(`last_heartbeat` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = 'AI服务监控表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of ai_service_monitors
-- ----------------------------

-- ----------------------------
-- Table structure for auto_accept_config
-- ----------------------------
DROP TABLE IF EXISTS `auto_accept_config`;
CREATE TABLE `auto_accept_config`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `window_id` bigint NOT NULL COMMENT '窗口ID',
  `enabled` tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否启用自动接单 0-禁用 1-启用',
  `default_estimated_time` int NOT NULL DEFAULT 15 COMMENT '默认预计制作时间（分钟）',
  `auto_accept_delay` int NOT NULL DEFAULT 30 COMMENT '自动接单延迟时间（秒）',
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_window_id`(`window_id` ASC) USING BTREE COMMENT '窗口ID唯一索引',
  INDEX `idx_enabled`(`enabled` ASC) USING BTREE COMMENT '启用状态索引'
) ENGINE = InnoDB AUTO_INCREMENT = 4 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '自动接单配置表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of auto_accept_config
-- ----------------------------

-- ----------------------------
-- Table structure for camera_configs
-- ----------------------------
DROP TABLE IF EXISTS `camera_configs`;
CREATE TABLE `camera_configs`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `restaurant_id` bigint NULL DEFAULT NULL COMMENT '餐厅ID',
  `floor_id` bigint NULL DEFAULT NULL COMMENT '楼层ID',
  `window_id` bigint NULL DEFAULT NULL COMMENT '窗口ID',
  `camera_code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '摄像头编码',
  `camera_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '摄像头名称',
  `camera_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT 'ip_camera' COMMENT '摄像头类型: ip_camera, usb_camera, rtsp_stream',
  `rtsp_url` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT 'RTSP流地址',
  `ip_address` varchar(45) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT 'IP地址',
  `port` int NULL DEFAULT NULL COMMENT '端口号',
  `username` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '用户名',
  `password` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '密码',
  `resolution` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '1920x1080' COMMENT '分辨率',
  `fps` int NULL DEFAULT 25 COMMENT '帧率',
  `position` json NULL COMMENT '摄像头位置信息 {x, y, z, angle}',
  `coverage_area` json NULL COMMENT '覆盖区域坐标 {points: [[x1,y1], [x2,y2], ...]}',
  `max_capacity` int NULL DEFAULT 50 COMMENT '覆盖区域最大容量',
  `detection_zones` json NULL COMMENT '检测区域配置',
  `is_enabled` tinyint(1) NULL DEFAULT 1 COMMENT '是否启用',
  `ai_detection_enabled` tinyint(1) NULL DEFAULT 0 COMMENT '是否启用AI检测',
  `detection_interval` int NULL DEFAULT 5 COMMENT '检测间隔(秒)',
  `save_images` tinyint(1) NULL DEFAULT 0 COMMENT '是否保存检测图像',
  `alert_enabled` tinyint(1) NULL DEFAULT 1 COMMENT '是否启用告警',
  `alert_threshold` int NULL DEFAULT 80 COMMENT '告警阈值(使用率%)',
  `status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT 'offline' COMMENT '状态: online, offline, error, maintenance',
  `last_heartbeat` timestamp NULL DEFAULT NULL COMMENT '最后心跳时间',
  `last_detection` timestamp NULL DEFAULT NULL COMMENT '最后检测时间',
  `error_count` int NULL DEFAULT 0 COMMENT '错误次数',
  `total_detections` bigint NULL DEFAULT 0 COMMENT '总检测次数',
  `manufacturer` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '制造商',
  `model_number` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '型号',
  `firmware_version` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '固件版本',
  `installation_date` date NULL DEFAULT NULL COMMENT '安装日期',
  `maintenance_date` date NULL DEFAULT NULL COMMENT '维护日期',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_camera_code`(`camera_code` ASC) USING BTREE,
  INDEX `idx_canteen_floor`(`restaurant_id` ASC, `floor_id` ASC) USING BTREE,
  INDEX `idx_window`(`window_id` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE,
  INDEX `idx_ai_enabled`(`ai_detection_enabled` ASC) USING BTREE,
  INDEX `idx_camera_configs_restaurant_id`(`restaurant_id` ASC) USING BTREE,
  CONSTRAINT `fk_camera_restaurant` FOREIGN KEY (`restaurant_id`) REFERENCES `restaurants` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 6 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '摄像头配置表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of camera_configs
-- ----------------------------

-- ----------------------------
-- Table structure for campus_users
-- ----------------------------
DROP TABLE IF EXISTS `campus_users`;
CREATE TABLE `campus_users`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `username` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '用户名',
  `password` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '密码',
  `nickname` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '昵称',
  `avatar` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '头像',
  `phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '手机号',
  `email` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '邮箱',
  `student_id` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '学号/工号',
  `real_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '真实姓名',
  `gender` tinyint(1) NULL DEFAULT NULL COMMENT '性别 1-男 2-女',
  `birthday` date NULL DEFAULT NULL COMMENT '生日',
  `college` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '学院/部门',
  `major` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '专业',
  `grade` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '年级',
  `id_card` varchar(18) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '身份证号',
  `user_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT 'student' COMMENT '用户类型：student, teacher',
  `balance` decimal(10, 2) NULL DEFAULT 0.00 COMMENT '账户余额',
  `points` int NULL DEFAULT 0 COMMENT '积分',
  `level` int NULL DEFAULT 1 COMMENT '用户等级',
  `exp` int NULL DEFAULT 0 COMMENT '经验值',
  `is_verified` tinyint(1) NULL DEFAULT 0 COMMENT '是否实名认证',
  `payment_password` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '支付密码',
  `invite_code` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '邀请码',
  `inviter_id` bigint NULL DEFAULT NULL COMMENT '邀请人ID',
  `device_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '设备ID',
  `push_token` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '推送token',
  `status` tinyint(1) NULL DEFAULT 1 COMMENT '状态 1-正常 0-禁用',
  `last_login_at` timestamp NULL DEFAULT NULL COMMENT '最后登录时间',
  `last_login_ip` varchar(45) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '最后登录IP',
  `login_count` int NULL DEFAULT 0 COMMENT '登录次数',
  `deleted_at` timestamp NULL DEFAULT NULL COMMENT '软删除时间',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `username`(`username` ASC) USING BTREE,
  UNIQUE INDEX `phone`(`phone` ASC) USING BTREE,
  UNIQUE INDEX `student_id`(`student_id` ASC) USING BTREE,
  UNIQUE INDEX `invite_code`(`invite_code` ASC) USING BTREE,
  INDEX `idx_user_type`(`user_type` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE,
  INDEX `idx_inviter_id`(`inviter_id` ASC) USING BTREE,
  INDEX `idx_campus_users_student_id`(`student_id` ASC) USING BTREE,
  INDEX `idx_campus_users_phone`(`phone` ASC) USING BTREE,
  INDEX `idx_campus_users_status`(`status` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 22 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '学生/教师用户表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of campus_users
-- ----------------------------
INSERT INTO `campus_users` VALUES (20, '2200580121', '$2a$10$k6JlgyLVIO1dWamgsSfrJOEDmugYcpbs4JG8j6QBjwMV5mEuRT6/u', NULL, NULL, NULL, '3292113898@qq.com', '2200580121', '529798', NULL, NULL, NULL, NULL, NULL, NULL, 'student', 500.00, 0, 1, 0, 0, NULL, NULL, NULL, NULL, NULL, 1, '2025-08-16 10:06:12', '127.0.0.1', 1, NULL, '2025-08-16 10:05:52', '2025-08-16 13:23:39');
INSERT INTO `campus_users` VALUES (21, '2200580123', '$2a$10$oDIgl.rgY.X.xhZ3y.y7f.TqpXUo7u5srIoIMiky2OpbeXjneCVXW', NULL, NULL, NULL, '3511245218@qq.com', '2200580123', 'vub', NULL, NULL, NULL, NULL, NULL, NULL, 'student', 500.00, 0, 1, 0, 0, NULL, NULL, NULL, NULL, NULL, 1, '2025-08-17 14:29:01', '127.0.0.1', 5, NULL, '2025-08-16 21:37:20', '2025-08-17 14:29:15');

-- ----------------------------
-- Table structure for cart_items
-- ----------------------------
DROP TABLE IF EXISTS `cart_items`;
CREATE TABLE `cart_items`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '购物车商品ID',
  `cart_id` bigint NOT NULL COMMENT '购物车ID',
  `dish_id` bigint NOT NULL COMMENT '菜品ID',
  `window_id` bigint NOT NULL COMMENT '窗口ID',
  `quantity` int NOT NULL DEFAULT 1 COMMENT '数量',
  `price` decimal(10, 2) NOT NULL COMMENT '单价',
  `total_price` decimal(10, 2) NOT NULL COMMENT '总价',
  `specifications` json NULL COMMENT '规格信息',
  `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '备注',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_cart_dish`(`cart_id` ASC, `dish_id` ASC) USING BTREE,
  INDEX `idx_cart_id`(`cart_id` ASC) USING BTREE,
  INDEX `idx_dish_id`(`dish_id` ASC) USING BTREE,
  INDEX `idx_window_id`(`window_id` ASC) USING BTREE,
  CONSTRAINT `fk_cart_items_cart` FOREIGN KEY (`cart_id`) REFERENCES `carts` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 44 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '购物车商品表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of cart_items
-- ----------------------------

-- ----------------------------
-- Table structure for carts
-- ----------------------------
DROP TABLE IF EXISTS `carts`;
CREATE TABLE `carts`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '购物车ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `user_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT 'campus' COMMENT '用户类型',
  `restaurant_id` bigint NOT NULL COMMENT '餐厅ID',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_user_restaurant`(`user_id` ASC, `restaurant_id` ASC) USING BTREE,
  INDEX `idx_user_id`(`user_id` ASC) USING BTREE,
  INDEX `idx_restaurant_id`(`restaurant_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 3 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '购物车主表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of carts
-- ----------------------------

-- ----------------------------
-- Table structure for chat_messages
-- ----------------------------
DROP TABLE IF EXISTS `chat_messages`;
CREATE TABLE `chat_messages`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '消息ID',
  `session_id` bigint NOT NULL COMMENT '会话ID，关联chat_sessions.id',
  `role` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '消息角色：user-用户，assistant-AI助手，system-系统',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '消息内容',
  `message_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'text' COMMENT '消息类型：text-文本，image-图片，file-文件',
  `status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'sent' COMMENT '消息状态：sending-发送中，sent-已发送，failed-发送失败',
  `sequence` int NOT NULL COMMENT '消息在会话中的顺序号',
  `thinking_time` int NULL DEFAULT 0 COMMENT 'AI思考时间（秒）',
  `error_message` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL COMMENT '错误信息（发送失败时记录）',
  `extra_data` json NULL COMMENT '扩展字段，JSON格式存储额外信息',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted_at` datetime NULL DEFAULT NULL COMMENT '逻辑删除时间，NULL表示未删除',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_session_sequence`(`session_id` ASC, `sequence` ASC) USING BTREE,
  INDEX `idx_session_id`(`session_id` ASC) USING BTREE,
  INDEX `idx_role`(`role` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE,
  INDEX `idx_sequence`(`sequence` ASC) USING BTREE,
  INDEX `idx_created_at`(`created_at` ASC) USING BTREE,
  INDEX `idx_deleted_at`(`deleted_at` ASC) USING BTREE,
  INDEX `idx_session_sequence`(`session_id` ASC, `sequence` ASC) USING BTREE,
  INDEX `idx_session_role`(`session_id` ASC, `role` ASC) USING BTREE,
  INDEX `idx_session_active`(`session_id` ASC, `deleted_at` ASC, `sequence` ASC) USING BTREE,
  CONSTRAINT `chat_messages_ibfk_1` FOREIGN KEY (`session_id`) REFERENCES `chat_sessions` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 110 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '聊天消息表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of chat_messages
-- ----------------------------

-- ----------------------------
-- Table structure for chat_sessions
-- ----------------------------
DROP TABLE IF EXISTS `chat_sessions`;
CREATE TABLE `chat_sessions`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '会话ID',
  `user_id` bigint NOT NULL COMMENT '用户ID（关联campus_users表）',
  `title` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '新的对话' COMMENT '会话标题',
  `summary` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL COMMENT '会话摘要/描述',
  `status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'active' COMMENT '会话状态：active-活跃，archived-归档',
  `last_message` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL COMMENT '最后一条消息内容（截断显示）',
  `message_count` int NOT NULL DEFAULT 0 COMMENT '消息数量统计',
  `last_active_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '最后活跃时间',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted_at` datetime NULL DEFAULT NULL COMMENT '逻辑删除时间，NULL表示未删除',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_id`(`user_id` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE,
  INDEX `idx_last_active_time`(`last_active_time` ASC) USING BTREE,
  INDEX `idx_created_at`(`created_at` ASC) USING BTREE,
  INDEX `idx_deleted_at`(`deleted_at` ASC) USING BTREE,
  INDEX `idx_user_status_active`(`user_id` ASC, `status` ASC, `last_active_time` ASC) USING BTREE,
  CONSTRAINT `fk_chat_sessions_campus_user` FOREIGN KEY (`user_id`) REFERENCES `campus_users` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 40 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '聊天会话表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of chat_sessions
-- ----------------------------

-- ----------------------------
-- Table structure for community_audit_logs
-- ----------------------------
DROP TABLE IF EXISTS `community_audit_logs`;
CREATE TABLE `community_audit_logs`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '日志ID',
  `target_type` enum('post','comment','user','report') CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '审核目标类型',
  `target_id` bigint NOT NULL COMMENT '审核目标ID',
  `action` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '操作类型',
  `old_status` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '原状态',
  `new_status` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '新状态',
  `admin_id` bigint NOT NULL COMMENT '操作管理员ID',
  `reason` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL COMMENT '操作原因',
  `remark` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL COMMENT '备注',
  `ip_address` varchar(45) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT 'IP地址',
  `user_agent` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL COMMENT '用户代理',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_target`(`target_type` ASC, `target_id` ASC) USING BTREE,
  INDEX `idx_admin_id`(`admin_id` ASC) USING BTREE,
  INDEX `idx_action`(`action` ASC) USING BTREE,
  INDEX `idx_created_at`(`created_at` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '社区审核日志表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of community_audit_logs
-- ----------------------------

-- ----------------------------
-- Table structure for community_categories
-- ----------------------------
DROP TABLE IF EXISTS `community_categories`;
CREATE TABLE `community_categories`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '分类ID',
  `name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '分类名称',
  `description` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '分类描述',
  `icon` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '分类图标',
  `color` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '#409EFF' COMMENT '分类颜色',
  `parent_id` bigint NULL DEFAULT 0 COMMENT '父分类ID，0为顶级分类',
  `sort` int NULL DEFAULT 0 COMMENT '排序权重',
  `post_count` int NULL DEFAULT 0 COMMENT '帖子数量',
  `status` tinyint(1) NULL DEFAULT 1 COMMENT '状态 1-启用 0-禁用',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_parent_id`(`parent_id` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE,
  INDEX `idx_sort`(`sort` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 6 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '社区分类表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of community_categories
-- ----------------------------

-- ----------------------------
-- Table structure for community_collections
-- ----------------------------
DROP TABLE IF EXISTS `community_collections`;
CREATE TABLE `community_collections`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '收藏ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `post_id` bigint NOT NULL COMMENT '帖子ID',
  `folder_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '默认收藏夹' COMMENT '收藏夹名称',
  `status` tinyint(1) NULL DEFAULT 1 COMMENT '收藏状态：1-收藏，0-取消收藏',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_user_post`(`user_id` ASC, `post_id` ASC) USING BTREE,
  INDEX `idx_post_id`(`post_id` ASC) USING BTREE,
  INDEX `idx_user_id`(`user_id` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE,
  CONSTRAINT `fk_community_collections_post` FOREIGN KEY (`post_id`) REFERENCES `community_posts` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `fk_community_collections_user` FOREIGN KEY (`user_id`) REFERENCES `campus_users` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 3 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '社区收藏表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of community_collections
-- ----------------------------

-- ----------------------------
-- Table structure for community_comments
-- ----------------------------
DROP TABLE IF EXISTS `community_comments`;
CREATE TABLE `community_comments`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '评论ID',
  `post_id` bigint NOT NULL COMMENT '帖子ID',
  `user_id` bigint NOT NULL COMMENT '评论用户ID',
  `identity_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT 'real' COMMENT '身份类型：real-真实身份，community-社区身份',
  `community_profile_id` bigint NULL DEFAULT NULL COMMENT '社区身份ID（当使用社区身份时）',
  `parent_id` bigint NULL DEFAULT 0 COMMENT '父评论ID，0为顶级评论',
  `reply_to_user_id` bigint NULL DEFAULT NULL COMMENT '回复的用户ID',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '评论内容',
  `content_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT 'text' COMMENT '内容类型：text-纯文本，rich-富文本',
  `images` json NULL COMMENT '图片列表',
  `like_count` int NULL DEFAULT 0 COMMENT '点赞数',
  `reply_count` int NULL DEFAULT 0 COMMENT '回复数',
  `is_anonymous` tinyint(1) NULL DEFAULT 0 COMMENT '是否匿名评论',
  `is_author_reply` tinyint(1) NULL DEFAULT 0 COMMENT '是否为作者回复',
  `level` int NULL DEFAULT 1 COMMENT '评论层级',
  `path` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '评论路径，用于快速查询子评论',
  `status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT 'normal' COMMENT '状态：normal-正常，hidden-隐藏，deleted-已删除',
  `audit_status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT 'approved' COMMENT '审核状态：pending-待审核，approved-已通过，rejected-已拒绝',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted_at` timestamp NULL DEFAULT NULL COMMENT '软删除时间',
  `audit_reason` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '审核原因',
  `audited_by` bigint NULL DEFAULT NULL COMMENT '审核人ID',
  `audited_at` timestamp NULL DEFAULT NULL COMMENT '审核时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_post_id`(`post_id` ASC) USING BTREE,
  INDEX `idx_user_id`(`user_id` ASC) USING BTREE,
  INDEX `idx_parent_id`(`parent_id` ASC) USING BTREE,
  INDEX `idx_reply_to_user_id`(`reply_to_user_id` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE,
  INDEX `idx_audit_status`(`audit_status` ASC) USING BTREE,
  INDEX `idx_created_at`(`created_at` ASC) USING BTREE,
  INDEX `idx_level`(`level` ASC) USING BTREE,
  INDEX `idx_path`(`path` ASC) USING BTREE,
  INDEX `idx_identity_type`(`identity_type` ASC) USING BTREE,
  INDEX `idx_community_profile_id`(`community_profile_id` ASC) USING BTREE,
  CONSTRAINT `fk_community_comments_post` FOREIGN KEY (`post_id`) REFERENCES `community_posts` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `fk_community_comments_profile` FOREIGN KEY (`community_profile_id`) REFERENCES `community_user_profiles` (`id`) ON DELETE SET NULL ON UPDATE RESTRICT,
  CONSTRAINT `fk_community_comments_user` FOREIGN KEY (`user_id`) REFERENCES `campus_users` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 9 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '社区评论表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of community_comments
-- ----------------------------

-- ----------------------------
-- Table structure for community_follows
-- ----------------------------
DROP TABLE IF EXISTS `community_follows`;
CREATE TABLE `community_follows`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '关注ID',
  `user_id` bigint NOT NULL COMMENT '关注者用户ID',
  `target_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '关注目标类型：user-用户，post-帖子，category-分类',
  `target_id` bigint NOT NULL COMMENT '目标ID',
  `status` tinyint(1) NULL DEFAULT 1 COMMENT '关注状态：1-关注，0-取消关注',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_user_target`(`user_id` ASC, `target_type` ASC, `target_id` ASC) USING BTREE,
  INDEX `idx_target`(`target_type` ASC, `target_id` ASC) USING BTREE,
  INDEX `idx_user_id`(`user_id` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE,
  CONSTRAINT `fk_community_follows_user` FOREIGN KEY (`user_id`) REFERENCES `campus_users` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '社区关注表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of community_follows
-- ----------------------------

-- ----------------------------
-- Table structure for community_likes
-- ----------------------------
DROP TABLE IF EXISTS `community_likes`;
CREATE TABLE `community_likes`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '点赞ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `target_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '点赞目标类型：post-帖子，comment-评论',
  `target_id` bigint NOT NULL COMMENT '目标ID',
  `status` tinyint(1) NULL DEFAULT 1 COMMENT '点赞状态：1-点赞，0-取消点赞',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_user_target`(`user_id` ASC, `target_type` ASC, `target_id` ASC) USING BTREE,
  INDEX `idx_target`(`target_type` ASC, `target_id` ASC) USING BTREE,
  INDEX `idx_user_id`(`user_id` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE,
  CONSTRAINT `fk_community_likes_user` FOREIGN KEY (`user_id`) REFERENCES `campus_users` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 4 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '社区点赞表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of community_likes
-- ----------------------------

-- ----------------------------
-- Table structure for community_posts
-- ----------------------------
DROP TABLE IF EXISTS `community_posts`;
CREATE TABLE `community_posts`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '帖子ID',
  `user_id` bigint NOT NULL COMMENT '发布用户ID',
  `identity_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT 'real' COMMENT '身份类型：real-真实身份，community-社区身份',
  `community_profile_id` bigint NULL DEFAULT NULL COMMENT '社区身份ID（当使用社区身份时）',
  `category_id` bigint NOT NULL COMMENT '分类ID',
  `title` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '帖子标题',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '帖子内容',
  `content_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT 'text' COMMENT '内容类型：text-纯文本，rich-富文本，markdown',
  `images` json NULL COMMENT '图片列表',
  `videos` json NULL COMMENT '视频列表',
  `attachments` json NULL COMMENT '附件列表',
  `tags` json NULL COMMENT '标签列表',
  `restaurant_id` bigint NULL DEFAULT NULL COMMENT '关联餐厅ID',
  `dish_id` bigint NULL DEFAULT NULL COMMENT '关联菜品ID',
  `window_id` bigint NULL DEFAULT NULL COMMENT '关联窗口ID',
  `location` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '位置信息',
  `view_count` int NULL DEFAULT 0 COMMENT '浏览次数',
  `like_count` int NULL DEFAULT 0 COMMENT '点赞数',
  `comment_count` int NULL DEFAULT 0 COMMENT '评论数',
  `share_count` int NULL DEFAULT 0 COMMENT '分享数',
  `collect_count` int NULL DEFAULT 0 COMMENT '收藏数',
  `is_top` tinyint(1) NULL DEFAULT 0 COMMENT '是否置顶',
  `is_hot` tinyint(1) NULL DEFAULT 0 COMMENT '是否热门',
  `is_essence` tinyint(1) NULL DEFAULT 0 COMMENT '是否精华',
  `is_anonymous` tinyint(1) NULL DEFAULT 0 COMMENT '是否匿名发布',
  `allow_comment` tinyint(1) NULL DEFAULT 1 COMMENT '是否允许评论',
  `status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT 'published' COMMENT '状态：draft-草稿，published-已发布，hidden-隐藏，deleted-已删除',
  `audit_status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT 'approved' COMMENT '审核状态：pending-待审核，approved-已通过，rejected-已拒绝',
  `audit_reason` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '审核原因',
  `audited_by` bigint NULL DEFAULT NULL COMMENT '审核人ID',
  `audited_at` timestamp NULL DEFAULT NULL COMMENT '审核时间',
  `last_comment_at` timestamp NULL DEFAULT NULL COMMENT '最后评论时间',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted_at` timestamp NULL DEFAULT NULL COMMENT '软删除时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_id`(`user_id` ASC) USING BTREE,
  INDEX `idx_category_id`(`category_id` ASC) USING BTREE,
  INDEX `idx_restaurant_id`(`restaurant_id` ASC) USING BTREE,
  INDEX `idx_dish_id`(`dish_id` ASC) USING BTREE,
  INDEX `idx_window_id`(`window_id` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE,
  INDEX `idx_audit_status`(`audit_status` ASC) USING BTREE,
  INDEX `idx_is_top`(`is_top` ASC) USING BTREE,
  INDEX `idx_is_hot`(`is_hot` ASC) USING BTREE,
  INDEX `idx_is_essence`(`is_essence` ASC) USING BTREE,
  INDEX `idx_created_at`(`created_at` ASC) USING BTREE,
  INDEX `idx_last_comment_at`(`last_comment_at` ASC) USING BTREE,
  INDEX `idx_like_count`(`like_count` ASC) USING BTREE,
  INDEX `idx_comment_count`(`comment_count` ASC) USING BTREE,
  INDEX `idx_identity_type`(`identity_type` ASC) USING BTREE,
  INDEX `idx_community_profile_id`(`community_profile_id` ASC) USING BTREE,
  CONSTRAINT `fk_community_posts_category` FOREIGN KEY (`category_id`) REFERENCES `community_categories` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_community_posts_profile` FOREIGN KEY (`community_profile_id`) REFERENCES `community_user_profiles` (`id`) ON DELETE SET NULL ON UPDATE RESTRICT,
  CONSTRAINT `fk_community_posts_user` FOREIGN KEY (`user_id`) REFERENCES `campus_users` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 13 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '社区帖子表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of community_posts
-- ----------------------------

-- ----------------------------
-- Table structure for community_reports
-- ----------------------------
DROP TABLE IF EXISTS `community_reports`;
CREATE TABLE `community_reports`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '举报ID',
  `reporter_id` bigint NOT NULL COMMENT '举报人ID',
  `target_type` enum('post','comment','user') CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '举报目标类型',
  `target_id` bigint NOT NULL COMMENT '举报目标ID',
  `report_type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '举报类型',
  `reason` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL COMMENT '举报原因',
  `description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL COMMENT '详细描述',
  `status` enum('pending','processing','resolved','rejected') CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'pending' COMMENT '处理状态',
  `handler_id` bigint NULL DEFAULT NULL COMMENT '处理人ID',
  `handle_time` datetime NULL DEFAULT NULL COMMENT '处理时间',
  `handle_result` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL COMMENT '处理结果',
  `evidence_urls` json NULL COMMENT '证据图片URLs',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_reporter_id`(`reporter_id` ASC) USING BTREE,
  INDEX `idx_target`(`target_type` ASC, `target_id` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE,
  INDEX `idx_created_at`(`created_at` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 3 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '社区举报表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of community_reports
-- ----------------------------

-- ----------------------------
-- Table structure for community_user_profiles
-- ----------------------------
DROP TABLE IF EXISTS `community_user_profiles`;
CREATE TABLE `community_user_profiles`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '社区身份ID',
  `user_id` bigint NOT NULL COMMENT '关联的真实用户ID',
  `community_nickname` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '社区昵称',
  `community_avatar` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '社区头像',
  `bio` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '社区个人简介',
  `personality_tags` json NULL COMMENT '个性标签',
  `background_color` varchar(7) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '#409eff' COMMENT '背景颜色',
  `is_default` tinyint(1) NULL DEFAULT 0 COMMENT '是否为默认身份',
  `is_active` tinyint(1) NULL DEFAULT 1 COMMENT '是否激活',
  `post_count` int NULL DEFAULT 0 COMMENT '发帖数量',
  `comment_count` int NULL DEFAULT 0 COMMENT '评论数量',
  `like_received_count` int NULL DEFAULT 0 COMMENT '收到的点赞数',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_user_nickname`(`user_id` ASC, `community_nickname` ASC) USING BTREE,
  INDEX `idx_user_id`(`user_id` ASC) USING BTREE,
  INDEX `idx_is_default`(`is_default` ASC) USING BTREE,
  INDEX `idx_is_active`(`is_active` ASC) USING BTREE,
  CONSTRAINT `fk_community_profiles_user` FOREIGN KEY (`user_id`) REFERENCES `campus_users` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 8 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '社区用户身份表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of community_user_profiles
-- ----------------------------

-- ----------------------------
-- Table structure for coupons
-- ----------------------------
DROP TABLE IF EXISTS `coupons`;
CREATE TABLE `coupons`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '优惠券名称',
  `type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '类型：fixed, percent, newuser, birthday',
  `description` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '优惠券描述',
  `discount_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '优惠类型：amount, percent',
  `discount_value` decimal(8, 2) NOT NULL COMMENT '优惠值',
  `min_amount` decimal(8, 2) NULL DEFAULT 0.00 COMMENT '最低消费金额',
  `max_discount` decimal(8, 2) NULL DEFAULT NULL COMMENT '最大优惠金额',
  `total_count` int NULL DEFAULT 0 COMMENT '发行总数 0-无限制',
  `used_count` int NULL DEFAULT 0 COMMENT '已使用数量',
  `per_user_limit` int NULL DEFAULT 1 COMMENT '每用户限领数量',
  `valid_days` int NULL DEFAULT 30 COMMENT '有效天数',
  `start_time` datetime NULL DEFAULT NULL COMMENT '开始时间',
  `end_time` datetime NULL DEFAULT NULL COMMENT '结束时间',
  `applicable_canteens` json NULL COMMENT '适用食堂',
  `applicable_categories` json NULL COMMENT '适用分类',
  `status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT 'active' COMMENT '状态：active, inactive, expired',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_type`(`type` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE,
  INDEX `idx_start_end_time`(`start_time` ASC, `end_time` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '优惠券表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of coupons
-- ----------------------------

-- ----------------------------
-- Table structure for current_menu_config
-- ----------------------------
DROP TABLE IF EXISTS `current_menu_config`;
CREATE TABLE `current_menu_config`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `restaurant_id` bigint NOT NULL COMMENT '餐厅ID',
  `window_id` bigint NOT NULL COMMENT '窗口ID',
  `dish_id` bigint NOT NULL COMMENT '菜品ID',
  `meal_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '餐次类型：breakfast, lunch, dinner, snack',
  `config_date` date NOT NULL COMMENT '配置日期',
  `display_order` int NULL DEFAULT 0 COMMENT '显示顺序',
  `is_active` tinyint(1) NULL DEFAULT 1 COMMENT '是否启用 1-启用 0-禁用',
  `special_price` decimal(8, 2) NULL DEFAULT NULL COMMENT '特殊价格(如果为空则使用菜品原价)',
  `daily_limit` int NULL DEFAULT NULL COMMENT '每日限量(如果为空则不限量)',
  `current_sold` int NULL DEFAULT 0 COMMENT '当日已售数量',
  `start_time` time NULL DEFAULT NULL COMMENT '开始供应时间',
  `end_time` time NULL DEFAULT NULL COMMENT '结束供应时间',
  `is_recommended` tinyint(1) NULL DEFAULT 0 COMMENT '是否推荐 1-推荐 0-不推荐',
  `tags` json NULL COMMENT '菜品标签，如：热销、新品、特价等',
  `config_notes` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '配置备注',
  `created_by` bigint NULL DEFAULT NULL COMMENT '创建人ID',
  `updated_by` bigint NULL DEFAULT NULL COMMENT '更新人ID',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_restaurant_window_dish_meal_date`(`restaurant_id` ASC, `window_id` ASC, `dish_id` ASC, `meal_type` ASC, `config_date` ASC) USING BTREE,
  INDEX `idx_restaurant_window`(`restaurant_id` ASC, `window_id` ASC) USING BTREE,
  INDEX `idx_dish_id`(`dish_id` ASC) USING BTREE,
  INDEX `idx_meal_type`(`meal_type` ASC) USING BTREE,
  INDEX `idx_config_date`(`config_date` ASC) USING BTREE,
  INDEX `idx_is_active`(`is_active` ASC) USING BTREE,
  INDEX `idx_is_recommended`(`is_recommended` ASC) USING BTREE,
  INDEX `fk_current_menu_window`(`window_id` ASC) USING BTREE,
  INDEX `idx_current_menu_active_date`(`is_active` ASC, `config_date` ASC) USING BTREE,
  CONSTRAINT `fk_current_menu_dish` FOREIGN KEY (`dish_id`) REFERENCES `dishes` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `fk_current_menu_restaurant` FOREIGN KEY (`restaurant_id`) REFERENCES `restaurants` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `fk_current_menu_window` FOREIGN KEY (`window_id`) REFERENCES `windows` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '当前菜单配置表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of current_menu_config
-- ----------------------------

-- ----------------------------
-- Table structure for current_menus
-- ----------------------------
DROP TABLE IF EXISTS `current_menus`;
CREATE TABLE `current_menus`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `restaurant_id` bigint NOT NULL COMMENT '餐厅ID',
  `window_id` bigint NOT NULL COMMENT '窗口ID',
  `name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '菜单名称',
  `date` date NOT NULL COMMENT '菜单日期',
  `meal_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '餐次：breakfast, lunch, dinner, snack',
  `dishes` json NOT NULL COMMENT '菜品列表 - 包含菜品完整信息',
  `total_dishes` int NULL DEFAULT 0 COMMENT '菜品总数',
  `total_price` decimal(10, 2) NULL DEFAULT 0.00 COMMENT '菜品总价值',
  `avg_price` decimal(8, 2) NULL DEFAULT 0.00 COMMENT '平均价格',
  `is_active` tinyint(1) NULL DEFAULT 1 COMMENT '是否激活显示给学生',
  `display_order` int NULL DEFAULT 0 COMMENT '显示顺序',
  `effective_time` timestamp NULL DEFAULT NULL COMMENT '生效时间',
  `expire_time` timestamp NULL DEFAULT NULL COMMENT '过期时间',
  `created_by` bigint NULL DEFAULT NULL COMMENT '创建人员工ID',
  `updated_by` bigint NULL DEFAULT NULL COMMENT '最后更新人员工ID',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_window_date_meal`(`window_id` ASC, `date` ASC, `meal_type` ASC) USING BTREE COMMENT '每个窗口每个餐次每天只能有一个当前菜单',
  INDEX `idx_restaurant_date`(`restaurant_id` ASC, `date` ASC) USING BTREE,
  INDEX `idx_window_active`(`window_id` ASC, `is_active` ASC) USING BTREE,
  INDEX `idx_meal_type`(`meal_type` ASC) USING BTREE,
  INDEX `idx_effective_time`(`effective_time` ASC) USING BTREE,
  CONSTRAINT `fk_current_menus_restaurant` FOREIGN KEY (`restaurant_id`) REFERENCES `restaurants` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `fk_current_menus_window` FOREIGN KEY (`window_id`) REFERENCES `windows` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '当前菜单表 - 存储当前对学生展示的菜单' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of current_menus
-- ----------------------------

-- ----------------------------
-- Table structure for dish_categories
-- ----------------------------
DROP TABLE IF EXISTS `dish_categories`;
CREATE TABLE `dish_categories`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '分类名称',
  `parent_id` bigint NULL DEFAULT 0 COMMENT '父分类ID，0为顶级分类',
  `icon` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '分类图标',
  `description` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '分类描述',
  `image` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '分类图片',
  `sort` int NULL DEFAULT 0 COMMENT '排序',
  `status` tinyint(1) NULL DEFAULT 1 COMMENT '状态 1-启用 0-禁用',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_parent_id`(`parent_id` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 17 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '菜品分类表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of dish_categories
-- ----------------------------
INSERT INTO `dish_categories` VALUES (13, '大荤', 0, NULL, NULL, NULL, 0, 1, '2025-08-16 09:45:38', '2025-08-16 09:45:38');
INSERT INTO `dish_categories` VALUES (14, '汤品', 0, NULL, NULL, NULL, 0, 1, '2025-08-16 10:58:32', '2025-08-16 10:58:32');
INSERT INTO `dish_categories` VALUES (15, '饮品', 0, NULL, NULL, NULL, 0, 1, '2025-08-16 10:58:51', '2025-08-16 10:58:51');
INSERT INTO `dish_categories` VALUES (16, '水果', 0, NULL, NULL, NULL, 0, 1, '2025-08-16 11:52:08', '2025-08-16 11:52:08');

-- ----------------------------
-- Table structure for dishes
-- ----------------------------
DROP TABLE IF EXISTS `dishes`;
CREATE TABLE `dishes`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '菜品名称',
  `code` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '菜品编码',
  `description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '菜品描述',
  `price` decimal(8, 2) NOT NULL COMMENT '现价',
  `original_price` decimal(8, 2) NULL DEFAULT NULL COMMENT '原价',
  `cost_price` decimal(8, 2) NULL DEFAULT NULL COMMENT '成本价',
  `image` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '主图',
  `images` json NULL COMMENT '图片列表',
  `category_id` bigint NOT NULL COMMENT '分类ID',
  `main_window_id` bigint NOT NULL COMMENT '主要窗口ID',
  `restaurant_id` bigint NOT NULL COMMENT '餐厅ID',
  `unit` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '份' COMMENT '单位',
  `rating` decimal(3, 2) NULL DEFAULT 0.00 COMMENT '评分',
  `rating_count` int NULL DEFAULT 0 COMMENT '评分人数',
  `sales_count` int NULL DEFAULT 0 COMMENT '销量',
  `stock` int NULL DEFAULT 0 COMMENT '库存',
  `daily_stock` int NULL DEFAULT 0 COMMENT '每日库存',
  `warning_stock` int NULL DEFAULT 10 COMMENT '库存预警值',
  `status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT 'available' COMMENT '状态：available, unavailable, discontinued',
  `tags` json NULL COMMENT '标签',
  `specifications` json NULL COMMENT '规格选项',
  `nutrition` json NULL COMMENT '营养信息',
  `allergens` json NULL COMMENT '过敏原信息',
  `calories` int NULL DEFAULT NULL COMMENT '卡路里',
  `cooking_time` int NULL DEFAULT 0 COMMENT '制作时间(分钟)',
  `preparation_time` int NULL DEFAULT 0 COMMENT '准备时间(分钟)',
  `is_recommended` tinyint(1) NULL DEFAULT 0 COMMENT '是否推荐',
  `is_new` tinyint(1) NULL DEFAULT 0 COMMENT '是否新品',
  `is_hot` tinyint(1) NULL DEFAULT 0 COMMENT '是否热销',
  `is_spicy` tinyint(1) NULL DEFAULT 0 COMMENT '是否辣',
  `spicy_level` tinyint(1) NULL DEFAULT 0 COMMENT '辣度等级 0-不辣 1-微辣 2-中辣 3-重辣',
  `sort` int NULL DEFAULT 0 COMMENT '排序',
  `deleted_at` timestamp NULL DEFAULT NULL COMMENT '软删除时间',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_code`(`code` ASC) USING BTREE,
  INDEX `idx_category`(`category_id` ASC) USING BTREE,
  INDEX `idx_main_window`(`main_window_id` ASC) USING BTREE,
  INDEX `idx_canteen`(`restaurant_id` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE,
  INDEX `idx_price`(`price` ASC) USING BTREE,
  INDEX `idx_rating`(`rating` ASC) USING BTREE,
  INDEX `idx_dishes_restaurant_id`(`restaurant_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 83 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '菜品表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of dishes
-- ----------------------------
INSERT INTO `dishes` VALUES (79, '777', NULL, '好吃', 3.00, NULL, NULL, 'http://60.205.136.133:9000/guet/admin/dishes/images/777_20250816_094533_820579f4.jpg', NULL, 13, 1, 1, '份', 0.00, 0, 0, 100, 0, 10, 'available', NULL, NULL, NULL, NULL, NULL, 0, 0, 0, 0, 0, 0, 0, 0, NULL, '2025-08-16 09:45:38', '2025-08-16 09:45:38');
INSERT INTO `dishes` VALUES (80, '马嘉祺', NULL, '马嘉祺', 5.00, NULL, NULL, 'http://60.205.136.133:9000/guet/admin/dishes/images/马嘉祺_20250816_105826_74827c46.jpg', NULL, 14, 1, 1, '份', 0.00, 0, 0, 100, 0, 10, 'available', NULL, NULL, NULL, NULL, NULL, 0, 0, 0, 0, 0, 0, 0, 0, NULL, '2025-08-16 10:58:32', '2025-08-16 10:58:32');
INSERT INTO `dishes` VALUES (81, '珍珠奶茶', NULL, '珍珠奶茶', 6.00, NULL, NULL, 'http://60.205.136.133:9000/guet/admin/dishes/images/2222_20250816_105844_b696c26e.jpg', NULL, 15, 1, 1, '份', 0.00, 0, 0, 100, 0, 10, 'available', NULL, NULL, NULL, NULL, NULL, 0, 0, 0, 0, 0, 0, 0, 0, NULL, '2025-08-16 10:58:51', '2025-08-16 10:58:51');
INSERT INTO `dishes` VALUES (82, '哈密瓜', NULL, '哈机密专属', 4.00, NULL, NULL, 'http://60.205.136.133:9000/guet/admin/dishes/images/哈密瓜_20250816_115158_7a0cf71a.jpg', NULL, 16, 1, 1, '份', 0.00, 0, 0, 100, 0, 10, 'available', NULL, NULL, NULL, NULL, NULL, 0, 0, 0, 0, 0, 0, 0, 0, NULL, '2025-08-16 11:52:08', '2025-08-16 11:52:08');

-- ----------------------------
-- Table structure for exchange_codes
-- ----------------------------
DROP TABLE IF EXISTS `exchange_codes`;
CREATE TABLE `exchange_codes`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `code` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '兑换码',
  `record_id` bigint NOT NULL COMMENT '兑换记录ID',
  `qr_code_url` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '二维码链接',
  `verification_count` int NOT NULL DEFAULT 0 COMMENT '验证次数',
  `last_verified_at` timestamp NULL DEFAULT NULL COMMENT '最后验证时间',
  `last_verified_ip` varchar(45) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '最后验证IP',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_code`(`code` ASC) USING BTREE,
  UNIQUE INDEX `uk_record_id`(`record_id` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '兑换码管理表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of exchange_codes
-- ----------------------------

-- ----------------------------
-- Table structure for exchange_item_locations
-- ----------------------------
DROP TABLE IF EXISTS `exchange_item_locations`;
CREATE TABLE `exchange_item_locations`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `item_id` bigint NOT NULL COMMENT '兑换物品ID',
  `location_id` bigint NOT NULL COMMENT '兑换地点ID',
  `is_default` tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否为默认地点',
  `stock_limit` int NULL DEFAULT NULL COMMENT '该地点库存限制',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_item_location`(`item_id` ASC, `location_id` ASC) USING BTREE,
  INDEX `idx_item_id`(`item_id` ASC) USING BTREE,
  INDEX `idx_location_id`(`location_id` ASC) USING BTREE,
  INDEX `idx_is_default`(`is_default` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 11 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '兑换物品地点关联表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of exchange_item_locations
-- ----------------------------

-- ----------------------------
-- Table structure for exchange_items
-- ----------------------------
DROP TABLE IF EXISTS `exchange_items`;
CREATE TABLE `exchange_items`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '物品名称',
  `code` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '物品编码',
  `description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '物品描述',
  `category` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '分类：memorial(纪念品), study(学习用品), life(生活用品), digital(数码配件)',
  `points_required` int NOT NULL COMMENT '所需积分',
  `original_price` decimal(8, 2) NULL DEFAULT NULL COMMENT '市场价格',
  `image` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '主图',
  `images` json NULL COMMENT '图片列表',
  `stock` int NOT NULL DEFAULT 0 COMMENT '库存数量',
  `sales_count` int NOT NULL DEFAULT 0 COMMENT '兑换次数',
  `brand` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '品牌',
  `specifications` json NULL COMMENT '规格参数',
  `weight` decimal(8, 2) NULL DEFAULT NULL COMMENT '重量(g)',
  `tags` json NULL COMMENT '标签',
  `is_featured` tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否精选推荐',
  `is_new` tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否新品',
  `is_hot` tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否热门',
  `sort` int NOT NULL DEFAULT 0 COMMENT '排序',
  `status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT 'active' COMMENT '状态：active, inactive, sold_out',
  `valid_days` int NOT NULL DEFAULT 30 COMMENT '兑换码有效天数',
  `exchange_location` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '食堂服务台' COMMENT '兑换地点',
  `default_location_id` bigint NULL DEFAULT NULL COMMENT '默认兑换地点ID',
  `remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '备注说明',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_code`(`code` ASC) USING BTREE,
  INDEX `idx_category`(`category` ASC) USING BTREE,
  INDEX `idx_points`(`points_required` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE,
  INDEX `idx_sort`(`sort` ASC) USING BTREE,
  INDEX `idx_default_location_id`(`default_location_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 11 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = 'GUET特色兑换物品表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of exchange_items
-- ----------------------------

-- ----------------------------
-- Table structure for exchange_locations
-- ----------------------------
DROP TABLE IF EXISTS `exchange_locations`;
CREATE TABLE `exchange_locations`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '地点名称',
  `code` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '地点编码',
  `address` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '详细地址',
  `contact_person` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '联系人',
  `contact_phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '联系电话',
  `working_hours` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '工作时间',
  `location_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT 'canteen' COMMENT '地点类型',
  `canteen_id` bigint NULL DEFAULT NULL COMMENT '关联食堂ID',
  `capacity` int NOT NULL DEFAULT 100 COMMENT '日处理能力',
  `longitude` decimal(10, 6) NULL DEFAULT NULL COMMENT '经度',
  `latitude` decimal(10, 6) NULL DEFAULT NULL COMMENT '纬度',
  `description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '地点描述',
  `notice` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '领取须知',
  `sort` int NOT NULL DEFAULT 0 COMMENT '排序权重',
  `status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT 'active' COMMENT '状态',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_code`(`code` ASC) USING BTREE,
  INDEX `idx_type`(`location_type` ASC) USING BTREE,
  INDEX `idx_canteen_id`(`canteen_id` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE,
  INDEX `idx_sort`(`sort` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 6 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '兑换地点管理表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of exchange_locations
-- ----------------------------

-- ----------------------------
-- Table structure for exchange_records
-- ----------------------------
DROP TABLE IF EXISTS `exchange_records`;
CREATE TABLE `exchange_records`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `item_id` bigint NOT NULL COMMENT '兑换物品ID',
  `quantity` int NOT NULL DEFAULT 1 COMMENT '兑换数量',
  `points_used` int NOT NULL COMMENT '消耗积分',
  `exchange_code` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '兑换码',
  `status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT 'pending' COMMENT '状态：pending(待领取), claimed(已领取), expired(已过期), cancelled(已取消)',
  `generated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '生成时间',
  `expires_at` timestamp NOT NULL COMMENT '过期时间',
  `claimed_at` timestamp NULL DEFAULT NULL COMMENT '领取时间',
  `claim_location` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '领取地点',
  `claim_location_id` bigint NULL DEFAULT NULL COMMENT '领取地点ID',
  `claim_staff_id` bigint NULL DEFAULT NULL COMMENT '确认工作人员ID',
  `remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '备注',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_exchange_code`(`exchange_code` ASC) USING BTREE,
  INDEX `idx_user_id`(`user_id` ASC) USING BTREE,
  INDEX `idx_item_id`(`item_id` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE,
  INDEX `idx_expires_at`(`expires_at` ASC) USING BTREE,
  INDEX `idx_claim_location_id`(`claim_location_id` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '积分兑换记录表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of exchange_records
-- ----------------------------

-- ----------------------------
-- Table structure for material_records
-- ----------------------------
DROP TABLE IF EXISTS `material_records`;
CREATE TABLE `material_records`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `material_id` bigint NOT NULL COMMENT '物料ID',
  `restaurant_id` bigint NULL DEFAULT NULL,
  `type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '类型：in, out, transfer, loss, adjust',
  `quantity` decimal(10, 2) NOT NULL COMMENT '数量',
  `unit_price` decimal(8, 2) NULL DEFAULT NULL COMMENT '单价',
  `total_amount` decimal(10, 2) NULL DEFAULT NULL COMMENT '总金额',
  `reason` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '操作原因',
  `related_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '关联类型：purchase, production, waste',
  `related_id` bigint NULL DEFAULT NULL COMMENT '关联ID',
  `stock_before` decimal(10, 2) NOT NULL COMMENT '操作前库存',
  `stock_after` decimal(10, 2) NOT NULL COMMENT '操作后库存',
  `operator_id` bigint NULL DEFAULT NULL COMMENT '操作员ID',
  `remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '备注',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_material`(`material_id` ASC) USING BTREE,
  INDEX `idx_canteen`(`restaurant_id` ASC) USING BTREE,
  INDEX `idx_type`(`type` ASC) USING BTREE,
  INDEX `idx_created_at`(`created_at` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 19 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '库存记录表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of material_records
-- ----------------------------

-- ----------------------------
-- Table structure for materials
-- ----------------------------
DROP TABLE IF EXISTS `materials`;
CREATE TABLE `materials`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `restaurant_id` bigint NOT NULL COMMENT '餐厅ID',
  `name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '物料名称',
  `code` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '物料编码',
  `category` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '物料分类',
  `unit` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '计量单位',
  `current_stock` decimal(10, 2) NULL DEFAULT 0.00 COMMENT '当前库存',
  `min_stock` decimal(10, 2) NULL DEFAULT 0.00 COMMENT '最小库存',
  `max_stock` decimal(10, 2) NULL DEFAULT 0.00 COMMENT '最大库存',
  `unit_price` decimal(8, 2) NULL DEFAULT 0.00 COMMENT '单价',
  `supplier` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '供应商',
  `supplier_contact` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '供应商联系方式',
  `shelf_life` int NULL DEFAULT NULL COMMENT '保质期(天)',
  `storage_conditions` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '储存条件',
  `status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT 'active' COMMENT '状态：active, inactive, discontinued',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_restaurant_code`(`restaurant_id` ASC, `code` ASC) USING BTREE,
  INDEX `idx_category`(`category` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE,
  INDEX `idx_restaurant`(`restaurant_id` ASC) USING BTREE,
  CONSTRAINT `fk_materials_restaurant` FOREIGN KEY (`restaurant_id`) REFERENCES `restaurants` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 21 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '物料管理表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of materials
-- ----------------------------

-- ----------------------------
-- Table structure for menu_backup_config
-- ----------------------------
DROP TABLE IF EXISTS `menu_backup_config`;
CREATE TABLE `menu_backup_config`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `restaurant_id` bigint NOT NULL COMMENT '餐厅ID',
  `window_id` bigint NULL DEFAULT NULL COMMENT '窗口ID',
  `dish_id` bigint NOT NULL COMMENT '菜品ID',
  `meal_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '餐次类型：breakfast午餐,lunch午餐,dinner晚餐,snack小食',
  `backup_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '备用菜单名称',
  `display_order` int NULL DEFAULT 0 COMMENT '显示顺序',
  `is_active` tinyint(1) NULL DEFAULT 1 COMMENT '是否激活',
  `backup_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT 'manual' COMMENT '备用类型：manual手动,auto自动,scheduled定时',
  `apply_conditions` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '应用条件JSON',
  `special_price` decimal(8, 2) NULL DEFAULT NULL COMMENT '特殊价格',
  `daily_limit` int NULL DEFAULT NULL COMMENT '每日限量',
  `priority_level` int NULL DEFAULT 0 COMMENT '优先级：数值越高优先级越高',
  `auto_apply` tinyint(1) NULL DEFAULT 0 COMMENT '是否自动应用',
  `valid_from` date NULL DEFAULT NULL COMMENT '生效开始日期',
  `valid_to` date NULL DEFAULT NULL COMMENT '生效结束日期',
  `tags` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '标签',
  `backup_notes` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '备注信息',
  `created_by` bigint NULL DEFAULT NULL COMMENT '创建人',
  `updated_by` bigint NULL DEFAULT NULL COMMENT '更新人',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_restaurant_window`(`restaurant_id` ASC, `window_id` ASC) USING BTREE,
  INDEX `idx_dish_id`(`dish_id` ASC) USING BTREE,
  INDEX `idx_meal_type`(`meal_type` ASC) USING BTREE,
  INDEX `idx_is_active`(`is_active` ASC) USING BTREE,
  INDEX `idx_valid_date`(`valid_from` ASC, `valid_to` ASC) USING BTREE,
  INDEX `idx_priority`(`priority_level` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 8 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '备用菜单配置表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of menu_backup_config
-- ----------------------------

-- ----------------------------
-- Table structure for menu_config_log
-- ----------------------------
DROP TABLE IF EXISTS `menu_config_log`;
CREATE TABLE `menu_config_log`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `operation_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '操作类型：add, update, delete, switch, activate, deactivate',
  `config_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '配置类型：current, backup',
  `config_id` bigint NOT NULL COMMENT '配置记录ID',
  `restaurant_id` bigint NOT NULL COMMENT '餐厅ID',
  `window_id` bigint NOT NULL COMMENT '窗口ID',
  `dish_id` bigint NOT NULL COMMENT '菜品ID',
  `old_data` json NULL COMMENT '操作前数据',
  `new_data` json NULL COMMENT '操作后数据',
  `operation_reason` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '操作原因',
  `operator_id` bigint NOT NULL COMMENT '操作人ID',
  `operation_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_config_type_id`(`config_type` ASC, `config_id` ASC) USING BTREE,
  INDEX `idx_restaurant_window`(`restaurant_id` ASC, `window_id` ASC) USING BTREE,
  INDEX `idx_dish_id`(`dish_id` ASC) USING BTREE,
  INDEX `idx_operator`(`operator_id` ASC) USING BTREE,
  INDEX `idx_operation_time`(`operation_time` ASC) USING BTREE,
  INDEX `idx_operation_type`(`operation_type` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '菜单配置操作日志表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of menu_config_log
-- ----------------------------

-- ----------------------------
-- Table structure for menu_current
-- ----------------------------
DROP TABLE IF EXISTS `menu_current`;
CREATE TABLE `menu_current`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `restaurant_id` bigint NOT NULL COMMENT '餐厅ID',
  `window_id` bigint NULL DEFAULT NULL COMMENT '窗口ID',
  `dish_id` bigint NOT NULL COMMENT '菜品ID',
  `meal_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '餐次类型：breakfast早餐,lunch午餐,dinner晚餐,snack小食',
  `menu_date` date NOT NULL COMMENT '菜单日期',
  `display_order` int NULL DEFAULT 0 COMMENT '显示顺序',
  `special_price` decimal(8, 2) NULL DEFAULT NULL COMMENT '特殊价格（覆盖菜品原价）',
  `daily_limit` int NULL DEFAULT NULL COMMENT '当日限量',
  `current_stock` int NULL DEFAULT 0 COMMENT '当前库存',
  `is_available` tinyint(1) NULL DEFAULT 1 COMMENT '是否可用',
  `is_recommended` tinyint(1) NULL DEFAULT 0 COMMENT '是否推荐',
  `promotion_info` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '促销信息',
  `tags` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '标签',
  `notes` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '备注',
  `source_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT 'manual' COMMENT '来源类型：manual手动,backup备用菜单,template模板',
  `source_id` bigint NULL DEFAULT NULL COMMENT '来源ID（对应menu_backup_config.id或template.id）',
  `created_by` bigint NULL DEFAULT NULL COMMENT '创建人',
  `updated_by` bigint NULL DEFAULT NULL COMMENT '更新人',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_window_dish_date_meal`(`window_id` ASC, `dish_id` ASC, `menu_date` ASC, `meal_type` ASC) USING BTREE,
  INDEX `idx_restaurant_window`(`restaurant_id` ASC, `window_id` ASC) USING BTREE,
  INDEX `idx_dish_id`(`dish_id` ASC) USING BTREE,
  INDEX `idx_menu_date`(`menu_date` ASC) USING BTREE,
  INDEX `idx_meal_type`(`meal_type` ASC) USING BTREE,
  INDEX `idx_is_available`(`is_available` ASC) USING BTREE,
  INDEX `idx_source`(`source_type` ASC, `source_id` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '当前菜单表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of menu_current
-- ----------------------------

-- ----------------------------
-- Table structure for menu_current_config
-- ----------------------------
DROP TABLE IF EXISTS `menu_current_config`;
CREATE TABLE `menu_current_config`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `restaurant_id` bigint NOT NULL COMMENT '餐厅ID',
  `window_id` bigint NULL DEFAULT NULL COMMENT '窗口ID',
  `dish_id` bigint NOT NULL COMMENT '菜品ID',
  `meal_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '餐次类型：breakfast早餐,lunch午餐,dinner晚餐,snack小食',
  `config_date` date NOT NULL COMMENT '配置日期',
  `display_order` int NULL DEFAULT 0 COMMENT '显示顺序',
  `is_available` tinyint(1) NULL DEFAULT 1 COMMENT '是否可用/上架',
  `is_recommended` tinyint(1) NULL DEFAULT 0 COMMENT '是否推荐',
  `is_hot` tinyint(1) NULL DEFAULT 0 COMMENT '是否热销',
  `is_new` tinyint(1) NULL DEFAULT 0 COMMENT '是否新品',
  `special_price` decimal(8, 2) NULL DEFAULT NULL COMMENT '特殊价格（覆盖菜品原价）',
  `daily_limit` int NULL DEFAULT NULL COMMENT '当日限量',
  `current_stock` int NULL DEFAULT 0 COMMENT '当前库存',
  `sold_count` int NULL DEFAULT 0 COMMENT '售出数量',
  `promotion_info` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '促销信息',
  `tags` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '标签',
  `notes` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '备注',
  `config_source` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT 'manual' COMMENT '配置来源：manual手动,backup备用菜单,template模板,auto自动',
  `source_config_id` bigint NULL DEFAULT NULL COMMENT '来源配置ID（如备用菜单配置ID或模板ID）',
  `start_time` datetime NULL DEFAULT NULL COMMENT '生效开始时间',
  `end_time` datetime NULL DEFAULT NULL COMMENT '生效结束时间',
  `config_status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT 'active' COMMENT '配置状态：active活跃,inactive非活跃,expired过期',
  `created_by` bigint NULL DEFAULT NULL COMMENT '创建人',
  `updated_by` bigint NULL DEFAULT NULL COMMENT '更新人',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_window_dish_date_meal`(`window_id` ASC, `dish_id` ASC, `config_date` ASC, `meal_type` ASC) USING BTREE,
  INDEX `idx_restaurant_window`(`restaurant_id` ASC, `window_id` ASC) USING BTREE,
  INDEX `idx_dish_id`(`dish_id` ASC) USING BTREE,
  INDEX `idx_config_date`(`config_date` ASC) USING BTREE,
  INDEX `idx_meal_type`(`meal_type` ASC) USING BTREE,
  INDEX `idx_is_available`(`is_available` ASC) USING BTREE,
  INDEX `idx_config_status`(`config_status` ASC) USING BTREE,
  INDEX `idx_source`(`config_source` ASC, `source_config_id` ASC) USING BTREE,
  INDEX `idx_time_range`(`start_time` ASC, `end_time` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '当前菜单配置表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of menu_current_config
-- ----------------------------

-- ----------------------------
-- Table structure for menu_dishes
-- ----------------------------
DROP TABLE IF EXISTS `menu_dishes`;
CREATE TABLE `menu_dishes`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `menu_id` bigint NOT NULL COMMENT '菜单ID',
  `dish_id` bigint NOT NULL COMMENT '菜品ID',
  `menu_price` decimal(8, 2) NULL DEFAULT NULL COMMENT '菜单中的价格（可覆盖原价格）',
  `sort_order` int NULL DEFAULT 0 COMMENT '菜品在菜单中的排序',
  `dish_status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT 'available' COMMENT '菜品在此菜单中的状态：available, unavailable, sold_out',
  `notes` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '备注信息',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_menu_dish`(`menu_id` ASC, `dish_id` ASC) USING BTREE COMMENT '同一菜单中不能有重复菜品',
  INDEX `idx_menu_id`(`menu_id` ASC) USING BTREE,
  INDEX `idx_dish_id`(`dish_id` ASC) USING BTREE,
  INDEX `idx_sort_order`(`sort_order` ASC) USING BTREE,
  CONSTRAINT `fk_menu_dishes_dish` FOREIGN KEY (`dish_id`) REFERENCES `dishes` (`id`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `fk_menu_dishes_menu` FOREIGN KEY (`menu_id`) REFERENCES `menus` (`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '菜单菜品关联表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of menu_dishes
-- ----------------------------

-- ----------------------------
-- Table structure for menu_switch_logs
-- ----------------------------
DROP TABLE IF EXISTS `menu_switch_logs`;
CREATE TABLE `menu_switch_logs`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `restaurant_id` bigint NOT NULL COMMENT '餐厅ID',
  `window_id` bigint NOT NULL COMMENT '窗口ID',
  `date` date NOT NULL COMMENT '菜单日期',
  `meal_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '餐次类型',
  `old_menu_id` bigint NULL DEFAULT NULL COMMENT '原上架菜单ID',
  `new_menu_id` bigint NULL DEFAULT NULL COMMENT '新上架菜单ID',
  `switch_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '切换类型：activate=上架，deactivate=下架，switch=切换',
  `operator_id` bigint NULL DEFAULT NULL COMMENT '操作员ID',
  `operator_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '操作员姓名',
  `switch_reason` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '切换原因',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_window_date`(`window_id` ASC, `date` ASC) USING BTREE,
  INDEX `idx_restaurant_date`(`restaurant_id` ASC, `date` ASC) USING BTREE,
  INDEX `idx_meal_type`(`meal_type` ASC) USING BTREE,
  INDEX `idx_operator`(`operator_id` ASC) USING BTREE,
  CONSTRAINT `fk_menu_switch_logs_restaurant` FOREIGN KEY (`restaurant_id`) REFERENCES `restaurants` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `fk_menu_switch_logs_window` FOREIGN KEY (`window_id`) REFERENCES `windows` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '菜单切换日志表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of menu_switch_logs
-- ----------------------------

-- ----------------------------
-- Table structure for menu_templates
-- ----------------------------
DROP TABLE IF EXISTS `menu_templates`;
CREATE TABLE `menu_templates`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '模板名称',
  `description` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '模板描述',
  `window_id` bigint NULL DEFAULT NULL COMMENT '适用窗口ID，NULL表示通用模板',
  `meal_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '适用餐次',
  `dishes` json NOT NULL COMMENT '菜品列表模板',
  `is_default` tinyint(1) NULL DEFAULT 0 COMMENT '是否为默认模板',
  `usage_count` int NULL DEFAULT 0 COMMENT '使用次数',
  `created_by` bigint NULL DEFAULT NULL COMMENT '创建人',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_window`(`window_id` ASC) USING BTREE,
  INDEX `idx_meal_type`(`meal_type` ASC) USING BTREE,
  INDEX `idx_is_default`(`is_default` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 4 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '菜单模板表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of menu_templates
-- ----------------------------

-- ----------------------------
-- Table structure for menus
-- ----------------------------
DROP TABLE IF EXISTS `menus`;
CREATE TABLE `menus`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `restaurant_id` bigint NOT NULL COMMENT '餐厅ID',
  `window_id` bigint NULL DEFAULT NULL COMMENT '窗口ID',
  `name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '菜单名称',
  `template_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '菜单模板名称',
  `version` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT 'v1.0' COMMENT '菜单版本',
  `date` date NOT NULL COMMENT '菜单日期',
  `meal_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '餐次：breakfast, lunch, dinner, snack',
  `dishes` json NOT NULL COMMENT '菜品列表',
  `total_dishes` int NULL DEFAULT 0 COMMENT '菜品总数',
  `avg_price` decimal(8, 2) NULL DEFAULT 0.00 COMMENT '平均价格',
  `status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT 'draft' COMMENT '状态：draft, published, archived',
  `is_active` tinyint(1) NOT NULL DEFAULT 0 COMMENT '菜单状态：0=待上架，1=已上架，2=已下架，3=已删除',
  `display_order` int NULL DEFAULT 0 COMMENT '显示顺序',
  `published_at` timestamp NULL DEFAULT NULL COMMENT '发布时间',
  `created_by` bigint NULL DEFAULT NULL COMMENT '创建人',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_window`(`window_id` ASC) USING BTREE,
  INDEX `idx_date`(`date` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE,
  INDEX `idx_restaurant_window`(`restaurant_id` ASC, `window_id` ASC) USING BTREE,
  INDEX `idx_template_name`(`template_name` ASC) USING BTREE,
  INDEX `idx_is_active`(`is_active` ASC) USING BTREE,
  INDEX `idx_version`(`version` ASC) USING BTREE,
  INDEX `idx_window_date_meal_status`(`window_id` ASC, `date` ASC, `meal_type` ASC, `is_active` ASC) USING BTREE,
  INDEX `idx_menus_window_date_meal`(`window_id` ASC, `date` ASC, `meal_type` ASC) USING BTREE,
  INDEX `idx_menus_restaurant_status`(`restaurant_id` ASC, `is_active` ASC) USING BTREE,
  INDEX `idx_window_date_meal_active`(`window_id` ASC, `date` ASC, `meal_type` ASC, `is_active` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 55 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '菜单管理表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of menus
-- ----------------------------
INSERT INTO `menus` VALUES (47, 1, 8, '午餐菜单-8月16日-早餐-2025-08-16', '午餐菜单-8月16日', 'v1.0', '2025-08-16', 'breakfast', '[]', 0, 0.00, 'published', 1, 1, '2025-08-16 10:55:19', NULL, '2025-08-16 10:55:19', '2025-08-16 10:55:19');
INSERT INTO `menus` VALUES (53, 1, 8, '菜单模板-午餐-2025-08-16', '菜单模板', 'v1.0', '2025-08-16', 'lunch', '[{\"id\": 79, \"name\": \"777\", \"image\": \"http://60.205.136.133:9000/guet/admin/dishes/images/777_20250816_094533_820579f4.jpg\", \"price\": 3, \"category\": \"大荤\", \"description\": \"好吃\"}, {\"id\": 80, \"name\": \"马嘉祺\", \"image\": \"http://60.205.136.133:9000/guet/admin/dishes/images/马嘉祺_20250816_105826_74827c46.jpg\", \"price\": 5, \"category\": \"汤品\", \"description\": \"马嘉祺\"}]', 2, 4.00, 'published', 1, 2, '2025-08-16 16:47:06', NULL, '2025-08-16 15:52:47', '2025-08-16 16:47:40');
INSERT INTO `menus` VALUES (54, 1, 8, '菜单模板-午餐-2025-08-16', '菜单模板', 'v1.0', '2025-08-16', 'lunch', '[{\"id\": 79, \"name\": \"777\", \"image\": \"http://60.205.136.133:9000/guet/admin/dishes/images/777_20250816_094533_820579f4.jpg\", \"price\": 3, \"category\": \"大荤\", \"description\": \"好吃\"}]', 1, 3.00, 'published', 0, 2, '2025-08-16 16:27:24', NULL, '2025-08-16 16:26:59', '2025-08-16 16:47:40');

-- ----------------------------
-- Table structure for menus_backup_before_fix
-- ----------------------------
DROP TABLE IF EXISTS `menus_backup_before_fix`;
CREATE TABLE `menus_backup_before_fix`  (
  `id` bigint NOT NULL DEFAULT 0,
  `restaurant_id` bigint NOT NULL COMMENT '餐厅ID',
  `window_id` bigint NULL DEFAULT NULL COMMENT '窗口ID',
  `name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '菜单名称',
  `template_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '菜单模板名称',
  `version` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT 'v1.0' COMMENT '菜单版本',
  `date` date NOT NULL COMMENT '菜单日期',
  `meal_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '餐次：breakfast, lunch, dinner, snack',
  `dishes` json NOT NULL COMMENT '菜品列表',
  `total_dishes` int NULL DEFAULT 0 COMMENT '菜品总数',
  `avg_price` decimal(8, 2) NULL DEFAULT 0.00 COMMENT '平均价格',
  `status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT 'draft' COMMENT '状态：draft, published, archived',
  `is_active` tinyint(1) NULL DEFAULT 0 COMMENT '是否上架(活跃状态)',
  `display_order` int NULL DEFAULT 0 COMMENT '显示顺序',
  `published_at` timestamp NULL DEFAULT NULL COMMENT '发布时间',
  `created_by` bigint NULL DEFAULT NULL COMMENT '创建人',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of menus_backup_before_fix
-- ----------------------------

-- ----------------------------
-- Table structure for notification_settings
-- ----------------------------
DROP TABLE IF EXISTS `notification_settings`;
CREATE TABLE `notification_settings`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `order_status` tinyint(1) NULL DEFAULT 1 COMMENT '订单状态通知',
  `promotion` tinyint(1) NULL DEFAULT 1 COMMENT '优惠活动通知',
  `system_message` tinyint(1) NULL DEFAULT 1 COMMENT '系统消息通知',
  `review_reply` tinyint(1) NULL DEFAULT 1 COMMENT '评价回复通知',
  `new_dish` tinyint(1) NULL DEFAULT 1 COMMENT '新品推荐通知',
  `balance_change` tinyint(1) NULL DEFAULT 1 COMMENT '余额变动通知',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_user`(`user_id` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '通知设置表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of notification_settings
-- ----------------------------

-- ----------------------------
-- Table structure for notification_templates
-- ----------------------------
DROP TABLE IF EXISTS `notification_templates`;
CREATE TABLE `notification_templates`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `template_key` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '模板唯一标识',
  `name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '模板名称',
  `type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '通知类型',
  `user_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '目标用户类型',
  `title_template` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '标题模板',
  `content_template` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '内容模板',
  `default_priority` int NULL DEFAULT 1 COMMENT '默认优先级',
  `variables` json NULL COMMENT '模板变量说明',
  `is_active` tinyint(1) NULL DEFAULT 1 COMMENT '是否启用',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `idx_template_key`(`template_key` ASC) USING BTREE,
  INDEX `idx_type_user_type`(`type` ASC, `user_type` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 36 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '通知模板表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of notification_templates
-- ----------------------------

-- ----------------------------
-- Table structure for notifications
-- ----------------------------
DROP TABLE IF EXISTS `notifications`;
CREATE TABLE `notifications`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NULL DEFAULT NULL COMMENT '用户ID，为空表示系统广播',
  `user_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT 'campus' COMMENT '用户类型：campus(学生), window_staff(窗口员工), admin(管理员), all(全部)。当restaurant_id不为空时，通知仅发送给该餐厅相关用户',
  `restaurant_id` bigint NULL DEFAULT NULL COMMENT '餐厅ID，为空表示全局通知，不为空表示特定餐厅通知',
  `type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '类型：order(订单), system(系统), promotion(优惠), review(评价), academic(学术), social(社交), personal(个人), maintenance(维护), inventory(库存), announcement(公告)',
  `status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT 'published',
  `title` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '标题',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '内容',
  `data` json NULL COMMENT '附加数据',
  `image` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '图片',
  `link_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '跳转类型：order, dish, canteen',
  `link_id` bigint NULL DEFAULT NULL COMMENT '跳转ID',
  `priority` int NULL DEFAULT 1 COMMENT '优先级：1-低，2-中，3-高',
  `is_read` tinyint(1) NULL DEFAULT 0 COMMENT '是否已读',
  `send_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '发送时间',
  `read_time` timestamp NULL DEFAULT NULL COMMENT '阅读时间',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user`(`user_id` ASC) USING BTREE,
  INDEX `idx_user_type`(`user_type` ASC) USING BTREE,
  INDEX `idx_type`(`type` ASC) USING BTREE,
  INDEX `idx_is_read`(`is_read` ASC) USING BTREE,
  INDEX `idx_send_time`(`send_time` ASC) USING BTREE,
  INDEX `idx_notifications_user_type_id`(`user_type` ASC, `user_id` ASC) USING BTREE,
  INDEX `idx_notifications_type_user_type`(`type` ASC, `user_type` ASC) USING BTREE,
  INDEX `idx_notifications_status_type`(`status` ASC, `type` ASC) USING BTREE,
  INDEX `idx_notifications_priority_send_time`(`priority` DESC, `send_time` DESC) USING BTREE,
  INDEX `idx_notifications_restaurant_user`(`restaurant_id` ASC, `user_type` ASC, `user_id` ASC) USING BTREE,
  INDEX `idx_notifications_restaurant_type_time`(`restaurant_id` ASC, `type` ASC, `send_time` ASC) USING BTREE,
  INDEX `idx_notifications_restaurant_status_priority`(`restaurant_id` ASC, `status` ASC, `priority` ASC) USING BTREE,
  CONSTRAINT `fk_notifications_restaurant` FOREIGN KEY (`restaurant_id`) REFERENCES `restaurants` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 85 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '通知表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of notifications
-- ----------------------------

-- ----------------------------
-- Table structure for order_items
-- ----------------------------
DROP TABLE IF EXISTS `order_items`;
CREATE TABLE `order_items`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `order_id` bigint NOT NULL COMMENT '订单ID',
  `dish_id` bigint NOT NULL COMMENT '菜品ID',
  `dish_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '菜品名称',
  `dish_image` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '菜品图片',
  `window_id` bigint NOT NULL COMMENT '窗口ID',
  `window_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '窗口名称',
  `quantity` int NOT NULL COMMENT '数量',
  `price` decimal(8, 2) NOT NULL COMMENT '单价',
  `specifications` json NULL COMMENT '规格信息',
  `total_amount` decimal(10, 2) NOT NULL COMMENT '小计金额',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_order`(`order_id` ASC) USING BTREE,
  INDEX `idx_dish`(`dish_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 154 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '订单详情表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of order_items
-- ----------------------------

-- ----------------------------
-- Table structure for order_operation_logs
-- ----------------------------
DROP TABLE IF EXISTS `order_operation_logs`;
CREATE TABLE `order_operation_logs`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `order_id` bigint NOT NULL COMMENT '订单ID',
  `operator_id` bigint NOT NULL COMMENT '操作员ID',
  `operator_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT 'admin' COMMENT '操作员类型：admin, window_staff, system',
  `operation_type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '操作类型：status_update, cancel, refund, note_add, priority_update等',
  `operation_desc` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '操作描述',
  `old_value` json NULL COMMENT '操作前的值',
  `new_value` json NULL COMMENT '操作后的值',
  `remark` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '备注说明',
  `ip_address` varchar(45) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '操作IP地址',
  `user_agent` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '用户代理',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_order_id`(`order_id` ASC) USING BTREE,
  INDEX `idx_operator`(`operator_id` ASC, `operator_type` ASC) USING BTREE,
  INDEX `idx_operation_type`(`operation_type` ASC) USING BTREE,
  INDEX `idx_created_at`(`created_at` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 4 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '订单操作日志表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of order_operation_logs
-- ----------------------------

-- ----------------------------
-- Table structure for order_statistics_cache
-- ----------------------------
DROP TABLE IF EXISTS `order_statistics_cache`;
CREATE TABLE `order_statistics_cache`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `stat_date` date NOT NULL COMMENT '统计日期',
  `restaurant_id` bigint NULL DEFAULT NULL COMMENT '餐厅ID，NULL表示全部',
  `window_id` bigint NULL DEFAULT NULL COMMENT '窗口ID，NULL表示全部',
  `total_orders` int NULL DEFAULT 0 COMMENT '总订单数',
  `completed_orders` int NULL DEFAULT 0 COMMENT '完成订单数',
  `cancelled_orders` int NULL DEFAULT 0 COMMENT '取消订单数',
  `refunded_orders` int NULL DEFAULT 0 COMMENT '退款订单数',
  `total_amount` decimal(12, 2) NULL DEFAULT 0.00 COMMENT '总金额',
  `completed_amount` decimal(12, 2) NULL DEFAULT 0.00 COMMENT '完成金额',
  `refund_amount` decimal(12, 2) NULL DEFAULT 0.00 COMMENT '退款金额',
  `avg_order_amount` decimal(10, 2) NULL DEFAULT 0.00 COMMENT '平均订单金额',
  `avg_completion_time` int NULL DEFAULT 0 COMMENT '平均完成时间(分钟)',
  `peak_hour` int NULL DEFAULT NULL COMMENT '高峰小时(0-23)',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_stat_date_restaurant_window`(`stat_date` ASC, `restaurant_id` ASC, `window_id` ASC) USING BTREE,
  INDEX `idx_stat_date`(`stat_date` ASC) USING BTREE,
  INDEX `idx_restaurant_id`(`restaurant_id` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '订单统计缓存表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of order_statistics_cache
-- ----------------------------

-- ----------------------------
-- Table structure for orders
-- ----------------------------
DROP TABLE IF EXISTS `orders`;
CREATE TABLE `orders`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `order_no` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '订单号',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `user_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT 'campus' COMMENT '用户类型：campus, window_staff, admin',
  `restaurant_id` bigint NOT NULL COMMENT '餐厅ID',
  `window_id` bigint NULL DEFAULT NULL COMMENT '主要窗口ID',
  `type` tinyint(1) NOT NULL DEFAULT 1 COMMENT '订单类型 1-堂食 2-外卖 3-预约',
  `status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT 'pending_payment' COMMENT '订单状态：pending_payment, paid, preparing, ready, completed, cancelled, refunded',
  `payment_status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT 'unpaid' COMMENT '支付状态：unpaid, paid, refunding, refunded',
  `total_amount` decimal(10, 2) NOT NULL COMMENT '订单总金额',
  `dish_amount` decimal(10, 2) NOT NULL COMMENT '菜品金额',
  `delivery_fee` decimal(8, 2) NULL DEFAULT 0.00 COMMENT '配送费',
  `discount_amount` decimal(8, 2) NULL DEFAULT 0.00 COMMENT '优惠金额',
  `meal_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '就餐方式：dine_in/takeout',
  `meal_time` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '取餐时间：存储具体的取餐日期和时间段',
  `actual_amount` decimal(10, 2) NOT NULL COMMENT '实际支付金额',
  `coupon_id` bigint NULL DEFAULT NULL COMMENT '使用的优惠券ID',
  `delivery_address` json NULL COMMENT '配送地址',
  `pickup_time` datetime NULL DEFAULT NULL COMMENT '预约取餐时间',
  `remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '备注',
  `payment_method` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '支付方式：alipay/wechat/balance',
  `transaction_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '支付交易号',
  `queue_number` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '排队号',
  `pickup_code` varchar(6) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '取餐码（6位数字）',
  `estimated_time` int NULL DEFAULT 0 COMMENT '预计制作时间(分钟)',
  `rating` decimal(3, 2) NULL DEFAULT NULL COMMENT '订单评分',
  `review_content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '订单评价',
  `cancel_reason` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '取消原因',
  `admin_handler_id` bigint NULL DEFAULT NULL COMMENT '处理管理员ID',
  `admin_note` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '管理员备注',
  `priority` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT 'normal' COMMENT '订单优先级：urgent, high, normal, low',
  `refund_amount` decimal(10, 2) NULL DEFAULT 0.00 COMMENT '退款金额',
  `refund_reason` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '退款原因',
  `refund_time` timestamp NULL DEFAULT NULL COMMENT '退款时间',
  `admin_processed_at` timestamp NULL DEFAULT NULL COMMENT '管理员处理时间',
  `paid_at` timestamp NULL DEFAULT NULL COMMENT '支付时间',
  `completed_at` timestamp NULL DEFAULT NULL COMMENT '完成时间',
  `ready_at` timestamp NULL DEFAULT NULL COMMENT '制作完成时间',
  `cancelled_at` timestamp NULL DEFAULT NULL COMMENT '取消时间',
  `deleted_at` timestamp NULL DEFAULT NULL COMMENT '软删除时间',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `order_no`(`order_no` ASC) USING BTREE,
  UNIQUE INDEX `uk_pickup_code`(`pickup_code` ASC) USING BTREE,
  INDEX `idx_user`(`user_id` ASC) USING BTREE,
  INDEX `idx_user_type`(`user_type` ASC) USING BTREE,
  INDEX `idx_canteen`(`restaurant_id` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE,
  INDEX `idx_created_at`(`created_at` ASC) USING BTREE,
  INDEX `idx_orders_user_type_status`(`user_type` ASC, `status` ASC) USING BTREE,
  INDEX `idx_orders_restaurant_id`(`restaurant_id` ASC) USING BTREE,
  INDEX `idx_pickup_code`(`pickup_code` ASC) USING BTREE,
  INDEX `idx_admin_handler`(`admin_handler_id` ASC) USING BTREE,
  INDEX `idx_priority`(`priority` ASC) USING BTREE,
  INDEX `idx_refund_time`(`refund_time` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 424 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '订单表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of orders
-- ----------------------------

-- ----------------------------
-- Table structure for payments
-- ----------------------------
DROP TABLE IF EXISTS `payments`;
CREATE TABLE `payments`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `payment_no` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '支付单号',
  `order_id` bigint NOT NULL COMMENT '订单ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `user_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT 'campus' COMMENT '用户类型：campus, window_staff, admin',
  `method` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '支付方式 alipay|wechat|balance|bank_card|mixed',
  `amount` decimal(10, 2) NOT NULL COMMENT '支付金额',
  `payment_details` json NULL COMMENT '支付详情(混合支付时包含各方式金额)',
  `status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT 'pending' COMMENT '支付状态：pending, success, failed, refunded',
  `third_party_no` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '第三方支付单号',
  `callback_data` json NULL COMMENT '回调数据',
  `paid_at` timestamp NULL DEFAULT NULL COMMENT '支付完成时间',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `payment_no`(`payment_no` ASC) USING BTREE,
  INDEX `idx_order`(`order_id` ASC) USING BTREE,
  INDEX `idx_user`(`user_id` ASC) USING BTREE,
  INDEX `idx_user_type`(`user_type` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE,
  INDEX `idx_payments_user_type_status`(`user_type` ASC, `status` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 237 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '支付记录表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of payments
-- ----------------------------

-- ----------------------------
-- Table structure for pickup_code_sequence
-- ----------------------------
DROP TABLE IF EXISTS `pickup_code_sequence`;
CREATE TABLE `pickup_code_sequence`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `restaurant_id` bigint NOT NULL COMMENT '餐厅ID',
  `floor_number` int NOT NULL COMMENT '楼层号',
  `window_id` bigint NOT NULL COMMENT '窗口ID',
  `time_slot` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '时间段(格式:HH:mm，如10:30)',
  `date_key` date NOT NULL COMMENT '日期(YYYY-MM-DD)',
  `sequence_number` int NOT NULL DEFAULT 1 COMMENT '当前序号(1-9循环)',
  `last_order_id` bigint NULL DEFAULT NULL COMMENT '最后一个订单ID',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_sequence`(`restaurant_id` ASC, `floor_number` ASC, `window_id` ASC, `time_slot` ASC, `date_key` ASC) USING BTREE,
  INDEX `idx_restaurant_window`(`restaurant_id` ASC, `window_id` ASC) USING BTREE,
  INDEX `idx_date_time`(`date_key` ASC, `time_slot` ASC) USING BTREE,
  INDEX `idx_updated_at`(`updated_at` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 13 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '取餐码序号管理表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of pickup_code_sequence
-- ----------------------------

-- ----------------------------
-- Table structure for push_subscriptions
-- ----------------------------
DROP TABLE IF EXISTS `push_subscriptions`;
CREATE TABLE `push_subscriptions`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `user_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT 'campus' COMMENT '用户类型：campus, window_staff, admin',
  `platform` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '平台：ios, android, web',
  `device_token` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '设备令牌',
  `device_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '设备ID',
  `device_model` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '设备型号',
  `app_version` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT 'APP版本',
  `is_active` tinyint(1) NULL DEFAULT 1 COMMENT '是否活跃',
  `last_used_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '最后使用时间',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_device_token`(`device_token` ASC) USING BTREE,
  INDEX `idx_user`(`user_id` ASC) USING BTREE,
  INDEX `idx_platform`(`platform` ASC) USING BTREE,
  INDEX `idx_is_active`(`is_active` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '推送订阅表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of push_subscriptions
-- ----------------------------

-- ----------------------------
-- Table structure for recommendation_logs
-- ----------------------------
DROP TABLE IF EXISTS `recommendation_logs`;
CREATE TABLE `recommendation_logs`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL COMMENT '用户ID（关联campus_users表）',
  `dish_id` bigint NOT NULL COMMENT '推荐菜品ID',
  `algorithm` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '推荐算法：collaborative, content, popular, hybrid',
  `score` decimal(5, 4) NOT NULL COMMENT '推荐分数',
  `reason` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '推荐原因',
  `position` int NULL DEFAULT NULL COMMENT '推荐位置',
  `is_clicked` tinyint(1) NULL DEFAULT 0 COMMENT '是否点击',
  `is_ordered` tinyint(1) NULL DEFAULT 0 COMMENT '是否下单',
  `session_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '会话ID',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user`(`user_id` ASC) USING BTREE,
  INDEX `idx_dish`(`dish_id` ASC) USING BTREE,
  INDEX `idx_algorithm`(`algorithm` ASC) USING BTREE,
  INDEX `idx_created_at`(`created_at` ASC) USING BTREE,
  CONSTRAINT `fk_recommendation_logs_campus_user` FOREIGN KEY (`user_id`) REFERENCES `campus_users` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 6 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '推荐日志表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of recommendation_logs
-- ----------------------------

-- ----------------------------
-- Table structure for refund_records
-- ----------------------------
DROP TABLE IF EXISTS `refund_records`;
CREATE TABLE `refund_records`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `refund_no` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '退款单号',
  `payment_id` bigint NOT NULL COMMENT '支付记录ID',
  `order_id` bigint NOT NULL COMMENT '订单ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `user_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT 'campus' COMMENT '用户类型：campus, window_staff, admin',
  `amount` decimal(10, 2) NOT NULL COMMENT '退款金额',
  `reason` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '退款原因',
  `status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT 'pending' COMMENT '退款状态：pending, processing, success, failed',
  `third_party_no` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '第三方退款单号',
  `processed_at` timestamp NULL DEFAULT NULL COMMENT '处理时间',
  `completed_at` timestamp NULL DEFAULT NULL COMMENT '完成时间',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `refund_no`(`refund_no` ASC) USING BTREE,
  INDEX `idx_payment`(`payment_id` ASC) USING BTREE,
  INDEX `idx_order`(`order_id` ASC) USING BTREE,
  INDEX `idx_user`(`user_id` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '退款记录表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of refund_records
-- ----------------------------

-- ----------------------------
-- Table structure for restaurant_floors
-- ----------------------------
DROP TABLE IF EXISTS `restaurant_floors`;
CREATE TABLE `restaurant_floors`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `restaurant_id` bigint NOT NULL COMMENT '餐厅ID',
  `name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '楼层名称',
  `level` int NOT NULL COMMENT '楼层级别',
  `description` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '楼层描述',
  `capacity` int NULL DEFAULT NULL COMMENT '容纳人数',
  `status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT 'open' COMMENT '状态：open, closed, maintenance',
  `sort` int NULL DEFAULT 0 COMMENT '排序',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted_at` timestamp NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_restaurant_level`(`restaurant_id` ASC, `level` ASC) USING BTREE,
  INDEX `idx_restaurant_floors_restaurant_id`(`restaurant_id` ASC) USING BTREE,
  CONSTRAINT `fk_floors_restaurant` FOREIGN KEY (`restaurant_id`) REFERENCES `restaurants` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 16 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '楼层表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of restaurant_floors
-- ----------------------------
INSERT INTO `restaurant_floors` VALUES (15, 8, '77', 1, '777', 201, 'open', 0, '2025-08-16 09:46:15', '2025-08-16 09:46:15', NULL);

-- ----------------------------
-- Table structure for restaurants
-- ----------------------------
DROP TABLE IF EXISTS `restaurants`;
CREATE TABLE `restaurants`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '餐厅名称',
  `location` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '餐厅位置',
  `floors` int NULL DEFAULT 1 COMMENT '楼层数',
  `description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '餐厅描述',
  `images` json NULL COMMENT '餐厅图片',
  `image_url` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '餐厅图片URL',
  `business_hours` json NULL COMMENT '营业时间',
  `open_time` time NULL DEFAULT NULL COMMENT '开始营业时间',
  `close_time` time NULL DEFAULT NULL COMMENT '结束营业时间',
  `capacity` int NULL DEFAULT NULL COMMENT '容纳人数',
  `phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '联系电话',
  `manager_id` bigint NULL DEFAULT NULL COMMENT '负责人管理员ID（关联admin_users表）',
  `manager_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '负责人姓名',
  `status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT 'open' COMMENT '状态：open, closed, renovation',
  `sort` int NULL DEFAULT 0 COMMENT '排序',
  `deleted_at` timestamp NULL DEFAULT NULL COMMENT '软删除时间',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_manager_id`(`manager_id` ASC) USING BTREE,
  CONSTRAINT `fk_restaurants_admin_manager` FOREIGN KEY (`manager_id`) REFERENCES `admin_users` (`id`) ON DELETE SET NULL ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 10 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '餐厅表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of restaurants
-- ----------------------------
INSERT INTO `restaurants` VALUES (8, '777', '77', 1, '7777', NULL, 'http://60.205.136.133:9000/guet/admin/restaurants/images/777_1755308693564.jpg', NULL, '09:44:00', '10:44:00', NULL, NULL, NULL, NULL, 'open', 0, NULL, '2025-08-16 09:44:56', '2025-08-16 09:44:56');
INSERT INTO `restaurants` VALUES (9, '33', '333', 3, '333', NULL, 'http://60.205.136.133:9000/guet/admin/restaurants/images/33_1755310315294.jpg', NULL, '10:11:00', '12:11:00', NULL, NULL, NULL, NULL, 'open', 0, NULL, '2025-08-16 10:11:57', '2025-08-16 10:11:57');

-- ----------------------------
-- Table structure for review_likes
-- ----------------------------
DROP TABLE IF EXISTS `review_likes`;
CREATE TABLE `review_likes`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `user_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT 'campus' COMMENT '用户类型：campus, window_staff, admin',
  `review_id` bigint NOT NULL COMMENT '评价ID',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_user_review`(`user_id` ASC, `review_id` ASC) USING BTREE,
  INDEX `idx_review`(`review_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 34 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '评价点赞表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of review_likes
-- ----------------------------

-- ----------------------------
-- Table structure for review_replies
-- ----------------------------
DROP TABLE IF EXISTS `review_replies`;
CREATE TABLE `review_replies`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `review_id` bigint NOT NULL COMMENT '评价ID',
  `user_id` bigint NOT NULL COMMENT '回复用户ID',
  `user_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT 'campus' COMMENT '用户类型：campus, window_staff, admin',
  `parent_id` bigint NULL DEFAULT NULL COMMENT '父回复ID',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '回复内容',
  `status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT 'normal' COMMENT '状态：normal, hidden, deleted',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_review`(`review_id` ASC) USING BTREE,
  INDEX `idx_user`(`user_id` ASC) USING BTREE,
  INDEX `idx_parent`(`parent_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 27 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '评价回复表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of review_replies
-- ----------------------------

-- ----------------------------
-- Table structure for reviews
-- ----------------------------
DROP TABLE IF EXISTS `reviews`;
CREATE TABLE `reviews`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `user_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT 'campus' COMMENT '用户类型：campus, window_staff, admin',
  `order_id` bigint NULL DEFAULT NULL COMMENT '订单ID',
  `dish_id` bigint NULL DEFAULT NULL COMMENT '菜品ID',
  `restaurant_id` bigint NULL DEFAULT NULL COMMENT '餐厅ID',
  `window_id` bigint NULL DEFAULT NULL COMMENT '窗口ID',
  `type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '评价类型：dish, canteen, window, order',
  `rating` decimal(3, 2) NOT NULL COMMENT '总评分',
  `taste_rating` decimal(3, 2) NULL DEFAULT NULL COMMENT '口味评分',
  `service_rating` decimal(3, 2) NULL DEFAULT NULL COMMENT '服务评分',
  `speed_rating` decimal(3, 2) NULL DEFAULT NULL COMMENT '速度评分',
  `environment_rating` decimal(3, 2) NULL DEFAULT NULL COMMENT '环境评分',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '评价内容',
  `images` json NULL COMMENT '评价图片',
  `tags` json NULL COMMENT '评价标签',
  `like_count` int NULL DEFAULT 0 COMMENT '点赞数',
  `reply_count` int NULL DEFAULT 0 COMMENT '回复数',
  `is_anonymous` tinyint(1) NULL DEFAULT 0 COMMENT '是否匿名',
  `status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT 'normal' COMMENT '状态：normal, hidden, deleted',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user`(`user_id` ASC) USING BTREE,
  INDEX `idx_order`(`order_id` ASC) USING BTREE,
  INDEX `idx_dish`(`dish_id` ASC) USING BTREE,
  INDEX `idx_canteen`(`restaurant_id` ASC) USING BTREE,
  INDEX `idx_type`(`type` ASC) USING BTREE,
  INDEX `idx_rating`(`rating` ASC) USING BTREE,
  INDEX `idx_created_at`(`created_at` ASC) USING BTREE,
  INDEX `idx_reviews_user_type_rating`(`user_type` ASC, `rating` ASC) USING BTREE,
  INDEX `idx_reviews_restaurant_id`(`restaurant_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 45 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '评价表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of reviews
-- ----------------------------

-- ----------------------------
-- Table structure for sensitive_words
-- ----------------------------
DROP TABLE IF EXISTS `sensitive_words`;
CREATE TABLE `sensitive_words`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `word` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '敏感词',
  `type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT 'general' COMMENT '类型：general-通用，profanity-脏话，spam-垃圾信息',
  `severity` tinyint NULL DEFAULT 1 COMMENT '严重程度：1-轻微，2-中等，3-严重',
  `action` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT 'replace' COMMENT '处理方式：replace-替换，block-阻止，review-审核',
  `replacement` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '***' COMMENT '替换文本',
  `status` tinyint NULL DEFAULT 1 COMMENT '状态：1-启用，0-禁用',
  `created_by` bigint NULL DEFAULT NULL COMMENT '创建人ID',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_word`(`word` ASC) USING BTREE,
  INDEX `idx_type`(`type` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 3 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '敏感词管理表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of sensitive_words
-- ----------------------------

-- ----------------------------
-- Table structure for statistics
-- ----------------------------
DROP TABLE IF EXISTS `statistics`;
CREATE TABLE `statistics`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `date` date NOT NULL COMMENT '统计日期',
  `type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '统计类型：daily, weekly, monthly',
  `restaurant_id` bigint NULL DEFAULT NULL COMMENT '餐厅ID',
  `window_id` bigint NULL DEFAULT NULL COMMENT '窗口ID，为空表示全部',
  `total_orders` int NULL DEFAULT 0 COMMENT '订单总数',
  `total_amount` decimal(12, 2) NULL DEFAULT 0.00 COMMENT '营业额',
  `total_users` int NULL DEFAULT 0 COMMENT '用户数',
  `new_users` int NULL DEFAULT 0 COMMENT '新用户数',
  `avg_order_amount` decimal(8, 2) NULL DEFAULT 0.00 COMMENT '平均订单金额',
  `popular_dishes` json NULL COMMENT '热门菜品',
  `peak_hours` json NULL COMMENT '高峰时段',
  `user_distribution` json NULL COMMENT '用户分布',
  `rating_stats` json NULL COMMENT '评分统计',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_date_type_canteen_window`(`date` ASC, `type` ASC, `restaurant_id` ASC, `window_id` ASC) USING BTREE,
  INDEX `idx_date`(`date` ASC) USING BTREE,
  INDEX `idx_type`(`type` ASC) USING BTREE,
  INDEX `idx_statistics_restaurant_id`(`restaurant_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 8 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '统计报表表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of statistics
-- ----------------------------

-- ----------------------------
-- Table structure for suggestion_replies
-- ----------------------------
DROP TABLE IF EXISTS `suggestion_replies`;
CREATE TABLE `suggestion_replies`  (
  `reply_id` bigint NOT NULL AUTO_INCREMENT,
  `suggestion_id` bigint NOT NULL COMMENT '建议ID',
  `admin_id` bigint NULL DEFAULT NULL COMMENT '管理员ID',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '回复内容',
  `reply_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '回复时间',
  `reply_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT 'admin' COMMENT '回复类型：admin-管理员回复，auto-自动回复',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`reply_id`) USING BTREE,
  INDEX `idx_suggestion`(`suggestion_id` ASC) USING BTREE,
  INDEX `idx_admin`(`admin_id` ASC) USING BTREE,
  INDEX `idx_reply_time`(`reply_time` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '建议回复表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of suggestion_replies
-- ----------------------------

-- ----------------------------
-- Table structure for suggestion_supports
-- ----------------------------
DROP TABLE IF EXISTS `suggestion_supports`;
CREATE TABLE `suggestion_supports`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `suggestion_id` bigint NOT NULL COMMENT '建议ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_suggestion_user`(`suggestion_id` ASC, `user_id` ASC) USING BTREE,
  INDEX `idx_suggestion_id`(`suggestion_id` ASC) USING BTREE,
  INDEX `idx_user_id`(`user_id` ASC) USING BTREE,
  CONSTRAINT `fk_suggestion_supports_suggestion` FOREIGN KEY (`suggestion_id`) REFERENCES `suggestions` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `fk_suggestion_supports_user` FOREIGN KEY (`user_id`) REFERENCES `campus_users` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '建议支持表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of suggestion_supports
-- ----------------------------

-- ----------------------------
-- Table structure for suggestions
-- ----------------------------
DROP TABLE IF EXISTS `suggestions`;
CREATE TABLE `suggestions`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `user_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT 'campus' COMMENT '用户类型：campus, window_staff',
  `restaurant_id` bigint NULL DEFAULT NULL COMMENT '关联餐厅ID',
  `type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '建议类型：service-服务，food-菜品，environment-环境，facility-设施，other-其他',
  `title` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '建议标题',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '建议内容',
  `contact_info` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '联系方式',
  `images` json NULL COMMENT '图片附件',
  `priority` tinyint NULL DEFAULT 2 COMMENT '优先级：1-低，2-中，3-高',
  `status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT 'pending' COMMENT '状态：pending-待处理，processing-处理中，resolved-已解决，rejected-已拒绝',
  `admin_reply` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '管理员回复',
  `replied_by` bigint NULL DEFAULT NULL COMMENT '回复人ID',
  `replied_at` timestamp NULL DEFAULT NULL COMMENT '回复时间',
  `tags` json NULL COMMENT '标签',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user`(`user_id` ASC) USING BTREE,
  INDEX `idx_restaurant`(`restaurant_id` ASC) USING BTREE,
  INDEX `idx_type`(`type` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE,
  INDEX `idx_priority`(`priority` ASC) USING BTREE,
  INDEX `idx_created_at`(`created_at` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 12 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '建议反馈表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of suggestions
-- ----------------------------

-- ----------------------------
-- Table structure for system_alerts
-- ----------------------------
DROP TABLE IF EXISTS `system_alerts`;
CREATE TABLE `system_alerts`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `alert_type` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '告警类型: overcrowding, system_error, camera_offline, model_error',
  `severity` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT 'medium' COMMENT '严重程度: low, medium, high, critical',
  `source_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '来源类型: camera, ai_service, system',
  `source_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '来源ID',
  `restaurant_id` bigint NULL DEFAULT NULL COMMENT '餐厅ID',
  `floor_id` bigint NULL DEFAULT NULL COMMENT '关联楼层ID',
  `title` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '告警标题',
  `message` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '告警内容',
  `details` json NULL COMMENT '详细信息JSON',
  `threshold_value` decimal(10, 2) NULL DEFAULT NULL COMMENT '阈值',
  `actual_value` decimal(10, 2) NULL DEFAULT NULL COMMENT '实际值',
  `status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT 'active' COMMENT '状态: active, acknowledged, resolved, ignored',
  `acknowledged_by` bigint NULL DEFAULT NULL COMMENT '确认人员ID',
  `acknowledged_at` timestamp NULL DEFAULT NULL COMMENT '确认时间',
  `resolved_by` bigint NULL DEFAULT NULL COMMENT '解决人员ID',
  `resolved_at` timestamp NULL DEFAULT NULL COMMENT '解决时间',
  `resolution_note` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '解决说明',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_alert_type`(`alert_type` ASC) USING BTREE,
  INDEX `idx_severity`(`severity` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE,
  INDEX `idx_created_at`(`created_at` ASC) USING BTREE,
  INDEX `idx_canteen_floor`(`restaurant_id` ASC, `floor_id` ASC) USING BTREE,
  INDEX `idx_system_alerts_restaurant_id`(`restaurant_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 7 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '系统告警表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of system_alerts
-- ----------------------------

-- ----------------------------
-- Table structure for system_configs
-- ----------------------------
DROP TABLE IF EXISTS `system_configs`;
CREATE TABLE `system_configs`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `key` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '配置键',
  `value` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '配置值',
  `description` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '配置描述',
  `type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT 'string' COMMENT '数据类型：string, number, boolean, json',
  `category` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT 'general' COMMENT '配置分类',
  `is_public` tinyint(1) NULL DEFAULT 0 COMMENT '是否公开配置',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_key`(`key` ASC) USING BTREE,
  INDEX `idx_category`(`category` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 31 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '系统配置表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of system_configs
-- ----------------------------

-- ----------------------------
-- Table structure for traffic_detection_logs
-- ----------------------------
DROP TABLE IF EXISTS `traffic_detection_logs`;
CREATE TABLE `traffic_detection_logs`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `restaurant_id` bigint NOT NULL COMMENT '餐厅ID',
  `floor_id` bigint NULL DEFAULT NULL COMMENT '楼层ID',
  `camera_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '摄像头ID',
  `person_count` int NOT NULL DEFAULT 0 COMMENT '检测到的人数',
  `usage_percentage` decimal(5, 2) NULL DEFAULT 0.00 COMMENT '使用率百分比',
  `wait_time` int NULL DEFAULT 0 COMMENT '预计等待时间(分钟)',
  `crowd_status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT 'normal' COMMENT '拥挤状态: free, normal, busy, crowded',
  `detections_json` json NULL COMMENT '检测结果详情JSON',
  `confidence_avg` decimal(5, 2) NULL DEFAULT 0.00 COMMENT '平均置信度',
  `confidence_min` decimal(5, 2) NULL DEFAULT 0.00 COMMENT '最低置信度',
  `confidence_max` decimal(5, 2) NULL DEFAULT 1.00 COMMENT '最高置信度',
  `processing_time` int NULL DEFAULT NULL COMMENT '处理时间(毫秒)',
  `model_version` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT 'D-FINE-L' COMMENT '使用的模型版本',
  `image_path` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '原始图像路径',
  `result_image_path` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '标注后图像路径',
  `error_message` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '错误信息',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_canteen_floor`(`restaurant_id` ASC, `floor_id` ASC) USING BTREE,
  INDEX `idx_camera`(`camera_id` ASC) USING BTREE,
  INDEX `idx_created_at`(`created_at` ASC) USING BTREE,
  INDEX `idx_person_count`(`person_count` ASC) USING BTREE,
  INDEX `idx_crowd_status`(`crowd_status` ASC) USING BTREE,
  INDEX `idx_traffic_detection_logs_restaurant_id`(`restaurant_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 11 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = 'AI检测日志表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of traffic_detection_logs
-- ----------------------------

-- ----------------------------
-- Table structure for user_addresses
-- ----------------------------
DROP TABLE IF EXISTS `user_addresses`;
CREATE TABLE `user_addresses`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL COMMENT '用户ID（关联campus_users表）',
  `name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '收货人姓名',
  `phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '手机号',
  `address` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '详细地址',
  `building` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '楼栋',
  `room` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '房间号',
  `latitude` decimal(10, 7) NULL DEFAULT NULL COMMENT '纬度',
  `longitude` decimal(10, 7) NULL DEFAULT NULL COMMENT '经度',
  `is_default` tinyint(1) NULL DEFAULT 0 COMMENT '是否默认地址',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user`(`user_id` ASC) USING BTREE,
  CONSTRAINT `fk_user_addresses_campus_user` FOREIGN KEY (`user_id`) REFERENCES `campus_users` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '用户地址表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of user_addresses
-- ----------------------------

-- ----------------------------
-- Table structure for user_balance
-- ----------------------------
DROP TABLE IF EXISTS `user_balance`;
CREATE TABLE `user_balance`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL COMMENT '用户ID（关联campus_users表）',
  `balance` decimal(10, 2) NOT NULL DEFAULT 0.00 COMMENT '账户余额',
  `frozen_balance` decimal(10, 2) NOT NULL DEFAULT 0.00 COMMENT '冻结余额（用于预扣等场景）',
  `total_recharge` decimal(10, 2) NOT NULL DEFAULT 0.00 COMMENT '总充值金额',
  `total_consumption` decimal(10, 2) NOT NULL DEFAULT 0.00 COMMENT '总消费金额',
  `payment_password` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '支付密码（MD5加密）',
  `status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT 'normal' COMMENT '账户状态：normal-正常，frozen-冻结，disabled-禁用',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_user_id`(`user_id` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE,
  INDEX `idx_balance`(`balance` ASC) USING BTREE,
  CONSTRAINT `fk_user_balance_campus_user` FOREIGN KEY (`user_id`) REFERENCES `campus_users` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 12 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '用户余额表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of user_balance
-- ----------------------------

-- ----------------------------
-- Table structure for user_balance_logs
-- ----------------------------
DROP TABLE IF EXISTS `user_balance_logs`;
CREATE TABLE `user_balance_logs`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL COMMENT '用户ID（关联campus_users表）',
  `type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '类型：recharge, consume, refund, withdraw, reward',
  `amount` decimal(10, 2) NOT NULL COMMENT '金额',
  `reason` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '操作原因',
  `related_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '关联类型：order, payment, withdraw',
  `related_id` bigint NULL DEFAULT NULL COMMENT '关联ID',
  `balance_before` decimal(10, 2) NOT NULL COMMENT '操作前余额',
  `balance_after` decimal(10, 2) NOT NULL COMMENT '操作后余额',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user`(`user_id` ASC) USING BTREE,
  INDEX `idx_type`(`type` ASC) USING BTREE,
  INDEX `idx_created_at`(`created_at` ASC) USING BTREE,
  CONSTRAINT `fk_user_balance_logs_campus_user` FOREIGN KEY (`user_id`) REFERENCES `campus_users` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 39 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '余额记录表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of user_balance_logs
-- ----------------------------

-- ----------------------------
-- Table structure for user_bank_cards
-- ----------------------------
DROP TABLE IF EXISTS `user_bank_cards`;
CREATE TABLE `user_bank_cards`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL COMMENT '用户ID（关联campus_users表）',
  `bank_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '银行名称',
  `bank_code` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '银行代码',
  `card_number` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '银行卡号(加密)',
  `card_number_mask` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '银行卡号(脱敏)',
  `card_holder` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '持卡人姓名',
  `card_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '卡类型 debit-储蓄卡 credit-信用卡',
  `phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '预留手机号',
  `id_card` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '身份证号',
  `is_default` tinyint(1) NULL DEFAULT 0 COMMENT '是否默认',
  `status` tinyint(1) NULL DEFAULT 1 COMMENT '状态 1-正常 2-禁用',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user`(`user_id` ASC) USING BTREE,
  INDEX `idx_card_number_mask`(`card_number_mask` ASC) USING BTREE,
  CONSTRAINT `fk_user_bank_cards_campus_user` FOREIGN KEY (`user_id`) REFERENCES `campus_users` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '银行卡表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of user_bank_cards
-- ----------------------------

-- ----------------------------
-- Table structure for user_behaviors
-- ----------------------------
DROP TABLE IF EXISTS `user_behaviors`;
CREATE TABLE `user_behaviors`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL COMMENT '用户ID（关联campus_users表）',
  `action` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '行为类型：view, click, add_cart, order, favorite, search',
  `target_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '目标类型：dish, canteen, window, category',
  `target_id` bigint NOT NULL COMMENT '目标ID',
  `context` json NULL COMMENT '上下文信息',
  `session_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '会话ID',
  `device_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '设备类型：mobile, web, app',
  `ip_address` varchar(45) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT 'IP地址',
  `user_agent` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '用户代理',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user`(`user_id` ASC) USING BTREE,
  INDEX `idx_action`(`action` ASC) USING BTREE,
  INDEX `idx_target`(`target_type` ASC, `target_id` ASC) USING BTREE,
  INDEX `idx_created_at`(`created_at` ASC) USING BTREE,
  CONSTRAINT `fk_user_behaviors_campus_user` FOREIGN KEY (`user_id`) REFERENCES `campus_users` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 28 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '用户行为记录表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of user_behaviors
-- ----------------------------

-- ----------------------------
-- Table structure for user_browse_history
-- ----------------------------
DROP TABLE IF EXISTS `user_browse_history`;
CREATE TABLE `user_browse_history`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL COMMENT '用户ID（关联campus_users表）',
  `dish_id` bigint NOT NULL COMMENT '菜品ID',
  `browse_count` int NULL DEFAULT 1 COMMENT '浏览次数',
  `last_browse_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '最后浏览时间',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_user_dish`(`user_id` ASC, `dish_id` ASC) USING BTREE,
  INDEX `idx_dish`(`dish_id` ASC) USING BTREE,
  INDEX `idx_last_browse`(`last_browse_at` ASC) USING BTREE,
  CONSTRAINT `fk_user_browse_history_campus_user` FOREIGN KEY (`user_id`) REFERENCES `campus_users` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '浏览历史表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of user_browse_history
-- ----------------------------

-- ----------------------------
-- Table structure for user_checkins
-- ----------------------------
DROP TABLE IF EXISTS `user_checkins`;
CREATE TABLE `user_checkins`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL COMMENT '用户ID（关联campus_users表）',
  `checkin_date` date NOT NULL COMMENT '签到日期',
  `points_earned` int NULL DEFAULT 0 COMMENT '获得积分',
  `consecutive_days` int NULL DEFAULT 1 COMMENT '连续签到天数',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_user_date`(`user_id` ASC, `checkin_date` ASC) USING BTREE,
  INDEX `idx_checkin_date`(`checkin_date` ASC) USING BTREE,
  CONSTRAINT `fk_user_checkins_campus_user` FOREIGN KEY (`user_id`) REFERENCES `campus_users` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '用户签到记录表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of user_checkins
-- ----------------------------

-- ----------------------------
-- Table structure for user_coupons
-- ----------------------------
DROP TABLE IF EXISTS `user_coupons`;
CREATE TABLE `user_coupons`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL COMMENT '用户ID（关联campus_users表）',
  `coupon_id` bigint NOT NULL COMMENT '优惠券ID',
  `status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT 'unused' COMMENT '状态：unused, used, expired',
  `used_at` timestamp NULL DEFAULT NULL COMMENT '使用时间',
  `order_id` bigint NULL DEFAULT NULL COMMENT '使用的订单ID',
  `expire_at` datetime NOT NULL COMMENT '过期时间',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user`(`user_id` ASC) USING BTREE,
  INDEX `idx_coupon`(`coupon_id` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE,
  INDEX `idx_expire_at`(`expire_at` ASC) USING BTREE,
  CONSTRAINT `fk_user_coupons_campus_user` FOREIGN KEY (`user_id`) REFERENCES `campus_users` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '用户优惠券表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of user_coupons
-- ----------------------------

-- ----------------------------
-- Table structure for user_favorites
-- ----------------------------
DROP TABLE IF EXISTS `user_favorites`;
CREATE TABLE `user_favorites`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL COMMENT '用户ID（关联campus_users表）',
  `target_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '收藏类型：dish, canteen, window',
  `target_id` bigint NOT NULL COMMENT '目标ID',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_user_target`(`user_id` ASC, `target_type` ASC, `target_id` ASC) USING BTREE,
  INDEX `idx_target`(`target_type` ASC, `target_id` ASC) USING BTREE,
  CONSTRAINT `fk_user_favorites_campus_user` FOREIGN KEY (`user_id`) REFERENCES `campus_users` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 6 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '用户收藏表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of user_favorites
-- ----------------------------

-- ----------------------------
-- Table structure for user_notification_settings
-- ----------------------------
DROP TABLE IF EXISTS `user_notification_settings`;
CREATE TABLE `user_notification_settings`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `user_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '用户类型',
  `notification_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '通知类型',
  `is_enabled` tinyint(1) NULL DEFAULT 1 COMMENT '是否启用',
  `push_enabled` tinyint(1) NULL DEFAULT 1 COMMENT '是否推送',
  `sound_enabled` tinyint(1) NULL DEFAULT 1 COMMENT '是否声音提醒',
  `vibration_enabled` tinyint(1) NULL DEFAULT 1 COMMENT '是否震动提醒',
  `time_range_start` time NULL DEFAULT '08:00:00' COMMENT '接收时间开始',
  `time_range_end` time NULL DEFAULT '22:00:00' COMMENT '接收时间结束',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `idx_user_type_notification`(`user_id` ASC, `user_type` ASC, `notification_type` ASC) USING BTREE,
  INDEX `idx_user_id`(`user_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 16 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '用户通知设置表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of user_notification_settings
-- ----------------------------

-- ----------------------------
-- Table structure for user_points_logs
-- ----------------------------
DROP TABLE IF EXISTS `user_points_logs`;
CREATE TABLE `user_points_logs`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL COMMENT '用户ID（关联campus_users表）',
  `type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '类型：earn, consume, expire, gift',
  `points` int NOT NULL COMMENT '积分数量',
  `reason` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '操作原因',
  `related_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '关联类型：order, checkin, invite, review',
  `related_id` bigint NULL DEFAULT NULL COMMENT '关联ID',
  `balance_before` int NOT NULL COMMENT '操作前积分',
  `balance_after` int NOT NULL COMMENT '操作后积分',
  `expires_at` timestamp NULL DEFAULT NULL COMMENT '积分过期时间',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user`(`user_id` ASC) USING BTREE,
  INDEX `idx_type`(`type` ASC) USING BTREE,
  INDEX `idx_expires_at`(`expires_at` ASC) USING BTREE,
  CONSTRAINT `fk_user_points_logs_campus_user` FOREIGN KEY (`user_id`) REFERENCES `campus_users` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 27 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '积分记录表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of user_points_logs
-- ----------------------------

-- ----------------------------
-- Table structure for user_preferences
-- ----------------------------
DROP TABLE IF EXISTS `user_preferences`;
CREATE TABLE `user_preferences`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL COMMENT '用户ID（关联campus_users表）',
  `preferred_canteens` json NULL COMMENT '偏好食堂',
  `preferred_categories` json NULL COMMENT '偏好菜品分类',
  `dietary_restrictions` json NULL COMMENT '饮食限制',
  `spicy_tolerance` tinyint(1) NULL DEFAULT 2 COMMENT '辣度容忍度 0-4',
  `price_range` json NULL COMMENT '价格区间偏好',
  `allergens` json NULL COMMENT '过敏原信息',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_user`(`user_id` ASC) USING BTREE,
  CONSTRAINT `fk_user_preferences_campus_user` FOREIGN KEY (`user_id`) REFERENCES `campus_users` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '用户偏好表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of user_preferences
-- ----------------------------

-- ----------------------------
-- Table structure for user_settings
-- ----------------------------
DROP TABLE IF EXISTS `user_settings`;
CREATE TABLE `user_settings`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL COMMENT '用户ID（关联campus_users表）',
  `push_enabled` tinyint(1) NULL DEFAULT 1 COMMENT '是否开启推送',
  `order_push` tinyint(1) NULL DEFAULT 1 COMMENT '订单状态推送',
  `promotion_push` tinyint(1) NULL DEFAULT 1 COMMENT '优惠活动推送',
  `system_push` tinyint(1) NULL DEFAULT 1 COMMENT '系统消息推送',
  `sound_enabled` tinyint(1) NULL DEFAULT 1 COMMENT '是否开启声音',
  `vibration_enabled` tinyint(1) NULL DEFAULT 1 COMMENT '是否开启震动',
  `privacy_settings` json NULL COMMENT '隐私设置',
  `language` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT 'zh-CN' COMMENT '语言设置',
  `theme` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT 'light' COMMENT '主题设置',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_user`(`user_id` ASC) USING BTREE,
  CONSTRAINT `fk_user_settings_campus_user` FOREIGN KEY (`user_id`) REFERENCES `campus_users` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '用户设置表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of user_settings
-- ----------------------------

-- ----------------------------
-- Table structure for user_third_party
-- ----------------------------
DROP TABLE IF EXISTS `user_third_party`;
CREATE TABLE `user_third_party`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL COMMENT '用户ID（关联campus_users表）',
  `platform` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '平台：wechat, alipay, qq',
  `openid` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '平台用户ID',
  `unionid` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '联合ID',
  `nickname` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '平台昵称',
  `avatar` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '平台头像',
  `access_token` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '访问令牌',
  `refresh_token` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '刷新令牌',
  `expires_at` datetime NULL DEFAULT NULL COMMENT '令牌过期时间',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_platform_openid`(`platform` ASC, `openid` ASC) USING BTREE,
  INDEX `idx_user_id`(`user_id` ASC) USING BTREE,
  CONSTRAINT `fk_user_third_party_campus_user` FOREIGN KEY (`user_id`) REFERENCES `campus_users` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '第三方账号绑定表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of user_third_party
-- ----------------------------

-- ----------------------------
-- Table structure for window_balance
-- ----------------------------
DROP TABLE IF EXISTS `window_balance`;
CREATE TABLE `window_balance`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `window_id` bigint NOT NULL COMMENT '窗口ID',
  `balance` decimal(10, 2) NOT NULL DEFAULT 0.00 COMMENT '当前余额',
  `frozen_balance` decimal(10, 2) NOT NULL DEFAULT 0.00 COMMENT '冻结余额',
  `total_income` decimal(10, 2) NOT NULL DEFAULT 0.00 COMMENT '累计收入',
  `today_income` decimal(10, 2) NOT NULL DEFAULT 0.00 COMMENT '今日收入',
  `total_withdraw` decimal(10, 2) NOT NULL DEFAULT 0.00 COMMENT '累计提现',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `idx_window_id`(`window_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 8 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '窗口余额表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of window_balance
-- ----------------------------

-- ----------------------------
-- Table structure for window_balance_logs
-- ----------------------------
DROP TABLE IF EXISTS `window_balance_logs`;
CREATE TABLE `window_balance_logs`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `window_id` bigint NOT NULL COMMENT '窗口ID',
  `amount` decimal(10, 2) NOT NULL COMMENT '变动金额',
  `type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '类型：income-收入, withdraw-提现, freeze-冻结, unfreeze-解冻',
  `source` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '来源',
  `description` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '描述',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_window_id`(`window_id` ASC) USING BTREE,
  INDEX `idx_create_time`(`create_time` ASC) USING BTREE,
  INDEX `idx_type`(`type` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 41 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '窗口余额变动日志表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of window_balance_logs
-- ----------------------------

-- ----------------------------
-- Table structure for window_bank_cards
-- ----------------------------
DROP TABLE IF EXISTS `window_bank_cards`;
CREATE TABLE `window_bank_cards`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `window_id` bigint NOT NULL COMMENT '窗口ID',
  `account_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '账户类型：bank-银行卡，alipay-支付宝，wechat-微信',
  `bank_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '开户银行/支付平台',
  `bank_code` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '银行代码',
  `account_number` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '账号',
  `holder_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '持卡人/账户实名',
  `is_default` tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否默认账户',
  `icon` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '图标',
  `label` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '账户展示名称',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `status` tinyint NOT NULL DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_window_id`(`window_id` ASC) USING BTREE,
  INDEX `idx_account_type`(`account_type` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 6 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '窗口银行卡/支付账户表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of window_bank_cards
-- ----------------------------

-- ----------------------------
-- Table structure for window_daily_income
-- ----------------------------
DROP TABLE IF EXISTS `window_daily_income`;
CREATE TABLE `window_daily_income`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `window_id` bigint NOT NULL COMMENT '窗口ID',
  `income_date` date NOT NULL COMMENT '收入日期',
  `total_income` decimal(10, 2) NOT NULL DEFAULT 0.00 COMMENT '当日总收入',
  `order_income` decimal(10, 2) NOT NULL DEFAULT 0.00 COMMENT '订单收入',
  `other_income` decimal(10, 2) NOT NULL DEFAULT 0.00 COMMENT '其他收入',
  `total_orders` int NOT NULL DEFAULT 0 COMMENT '订单数量',
  `avg_order_amount` decimal(8, 2) NOT NULL DEFAULT 0.00 COMMENT '平均订单金额',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_window_date`(`window_id` ASC, `income_date` ASC) USING BTREE,
  INDEX `idx_window_id`(`window_id` ASC) USING BTREE,
  INDEX `idx_income_date`(`income_date` ASC) USING BTREE,
  CONSTRAINT `fk_window_daily_income_window` FOREIGN KEY (`window_id`) REFERENCES `windows` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 70 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '窗口每日收入汇总表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of window_daily_income
-- ----------------------------

-- ----------------------------
-- Table structure for window_dishes
-- ----------------------------
DROP TABLE IF EXISTS `window_dishes`;
CREATE TABLE `window_dishes`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `window_id` bigint NOT NULL COMMENT '窗口ID',
  `dish_id` bigint NOT NULL COMMENT '菜品ID',
  `price` decimal(8, 2) NULL DEFAULT NULL COMMENT '窗口专属价格（为空则使用菜品默认价格）',
  `stock` int NULL DEFAULT 0 COMMENT '窗口库存',
  `daily_stock` int NULL DEFAULT 0 COMMENT '窗口每日库存',
  `status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT 'available' COMMENT '在该窗口的状态',
  `sort` int NULL DEFAULT 0 COMMENT '排序',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_window_dish`(`window_id` ASC, `dish_id` ASC) USING BTREE,
  INDEX `idx_dish`(`dish_id` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '窗口菜品关联表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of window_dishes
-- ----------------------------

-- ----------------------------
-- Table structure for window_staff_users
-- ----------------------------
DROP TABLE IF EXISTS `window_staff_users`;
CREATE TABLE `window_staff_users`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `username` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '用户名',
  `password` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '密码',
  `nickname` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '昵称',
  `avatar` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '头像',
  `phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '手机号',
  `email` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '邮箱',
  `staff_id` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '工号',
  `real_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '真实姓名',
  `gender` tinyint(1) NULL DEFAULT NULL COMMENT '性别 1-男 2-女',
  `birthday` date NULL DEFAULT NULL COMMENT '生日',
  `id_card` varchar(18) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '身份证号',
  `window_id` bigint NULL DEFAULT NULL COMMENT '所属窗口ID',
  `restaurant_id` bigint NULL DEFAULT NULL COMMENT '餐厅ID',
  `work_shifts` json NULL COMMENT '工作班次',
  `hire_date` date NULL DEFAULT NULL COMMENT '入职日期',
  `salary` decimal(10, 2) NULL DEFAULT 0.00 COMMENT '月薪(元)',
  `status` tinyint(1) NULL DEFAULT 1 COMMENT '状态 1-正常 0-禁用',
  `last_login_at` timestamp NULL DEFAULT NULL COMMENT '最后登录时间',
  `last_login_ip` varchar(45) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '最后登录IP',
  `login_count` int NULL DEFAULT 0 COMMENT '登录次数',
  `deleted_at` timestamp NULL DEFAULT NULL COMMENT '软删除时间',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `username`(`username` ASC) USING BTREE,
  UNIQUE INDEX `phone`(`phone` ASC) USING BTREE,
  UNIQUE INDEX `staff_id`(`staff_id` ASC) USING BTREE,
  UNIQUE INDEX `uk_staff_window`(`staff_id` ASC) USING BTREE,
  INDEX `idx_window_id`(`window_id` ASC) USING BTREE,
  INDEX `idx_canteen_id`(`restaurant_id` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE,
  INDEX `idx_window_staff_users_staff_id`(`staff_id` ASC) USING BTREE,
  INDEX `idx_window_staff_users_window_id`(`window_id` ASC) USING BTREE,
  INDEX `idx_window_staff_users_canteen_id`(`restaurant_id` ASC) USING BTREE,
  INDEX `idx_window_staff_users_restaurant_id`(`restaurant_id` ASC) USING BTREE,
  INDEX `idx_window_staff_restaurant_window`(`restaurant_id` ASC, `window_id` ASC) USING BTREE,
  INDEX `idx_salary`(`salary` ASC) USING BTREE,
  CONSTRAINT `fk_window_staff_restaurant` FOREIGN KEY (`restaurant_id`) REFERENCES `restaurants` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `fk_window_staff_window` FOREIGN KEY (`window_id`) REFERENCES `windows` (`id`) ON DELETE SET NULL ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 26 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '窗口阿姨用户表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of window_staff_users
-- ----------------------------

-- ----------------------------
-- Table structure for window_statistics
-- ----------------------------
DROP TABLE IF EXISTS `window_statistics`;
CREATE TABLE `window_statistics`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `window_id` bigint NOT NULL COMMENT '窗口ID',
  `restaurant_id` bigint NOT NULL COMMENT '餐厅ID',
  `stat_date` date NOT NULL COMMENT '统计日期',
  `stat_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT 'daily' COMMENT '统计类型：daily, weekly, monthly',
  `total_revenue` decimal(12, 2) NULL DEFAULT 0.00 COMMENT '总营业额',
  `order_count` int NULL DEFAULT 0 COMMENT '订单数量',
  `customer_count` int NULL DEFAULT 0 COMMENT '客户数量',
  `completed_orders` int NULL DEFAULT 0 COMMENT '完成订单数',
  `cancelled_orders` int NULL DEFAULT 0 COMMENT '取消订单数',
  `avg_order_value` decimal(8, 2) NULL DEFAULT 0.00 COMMENT '平均订单价值',
  `completion_rate` decimal(5, 2) NULL DEFAULT 0.00 COMMENT '完成率(%)',
  `peak_hour` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '高峰时段',
  `popular_dishes` json NULL COMMENT '热门菜品JSON',
  `payment_methods` json NULL COMMENT '支付方式统计JSON',
  `order_types` json NULL COMMENT '订单类型统计JSON',
  `hourly_stats` json NULL COMMENT '小时统计JSON',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_window_date_type`(`window_id` ASC, `stat_date` ASC, `stat_type` ASC) USING BTREE,
  INDEX `idx_window_id`(`window_id` ASC) USING BTREE,
  INDEX `idx_restaurant_id`(`restaurant_id` ASC) USING BTREE,
  INDEX `idx_stat_date`(`stat_date` ASC) USING BTREE,
  INDEX `idx_stat_type`(`stat_type` ASC) USING BTREE,
  CONSTRAINT `fk_window_statistics_restaurant` FOREIGN KEY (`restaurant_id`) REFERENCES `restaurants` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `fk_window_statistics_window` FOREIGN KEY (`window_id`) REFERENCES `windows` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 40 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '窗口统计表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of window_statistics
-- ----------------------------

-- ----------------------------
-- Table structure for window_types
-- ----------------------------
DROP TABLE IF EXISTS `window_types`;
CREATE TABLE `window_types`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '窗口类型名称',
  `description` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '类型描述',
  `icon` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '图标',
  `sort` int NULL DEFAULT 0 COMMENT '排序',
  `status` enum('active','inactive') CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT 'active' COMMENT '状态',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '窗口类型表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of window_types
-- ----------------------------

-- ----------------------------
-- Table structure for window_withdraw_records
-- ----------------------------
DROP TABLE IF EXISTS `window_withdraw_records`;
CREATE TABLE `window_withdraw_records`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `window_id` bigint NOT NULL COMMENT '窗口ID',
  `amount` decimal(10, 2) NOT NULL COMMENT '提现金额',
  `status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '提现状态：pending-处理中，success-成功，failed-失败',
  `bank_card_id` bigint NOT NULL COMMENT '提现账户ID',
  `bank_info` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '银行/支付平台信息',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '申请时间',
  `finish_time` datetime NULL DEFAULT NULL COMMENT '完成时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `fail_reason` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '失败原因',
  `remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_window_id`(`window_id` ASC) USING BTREE,
  INDEX `idx_create_time`(`create_time` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE,
  INDEX `idx_bank_card_id`(`bank_card_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 9 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '窗口提现记录表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of window_withdraw_records
-- ----------------------------

-- ----------------------------
-- Table structure for windows
-- ----------------------------
DROP TABLE IF EXISTS `windows`;
CREATE TABLE `windows`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `restaurant_id` bigint NULL DEFAULT NULL COMMENT '餐厅ID',
  `floor_id` bigint NULL DEFAULT NULL COMMENT '楼层ID',
  `name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '窗口名称',
  `code` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '窗口编码',
  `description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '窗口描述',
  `floor` int NULL DEFAULT 1 COMMENT '所在楼层',
  `position` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '位置描述',
  `window_type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '窗口类型（自定义）',
  `image` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '窗口图片',
  `is_popular` tinyint(1) NULL DEFAULT 0 COMMENT '是否为热门窗口',
  `business_hours` json NULL COMMENT '营业时间',
  `contact_phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '联系电话',
  `manager_id` bigint NULL DEFAULT NULL COMMENT '负责人窗口员工ID（关联window_staff_users表）',
  `rating` decimal(3, 2) NULL DEFAULT 0.00 COMMENT '评分',
  `rating_count` int NULL DEFAULT 0 COMMENT '评分人数',
  `queue_count` int NULL DEFAULT 0 COMMENT '排队人数',
  `avg_wait_time` int NULL DEFAULT 0 COMMENT '平均等待时间(分钟)',
  `capacity` int NULL DEFAULT NULL COMMENT '服务容量',
  `status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT 'open' COMMENT '状态：open, closed, maintenance',
  `menu_config_status` tinyint(1) NOT NULL DEFAULT 1 COMMENT '菜单配置状态：0=禁用，1=启用',
  `sort` int NULL DEFAULT 0 COMMENT '排序',
  `deleted_at` timestamp NULL DEFAULT NULL COMMENT '软删除时间',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_code`(`code` ASC) USING BTREE,
  INDEX `idx_restaurant`(`restaurant_id` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE,
  INDEX `idx_manager_id`(`manager_id` ASC) USING BTREE,
  INDEX `idx_windows_restaurant_id`(`restaurant_id` ASC) USING BTREE,
  INDEX `idx_window_type`(`window_type` ASC) USING BTREE,
  CONSTRAINT `fk_windows_restaurant` FOREIGN KEY (`restaurant_id`) REFERENCES `restaurants` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `fk_windows_staff_manager` FOREIGN KEY (`manager_id`) REFERENCES `window_staff_users` (`id`) ON DELETE SET NULL ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 9 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '窗口表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of windows
-- ----------------------------
INSERT INTO `windows` VALUES (8, 8, 15, '222', NULL, '2222', 1, 'e22e', 'dwwdwd', 'http://60.205.136.133:9000/guet/admin/windows/images/20250816_105449_29e27226.jpg', 0, '{\"openTime\": \"2025-08-16T02:54:27.000Z\", \"closeTime\": \"2025-08-16T12:54:27.000Z\"}', NULL, NULL, 0.00, 0, 0, 0, NULL, 'open', 1, 0, NULL, '2025-08-16 10:54:54', '2025-08-16 10:54:54');

-- ----------------------------
-- Table structure for withdraw_records
-- ----------------------------
DROP TABLE IF EXISTS `withdraw_records`;
CREATE TABLE `withdraw_records`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `withdraw_no` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '提现单号',
  `amount` decimal(10, 2) NOT NULL COMMENT '提现金额',
  `fee` decimal(8, 2) NULL DEFAULT 0.00 COMMENT '手续费',
  `actual_amount` decimal(10, 2) NOT NULL COMMENT '实际到账金额',
  `bank_card_id` bigint NULL DEFAULT NULL COMMENT '银行卡ID',
  `bank_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '银行名称',
  `bank_account` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '银行账号',
  `account_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '开户姓名',
  `status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT 'pending' COMMENT '状态：pending, processing, completed, rejected, cancelled',
  `remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '备注',
  `processed_at` timestamp NULL DEFAULT NULL COMMENT '处理时间',
  `completed_at` timestamp NULL DEFAULT NULL COMMENT '完成时间',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `withdraw_no`(`withdraw_no` ASC) USING BTREE,
  INDEX `idx_user`(`user_id` ASC) USING BTREE,
  INDEX `idx_bank_card`(`bank_card_id` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE,
  CONSTRAINT `fk_withdraw_records_campus_user` FOREIGN KEY (`user_id`) REFERENCES `campus_users` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '提现记录表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of withdraw_records
-- ----------------------------

-- ----------------------------
-- View structure for v_active_sessions
-- ----------------------------
DROP VIEW IF EXISTS `v_active_sessions`;
CREATE ALGORITHM = UNDEFINED SQL SECURITY DEFINER VIEW `v_active_sessions` AS select `s`.`id` AS `id`,`s`.`user_id` AS `user_id`,coalesce(`s`.`title`,'新的对话') AS `title`,`s`.`summary` AS `summary`,coalesce(left(`s`.`last_message`,200),'') AS `last_message`,coalesce(`s`.`message_count`,0) AS `message_count`,`s`.`last_active_time` AS `last_active_time`,`s`.`created_at` AS `created_at`,timestampdiff(MINUTE,`s`.`created_at`,`s`.`last_active_time`) AS `duration_minutes`,coalesce((select `chat_messages`.`role` from `chat_messages` where ((`chat_messages`.`session_id` = `s`.`id`) and (`chat_messages`.`deleted_at` is null)) order by `chat_messages`.`sequence` desc limit 1),'user') AS `last_message_role` from `chat_sessions` `s` where ((`s`.`status` = 'active') and (`s`.`deleted_at` is null)) order by `s`.`last_active_time` desc;

-- ----------------------------
-- View structure for v_community_comments_with_author
-- ----------------------------
DROP VIEW IF EXISTS `v_community_comments_with_author`;
CREATE ALGORITHM = UNDEFINED SQL SECURITY DEFINER VIEW `v_community_comments_with_author` AS select `c`.`id` AS `id`,`c`.`post_id` AS `post_id`,`c`.`user_id` AS `user_id`,`c`.`identity_type` AS `identity_type`,`c`.`community_profile_id` AS `community_profile_id`,`c`.`parent_id` AS `parent_id`,`c`.`reply_to_user_id` AS `reply_to_user_id`,`c`.`content` AS `content`,`c`.`content_type` AS `content_type`,`c`.`images` AS `images`,`c`.`like_count` AS `like_count`,`c`.`reply_count` AS `reply_count`,`c`.`is_anonymous` AS `is_anonymous`,`c`.`is_author_reply` AS `is_author_reply`,`c`.`level` AS `level`,`c`.`path` AS `path`,`c`.`status` AS `status`,`c`.`audit_status` AS `audit_status`,`c`.`created_at` AS `created_at`,`c`.`updated_at` AS `updated_at`,`c`.`deleted_at` AS `deleted_at`,(case when ((`c`.`identity_type` = 'community') and (`c`.`community_profile_id` is not null)) then json_object('id',`cp`.`id`,'type','community','nickname',`cp`.`community_nickname`,'avatar',`cp`.`community_avatar`,'bio',`cp`.`bio`,'background_color',`cp`.`background_color`) else json_object('id',`cu`.`id`,'type','real','nickname',coalesce(`cu`.`nickname`,`cu`.`username`),'avatar',`cu`.`avatar`,'bio',NULL,'background_color','#409eff') end) AS `author_info` from ((`community_comments` `c` left join `community_user_profiles` `cp` on((`c`.`community_profile_id` = `cp`.`id`))) left join `campus_users` `cu` on((`c`.`user_id` = `cu`.`id`)));

-- ----------------------------
-- View structure for v_community_posts_with_author
-- ----------------------------
DROP VIEW IF EXISTS `v_community_posts_with_author`;
CREATE ALGORITHM = UNDEFINED SQL SECURITY DEFINER VIEW `v_community_posts_with_author` AS select `p`.`id` AS `id`,`p`.`user_id` AS `user_id`,`p`.`identity_type` AS `identity_type`,`p`.`community_profile_id` AS `community_profile_id`,`p`.`category_id` AS `category_id`,`p`.`title` AS `title`,`p`.`content` AS `content`,`p`.`content_type` AS `content_type`,`p`.`images` AS `images`,`p`.`videos` AS `videos`,`p`.`attachments` AS `attachments`,`p`.`tags` AS `tags`,`p`.`restaurant_id` AS `restaurant_id`,`p`.`dish_id` AS `dish_id`,`p`.`window_id` AS `window_id`,`p`.`location` AS `location`,`p`.`view_count` AS `view_count`,`p`.`like_count` AS `like_count`,`p`.`comment_count` AS `comment_count`,`p`.`share_count` AS `share_count`,`p`.`collect_count` AS `collect_count`,`p`.`is_top` AS `is_top`,`p`.`is_hot` AS `is_hot`,`p`.`is_essence` AS `is_essence`,`p`.`is_anonymous` AS `is_anonymous`,`p`.`allow_comment` AS `allow_comment`,`p`.`status` AS `status`,`p`.`audit_status` AS `audit_status`,`p`.`audit_reason` AS `audit_reason`,`p`.`audited_by` AS `audited_by`,`p`.`audited_at` AS `audited_at`,`p`.`last_comment_at` AS `last_comment_at`,`p`.`created_at` AS `created_at`,`p`.`updated_at` AS `updated_at`,`p`.`deleted_at` AS `deleted_at`,(case when ((`p`.`identity_type` = 'community') and (`p`.`community_profile_id` is not null)) then json_object('id',`cp`.`id`,'type','community','nickname',`cp`.`community_nickname`,'avatar',`cp`.`community_avatar`,'bio',`cp`.`bio`,'background_color',`cp`.`background_color`) else json_object('id',`cu`.`id`,'type','real','nickname',coalesce(`cu`.`nickname`,`cu`.`username`),'avatar',`cu`.`avatar`,'bio',NULL,'background_color','#409eff') end) AS `author_info` from ((`community_posts` `p` left join `community_user_profiles` `cp` on((`p`.`community_profile_id` = `cp`.`id`))) left join `campus_users` `cu` on((`p`.`user_id` = `cu`.`id`)));

-- ----------------------------
-- View structure for v_menu_with_dishes
-- ----------------------------
DROP VIEW IF EXISTS `v_menu_with_dishes`;
CREATE ALGORITHM = UNDEFINED SQL SECURITY DEFINER VIEW `v_menu_with_dishes` AS select `m`.`id` AS `menu_id`,`m`.`restaurant_id` AS `restaurant_id`,`m`.`window_id` AS `window_id`,`m`.`name` AS `menu_name`,`m`.`date` AS `menu_date`,`m`.`meal_type` AS `meal_type`,`m`.`is_active` AS `is_active`,`m`.`status` AS `menu_status`,`m`.`total_dishes` AS `total_dishes`,`m`.`avg_price` AS `avg_price`,`m`.`created_at` AS `menu_created_at`,`m`.`updated_at` AS `menu_updated_at`,`md`.`id` AS `menu_dish_id`,`md`.`dish_id` AS `dish_id`,`md`.`menu_price` AS `menu_price`,`md`.`sort_order` AS `sort_order`,`md`.`dish_status` AS `dish_status`,`md`.`notes` AS `notes`,`d`.`name` AS `dish_name`,`d`.`price` AS `original_price`,coalesce(`md`.`menu_price`,`d`.`price`) AS `effective_price`,`d`.`image` AS `dish_image`,`d`.`description` AS `dish_description`,`d`.`category_id` AS `category_id`,`dc`.`name` AS `category_name` from (((`menus` `m` left join `menu_dishes` `md` on((`m`.`id` = `md`.`menu_id`))) left join `dishes` `d` on((`md`.`dish_id` = `d`.`id`))) left join `dish_categories` `dc` on((`d`.`category_id` = `dc`.`id`))) order by `m`.`id`,`md`.`sort_order`,`md`.`id`;

-- ----------------------------
-- View structure for v_realtime_traffic
-- ----------------------------
DROP VIEW IF EXISTS `v_realtime_traffic`;
CREATE ALGORITHM = UNDEFINED SQL SECURITY DEFINER VIEW `v_realtime_traffic` AS select `r`.`id` AS `restaurant_id`,`r`.`name` AS `restaurant_name`,`rf`.`id` AS `floor_id`,`rf`.`name` AS `floor_name`,`cc`.`camera_code` AS `camera_code`,`cc`.`camera_name` AS `camera_name`,`cc`.`max_capacity` AS `max_capacity`,coalesce(`latest`.`person_count`,0) AS `current_count`,coalesce(round(((`latest`.`person_count` / `cc`.`max_capacity`) * 100),2),0) AS `usage_percentage`,coalesce(`latest`.`crowd_status`,'unknown') AS `crowd_status`,coalesce(`latest`.`wait_time`,0) AS `wait_time`,`latest`.`created_at` AS `last_update_time`,`cc`.`status` AS `camera_status`,`cc`.`ai_detection_enabled` AS `ai_detection_enabled` from (((`restaurants` `r` left join `restaurant_floors` `rf` on((`r`.`id` = `rf`.`restaurant_id`))) left join `camera_configs` `cc` on(((`r`.`id` = `cc`.`restaurant_id`) and (`rf`.`id` = `cc`.`floor_id`)))) left join (select `traffic_detection_logs`.`restaurant_id` AS `restaurant_id`,`traffic_detection_logs`.`floor_id` AS `floor_id`,`traffic_detection_logs`.`camera_id` AS `camera_id`,`traffic_detection_logs`.`person_count` AS `person_count`,`traffic_detection_logs`.`crowd_status` AS `crowd_status`,`traffic_detection_logs`.`wait_time` AS `wait_time`,`traffic_detection_logs`.`created_at` AS `created_at`,row_number() OVER (PARTITION BY `traffic_detection_logs`.`restaurant_id`,`traffic_detection_logs`.`floor_id`,`traffic_detection_logs`.`camera_id` ORDER BY `traffic_detection_logs`.`created_at` desc )  AS `rn` from `traffic_detection_logs` where (`traffic_detection_logs`.`created_at` >= (now() - interval 5 minute))) `latest` on(((`cc`.`camera_code` = `latest`.`camera_id`) and (`latest`.`rn` = 1)))) where (`r`.`status` = 'open') order by `r`.`id`,`rf`.`id`;

-- ----------------------------
-- View structure for v_session_stats
-- ----------------------------
DROP VIEW IF EXISTS `v_session_stats`;
CREATE ALGORITHM = UNDEFINED SQL SECURITY DEFINER VIEW `v_session_stats` AS select `s`.`id` AS `session_id`,coalesce(`s`.`title`,'新的对话') AS `title`,`s`.`user_id` AS `user_id`,`s`.`created_at` AS `created_at`,`s`.`last_active_time` AS `last_active_time`,count(`m`.`id`) AS `actual_message_count`,sum((case when (`m`.`role` = 'user') then 1 else 0 end)) AS `user_message_count`,sum((case when (`m`.`role` = 'assistant') then 1 else 0 end)) AS `assistant_message_count`,coalesce(avg(`m`.`thinking_time`),0) AS `avg_thinking_time`,coalesce(max(`m`.`thinking_time`),0) AS `max_thinking_time`,sum((case when (`m`.`status` = 'failed') then 1 else 0 end)) AS `failed_message_count` from (`chat_sessions` `s` left join `chat_messages` `m` on(((`s`.`id` = `m`.`session_id`) and (`m`.`deleted_at` is null)))) where (`s`.`deleted_at` is null) group by `s`.`id`,`s`.`title`,`s`.`user_id`,`s`.`created_at`,`s`.`last_active_time`;

-- ----------------------------
-- View structure for v_window_menu_status
-- ----------------------------
DROP VIEW IF EXISTS `v_window_menu_status`;
CREATE ALGORITHM = UNDEFINED SQL SECURITY DEFINER VIEW `v_window_menu_status` AS select `w`.`id` AS `window_id`,`w`.`name` AS `window_name`,`w`.`restaurant_id` AS `restaurant_id`,`r`.`name` AS `restaurant_name`,`w`.`floor_id` AS `floor_id`,`rf`.`name` AS `floor_name`,`rf`.`level` AS `floor_level`,`w`.`menu_config_status` AS `menu_config_status`,`active_menu`.`id` AS `active_menu_id`,`active_menu`.`name` AS `active_menu_name`,`active_menu`.`date` AS `active_menu_date`,`active_menu`.`meal_type` AS `active_meal_type`,`active_menu`.`total_dishes` AS `active_dishes_count`,`active_menu`.`avg_price` AS `active_avg_price`,`active_menu`.`updated_at` AS `active_updated_at`,`standby_menu`.`id` AS `standby_menu_id`,`standby_menu`.`name` AS `standby_menu_name`,`standby_menu`.`date` AS `standby_menu_date`,`standby_menu`.`meal_type` AS `standby_meal_type`,`standby_menu`.`total_dishes` AS `standby_dishes_count`,`standby_menu`.`avg_price` AS `standby_avg_price`,`standby_menu`.`updated_at` AS `standby_updated_at`,(case when ((`active_menu`.`id` is not null) and (`standby_menu`.`id` is not null)) then 'both' when (`active_menu`.`id` is not null) then 'active_only' when (`standby_menu`.`id` is not null) then 'standby_only' else 'none' end) AS `menu_status` from ((((`windows` `w` left join `restaurants` `r` on((`w`.`restaurant_id` = `r`.`id`))) left join `restaurant_floors` `rf` on((`w`.`floor_id` = `rf`.`id`))) left join `menus` `active_menu` on(((`w`.`id` = `active_menu`.`window_id`) and (`active_menu`.`is_active` = 1) and (`active_menu`.`date` = curdate())))) left join `menus` `standby_menu` on(((`w`.`id` = `standby_menu`.`window_id`) and (`standby_menu`.`is_active` = 0) and (`standby_menu`.`date` = curdate())))) where ((`w`.`deleted_at` is null) and (`w`.`status` = 'open')) order by `r`.`id`,`rf`.`level`,`w`.`sort`,`w`.`id`;

-- ----------------------------
-- View structure for v_window_realtime_stats
-- ----------------------------
DROP VIEW IF EXISTS `v_window_realtime_stats`;
CREATE ALGORITHM = UNDEFINED SQL SECURITY DEFINER VIEW `v_window_realtime_stats` AS select `w`.`id` AS `window_id`,`w`.`name` AS `window_name`,`w`.`restaurant_id` AS `restaurant_id`,`r`.`name` AS `restaurant_name`,coalesce(`today_stats`.`revenue`,0) AS `today_revenue`,coalesce(`today_stats`.`order_count`,0) AS `today_orders`,coalesce(`today_stats`.`customer_count`,0) AS `today_customers`,coalesce(`today_stats`.`avg_order_value`,0) AS `avg_order_value`,coalesce(`today_stats`.`completion_rate`,0) AS `completion_rate`,`w`.`queue_count` AS `current_queue`,`w`.`avg_wait_time` AS `avg_wait_time`,`w`.`status` AS `window_status`,now() AS `last_update` from ((`windows` `w` left join `restaurants` `r` on((`w`.`restaurant_id` = `r`.`id`))) left join (select `o`.`window_id` AS `window_id`,count(0) AS `order_count`,count(distinct `o`.`user_id`) AS `customer_count`,sum((case when (`o`.`status` = 'completed') then `o`.`actual_amount` else 0 end)) AS `revenue`,avg((case when (`o`.`status` = 'completed') then `o`.`actual_amount` else NULL end)) AS `avg_order_value`,round(((count((case when (`o`.`status` = 'completed') then 1 end)) * 100.0) / count(0)),2) AS `completion_rate` from `orders` `o` where ((cast(`o`.`created_at` as date) = curdate()) and (`o`.`deleted_at` is null)) group by `o`.`window_id`) `today_stats` on((`w`.`id` = `today_stats`.`window_id`))) where (`w`.`deleted_at` is null);

-- ----------------------------
-- View structure for v_window_trend_stats
-- ----------------------------
DROP VIEW IF EXISTS `v_window_trend_stats`;
CREATE ALGORITHM = UNDEFINED SQL SECURITY DEFINER VIEW `v_window_trend_stats` AS select `w`.`id` AS `window_id`,`w`.`name` AS `window_name`,cast(`o`.`created_at` as date) AS `stat_date`,count(0) AS `daily_orders`,count(distinct `o`.`user_id`) AS `daily_customers`,sum((case when (`o`.`status` = 'completed') then `o`.`actual_amount` else 0 end)) AS `daily_revenue`,avg((case when (`o`.`status` = 'completed') then `o`.`actual_amount` else NULL end)) AS `avg_order_value`,count((case when (`o`.`status` = 'completed') then 1 end)) AS `completed_orders`,count((case when (`o`.`status` = 'cancelled') then 1 end)) AS `cancelled_orders`,round(((count((case when (`o`.`status` = 'completed') then 1 end)) * 100.0) / count(0)),2) AS `completion_rate` from (`windows` `w` left join `orders` `o` on(((`w`.`id` = `o`.`window_id`) and (`o`.`deleted_at` is null) and (`o`.`created_at` >= (curdate() - interval 30 day))))) where (`w`.`deleted_at` is null) group by `w`.`id`,`w`.`name`,cast(`o`.`created_at` as date) order by `w`.`id`,`stat_date` desc;

-- ----------------------------
-- Procedure structure for CleanupChatData
-- ----------------------------
DROP PROCEDURE IF EXISTS `CleanupChatData`;
delimiter ;;
CREATE PROCEDURE `CleanupChatData`()
BEGIN
    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;
    
    START TRANSACTION;
    
    -- 清理和修复会话数据
    UPDATE chat_sessions 
    SET 
        title = COALESCE(NULLIF(TRIM(title), ''), '新的对话'),
        last_message = CASE 
            WHEN LENGTH(last_message) > 200 THEN CONCAT(LEFT(last_message, 200), '...')
            ELSE last_message 
        END,
        message_count = COALESCE(message_count, 0),
        status = COALESCE(NULLIF(TRIM(status), ''), 'active')
    WHERE deleted_at IS NULL;
    
    -- 清理消息数据中的特殊字符
    UPDATE chat_messages 
    SET 
        content = REPLACE(REPLACE(REPLACE(content, '\r\n', '\n'), '\r', '\n'), '\0', ''),
        thinking_time = COALESCE(thinking_time, 0),
        status = COALESCE(NULLIF(TRIM(status), ''), 'sent'),
        message_type = COALESCE(NULLIF(TRIM(message_type), ''), 'text')
    WHERE deleted_at IS NULL;
    
    -- 重新计算会话的消息数量
    UPDATE chat_sessions s 
    SET message_count = (
        SELECT COUNT(*) 
        FROM chat_messages m 
        WHERE m.session_id = s.id AND m.deleted_at IS NULL
    )
    WHERE s.deleted_at IS NULL;
    
    COMMIT;
END
;;
delimiter ;

-- ----------------------------
-- Procedure structure for CleanupExpiredPickupSequence
-- ----------------------------
DROP PROCEDURE IF EXISTS `CleanupExpiredPickupSequence`;
delimiter ;;
CREATE PROCEDURE `CleanupExpiredPickupSequence`()
BEGIN
    -- 清理7天前的序号记录
    DELETE FROM pickup_code_sequence 
    WHERE date_key < DATE_SUB(CURDATE(), INTERVAL 7 DAY);
    
    -- 记录清理结果
    SELECT ROW_COUNT() as cleaned_records, NOW() as cleanup_time;
END
;;
delimiter ;

-- ----------------------------
-- Procedure structure for CleanupExpiredSessions
-- ----------------------------
DROP PROCEDURE IF EXISTS `CleanupExpiredSessions`;
delimiter ;;
CREATE PROCEDURE `CleanupExpiredSessions`(IN retention_days INT)
BEGIN
    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;
    
    -- 如果参数为空，设置默认值90天
    IF retention_days IS NULL THEN
        SET retention_days = 90;
    END IF;
    
    START TRANSACTION;
    
    -- 软删除超过保留期的非活跃会话
    UPDATE chat_sessions 
    SET deleted_at = NOW(), 
        updated_at = NOW()
    WHERE status = 'archived' 
      AND deleted_at IS NULL
      AND last_active_time < DATE_SUB(NOW(), INTERVAL retention_days DAY);
    
    -- 软删除对应的消息
    UPDATE chat_messages m
    INNER JOIN chat_sessions s ON m.session_id = s.id
    SET m.deleted_at = NOW(),
        m.updated_at = NOW()
    WHERE s.deleted_at IS NOT NULL 
      AND m.deleted_at IS NULL;
    
    COMMIT;
END
;;
delimiter ;

-- ----------------------------
-- Procedure structure for CreateCommunityProfile
-- ----------------------------
DROP PROCEDURE IF EXISTS `CreateCommunityProfile`;
delimiter ;;
CREATE PROCEDURE `CreateCommunityProfile`(IN p_user_id BIGINT,
    IN p_community_nickname VARCHAR(50),
    IN p_community_avatar VARCHAR(255),
    IN p_bio VARCHAR(200),
    IN p_personality_tags JSON,
    IN p_background_color VARCHAR(7),
    IN p_is_default TINYINT(1))
BEGIN
    DECLARE EXIT HANDLER FOR SQLEXCEPTION 
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;
    
    START TRANSACTION;
    
    -- 如果设置为默认身份，先取消其他默认身份
    IF p_is_default = 1 THEN
        UPDATE community_user_profiles 
        SET is_default = 0 
        WHERE user_id = p_user_id AND is_default = 1;
    END IF;
    
    -- 创建新的社区身份
    INSERT INTO community_user_profiles (
        user_id, community_nickname, community_avatar, bio, 
        personality_tags, background_color, is_default
    ) VALUES (
        p_user_id, p_community_nickname, p_community_avatar, p_bio,
        p_personality_tags, p_background_color, p_is_default
    );
    
    COMMIT;
    
    SELECT LAST_INSERT_ID() AS profile_id;
END
;;
delimiter ;

-- ----------------------------
-- Function structure for fn_count_active_menus
-- ----------------------------
DROP FUNCTION IF EXISTS `fn_count_active_menus`;
delimiter ;;
CREATE FUNCTION `fn_count_active_menus`(p_window_id BIGINT,
    p_date DATE,
    p_meal_type VARCHAR(20))
 RETURNS int
  READS SQL DATA 
  DETERMINISTIC
BEGIN
    DECLARE v_count INT DEFAULT 0;
    
    SELECT COUNT(*) INTO v_count
    FROM menus 
    WHERE window_id = p_window_id 
        AND date = p_date 
        AND meal_type = p_meal_type 
        AND is_active = 1;
    
    RETURN v_count;
END
;;
delimiter ;

-- ----------------------------
-- Function structure for fn_count_standby_menus
-- ----------------------------
DROP FUNCTION IF EXISTS `fn_count_standby_menus`;
delimiter ;;
CREATE FUNCTION `fn_count_standby_menus`(p_window_id BIGINT,
    p_date DATE,
    p_meal_type VARCHAR(20))
 RETURNS int
  READS SQL DATA 
  DETERMINISTIC
BEGIN
    DECLARE v_count INT DEFAULT 0;
    
    SELECT COUNT(*) INTO v_count
    FROM menus 
    WHERE window_id = p_window_id 
        AND date = p_date 
        AND meal_type = p_meal_type 
        AND is_active = 0;
    
    RETURN v_count;
END
;;
delimiter ;

-- ----------------------------
-- Function structure for GetPostAuthorInfo
-- ----------------------------
DROP FUNCTION IF EXISTS `GetPostAuthorInfo`;
delimiter ;;
CREATE FUNCTION `GetPostAuthorInfo`(p_user_id BIGINT,
    p_identity_type VARCHAR(20),
    p_community_profile_id BIGINT)
 RETURNS json
  READS SQL DATA 
  DETERMINISTIC
BEGIN
    DECLARE result JSON;
    
    IF p_identity_type = 'community' AND p_community_profile_id IS NOT NULL THEN
        -- 使用社区身份
        SELECT JSON_OBJECT(
            'id', cp.id,
            'type', 'community',
            'nickname', cp.community_nickname,
            'avatar', cp.community_avatar,
            'bio', cp.bio,
            'background_color', cp.background_color
        ) INTO result
        FROM community_user_profiles cp
        WHERE cp.id = p_community_profile_id AND cp.user_id = p_user_id;
    ELSE
        -- 使用真实身份
        SELECT JSON_OBJECT(
            'id', cu.id,
            'type', 'real',
            'nickname', COALESCE(cu.nickname, cu.username),
            'avatar', cu.avatar,
            'bio', NULL,
            'background_color', '#409eff'
        ) INTO result
        FROM campus_users cu
        WHERE cu.id = p_user_id;
    END IF;
    
    RETURN result;
END
;;
delimiter ;

-- ----------------------------
-- Procedure structure for GetUserCommunityProfiles
-- ----------------------------
DROP PROCEDURE IF EXISTS `GetUserCommunityProfiles`;
delimiter ;;
CREATE PROCEDURE `GetUserCommunityProfiles`(IN p_user_id BIGINT)
BEGIN
    SELECT 
        id,
        user_id,
        community_nickname,
        community_avatar,
        bio,
        personality_tags,
        background_color,
        is_default,
        is_active,
        post_count,
        comment_count,
        like_received_count,
        created_at,
        updated_at
    FROM community_user_profiles 
    WHERE user_id = p_user_id AND is_active = 1
    ORDER BY is_default DESC, created_at DESC;
END
;;
delimiter ;

-- ----------------------------
-- Procedure structure for GetUserSessionStats
-- ----------------------------
DROP PROCEDURE IF EXISTS `GetUserSessionStats`;
delimiter ;;
CREATE PROCEDURE `GetUserSessionStats`(IN p_user_id BIGINT)
BEGIN
    SELECT 
        COUNT(*) AS total_sessions,
        COUNT(CASE WHEN status = 'active' THEN 1 END) AS active_sessions,
        COUNT(CASE WHEN status = 'archived' THEN 1 END) AS archived_sessions,
        SUM(message_count) AS total_messages,
        MAX(last_active_time) AS last_chat_time,
        MIN(created_at) AS first_chat_time
    FROM chat_sessions 
    WHERE user_id = p_user_id 
      AND deleted_at IS NULL;
END
;;
delimiter ;

-- ----------------------------
-- Function structure for get_window_month_income
-- ----------------------------
DROP FUNCTION IF EXISTS `get_window_month_income`;
delimiter ;;
CREATE FUNCTION `get_window_month_income`(p_window_id BIGINT)
 RETURNS decimal(10,2)
  READS SQL DATA 
  DETERMINISTIC
BEGIN
    DECLARE v_month_income DECIMAL(10,2) DEFAULT 0.00;
    
    SELECT COALESCE(SUM(total_income), 0) INTO v_month_income
    FROM window_daily_income 
    WHERE window_id = p_window_id 
      AND income_date >= DATE_FORMAT(NOW(), '%Y-%m-01')
      AND income_date < DATE_ADD(DATE_FORMAT(NOW(), '%Y-%m-01'), INTERVAL 1 MONTH);
    
    RETURN v_month_income;
END
;;
delimiter ;

-- ----------------------------
-- Procedure structure for SetDefaultCommunityProfile
-- ----------------------------
DROP PROCEDURE IF EXISTS `SetDefaultCommunityProfile`;
delimiter ;;
CREATE PROCEDURE `SetDefaultCommunityProfile`(IN p_user_id BIGINT,
    IN p_profile_id BIGINT)
BEGIN
    DECLARE EXIT HANDLER FOR SQLEXCEPTION 
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;
    
    START TRANSACTION;
    
    -- 验证身份是否属于该用户
    IF NOT EXISTS (SELECT 1 FROM community_user_profiles WHERE id = p_profile_id AND user_id = p_user_id) THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = '身份不属于该用户';
    END IF;
    
    -- 取消当前默认身份
    UPDATE community_user_profiles 
    SET is_default = 0 
    WHERE user_id = p_user_id AND is_default = 1;
    
    -- 设置新的默认身份
    UPDATE community_user_profiles 
    SET is_default = 1 
    WHERE id = p_profile_id;
    
    COMMIT;
END
;;
delimiter ;

-- ----------------------------
-- Procedure structure for sync_all_windows_income
-- ----------------------------
DROP PROCEDURE IF EXISTS `sync_all_windows_income`;
delimiter ;;
CREATE PROCEDURE `sync_all_windows_income`()
BEGIN
    DECLARE done INT DEFAULT FALSE;
    DECLARE v_window_id BIGINT;
    DECLARE window_cursor CURSOR FOR 
        SELECT DISTINCT window_id FROM window_daily_income;
    DECLARE CONTINUE HANDLER FOR NOT FOUND SET done = TRUE;
    
    OPEN window_cursor;
    
    read_loop: LOOP
        FETCH window_cursor INTO v_window_id;
        IF done THEN
            LEAVE read_loop;
        END IF;
        
        CALL sync_window_today_income(v_window_id);
    END LOOP;
    
    CLOSE window_cursor;
END
;;
delimiter ;

-- ----------------------------
-- Procedure structure for sync_window_today_income
-- ----------------------------
DROP PROCEDURE IF EXISTS `sync_window_today_income`;
delimiter ;;
CREATE PROCEDURE `sync_window_today_income`(IN p_window_id BIGINT)
BEGIN
    DECLARE v_today_income DECIMAL(10,2) DEFAULT 0.00;
    DECLARE v_total_income DECIMAL(10,2) DEFAULT 0.00;
    
    -- 获取今日收入
    SELECT COALESCE(total_income, 0) INTO v_today_income
    FROM window_daily_income 
    WHERE window_id = p_window_id AND income_date = CURDATE();
    
    -- 计算总收入（累计所有日期）
    SELECT COALESCE(SUM(total_income), 0) INTO v_total_income
    FROM window_daily_income 
    WHERE window_id = p_window_id;
    
    -- 更新window_balance表
    UPDATE window_balance 
    SET 
        today_income = v_today_income,
        total_income = v_total_income,
        update_time = NOW()
    WHERE window_id = p_window_id;
    
    -- 如果window_balance中没有该窗口记录，则插入
    IF ROW_COUNT() = 0 THEN
        INSERT INTO window_balance (window_id, balance, frozen_balance, today_income, total_income, total_withdraw, create_time, update_time)
        VALUES (p_window_id, 0.00, 0.00, v_today_income, v_total_income, 0.00, NOW(), NOW());
    END IF;
    
END
;;
delimiter ;

-- ----------------------------
-- Procedure structure for UpdateCommunityProfileStats
-- ----------------------------
DROP PROCEDURE IF EXISTS `UpdateCommunityProfileStats`;
delimiter ;;
CREATE PROCEDURE `UpdateCommunityProfileStats`(IN p_profile_id BIGINT)
BEGIN
    UPDATE community_user_profiles 
    SET 
        post_count = (
            SELECT COUNT(*) FROM community_posts 
            WHERE community_profile_id = p_profile_id AND status = 'published'
        ),
        comment_count = (
            SELECT COUNT(*) FROM community_comments 
            WHERE community_profile_id = p_profile_id AND status = 'normal'
        ),
        like_received_count = (
            SELECT COALESCE(SUM(p.like_count), 0) + COALESCE(SUM(c.like_count), 0)
            FROM community_posts p
            LEFT JOIN community_comments c ON c.community_profile_id = p_profile_id
            WHERE p.community_profile_id = p_profile_id
        )
    WHERE id = p_profile_id;
END
;;
delimiter ;

SET FOREIGN_KEY_CHECKS = 1;
