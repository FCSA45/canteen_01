package com.example.demo02.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 余额变动历史DTO
 */
@Data
public class BalanceHistoryDTO {
    
    /**
     * 记录ID
     */
    private Long id;
    
    /**
     * 用户ID
     */
    private Long userId;
    
    /**
     * 变动类型 (RECHARGE-充值, CONSUMPTION-消费, REFUND-退款, BONUS-奖励)
     */
    private String type;
    
    /**
     * 变动金额
     */
    private BigDecimal amount;
    
    /**
     * 变动前余额
     */
    private BigDecimal balanceBefore;
    
    /**
     * 变动后余额
     */
    private BigDecimal balanceAfter;
    
    /**
     * 描述
     */
    private String description;
    
    /**
     * 标题
     */
    private String title;
    
    /**
     * 相关订单ID
     */
    private Long orderId;
    
    /**
     * 相关充值ID
     */
    private Long rechargeId;
    
    /**
     * 餐厅名称
     */
    private String canteenName;
    
    /**
     * 窗口名称
     */
    private String windowName;
    
    /**
     * 状态 (SUCCESS-成功, PENDING-处理中, FAILED-失败)
     */
    private String status;
    
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
    
    /**
     * 交易时间
     */
    private LocalDateTime transactionTime;
} 