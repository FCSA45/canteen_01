package com.example.demo03.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 窗口提现申请DTO
 */
@Data
public class WindowWithdrawApplyDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 窗口ID
     */
    @NotNull(message = "窗口ID不能为空")
    private Long windowId;

    /**
     * 提现金额
     */
    @NotNull(message = "提现金额不能为空")
    @DecimalMin(value = "1.00", message = "提现金额最小为1元")
    private BigDecimal amount;

    /**
     * 银行卡ID
     */
    @NotNull(message = "收款账户不能为空")
    private Long bankCardId;
    
    /**
     * 备注
     */
    private String remark;
} 