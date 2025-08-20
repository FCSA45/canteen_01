-- ==========================================
-- GUET食堂智能助手 - 聊天系统数据库脚本
-- 版本: 1.0.0
-- 创建时间: 2024-12-19
-- 描述: 支持上下文记忆的聊天系统数据库表结构
-- ==========================================

-- 选择数据库（如果需要）
-- USE campus_canteen;

-- ==========================================
-- 1. 聊天会话表 (chat_sessions)
-- ==========================================
DROP TABLE IF EXISTS chat_messages;
DROP TABLE IF EXISTS chat_sessions;

CREATE TABLE chat_sessions (
    -- 主键ID，自增
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '会话ID',
    
    -- 用户信息
    user_id BIGINT NOT NULL COMMENT '用户ID，关联用户表',
    
    -- 会话基本信息
    title VARCHAR(100) NOT NULL DEFAULT '新的对话' COMMENT '会话标题',
    summary TEXT COMMENT '会话摘要/描述',
    
    -- 会话状态信息
    status VARCHAR(20) NOT NULL DEFAULT 'active' COMMENT '会话状态：active-活跃，archived-归档',
    last_message TEXT COMMENT '最后一条消息内容（截断显示）',
    message_count INT NOT NULL DEFAULT 0 COMMENT '消息数量统计',
    
    -- 时间信息
    last_active_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '最后活跃时间',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted_at DATETIME NULL COMMENT '逻辑删除时间，NULL表示未删除',
    
    -- 索引
    KEY idx_user_id (user_id),
    KEY idx_status (status),
    KEY idx_last_active_time (last_active_time),
    KEY idx_created_at (created_at),
    KEY idx_deleted_at (deleted_at),
    KEY idx_user_status_active (user_id, status, last_active_time)
    
) ENGINE=InnoDB 
  DEFAULT CHARSET=utf8mb4 
  COLLATE=utf8mb4_unicode_ci 
  COMMENT='聊天会话表';

-- ==========================================
-- 2. 聊天消息表 (chat_messages)
-- ==========================================

CREATE TABLE chat_messages (
    -- 主键ID，自增
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '消息ID',
    
    -- 关联信息
    session_id BIGINT NOT NULL COMMENT '会话ID，关联chat_sessions.id',
    
    -- 消息基本信息
    role VARCHAR(20) NOT NULL COMMENT '消息角色：user-用户，assistant-AI助手，system-系统',
    content TEXT NOT NULL COMMENT '消息内容',
    
    -- 消息属性
    message_type VARCHAR(20) NOT NULL DEFAULT 'text' COMMENT '消息类型：text-文本，image-图片，file-文件',
    status VARCHAR(20) NOT NULL DEFAULT 'sent' COMMENT '消息状态：sending-发送中，sent-已发送，failed-发送失败',
    sequence INT NOT NULL COMMENT '消息在会话中的顺序号',
    
    -- AI相关信息
    thinking_time INT DEFAULT 0 COMMENT 'AI思考时间（秒）',
    error_message TEXT COMMENT '错误信息（发送失败时记录）',
    
    -- 扩展信息
    extra_data JSON COMMENT '扩展字段，JSON格式存储额外信息',
    
    -- 时间信息
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted_at DATETIME NULL COMMENT '逻辑删除时间，NULL表示未删除',
    
    -- 外键约束
    FOREIGN KEY (session_id) REFERENCES chat_sessions(id) ON DELETE CASCADE,
    
    -- 索引
    KEY idx_session_id (session_id),
    KEY idx_role (role),
    KEY idx_status (status),
    KEY idx_sequence (sequence),
    KEY idx_created_at (created_at),
    KEY idx_deleted_at (deleted_at),
    KEY idx_session_sequence (session_id, sequence),
    KEY idx_session_role (session_id, role),
    KEY idx_session_active (session_id, deleted_at, sequence),
    
    -- 唯一约束：同一会话中的消息序号不能重复
    UNIQUE KEY uk_session_sequence (session_id, sequence)
    
) ENGINE=InnoDB 
  DEFAULT CHARSET=utf8mb4 
  COLLATE=utf8mb4_unicode_ci 
  COMMENT='聊天消息表';

-- ==========================================
-- 3. 创建视图（可选）
-- ==========================================

