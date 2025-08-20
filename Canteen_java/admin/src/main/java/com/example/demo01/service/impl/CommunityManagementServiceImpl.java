package com.example.demo01.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.entity.community.CommunityAuditLog;
import com.entity.community.CommunityComment;
import com.entity.community.CommunityPost;
import com.entity.community.CommunityReport;
import com.example.demo01.mapper.CommunityCommentMapper;
import com.example.demo01.mapper.CommunityPostMapper;
import com.example.demo01.mapper.CommunityReportMapper;
import com.example.demo01.service.CommunityManagementService;
import com.result.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 社区管理服务实现类
 * 
 * @author System
 * @since 2025-01-21
 */
@Slf4j
@Service
public class CommunityManagementServiceImpl implements CommunityManagementService {
    
    @Autowired
    private CommunityPostMapper communityPostMapper;
    
    @Autowired
    private CommunityCommentMapper communityCommentMapper;
    
    @Autowired
    private CommunityReportMapper communityReportMapper;
    
    // ==================== 帖子管理 ====================
    
    @Override
    public Result<IPage<Map<String, Object>>> getPostsPage(Integer current, Integer size, Map<String, Object> params) {
        try {
            Page<CommunityPost> page = new Page<>(current, size);
            IPage<Map<String, Object>> result = communityPostMapper.selectPostsPageWithUser(page, params);
            return Result.success(result);
        } catch (Exception e) {
            log.error("分页查询帖子列表失败", e);
            return Result.error("查询失败：" + e.getMessage());
        }
    }
    
    @Override
    public Result<Map<String, Object>> getPostDetail(Long postId) {
        try {
            Map<String, Object> post = communityPostMapper.selectPostDetailWithUser(postId);
            if (post == null) {
                return Result.error("帖子不存在");
            }
            return Result.success(post);
        } catch (Exception e) {
            log.error("查询帖子详情失败，postId: {}", postId, e);
            return Result.error("查询失败：" + e.getMessage());
        }
    }
    
    @Override
    @Transactional
    public Result<Void> auditPost(Long postId, String auditStatus, String auditReason, Long adminId) {
        try {
            CommunityPost post = communityPostMapper.selectById(postId);
            if (post == null) {
                return Result.error("帖子不存在");
            }
            
            String oldStatus = post.getAuditStatus();
            
            // 更新审核状态
            post.setAuditStatus(auditStatus);
            post.setAuditReason(auditReason);
            post.setAuditedBy(adminId);
            post.setAuditedAt(LocalDateTime.now());
            post.setUpdatedTime(LocalDateTime.now());
            
            int result = communityPostMapper.updateById(post);
            if (result > 0) {
                // 记录审核日志
                logAuditAction("post", postId, "audit", oldStatus, auditStatus, adminId, auditReason);
                return Result.success();
            } else {
                return Result.error("审核失败");
            }
        } catch (Exception e) {
            log.error("审核帖子失败，postId: {}", postId, e);
            return Result.error("审核失败：" + e.getMessage());
        }
    }
    
    @Override
    @Transactional
    public Result<Void> batchAuditPosts(List<Long> postIds, String auditStatus, String auditReason, Long adminId) {
        try {
            int result = communityPostMapper.batchUpdateAuditStatus(postIds, auditStatus, auditReason, adminId);
            if (result > 0) {
                // 记录批量审核日志
                for (Long postId : postIds) {
                    logAuditAction("post", postId, "batch_audit", null, auditStatus, adminId, auditReason);
                }
                return Result.success();
            } else {
                return Result.error("批量审核失败");
            }
        } catch (Exception e) {
            log.error("批量审核帖子失败，postIds: {}", postIds, e);
            return Result.error("批量审核失败：" + e.getMessage());
        }
    }
    
