package com.example.demo02.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;

/**
 * 订单评价表
 */
@TableName(value = "order_reviews")
@Data
public class OrderReview {
    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 订单ID
     */
    private Long orderId;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 餐厅ID
     */
    private Long restaurantId;

    /**
     * 窗口ID
     */
    private Long windowId;

    /**
     * 总体评分（1-5星）
     */
    private Integer rating;

    /**
     * 菜品质量评分（1-5星）
     */
    private Integer foodQualityRating;

    /**
     * 服务态度评分（1-5星）
     */
    private Integer serviceRating;

    /**
     * 出餐速度评分（1-5星）
     */
    private Integer speedRating;

    /**
     * 评价内容
     */
    private String content;

    /**
     * 评价图片（JSON数组格式）
     */
    private String images;

    /**
     * 是否匿名评价
     */
    private Boolean isAnonymous;

    /**
     * 商家回复内容
     */
    private String merchantReply;

    /**
     * 商家回复时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date merchantReplyAt;

    /**
     * 评价状态：NORMAL-正常，HIDDEN-隐藏，DELETED-已删除
     */
    private String status;

    /**
     * 是否推荐
     */
    private Boolean isRecommended;

    /**
     * 点赞数
     */
    private Integer likeCount;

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
} 