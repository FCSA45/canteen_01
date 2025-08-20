package com.example.demo03.dto;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 窗口余额统计DTO
 */
@Data
public class WindowBalanceStats implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * 窗口ID
     */
    private Long windowId;
    
    /**
     * 当前余额
     */
    private BigDecimal balance;
    
    /**
     * 冻结余额
     */
    private BigDecimal frozenBalance;
    
    /**
     * 可用余额
     */
    private BigDecimal availableBalance;
    
    /**
     * 今日收入
     */
    private BigDecimal todayIncome;
    
    /**
     * 本月收入
     */
    private BigDecimal monthIncome;
    
    /**
     * 累计收入
     */
    private BigDecimal totalIncome;
    
    /**
     * 累计提现
     */
    private BigDecimal totalWithdraw;
    
    /**
     * 待处理提现金额
     */
    private BigDecimal pendingWithdraw;
} 