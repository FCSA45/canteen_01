package com.example.demo02.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 支付响应DTO
 */
@Data
public class PaymentResponse {
    
    /**
     * 支付单号
     */
    private String paymentNo;
    
    /**
     * 订单ID
     */
    private Long orderId;
    
    /**
     * 支付状态：pending, success, failed
     */
    private String status;
    
    /**
     * 支付金额
     */
    private BigDecimal amount;
    
    /**
     * 支付方式
     */
    private String paymentMethod;
    
    /**
     * 第三方支付链接或二维码（支付宝、微信）
     */
    private String paymentUrl;
    
    /**
     * 第三方支付单号
     */
    private String thirdPartyNo;
    
    /**
     * 支付时间
     */
    private Date paidAt;
    
    /**
     * 错误信息
     */
    private String errorMessage;
    
    /**
     * 是否需要进一步操作
     */
    private Boolean needAction;
    
    /**
     * 支付跳转信息（移动端）
     */
    private PaymentJumpInfo jumpInfo;
    
    @Data
    public static class PaymentJumpInfo {
        /**
         * 跳转类型：url, app, qrcode
         */
        private String type;
        
        /**
         * 跳转地址
         */
        private String url;
        
        /**
         * APP调用参数
         */
        private String appParams;
        
        /**
         * 二维码内容
         */
        private String qrCode;
    }
} 