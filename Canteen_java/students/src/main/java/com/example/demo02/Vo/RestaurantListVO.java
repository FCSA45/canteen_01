package com.example.demo02.Vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalTime;
import java.util.List;

/**
 * 餐厅列表视图对象
 * 用于前端餐厅列表展示
 */
@Data
public class RestaurantListVO {
    
    /**
     * 餐厅ID
     */
    private Long id;
    
    /**
     * 餐厅名称
     */
    private String name;
    
    /**
     * 餐厅位置
     */
    private String location;
    
    /**
     * 餐厅描述
     */
    private String description;
    
    /**
     * 餐厅图片URL
     */
    private String imageUrl;
    
    /**
     * 营业时间JSON
     */
    private Object businessHours;
    
    /**
     * 开始营业时间
     */
    private LocalTime openTime;
    
    /**
     * 结束营业时间
     */
    private LocalTime closeTime;
    
    /**
     * 楼层数
     */
    private Integer floors;
    
    /**
     * 容纳人数
     */
    private Integer capacity;
    
    /**
     * 联系电话
     */
    private String phone;
    
    /**
     * 负责人姓名
     */
    private String managerName;
    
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
     * 排序
     */
    private Integer sort;
    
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
     * 当前客流量
     */
    private Integer currentCrowdCount;
    
    /**
     * 距离用户的距离（米）
     */
    private Double distance;
    
    /**
     * 预计到达时间（分钟）
     */
    private Integer estimatedTime;
    
    /**
     * 是否收藏
     */
    private Boolean isFavorite;
    
    /**
     * 餐厅标签
     */
    private List<String> tags;
    
    /**
     * 窗口数量
     */
    private Integer windowCount;
    
    /**
     * 菜品数量
     */
    private Integer dishCount;
    
    /**
     * 今日订单数
     */
    private Integer todayOrderCount;
    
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
        private Boolean isRecommended;
    }
} 