package com.example.demo02.dto;

import lombok.Data;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 订单提交请求DTO
 */
@Data
public class OrderSubmitRequest {
    
    /**
     * 餐厅ID
     */
    private Long restaurantId;
    
    /**
     * 主要窗口ID
     */
    private Long windowId;
    
    /**
     * 订单类型 1-堂食 2-外带 3-预约
     */
    private Integer type;
    
    /**
     * 就餐方式（前端字段名）dine_in-堂食 take_out-外带
     */
    private String diningType;
    
    /**
     * 就餐方式（数据库字段名）dine_in-堂食 takeout-外带
     */
    private String mealType;
    
    /**
     * 预计取餐时间（完整的日期时间）
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime pickupTime;
    
    /**
     * 取餐日期（YYYY-MM-DD格式）
     */
    private String pickupDate;
    
    /**
     * 取餐时间段（HH:mm-HH:mm格式）
     */
    private String pickupTimeSlot;
    
    /**
     * 日期标签（如：6月15日(周日)）
     */
    private String dateLabel;
    
    /**
     * 时间标签（如：10:40-11:00）
     */
    private String timeLabel;
    
    /**
     * 支付方式 alipay|wechat|balance|bank_card
     */
    private String paymentMethod;
    
    /**
     * 订单商品列表
     */
    private List<OrderItemRequest> items;
    
    /**
     * 优惠券ID
     */
    private Long couponId;
    
    /**
     * 备注
     */
    private String remark;
    
    /**
     * 订单总金额
     */
    private BigDecimal totalAmount;
    
    /**
     * 菜品金额
     */
    private BigDecimal dishAmount;
    
    /**
     * 优惠金额
     */
    private BigDecimal discountAmount;
    
    /**
     * 实际支付金额
     */
    private BigDecimal actualAmount;
    
    /**
     * 订单商品项
     */
    @Data
    public static class OrderItemRequest {
        /**
         * 菜品ID
         */
        private Long dishId;
        
        /**
         * 菜品名称
         */
        private String dishName;
        
        /**
         * 菜品图片
         */
        private String dishImage;
        
        /**
         * 窗口ID
         */
        private Long windowId;
        
        /**
         * 窗口名称
         */
        private String windowName;
        
        /**
         * 数量
         */
        private Integer quantity;
        
        /**
         * 单价
         */
        private BigDecimal price;
        
        /**
         * 规格信息
         */
        private Object specifications;
        
        /**
         * 小计金额
         */
        private BigDecimal totalAmount;
    }
} 