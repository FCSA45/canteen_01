package com.example.demo01.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.demo01.service.AdminReviewService;
import com.example.demo01.utils.ApiResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 管理员评价管理控制器
 * 
 * @author AI Assistant
 * @since 2024-12-19
 */
@Slf4j
@RestController
@RequestMapping("/api/admin/reviews")
@Tag(name = "管理员评价管理", description = "管理员评价管理相关接口")
public class AdminReviewController {

    @Autowired
    private AdminReviewService adminReviewService;

    // ==================== 评价查询功能 ====================

    @GetMapping("/list")
    @Operation(summary = "分页查询所有评价", description = "管理员分页查询所有评价列表")
    public ApiResult<IPage<Map<String, Object>>> getAllReviews(
            @Parameter(description = "当前页码", example = "1") @RequestParam(defaultValue = "1") Integer current,
            @Parameter(description = "每页大小", example = "10") @RequestParam(defaultValue = "10") Integer size,
            @Parameter(description = "查询参数") @RequestParam Map<String, Object> params) {
        
        try {
            log.info("管理员查询评价列表，current: {}, size: {}, params: {}", current, size, params);
            IPage<Map<String, Object>> result = adminReviewService.getAllReviewsPage(current, size, params);
            return ApiResult.success(result, "查询成功");
        } catch (Exception e) {
            log.error("查询评价列表失败", e);
            return ApiResult.error("查询失败：" + e.getMessage());
        }
    }

    @GetMapping("/{reviewId}")
    @Operation(summary = "查询评价详情", description = "根据ID查询评价详细信息")
    public ApiResult<Map<String, Object>> getReviewDetail(
            @Parameter(description = "评价ID") @PathVariable @NotNull Long reviewId) {
        
        try {
            log.info("查询评价详情，reviewId: {}", reviewId);
            Map<String, Object> result = adminReviewService.getReviewDetail(reviewId);
            if (result == null) {
                return ApiResult.error("评价不存在");
            }
            return ApiResult.success(result, "查询成功");
        } catch (Exception e) {
            log.error("查询评价详情失败", e);
            return ApiResult.error("查询失败：" + e.getMessage());
        }
    }

    @GetMapping("/restaurant/{restaurantId}")
    @Operation(summary = "查询餐厅评价", description = "根据餐厅ID分页查询评价")
    public ApiResult<IPage<Map<String, Object>>> getRestaurantReviews(
            @Parameter(description = "餐厅ID") @PathVariable @NotNull Long restaurantId,
            @Parameter(description = "当前页码") @RequestParam(defaultValue = "1") Integer current,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") Integer size,
            @Parameter(description = "查询参数") @RequestParam Map<String, Object> params) {
        
        try {
            log.info("查询餐厅评价，restaurantId: {}, current: {}, size: {}", restaurantId, current, size);
            IPage<Map<String, Object>> result = adminReviewService.getRestaurantReviewsPage(current, size, restaurantId, params);
            return ApiResult.success(result, "查询成功");
        } catch (Exception e) {
            log.error("查询餐厅评价失败", e);
            return ApiResult.error("查询失败：" + e.getMessage());
        }
    }

    @GetMapping("/window/{windowId}")
    @Operation(summary = "查询窗口评价", description = "根据窗口ID分页查询评价")
    public ApiResult<IPage<Map<String, Object>>> getWindowReviews(
            @Parameter(description = "窗口ID") @PathVariable @NotNull Long windowId,
            @Parameter(description = "当前页码") @RequestParam(defaultValue = "1") Integer current,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") Integer size,
            @Parameter(description = "查询参数") @RequestParam Map<String, Object> params) {
        
        try {
            log.info("查询窗口评价，windowId: {}, current: {}, size: {}", windowId, current, size);
            IPage<Map<String, Object>> result = adminReviewService.getWindowReviewsPage(current, size, windowId, params);
            return ApiResult.success(result, "查询成功");
        } catch (Exception e) {
            log.error("查询窗口评价失败", e);
            return ApiResult.error("查询失败：" + e.getMessage());
        }
    }

