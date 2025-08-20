package com.example.demo02.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.entity.system.ChatSession;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 聊天会话数据访问层
 */
@Mapper
public interface ChatSessionMapper extends BaseMapper<ChatSession> {
    
    /**
     * 根据用户ID获取活跃的会话列表
     * @param userId 用户ID
     * @return 会话列表
     */
    List<ChatSession> findActiveSessionsByUserId(@Param("userId") Long userId);
    
    /**
     * 根据用户ID和会话ID获取会话
     * @param userId 用户ID
     * @param sessionId 会话ID
     * @return 会话信息
     */
    ChatSession findByUserIdAndSessionId(@Param("userId") Long userId, @Param("sessionId") Long sessionId);
    
    /**
     * 更新会话的最后活跃时间和最后消息
     * @param sessionId 会话ID
     * @param lastMessage 最后消息内容
     * @param lastActiveTime 最后活跃时间
     * @return 更新结果
     */
    int updateLastMessage(@Param("sessionId") Long sessionId, 
                         @Param("lastMessage") String lastMessage, 
                         @Param("lastActiveTime") LocalDateTime lastActiveTime);
    
    /**
     * 更新会话消息数量
     * @param sessionId 会话ID
     * @param increment 增量（可为负数）
     * @return 更新结果
     */
    int updateMessageCount(@Param("sessionId") Long sessionId, @Param("increment") Integer increment);
    
    /**
     * 获取用户最近的会话
     * @param userId 用户ID
     * @param limit 限制数量
     * @return 最近会话列表
     */
    List<ChatSession> findRecentSessionsByUserId(@Param("userId") Long userId, @Param("limit") Integer limit);
    
    /**
     * 归档会话
     * @param sessionId 会话ID
     * @param userId 用户ID
     * @return 更新结果
     */
    int archiveSession(@Param("sessionId") Long sessionId, @Param("userId") Long userId);
} 