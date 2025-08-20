package com.example.demo02.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 聊天会话响应 DTO
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ChatSessionResponse {
    
    /**
     * 会话ID
     */
    private Long id;
    
    /**
     * 会话标题
     */
    private String title;
    
    /**
     * 会话摘要/描述
     */
    private String summary;
    
    /**
     * 最后一条消息内容
     */
    private String lastMessage;
    
    /**
     * 最后活跃时间
     */
    private LocalDateTime lastActiveTime;
    
    /**
     * 创建时间
     */
    private LocalDateTime createdAt;
    
    /**
     * 会话状态：active-活跃，archived-归档
     */
    private String status;
    
    /**
     * 消息数量
     */
    private Integer messageCount;
    
    /**
     * 会话消息列表（可选，用于获取完整会话时）
     */
    private List<ChatMessageResponse> messages;
    
    /**
     * 消息响应 DTO（嵌套类）
     */
    @Data
    public static class ChatMessageResponse {
        
        /**
         * 消息ID
         */
        private Long id;
        
        /**
         * 消息角色：user-用户，assistant-AI助手
         */
        private String role;
        
        /**
         * 消息内容
         */
        private String content;
        
        /**
         * 消息类型：text-文本，image-图片，file-文件
         */
        private String messageType;
        
        /**
         * 消息状态：sending-发送中，sent-已发送，failed-发送失败
         */
        private String status;
        
        /**
         * AI思考时间（秒）
         */
        private Integer thinkingTime;
        
        /**
         * 消息顺序
         */
        private Integer sequence;
        
        /**
         * 创建时间
         */
        private LocalDateTime createdAt;
        
        /**
         * 错误信息（发送失败时）
         */
        private String errorMessage;
    }
} 