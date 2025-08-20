package com.example.demo01.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.result.Result;

import java.util.List;
import java.util.Map;

/**
 * 社区管理服务接口
 * 
 * @author System
 * @since 2025-01-21
 */
public interface CommunityManagementService {
    
    // ==================== 帖子管理 ====================
    
    /**
     * 分页查询帖子列表
     * @param current 当前页
     * @param size 每页大小
     * @param params 查询参数
     * @return 帖子列表
     */
    Result<IPage<Map<String, Object>>> getPostsPage(Integer current, Integer size, Map<String, Object> params);
    
    /**
     * 查询帖子详情
     * @param postId 帖子ID
     * @return 帖子详情
     */
    Result<Map<String, Object>> getPostDetail(Long postId);
    
    /**
     * 审核帖子
     * @param postId 帖子ID
     * @param auditStatus 审核状态
     * @param auditReason 审核原因
     * @param adminId 管理员ID
     * @return 审核结果
     */
    Result<Void> auditPost(Long postId, String auditStatus, String auditReason, Long adminId);
    
    /**
     * 批量审核帖子
     * @param postIds 帖子ID列表
     * @param auditStatus 审核状态
     * @param auditReason 审核原因
     * @param adminId 管理员ID
     * @return 审核结果
     */
    Result<Void> batchAuditPosts(List<Long> postIds, String auditStatus, String auditReason, Long adminId);
    
    /**
     * 删除帖子
     * @param postId 帖子ID
     * @param adminId 管理员ID
     * @param reason 删除原因
     * @return 删除结果
     */
    Result<Void> deletePost(Long postId, Long adminId, String reason);
    
    /**
     * 置顶帖子
     * @param postId 帖子ID
     * @param isTop 是否置顶
     * @param adminId 管理员ID
     * @return 操作结果
     */
    Result<Void> setPostTop(Long postId, Boolean isTop, Long adminId);
    
    /**
     * 设置精华帖子
     * @param postId 帖子ID
     * @param isEssence 是否精华
     * @param adminId 管理员ID
     * @return 操作结果
     */
    Result<Void> setPostEssence(Long postId, Boolean isEssence, Long adminId);
    
    /**
     * 查询待审核帖子列表
     * @param current 当前页
     * @param size 每页大小
     * @param params 查询参数
     * @return 待审核帖子列表
     */
    Result<IPage<Map<String, Object>>> getPendingPosts(Integer current, Integer size, Map<String, Object> params);
    
    // ==================== 评论管理 ====================
    
    /**
     * 分页查询评论列表
     * @param current 当前页
     * @param size 每页大小
     * @param params 查询参数
     * @return 评论列表
     */
    Result<IPage<Map<String, Object>>> getCommentsPage(Integer current, Integer size, Map<String, Object> params);
    
    /**
     * 查询评论详情
     * @param commentId 评论ID
     * @return 评论详情
     */
    Result<Map<String, Object>> getCommentDetail(Long commentId);
    
    /**
     * 审核评论
     * @param commentId 评论ID
     * @param auditStatus 审核状态
     * @param auditReason 审核原因
     * @param adminId 管理员ID
     * @return 审核结果
     */
    Result<Void> auditComment(Long commentId, String auditStatus, String auditReason, Long adminId);
    
    /**
     * 批量审核评论
     * @param commentIds 评论ID列表
     * @param auditStatus 审核状态
     * @param auditReason 审核原因
     * @param adminId 管理员ID
     * @return 审核结果
     */
    Result<Void> batchAuditComments(List<Long> commentIds, String auditStatus, String auditReason, Long adminId);
    
    /**
     * 删除评论
     * @param commentId 评论ID
     * @param adminId 管理员ID
     * @param reason 删除原因
     * @return 删除结果
     */
    Result<Void> deleteComment(Long commentId, Long adminId, String reason);
    
    /**
     * 查询待审核评论列表
     * @param current 当前页
     * @param size 每页大小
     * @param params 查询参数
     * @return 待审核评论列表
     */
    Result<IPage<Map<String, Object>>> getPendingComments(Integer current, Integer size, Map<String, Object> params);
    
    // ==================== 举报管理 ====================
    
    /**
     * 分页查询举报列表
     * @param current 当前页
     * @param size 每页大小
     * @param params 查询参数
     * @return 举报列表
     */
    Result<IPage<Map<String, Object>>> getReportsPage(Integer current, Integer size, Map<String, Object> params);
    
    /**
     * 查询举报详情
     * @param reportId 举报ID
     * @return 举报详情
     */
    Result<Map<String, Object>> getReportDetail(Long reportId);
    
    /**
     * 处理举报
     * @param reportId 举报ID
     * @param status 处理状态
     * @param handleResult 处理结果
     * @param handlerId 处理人ID
     * @return 处理结果
     */
    Result<Void> handleReport(Long reportId, String status, String handleResult, Long handlerId);
    
    /**
     * 批量处理举报
     * @param reportIds 举报ID列表
     * @param status 处理状态
     * @param handleResult 处理结果
     * @param handlerId 处理人ID
     * @return 处理结果
     */
    Result<Void> batchHandleReports(List<Long> reportIds, String status, String handleResult, Long handlerId);
    
    // ==================== 统计功能 ====================
    
    /**
     * 获取社区数据统计
     * @return 统计数据
     */
    Result<Map<String, Object>> getCommunityStats();
    
    /**
     * 获取帖子统计数据
     * @return 帖子统计
     */
    Result<List<Map<String, Object>>> getPostStats();
    
    /**
     * 获取评论统计数据
     * @return 评论统计
     */
    Result<List<Map<String, Object>>> getCommentStats();
    
    /**
     * 获取举报统计数据
     * @return 举报统计
     */
    Result<List<Map<String, Object>>> getReportStats();
    
    /**
     * 获取用户活跃度统计
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 活跃度统计
     */
    Result<List<Map<String, Object>>> getUserActivityStats(String startDate, String endDate);
} 