    @Override
    @Transactional
    public Result<Void> deletePost(Long postId, Long adminId, String reason) {
        try {
            CommunityPost post = communityPostMapper.selectById(postId);
            if (post == null) {
                return Result.error("帖子不存在");
            }
            
            String oldStatus = post.getStatus();
            
            // 软删除
            post.setStatus("deleted");
            post.setUpdatedTime(LocalDateTime.now());
            
            int result = communityPostMapper.updateById(post);
            if (result > 0) {
                // 记录删除日志
                logAuditAction("post", postId, "delete", oldStatus, "deleted", adminId, reason);
                return Result.success();
            } else {
                return Result.error("删除失败");
            }
        } catch (Exception e) {
            log.error("删除帖子失败，postId: {}", postId, e);
            return Result.error("删除失败：" + e.getMessage());
        }
    }
    
    @Override
    @Transactional
    public Result<Void> setPostTop(Long postId, Boolean isTop, Long adminId) {
        try {
            CommunityPost post = communityPostMapper.selectById(postId);
            if (post == null) {
                return Result.error("帖子不存在");
            }
            
            post.setIsTop(isTop);
            post.setUpdatedTime(LocalDateTime.now());
            
            int result = communityPostMapper.updateById(post);
            if (result > 0) {
                // 记录操作日志
                String action = isTop ? "set_top" : "cancel_top";
                logAuditAction("post", postId, action, null, null, adminId, null);
                return Result.success();
            } else {
                return Result.error("操作失败");
            }
        } catch (Exception e) {
            log.error("设置帖子置顶失败，postId: {}", postId, e);
            return Result.error("操作失败：" + e.getMessage());
        }
    }
    
    @Override
    @Transactional
    public Result<Void> setPostEssence(Long postId, Boolean isEssence, Long adminId) {
        try {
            CommunityPost post = communityPostMapper.selectById(postId);
            if (post == null) {
                return Result.error("帖子不存在");
            }
            
            post.setIsEssence(isEssence);
            post.setUpdatedTime(LocalDateTime.now());
            
            int result = communityPostMapper.updateById(post);
            if (result > 0) {
                // 记录操作日志
                String action = isEssence ? "set_essence" : "cancel_essence";
                logAuditAction("post", postId, action, null, null, adminId, null);
                return Result.success();
            } else {
                return Result.error("操作失败");
            }
        } catch (Exception e) {
            log.error("设置帖子精华失败，postId: {}", postId, e);
            return Result.error("操作失败：" + e.getMessage());
        }
    }
    
    @Override
    public Result<IPage<Map<String, Object>>> getPendingPosts(Integer current, Integer size, Map<String, Object> params) {
        try {
            Page<CommunityPost> page = new Page<>(current, size);
            IPage<Map<String, Object>> result = communityPostMapper.selectPendingPosts(page, params);
            return Result.success(result);
        } catch (Exception e) {
            log.error("查询待审核帖子失败", e);
            return Result.error("查询失败：" + e.getMessage());
        }
    }
    
    // ==================== 评论管理 ====================
    
    @Override
    public Result<IPage<Map<String, Object>>> getCommentsPage(Integer current, Integer size, Map<String, Object> params) {
        try {
            Page<CommunityComment> page = new Page<>(current, size);
            IPage<Map<String, Object>> result = communityCommentMapper.selectCommentsPageWithDetails(page, params);
            return Result.success(result);
        } catch (Exception e) {
            log.error("分页查询评论列表失败", e);
            return Result.error("查询失败：" + e.getMessage());
        }
    }
    
    @Override
    public Result<Map<String, Object>> getCommentDetail(Long commentId) {
        try {
            Map<String, Object> comment = communityCommentMapper.selectCommentDetailWithDetails(commentId);
            if (comment == null) {
                return Result.error("评论不存在");
            }
            return Result.success(comment);
        } catch (Exception e) {
            log.error("查询评论详情失败，commentId: {}", commentId, e);
            return Result.error("查询失败：" + e.getMessage());
        }
    }
    
