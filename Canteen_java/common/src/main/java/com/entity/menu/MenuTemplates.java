package com.entity.menu;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/**
 * 菜单模板表
 * @TableName menu_templates
 */
@TableName(value = "menu_templates")
@Data
public class MenuTemplates {
    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 模板名称
     */
    private String name;

    /**
     * 模板描述
     */
    private String description;

    /**
     * 餐次类型：breakfast, lunch, dinner, snack
     */
    private String mealType;

    /**
     * 菜品配置JSON
     */
    private String dishes;

    /**
     * 是否为默认模板
     */
    private Boolean isDefault;

    /**
     * 使用次数
     */
    private Integer usageCount;

    /**
     * 创建人ID
     */
    private Long createdBy;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 更新时间
     */
    private Date updatedAt;
} 