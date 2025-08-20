package com.example.demo01.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 物品兑换地点关联实体类
 */
@Data
@Accessors(chain = true)
@TableName("exchange_item_locations")
public class ExchangeItemLocation implements Serializable {
    
    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 兑换物品ID
     */
    @TableField("item_id")
    private Long itemId;

    /**
     * 兑换地点ID
     */
    @TableField("location_id")
    private Long locationId;

    /**
     * 是否默认地点
     */
    @TableField("is_default")
    private Boolean isDefault;

    /**
     * 该地点库存限制（可选）
     */
    @TableField("stock_limit")
    private Integer stockLimit;

    /**
     * 创建时间
     */
    @TableField(value = "created_at", fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
} 