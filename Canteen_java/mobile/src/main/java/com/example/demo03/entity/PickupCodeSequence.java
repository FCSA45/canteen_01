package com.example.demo03.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 取餐码序号管理实体类
 * 用于确保取餐码的唯一性
 */
@Data
@TableName("pickup_code_sequence")
public class PickupCodeSequence {
    
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    
    /**
     * 餐厅ID
     */
    @TableField("restaurant_id")
    @JsonProperty("restaurantId")
    private Long restaurantId;
    
    /**
     * 楼层号
     */
    @TableField("floor_number")
    @JsonProperty("floorNumber")
    private Integer floorNumber;
    
    /**
     * 窗口ID
     */
    @TableField("window_id")
    @JsonProperty("windowId")
    private Long windowId;
    
    /**
     * 时间段(格式:HH:mm，如10:30)
     */
    @TableField("time_slot")
    @JsonProperty("timeSlot")
    private String timeSlot;
    
    /**
     * 日期(YYYY-MM-DD)
     */
    @TableField("date_key")
    @JsonProperty("dateKey")
    private LocalDate dateKey;
    
    /**
     * 当前序号(1-9循环)
     */
    @TableField("sequence_number")
    @JsonProperty("sequenceNumber")
    private Integer sequenceNumber;
    
    /**
     * 最后一个订单ID
     */
    @TableField("last_order_id")
    @JsonProperty("lastOrderId")
    private Long lastOrderId;
    
    /**
     * 创建时间
     */
    @TableField(value = "created_at", fill = FieldFill.INSERT)
    @JsonProperty("createdAt")
    private LocalDateTime createdAt;
    
    /**
     * 更新时间
     */
    @TableField(value = "updated_at", fill = FieldFill.INSERT_UPDATE)
    @JsonProperty("updatedAt")
    private LocalDateTime updatedAt;
} 