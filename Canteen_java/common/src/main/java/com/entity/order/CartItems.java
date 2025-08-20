package com.entity.order;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 购物车表
 * &#064;TableName  cart_items
 */
@TableName(value ="cart_items")
@Data
public class CartItems {
    /**
     * 
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 用户类型：campus, admin, window_staff
     */
    private String userType;

    /**
     * 菜品ID
     */
    private Long dishId;

    /**
     * 窗口ID
     */
    private Long windowId;

    /**
     * 数量
     */
    private Integer quantity;

    /**
     * 选择的规格
     */
    private Object specifications;

    /**
     * 加入时的价格
     */
    private BigDecimal price;

    /**
     * 
     */
    private Date createdAt;

    /**
     * 
     */
    private Date updatedAt;
} 