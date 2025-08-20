package com.example.demo02.Vo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 菜品列表视图对象
 * 用于前端菜品列表展示
 */
@Data
public class DishListVO {
    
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
     * 现价
     */
    private BigDecimal price;
    
    /**
     * 原价
     */
    private BigDecimal originalPrice;
    
    /**
     * 主图
     */
    private String image;
    
    /**
     * 分类名称
     */
    private String categoryName;
    
    /**
     * 分类ID（用于前端分组展示）
     */
    private Long categoryId;
    
    /**
     * 主要窗口ID
     */
    private Long windowId;
    
    /**
     * 主要窗口名称
     */
    private String mainWindowName;
    
    /**
     * 餐厅ID
     */
    private Long restaurantId;
    
    /**
     * 餐厅名称
     */
    private String restaurantName;
    
    /**
     * 单位
     */
    private String unit;
    
    /**
     * 评分
     */
    private BigDecimal rating;
    
    /**
     * 评分人数
     */
    private Integer ratingCount;
    
    /**
     * 销量
     */
    private Integer salesCount;
    
    /**
     * 库存
     */
    private Integer stock;
    
    /**
     * 状态：available, unavailable, discontinued
     */
    private String status;
    
    /**
     * 标签列表
     */
    private List<String> tags;
    
    /**
     * 卡路里
     */
    private Integer calories;
    
    /**
     * 制作时间(分钟)
     */
    private Integer cookingTime;
    
    /**
     * 准备时间(分钟)
     */
    private Integer preparationTime;
    
    /**
     * 是否推荐
     */
    private Boolean isRecommended;
    
    /**
     * 是否新品
     */
    private Boolean isNew;
    
    /**
     * 是否热销
     */
    private Boolean isHot;
    
    /**
     * 是否辣
     */
    private Boolean isSpicy;
    
    /**
     * 辣度等级 0-不辣 1-微辣 2-中辣 3-重辣
     */
    private Integer spicyLevel;
    
    /**
     * 是否收藏
     */
    private Boolean isFavorite;
    
    /**
     * 优惠信息
     */
    private String discountInfo;
    
    /**
     * 是否有库存
     */
    private Boolean inStock;
    
    /**
     * 楼层信息（用于显示菜品所在楼层）
     */
    private Integer floorNumber;
    
    /**
     * 菜品徽章（如：热销、新品、推荐等）
     */
    private List<String> badges;
    
    /**
     * 特惠价格信息
     */
    private DiscountInfoVO discountDetail;
    
    /**
     * 优惠信息详情内部类
     */
    @Data
    public static class DiscountInfoVO {
        private String type; // 优惠类型：percent, fixed, special
        private BigDecimal discountValue; // 优惠值
        private String description; // 优惠描述
        private String validUntil; // 有效期
    }
} 