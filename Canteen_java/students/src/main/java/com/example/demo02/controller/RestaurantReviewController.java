package com.example.demo02.controller;

import com.example.demo02.dto.ReviewDTO;
import com.example.demo02.entity.Review;
import com.example.demo02.service.ReviewService;
import com.result.Result;
import com.utils.JwtUtil;

import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 餐厅评价控制器
 * 专门处理餐厅相关的评价API
 */
@RestController
@RequestMapping("/api/restaurants")
@Tag(name = "餐厅评价管理")
@Slf4j
public class RestaurantReviewController {

    @Autowired
    private ReviewService reviewService;

    @PostMapping("/{restaurantId}/reviews")
    @Operation(summary = "提交餐厅评价")
    public Result<Long> submitRestaurantReview(
            @Parameter(description = "餐厅ID", required = true) @PathVariable Long restaurantId,
            @RequestBody ReviewDTO reviewDTO,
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
            
            // 设置用户ID和餐厅ID
            reviewDTO.setUserId(userId);
            reviewDTO.setRestaurantId(restaurantId);
            reviewDTO.setType("canteen");
            
            Long reviewId = reviewService.submitReview(reviewDTO);
            if (reviewId != null) {
                return Result.success(reviewId);
            } else {
                return Result.error("提交评价失败");
            }
        } catch (Exception e) {
            log.error("提交餐厅评价失败", e);
            return Result.error("提交评价失败：" + e.getMessage());
        }
    }

    @GetMapping("/{restaurantId}/reviews")
    @Operation(summary = "获取餐厅评价列表")
    public Result<List<Review>> getRestaurantReviews(
            @Parameter(description = "餐厅ID", required = true) @PathVariable Long restaurantId,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "20") Integer limit) {
        try {
            List<Review> reviews = reviewService.getRestaurantReviews(restaurantId, limit);
            return Result.success(reviews);
        } catch (Exception e) {
            log.error("获取餐厅评价列表失败，餐厅ID: {}", restaurantId, e);
            return Result.error("获取餐厅评价列表失败");
        }
    }

    @GetMapping("/{restaurantId}/reviews/statistics")
    @Operation(summary = "获取餐厅评价统计")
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

    /**
     * 提取JWT Token
     */
    private String extractToken(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            return authHeader.substring(7);
        }
        return null;
    }
} 