package com.example.demo02.controller;

import com.example.demo02.dto.ReviewDTO;
import com.example.demo02.entity.Review;
import com.example.demo02.service.ReviewService;
import com.result.Result;
import com.utils.JwtUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 学生端订单评价控制器
 * 专门为学生端提供评价相关功能
 * 
 * @author AI Assistant
 * @since 2025-01-19
 */
@Slf4j
@RestController
@RequestMapping("/reviews")
@Tag(name = "学生端评价管理", description = "学生端评价相关接口")
public class StudentOrderReviewController {

    @Autowired
    private ReviewService reviewService;

    /**
     * 学生提交订单评价
     */
    @PostMapping("/submit-order-review")
    @Operation(summary = "提交订单评价", description = "学生提交订单评价")
    public Result<Long> submitOrderReview(
            @Valid @RequestBody ReviewDTO reviewDTO,
            HttpServletRequest request) {
        try {
            // JWT认证
            String token = extractToken(request);
            if (token == null) {
                return Result.error("未登录，请先登录");
            }
            
            Long userId = JwtUtil.getUserId(token);
            if (userId == null) {
                return Result.error("认证失败，请重新登录");
            }
            
            // 设置用户信息
            reviewDTO.setUserId(userId);
            reviewDTO.setUserType("campus");
            reviewDTO.setType("order");
            
            // 检查是否已经评价过
            if (reviewDTO.getOrderId() != null && !reviewService.canReviewOrder(userId, reviewDTO.getOrderId())) {
                return Result.error("该订单已经评价过，不能重复评价");
            }
            
            Long reviewId = reviewService.submitReview(reviewDTO);
            return Result.success(reviewId, "评价提交成功");
        } catch (Exception e) {
            log.error("学生提交订单评价失败", e);
            return Result.error("评价提交失败：" + e.getMessage());
        }
    }

    /**
     * 学生提交菜品评价
     */
    @PostMapping("/submit-dish-review")
    @Operation(summary = "提交菜品评价", description = "学生提交菜品评价")
    public Result<Long> submitDishReview(
            @Valid @RequestBody ReviewDTO reviewDTO,
            HttpServletRequest request) {
        try {
            // JWT认证
            String token = extractToken(request);
            if (token == null) {
                return Result.error("未登录，请先登录");
            }
            
            Long userId = JwtUtil.getUserId(token);
            if (userId == null) {
                return Result.error("认证失败，请重新登录");
            }
            
            // 设置用户信息
            reviewDTO.setUserId(userId);
            reviewDTO.setUserType("campus");
            reviewDTO.setType("dish");
            
            Long reviewId = reviewService.submitReview(reviewDTO);
            return Result.success(reviewId, "菜品评价提交成功");
        } catch (Exception e) {
            log.error("学生提交菜品评价失败", e);
            return Result.error("菜品评价提交失败：" + e.getMessage());
        }
    }

