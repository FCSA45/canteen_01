package com.entity.dish;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableLogic;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 菜品表
 * @TableName dishes
 */
@TableName(value ="dishes")
@Data
public class Dishes {
    /**
     * 
     */
    @TableId(type = IdType.AUTO)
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
    private Object images;

    /**
     * 分类ID
     */
    private Long categoryId;

    /**
     * 主要窗口ID
     */
    private Long mainWindowId;

    /**
     * 餐厅ID
     */
    @com.baomidou.mybatisplus.annotation.TableField("restaurant_id")
    private Long restaurantId;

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
     * 标签
     */
    private Object tags;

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
    private Object allergens;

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
    private Integer isRecommended;

    /**
     * 是否新品
     */
    private Integer isNew;

    /**
     * 是否热销
     */
    private Integer isHot;

    /**
     * 是否辣
     */
    private Integer isSpicy;

    /**
     * 辣度等级 0-不辣 1-微辣 2-中辣 3-重辣
     */
    private Integer spicyLevel;

    /**
     * 排序
     */
    private Integer sort;

    /**
     * 软删除时间
     */
    @TableLogic(value = "NULL", delval = "NOW()")
    private Date deletedAt;

    /**
     * 
     */
    private Date createdAt;

    /**
     * 
     */
    private Date updatedAt;

    
    /**
     * 获取口味标签字符串
     */
    public String getTasteTags() {
        if (tags == null) {
            return null;
        }
        if (tags instanceof String) {
            return (String) tags;
        }
        return tags.toString();
    }
    
    /**
     * 设置口味标签
     */
    public void setTasteTags(String tasteTags) {
        this.tags = tasteTags;
    }
} 