    @GetMapping("/pending")
    @Operation(summary = "查询待审核评价", description = "分页查询待审核评价列表")
    public ApiResult<IPage<Map<String, Object>>> getPendingReviews(
            @Parameter(description = "当前页码") @RequestParam(defaultValue = "1") Integer current,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") Integer size,
            @Parameter(description = "查询参数") @RequestParam Map<String, Object> params) {
        
        try {
            log.info("查询待审核评价，current: {}, size: {}", current, size);
            IPage<Map<String, Object>> result = adminReviewService.getPendingReviewsPage(current, size, params);
            return ApiResult.success(result, "查询成功");
        } catch (Exception e) {
            log.error("查询待审核评价失败", e);
            return ApiResult.error("查询失败：" + e.getMessage());
        }
    }

    @GetMapping("/reported")
    @Operation(summary = "查询举报评价", description = "分页查询举报评价列表")
    public ApiResult<IPage<Map<String, Object>>> getReportedReviews(
            @Parameter(description = "当前页码") @RequestParam(defaultValue = "1") Integer current,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") Integer size,
            @Parameter(description = "查询参数") @RequestParam Map<String, Object> params) {
        
        try {
            log.info("查询举报评价，current: {}, size: {}", current, size);
            IPage<Map<String, Object>> result = adminReviewService.getReportedReviewsPage(current, size, params);
            return ApiResult.success(result, "查询成功");
        } catch (Exception e) {
            log.error("查询举报评价失败", e);
            return ApiResult.error("查询失败：" + e.getMessage());
        }
    }

    // ==================== 评价审核功能 ====================

    @PostMapping("/{reviewId}/approve")
    @Operation(summary = "审核通过评价", description = "管理员审核通过指定评价")
    public ApiResult<Void> approveReview(
            @Parameter(description = "评价ID") @PathVariable @NotNull Long reviewId,
            @Parameter(description = "管理员ID") @RequestParam @NotNull Long adminId,
            @Parameter(description = "审核备注") @RequestParam(required = false) String comment) {
        
        try {
            log.info("审核通过评价，reviewId: {}, adminId: {}", reviewId, adminId);
            Boolean result = adminReviewService.approveReview(reviewId, adminId, comment);
            if (result) {
                return ApiResult.success(null, "审核通过成功");
            } else {
                return ApiResult.error("审核通过失败");
            }
        } catch (Exception e) {
            log.error("审核通过评价失败", e);
            return ApiResult.error("审核失败：" + e.getMessage());
        }
    }

    @PostMapping("/{reviewId}/reject")
    @Operation(summary = "审核拒绝评价", description = "管理员审核拒绝指定评价")
    public ApiResult<Void> rejectReview(
            @Parameter(description = "评价ID") @PathVariable @NotNull Long reviewId,
            @Parameter(description = "管理员ID") @RequestParam @NotNull Long adminId,
            @Parameter(description = "拒绝原因") @RequestParam @NotNull String reason) {
        
        try {
            log.info("审核拒绝评价，reviewId: {}, adminId: {}", reviewId, adminId);
            Boolean result = adminReviewService.rejectReview(reviewId, adminId, reason);
            if (result) {
                return ApiResult.success(null, "审核拒绝成功");
            } else {
                return ApiResult.error("审核拒绝失败");
            }
        } catch (Exception e) {
            log.error("审核拒绝评价失败", e);
            return ApiResult.error("审核失败：" + e.getMessage());
        }
    }

    @PostMapping("/batch-approve")
    @Operation(summary = "批量审核评价", description = "批量审核多个评价")
    public ApiResult<Void> batchApproveReviews(
            @Parameter(description = "评价ID列表") @RequestParam @NotNull List<Long> reviewIds,
            @Parameter(description = "操作类型") @RequestParam @NotNull String action,
            @Parameter(description = "管理员ID") @RequestParam @NotNull Long adminId,
            @Parameter(description = "原因") @RequestParam(required = false) String reason) {
        
        try {
            log.info("批量审核评价，reviewIds: {}, action: {}, adminId: {}", reviewIds, action, adminId);
            Boolean result = adminReviewService.batchApproveReviews(reviewIds, action, adminId, reason);
            if (result) {
                return ApiResult.success(null, "批量审核成功");
            } else {
                return ApiResult.error("批量审核失败");
            }
        } catch (Exception e) {
            log.error("批量审核评价失败", e);
            return ApiResult.error("批量审核失败：" + e.getMessage());
        }
    }

    // ==================== 评价状态管理 ====================

