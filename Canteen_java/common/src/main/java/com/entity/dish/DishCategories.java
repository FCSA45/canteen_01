package com.entity.dish;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;

import java.util.Date;

/**
 * 菜品分类表
 * @TableName dish_categories
 */
@TableName(value ="dish_categories")
@Data
public class DishCategories {
    /**
     * 
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 分类名称
     */
    private String name;

    /**
     * 父分类ID，0为顶级分类
     */
    private Long parentId;

    /**
     * 分类图标
     */
    private String icon;

    /**
     * 分类描述
     */
    private String description;

    /**
     * 分类图片
     */
    private String image;

    /**
     * 排序
     */
    private Integer sort;

    /**
     * 状态 1-启用 0-禁用
     */
    private Integer status;

    /**
     * 关联窗口ID (此字段在数据库中不存在，仅用于业务逻辑)
     */
    @TableField(exist = false)
    private Long windowId;

    /**
     * 菜品数量 (此字段在数据库中不存在，仅用于业务逻辑)
     */
    @TableField(exist = false)
    private Long dishCount;

    /**
     * 软删除时间 (此字段在数据库中不存在，仅用于业务逻辑)
     */
    @TableField(exist = false)
    private Date deletedAt;

    /**
     * 
     */
    private Date createdAt;

    /**
     * 
     */
    private Date updatedAt;
} 