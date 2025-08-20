package com.example.demo02.Vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalTime;
import java.util.Date;
import java.util.List;

/**
 * 餐厅详情视图对象
 * 用于前端餐厅详情展示
 */
@Data
public class RestaurantDetailVO {
    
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
     * 餐厅图片JSON
     */
    private Object images;
    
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
     * 负责人管理员ID
     */
    private Long managerId;
    
    /**
     * 负责人姓名
     */
    private String managerName;
    
    /**
     * 状态：open, closed, renovation
     */
    private String status;
    
    /**
     * 排序
     */
    private Integer sort;
    
    /**
     * 创建时间
     */
    private Date createdAt;
    
    /**
     * 更新时间
     */
    private Date updatedAt;
    
    /**
     * 评分
     */
    private BigDecimal rating;
    
    /**
     * 评分人数
     */
    private Integer ratingCount;
    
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
     * 是否收藏
     */
    private Boolean isFavorite;
    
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
     * 今日营业额
     */
    private BigDecimal todayRevenue;
    
    /**
     * 楼层信息列表
     */
    private List<FloorVO> floorList;
    
    /**
     * 公告信息
     */
    private List<AnnouncementVO> announcements;
    
    /**
     * 统计信息
     */
    private StatsVO stats;
    
    /**
     * 楼层信息视图对象
     */
    @Data
    public static class FloorVO {
        private Long id;
        private Integer floorNumber;
        private String floorName;
        private String description;
        private List<WindowSummaryVO> windows;
        private Integer windowCount;
    }
    
    /**
     * 窗口摘要视图对象
     */
    @Data
    public static class WindowSummaryVO {
        private Long id;
        private String name;
        private String type;
        private String status;
        private Boolean isOpen;
        private Integer queueCount;
        private Integer estimatedWaitTime;
        private Integer dishCount;
        private Double rating;
    }
    
    /**
     * 公告视图对象
     */
    @Data
    public static class AnnouncementVO {
        private Long id;
        private String title;
        private String content;
        private String type;
        private Date publishTime;
        private String status;
    }
    
    /**
     * 统计信息视图对象
     */
    @Data
    public static class StatsVO {
        private Integer totalOrders;
        private BigDecimal totalRevenue;
        private Integer totalUsers;
        private BigDecimal avgOrderAmount;
        private List<HotDishVO> popularDishes;
        private List<PeakHourVO> peakHours;
    }
    
    /**
     * 热门菜品视图对象
     */
    @Data
    public static class HotDishVO {
        private Long id;
        private String name;
        private String image;
        private BigDecimal price;
        private Integer salesCount;
        private Double rating;
    }
    
    /**
     * 高峰时段视图对象
     */
    @Data
    public static class PeakHourVO {
        private String timeRange;
        private Integer orderCount;
        private String crowdLevel;
    }
} 