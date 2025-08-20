package com.example.demo01.dto;

/**
 * 订单状态更新DTO
 * 用于更新订单状态的参数封装
 */
public class OrderStatusUpdateDTO {

    /**
     * 新状态
     */
    private String status;

    /**
     * 操作备注
     */
    private String remark;

    /**
     * 预计完成时间(分钟)
     */
    private Integer estimatedTime;

    // Getter and Setter methods

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public Integer getEstimatedTime() {
        return estimatedTime;
    }

    public void setEstimatedTime(Integer estimatedTime) {
        this.estimatedTime = estimatedTime;
    }

    @Override
    public String toString() {
        return "OrderStatusUpdateDTO{" +
                "status='" + status + '\'' +
                ", remark='" + remark + '\'' +
                ", estimatedTime=" + estimatedTime +
                '}';
    }
} 