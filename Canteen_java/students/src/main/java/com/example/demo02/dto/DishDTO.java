package com.example.demo02.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 菜品数据传输对象
 */
@Data
public class DishDTO {
    
    /**
     * 菜品ID
     */
    private Long id;
    
    /**
     * 菜品名称
     */
    private String name;
    
    /**
     * 菜品编码
     */
    private String code;
    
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
     * 成本价
     */
    private BigDecimal costPrice;
    
    /**
     * 主图
     */
    private String image;
    
    /**
     * 图片列表
     */
    private List<String> images;
    
    /**
     * 分类ID
     */
    private Long categoryId;
    
    /**
     * 分类名称
     */
    private String categoryName;
    
    /**
     * 主要窗口ID
     */
    private Long mainWindowId;
    
    /**
     * 主要窗口名称
     */
    private String mainWindowName;
    
    /**
     * 餐厅ID
     */
    private Long restaurantId;
    
    /**
     * 食堂ID
     */
    private Long canteenId;
    
    /**
     * 食堂名称
     */
    private String canteenName;
    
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
     * 每日库存
     */
    private Integer dailyStock;
    
    /**
     * 库存预警值
     */
    private Integer warningStock;
    
    /**
     * 状态：available, unavailable, discontinued
     */
    private String status;
    
    /**
     * 标签列表
     */
    private List<String> tags;
    
    /**
     * 规格选项
     */
    private Object specifications;
    
    /**
     * 营养信息
     */
    private Object nutrition;
    
    /**
     * 过敏原信息
     */
    private List<String> allergens;
    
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
     * 排序
     */
    private Integer sort;
    
    /**
     * 创建时间
     */
    private Date createdAt;
    
    /**
     * 更新时间
     */
    private Date updatedAt;
    
    /**
     * 是否收藏（动态字段）
     */
    private Boolean isFavorite;
    
    /**
     * 优惠信息（动态字段）
     */
    private String discountInfo;
    
    /**
     * 是否有库存（动态字段）
     */
    private Boolean inStock;
    
    /**
     * 楼层信息（用于显示菜品所在楼层）
     */
    private Integer floorNumber;
} 