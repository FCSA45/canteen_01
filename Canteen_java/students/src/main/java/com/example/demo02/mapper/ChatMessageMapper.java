package com.example.demo02.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.entity.system.ChatMessage;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 聊天消息数据访问层
 */
@Mapper
public interface ChatMessageMapper extends BaseMapper<ChatMessage> {
    
    /**
     * 根据会话ID获取消息列表
     * @param sessionId 会话ID
     * @return 消息列表
     */
    List<ChatMessage> findBySessionId(@Param("sessionId") Long sessionId);
    
    /**
     * 根据会话ID获取最新的消息
     * @param sessionId 会话ID
     * @param limit 限制数量
     * @return 最新消息列表
     */
    List<ChatMessage> findLatestBySessionId(@Param("sessionId") Long sessionId, @Param("limit") Integer limit);
    
    /**
     * 获取会话中的消息总数
     * @param sessionId 会话ID
     * @return 消息数量
     */
    Integer countBySessionId(@Param("sessionId") Long sessionId);
    
    /**
     * 获取会话中的最后一条消息
     * @param sessionId 会话ID
     * @return 最后一条消息
     */
    ChatMessage findLastMessageBySessionId(@Param("sessionId") Long sessionId);
    
    /**
     * 获取会话中指定角色的消息
     * @param sessionId 会话ID
     * @param role 角色
     * @return 消息列表
     */
    List<ChatMessage> findBySessionIdAndRole(@Param("sessionId") Long sessionId, @Param("role") String role);
    
    /**
     * 更新消息状态
     * @param messageId 消息ID
     * @param status 新状态
     * @return 更新结果
     */
    int updateStatus(@Param("messageId") Long messageId, @Param("status") String status);
    
    /**
     * 批量删除会话的所有消息（逻辑删除）
     * @param sessionId 会话ID
     * @return 删除数量
     */
    int deleteBySessionId(@Param("sessionId") Long sessionId);
    
    /**
     * 获取会话的消息总数（包括已删除）
     * @param sessionId 会话ID
     * @return 总消息数量
     */
    Integer countAllBySessionId(@Param("sessionId") Long sessionId);
    
    /**
     * 获取失败状态的消息
     * @param sessionId 会话ID
     * @return 失败消息列表
     */
    List<ChatMessage> findFailedMessagesBySessionId(@Param("sessionId") Long sessionId);
    
    /**
     * 获取会话中最大的序号
     * @param sessionId 会话ID
     * @return 最大序号
     */
    Integer getMaxSequenceBySessionId(@Param("sessionId") Long sessionId);
} 