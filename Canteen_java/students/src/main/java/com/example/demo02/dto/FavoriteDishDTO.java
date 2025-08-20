package com.example.demo02.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 收藏菜品DTO
 */
@Data
public class FavoriteDishDTO {
    
    /**
     * 菜品ID
     */
    private Long id;
    
    /**
     * 菜品名称
     */
    private String name;
    
    /**
     * 菜品描述
     */
    private String description;
    
    /**
     * 菜品价格
     */
    private BigDecimal price;
    
    /**
     * 菜品图片
     */
    private String image;
    
    /**
     * 菜品图片URL
     */
    private String imageUrl;
    
    /**
     * 餐厅ID
     */
    private Long canteenId;
    
    /**
     * 餐厅名称
     */
    private String canteenName;
    
    /**
     * 窗口ID
     */
    private Long windowId;
    
    /**
     * 窗口名称
     */
    private String windowName;
    
    /**
     * 评分
     */
    private BigDecimal rating;
    
    /**
     * 评价数量
     */
    private Integer reviewCount;
    
    /**
     * 销量
     */
    private Integer salesCount;
    
    /**
     * 预计等待时间（分钟）
     */
    private Integer waitTime;
    
    /**
     * 标签
     */
    private List<String> tags;
    
    /**
     * 是否有库存
     */
    private Boolean inStock;
    
    /**
     * 是否推荐
     */
    private Boolean isRecommended;
    
    /**
     * 是否特价
     */
    private Boolean isDiscount;
    
    /**
     * 原价（特价时使用）
     */
    private BigDecimal originalPrice;
    
    /**
     * 收藏时间
     */
    private LocalDateTime collectedAt;
    
    /**
     * 菜品状态
     */
    private String status;
} 