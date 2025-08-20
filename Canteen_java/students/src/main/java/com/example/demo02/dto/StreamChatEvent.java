package com.example.demo02.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 流式聊天事件DTO
 * 用于Server-Sent Events响应
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class StreamChatEvent {
    
    /**
     * 事件类型：start, message, complete, error
     */
    private String type;
    
    /**
     * 事件数据
     */
    private Object data;
    
    /**
     * 会话ID
     */
    private Long sessionId;
    
    /**
     * 时间戳
     */
    private Long timestamp;
    
    /**
     * 创建开始事件
     */
    public static StreamChatEvent start(Long sessionId) {
        return new StreamChatEvent("start", "会话开始", sessionId, System.currentTimeMillis());
    }
    
    /**
     * 创建消息事件
     */
    public static StreamChatEvent message(String content, Long sessionId) {
        return new StreamChatEvent("message", content, sessionId, System.currentTimeMillis());
    }
    
    /**
     * 创建完成事件
     */
    public static StreamChatEvent complete(AIResponse response) {
        return new StreamChatEvent("complete", response, response.getSessionId(), System.currentTimeMillis());
    }
    
    /**
     * 创建错误事件
     */
    public static StreamChatEvent error(String errorMessage, Long sessionId) {
        return new StreamChatEvent("error", errorMessage, sessionId, System.currentTimeMillis());
    }
} 