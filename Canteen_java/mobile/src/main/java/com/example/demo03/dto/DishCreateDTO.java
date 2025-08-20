package com.example.demo03.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 菜品创建数据传输对象
 */
@Data
public class DishCreateDTO {
    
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
    
    private String images;
    
    @NotNull(message = "分类ID不能为空")
    private Long categoryId;
    
    @NotNull(message = "窗口ID不能为空")
    private Long mainWindowId;
    
    @NotNull(message = "餐厅ID不能为空")
    private Long restaurantId;
    
    private String unit;
    
    private Integer stock;
    
    private Integer dailyStock;
    
    private Integer warningStock;
    
    private String status; // available, unavailable, discontinued
    
    private String tags;
    
    private String specifications;
    
    private String nutrition;
    
    private String allergens;
    
    private Integer calories;
    
    private Integer cookingTime;
    
    private Integer preparationTime;
    
    private Boolean isRecommended;
    
    private Boolean isNew;
    
    private Boolean isHot;
    
    private Boolean isSpicy;
    
    private Integer spicyLevel;
    
    private Integer sort;
} 