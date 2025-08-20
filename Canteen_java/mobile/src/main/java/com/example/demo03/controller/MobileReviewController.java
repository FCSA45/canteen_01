package com.example.demo03.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.demo03.entity.Review;
import com.example.demo03.entity.ReviewReply;
import com.example.demo03.service.ReviewService;
import com.example.demo03.service.ReviewReplyService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Mobile端评价管理控制器
 * 专为窗口商家提供评价管理功能
 * 
 * @author AI Assistant
 * @since 2024-12-19
 */
@Slf4j
@RestController
@RequestMapping("/api/mobile/reviews")
@CrossOrigin(origins = "*", allowedHeaders = "*")
public class MobileReviewController {

    @Autowired
    private ReviewService reviewService;
    
    @Autowired
    private ReviewReplyService reviewReplyService;

    /**
     * 分页查询窗口评价列表
     * GET /api/mobile/reviews/window/{windowId}
     */
    @GetMapping("/window/{windowId}")
    public ResponseEntity<Map<String, Object>> getWindowReviews(
            @PathVariable @NotNull Long windowId,
            @RequestParam(defaultValue = "1") @Min(1) Integer page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) Integer size,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Integer rating,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) Boolean hasReply,
            @RequestParam(required = false) String dateStart,
            @RequestParam(required = false) String dateEnd,
            @RequestParam(required = false) String keyword) {
        
        try {
            log.info("查询窗口评价列表 - windowId: {}, current: {}, size: {}", windowId, page, size);
            
            Map<String, Object> params = new HashMap<>();
            params.put("status", status);
            params.put("rating", rating);
            params.put("type", type);
            params.put("hasReply", hasReply);
            params.put("dateStart", dateStart);
            params.put("dateEnd", dateEnd);
            params.put("keyword", keyword);
            
            IPage<Map<String, Object>> pageResult = reviewService.selectWindowReviewPage(
                new Page<>(page, size), windowId, params);
            
            Map<String, Object> result = new HashMap<>();
            result.put("code", 200);
            result.put("message", "查询成功");
            result.put("data", Map.of(
                "records", pageResult.getRecords(),
                "total", pageResult.getTotal(),
                "pages", pageResult.getPages(),
                "current", pageResult.getCurrent(),
                "size", pageResult.getSize()
            ));
            
            return ResponseEntity.ok(result);
            
        } catch (Exception e) {
            log.error("获取窗口评价列表失败", e);
            Map<String, Object> errorResult = new HashMap<>();
            errorResult.put("code", 500);
            errorResult.put("message", "查询失败：查询窗口评价失败");
            errorResult.put("data", null);
            return ResponseEntity.status(500).body(errorResult);
        }
    }

    /**
     * 获取评价详情
     * GET /api/mobile/reviews/{reviewId}
     */
    @GetMapping("/{reviewId}")
    public ResponseEntity<Map<String, Object>> getReviewDetail(@PathVariable @NotNull Long reviewId) {
        try {
            log.info("获取评价详情 - 评价ID: {}", reviewId);
            
            Map<String, Object> reviewDetail = reviewService.selectReviewDetailById(reviewId);
            
            if (reviewDetail == null) {
                Map<String, Object> result = new HashMap<>();
                result.put("code", 404);
                result.put("message", "评价不存在");
                result.put("data", null);
                return ResponseEntity.status(404).body(result);
            }
            
            Map<String, Object> result = new HashMap<>();
            result.put("code", 200);
            result.put("message", "查询成功");
            result.put("data", reviewDetail);
            
            return ResponseEntity.ok(result);
            
        } catch (Exception e) {
            log.error("获取评价详情失败", e);
            Map<String, Object> errorResult = new HashMap<>();
            errorResult.put("code", 500);
            errorResult.put("message", "查询失败：" + e.getMessage());
            errorResult.put("data", null);
            return ResponseEntity.status(500).body(errorResult);
        }
    }

    /**
     * 商家回复评价
     * POST /api/mobile/reviews/{reviewId}/reply
     */
    @PostMapping("/{reviewId}/reply")
    public ResponseEntity<Map<String, Object>> replyReview(
            @PathVariable @NotNull Long reviewId,
            @RequestBody @Valid Map<String, Object> request) {
        
        try {
            Long userId = Long.valueOf(request.get("userId").toString());
            String userType = request.get("userType").toString();
            String content = request.get("content").toString();
            
            if (content == null || content.trim().isEmpty()) {
                Map<String, Object> result = new HashMap<>();
                result.put("code", 400);
                result.put("message", "回复内容不能为空");
                result.put("data", null);
                return ResponseEntity.badRequest().body(result);
            }
            
            log.info("商家回复评价 - 评价ID: {}, 用户ID: {}, 用户类型: {}", reviewId, userId, userType);
            
            // 检查评价是否存在
            Map<String, Object> reviewDetail = reviewService.selectReviewDetailById(reviewId);
            if (reviewDetail == null) {
                Map<String, Object> result = new HashMap<>();
                result.put("code", 404);
                result.put("message", "评价不存在");
                result.put("data", null);
                return ResponseEntity.status(404).body(result);
            }
            
            // 创建回复记录（使用ReviewReplyService）
            boolean success = reviewReplyService.save(
                com.example.demo03.entity.ReviewReply.builder()
                    .reviewId(reviewId)
                    .userId(userId)
                    .userType(userType)
                    .parentId(null)
                    .content(content.trim())
                    .status("normal")
                    .createdAt(LocalDateTime.now())
                    .updatedAt(LocalDateTime.now())
                    .build()
            );
            
            if (success) {
                // 更新评价的回复数量
                reviewService.incrementReplyCount(reviewId);
                
                Map<String, Object> result = new HashMap<>();
                result.put("code", 200);
                result.put("message", "回复成功");
                result.put("data", null);
                
                return ResponseEntity.ok(result);
            } else {
                Map<String, Object> result = new HashMap<>();
                result.put("code", 500);
                result.put("message", "回复失败");
                result.put("data", null);
                return ResponseEntity.status(500).body(result);
            }
            
        } catch (Exception e) {
            log.error("商家回复评价失败", e);
            Map<String, Object> errorResult = new HashMap<>();
            errorResult.put("code", 500);
            errorResult.put("message", "回复失败：" + e.getMessage());
            errorResult.put("data", null);
            return ResponseEntity.status(500).body(errorResult);
        }
    }

    /**
     * 获取窗口评价统计
     * GET /api/mobile/reviews/stats/window/{windowId}
     */
    @GetMapping("/stats/window/{windowId}")
    public ResponseEntity<Map<String, Object>> getWindowStats(
            @PathVariable @NotNull Long windowId,
            @RequestParam(required = false) String dateStart,
            @RequestParam(required = false) String dateEnd) {
        
        try {
            log.info("获取窗口评价统计 - windowId: {}, dateStart: {}, dateEnd: {}", windowId, dateStart, dateEnd);
            
            Map<String, Object> stats = reviewService.getWindowReviewStats(windowId, dateStart, dateEnd);
            
            Map<String, Object> result = new HashMap<>();
            result.put("code", 200);
            result.put("message", "查询成功");
            result.put("data", stats);
            
            return ResponseEntity.ok(result);
            
        } catch (Exception e) {
            log.error("获取窗口评价统计失败", e);
            Map<String, Object> errorResult = new HashMap<>();
            errorResult.put("code", 500);
            errorResult.put("message", "查询失败：获取窗口评价统计失败");
            errorResult.put("data", null);
            return ResponseEntity.status(500).body(errorResult);
        }
    }

    /**
     * 获取评分分布统计
     * GET /api/mobile/reviews/stats/rating-distribution
     */
    @GetMapping("/stats/rating-distribution")
    public ResponseEntity<Map<String, Object>> getRatingDistribution(
            @RequestParam(required = false) Long windowId,
            @RequestParam(required = false) Long restaurantId,
            @RequestParam(required = false) String dateStart,
            @RequestParam(required = false) String dateEnd) {
        
        try {
            log.info("获取评分分布统计 - 窗口ID: {}, 餐厅ID: {}, 日期范围: {} - {}", windowId, restaurantId, dateStart, dateEnd);
            
            Map<String, Object> distribution;
            if (windowId != null) {
                distribution = reviewService.getWindowRatingDistribution(windowId, dateStart, dateEnd);
            } else if (restaurantId != null) {
                distribution = reviewService.getRestaurantRatingDistribution(restaurantId, dateStart, dateEnd);
            } else {
                Map<String, Object> errorResult = new HashMap<>();
                errorResult.put("code", 400);
                errorResult.put("message", "必须指定窗口ID或餐厅ID");
                errorResult.put("data", null);
                return ResponseEntity.badRequest().body(errorResult);
            }
            
            Map<String, Object> result = new HashMap<>();
            result.put("code", 200);
            result.put("message", "查询成功");
            result.put("data", distribution);
            
            return ResponseEntity.ok(result);
            
        } catch (Exception e) {
            log.error("获取评分分布统计失败", e);
            Map<String, Object> errorResult = new HashMap<>();
            errorResult.put("code", 500);
            errorResult.put("message", "查询失败：" + e.getMessage());
            errorResult.put("data", null);
            return ResponseEntity.status(500).body(errorResult);
        }
    }

    /**
     * 获取热门标签
     * GET /api/mobile/reviews/stats/popular-tags
     */
    @GetMapping("/stats/popular-tags")
    public ResponseEntity<Map<String, Object>> getPopularTags(
            @RequestParam(required = false) Long windowId,
            @RequestParam(required = false) Long restaurantId,
            @RequestParam(defaultValue = "10") @Min(1) @Max(50) Integer limit) {
        
        try {
            log.info("获取热门标签 - 窗口ID: {}, 餐厅ID: {}, 限制: {}", windowId, restaurantId, limit);
            
            List<Map<String, Object>> tags = reviewService.selectPopularTags(windowId, restaurantId, limit);
            
            Map<String, Object> result = new HashMap<>();
            result.put("code", 200);
            result.put("message", "查询成功");
            result.put("data", tags);
            
            return ResponseEntity.ok(result);
            
        } catch (Exception e) {
            log.error("获取热门标签失败", e);
            Map<String, Object> errorResult = new HashMap<>();
            errorResult.put("code", 500);
            errorResult.put("message", "查询失败：" + e.getMessage());
            errorResult.put("data", null);
            return ResponseEntity.status(500).body(errorResult);
        }
    }

    /**
     * 获取评价趋势（兼容性保留）
     * GET /api/mobile/reviews/stats/trends
     */
    @GetMapping("/stats/trends")
    public ResponseEntity<Map<String, Object>> getReviewTrends(
            @RequestParam(required = false) Long windowId,
            @RequestParam(required = false) Long restaurantId,
            @RequestParam(required = false) String dateStart,
            @RequestParam(required = false) String dateEnd) {
        
        try {
            log.info("获取评价趋势 - 窗口ID: {}, 餐厅ID: {}, 日期范围: {} - {}", windowId, restaurantId, dateStart, dateEnd);
            
            List<Map<String, Object>> trends = reviewService.getReviewTrends(windowId, restaurantId, dateStart, dateEnd);
            
            Map<String, Object> result = new HashMap<>();
            result.put("code", 200);
            result.put("message", "查询成功");
            result.put("data", trends);
            
            return ResponseEntity.ok(result);
            
        } catch (Exception e) {
            log.error("获取评价趋势失败", e);
            Map<String, Object> errorResult = new HashMap<>();
            errorResult.put("code", 500);
            errorResult.put("message", "查询失败：" + e.getMessage());
            errorResult.put("data", null);
            return ResponseEntity.status(500).body(errorResult);
        }
    }
} 