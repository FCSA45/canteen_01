package com.example.demo03.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 菜品实体类 - Mobile模块
 * 对应数据库dishes表
 */
@Data
@TableName("dishes")
public class Dish {
    
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 菜品名称
     */
    @TableField("name")
    private String name;

    /**
     * 菜品编码
     */
    @TableField("code")
    private String code;

    /**
     * 菜品描述
     */
    @TableField("description")
    private String description;

    /**
     * 现价
     */
    @TableField("price")
    private BigDecimal price;

    /**
     * 原价
     */
    @TableField("original_price")
    private BigDecimal originalPrice;

    /**
     * 成本价
     */
    @TableField("cost_price")
    private BigDecimal costPrice;

    /**
     * 主图
     */
    @TableField("image")
    private String image;

    /**
     * 图片列表 (JSON格式)
     */
    @TableField("images")
    private String images;

    /**
     * 分类ID
     */
    @TableField("category_id")
    private Long categoryId;

    /**
     * 主要窗口ID
     */
    @TableField("main_window_id")
    private Long mainWindowId;

    /**
     * 餐厅ID
     */
    @TableField("restaurant_id")
    private Long restaurantId;

    /**
     * 单位
     */
    @TableField("unit")
    private String unit;

    /**
     * 评分
     */
    @TableField("rating")
    private BigDecimal rating;

    /**
     * 评分人数
     */
    @TableField("rating_count")
    private Integer ratingCount;

    /**
     * 销量
     */
    @TableField("sales_count")
    private Integer salesCount;

    /**
     * 库存
     */
    @TableField("stock")
    private Integer stock;

    /**
     * 每日库存
     */
    @TableField("daily_stock")
    private Integer dailyStock;

    /**
     * 库存预警值
     */
    @TableField("warning_stock")
    private Integer warningStock;

    /**
     * 状态：available, unavailable, discontinued
     */
    @TableField("status")
    private String status;

    /**
     * 标签 (JSON格式)
     */
    @TableField("tags")
    private String tags;

    /**
     * 规格选项 (JSON格式)
     */
    @TableField("specifications")
    private String specifications;

    /**
     * 营养信息 (JSON格式)
     */
    @TableField("nutrition")
    private String nutrition;

    /**
     * 过敏原信息 (JSON格式)
     */
    @TableField("allergens")
    private String allergens;

    /**
     * 卡路里
     */
    @TableField("calories")
    private Integer calories;

    /**
     * 制作时间(分钟)
     */
    @TableField("cooking_time")
    private Integer cookingTime;

    /**
     * 准备时间(分钟)
     */
    @TableField("preparation_time")
    private Integer preparationTime;

    /**
     * 是否推荐
     */
    @TableField("is_recommended")
    private Boolean isRecommended;

    /**
     * 是否新品
     */
    @TableField("is_new")
    private Boolean isNew;

    /**
     * 是否热销
     */
    @TableField("is_hot")
    private Boolean isHot;

    /**
     * 是否辣
     */
    @TableField("is_spicy")
    private Boolean isSpicy;

    /**
     * 辣度等级 0-不辣 1-微辣 2-中辣 3-重辣
     */
    @TableField("spicy_level")
    private Integer spicyLevel;

    /**
     * 排序
     */
    @TableField("sort")
    private Integer sort;

    /**
     * 软删除时间
     */
    @TableField("deleted_at")
    @TableLogic(value = "NULL", delval = "NOW()")
    private LocalDateTime deletedAt;

    /**
     * 创建时间
     */
    @TableField(value = "created_at", fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    @TableField(value = "updated_at", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;

    // ==================== 前端显示字段 ====================
    
    /**
     * 分类名称（前端显示用，不映射到数据库）
     */
    @TableField(exist = false)
    private String categoryName;
    
    /**
     * 窗口名称（前端显示用，不映射到数据库）
     */
    @TableField(exist = false)
    private String windowName;
    
    /**
     * 餐厅名称（前端显示用，不映射到数据库）
     */
    @TableField(exist = false)
    private String restaurantName;
} 