    @Override
    @Transactional
    public Result<Void> auditComment(Long commentId, String auditStatus, String auditReason, Long adminId) {
        try {
            CommunityComment comment = communityCommentMapper.selectById(commentId);
            if (comment == null) {
                return Result.error("评论不存在");
            }
            
            String oldStatus = comment.getAuditStatus();
            
            // 更新审核状态
            comment.setAuditStatus(auditStatus);
            comment.setAuditReason(auditReason);
            comment.setAuditedBy(adminId);
            comment.setAuditedAt(LocalDateTime.now());
            comment.setUpdatedTime(LocalDateTime.now());
            
            int result = communityCommentMapper.updateById(comment);
            if (result > 0) {
                // 记录审核日志
                logAuditAction("comment", commentId, "audit", oldStatus, auditStatus, adminId, auditReason);
                return Result.success();
            } else {
                return Result.error("审核失败");
            }
        } catch (Exception e) {
            log.error("审核评论失败，commentId: {}", commentId, e);
            return Result.error("审核失败：" + e.getMessage());
        }
    }
    
    @Override
    @Transactional
    public Result<Void> batchAuditComments(List<Long> commentIds, String auditStatus, String auditReason, Long adminId) {
        try {
            int result = communityCommentMapper.batchUpdateAuditStatus(commentIds, auditStatus, auditReason, adminId);
            if (result > 0) {
                // 记录批量审核日志
                for (Long commentId : commentIds) {
                    logAuditAction("comment", commentId, "batch_audit", null, auditStatus, adminId, auditReason);
                }
                return Result.success();
            } else {
                return Result.error("批量审核失败");
            }
        } catch (Exception e) {
            log.error("批量审核评论失败，commentIds: {}", commentIds, e);
            return Result.error("批量审核失败：" + e.getMessage());
        }
    }
    
    @Override
    @Transactional
    public Result<Void> deleteComment(Long commentId, Long adminId, String reason) {
        try {
            CommunityComment comment = communityCommentMapper.selectById(commentId);
            if (comment == null) {
                return Result.error("评论不存在");
            }
            
            String oldStatus = comment.getStatus();
            
            // 软删除
            comment.setStatus("deleted");
            comment.setUpdatedTime(LocalDateTime.now());
            
            int result = communityCommentMapper.updateById(comment);
            if (result > 0) {
                // 记录删除日志
                logAuditAction("comment", commentId, "delete", oldStatus, "deleted", adminId, reason);
                return Result.success();
            } else {
                return Result.error("删除失败");
            }
        } catch (Exception e) {
            log.error("删除评论失败，commentId: {}", commentId, e);
            return Result.error("删除失败：" + e.getMessage());
        }
    }
    
    @Override
    public Result<IPage<Map<String, Object>>> getPendingComments(Integer current, Integer size, Map<String, Object> params) {
        try {
            Page<CommunityComment> page = new Page<>(current, size);
            IPage<Map<String, Object>> result = communityCommentMapper.selectPendingComments(page, params);
            return Result.success(result);
        } catch (Exception e) {
            log.error("查询待审核评论失败", e);
            return Result.error("查询失败：" + e.getMessage());
        }
    }
    
    // ==================== 举报管理 ====================
    
    @Override
    public Result<IPage<Map<String, Object>>> getReportsPage(Integer current, Integer size, Map<String, Object> params) {
        try {
            Page<CommunityReport> page = new Page<>(current, size);
            IPage<Map<String, Object>> result = communityReportMapper.selectReportsPageWithDetails(page, params);
            return Result.success(result);
        } catch (Exception e) {
            log.error("分页查询举报列表失败", e);
            return Result.error("查询失败：" + e.getMessage());
        }
    }
    
    @Override
    public Result<Map<String, Object>> getReportDetail(Long reportId) {
        try {
            Map<String, Object> report = communityReportMapper.selectReportDetailWithDetails(reportId);
            if (report == null) {
                return Result.error("举报记录不存在");
            }
            return Result.success(report);
        } catch (Exception e) {
            log.error("查询举报详情失败，reportId: {}", reportId, e);
            return Result.error("查询失败：" + e.getMessage());
        }
    }
    
