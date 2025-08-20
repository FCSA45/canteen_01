package com.entity.system;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 优惠券表
 * @TableName coupons
 */
@TableName(value ="coupons")
@Data
public class Coupons {
    /**
     * 
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 优惠券名称
     */
    private String name;

    /**
     * 类型：fixed, percent, newuser, birthday
     */
    private String type;

    /**
     * 优惠券描述
     */
    private String description;

    /**
     * 优惠类型：amount, percent
     */
    private String discountType;

    /**
     * 优惠值
     */
    private BigDecimal discountValue;

    /**
     * 最低消费金额
     */
    private BigDecimal minAmount;

    /**
     * 最大优惠金额
     */
    private BigDecimal maxDiscount;

    /**
     * 发行总数 0-无限制
     */
    private Integer totalCount;

    /**
     * 已使用数量
     */
    private Integer usedCount;

    /**
     * 每用户限领数量
     */
    private Integer perUserLimit;

    /**
     * 有效天数
     */
    private Integer validDays;

    /**
     * 开始时间
     */
    private Date startTime;

    /**
     * 结束时间
     */
    private Date endTime;

    /**
     * 适用食堂
     */
    private Object applicableCanteens;

    /**
     * 适用分类
     */
    private Object applicableCategories;

    /**
     * 状态：active, inactive, expired
     */
    private String status;

    /**
     * 
     */
    private Date createdAt;

    /**
     * 
     */
    private Date updatedAt;
} 