package com.example.demo02.dto;

import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * 窗口数据传输对象
 */
@Data
public class WindowDTO {
    
    /**
     * 窗口ID
     */
    private Long id;
    
    /**
     * 窗口名称
     */
    private String name;
    
    /**
     * 窗口编码
     */
    private String code;
    
    /**
     * 窗口描述
     */
    private String description;
    
    /**
     * 餐厅ID
     */
    private Long restaurantId;
    
    /**
     * 楼层ID
     */
    private Long floorId;
    
    /**
     * 楼层编号
     */
    private Integer floorNumber;
    
    /**
     * 位置
     */
    private String position;
    
    /**
     * 窗口类型
     */
    private String type;
    
    /**
     * 容量
     */
    private Integer capacity;
    
    /**
     * 当前排队人数
     */
    private Integer currentCount;
    
    /**
     * 窗口状态：open, closed, busy
     */
    private String status;
    
    /**
     * 营业时间
     */
    private String businessHours;
    
    /**
     * 评分
     */
    private Double rating;
    
    /**
     * 评分数量
     */
    private Integer ratingCount;
    
    /**
     * 窗口图片URL
     */
    private String imageUrl;
    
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
    
    // 以下为兼容性字段和计算字段
    
    /**
     * 营业时间（兼容字段）
     */
    private String operatingHours;
    
    /**
     * 是否营业中
     */
    private Boolean isOpen;
    
    /**
     * 排队人数（兼容字段）
     */
    private Integer queueCount;
    
    /**
     * 预计等待时间（分钟）
     */
    private Integer estimatedWaitTime;
    
    /**
     * 窗口图片列表
     */
    private List<String> images;
    
    /**
     * 联系电话
     */
    private String phone;
    
    /**
     * 负责人姓名
     */
    private String managerName;
    
    /**
     * 窗口菜品数量（动态字段）
     */
    private Integer dishCount;
    
    /**
     * 今日销量（动态字段）
     */
    private Integer todaySales;
    
    /**
     * 菜品列表（关联数据）
     */
    private List<DishDTO> dishes;
} 