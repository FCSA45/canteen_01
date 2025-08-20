package com.example.demo02.Vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 购物车视图对象
 */
@Data
public class CartVO {

    /**
     * 购物车ID
     */
    private Long id;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 餐厅ID
     */
    private Long restaurantId;

    /**
     * 餐厅名称
     */
    private String restaurantName;

    /**
     * 购物车商品列表
     */
    private List<CartItemVO> items;

    /**
     * 购物车总金额
     */
    private BigDecimal totalAmount;

    /**
     * 购物车商品总数量
     */
    private Integer totalQuantity;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;
} 