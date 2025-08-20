package com.example.demo02.controller;

import com.example.demo02.dto.ReviewDTO;
import com.example.demo02.entity.Review;
import com.example.demo02.service.ReviewService;
import com.result.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 评价控制器
 */
@RestController
@RequestMapping("/api/reviews")
@Tag(name = "评价管理", description = "评价相关接口")
@Slf4j
public class ReviewController {

    @Autowired
    private ReviewService reviewService;

    @PostMapping("/submit")
    @Operation(summary = "提交评价", description = "提交用户评价")
    public Result<Long> submitReview(@RequestBody ReviewDTO reviewDTO) {
        try {
            Long reviewId = reviewService.submitReview(reviewDTO);
            if (reviewId != null) {
                return Result.success(reviewId);
            } else {
                return Result.error("提交评价失败");
            }
        } catch (Exception e) {
            log.error("提交评价失败", e);
            return Result.error("提交评价失败：" + e.getMessage());
        }
    }

    @GetMapping("/user/{userId}")
    @Operation(summary = "获取用户评价列表", description = "获取指定用户的评价列表")
    public Result<List<Review>> getUserReviews(
            @Parameter(description = "用户ID", required = true) @PathVariable Long userId,
            @Parameter(description = "限制条数") @RequestParam(defaultValue = "20") Integer limit) {
        try {
            List<Review> reviews = reviewService.getUserReviews(userId, limit);
            return Result.success(reviews);
        } catch (Exception e) {
            log.error("获取用户评价列表失败，用户ID: {}", userId, e);
            return Result.error("获取用户评价列表失败");
        }
    }

    @GetMapping("/restaurant/{restaurantId}")
    @Operation(summary = "获取餐厅评价列表", description = "获取指定餐厅的评价列表")
    public Result<List<Review>> getRestaurantReviews(
            @Parameter(description = "餐厅ID", required = true) @PathVariable Long restaurantId,
            @Parameter(description = "限制条数") @RequestParam(defaultValue = "20") Integer limit) {
        try {
            List<Review> reviews = reviewService.getRestaurantReviews(restaurantId, limit);
            return Result.success(reviews);
        } catch (Exception e) {
            log.error("获取餐厅评价列表失败，餐厅ID: {}", restaurantId, e);
            return Result.error("获取餐厅评价列表失败");
        }
    }

    @GetMapping("/dish/{dishId}")
    @Operation(summary = "获取菜品评价列表", description = "获取指定菜品的评价列表")
    public Result<List<Review>> getDishReviews(
            @Parameter(description = "菜品ID", required = true) @PathVariable Long dishId,
            @Parameter(description = "限制条数") @RequestParam(defaultValue = "20") Integer limit) {
        try {
            List<Review> reviews = reviewService.getDishReviews(dishId, limit);
            return Result.success(reviews);
        } catch (Exception e) {
            log.error("获取菜品评价列表失败，菜品ID: {}", dishId, e);
            return Result.error("获取菜品评价列表失败");
        }
    }

    @GetMapping("/restaurant/{restaurantId}/statistics")
    @Operation(summary = "获取餐厅评价统计", description = "获取餐厅的评价统计信息")
    public Result<ReviewService.ReviewStatistics> getRestaurantReviewStatistics(
            @Parameter(description = "餐厅ID", required = true) @PathVariable Long restaurantId) {
        try {
            ReviewService.ReviewStatistics statistics = reviewService.getRestaurantReviewStatistics(restaurantId);
            return Result.success(statistics);
        } catch (Exception e) {
            log.error("获取餐厅评价统计失败，餐厅ID: {}", restaurantId, e);
            return Result.error("获取餐厅评价统计失败");
        }
    }

    @GetMapping("/dish/{dishId}/statistics")
    @Operation(summary = "获取菜品评价统计", description = "获取菜品的评价统计信息")
    public Result<ReviewService.ReviewStatistics> getDishReviewStatistics(
            @Parameter(description = "菜品ID", required = true) @PathVariable Long dishId) {
        try {
            ReviewService.ReviewStatistics statistics = reviewService.getDishReviewStatistics(dishId);
            return Result.success(statistics);
        } catch (Exception e) {
            log.error("获取菜品评价统计失败，菜品ID: {}", dishId, e);
            return Result.error("获取菜品评价统计失败");
        }
    }

