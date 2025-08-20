package com.example.demo02.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 聊天消息 DTO
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ChatMessageDTO {
    
    /**
     * 消息角色：user 或 assistant
     */
    @NotBlank(message = "消息角色不能为空")
    private String role;
    
    /**
     * 消息内容
     */
    @NotBlank(message = "消息内容不能为空")
    private String content;
} 