    @PutMapping("/{reviewId}/status")
    @Operation(summary = "更新评价状态", description = "更新指定评价的状态")
    public ApiResult<Void> updateReviewStatus(
            @Parameter(description = "评价ID") @PathVariable @NotNull Long reviewId,
            @Parameter(description = "新状态") @RequestParam @NotNull String status) {
        
        try {
            log.info("更新评价状态，reviewId: {}, status: {}", reviewId, status);
            Boolean result = adminReviewService.updateReviewStatus(reviewId, status);
            if (result) {
                return ApiResult.success(null, "状态更新成功");
            } else {
                return ApiResult.error("状态更新失败");
            }
        } catch (Exception e) {
            log.error("更新评价状态失败", e);
            return ApiResult.error("状态更新失败：" + e.getMessage());
        }
    }

    @PutMapping("/batch-status")
    @Operation(summary = "批量更新评价状态", description = "批量更新多个评价的状态")
    public ApiResult<Void> batchUpdateReviewStatus(
            @Parameter(description = "评价ID列表") @RequestParam @NotNull List<Long> reviewIds,
            @Parameter(description = "新状态") @RequestParam @NotNull String status) {
        
        try {
            log.info("批量更新评价状态，reviewIds: {}, status: {}", reviewIds, status);
            Boolean result = adminReviewService.batchUpdateReviewStatus(reviewIds, status);
            if (result) {
                return ApiResult.success(null, "批量状态更新成功");
            } else {
                return ApiResult.error("批量状态更新失败");
            }
        } catch (Exception e) {
            log.error("批量更新评价状态失败", e);
            return ApiResult.error("批量状态更新失败：" + e.getMessage());
        }
    }

    @PostMapping("/{reviewId}/hide")
    @Operation(summary = "隐藏评价", description = "隐藏指定评价")
    public ApiResult<Void> hideReview(
            @Parameter(description = "评价ID") @PathVariable @NotNull Long reviewId,
            @Parameter(description = "管理员ID") @RequestParam @NotNull Long adminId,
            @Parameter(description = "隐藏原因") @RequestParam(required = false) String reason) {
        
        try {
            log.info("隐藏评价，reviewId: {}, adminId: {}", reviewId, adminId);
            Boolean result = adminReviewService.hideReview(reviewId, adminId, reason);
            if (result) {
                return ApiResult.success(null, "评价隐藏成功");
            } else {
                return ApiResult.error("评价隐藏失败");
            }
        } catch (Exception e) {
            log.error("隐藏评价失败", e);
            return ApiResult.error("隐藏失败：" + e.getMessage());
        }
    }

    @PostMapping("/{reviewId}/restore")
    @Operation(summary = "恢复评价", description = "恢复被隐藏的评价")
    public ApiResult<Void> restoreReview(
            @Parameter(description = "评价ID") @PathVariable @NotNull Long reviewId,
            @Parameter(description = "管理员ID") @RequestParam @NotNull Long adminId) {
        
        try {
            log.info("恢复评价，reviewId: {}, adminId: {}", reviewId, adminId);
            Boolean result = adminReviewService.restoreReview(reviewId, adminId);
            if (result) {
                return ApiResult.success(null, "评价恢复成功");
            } else {
                return ApiResult.error("评价恢复失败");
            }
        } catch (Exception e) {
            log.error("恢复评价失败", e);
            return ApiResult.error("恢复失败：" + e.getMessage());
        }
    }

    @DeleteMapping("/{reviewId}")
    @Operation(summary = "删除评价", description = "删除指定评价")
    public ApiResult<Void> deleteReview(
            @Parameter(description = "评价ID") @PathVariable @NotNull Long reviewId,
            @Parameter(description = "管理员ID") @RequestParam @NotNull Long adminId,
            @Parameter(description = "删除原因") @RequestParam(required = false) String reason) {
        
        try {
            log.info("删除评价，reviewId: {}, adminId: {}", reviewId, adminId);
            Boolean result = adminReviewService.deleteReview(reviewId, adminId, reason);
            if (result) {
                return ApiResult.success(null, "评价删除成功");
            } else {
                return ApiResult.error("评价删除失败");
            }
        } catch (Exception e) {
            log.error("删除评价失败", e);
            return ApiResult.error("删除失败：" + e.getMessage());
        }
    }

