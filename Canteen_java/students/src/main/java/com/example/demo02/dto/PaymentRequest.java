package com.example.demo02.dto;

import lombok.Data;
import java.math.BigDecimal;

/**
 * 支付请求DTO
 */
@Data
public class PaymentRequest {
    
    /**
     * 订单ID
     */
    private Long orderId;
    
    /**
     * 支付方式 alipay|wechat|balance|bank_card
     */
    private String paymentMethod;
    
    /**
     * 支付金额
     */
    private BigDecimal amount;
    
    /**
     * 支付密码（余额支付时需要）
     */
    private String paymentPassword;
    
    /**
     * 银行卡ID（银行卡支付时需要）
     */
    private Long bankCardId;
    
    /**
     * 支付备注
     */
    private String remark;
    
    /**
     * 前端回调地址
     */
    private String returnUrl;
} 