package com.example.demo01.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.demo01.service.CommunityManagementService;
import com.result.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.constraints.NotNull;
import java.util.List;
import java.util.Map;

/**
 * 社区管理控制器
 * 
 * @author System
 * @since 2025-01-21
 */
@Slf4j
@RestController
@RequestMapping("/admin/community")
@Tag(name = "社区管理", description = "社区内容管理相关接口")
public class CommunityManagementController {
    
    @Autowired
    private CommunityManagementService communityManagementService;
    
    // ==================== 帖子管理 ====================
    
    @GetMapping("/posts")
    @Operation(summary = "分页查询帖子列表", description = "管理员分页查询帖子列表")
    public Result<IPage<Map<String, Object>>> getPostsPage(
            @Parameter(description = "当前页码") @RequestParam(defaultValue = "1") Integer current,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") Integer size,
            @Parameter(description = "查询参数") @RequestParam Map<String, Object> params) {
        
        try {
            log.info("分页查询帖子列表，current: {}, size: {}, params: {}", current, size, params);
            return communityManagementService.getPostsPage(current, size, params);
        } catch (Exception e) {
            log.error("分页查询帖子列表失败", e);
            return Result.error("查询失败：" + e.getMessage());
        }
    }
    
    @GetMapping("/posts/{postId}")
    @Operation(summary = "查询帖子详情", description = "根据ID查询帖子详细信息")
    public Result<Map<String, Object>> getPostDetail(
            @Parameter(description = "帖子ID") @PathVariable @NotNull Long postId) {
        
        try {
            log.info("查询帖子详情，postId: {}", postId);
            return communityManagementService.getPostDetail(postId);
        } catch (Exception e) {
            log.error("查询帖子详情失败", e);
            return Result.error("查询失败：" + e.getMessage());
        }
    }
    
    @PostMapping("/posts/{postId}/audit")
    @Operation(summary = "审核帖子", description = "对帖子进行审核")
    public Result<Void> auditPost(
            @Parameter(description = "帖子ID") @PathVariable @NotNull Long postId,
            @Parameter(description = "审核状态") @RequestParam @NotNull String auditStatus,
            @Parameter(description = "审核原因") @RequestParam(required = false) String auditReason,
            @Parameter(description = "管理员ID") @RequestParam @NotNull Long adminId) {
        
        try {
            log.info("审核帖子，postId: {}, auditStatus: {}, adminId: {}", postId, auditStatus, adminId);
            return communityManagementService.auditPost(postId, auditStatus, auditReason, adminId);
        } catch (Exception e) {
            log.error("审核帖子失败", e);
            return Result.error("审核失败：" + e.getMessage());
        }
    }
    
    @PostMapping("/posts/batch-audit")
    @Operation(summary = "批量审核帖子", description = "批量审核多个帖子")
    public Result<Void> batchAuditPosts(
            @Parameter(description = "帖子ID列表") @RequestParam @NotNull List<Long> postIds,
            @Parameter(description = "审核状态") @RequestParam @NotNull String auditStatus,
            @Parameter(description = "审核原因") @RequestParam(required = false) String auditReason,
            @Parameter(description = "管理员ID") @RequestParam @NotNull Long adminId) {
        
        try {
            log.info("批量审核帖子，postIds: {}, auditStatus: {}, adminId: {}", postIds, auditStatus, adminId);
            return communityManagementService.batchAuditPosts(postIds, auditStatus, auditReason, adminId);
        } catch (Exception e) {
            log.error("批量审核帖子失败", e);
            return Result.error("批量审核失败：" + e.getMessage());
        }
    }
    
    @DeleteMapping("/posts/{postId}")
    @Operation(summary = "删除帖子", description = "删除指定帖子")
    public Result<Void> deletePost(
            @Parameter(description = "帖子ID") @PathVariable @NotNull Long postId,
            @Parameter(description = "管理员ID") @RequestParam @NotNull Long adminId,
            @Parameter(description = "删除原因") @RequestParam(required = false) String reason) {
        
        try {
            log.info("删除帖子，postId: {}, adminId: {}", postId, adminId);
            return communityManagementService.deletePost(postId, adminId, reason);
        } catch (Exception e) {
            log.error("删除帖子失败", e);
            return Result.error("删除失败：" + e.getMessage());
        }
    }
    
