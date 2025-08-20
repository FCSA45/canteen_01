package com.example.demo02.Vo;

import lombok.Data;

import java.util.List;

/**
 * 窗口列表视图对象
 * 用于前端窗口列表展示
 */
@Data
public class WindowListVO {
    
    /**
     * 窗口ID
     */
    private Long id;
    
    /**
     * 窗口名称
     */
    private String name;
    
    /**
     * 窗口描述
     */
    private String description;
    
    /**
     * 餐厅ID
     */
    private Long restaurantId;
    
    /**
     * 餐厅名称
     */
    private String restaurantName;
    
    /**
     * 楼层编号
     */
    private Integer floorNumber;
    
    /**
     * 营业时间
     */
    private String operatingHours;
    
    /**
     * 开业时间
     */
    private String openTime;
    
    /**
     * 关闭时间
     */
    private String closeTime;
    
    /**
     * 窗口类型
     */
    private String type;
    
    /**
     * 窗口类型（详细）
     */
    private String windowType;
    
    /**
     * 窗口状态：open, closed, busy
     */
    private String status;
    
    /**
     * 是否营业中
     */
    private Boolean isOpen;
    
    /**
     * 排队人数
     */
    private Integer queueCount;
    
    /**
     * 预计等待时间（分钟）
     */
    private Integer estimatedWaitTime;
    
    /**
     * 窗口图片URL（主图）
     */
    private String imageUrl;
    
    /**
     * 联系电话
     */
    private String phone;
    
    /**
     * 负责人姓名
     */
    private String managerName;
    
    /**
     * 窗口菜品数量
     */
    private Integer dishCount;
    
    /**
     * 今日销量
     */
    private Integer todaySales;
    
    /**
     * 评分
     */
    private Double rating;
    
    /**
     * 窗口标签
     */
    private List<String> tags;
    
    /**
     * 热门菜品预览（最多3个）
     */
    private List<DishPreviewVO> popularDishes;
    
    /**
     * 菜品预览内部类
     */
    @Data
    public static class DishPreviewVO {
        private Long id;
        private String name;
        private String image;
        private java.math.BigDecimal price;
        private Boolean isRecommended;
        private Boolean isNew;
        private Boolean isHot;
    }
} 