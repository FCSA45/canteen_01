package com.example.demo02.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.demo02.entity.OrderReview;
import com.result.Result;

import java.util.List;
import java.util.Map;

/**
 * 订单评价服务接口
 */
public interface OrderReviewService {
    
    /**
     * 提交订单评价
     */
    Result<String> submitReview(Long userId, Long orderId, OrderReview review);
    
    /**
     * 获取订单评价详情
     */
    Result<OrderReview> getOrderReview(Long orderId);
    
    /**
     * 分页查询用户的评价记录
     */
    Result<IPage<OrderReview>> getUserReviews(Long userId, Integer page, Integer size);
    
    /**
     * 分页查询餐厅/窗口的评价
     */
    Result<IPage<OrderReview>> getRestaurantReviews(Long restaurantId, Long windowId, Integer rating, Integer page, Integer size);
    
    /**
     * 获取餐厅/窗口的评价统计
     */
    Result<Map<String, Object>> getReviewStatistics(Long restaurantId, Long windowId);
    
    /**
     * 获取推荐评价列表
     */
    Result<List<OrderReview>> getRecommendedReviews(Long restaurantId, Integer limit);
    
    /**
     * 点赞评价
     */
    Result<String> likeReview(Long userId, Long reviewId);
    
    /**
     * 商家回复评价
     */
    Result<String> merchantReply(Long reviewId, String replyContent, Long merchantId);
    
    /**
     * 隐藏/显示评价
     */
    Result<String> updateReviewStatus(Long reviewId, String status, Long operatorId);
} 