    @PostMapping("/posts/{postId}/top")
    @Operation(summary = "置顶帖子", description = "设置或取消帖子置顶")
    public Result<Void> setPostTop(
            @Parameter(description = "帖子ID") @PathVariable @NotNull Long postId,
            @Parameter(description = "是否置顶") @RequestParam @NotNull Boolean isTop,
            @Parameter(description = "管理员ID") @RequestParam @NotNull Long adminId) {
        
        try {
            log.info("设置帖子置顶，postId: {}, isTop: {}, adminId: {}", postId, isTop, adminId);
            return communityManagementService.setPostTop(postId, isTop, adminId);
        } catch (Exception e) {
            log.error("设置帖子置顶失败", e);
            return Result.error("操作失败：" + e.getMessage());
        }
    }
    
    @PostMapping("/posts/{postId}/essence")
    @Operation(summary = "设置精华帖子", description = "设置或取消帖子精华")
    public Result<Void> setPostEssence(
            @Parameter(description = "帖子ID") @PathVariable @NotNull Long postId,
            @Parameter(description = "是否精华") @RequestParam @NotNull Boolean isEssence,
            @Parameter(description = "管理员ID") @RequestParam @NotNull Long adminId) {
        
        try {
            log.info("设置帖子精华，postId: {}, isEssence: {}, adminId: {}", postId, isEssence, adminId);
            return communityManagementService.setPostEssence(postId, isEssence, adminId);
        } catch (Exception e) {
            log.error("设置帖子精华失败", e);
            return Result.error("操作失败：" + e.getMessage());
        }
    }
    
    @GetMapping("/posts/pending")
    @Operation(summary = "查询待审核帖子", description = "查询待审核的帖子列表")
    public Result<IPage<Map<String, Object>>> getPendingPosts(
            @Parameter(description = "当前页码") @RequestParam(defaultValue = "1") Integer current,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") Integer size,
            @Parameter(description = "查询参数") @RequestParam Map<String, Object> params) {
        
        try {
            log.info("查询待审核帖子，current: {}, size: {}", current, size);
            return communityManagementService.getPendingPosts(current, size, params);
        } catch (Exception e) {
            log.error("查询待审核帖子失败", e);
            return Result.error("查询失败：" + e.getMessage());
        }
    }
    
    // ==================== 评论管理 ====================
    
    @GetMapping("/comments")
    @Operation(summary = "分页查询评论列表", description = "管理员分页查询评论列表")
    public Result<IPage<Map<String, Object>>> getCommentsPage(
            @Parameter(description = "当前页码") @RequestParam(defaultValue = "1") Integer current,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") Integer size,
            @Parameter(description = "查询参数") @RequestParam Map<String, Object> params) {
        
        try {
            log.info("分页查询评论列表，current: {}, size: {}, params: {}", current, size, params);
            return communityManagementService.getCommentsPage(current, size, params);
        } catch (Exception e) {
            log.error("分页查询评论列表失败", e);
            return Result.error("查询失败：" + e.getMessage());
        }
    }
    
    @GetMapping("/comments/{commentId}")
    @Operation(summary = "查询评论详情", description = "根据ID查询评论详细信息")
    public Result<Map<String, Object>> getCommentDetail(
            @Parameter(description = "评论ID") @PathVariable @NotNull Long commentId) {
        
        try {
            log.info("查询评论详情，commentId: {}", commentId);
            return communityManagementService.getCommentDetail(commentId);
        } catch (Exception e) {
            log.error("查询评论详情失败", e);
            return Result.error("查询失败：" + e.getMessage());
        }
    }
    
