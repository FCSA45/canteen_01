package com.example.demo02.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 购物车主表实体类
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("carts")
public class Cart implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 购物车ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 用户ID
     */
    @TableField("user_id")
    private Long userId;

    /**
     * 用户类型：campus, window_staff, admin
     */
    @TableField("user_type")
    private String userType;

    /**
     * 餐厅ID
     */
    @TableField("restaurant_id")
    private Long restaurantId;

    /**
     * 创建时间
     */
    @TableField(value = "created_at", fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    @TableField(value = "updated_at", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;

    /**
     * 购物车商品列表（非数据库字段）
     */
    @TableField(exist = false)
    private List<CartItem> items;

    /**
     * 购物车总金额（非数据库字段）
     */
    @TableField(exist = false)
    private Double totalAmount;

    /**
     * 购物车商品总数量（非数据库字段）
     */
    @TableField(exist = false)
    private Integer totalQuantity;
} 