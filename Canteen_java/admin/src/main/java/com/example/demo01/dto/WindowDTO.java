package com.example.demo01.dto;

import lombok.Data;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Min;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 窗口数据传输对象
 */
@Data
public class WindowDTO {

    private Long id;

    @NotNull(message = "餐厅ID不能为空")
    private Long restaurantId;

    private Long floorId;

    @NotBlank(message = "窗口名称不能为空")
    private String name;

    private String code;

    private String description;

    private Integer floor;

    private String position;

    private String windowType;

    private Boolean isPopular;

    private Object businessHours;

    private String openTime; // 前端字段

    private String closeTime; // 前端字段

    private String contactPhone;

    private Long managerId;

    private BigDecimal rating;

    private Integer ratingCount;

    private Integer queueCount;

    private Integer avgWaitTime;

    @Min(value = 1, message = "服务容量不能小于1")
    private Integer capacity;

    private String status; // open, closed, maintenance

    private Integer sort;

    private Date deletedAt;

    private Date createdAt;

    private Date updatedAt;

    // 扩展字段
    private String restaurantName; // 餐厅名称
    private String floorName; // 楼层名称
    private Integer dishCount; // 菜品数量
    private String managerName; // 负责人姓名
    private BigDecimal todayRevenue; // 今日营收
} 