package com.example.demo01.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 菜单菜品关联表实体类
 */
@Data
@Accessors(chain = true)
@TableName("menu_dishes")
public class MenuDishes implements Serializable {
    
    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 菜单ID
     */
    @TableField("menu_id")
    private Long menuId;

    /**
     * 菜品ID
     */
    @TableField("dish_id")
    private Long dishId;

    /**
     * 菜单中的价格（可覆盖原价格）
     */
    @TableField("menu_price")
    private BigDecimal menuPrice;

    /**
     * 菜品在菜单中的排序
     */
    @TableField("sort_order")
    private Integer sortOrder;

    /**
     * 菜品在此菜单中的状态：available, unavailable, sold_out
     */
    @TableField("dish_status")
    private String dishStatus;

    /**
     * 备注信息
     */
    @TableField("notes")
    private String notes;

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
}
