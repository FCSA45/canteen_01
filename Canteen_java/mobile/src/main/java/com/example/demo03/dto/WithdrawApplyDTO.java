package com.example.demo03.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 提现申请DTO
 */
@Data
public class WithdrawApplyDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 提现金额
     */
    @NotNull(message = "提现金额不能为空")
    @DecimalMin(value = "1.00", message = "提现金额最小为1元")
    private BigDecimal amount;

    /**
     * 银行卡ID
     */
    @NotNull(message = "银行卡不能为空")
    private Long bankCardId;
    
    /**
     * 支付密码（MD5加密）
     */
    @NotBlank(message = "支付密码不能为空")
    private String paymentPassword;
    
    /**
     * 备注
     */
    private String remark;
} 