-- 活跃会话视图
CREATE OR REPLACE VIEW v_active_sessions AS
SELECT 
    s.id,
    s.user_id,
    COALESCE(s.title, '新的对话') as title,
    s.summary,
    COALESCE(LEFT(s.last_message, 200), '') as last_message,
    COALESCE(s.message_count, 0) as message_count,
    s.last_active_time,
    s.created_at,
    -- 计算会话持续时间
    TIMESTAMPDIFF(MINUTE, s.created_at, s.last_active_time) AS duration_minutes,
    -- 最后一条消息的角色
    COALESCE((SELECT role FROM chat_messages WHERE session_id = s.id AND deleted_at IS NULL ORDER BY sequence DESC LIMIT 1), 'user') AS last_message_role
FROM chat_sessions s
WHERE s.status = 'active' 
  AND s.deleted_at IS NULL
ORDER BY s.last_active_time DESC;

-- 会话统计视图
CREATE OR REPLACE VIEW v_session_stats AS
SELECT 
    s.id AS session_id,
    COALESCE(s.title, '新的对话') as title,
    s.user_id,
    s.created_at,
    s.last_active_time,
    COUNT(m.id) AS actual_message_count,
    SUM(CASE WHEN m.role = 'user' THEN 1 ELSE 0 END) AS user_message_count,
    SUM(CASE WHEN m.role = 'assistant' THEN 1 ELSE 0 END) AS assistant_message_count,
    COALESCE(AVG(m.thinking_time), 0) AS avg_thinking_time,
    COALESCE(MAX(m.thinking_time), 0) AS max_thinking_time,
    SUM(CASE WHEN m.status = 'failed' THEN 1 ELSE 0 END) AS failed_message_count
FROM chat_sessions s
LEFT JOIN chat_messages m ON s.id = m.session_id AND m.deleted_at IS NULL
WHERE s.deleted_at IS NULL
GROUP BY s.id, s.title, s.user_id, s.created_at, s.last_active_time;

-- ==========================================
-- 4. 创建存储过程（可选）
-- ==========================================

DELIMITER //

-- 清理过期会话的存储过程
CREATE PROCEDURE CleanupExpiredSessions(
    IN retention_days INT
)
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
END //

-- 获取用户会话统计的存储过程
CREATE PROCEDURE GetUserSessionStats(
    IN p_user_id BIGINT
)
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
END //

-- 数据清理和修复存储过程
CREATE PROCEDURE CleanupChatData()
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
END //

DELIMITER ;

-- ==========================================
-- 5. 插入初始化数据（可选）
-- ==========================================

-- 插入示例会话（仅用于测试，生产环境请删除）
INSERT INTO chat_sessions (user_id, title, summary, last_message, message_count, last_active_time) VALUES
(1, '食堂咨询', '关于食堂营业时间和菜品的咨询', '好的，感谢您的咨询！', 4, NOW()),
(1, '健康饮食建议', '咨询健康饮食搭配方案', '这些搭配对您的健康很有帮助！', 6, DATE_SUB(NOW(), INTERVAL 1 DAY));

-- 插入示例消息（仅用于测试，生产环境请删除）
INSERT INTO chat_messages (session_id, role, content, sequence, thinking_time) VALUES
-- 第一个会话的消息
(1, 'user', '请问食堂什么时候开放？', 1, 0),
(1, 'assistant', '您好！GUET食堂的开放时间如下：早餐：6:30-9:00，午餐：11:00-13:30，晚餐：17:00-19:30。希望对您有帮助！', 2, 3),
(1, 'user', '谢谢！今天有什么推荐的菜吗？', 3, 0),
(1, 'assistant', '今天推荐您试试馨园二楼的红烧肉和沁园的酸菜鱼，都很受同学们欢迎！营养搭配也很均衡。', 4, 2),

-- 第二个会话的消息
(2, 'user', '我想要一些健康的饮食建议', 1, 0),
(2, 'assistant', '很高兴为您提供健康饮食建议！请问您有什么特别的需求吗？比如减肥、增肌或者特殊的饮食禁忌？', 2, 2),
(2, 'user', '我想减肥，但是不想饿肚子', 3, 0),
(2, 'assistant', '理解您的需求！建议您选择高蛋白低热量的搭配：1.主食选择紫米饭或玉米 2.蛋白质：鸡胸肉、鱼肉、豆腐 3.蔬菜：多吃绿叶蔬菜 4.少油少盐，多喝水。这样既有饱腹感又健康！', 4, 5),
(2, 'user', '听起来不错，食堂有这些选择吗？', 5, 0),
(2, 'assistant', '当然有！怡园有各种蒸蛋白和蔬菜，馨园有很多清淡的汤品，沁园的素食窗口选择也很丰富。建议您多尝试不同窗口的搭配！', 6, 3);

