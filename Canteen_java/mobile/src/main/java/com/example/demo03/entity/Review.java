package com.example.demo03.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.Builder;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 评价实体类
 * 对应数据库reviews表
 * 
 * @author AI Assistant
 * @since 2024-12-19
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName(value = "reviews")
public class Review {

    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 用户ID
     */
    @NotNull(message = "用户ID不能为空")
    @TableField("user_id")
    private Long userId;

    /**
     * 用户类型：campus, window_staff, admin
     */
    @NotBlank(message = "用户类型不能为空")
    @TableField("user_type")
    private String userType;

    /**
     * 订单ID
     */
    @TableField("order_id")
    private Long orderId;

    /**
     * 菜品ID
     */
    @TableField("dish_id")
    private Long dishId;

    /**
     * 餐厅ID
     */
    @TableField("restaurant_id")
    private Long restaurantId;

    /**
     * 窗口ID
     */
    @TableField("window_id")
    private Long windowId;

    /**
     * 评价类型：dish, canteen, window, order
     */
    @NotBlank(message = "评价类型不能为空")
    @TableField("type")
    private String type;

    /**
     * 总评分
     */
    @NotNull(message = "评分不能为空")
    @Min(value = 1, message = "评分不能低于1")
    @Max(value = 5, message = "评分不能高于5")
    @TableField("rating")
    private BigDecimal rating;

    /**
     * 口味评分
     */
    @TableField("taste_rating")
    private BigDecimal tasteRating;

    /**
     * 服务评分
     */
    @TableField("service_rating")
    private BigDecimal serviceRating;

    /**
     * 速度评分
     */
    @TableField("speed_rating")
    private BigDecimal speedRating;

    /**
     * 环境评分
     */
    @TableField("environment_rating")
    private BigDecimal environmentRating;

    /**
     * 评价内容
     */
    @Size(max = 1000, message = "评价内容不能超过1000字符")
    @TableField("content")
    private String content;

    /**
     * 评价图片（JSON数组字符串）
     */
    @TableField("images")
    private String images;

    /**
     * 评价标签（JSON数组字符串）
     */
    @TableField("tags")
    private String tags;

    /**
     * 点赞数
     */
    @TableField("like_count")
    private Integer likeCount;

    /**
     * 回复数
     */
    @TableField("reply_count")
    private Integer replyCount;

    /**
     * 是否匿名
     */
    @TableField("is_anonymous")
    private Boolean isAnonymous;

    /**
     * 状态：normal, hidden, deleted
     */
    @TableField("status")
    private String status;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField("created_at")
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField("updated_at")
    private LocalDateTime updatedAt;

    // ==================== 额外的辅助字段（不映射到数据库） ====================

    /**
     * 用户名（关联查询）
     */
    @TableField(exist = false)
    private String userName;

    /**
     * 用户头像（关联查询）
     */
    @TableField(exist = false)
    private String userAvatar;

    /**
     * 订单号（关联查询）
     */
    @TableField(exist = false)
    private String orderNo;

    /**
     * 菜品名称（关联查询）
     */
    @TableField(exist = false)
    private String dishName;

    /**
     * 餐厅名称（关联查询）
     */
    @TableField(exist = false)
    private String restaurantName;

    /**
     * 窗口名称（关联查询）
     */
    @TableField(exist = false)
    private String windowName;

    /**
     * 图片列表（解析后的）
     */
    @TableField(exist = false)
    private List<String> imageList;

    /**
     * 标签列表（解析后的）
     */
    @TableField(exist = false)
    private List<String> tagList;

    /**
     * 商家回复内容
     */
    @TableField(exist = false)
    private String merchantReply;

    /**
     * 商家回复时间
     */
    @TableField(exist = false)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime merchantReplyTime;

    /**
     * 是否有回复
     */
    @TableField(exist = false)
    private Boolean hasReply;

    // ==================== 业务方法 ====================

    /**
     * 创建订单评价
     */
    public static Review createOrderReview(Long userId, String userType, Long orderId, 
                                          Long restaurantId, Long windowId, BigDecimal rating, String content) {
        return Review.builder()
                .userId(userId)
                .userType(userType)
                .orderId(orderId)
                .restaurantId(restaurantId)
                .windowId(windowId)
                .type("order")
                .rating(rating)
                .content(content)
                .likeCount(0)
                .replyCount(0)
                .isAnonymous(false)
                .status("normal")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }

    /**
     * 创建菜品评价
     */
    public static Review createDishReview(Long userId, String userType, Long dishId, 
                                         Long restaurantId, Long windowId, BigDecimal rating, String content) {
        return Review.builder()
                .userId(userId)
                .userType(userType)
                .dishId(dishId)
                .restaurantId(restaurantId)
                .windowId(windowId)
                .type("dish")
                .rating(rating)
                .content(content)
                .likeCount(0)
                .replyCount(0)
                .isAnonymous(false)
                .status("normal")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }

    /**
     * 验证评价数据
     */
    public boolean isValid() {
        return userId != null && userType != null && type != null && rating != null 
                && rating.compareTo(BigDecimal.ONE) >= 0 && rating.compareTo(BigDecimal.valueOf(5)) <= 0;
    }

    /**
     * 获取评分描述
     */
    public String getRatingDescription() {
        if (rating == null) return "未评分";
        if (rating.compareTo(BigDecimal.valueOf(4.5)) >= 0) return "非常满意";
        if (rating.compareTo(BigDecimal.valueOf(3.5)) >= 0) return "满意";
        if (rating.compareTo(BigDecimal.valueOf(2.5)) >= 0) return "一般";
        if (rating.compareTo(BigDecimal.valueOf(1.5)) >= 0) return "不满意";
        return "非常不满意";
    }
} 