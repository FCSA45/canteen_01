package com.example.demo02.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 订单表
 */
@TableName(value = "orders")
@Data
public class Order {
    /**
     * 订单ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 订单号
     */
    private String orderNo;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 用户类型：campus, admin, window_staff
     */
    private String userType;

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
     * 就餐方式（dine_in: 堂食, takeout: 外带）
     */
    @TableField(value = "meal_type")
    private String mealType;

    /**
     * 订单状态：pending_payment, paid, preparing, ready, completed, cancelled, refunded
     */
    private String status;

    /**
     * 支付状态：unpaid, paid, refunding, refunded
     */
    private String paymentStatus;

    /**
     * 订单总金额
     */
    private BigDecimal totalAmount;

    /**
     * 菜品金额
     */
    private BigDecimal dishAmount;

    /**
     * 配送费
     */
    private BigDecimal deliveryFee;

    /**
     * 优惠金额
     */
    private BigDecimal discountAmount;

    /**
     * 实际支付金额
     */
    private BigDecimal actualAmount;

    /**
     * 使用的优惠券ID
     */
    private Long couponId;

    /**
     * 配送地址
     */
    private Object deliveryAddress;

    /**
     * 预约取餐时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date pickupTime;

    /**
     * 备注
     */
    private String remark;

    /**
     * 排队号
     */
    private String queueNumber;

    /**
     * 取餐码（6位数字）
     */
    private String pickupCode;

    /**
     * 预计制作时间(分钟)
     */
    private Integer estimatedTime;

    /**
     * 订单评分
     */
    private BigDecimal rating;

    /**
     * 订单评价
     */
    private String reviewContent;

    /**
     * 取消原因
     */
    private String cancelReason;

    /**
     * 支付时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date paidAt;

    /**
     * 制作完成时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date readyAt;

    /**
     * 完成时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date completedAt;

    /**
     * 取消时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date cancelledAt;

    /**
     * 软删除时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date deletedAt;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;

    /**
     * 更新时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updatedAt;
} 