    @Override
    @Transactional
    public Result<Void> handleReport(Long reportId, String status, String handleResult, Long handlerId) {
        try {
            CommunityReport report = communityReportMapper.selectById(reportId);
            if (report == null) {
                return Result.error("举报记录不存在");
            }
            
            String oldStatus = report.getStatus();
            
            // 更新处理状态
            report.setStatus(status);
            report.setHandleResult(handleResult);
            report.setHandlerId(handlerId);
            report.setHandleTime(LocalDateTime.now());
            report.setUpdatedAt(LocalDateTime.now());
            
            int result = communityReportMapper.updateById(report);
            if (result > 0) {
                // 记录处理日志
                logAuditAction("report", reportId, "handle", oldStatus, status, handlerId, handleResult);
                return Result.success();
            } else {
                return Result.error("处理失败");
            }
        } catch (Exception e) {
            log.error("处理举报失败，reportId: {}", reportId, e);
            return Result.error("处理失败：" + e.getMessage());
        }
    }
    
    @Override
    @Transactional
    public Result<Void> batchHandleReports(List<Long> reportIds, String status, String handleResult, Long handlerId) {
        try {
            int result = communityReportMapper.batchUpdateStatus(reportIds, status, handlerId, handleResult);
            if (result > 0) {
                // 记录批量处理日志
                for (Long reportId : reportIds) {
                    logAuditAction("report", reportId, "batch_handle", null, status, handlerId, handleResult);
                }
                return Result.success();
            } else {
                return Result.error("批量处理失败");
            }
        } catch (Exception e) {
            log.error("批量处理举报失败，reportIds: {}", reportIds, e);
            return Result.error("批量处理失败：" + e.getMessage());
        }
    }
    
    // ==================== 统计功能 ====================
    
    @Override
    public Result<Map<String, Object>> getCommunityStats() {
        try {
            log.info("🔄 开始获取社区统计数据");
            Map<String, Object> stats = new HashMap<>();
            
            // 帖子统计
            log.info("📊 查询帖子统计数据");
            List<Map<String, Object>> postStatsList = communityPostMapper.countPostsByStatus();
            log.info("📈 帖子统计原始数据: {}", postStatsList);
            Map<String, Object> postStats = processStatusStats(postStatsList);
            log.info("📈 帖子统计处理后数据: {}", postStats);
            stats.put("postStats", postStats);
            
            // 评论统计
            log.info("💬 查询评论统计数据");
            List<Map<String, Object>> commentStatsList = communityCommentMapper.countCommentsByStatus();
            log.info("💬 评论统计原始数据: {}", commentStatsList);
            Map<String, Object> commentStats = processStatusStats(commentStatsList);
            log.info("💬 评论统计处理后数据: {}", commentStats);
            stats.put("commentStats", commentStats);
            
            // 举报统计
            log.info("⚠️ 查询举报统计数据");
            List<Map<String, Object>> reportStatsList = communityReportMapper.countReportsByStatus();
            log.info("⚠️ 举报统计原始数据: {}", reportStatsList);
            Map<String, Object> reportStats = processReportStats(reportStatsList);
            log.info("⚠️ 举报统计处理后数据: {}", reportStats);
            stats.put("reportStats", reportStats);
            
            // 分类统计
            log.info("📂 查询分类统计数据");
            List<Map<String, Object>> categoryStats = communityPostMapper.countPostsByCategory();
            log.info("📂 分类统计数据: {}", categoryStats);
            stats.put("categoryStats", categoryStats);
            
            log.info("✅ 社区统计数据汇总完成: {}", stats);
            return Result.success(stats);
        } catch (Exception e) {
            log.error("❌ 获取社区统计数据失败", e);
            return Result.error("获取统计数据失败：" + e.getMessage());
        }
    }
    
