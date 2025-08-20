package com.example.demo03.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单项实体类
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("order_items")
public class OrderItem {
    
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    
    /**
     * 订单ID
     */
    @TableField("order_id")
    @JsonProperty("orderId")
    private Long orderId;
    
    /**
     * 菜品ID
     */
    @TableField("dish_id")
    @JsonProperty("dishId")
    private Long dishId;
    
    /**
     * 菜品名称
     */
    @TableField("dish_name")
    @JsonProperty("name")  // 前端期望name字段
    private String dishName;
    
    /**
     * 菜品图片
     */
    @TableField("dish_image")
    @JsonProperty("dishImage")
    private String dishImage;
    
    /**
     * 窗口ID
     */
    @TableField("window_id")
    @JsonProperty("windowId")
    private Long windowId;
    
    /**
     * 窗口名称
     */
    @TableField("window_name")
    @JsonProperty("windowName")
    private String windowName;
    
    /**
     * 单价
     */
    @TableField("price")
    private BigDecimal price;
    
    /**
     * 数量
     */
    @TableField("quantity")
    private Integer quantity;
    
    /**
     * 小计金额
     */
    @TableField("total_amount")
    @JsonProperty("totalAmount")
    private BigDecimal totalAmount;
    
    /**
     * 规格要求
     */
    @TableField("specifications")
    private String specifications;
    
    /**
     * 创建时间
     */
    @TableField(value = "created_at", fill = FieldFill.INSERT)
    @JsonProperty("createTime")
    private LocalDateTime createdAt;
} 