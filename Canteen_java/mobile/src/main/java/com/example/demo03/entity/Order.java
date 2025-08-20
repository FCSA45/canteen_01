package com.example.demo03.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 订单实体类
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("orders")
public class Order {
    
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    
    /**
     * 订单号
     */
    @TableField("order_no")
    @JsonProperty("orderNo")
    private String orderNo;
    
    /**
     * 用户ID
     */
    @TableField("user_id")
    @JsonProperty("userId")
    private Long userId;
    
    /**
     * 用户类型（student/campus）
     */
    @TableField("user_type")
    @JsonProperty("userType")
    private String userType;
    
    /**
     * 窗口ID
     */
    @TableField("window_id")
    @JsonProperty("windowId")
    private Long windowId;
    
    /**
     * 餐厅ID
     */
    @TableField("restaurant_id")
    @JsonProperty("restaurantId")
    private Long restaurantId;
    
    /**
     * 订单状态
     */
    @TableField("status")
    private String status;
    
    /**
     * 支付状态
     */
    @TableField("payment_status")
    @JsonProperty("paymentStatus")
    private String paymentStatus;
    
    /**
     * 订单总金额
     */
    @TableField("total_amount")
    @JsonProperty("totalAmount")
    private BigDecimal totalAmount;
    
    /**
     * 实际支付金额
     */
    @TableField("actual_amount")
    @JsonProperty("actualAmount")
    private BigDecimal actualAmount;
    
    /**
     * 优惠金额
     */
    @TableField("discount_amount")
    @JsonProperty("discountAmount")
    private BigDecimal discountAmount;
    
    /**
     * 就餐方式（dine_in: 堂食, takeout: 外带）
     */
    @TableField("meal_type")
    @JsonProperty("mealType")
    private String mealType;
    
    /**
     * 取餐时间（具体的取餐日期和时间段，如"今天 11:30-12:00"）
     */
    @TableField("meal_time")
    @JsonProperty("mealTime")
    private String mealTime;
    
    /**
     * 预约取餐时间
     */
    @TableField("pickup_time")
    @JsonProperty("pickupTime")
    private LocalDateTime pickupTime;
    
    /**
     * 排队号码
     */
    @TableField("queue_number")
    @JsonProperty("queueNumber")
    private String queueNumber;
    
    /**
     * 取餐码（6位数字）
     */
    @TableField("pickup_code")
    @JsonProperty("pickupCode")
    private String pickupCode;
    
    /**
     * 预估准备时间（分钟）
     */
    @TableField("estimated_time")
    @JsonProperty("estimatedTime")
    private Integer estimatedTime;
    
    /**
     * 订单备注
     */
    @TableField("remark")
    private String remark;
    
    /**
     * 支付方式
     */
    @TableField("payment_method")
    @JsonProperty("paymentMethod")
    private String paymentMethod;
    
    /**
     * 支付交易号
     */
    @TableField("transaction_id")
    @JsonProperty("transactionId")
    private String transactionId;
    
    /**
     * 创建时间
     */
    @TableField(value = "created_at", fill = FieldFill.INSERT)
    @JsonProperty("createTime")
    private LocalDateTime createdAt;
    
    /**
     * 更新时间
     */
    @TableField(value = "updated_at", fill = FieldFill.INSERT_UPDATE)
    @JsonProperty("updateTime")
    private LocalDateTime updatedAt;
    
    /**
     * 支付时间
     */
    @TableField("paid_at")
    @JsonProperty("paidAt")
    private LocalDateTime paidAt;
    
    /**
     * 制作完成时间
     */
    @TableField("ready_at")
    @JsonProperty("readyAt")
    private LocalDateTime readyAt;
    
    /**
     * 完成时间
     */
    @TableField("completed_at")
    @JsonProperty("completedAt")
    private LocalDateTime completedAt;
    
    /**
     * 取消时间
     */
    @TableField("cancelled_at")
    @JsonProperty("cancelledAt")
    private LocalDateTime cancelledAt;
    
    /**
     * 软删除时间
     */
    @TableField("deleted_at")
    @TableLogic(value = "NULL", delval = "NOW()")
    private LocalDateTime deletedAt;
    
    // 临时字段，用于前端显示，不对应数据库字段
    @TableField(exist = false)
    @JsonProperty("customerName")
    private String customerName;
    
    @TableField(exist = false)
    @JsonProperty("items")
    private List<OrderItem> items;
} 