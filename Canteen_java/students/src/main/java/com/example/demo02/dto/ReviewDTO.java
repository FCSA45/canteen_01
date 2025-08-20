package com.example.demo02.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 评价数据传输对象
 */
@Data
public class ReviewDTO {
    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 用户类型：campus, window_staff, admin
     */
    private String userType;

    /**
     * 订单ID
     */
    private Long orderId;

    /**
     * 菜品ID
     */
    private Long dishId;

    /**
     * 餐厅ID
     */
    private Long restaurantId;

    /**
     * 窗口ID
     */
    private Long windowId;

    /**
     * 评价类型：dish, canteen, window, order
     */
    private String type;

    /**
     * 总评分
     */
    private BigDecimal rating;

    /**
     * 口味评分
     */
    private BigDecimal tasteRating;

    /**
     * 服务评分
     */
    private BigDecimal serviceRating;

    /**
     * 速度评分
     */
    private BigDecimal speedRating;

    /**
     * 环境评分
     */
    private BigDecimal environmentRating;

    /**
     * 评价内容
     */
    private String content;

    /**
     * 评价图片
     */
    private List<String> images;

    /**
     * 评价标签
     */
    private List<String> tags;

    /**
     * 是否匿名
     */
    private Boolean isAnonymous;
} 