package com.example.demo02.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

/**
 * 聊天请求 DTO
 */
@Data
public class ChatRequest {
    
    /**
     * 会话ID（可选，新会话时为空）
     */
    private Long sessionId;
    
    /**
     * 消息历史记录
     */
    @NotEmpty(message = "消息列表不能为空")
    @Valid
    private List<ChatMessageDTO> messages;
    
    /**
     * 是否创建新会话（true-强制创建新会话，false-使用现有会话或创建新会话）
     */
    private Boolean createNewSession = false;
    
    /**
     * 会话标题（创建新会话时使用）
     */
    private String sessionTitle;
} 