package com.example.demo03.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 窗口统计实体类
 * 对应window_statistics表
 *
 * @author System
 * @since 2025-01-21
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class WindowStatistics {

    /**
     * 主键ID
     */
    private Long id;

    /**
     * 窗口ID
     */
    private Long windowId;

    /**
     * 餐厅ID
     */
    private Long restaurantId;

    /**
     * 统计日期
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate statDate;

    /**
     * 统计类型：daily, weekly, monthly
     */
    private String statType;

    /**
     * 总营业额
     */
    private BigDecimal totalRevenue;

    /**
     * 订单数量
     */
    private Integer orderCount;

    /**
     * 客户数量
     */
    private Integer customerCount;

    /**
     * 完成订单数
     */
    private Integer completedOrders;

    /**
     * 取消订单数
     */
    private Integer cancelledOrders;

    /**
     * 平均订单价值
     */
    private BigDecimal avgOrderValue;

    /**
     * 完成率(%)
     */
    private BigDecimal completionRate;

    /**
     * 高峰时段
     */
    private String peakHour;

    /**
     * 热门菜品JSON
     */
    private String popularDishes;

    /**
     * 支付方式统计JSON
     */
    private String paymentMethods;

    /**
     * 订单类型统计JSON
     */
    private String orderTypes;

    /**
     * 小时统计JSON
     */
    private String hourlyStats;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedAt;
} 