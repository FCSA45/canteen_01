package com.example.demo02.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 聊天会话请求 DTO
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ChatSessionRequest {
    
    /**
     * 会话标题
     */
    @Size(max = 100, message = "会话标题不能超过100个字符")
    private String title;
    
    /**
     * 会话摘要/描述
     */
    @Size(max = 500, message = "会话摘要不能超过500个字符")
    private String summary;
    
    /**
     * 操作类型：create-创建，update-更新，delete-删除，archive-归档
     */
    @NotBlank(message = "操作类型不能为空")
    private String action;
    
    /**
     * 会话ID（更新、删除、归档操作时需要）
     */
    private Long sessionId;
} 