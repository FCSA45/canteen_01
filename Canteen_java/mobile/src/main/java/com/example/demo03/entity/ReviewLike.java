package com.example.demo03.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.Builder;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

/**
 * 评价点赞实体类
 * 对应数据库review_likes表
 * 
 * @author AI Assistant
 * @since 2024-12-19
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName(value = "review_likes")
public class ReviewLike {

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
    @NotNull(message = "用户类型不能为空")
    @TableField("user_type")
    private String userType;

    /**
     * 评价ID
     */
    @NotNull(message = "评价ID不能为空")
    @TableField("review_id")
    private Long reviewId;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField("created_at")
    private LocalDateTime createdAt;

    // ==================== 业务方法 ====================

    /**
     * 创建点赞记录
     */
    public static ReviewLike createLike(Long userId, String userType, Long reviewId) {
        return ReviewLike.builder()
                .userId(userId)
                .userType(userType)
                .reviewId(reviewId)
                .createdAt(LocalDateTime.now())
                .build();
    }

    /**
     * 验证点赞数据
     */
    public boolean isValid() {
        return userId != null && userType != null && reviewId != null;
    }
} 