    @PostMapping("/{reviewId}/pin")
    @Operation(summary = "置顶评价", description = "置顶指定评价")
    public ApiResult<Void> pinReview(
            @Parameter(description = "评价ID") @PathVariable @NotNull Long reviewId,
            @Parameter(description = "管理员ID") @RequestParam @NotNull Long adminId) {
        
        try {
            log.info("置顶评价，reviewId: {}, adminId: {}", reviewId, adminId);
            Boolean result = adminReviewService.pinReview(reviewId, adminId);
            if (result) {
                return ApiResult.success(null, "评价置顶成功");
            } else {
                return ApiResult.error("评价置顶失败");
            }
        } catch (Exception e) {
            log.error("置顶评价失败", e);
            return ApiResult.error("置顶失败：" + e.getMessage());
        }
    }

    @PostMapping("/{reviewId}/unpin")
    @Operation(summary = "取消置顶评价", description = "取消置顶指定评价")
    public ApiResult<Void> unpinReview(
            @Parameter(description = "评价ID") @PathVariable @NotNull Long reviewId,
            @Parameter(description = "管理员ID") @RequestParam @NotNull Long adminId) {
        
        try {
            log.info("取消置顶评价，reviewId: {}, adminId: {}", reviewId, adminId);
            Boolean result = adminReviewService.unpinReview(reviewId, adminId);
            if (result) {
                return ApiResult.success(null, "取消置顶成功");
            } else {
                return ApiResult.error("取消置顶失败");
            }
        } catch (Exception e) {
            log.error("取消置顶评价失败", e);
            return ApiResult.error("取消置顶失败：" + e.getMessage());
        }
    }

    // ==================== 评价回复功能 ====================

    @PostMapping("/{reviewId}/reply")
    @Operation(summary = "管理员回复评价", description = "管理员对评价进行回复")
    public ApiResult<Void> replyToReview(
            @Parameter(description = "评价ID") @PathVariable @NotNull Long reviewId,
            @Parameter(description = "管理员ID") @RequestParam @NotNull Long adminId,
            @Parameter(description = "回复内容") @RequestParam @NotNull String content) {
        
        try {
            log.info("管理员回复评价，reviewId: {}, adminId: {}", reviewId, adminId);
            Boolean result = adminReviewService.replyToReview(reviewId, adminId, content);
            if (result) {
                return ApiResult.success(null, "回复成功");
            } else {
                return ApiResult.error("回复失败");
            }
        } catch (Exception e) {
            log.error("管理员回复评价失败", e);
            return ApiResult.error("回复失败：" + e.getMessage());
        }
    }

    @GetMapping("/{reviewId}/replies")
    @Operation(summary = "查询评价回复列表", description = "查询指定评价的回复列表")
    public ApiResult<List<Map<String, Object>>> getReviewReplies(
            @Parameter(description = "评价ID") @PathVariable @NotNull Long reviewId) {
        
        try {
            log.info("查询评价回复列表，reviewId: {}", reviewId);
            List<Map<String, Object>> result = adminReviewService.getReviewReplies(reviewId);
            return ApiResult.success(result, "查询成功");
        } catch (Exception e) {
            log.error("查询评价回复列表失败", e);
            return ApiResult.error("查询失败：" + e.getMessage());
        }
    }

    @DeleteMapping("/replies/{replyId}")
    @Operation(summary = "删除评价回复", description = "删除指定的评价回复")
    public ApiResult<Void> deleteReviewReply(
            @Parameter(description = "回复ID") @PathVariable @NotNull Long replyId,
            @Parameter(description = "管理员ID") @RequestParam @NotNull Long adminId) {
        
        try {
            log.info("删除评价回复，replyId: {}, adminId: {}", replyId, adminId);
            Boolean result = adminReviewService.deleteReviewReply(replyId, adminId);
            if (result) {
                return ApiResult.success(null, "回复删除成功");
            } else {
                return ApiResult.error("回复删除失败");
            }
        } catch (Exception e) {
            log.error("删除评价回复失败", e);
            return ApiResult.error("删除失败：" + e.getMessage());
        }
    }

    // ==================== 搜索功能 ====================

    @GetMapping("/search")
    @Operation(summary = "搜索评价", description = "根据关键词搜索评价")
    public ApiResult<List<Map<String, Object>>> searchReviews(
            @Parameter(description = "关键词") @RequestParam @NotNull String keyword,
            @Parameter(description = "限制数量") @RequestParam(defaultValue = "20") Integer limit) {
        
        try {
            log.info("搜索评价，keyword: {}, limit: {}", keyword, limit);
            List<Map<String, Object>> result = adminReviewService.searchReviewsByKeyword(keyword, limit);
            return ApiResult.success(result, "搜索成功");
        } catch (Exception e) {
            log.error("搜索评价失败", e);
            return ApiResult.error("搜索失败：" + e.getMessage());
        }
    }

