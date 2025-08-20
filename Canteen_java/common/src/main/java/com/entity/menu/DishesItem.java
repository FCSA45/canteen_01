package com.entity.menu;

import lombok.Data;

import java.math.BigDecimal;
import java.io.Serializable;

/**
 * 菜单中的菜品项
 * 用于JSON转换
 */
@Data
public class DishesItem implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * 菜品ID
     */
    private Long id;
    
    /**
     * 菜品名称
     */
    private String name;
    
    /**
     * 菜品图片
     */
    private String imageUrl;
    
    /**
     * 菜品价格
     */
    private BigDecimal price;
    
    /**
     * 菜品原价
     */
    private BigDecimal originalPrice;
    
    /**
     * 菜品库存
     */
    private Integer stock;
    
    /**
     * 菜品分类
     */
    private String category;
    
    /**
     * 菜品状态：available, sold_out, disabled
     */
    private String status;
} 