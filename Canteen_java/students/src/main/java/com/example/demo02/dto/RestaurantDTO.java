package com.example.demo02.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalTime;
import java.util.Date;
import java.util.List;

/**
 * 餐厅数据传输对象
 */
@Data
public class RestaurantDTO {
    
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
     * 楼层数
     */
    private Integer floors;
    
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
     * 软删除时间
     */
    private Date deletedAt;
    
    /**
     * 创建时间
     */
    private Date createdAt;
    
    /**
     * 更新时间
     */
    private Date updatedAt;
    
    // 动态计算字段
    
    /**
     * 评分（计算字段）
     */
    private BigDecimal rating;
    
    /**
     * 评分人数（计算字段）
     */
    private Integer ratingCount;
    
    /**
     * 拥挤程度类型（动态字段）
     */
    private String crowdLevelType;
    
    /**
     * 拥挤程度文本（动态字段）
     */
    private String crowdLevelText;
    
    /**
     * 是否营业中（动态字段）
     */
    private Boolean isOpen;
    
    /**
     * 当前客流量（动态字段）
     */
    private Integer currentCrowdCount;
    
    /**
     * 距离（动态字段，用于附近餐厅查询）
     */
    private Double distance;
    
    /**
     * 楼层信息列表（关联数据）
     */
    private List<FloorDTO> floorList;
    
    /**
     * 窗口数量（统计字段）
     */
    private Integer windowCount;
    
    /**
     * 菜品数量（统计字段）
     */
    private Integer dishCount;
    
    /**
     * 今日订单数（统计字段）
     */
    private Integer todayOrderCount;
    
    /**
     * 今日营业额（统计字段）
     */
    private BigDecimal todayRevenue;
    
    /**
     * 楼层信息内部类
     */
    @Data
    public static class FloorDTO {
        private Long id;
        private Integer floorNumber;
        private String floorName;
        private String description;
        private List<WindowDTO> windows;
    }
} 