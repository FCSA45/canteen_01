package com.entity.system;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 聊天会话实体
 */
@Data
@TableName("chat_sessions")
public class ChatSession {
    
    /**
     * 会话ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 用户ID - 关联campus_users表
     */
    @TableField("user_id")
    private Long userId;
    
    /**
     * 会话标题
     */
    @TableField("title")
    private String title;
    
    /**
     * 会话摘要/描述
     */
    @TableField("summary")
    private String summary;
    
    /**
     * 最后一条消息内容
     */
    @TableField("last_message")
    private String lastMessage;
    
    /**
     * 最后活跃时间
     */
    @TableField("last_active_time")
    private LocalDateTime lastActiveTime;
    
    /**
     * 创建时间
     */
    @TableField(value = "created_at", fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
    
    /**
     * 更新时间
     */
    @TableField(value = "updated_at", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
    
    /**
     * 逻辑删除标记
     */
    @TableLogic(value = "null", delval = "now()")
    @TableField("deleted_at")
    private LocalDateTime deletedAt;
    
    /**
     * 会话状态：active-活跃，archived-归档
     */
    @TableField("status")
    private String status = "active";
    
    /**
     * 消息数量
     */
    @TableField("message_count")
    private Integer messageCount = 0;
} 