    @PostMapping("/comments/{commentId}/audit")
    @Operation(summary = "审核评论", description = "对评论进行审核")
    public Result<Void> auditComment(
            @Parameter(description = "评论ID") @PathVariable @NotNull Long commentId,
            @Parameter(description = "审核状态") @RequestParam @NotNull String auditStatus,
            @Parameter(description = "审核原因") @RequestParam(required = false) String auditReason,
            @Parameter(description = "管理员ID") @RequestParam @NotNull Long adminId) {
        
        try {
            log.info("审核评论，commentId: {}, auditStatus: {}, adminId: {}", commentId, auditStatus, adminId);
            return communityManagementService.auditComment(commentId, auditStatus, auditReason, adminId);
        } catch (Exception e) {
            log.error("审核评论失败", e);
            return Result.error("审核失败：" + e.getMessage());
        }
    }
    
    @PostMapping("/comments/batch-audit")
    @Operation(summary = "批量审核评论", description = "批量审核多个评论")
    public Result<Void> batchAuditComments(
            @Parameter(description = "评论ID列表") @RequestParam @NotNull List<Long> commentIds,
            @Parameter(description = "审核状态") @RequestParam @NotNull String auditStatus,
            @Parameter(description = "审核原因") @RequestParam(required = false) String auditReason,
            @Parameter(description = "管理员ID") @RequestParam @NotNull Long adminId) {
        
        try {
            log.info("批量审核评论，commentIds: {}, auditStatus: {}, adminId: {}", commentIds, auditStatus, adminId);
            return communityManagementService.batchAuditComments(commentIds, auditStatus, auditReason, adminId);
        } catch (Exception e) {
            log.error("批量审核评论失败", e);
            return Result.error("批量审核失败：" + e.getMessage());
        }
    }
    
    @DeleteMapping("/comments/{commentId}")
    @Operation(summary = "删除评论", description = "删除指定评论")
    public Result<Void> deleteComment(
            @Parameter(description = "评论ID") @PathVariable @NotNull Long commentId,
            @Parameter(description = "管理员ID") @RequestParam @NotNull Long adminId,
            @Parameter(description = "删除原因") @RequestParam(required = false) String reason) {
        
        try {
            log.info("删除评论，commentId: {}, adminId: {}", commentId, adminId);
            return communityManagementService.deleteComment(commentId, adminId, reason);
        } catch (Exception e) {
            log.error("删除评论失败", e);
            return Result.error("删除失败：" + e.getMessage());
        }
    }
    
    @GetMapping("/comments/pending")
    @Operation(summary = "查询待审核评论", description = "查询待审核的评论列表")
    public Result<IPage<Map<String, Object>>> getPendingComments(
            @Parameter(description = "当前页码") @RequestParam(defaultValue = "1") Integer current,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") Integer size,
            @Parameter(description = "查询参数") @RequestParam Map<String, Object> params) {
        
        try {
            log.info("查询待审核评论，current: {}, size: {}", current, size);
            return communityManagementService.getPendingComments(current, size, params);
        } catch (Exception e) {
            log.error("查询待审核评论失败", e);
            return Result.error("查询失败：" + e.getMessage());
        }
    }
    
    // ==================== 举报管理 ====================
    
    @GetMapping("/reports")
    @Operation(summary = "分页查询举报列表", description = "管理员分页查询举报列表")
    public Result<IPage<Map<String, Object>>> getReportsPage(
            @Parameter(description = "当前页码") @RequestParam(defaultValue = "1") Integer current,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") Integer size,
            @Parameter(description = "查询参数") @RequestParam Map<String, Object> params) {
        
        try {
            log.info("分页查询举报列表，current: {}, size: {}, params: {}", current, size, params);
            return communityManagementService.getReportsPage(current, size, params);
        } catch (Exception e) {
            log.error("分页查询举报列表失败", e);
            return Result.error("查询失败：" + e.getMessage());
        }
    }
    
    @GetMapping("/reports/{reportId}")
    @Operation(summary = "查询举报详情", description = "根据ID查询举报详细信息")
    public Result<Map<String, Object>> getReportDetail(
            @Parameter(description = "举报ID") @PathVariable @NotNull Long reportId) {
        
        try {
            log.info("查询举报详情，reportId: {}", reportId);
            return communityManagementService.getReportDetail(reportId);
        } catch (Exception e) {
            log.error("查询举报详情失败", e);
            return Result.error("查询失败：" + e.getMessage());
        }
    }
    
