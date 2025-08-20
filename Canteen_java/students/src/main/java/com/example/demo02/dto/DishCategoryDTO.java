package com.example.demo02.dto;

import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * 菜品分类数据传输对象
 */
@Data
public class DishCategoryDTO {
    
    /**
     * 分类ID
     */
    private Long id;
    
    /**
     * 分类名称
     */
    private String name;
    
    /**
     * 分类编码
     */
    private String code;
    
    /**
     * 分类描述
     */
    private String description;
    
    /**
     * 分类图标
     */
    private String icon;
    
    /**
     * 分类图片
     */
    private String image;
    
    /**
     * 父分类ID
     */
    private Long parentId;
    
    /**
     * 分类层级
     */
    private Integer level;
    
    /**
     * 排序
     */
    private Integer sort;
    
    /**
     * 状态：active, inactive
     */
    private String status;
    
    /**
     * 创建时间
     */
    private Date createdAt;
    
    /**
     * 更新时间
     */
    private Date updatedAt;
    
    /**
     * 该分类下的菜品数量（动态字段）
     */
    private Integer dishCount;
    
    /**
     * 子分类列表（关联数据）
     */
    private List<DishCategoryDTO> children;
    
    /**
     * 该分类下的菜品列表（关联数据）
     */
    private List<DishDTO> dishes;
} 