    /**
     * 处理状态统计数据
     */
    private Map<String, Object> processStatusStats(List<Map<String, Object>> statsList) {
        Map<String, Object> result = new HashMap<>();
        int total = 0;
        int pending = 0;
        int approved = 0;
        int rejected = 0;
        
        for (Map<String, Object> stat : statsList) {
            String status = (String) stat.get("status");
            String auditStatus = (String) stat.get("audit_status");
            Integer count = ((Number) stat.get("count")).intValue();
            
            if ("published".equals(status)) {
                total += count;
                
                if ("pending".equals(auditStatus)) {
                    pending += count;
                } else if ("approved".equals(auditStatus)) {
                    approved += count;
                } else if ("rejected".equals(auditStatus)) {
                    rejected += count;
                }
            }
        }
        
        result.put("total", total);
        result.put("pending", pending);
        result.put("approved", approved);
        result.put("rejected", rejected);
        
        return result;
    }
    
    /**
     * 处理举报统计数据
     */
    private Map<String, Object> processReportStats(List<Map<String, Object>> statsList) {
        Map<String, Object> result = new HashMap<>();
        int total = 0;
        int pending = 0;
        int resolved = 0;
        int rejected = 0;
        
        for (Map<String, Object> stat : statsList) {
            String status = (String) stat.get("status");
            Integer count = ((Number) stat.get("count")).intValue();
            
            total += count;
            
            if ("pending".equals(status)) {
                pending += count;
            } else if ("resolved".equals(status)) {
                resolved += count;
            } else if ("rejected".equals(status)) {
                rejected += count;
            }
        }
        
        result.put("total", total);
        result.put("pending", pending);
        result.put("resolved", resolved);
        result.put("rejected", rejected);
        
        return result;
    }
    
    @Override
    public Result<List<Map<String, Object>>> getPostStats() {
        try {
            List<Map<String, Object>> result = communityPostMapper.countPostsByStatus();
            return Result.success(result);
        } catch (Exception e) {
            log.error("获取帖子统计数据失败", e);
            return Result.error("获取统计数据失败：" + e.getMessage());
        }
    }
    
    @Override
    public Result<List<Map<String, Object>>> getCommentStats() {
        try {
            List<Map<String, Object>> result = communityCommentMapper.countCommentsByStatus();
            return Result.success(result);
        } catch (Exception e) {
            log.error("获取评论统计数据失败", e);
            return Result.error("获取统计数据失败：" + e.getMessage());
        }
    }
    
    @Override
    public Result<List<Map<String, Object>>> getReportStats() {
        try {
            List<Map<String, Object>> result = communityReportMapper.countReportsByStatus();
            return Result.success(result);
        } catch (Exception e) {
            log.error("获取举报统计数据失败", e);
            return Result.error("获取统计数据失败：" + e.getMessage());
        }
    }
    
    @Override
    public Result<List<Map<String, Object>>> getUserActivityStats(String startDate, String endDate) {
        try {
            // TODO: 实现用户活跃度统计逻辑
            // 这里可以添加具体的SQL查询来统计用户活跃度
            return Result.success(null);
        } catch (Exception e) {
            log.error("获取用户活跃度统计失败", e);
            return Result.error("获取统计数据失败：" + e.getMessage());
        }
    }
    
    // ==================== 私有方法 ====================
    
    /**
     * 记录审核日志
     */
    private void logAuditAction(String targetType, Long targetId, String action, 
                               String oldStatus, String newStatus, Long adminId, String reason) {
        try {
            CommunityAuditLog auditLog = new CommunityAuditLog();
            auditLog.setTargetType(targetType);
            auditLog.setTargetId(targetId);
            auditLog.setAction(action);
            auditLog.setOldStatus(oldStatus);
            auditLog.setNewStatus(newStatus);
            auditLog.setAdminId(adminId);
            auditLog.setReason(reason);
            auditLog.setCreatedAt(LocalDateTime.now());
            
            // TODO: 保存审核日志到数据库
            // auditLogMapper.insert(auditLog);
            
            log.info("记录审核日志：{}", auditLog);
        } catch (Exception e) {
            log.error("记录审核日志失败", e);
        }
    }
} 