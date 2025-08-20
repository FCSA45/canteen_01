package com.example.demo02.service.impl;

import com.example.demo02.mapper.ChatSessionMapper;

import com.entity.system.ChatSession;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 聊天会话服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ChatSessionService {

    @Autowired
    private final ChatSessionMapper chatSessionMapper;
    
    /**
     * 创建新的聊天会话
     * @param userId 用户ID
     * @param title 会话标题
     * @return 创建的会话
     */
    @Transactional
    public ChatSession createSession(Long userId, String title) {
        ChatSession session = new ChatSession();
        session.setUserId(userId);
        session.setTitle(StringUtils.hasText(title) ? title : "新的对话");
        session.setStatus("active");
        session.setMessageCount(0);
        session.setLastActiveTime(LocalDateTime.now());
        session.setCreatedAt(LocalDateTime.now());
        session.setUpdatedAt(LocalDateTime.now());
        
        int result = chatSessionMapper.insert(session);
        if (result > 0) {
            log.info("创建会话成功：用户ID={}, 会话ID={}, 标题={}", userId, session.getId(), title);
            return session;
        } else {
            log.error("创建会话失败：用户ID={}, 标题={}", userId, title);
            throw new RuntimeException("创建会话失败");
        }
    }
    
    /**
     * 获取用户的活跃会话列表
     * @param userId 用户ID
     * @return 会话列表
     */
    public List<ChatSession> getUserActiveSessions(Long userId) {
        return chatSessionMapper.findActiveSessionsByUserId(userId);
    }
    
    /**
     * 获取用户最近的会话
     * @param userId 用户ID
     * @param limit 限制数量
     * @return 最近会话列表
     */
    public List<ChatSession> getUserRecentSessions(Long userId, Integer limit) {
        return chatSessionMapper.findRecentSessionsByUserId(userId, limit);
    }
    
    /**
     * 根据用户ID和会话ID获取会话
     * @param userId 用户ID
     * @param sessionId 会话ID
     * @return 会话信息
     */
    public ChatSession getSessionByUserAndId(Long userId, Long sessionId) {
        return chatSessionMapper.findByUserIdAndSessionId(userId, sessionId);
    }
    
    /**
     * 更新会话的最后消息和活跃时间
     * @param sessionId 会话ID
     * @param lastMessage 最后消息内容
     * @return 更新结果
     */
    @Transactional
    public boolean updateLastMessage(Long sessionId, String lastMessage) {
        // 截断过长的消息内容用于显示
        String displayMessage = lastMessage;
        if (displayMessage.length() > 100) {
            displayMessage = displayMessage.substring(0, 100) + "...";
        }
        
        int result = chatSessionMapper.updateLastMessage(sessionId, displayMessage, LocalDateTime.now());
        if (result > 0) {
            log.debug("更新会话最后消息成功：会话ID={}", sessionId);
            return true;
        } else {
            log.warn("更新会话最后消息失败：会话ID={}", sessionId);
            return false;
        }
    }
    
    /**
     * 增加会话的消息数量
     * @param sessionId 会话ID
     * @param increment 增量
     * @return 更新结果
     */
    @Transactional
    public boolean incrementMessageCount(Long sessionId, Integer increment) {
        int result = chatSessionMapper.updateMessageCount(sessionId, increment);
        if (result > 0) {
            log.debug("更新会话消息数量成功：会话ID={}, 增量={}", sessionId, increment);
            return true;
        } else {
            log.warn("更新会话消息数量失败：会话ID={}, 增量={}", sessionId, increment);
            return false;
        }
    }
    
    /**
     * 删除会话（逻辑删除）
     * @param userId 用户ID
     * @param sessionId 会话ID
     * @return 删除结果
     */
    @Transactional
    public boolean deleteSession(Long userId, Long sessionId) {
        // 验证会话属于该用户
        ChatSession session = getSessionByUserAndId(userId, sessionId);
        if (session == null) {
            log.warn("删除会话失败：会话不存在或不属于该用户，用户ID={}, 会话ID={}", userId, sessionId);
            return false;
        }
        
        // 手动设置 updated_at 字段以避免数据库约束错误
        session.setUpdatedAt(LocalDateTime.now());
        int updateResult = chatSessionMapper.updateById(session);
        if (updateResult <= 0) {
            log.error("更新会话时间戳失败：用户ID={}, 会话ID={}", userId, sessionId);
            return false;
        }
        
        // 执行逻辑删除
        int result = chatSessionMapper.deleteById(sessionId);
        if (result > 0) {
            log.info("删除会话成功：用户ID={}, 会话ID={}", userId, sessionId);
            return true;
        } else {
            log.error("删除会话失败：用户ID={}, 会话ID={}", userId, sessionId);
            return false;
        }
    }
    
    /**
     * 归档会话
     * @param userId 用户ID
     * @param sessionId 会话ID
     * @return 归档结果
     */
    @Transactional
    public boolean archiveSession(Long userId, Long sessionId) {
        int result = chatSessionMapper.archiveSession(sessionId, userId);
        if (result > 0) {
            log.info("归档会话成功：用户ID={}, 会话ID={}", userId, sessionId);
            return true;
        } else {
            log.warn("归档会话失败：用户ID={}, 会话ID={}", userId, sessionId);
            return false;
        }
    }
    
    /**
     * 更新会话标题
     * @param userId 用户ID
     * @param sessionId 会话ID
     * @param title 新标题
     * @return 更新结果
     */
    @Transactional
    public boolean updateSessionTitle(Long userId, Long sessionId, String title) {
        // 验证会话属于该用户
        ChatSession session = getSessionByUserAndId(userId, sessionId);
        if (session == null) {
            log.warn("更新会话标题失败：会话不存在或不属于该用户，用户ID={}, 会话ID={}", userId, sessionId);
            return false;
        }
        
        session.setTitle(title);
        session.setUpdatedAt(LocalDateTime.now());
        
        int result = chatSessionMapper.updateById(session);
        if (result > 0) {
            log.info("更新会话标题成功：用户ID={}, 会话ID={}, 新标题={}", userId, sessionId, title);
            return true;
        } else {
            log.error("更新会话标题失败：用户ID={}, 会话ID={}, 新标题={}", userId, sessionId, title);
            return false;
        }
    }
    
    /**
     * 生成会话标题（基于第一条用户消息）
     * @param firstUserMessage 第一条用户消息
     * @return 生成的标题
     */
    public String generateSessionTitle(String firstUserMessage) {
        if (!StringUtils.hasText(firstUserMessage)) {
            return "新的对话";
        }
        
        // 提取前30个字符作为标题
        String title = firstUserMessage.trim();
        if (title.length() > 30) {
            title = title.substring(0, 30) + "...";
        }
        
        return title;
    }
} 