package com.entity.system;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 评价表
 * @TableName reviews
 */
@TableName(value ="reviews")
@Data
public class Reviews {
    /**
     * 
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 用户类型：campus, admin, window_staff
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
     * 食堂ID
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
    private Object images;

    /**
     * 评价标签
     */
    private Object tags;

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
    private Integer isAnonymous;

    /**
     * 状态：normal, hidden, deleted
     */
    private String status;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;

    // ==================== 关联查询字段（非持久化） ====================
    
    /**
     * 餐厅名称（关联查询字段）
     */
    @TableField(exist = false)
    private String restaurantName;

    /**
     * 窗口名称（关联查询字段）
     */
    @TableField(exist = false)
    private String windowName;

    /**
     * 用户名（关联查询字段）
     */
    @TableField(exist = false)
    private String username;

    // ==================== 审核相关字段（扩展字段） ====================

    /**
     * 审核人ID
     */
    @TableField(exist = false)
    private Long reviewedBy;

    /**
     * 审核时间
     */
    @TableField(exist = false)
    private LocalDateTime reviewedAt;

    /**
     * 审核评论
     */
    @TableField(exist = false)
    private String reviewComment;
} 