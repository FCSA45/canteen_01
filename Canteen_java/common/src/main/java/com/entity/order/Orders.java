package com.entity.order;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Date;

/**
 * 订单表
 * @TableName orders
 */
@TableName(value ="orders")
@Data
public class Orders {
    /**
     * 主键ID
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
     * 订单类型 1-堂食 2-外卖 3-预约
     */
    private Integer type;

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
     * 处理管理员ID
     */
    @TableField("admin_handler_id")
    private Long adminHandlerId;

    /**
     * 管理员备注
     */
    @TableField("admin_note")
    private String adminNote;

    /**
     * 订单优先级：urgent, high, normal, low
     */
    @TableField("priority")
    private String priority;

    /**
     * 退款金额
     */
    @TableField("refund_amount")
    private BigDecimal refundAmount;

    /**
     * 退款原因
     */
    @TableField("refund_reason")
    private String refundReason;

    /**
     * 退款时间
     */
    @TableField("refund_time")
    private Date refundTime;

    /**
     * 管理员处理时间
     */
    @TableField("admin_processed_at")
    private Date adminProcessedAt;

    /**
     * 支付时间
     */
    private Date paidAt;

    /**
     * 完成时间
     */
    private Date completedAt;

    /**
     * 取消时间
     */
    private Date cancelledAt;

    /**
     * 软删除时间
     */
    private Date deletedAt;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 更新时间
     */
    private Date updatedAt;
} 