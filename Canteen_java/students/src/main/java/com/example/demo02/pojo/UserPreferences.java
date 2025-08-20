package com.example.demo02.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/**
 * 用户偏好表
 * @TableName user_preferences
 */
@TableName(value ="user_preferences")
@Data
public class UserPreferences {
    /**
     * 
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 偏好食堂
     */
    private Object preferredCanteens;

    /**
     * 偏好菜品分类
     */
    private Object preferredCategories;

    /**
     * 饮食限制
     */
    private Object dietaryRestrictions;

    /**
     * 辣度容忍度 0-4
     */
    private Integer spicyTolerance;

    /**
     * 价格区间偏好
     */
    private Object priceRange;

    /**
     * 过敏原信息
     */
    private Object allergens;

    /**
     * 
     */
    private Date createdAt;

    /**
     * 
     */
    private Date updatedAt;
} 