    // ==================== 数据导出功能 ====================

    @PostMapping("/export")
    @Operation(summary = "导出评价数据", description = "导出评价数据到文件")
    public ApiResult<Map<String, Object>> exportReviews(
            @Parameter(description = "查询参数") @RequestBody Map<String, Object> params,
            @Parameter(description = "导出格式") @RequestParam(defaultValue = "excel") String format) {
        
        try {
            log.info("导出评价数据，params: {}, format: {}", params, format);
            Map<String, Object> result = adminReviewService.exportReviews(params, format);
            return ApiResult.success(result, "导出成功");
        } catch (Exception e) {
            log.error("导出评价数据失败", e);
            return ApiResult.error("导出失败：" + e.getMessage());
        }
    }

    @PostMapping("/report")
    @Operation(summary = "生成评价报告", description = "生成评价分析报告")
    public ApiResult<Map<String, Object>> generateReviewReport(
            @Parameter(description = "查询参数") @RequestBody Map<String, Object> params) {
        
        try {
            log.info("生成评价报告，params: {}", params);
            Map<String, Object> result = adminReviewService.generateReviewReport(params);
            return ApiResult.success(result, "报告生成成功");
        } catch (Exception e) {
            log.error("生成评价报告失败", e);
            return ApiResult.error("报告生成失败：" + e.getMessage());
        }
    }

    // ==================== 基础数据获取 ====================

    @GetMapping("/data/restaurants")
    @Operation(summary = "获取餐厅列表", description = "获取餐厅列表用于筛选")
    public ApiResult<List<Map<String, Object>>> getRestaurantList() {
        
        try {
            log.info("获取餐厅列表");
            List<Map<String, Object>> result = adminReviewService.getRestaurantList();
            return ApiResult.success(result, "查询成功");
        } catch (Exception e) {
            log.error("获取餐厅列表失败", e);
            return ApiResult.error("查询失败：" + e.getMessage());
        }
    }

    @GetMapping("/data/windows")
    @Operation(summary = "获取窗口列表", description = "获取指定餐厅的窗口列表")
    public ApiResult<List<Map<String, Object>>> getWindowList(
            @Parameter(description = "餐厅ID") @RequestParam(required = false) Long restaurantId) {
        
        try {
            log.info("获取窗口列表，restaurantId: {}", restaurantId);
            List<Map<String, Object>> result = adminReviewService.getWindowList(restaurantId);
            return ApiResult.success(result, "查询成功");
        } catch (Exception e) {
            log.error("获取窗口列表失败", e);
            return ApiResult.error("查询失败：" + e.getMessage());
        }
    }

    @GetMapping("/{reviewId}/reply-history")
    @Operation(summary = "获取回复历史", description = "获取指定评价的回复历史")
    public ApiResult<List<Map<String, Object>>> getReplyHistory(
            @Parameter(description = "评价ID") @PathVariable @NotNull Long reviewId) {
        
        try {
            log.info("获取回复历史，reviewId: {}", reviewId);
            List<Map<String, Object>> result = adminReviewService.getReplyHistory(reviewId);
            return ApiResult.success(result, "查询成功");
        } catch (Exception e) {
            log.error("获取回复历史失败", e);
            return ApiResult.error("查询失败：" + e.getMessage());
        }
    }

    @GetMapping("/test-count")
    @Operation(summary = "测试评价数量", description = "测试数据库连接和评价数量")
    public ApiResult<Map<String, Object>> testReviewCount() {
        try {
            // 简单计数查询，不依赖复杂的关联
            Long totalCount = adminReviewService.count();
            Map<String, Object> result = new HashMap<>();
            result.put("totalCount", totalCount);
            result.put("databaseConnected", true);
            result.put("timestamp", LocalDateTime.now());
            
            log.info("测试评价数量，总数: {}", totalCount);
            return ApiResult.success(result, "查询成功");
        } catch (Exception e) {
            log.error("测试评价数量失败", e);
            Map<String, Object> result = new HashMap<>();
            result.put("totalCount", 0);
            result.put("databaseConnected", false);
            result.put("error", e.getMessage());
            result.put("timestamp", LocalDateTime.now());
            return ApiResult.error("查询失败：" + e.getMessage());
        }
    }
} 