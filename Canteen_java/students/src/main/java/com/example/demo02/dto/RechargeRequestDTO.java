package com.example.demo02.dto;

import lombok.Data;
import java.math.BigDecimal;

/**
 * 充值请求DTO
 */
@Data
public class RechargeRequestDTO {
    
    /**
     * 充值金额
     */
    private BigDecimal amount;
    
    /**
     * 支付方式 (alipay-支付宝, wechat-微信, bank-银行卡)
     */
    private String paymentMethod;
    
    /**
     * 回调URL
     */
    private String notifyUrl;
    
    /**
     * 返回URL
     */
    private String returnUrl;
    
    /**
     * 备注
     */
    private String remark;
} 