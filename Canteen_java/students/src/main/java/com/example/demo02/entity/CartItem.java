package com.example.demo02.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.entity.canteen.Windows;
import com.entity.dish.Dishes;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 购物车商品表实体类
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("cart_items")
public class CartItem implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 购物车商品ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 购物车ID
     */
    @TableField("cart_id")
    private Long cartId;

    /**
     * 菜品ID
     */
    @TableField("dish_id")
    private Long dishId;

    /**
     * 窗口ID
     */
    @TableField("window_id")
    private Long windowId;

    /**
     * 数量
     */
    @TableField("quantity")
    private Integer quantity;

    /**
     * 单价
     */
    @TableField("price")
    private BigDecimal price;

    /**
     * 总价
     */
    @TableField("total_price")
    private BigDecimal totalPrice;

    /**
     * 规格信息
     */
    @TableField("specifications")
    private String specifications;

    /**
     * 备注
     */
    @TableField("remark")
    private String remark;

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
     * 菜品信息（非数据库字段）
     */
    @TableField(exist = false)
    private Dishes dish;

    /**
     * 窗口信息（非数据库字段）
     */
    @TableField(exist = false)
    private Windows window;
} 