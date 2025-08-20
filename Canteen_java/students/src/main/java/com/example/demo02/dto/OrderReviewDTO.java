package com.example.demo02.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 订单评价DTO
 */
@Data
public class OrderReviewDTO {
    
    /**
     * 订单ID
     */
    private Long orderId;
    
    /**
     * 总体评分（1-5分）
     */
    private BigDecimal rating;
    
    /**
     * 评价内容
     */
    private String content;
    
    /**
     * 评价图片列表
     */
    private List<String> images;
    
    /**
     * 菜品评价列表
     */
    private List<DishReview> dishReviews;
    
    /**
     * 服务评分（1-5分）
     */
    private BigDecimal serviceRating;
    
    /**
     * 环境评分（1-5分）
     */
    private BigDecimal environmentRating;
    
    /**
     * 配送评分（1-5分，仅外卖订单）
     */
    private BigDecimal deliveryRating;
    
    /**
     * 是否匿名评价
     */
    private Boolean isAnonymous;
    
    /**
     * 菜品评价子类
     */
    @Data
    public static class DishReview {
        /**
         * 菜品ID
         */
        private Long dishId;
        
        /**
         * 菜品评分（1-5分）
         */
        private BigDecimal rating;
        
        /**
         * 菜品评价内容
         */
        private String content;
        
        /**
         * 口味评分
         */
        private BigDecimal tasteRating;
        
        /**
         * 分量评分
         */
        private BigDecimal portionRating;
        
        /**
         * 外观评分
         */
        private BigDecimal appearanceRating;
    }
} 