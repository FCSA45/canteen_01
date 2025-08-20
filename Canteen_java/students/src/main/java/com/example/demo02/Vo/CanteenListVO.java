package com.example.demo02.Vo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 食堂列表视图对象
 * 用于前端食堂列表展示
 */
@Data
public class CanteenListVO {
    
    /**
     * 食堂ID
     */
    private Long id;
    
    /**
     * 食堂名称
     */
    private String name;
    
    /**
     * 食堂描述
     */
    private String description;
    
    /**
     * 食堂地址
     */
    private String address;
    
    /**
     * 食堂图片（主图）
     */
    private String image;
    
    /**
     * 营业时间信息
     */
    private Object businessHours;
    
    /**
     * 楼层数
     */
    private Integer floorCount;
    
    /**
     * 容纳人数
     */
    private Integer capacity;
    
    /**
     * 评分
     */
    private BigDecimal rating;
    
    /**
     * 评分人数
     */
    private Integer ratingCount;
    
    /**
     * 状态：open, closed, renovation
     */
    private String status;
    
    /**
     * 拥挤程度类型：success, warning, danger, info
     */
    private String crowdLevelType;
    
    /**
     * 拥挤程度文本：空闲, 较拥挤, 拥挤, 已打烊
     */
    private String crowdLevelText;
    
    /**
     * 是否营业中
     */
    private Boolean isOpen;
    
    /**
     * 距离用户的距离（米）
     */
    private Double distance;
    
    /**
     * 预计到达时间（分钟）
     */
    private Integer estimatedTime;
    
    /**
     * 食堂标签
     */
    private List<String> tags;
    
    /**
     * 热门菜品（最多显示3个）
     */
    private List<HotDishVO> hotDishes;
    
    /**
     * 热门菜品内部类
     */
    @Data
    public static class HotDishVO {
        private Long id;
        private String name;
        private String image;
        private BigDecimal price;
        private Integer salesCount;
    }
} 