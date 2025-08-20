package com.example.demo02.service.impl;

import com.example.demo02.mapper.ChatMessageMapper;
import com.entity.system.ChatMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 聊天消息服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ChatMessageService {
    
    private final ChatMessageMapper chatMessageMapper;
    
    /**
     * 保存消息
     * @param sessionId 会话ID
     * @param role 角色
     * @param content 内容
     * @param sequence 序号
     * @return 保存的消息
     */
    @Transactional
    public ChatMessage saveMessage(Long sessionId, String role, String content, Integer sequence) {
        ChatMessage message = new ChatMessage();
        message.setSessionId(sessionId);
        message.setRole(role);
        message.setContent(content);
        message.setSequence(sequence);
        message.setMessageType("text");
        message.setStatus("sent");
        message.setCreatedAt(LocalDateTime.now());
        message.setUpdatedAt(LocalDateTime.now());
        
        int result = chatMessageMapper.insert(message);
        if (result > 0) {
            log.debug("保存消息成功：会话ID={}, 角色={}, 消息ID={}", sessionId, role, message.getId());
            return message;
        } else {
            log.error("保存消息失败：会话ID={}, 角色={}", sessionId, role);
            throw new RuntimeException("保存消息失败");
        }
    }
    
    /**
     * 保存用户消息
     * @param sessionId 会话ID
     * @param content 消息内容
     * @return 保存的消息
     */
    @Transactional
    public ChatMessage saveUserMessage(Long sessionId, String content) {
        Integer nextSequence = getNextSequence(sessionId);
        return saveMessage(sessionId, "user", content, nextSequence);
    }
    
    /**
     * 保存AI助手消息
     * @param sessionId 会话ID
     * @param content 消息内容
     * @param thinkingTime 思考时间
     * @return 保存的消息
     */
    @Transactional
    public ChatMessage saveAssistantMessage(Long sessionId, String content, Integer thinkingTime) {
        Integer nextSequence = getNextSequence(sessionId);
        ChatMessage message = saveMessage(sessionId, "assistant", content, nextSequence);
        
        // 设置思考时间
        if (thinkingTime != null && thinkingTime > 0) {
            message.setThinkingTime(thinkingTime);
            chatMessageMapper.updateById(message);
        }
        
        return message;
    }
    
    /**
     * 保存失败消息
     * @param sessionId 会话ID
     * @param role 角色
     * @param content 消息内容
     * @param errorMessage 错误信息
     * @return 保存的消息
     */
    @Transactional
    public ChatMessage saveFailedMessage(Long sessionId, String role, String content, String errorMessage) {
        Integer nextSequence = getNextSequence(sessionId);
        
        ChatMessage message = new ChatMessage();
        message.setSessionId(sessionId);
        message.setRole(role);
        message.setContent(content);
        message.setSequence(nextSequence);
        message.setMessageType("text");
        message.setStatus("failed");
        message.setErrorMessage(errorMessage);
        message.setCreatedAt(LocalDateTime.now());
        message.setUpdatedAt(LocalDateTime.now());
        
        int result = chatMessageMapper.insert(message);
        if (result > 0) {
            log.warn("保存失败消息：会话ID={}, 角色={}, 错误={}", sessionId, role, errorMessage);
            return message;
        } else {
            log.error("保存失败消息失败：会话ID={}, 角色={}", sessionId, role);
            throw new RuntimeException("保存失败消息失败");
        }
    }
    
    /**
     * 获取会话的所有消息
     * @param sessionId 会话ID
     * @return 消息列表
     */
    public List<ChatMessage> getSessionMessages(Long sessionId) {
        return chatMessageMapper.findBySessionId(sessionId);
    }





    /**
     * 获取会话的最新消息
     * @param sessionId 会话ID
     * @param limit 限制数量
     * @return 最新消息列表
     */
    public List<ChatMessage> getLatestMessages(Long sessionId, Integer limit) {
        return chatMessageMapper.findLatestBySessionId(sessionId, limit);
    }
    
    /**
     * 获取会话的最后一条消息
     * @param sessionId 会话ID
     * @return 最后一条消息
     */
    public ChatMessage getLastMessage(Long sessionId) {
        return chatMessageMapper.findLastMessageBySessionId(sessionId);
    }
    
    /**
     * 获取会话中指定角色的消息
     * @param sessionId 会话ID
     * @param role 角色
     * @return 消息列表
     */
    public List<ChatMessage> getMessagesByRole(Long sessionId, String role) {
        return chatMessageMapper.findBySessionIdAndRole(sessionId, role);
    }
    
    /**
     * 获取会话的消息数量
     * @param sessionId 会话ID
     * @return 消息数量
     */
    public Integer getMessageCount(Long sessionId) {
        return chatMessageMapper.countBySessionId(sessionId);
    }
    
    /**
     * 更新消息状态
     * @param messageId 消息ID
     * @param status 新状态
     * @return 更新结果
     */
    @Transactional
    public boolean updateMessageStatus(Long messageId, String status) {
        int result = chatMessageMapper.updateStatus(messageId, status);
        if (result > 0) {
            log.debug("更新消息状态成功：消息ID={}, 新状态={}", messageId, status);
            return true;
        } else {
            log.warn("更新消息状态失败：消息ID={}, 新状态={}", messageId, status);
            return false;
        }
    }
    
    /**
     * 删除会话的所有消息（逻辑删除）
     * @param sessionId 会话ID
     * @return 删除数量
     */
    @Transactional
    public int deleteSessionMessages(Long sessionId) {
        int result = chatMessageMapper.deleteBySessionId(sessionId);
        if (result > 0) {
            log.info("删除会话消息成功：会话ID={}, 删除数量={}", sessionId, result);
        } else {
            log.warn("删除会话消息：会话ID={}, 无消息需要删除", sessionId);
        }
        return result;
    }
    
    /**
     * 获取失败的消息
     * @param sessionId 会话ID
     * @return 失败消息列表
     */
    public List<ChatMessage> getFailedMessages(Long sessionId) {
        return chatMessageMapper.findFailedMessagesBySessionId(sessionId);
    }
    
    /**
     * 重试失败的消息
     * @param messageId 消息ID
     * @return 更新结果
     */
    @Transactional
    public boolean retryFailedMessage(Long messageId) {
        return updateMessageStatus(messageId, "sending");
    }
    
    /**
     * 获取下一个序号
     * @param sessionId 会话ID
     * @return 下一个序号
     */
    private Integer getNextSequence(Long sessionId) {
        Integer maxSequence = chatMessageMapper.getMaxSequenceBySessionId(sessionId);
        return maxSequence + 1;
    }
    
    /**
     * 构建聊天历史（用于AI调用）
     * @param sessionId 会话ID
     * @param includeSystemPrompt 是否包含系统提示词
     * @return 聊天历史文本
     */
    public String buildChatHistory(Long sessionId, boolean includeSystemPrompt) {
        List<ChatMessage> messages = getSessionMessages(sessionId);
        
        StringBuilder history = new StringBuilder();
        
        // 如果需要，添加统一的GUET食堂助手系统提示词
        if (includeSystemPrompt) {
            history.append("系统：").append("你是GUET（桂林电子科技大学）官方食堂AI助手【饭小团】，请以专业亲切的方式为师生提供餐饮服务，专注于食堂相关问题。").append("\n\n");
        }
        
        // 添加对话历史
        for (ChatMessage message : messages) {
            if ("user".equals(message.getRole())) {
                history.append("用户：").append(message.getContent()).append("\n");
            } else if ("assistant".equals(message.getRole())) {
                history.append("饭小团：").append(message.getContent()).append("\n");
            }
        }
        
        return history.toString();
    }
    
    /**
     * 转换为DTO格式的消息列表（用于前端）
     * @param messages 数据库消息列表
     * @return DTO消息列表
     */
    public List<ChatMessage> convertToDto(List<ChatMessage> messages) {
        return messages.stream()
                .map(this::convertToDto)
                .toList();
    }
    
    /**
     * 转换单个消息为DTO格式
     * @param message 数据库消息
     * @return DTO消息
     */
    public ChatMessage convertToDto(ChatMessage message) {
        ChatMessage dto = new ChatMessage();
        dto.setRole(message.getRole());
        dto.setContent(message.getContent());
        return dto;
    }
} 