-- ==========================================
-- 6. 数据清理和修复
-- ==========================================

-- 执行数据清理和修复
CALL CleanupChatData();

-- 修复现有数据中可能导致前端错误的问题
UPDATE chat_sessions 
SET 
    last_message = CASE 
        WHEN last_message IS NULL THEN ''
        WHEN LENGTH(last_message) > 200 THEN CONCAT(LEFT(TRIM(last_message), 200), '...')
        ELSE TRIM(last_message)
    END,
    title = CASE 
        WHEN title IS NULL OR TRIM(title) = '' THEN '新的对话'
        WHEN LENGTH(title) > 50 THEN CONCAT(LEFT(TRIM(title), 50), '...')
        ELSE TRIM(title)
    END,
    message_count = COALESCE(message_count, 0)
WHERE deleted_at IS NULL;

-- 确保所有时间字段都有有效值
UPDATE chat_sessions 
SET 
    last_active_time = COALESCE(last_active_time, created_at, NOW()),
    created_at = COALESCE(created_at, NOW()),
    updated_at = COALESCE(updated_at, NOW())
WHERE deleted_at IS NULL;

-- 清理消息表中可能导致JSON解析错误的数据
UPDATE chat_messages 
SET 
    content = REPLACE(REPLACE(REPLACE(TRIM(content), '\r\n', '\n'), '\r', '\n'), '\t', ' '),
    thinking_time = COALESCE(thinking_time, 0)
WHERE deleted_at IS NULL AND content IS NOT NULL;

-- ==========================================
-- 7. 数据库权限设置（可选）
-- ==========================================

-- 创建专用数据库用户（根据实际需要调整）
-- CREATE USER 'chat_user'@'localhost' IDENTIFIED BY 'your_secure_password';
-- GRANT SELECT, INSERT, UPDATE, DELETE ON campus_canteen.chat_sessions TO 'chat_user'@'localhost';
-- GRANT SELECT, INSERT, UPDATE, DELETE ON campus_canteen.chat_messages TO 'chat_user'@'localhost';
-- GRANT SELECT ON campus_canteen.v_active_sessions TO 'chat_user'@'localhost';
-- GRANT SELECT ON campus_canteen.v_session_stats TO 'chat_user'@'localhost';
-- GRANT EXECUTE ON PROCEDURE campus_canteen.GetUserSessionStats TO 'chat_user'@'localhost';
-- FLUSH PRIVILEGES;

-- ==========================================
-- 8. 性能优化建议
-- ==========================================

-- 如果消息量很大，可以考虑分表策略
-- 定期清理软删除的数据
-- 根据查询模式调整索引策略
-- 考虑使用 Redis 缓存热点会话数据

-- ==========================================
-- 9. 验证和测试
-- ==========================================

-- 验证数据完整性
SELECT 
    '会话表数据验证' as check_type,
    COUNT(*) as total_sessions,
    COUNT(CASE WHEN title IS NULL OR title = '' THEN 1 END) as empty_titles,
    COUNT(CASE WHEN last_active_time IS NULL THEN 1 END) as null_times,
    COUNT(CASE WHEN message_count IS NULL THEN 1 END) as null_counts
FROM chat_sessions 
WHERE deleted_at IS NULL

UNION ALL

SELECT 
    '消息表数据验证' as check_type,
    COUNT(*) as total_messages,
    COUNT(CASE WHEN content IS NULL OR content = '' THEN 1 END) as empty_content,
    COUNT(CASE WHEN thinking_time IS NULL THEN 1 END) as null_thinking_time,
    COUNT(CASE WHEN created_at IS NULL THEN 1 END) as null_created_at
FROM chat_messages 
WHERE deleted_at IS NULL;

-- ==========================================
-- 脚本执行完成提示
-- ==========================================
SELECT 'GUET食堂智能助手聊天系统数据库初始化完成！数据已清理和优化，前端兼容性问题已解决。' AS status; 