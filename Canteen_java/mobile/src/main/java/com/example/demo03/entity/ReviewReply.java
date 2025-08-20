package com.example.demo03.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.Builder;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

/**
 * 评价回复实体类
 * 对应数据库review_replies表
 * 
 * @author AI Assistant
 * @since 2024-12-19
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName(value = "review_replies")
public class ReviewReply {

    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 评价ID
     */
    @NotNull(message = "评价ID不能为空")
    @TableField("review_id")
    private Long reviewId;

    /**
     * 回复用户ID
     */
    @NotNull(message = "回复用户ID不能为空")
    @TableField("user_id")
    private Long userId;

    /**
     * 用户类型：campus, window_staff, admin
     */
    @NotNull(message = "用户类型不能为空")
    @TableField("user_type")
    private String userType;

    /**
     * 父回复ID（用于多级回复）
     */
    @TableField("parent_id")
    private Long parentId;

    /**
     * 回复内容
     */
    @NotBlank(message = "回复内容不能为空")
    @Size(max = 500, message = "回复内容不能超过500字符")
    @TableField("content")
    private String content;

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

    // ==================== 辅助字段（不映射到数据库） ====================

    /**
     * 回复用户名称
     */
    @TableField(exist = false)
    private String userName;

    /**
     * 回复用户头像
     */
    @TableField(exist = false)
    private String userAvatar;

    /**
     * 父回复内容（用于显示）
     */
    @TableField(exist = false)
    private String parentContent;

    /**
     * 父回复用户名
     */
    @TableField(exist = false)
    private String parentUserName;

    // ==================== 业务方法 ====================

    /**
     * 创建商家回复
     */
    public static ReviewReply createMerchantReply(Long reviewId, Long userId, String userType, String content) {
        return ReviewReply.builder()
                .reviewId(reviewId)
                .userId(userId)
                .userType(userType)
                .content(content)
                .status("normal")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }

    /**
     * 创建用户回复（回复其他回复）
     */
    public static ReviewReply createUserReply(Long reviewId, Long userId, String userType, 
                                             Long parentId, String content) {
        return ReviewReply.builder()
                .reviewId(reviewId)
                .userId(userId)
                .userType(userType)
                .parentId(parentId)
                .content(content)
                .status("normal")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }

    /**
     * 验证回复数据
     */
    public boolean isValid() {
        return reviewId != null && userId != null && userType != null 
                && content != null && !content.trim().isEmpty();
    }

    /**
     * 是否为顶级回复（商家回复）
     */
    public boolean isTopLevel() {
        return parentId == null;
    }

    /**
     * 是否为商家回复
     */
    public boolean isMerchantReply() {
        return "window_staff".equals(userType) && parentId == null;
    }
} 