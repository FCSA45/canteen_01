package com.example.demo03.dto;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 提现详情DTO
 */
@Data
public class WithdrawDetailDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 提现记录ID
     */
    private Long id;

    /**
     * 提现单号
     */
    private String withdrawNo;

    /**
     * 提现金额
     */
    private BigDecimal amount;

    /**
     * 手续费
     */
    private BigDecimal fee;

    /**
     * 实际到账金额
     */
    private BigDecimal actualAmount;

    /**
     * 银行名称
     */
    private String bankName;

    /**
     * 银行卡号(脱敏)
     */
    private String cardNumberMask;

    /**
     * 持卡人姓名
     */
    private String cardHolder;

    /**
     * 状态
     */
    private String status;

    /**
     * 状态描述
     */
    private String statusDesc;

    /**
     * 备注
     */
    private String remark;

    /**
     * 申请时间
     */
    private LocalDateTime createdAt;

    /**
     * 处理时间
     */
    private LocalDateTime processedAt;

    /**
     * 完成时间
     */
    private LocalDateTime completedAt;
} 