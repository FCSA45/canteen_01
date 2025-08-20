package com.example.demo01.dto;

import lombok.Data;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * 菜品数据传输对象
 */
@Data
public class DishDTO {
    
    private Long id;

    @NotBlank(message = "菜品名称不能为空")
    private String name;
    
    private String code;
    
    private String description;
    
    @NotNull(message = "菜品价格不能为空")
    @Min(value = 0, message = "菜品价格不能为负数")
    private BigDecimal price;
    
    private BigDecimal originalPrice;
    
    private BigDecimal costPrice;
    
    private String image;
    
    @NotNull(message = "分类ID不能为空")
    private Long categoryId;
    
    @NotNull(message = "窗口ID不能为空")
    private Long windowId;
    
    @NotNull(message = "餐厅ID不能为空")
    private Long restaurantId;
    
    private String unit;
    
    private BigDecimal rating;
    
    private Integer ratingCount;
    
    private Integer salesCount;
    
    private Integer stock;
    
    private Integer dailyStock;
    
    private Integer warningStock;
    
    private String status; // 修正为String类型: available, unavailable, discontinued
    
    private Integer isRecommended;
    
    private Integer isNew;
    
    private Integer isHot;
    
    private Integer isSpicy;
    
    private Integer spicyLevel;
    
    private Integer sort;
    
    private String category; // 分类名称
    
    private String restaurantName; // 餐厅名称
    
    private String windowName; // 窗口名称
    
    private String imageUrl; // 图片URL
} 