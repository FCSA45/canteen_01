package com.example.demo01.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.entity.community.CommunityComment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 社区评论管理Mapper
 * 
 * @author System
 * @since 2025-01-21
 */
@Mapper
public interface CommunityCommentMapper extends BaseMapper<CommunityComment> {
    
    /**
     * 分页查询评论列表（包含用户和帖子信息）
     * @param page 分页参数
     * @param params 查询参数
     * @return 评论列表
     */
    IPage<Map<String, Object>> selectCommentsPageWithDetails(@Param("page") Page<CommunityComment> page, 
                                                             @Param("params") Map<String, Object> params);
    
    /**
     * 查询评论详情（包含用户和帖子信息）
     * @param commentId 评论ID
     * @return 评论详情
     */
    Map<String, Object> selectCommentDetailWithDetails(@Param("commentId") Long commentId);
    
    /**
     * 根据帖子ID查询评论列表
     * @param page 分页参数
     * @param postId 帖子ID
     * @return 评论列表
     */
    IPage<Map<String, Object>> selectCommentsByPostId(@Param("page") Page<CommunityComment> page, 
                                                      @Param("postId") Long postId);
    
    /**
     * 根据用户ID查询评论列表
     * @param page 分页参数
     * @param userId 用户ID
     * @return 评论列表
     */
    IPage<Map<String, Object>> selectCommentsByUserId(@Param("page") Page<CommunityComment> page, 
                                                      @Param("userId") Long userId);
    
    /**
     * 查询待审核评论列表
     * @param page 分页参数
     * @param params 查询参数
     * @return 待审核评论列表
     */
    IPage<Map<String, Object>> selectPendingComments(@Param("page") Page<CommunityComment> page, 
                                                     @Param("params") Map<String, Object> params);
    
    /**
     * 统计评论数量按状态
     * @return 统计结果
     */
    List<Map<String, Object>> countCommentsByStatus();
    
    /**
     * 批量更新评论状态
     * @param commentIds 评论ID列表
     * @param status 新状态
     * @param adminId 管理员ID
     * @return 更新数量
     */
    int batchUpdateStatus(@Param("commentIds") List<Long> commentIds, 
                         @Param("status") String status, 
                         @Param("adminId") Long adminId);
    
    /**
     * 批量更新审核状态
     * @param commentIds 评论ID列表
     * @param auditStatus 审核状态
     * @param auditReason 审核原因
     * @param adminId 管理员ID
     * @return 更新数量
     */
    int batchUpdateAuditStatus(@Param("commentIds") List<Long> commentIds,
                              @Param("auditStatus") String auditStatus,
                              @Param("auditReason") String auditReason,
                              @Param("adminId") Long adminId);
} 