    @PostMapping("/reports/{reportId}/handle")
    @Operation(summary = "处理举报", description = "处理举报内容")
    public Result<Void> handleReport(
            @Parameter(description = "举报ID") @PathVariable @NotNull Long reportId,
            @Parameter(description = "处理状态") @RequestParam @NotNull String status,
            @Parameter(description = "处理结果") @RequestParam @NotNull String handleResult,
            @Parameter(description = "处理人ID") @RequestParam @NotNull Long handlerId) {
        
        try {
            log.info("处理举报，reportId: {}, status: {}, handlerId: {}", reportId, status, handlerId);
            return communityManagementService.handleReport(reportId, status, handleResult, handlerId);
        } catch (Exception e) {
            log.error("处理举报失败", e);
            return Result.error("处理失败：" + e.getMessage());
        }
    }
    
    @PostMapping("/reports/batch-handle")
    @Operation(summary = "批量处理举报", description = "批量处理多个举报")
    public Result<Void> batchHandleReports(
            @Parameter(description = "举报ID列表") @RequestParam @NotNull List<Long> reportIds,
            @Parameter(description = "处理状态") @RequestParam @NotNull String status,
            @Parameter(description = "处理结果") @RequestParam @NotNull String handleResult,
            @Parameter(description = "处理人ID") @RequestParam @NotNull Long handlerId) {
        
        try {
            log.info("批量处理举报，reportIds: {}, status: {}, handlerId: {}", reportIds, status, handlerId);
            return communityManagementService.batchHandleReports(reportIds, status, handleResult, handlerId);
        } catch (Exception e) {
            log.error("批量处理举报失败", e);
            return Result.error("批量处理失败：" + e.getMessage());
        }
    }
    
    // ==================== 统计功能 ====================
    
    @GetMapping("/stats")
    @Operation(summary = "获取社区统计数据", description = "获取社区综合统计数据")
    public Result<Map<String, Object>> getCommunityStats() {
        try {
            log.info("获取社区统计数据");
            return communityManagementService.getCommunityStats();
        } catch (Exception e) {
            log.error("获取社区统计数据失败", e);
            return Result.error("获取统计数据失败：" + e.getMessage());
        }
    }
    
    @GetMapping("/stats/posts")
    @Operation(summary = "获取帖子统计数据", description = "获取帖子统计数据")
    public Result<List<Map<String, Object>>> getPostStats() {
        try {
            log.info("获取帖子统计数据");
            return communityManagementService.getPostStats();
        } catch (Exception e) {
            log.error("获取帖子统计数据失败", e);
            return Result.error("获取统计数据失败：" + e.getMessage());
        }
    }
    
    @GetMapping("/stats/comments")
    @Operation(summary = "获取评论统计数据", description = "获取评论统计数据")
    public Result<List<Map<String, Object>>> getCommentStats() {
        try {
            log.info("获取评论统计数据");
            return communityManagementService.getCommentStats();
        } catch (Exception e) {
            log.error("获取评论统计数据失败", e);
            return Result.error("获取统计数据失败：" + e.getMessage());
        }
    }
    
    @GetMapping("/stats/reports")
    @Operation(summary = "获取举报统计数据", description = "获取举报统计数据")
    public Result<List<Map<String, Object>>> getReportStats() {
        try {
            log.info("获取举报统计数据");
            return communityManagementService.getReportStats();
        } catch (Exception e) {
            log.error("获取举报统计数据失败", e);
            return Result.error("获取统计数据失败：" + e.getMessage());
        }
    }
    
    @GetMapping("/stats/user-activity")
    @Operation(summary = "获取用户活跃度统计", description = "获取指定时间段的用户活跃度统计")
    public Result<List<Map<String, Object>>> getUserActivityStats(
            @Parameter(description = "开始日期") @RequestParam String startDate,
            @Parameter(description = "结束日期") @RequestParam String endDate) {
        
        try {
            log.info("获取用户活跃度统计，startDate: {}, endDate: {}", startDate, endDate);
            return communityManagementService.getUserActivityStats(startDate, endDate);
        } catch (Exception e) {
            log.error("获取用户活跃度统计失败", e);
            return Result.error("获取统计数据失败：" + e.getMessage());
        }
    }
} 