package com.example.demo01.dto;

import java.math.BigDecimal;

/**
 * 订单退款DTO
 * 用于处理订单退款的参数封装
 */
public class OrderRefundDTO {

    /**
     * 退款金额
     */
    private BigDecimal amount;

    /**
     * 退款原因
     */
    private String reason;

    /**
     * 详细说明
     */
    private String description;

    /**
     * 退款类型
     */
    private String refundType;

    // Getter and Setter methods

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getRefundType() {
        return refundType;
    }

    public void setRefundType(String refundType) {
        this.refundType = refundType;
    }

    @Override
    public String toString() {
        return "OrderRefundDTO{" +
                "amount=" + amount +
                ", reason='" + reason + '\'' +
                ", description='" + description + '\'' +
                ", refundType='" + refundType + '\'' +
                '}';
    }
} 