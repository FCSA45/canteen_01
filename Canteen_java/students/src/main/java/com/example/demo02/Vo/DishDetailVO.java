package com.example.demo02.Vo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 菜品详情视图对象
 * 用于前端菜品详情展示
 */
@Data
public class DishDetailVO {
    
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
     * 主图
     */
    private String image;
    
    /**
     * 图片列表
     */
    private List<String> images;
    
    /**
     * 分类信息
     */
    private CategoryInfoVO category;
    
    /**
     * 窗口信息
     */
    private WindowInfoVO window;
    
    /**
     * 餐厅信息
     */
    private RestaurantInfoVO restaurant;
    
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
    private NutritionInfoVO nutrition;
    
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
     * 是否收藏
     */
    private Boolean isFavorite;
    
    /**
     * 优惠信息
     */
    private String discountInfo;
    
    /**
     * 优惠详情
     */
    private DiscountDetailVO discountDetail;
    
    /**
     * 是否有库存
     */
    private Boolean inStock;
    
    /**
     * 相似菜品推荐
     */
    private List<SimilarDishVO> similarDishes;
    
    /**
     * 评价摘要
     */
    private ReviewSummaryVO reviewSummary;
    
    /**
     * 分类信息内部类
     */
    @Data
    public static class CategoryInfoVO {
        private Long id;
        private String name;
        private String icon;
    }
    
    /**
     * 窗口信息内部类
     */
    @Data
    public static class WindowInfoVO {
        private Long id;
        private String name;
        private Integer floorNumber;
        private String operatingHours;
        private Boolean isOpen;
    }
    
    /**
     * 餐厅信息内部类
     */
    @Data
    public static class RestaurantInfoVO {
        private Long id;
        private String name;
        private String location;
        private Boolean isOpen;
    }
    
    /**
     * 营养信息内部类
     */
    @Data
    public static class NutritionInfoVO {
        private Integer calories;
        private BigDecimal protein;
        private BigDecimal fat;
        private BigDecimal carbohydrate;
        private BigDecimal fiber;
        private BigDecimal sodium;
    }
    
    /**
     * 优惠详情内部类
     */
    @Data
    public static class DiscountDetailVO {
        private String type;
        private BigDecimal discountValue;
        private String description;
        private String validUntil;
        private String conditions;
    }
    
    /**
     * 相似菜品内部类
     */
    @Data
    public static class SimilarDishVO {
        private Long id;
        private String name;
        private String image;
        private BigDecimal price;
        private BigDecimal rating;
    }
    
    /**
     * 评价摘要内部类
     */
    @Data
    public static class ReviewSummaryVO {
        private BigDecimal averageRating;
        private Integer totalReviews;
        private List<String> topTags;
        private List<String> recentComments;
    }
} 