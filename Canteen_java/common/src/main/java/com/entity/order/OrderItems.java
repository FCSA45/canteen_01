package com.entity.order;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 订单详情表
 * @TableName order_items
 */
@TableName(value ="order_items")
@Data
public class OrderItems {
    /**
     * 
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 订单ID
     */
    private Long orderId;

    /**
     * 菜品ID
     */
    private Long dishId;

    /**
     * 菜品名称
     */
    private String dishName;

    /**
     * 菜品图片
     */
    private String dishImage;

    /**
     * 窗口ID
     */
    private Long windowId;

    /**
     * 窗口名称
     */
    private String windowName;

    /**
     * 数量
     */
    private Integer quantity;

    /**
     * 单价
     */
    private BigDecimal price;

    /**
     * 规格信息
     */
    private Object specifications;

    /**
     * 小计金额
     */
    private BigDecimal totalAmount;

    /**
     * 
     */
    private Date createdAt;
} 