    @PostMapping("/{reviewId}/like")
    @Operation(summary = "点赞评价", description = "为评价点赞")
    public Result<Boolean> likeReview(
            @Parameter(description = "评价ID", required = true) @PathVariable Long reviewId,
            @Parameter(description = "用户ID", required = true) @RequestParam Long userId) {
        try {
            boolean success = reviewService.likeReview(reviewId, userId);
            return Result.success(success);
        } catch (Exception e) {
            log.error("点赞评价失败，评价ID: {}, 用户ID: {}", reviewId, userId, e);
            return Result.error("点赞评价失败");
        }
    }

    @PostMapping("/{reviewId}/unlike")
    @Operation(summary = "取消点赞评价", description = "取消评价点赞")
    public Result<Boolean> unlikeReview(
            @Parameter(description = "评价ID", required = true) @PathVariable Long reviewId,
            @Parameter(description = "用户ID", required = true) @RequestParam Long userId) {
        try {
            boolean success = reviewService.unlikeReview(reviewId, userId);
            return Result.success(success);
        } catch (Exception e) {
            log.error("取消点赞评价失败，评价ID: {}, 用户ID: {}", reviewId, userId, e);
            return Result.error("取消点赞评价失败");
        }
    }

    @GetMapping("/can-review")
    @Operation(summary = "检查用户是否可以评价订单", description = "检查用户是否有权限评价指定订单")
    public Result<Boolean> canReviewOrder(
            @Parameter(description = "用户ID", required = true) @RequestParam Long userId,
            @Parameter(description = "订单ID", required = true) @RequestParam Long orderId) {
        try {
            boolean canReview = reviewService.canReviewOrder(userId, orderId);
            return Result.success(canReview);
        } catch (Exception e) {
            log.error("检查评价权限失败，用户ID: {}, 订单ID: {}", userId, orderId, e);
            return Result.error("检查评价权限失败");
        }
    }

    @GetMapping("/recommended")
    @Operation(summary = "获取推荐评价", description = "获取推荐的评价列表")
    public Result<List<Review>> getRecommendedReviews(
            @Parameter(description = "餐厅ID（可选）") @RequestParam(required = false) Long restaurantId,
            @Parameter(description = "限制条数") @RequestParam(defaultValue = "10") Integer limit) {
        try {
            List<Review> reviews = reviewService.getRecommendedReviews(restaurantId, limit);
            return Result.success(reviews);
        } catch (Exception e) {
            log.error("获取推荐评价失败", e);
            return Result.error("获取推荐评价失败");
        }
    }

    @DeleteMapping("/{reviewId}")
    @Operation(summary = "删除评价", description = "删除指定的评价")
    public Result<Boolean> deleteReview(
            @Parameter(description = "评价ID", required = true) @PathVariable Long reviewId,
            @Parameter(description = "用户ID", required = true) @RequestParam Long userId) {
        try {
            boolean success = reviewService.deleteReview(reviewId, userId);
            return Result.success(success);
        } catch (Exception e) {
            log.error("删除评价失败，评价ID: {}, 用户ID: {}", reviewId, userId, e);
            return Result.error("删除评价失败");
        }
    }

    @GetMapping("/rating/{restaurantId}")
    @Operation(summary = "获取餐厅平均评分", description = "获取餐厅的平均评分和评价数量")
    public Result<Map<String, Object>> getRestaurantRating(
            @Parameter(description = "餐厅ID", required = true) @PathVariable Long restaurantId) {
        try {
            BigDecimal averageRating = reviewService.getRestaurantAverageRating(restaurantId);
            ReviewService.ReviewStatistics statistics = reviewService.getRestaurantReviewStatistics(restaurantId);
            
            Map<String, Object> result = new HashMap<>();
            result.put("averageRating", averageRating);
            result.put("reviewCount", statistics.getTotalCount());
            
            return Result.success(result);
        } catch (Exception e) {
            log.error("获取餐厅评分失败，餐厅ID: {}", restaurantId, e);
            return Result.error("获取餐厅评分失败");
        }
    }
} 