package com.entity.system;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 聊天消息实体
 */
@Data
@TableName("chat_messages")
public class ChatMessage {
    
    /**
     * 消息ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 会话ID - 关联聊天会话表
     */
    @TableField("session_id")
    private Long sessionId;
    
    /**
     * 消息角色：user-用户，assistant-AI助手，system-系统
     */
    @TableField("role")
    private String role;
    
    /**
     * 消息内容
     */
    @TableField("content")
    private String content;
    
    /**
     * 消息类型：text-文本，image-图片，file-文件
     */
    @TableField("message_type")
    private String messageType = "text";
    
    /**
     * 消息状态：sending-发送中，sent-已发送，failed-发送失败
     */
    @TableField("status")
    private String status = "sent";
    
    /**
     * AI思考时间（秒）
     */
    @TableField("thinking_time")
    private Integer thinkingTime;
    
    /**
     * 消息顺序
     */
    @TableField("sequence")
    private Integer sequence;
    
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
     * 扩展字段：JSON格式存储额外信息
     */
    @TableField("extra_data")
    private String extraData;
    
    /**
     * 错误信息（发送失败时记录）
     */
    @TableField("error_message")
    private String errorMessage;
} 