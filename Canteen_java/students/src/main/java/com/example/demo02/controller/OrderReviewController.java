package com.example.demo02.controller;

import com.example.demo02.dto.OrderReviewDTO;
import com.example.demo02.dto.ReviewDTO;
import com.example.demo02.entity.Review;
import com.example.demo02.entity.Order;
import com.example.demo02.service.ReviewService;
import com.example.demo02.service.OrderService;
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
import java.util.Map;
import java.util.HashMap;

/**
 * 订单评价控制器
 * 专门处理订单相关的评价API
 */
@RestController
@RequestMapping("/api/orders")
@Tag(name = "订单评价管理")
@Slf4j
public class OrderReviewController {

    @Autowired
    private ReviewService reviewService;
    
    @Autowired
    private OrderService orderService;

    @PostMapping("/{orderId}/reviews")
    @Operation(summary = "提交订单评价")
    public Result<Long> submitOrderReview(
            @Parameter(description = "订单ID", required = true) @PathVariable Long orderId,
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
            
            // 设置用户ID和订单ID
            reviewDTO.setUserId(userId);
            reviewDTO.setOrderId(orderId);
            reviewDTO.setType("order");
            
            Long reviewId = reviewService.submitReview(reviewDTO);
            if (reviewId != null) {
                return Result.success(reviewId);
            } else {
                return Result.error("提交评价失败");
            }
        } catch (Exception e) {
            log.error("提交订单评价失败", e);
            return Result.error("提交评价失败：" + e.getMessage());
        }
    }

    /**
     * 提交订单评价（新版本，支持更详细的评价）
     */
    @PostMapping("/{orderId}/review")
    @Operation(summary = "提交订单评价（新版）")
    public Result<String> submitOrderDetailedReview(
            @Parameter(description = "订单ID", required = true) @PathVariable Long orderId,
            @RequestBody OrderReviewDTO reviewDTO,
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
            
            // 设置订单ID
            reviewDTO.setOrderId(orderId);
            
            // 验证订单状态
            Result<Object> orderResult = orderService.getOrderDetail(orderId, userId);
            if (orderResult.getCode() != 200) {
                return Result.error("订单不存在或不属于当前用户");
            }
            
            // 检查订单是否可以评价（必须是已完成状态）
            // 这里需要解析订单详情来判断状态，简化处理先允许评价
            
            // 创建评价记录
            ReviewDTO review = new ReviewDTO();
            review.setOrderId(orderId);
            review.setUserId(userId);
            review.setType("order");
            review.setRating(reviewDTO.getRating());
            review.setContent(reviewDTO.getContent());
            review.setImages(reviewDTO.getImages());
            review.setIsAnonymous(reviewDTO.getIsAnonymous());
            
            // 提交评价
            Long reviewId = reviewService.submitReview(review);
            if (reviewId != null) {
                log.info("用户{}为订单{}提交了评价，评分：{}, 评价ID：{}", userId, orderId, reviewDTO.getRating(), reviewId);
                return Result.success("评价提交成功");
            } else {
                return Result.error("评价提交失败");
            }
            
        } catch (Exception e) {
            log.error("提交订单评价失败", e);
            return Result.error("提交评价失败：" + e.getMessage());
        }
    }

    /**
     * 获取订单评价
     */
    @GetMapping("/{orderId}/review")
    @Operation(summary = "获取订单评价")
    public Result<Object> getOrderReview(
            @Parameter(description = "订单ID", required = true) @PathVariable Long orderId,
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
            
            // 查询订单评价
            // TODO: 实现具体的评价查询逻辑，需要先完善ReviewService
            log.info("查询订单{}的评价", orderId);
            return Result.success(null, "暂无评价");
            
        } catch (Exception e) {
            log.error("获取订单评价失败", e);
            return Result.error("获取评价失败：" + e.getMessage());
        }
    }

    /**
     * 检查订单是否可以评价
     */
    @GetMapping("/{orderId}/can-review")
    @Operation(summary = "检查订单是否可以评价")
    public Result<Boolean> canReviewOrder(
            @Parameter(description = "订单ID", required = true) @PathVariable Long orderId,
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
            
            // 检查订单是否可以评价
            Result<Object> orderResult = orderService.getOrderDetail(orderId, userId);
            if (orderResult.getCode() != 200) {
                return Result.error("订单不存在或不属于当前用户");
            }
            
            // 检查订单状态是否为已完成
            // TODO: 解析订单详情中的状态，目前简化处理
            log.info("检查订单{}是否可以评价", orderId);
            return Result.success(true); // 暂时允许所有订单评价
            
        } catch (Exception e) {
            log.error("检查订单评价状态失败", e);
            return Result.error("检查失败：" + e.getMessage());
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