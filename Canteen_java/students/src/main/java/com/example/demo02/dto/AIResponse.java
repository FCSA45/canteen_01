package com.example.demo02.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * AI响应数据传输对象
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class AIResponse {
    
    /**
     * AI回复消息内容
     */
    private String message;
    
    /**
     * 会话ID
     */
    private Long sessionId;
    
    /**
     * AI思考时间（秒）
     */
    private Integer thinkingTime;
} 