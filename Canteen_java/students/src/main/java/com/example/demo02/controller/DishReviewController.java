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
 * 菜品评价控制器
 * 专门处理菜品相关的评价API
 */
@RestController
@RequestMapping("/api/dishes")
@Tag(name = "菜品评价管理")
@Slf4j
public class DishReviewController {

    @Autowired
    private ReviewService reviewService;

    @PostMapping("/{dishId}/reviews")
    @Operation(summary = "提交菜品评价")
    public Result<Long> submitDishReview(
            @Parameter(description = "菜品ID", required = true) @PathVariable Long dishId,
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
            
            // 设置用户ID和菜品ID
            reviewDTO.setUserId(userId);
            reviewDTO.setDishId(dishId);
            reviewDTO.setType("dish");
            
            Long reviewId = reviewService.submitReview(reviewDTO);
            if (reviewId != null) {
                return Result.success(reviewId);
            } else {
                return Result.error("提交评价失败");
            }
        } catch (Exception e) {
            log.error("提交菜品评价失败", e);
            return Result.error("提交评价失败：" + e.getMessage());
        }
    }

    @GetMapping("/{dishId}/reviews")
    @Operation(summary = "获取菜品评价列表")
    public Result<List<Review>> getDishReviews(
            @Parameter(description = "菜品ID", required = true) @PathVariable Long dishId,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "20") Integer limit) {
        try {
            List<Review> reviews = reviewService.getDishReviews(dishId, limit);
            return Result.success(reviews);
        } catch (Exception e) {
            log.error("获取菜品评价列表失败，菜品ID: {}", dishId, e);
            return Result.error("获取菜品评价列表失败");
        }
    }

    @GetMapping("/{dishId}/reviews/statistics")
    @Operation(summary = "获取菜品评价统计")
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