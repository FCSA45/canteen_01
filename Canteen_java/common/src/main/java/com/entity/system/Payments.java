package com.entity.system;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 支付记录表
 * @TableName payments
 */
@TableName(value ="payments")
@Data
public class Payments {
    /**
     * 
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 支付单号
     */
    private String paymentNo;

    /**
     * 订单ID
     */
    private Long orderId;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 用户类型：campus, admin, window_staff
     */
    private String userType;

    /**
     * 支付方式 alipay|wechat|balance|bank_card|mixed
     */
    private String method;

    /**
     * 支付金额
     */
    private BigDecimal amount;

    /**
     * 支付详情(混合支付时包含各方式金额)
     */
    private Object paymentDetails;

    /**
     * 支付状态：pending, success, failed, refunded
     */
    private String status;

    /**
     * 第三方支付单号
     */
    private String thirdPartyNo;

    /**
     * 回调数据
     */
    private Object callbackData;

    /**
     * 支付完成时间
     */
    private Date paidAt;

    /**
     * 
     */
    private Date createdAt;

    /**
     * 
     */
    private Date updatedAt;
} 