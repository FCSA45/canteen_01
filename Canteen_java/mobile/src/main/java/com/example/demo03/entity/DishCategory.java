package com.example.demo03.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 菜品分类实体类 - Mobile模块
 * 对应数据库dish_categories表
 */
@Data
@TableName("dish_categories")
public class DishCategory {
    
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 分类名称
     */
    @TableField("name")
    private String name;

    /**
     * 分类描述
     */
    @TableField("description")
    private String description;

    /**
     * 分类图标
     */
    @TableField("icon")
    private String icon;

    /**
     * 分类图片
     */
    @TableField("image")
    private String image;

    /**
     * 父级分类ID
     */
    @TableField("parent_id")
    private Long parentId;

    /**
     * 餐厅ID
     */
    @TableField("restaurant_id")
    private Long restaurantId;

    /**
     * 排序
     */
    @TableField("sort")
    private Integer sort;

    /**
     * 状态：active, inactive
     */
    @TableField("status")
    private String status;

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
} 