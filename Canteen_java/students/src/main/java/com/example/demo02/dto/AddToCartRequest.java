package com.example.demo02.dto;

import lombok.Data;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * 添加到购物车请求DTO
 */
@Data
public class AddToCartRequest {

    /**
     * 餐厅ID
     */
    @NotNull(message = "餐厅ID不能为空")
    private Long restaurantId;

    /**
     * 菜品ID
     */
    @NotNull(message = "菜品ID不能为空")
    private Long dishId;

    /**
     * 窗口ID
     */
    @NotNull(message = "窗口ID不能为空")
    private Long windowId;

    /**
     * 数量
     */
    @NotNull(message = "数量不能为空")
    @Min(value = 1, message = "数量必须大于0")
    private Integer quantity;

    /**
     * 单价
     */
    @NotNull(message = "价格不能为空")
    private BigDecimal price;

    /**
     * 规格信息
     */
    private String specifications;

    /**
     * 备注
     */
    private String remark;
} 