    /**
     * 获取学生的评价列表
     */
    @GetMapping("/my-reviews")
    @Operation(summary = "获取我的评价列表", description = "获取当前学生的评价列表")
    public Result<Map<String, Object>> getMyReviews(
            @Parameter(description = "评价类型") @RequestParam(required = false) String type,
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") @Min(1) Integer page,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") @Min(1) Integer size,
            @Parameter(description = "开始日期") @RequestParam(required = false) String startDate,
            @Parameter(description = "结束日期") @RequestParam(required = false) String endDate,
            HttpServletRequest request) {
        
        try {
            // JWT认证
            String token = extractToken(request);
            if (token == null) {
                return Result.error("未登录，请先登录");
            }
            
            Long userId = JwtUtil.getUserId(token);
            if (userId == null) {
                return Result.error("认证失败，请重新登录");
            }

            // 获取用户评价（支持时间筛选）
            Map<String, Object> result = reviewService.getUserReviewsWithTimeFilter(userId, page, size, type, startDate, endDate);
            
            return Result.success(result);
        } catch (Exception e) {
            log.error("获取学生评价列表失败", e);
            return Result.error("获取评价列表失败：" + e.getMessage());
        }
    }

    /**
     * 检查订单是否可以评价
     */
    @GetMapping("/can-review-order")
    @Operation(summary = "检查订单是否可以评价", description = "检查订单是否可以评价")
    public Result<Map<String, Object>> canReviewOrder(
            @Parameter(description = "订单ID") @RequestParam @NotNull Long orderId,
            HttpServletRequest request) {
        
        try {
            // JWT认证
            String token = extractToken(request);
            if (token == null) {
                return Result.error("未登录，请先登录");
            }
            
            Long userId = JwtUtil.getUserId(token);
            if (userId == null) {
                return Result.error("认证失败，请重新登录");
            }

            boolean canReview = reviewService.canReviewOrder(userId, orderId);
            boolean hasReviewed = !canReview;
            
            Map<String, Object> data = new HashMap<>();
            data.put("canReview", canReview);
            data.put("hasReviewed", hasReviewed);
            
            return Result.success(data, canReview ? "可以评价" : "已经评价过");
        } catch (Exception e) {
            log.error("检查订单评价状态失败", e);
            return Result.error("检查评价状态失败：" + e.getMessage());
        }
    }

    /**
     * 获取订单的评价详情
     */
    @GetMapping("/order/{orderId}")
    @Operation(summary = "获取订单评价详情", description = "获取订单评价详情")
    public Result<List<Review>> getOrderReviews(
            @Parameter(description = "订单ID") @PathVariable @NotNull Long orderId) {
        
        try {
            // 实现获取订单评价的逻辑
            List<Review> reviews = reviewService.getOrderReviews(orderId);
            return Result.success(reviews);
        } catch (Exception e) {
            log.error("获取订单评价详情失败", e);
            return Result.error("获取订单评价详情失败：" + e.getMessage());
        }
    }

    /**
     * 获取菜品评价列表
     */
    @GetMapping("/dish/{dishId}")
    @Operation(summary = "获取菜品评价列表", description = "获取菜品评价列表")
    public Result<Map<String, Object>> getDishReviews(
            @Parameter(description = "菜品ID") @PathVariable @NotNull Long dishId,
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") @Min(1) Integer page,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") @Min(1) Integer size,
            @Parameter(description = "最低评分") @RequestParam(required = false) BigDecimal rating) {
        
        try {
            List<Review> reviews = reviewService.getDishReviews(dishId, size);
            
            Map<String, Object> result = new HashMap<>();
            result.put("data", reviews);
            result.put("total", reviews.size());
            result.put("current", page);
            result.put("size", size);
            
            return Result.success(result);
        } catch (Exception e) {
            log.error("获取菜品评价列表失败", e);
            return Result.error("获取菜品评价列表失败：" + e.getMessage());
        }
    }

    /**
     * 获取窗口评价列表（学生视角）
     */
    @GetMapping("/window/{windowId}")
    @Operation(summary = "获取窗口评价列表", description = "获取窗口评价列表")
    public Result<Map<String, Object>> getWindowReviews(
            @Parameter(description = "窗口ID") @PathVariable @NotNull Long windowId,
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") @Min(1) Integer page,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") @Min(1) Integer size,
            @Parameter(description = "最低评分") @RequestParam(required = false) BigDecimal rating) {
        
        try {
            // 实现获取窗口评价的逻辑
            Map<String, Object> result = reviewService.getWindowReviewsPage(windowId, page, size, rating);
            return Result.success(result);
        } catch (Exception e) {
            log.error("获取窗口评价列表失败", e);
            return Result.error("获取窗口评价列表失败：" + e.getMessage());
        }
    }

    /**
     * 获取窗口评价统计（学生视角）
     */
    @GetMapping("/window/{windowId}/stats")
    @Operation(summary = "获取窗口评价统计", description = "获取窗口评价统计")
    public Result<ReviewService.ReviewStatistics> getWindowStats(
            @Parameter(description = "窗口ID") @PathVariable @NotNull Long windowId) {
        
        try {
            // 实现获取窗口评价统计的逻辑
            ReviewService.ReviewStatistics stats = reviewService.getWindowReviewStatistics(windowId);
            return Result.success(stats);
        } catch (Exception e) {
            log.error("获取窗口评价统计失败", e);
            return Result.error("获取窗口评价统计失败：" + e.getMessage());
        }
    }

    /**
     * 获取菜品评价统计（学生视角）
     */
    @GetMapping("/dish/{dishId}/stats")
    @Operation(summary = "获取菜品评价统计", description = "获取菜品评价统计")
    public Result<ReviewService.ReviewStatistics> getDishStats(
            @Parameter(description = "菜品ID") @PathVariable @NotNull Long dishId) {
        
        try {
            ReviewService.ReviewStatistics stats = reviewService.getDishReviewStatistics(dishId);
            return Result.success(stats);
        } catch (Exception e) {
            log.error("获取菜品评价统计失败", e);
            return Result.error("获取菜品评价统计失败：" + e.getMessage());
        }
    }

    /**
     * 点赞评价
     */
    @PostMapping("/{reviewId}/like")
    @Operation(summary = "点赞评价", description = "为评价点赞")
    public Result<Boolean> likeReview(
            @Parameter(description = "评价ID") @PathVariable @NotNull Long reviewId,
            HttpServletRequest request) {
        
        try {
            // JWT认证
            String token = extractToken(request);
            if (token == null) {
                return Result.error("未登录，请先登录");
            }
            
            Long userId = JwtUtil.getUserId(token);
            if (userId == null) {
                return Result.error("认证失败，请重新登录");
            }

            boolean success = reviewService.likeReview(reviewId, userId);
            return Result.success(success, success ? "点赞成功" : "点赞失败");
        } catch (Exception e) {
            log.error("点赞评价失败", e);
            return Result.error("点赞评价失败：" + e.getMessage());
        }
    }

    /**
     * 取消点赞评价
     */
    @DeleteMapping("/{reviewId}/like")
    @Operation(summary = "取消点赞评价", description = "取消评价点赞")
    public Result<Boolean> unlikeReview(
            @Parameter(description = "评价ID") @PathVariable @NotNull Long reviewId,
            HttpServletRequest request) {
        
        try {
            // JWT认证
            String token = extractToken(request);
            if (token == null) {
                return Result.error("未登录，请先登录");
            }
            
            Long userId = JwtUtil.getUserId(token);
            if (userId == null) {
                return Result.error("认证失败，请重新登录");
            }

            boolean success = reviewService.unlikeReview(reviewId, userId);
            return Result.success(success, success ? "取消点赞成功" : "取消点赞失败");
        } catch (Exception e) {
            log.error("取消点赞评价失败", e);
            return Result.error("取消点赞评价失败：" + e.getMessage());
        }
    }

    /**
     * 获取热门评价标签
     */
    @GetMapping("/popular-tags")
    @Operation(summary = "获取热门评价标签", description = "获取热门评价标签")
    public Result<List<Map<String, Object>>> getPopularTags(
            @Parameter(description = "窗口ID") @RequestParam(required = false) Long windowId,
            @Parameter(description = "餐厅ID") @RequestParam(required = false) Long restaurantId,
            @Parameter(description = "限制数量") @RequestParam(defaultValue = "10") Integer limit) {
        
        try {
            // 实现获取热门标签的逻辑
            List<Map<String, Object>> tags = reviewService.getPopularTags(windowId, restaurantId, limit);
            return Result.success(tags);
        } catch (Exception e) {
            log.error("获取热门标签失败", e);
            return Result.error("获取热门标签失败：" + e.getMessage());
        }
    }

    /**
     * 搜索评价
     */
    @GetMapping("/search")
    @Operation(summary = "搜索评价", description = "搜索评价")
    public Result<Map<String, Object>> searchReviews(
            @Parameter(description = "搜索关键词") @RequestParam String keyword,
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") @Min(1) Integer page,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") @Min(1) Integer size,
            @Parameter(description = "窗口ID") @RequestParam(required = false) Long windowId,
            @Parameter(description = "餐厅ID") @RequestParam(required = false) Long restaurantId,
            @Parameter(description = "最低评分") @RequestParam(required = false) BigDecimal rating) {
        
        try {
            // 实现搜索评价的逻辑
            Map<String, Object> result = reviewService.searchReviews(keyword, windowId, restaurantId, rating, page, size);
            return Result.success(result);
        } catch (Exception e) {
            log.error("搜索评价失败", e);
            return Result.error("搜索评价失败：" + e.getMessage());
        }
    }

    /**
     * 获取最新评价
     */
    @GetMapping("/latest")
    @Operation(summary = "获取最新评价", description = "获取最新评价")
    public Result<List<Review>> getLatestReviews(
            @Parameter(description = "窗口ID") @RequestParam(required = false) Long windowId,
            @Parameter(description = "餐厅ID") @RequestParam(required = false) Long restaurantId,
            @Parameter(description = "限制数量") @RequestParam(defaultValue = "10") Integer limit) {
        
        try {
            List<Review> reviews = reviewService.getRecommendedReviews(restaurantId, limit);
            return Result.success(reviews);
        } catch (Exception e) {
            log.error("获取最新评价失败", e);
            return Result.error("获取最新评价失败：" + e.getMessage());
        }
    }

    /**
     * 修改我的评价
     */
    @PutMapping("/{reviewId}")
    @Operation(summary = "修改我的评价", description = "修改我的评价")
    public Result<Boolean> updateMyReview(
            @Parameter(description = "评价ID") @PathVariable @NotNull Long reviewId,
            @Valid @RequestBody ReviewDTO reviewDTO,
            HttpServletRequest request) {
        
        try {
            // JWT认证
            String token = extractToken(request);
            if (token == null) {
                return Result.error("未登录，请先登录");
            }
            
            Long userId = JwtUtil.getUserId(token);
            if (userId == null) {
                return Result.error("认证失败，请重新登录");
            }

            // 实现修改评价的逻辑，需要验证评价所有者
            boolean success = reviewService.updateReview(reviewId, userId, reviewDTO);
            return Result.success(success, success ? "修改成功" : "修改失败");
        } catch (Exception e) {
            log.error("修改评价失败", e);
            return Result.error("修改评价失败：" + e.getMessage());
        }
    }

    /**
     * 删除我的评价
     */
    @DeleteMapping("/{reviewId}")
    @Operation(summary = "删除我的评价", description = "删除我的评价")
    public Result<Boolean> deleteMyReview(
            @Parameter(description = "评价ID") @PathVariable @NotNull Long reviewId,
            HttpServletRequest request) {
        
        try {
            // JWT认证
            String token = extractToken(request);
            if (token == null) {
                return Result.error("未登录，请先登录");
            }
            
            Long userId = JwtUtil.getUserId(token);
            if (userId == null) {
                return Result.error("认证失败，请重新登录");
            }

            boolean success = reviewService.deleteReview(reviewId, userId);
            return Result.success(success, success ? "删除成功" : "删除失败");
        } catch (Exception e) {
            log.error("删除评价失败", e);
            return Result.error("删除评价失败：" + e.getMessage());
        }
    }

    /**
     * 获取评分分布
     */
    @GetMapping("/rating-distribution")
    @Operation(summary = "获取评分分布", description = "获取评分分布")
    public Result<Map<String, Object>> getRatingDistribution(
            @Parameter(description = "窗口ID") @RequestParam(required = false) Long windowId,
            @Parameter(description = "餐厅ID") @RequestParam(required = false) Long restaurantId,
            @Parameter(description = "菜品ID") @RequestParam(required = false) Long dishId) {
        
        try {
            // 实现获取评分分布的逻辑
            Map<String, Object> distribution = reviewService.getRatingDistribution(windowId, restaurantId, dishId);
            return Result.success(distribution);
        } catch (Exception e) {
            log.error("获取评分分布失败", e);
            return Result.error("获取评分分布失败：" + e.getMessage());
        }
    }

    /**
     * 获取平均评分
     */
    @GetMapping("/average-rating")
    @Operation(summary = "获取平均评分", description = "获取平均评分")
    public Result<BigDecimal> getAverageRating(
            @Parameter(description = "窗口ID") @RequestParam(required = false) Long windowId,
            @Parameter(description = "餐厅ID") @RequestParam(required = false) Long restaurantId,
            @Parameter(description = "菜品ID") @RequestParam(required = false) Long dishId) {
        
        try {
            BigDecimal avgRating = BigDecimal.ZERO;
            if (restaurantId != null) {
                avgRating = reviewService.getRestaurantAverageRating(restaurantId);
            } else if (dishId != null) {
                avgRating = reviewService.getDishAverageRating(dishId);
            }
            
            return Result.success(avgRating);
        } catch (Exception e) {
            log.error("计算平均评分失败", e);
            return Result.error("计算平均评分失败：" + e.getMessage());
        }
    }

    /**
     * 从请求中提取Token
     */
    private String extractToken(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            return authHeader.substring(7);
        }
        return null;
    }
} 