package com.example.demo01.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 统计报表表
 * @TableName statistics
 */
@TableName(value ="statistics")
@Data
public class Statistics {
    /**
     * 
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 统计日期
     */
    private Date date;

    /**
     * 统计类型：daily, weekly, monthly
     */
    private String type;

    /**
     * 食堂ID，为空表示全部
     */
    private Long canteenId;

    /**
     * 窗口ID，为空表示全部
     */
    private Long windowId;

    /**
     * 订单总数
     */
    private Integer totalOrders;

    /**
     * 营业额
     */
    private BigDecimal totalAmount;

    /**
     * 用户数
     */
    private Integer totalUsers;

    /**
     * 新用户数
     */
    private Integer newUsers;

    /**
     * 平均订单金额
     */
    private BigDecimal avgOrderAmount;

    /**
     * 热门菜品
     */
    private Object popularDishes;

    /**
     * 高峰时段
     */
    private Object peakHours;

    /**
     * 用户分布
     */
    private Object userDistribution;

    /**
     * 评分统计
     */
    private Object ratingStats;

    /**
     * 
     */
    private Date createdAt;
}