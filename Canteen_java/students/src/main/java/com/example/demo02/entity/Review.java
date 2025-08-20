package com.example.demo02.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 评价表
 */
@TableName(value = "reviews")
@Data
public class Review {
    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 用户类型：campus, window_staff, admin
     */
    private String userType;

    /**
     * 订单ID
     */
    private Long orderId;

    /**
     * 菜品ID
     */
    private Long dishId;

    /**
     * 餐厅ID
     */
    private Long restaurantId;

    /**
     * 窗口ID
     */
    private Long windowId;

    /**
     * 评价类型：dish, canteen, window, order
     */
    private String type;

    /**
     * 总评分
     */
    private BigDecimal rating;

    /**
     * 口味评分
     */
    private BigDecimal tasteRating;

    /**
     * 服务评分
     */
    private BigDecimal serviceRating;

    /**
     * 速度评分
     */
    private BigDecimal speedRating;

    /**
     * 环境评分
     */
    private BigDecimal environmentRating;

    /**
     * 评价内容
     */
    private String content;

    /**
     * 评价图片
     */
    private String images;

    /**
     * 评价标签
     */
    private String tags;

    /**
     * 点赞数
     */
    private Integer likeCount;

    /**
     * 回复数
     */
    private Integer replyCount;

    /**
     * 是否匿名
     */
    private Boolean isAnonymous;

    /**
     * 状态：normal, hidden, deleted
     */
    private String status;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;

    /**
     * 更新时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updatedAt;

    // ==================== 关联信息字段 ====================
    
    /**
     * 菜品名称（关联查询获取）
     */
    private String dishName;

    /**
     * 菜品图片（关联查询获取）
     */
    private String dishImage;

    /**
     * 窗口名称（关联查询获取）
     */
    private String windowName;

    /**
     * 餐厅名称（关联查询获取）
     */
    private String restaurantName;

    // ==================== 聚合信息字段（用于订单级评价） ====================
    
    /**
     * 订单中所有菜品名称（用|分隔）
     */
    private String dishNames;

    /**
     * 订单中所有菜品图片（用|分隔）
     */
    private String dishImages;

    /**
     * 订单总金额
     */
    private BigDecimal orderTotalAmount;

    // ==================== 回复信息字段（用于显示商家和管理员回复） ====================
    
    /**
     * 商家回复内容
     */
    private String merchantReply;
    
    /**
     * 商家回复时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date merchantReplyTime;
    
    /**
     * 管理员回复内容
     */
    private String adminReply;
    
    /**
     * 管理员回复时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date adminReplyTime;
    
    /**
     * 商家回复用户名
     */
    private String merchantReplyUserName;
    
    /**
     * 管理员回复用户名
     */
    private String adminReplyUserName;
    
    /**
     * 是否有商家回复
     */
    private Boolean hasMerchantReply;
    
    /**
     * 是否有管理员回复
     */
    private Boolean hasAdminReply;
} 