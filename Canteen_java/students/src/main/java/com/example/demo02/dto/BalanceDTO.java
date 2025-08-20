package com.example.demo02.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 余额DTO
 */
@Data
public class BalanceDTO {
    
    /**
     * 当前余额
     */
    private BigDecimal balance;
    
    /**
     * 可用余额
     */
    private BigDecimal availableBalance;
    
    /**
     * 冻结余额
     */
    private BigDecimal frozenBalance;
    
    /**
     * 总充值金额
     */
    private BigDecimal totalRecharge;
    
    /**
     * 总消费金额
     */
    private BigDecimal totalConsumption;
    
    /**
     * 本月消费
     */
    private BigDecimal monthlyConsumption;
    
    /**
     * 今日消费
     */
    private BigDecimal dailyConsumption;
    
    /**
     * 最后更新时间
     */
    private LocalDateTime lastUpdateTime;
    
    /**
     * 是否设置支付密码
     */
    private Boolean hasPaymentPassword;
} 