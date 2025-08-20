package com.example.demo01.pojo;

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
    @Size(max = 1000, message = "回复内容不能超过1000字符")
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

    // ==================== 额外的辅助字段（不映射到数据库） ====================

    /**
     * 回复用户名（关联查询）
     */
    @TableField(exist = false)
    private String userName;

    /**
     * 回复者姓名（关联查询，用于前端显示）
     */
    @TableField(exist = false)
    private String replierName;

    /**
     * 回复者类型（关联查询，用于前端显示）
     */
    @TableField(exist = false)
    private String replierType;

    /**
     * 回复用户头像（关联查询）
     */
    @TableField(exist = false)
    private String userAvatar;

    /**
     * 父回复内容（关联查询）
     */
    @TableField(exist = false)
    private String parentContent;

    /**
     * 父回复用户名（关联查询）
     */
    @TableField(exist = false)
    private String parentUserName;

    // ==================== 业务方法 ====================

    /**
     * 创建管理员回复
     */
    public static ReviewReply createAdminReply(Long reviewId, Long adminId, String content) {
        return ReviewReply.builder()
                .reviewId(reviewId)
                .userId(adminId)
                .userType("admin")
                .content(content)
                .status("normal")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }

    /**
     * 创建商家回复
     */
    public static ReviewReply createMerchantReply(Long reviewId, Long merchantId, String content) {
        return ReviewReply.builder()
                .reviewId(reviewId)
                .userId(merchantId)
                .userType("window_staff")
                .content(content)
                .status("normal")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }

    /**
     * 创建用户回复
     */
    public static ReviewReply createUserReply(Long reviewId, Long userId, String content, Long parentId) {
        return ReviewReply.builder()
                .reviewId(reviewId)
                .userId(userId)
                .userType("campus")
                .parentId(parentId)
                .content(content)
                .status("normal")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }

    /**
     * 获取用户类型描述
     */
    public String getUserTypeDescription() {
        switch (this.userType) {
            case "admin": return "管理员";
            case "window_staff": return "商家";
            case "campus": return "用户";
            default: return "未知";
        }
    }

    /**
     * 是否为管理员回复
     */
    public boolean isAdminReply() {
        return "admin".equals(userType);
    }

    /**
     * 是否为商家回复
     */
    public boolean isMerchantReply() {
        return "window_staff".equals(userType);
    }

    /**
     * 是否为用户回复
     */
    public boolean isUserReply() {
        return "campus".equals(userType);
    }

    /**
     * 是否为子回复
     */
    public boolean isChildReply() {
        return parentId != null;
    }

    /**
     * 是否正常状态
     */
    public boolean isNormal() {
        return "normal".equals(status);
    }

    /**
     * 验证回复数据
     */
    public boolean isValid() {
        return reviewId != null && userId != null && userType != null 
               && content != null && !content.trim().isEmpty();
    }

    /**
     * 隐藏回复
     */
    public void hide() {
        this.status = "hidden";
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * 删除回复
     */
    public void delete() {
        this.status = "deleted";
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * 恢复回复
     */
    public void restore() {
        this.status = "normal";
        this.updatedAt = LocalDateTime.now();
    }
} 