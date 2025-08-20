package com.example.demo02.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 支付信息传输对象
 */
@Data
public class PaymentInfoDTO {
    
    /**
     * 支付记录ID
     */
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
     * 支付金额
     */
    private BigDecimal amount;
    
    /**
     * 支付方式
     */
    private String method;
    
    /**
     * 支付状态
     */
    private String status;
    
    /**
     * 第三方支付单号
     */
    private String thirdPartyNo;
    
    /**
     * 第三方交易号
     */
    private String transactionId;
    
    /**
     * 创建时间
     */
    private Date createdAt;
    
    /**
     * 支付时间
     */
    private Date paidAt;
    
    /**
     * 更新时间
     */
    private Date updatedAt;
} 