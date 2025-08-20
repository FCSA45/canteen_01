package com.entity.community;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 社区分类实体类
 * 
 * @author System
 * @since 2025-01-21
 */
@Data
@TableName("community_categories")
public class CommunityCategory {
    
    /**
     * 分类ID
     */
    @TableId(type = IdType.AUTO)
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
     * 分类颜色
     */
    @TableField("color")
    private String color = "#409EFF";
    
    /**
     * 父分类ID，0为顶级分类
     */
    @TableField("parent_id")
    private Long parentId = 0L;
    
    /**
     * 排序权重
     */
    @TableField("sort")
    private Integer sort = 0;
    
    /**
     * 帖子数量
     */
    @TableField("post_count")
    private Integer postCount = 0;
    
    /**
     * 状态：1-启用，0-禁用
     */
    @TableField("status")
    private Boolean status = true;
    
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