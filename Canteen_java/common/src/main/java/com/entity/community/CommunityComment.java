package com.entity.community;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 社区评论实体类
 * 
 * @author System
 * @since 2025-01-21
 */
@Data
@TableName("community_comments")
public class CommunityComment {
    
    /**
     * 评论ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 帖子ID
     */
    @TableField("post_id")
    private Long postId;
    
    /**
     * 评论用户ID
     */
    @TableField("user_id")
    private Long userId;
    
    /**
     * 身份类型：real-真实身份，community-社区身份
     */
    @TableField("identity_type")
    private String identityType = "real";
    
    /**
     * 社区身份ID（当使用社区身份时）
     */
    @TableField("community_profile_id")
    private Long communityProfileId;
    
    /**
     * 父评论ID，0为顶级评论
     */
    @TableField("parent_id")
    private Long parentId = 0L;
    
    /**
     * 回复的用户ID
     */
    @TableField("reply_to_user_id")
    private Long replyToUserId;
    
    /**
     * 评论内容
     */
    @TableField("content")
    private String content;
    
    /**
     * 内容类型：text-纯文本，rich-富文本
     */
    @TableField("content_type")
    private String contentType = "text";
    
    /**
     * 图片列表（JSON格式）
     */
    @TableField("images")
    private String images;
    
    /**
     * 点赞数
     */
    @TableField("like_count")
    private Integer likeCount = 0;
    
    /**
     * 回复数
     */
    @TableField("reply_count")
    private Integer replyCount = 0;
    
    /**
     * 是否匿名评论
     */
    @TableField("is_anonymous")
    private Boolean isAnonymous = false;
    
    /**
     * 是否为作者回复
     */
    @TableField("is_author_reply")
    private Boolean isAuthorReply = false;
    
    /**
     * 评论层级
     */
    @TableField("level")
    private Integer level = 1;
    
    /**
     * 评论路径，用于快速查询子评论
     */
    @TableField("path")
    private String path;
    
    /**
     * 状态：published-已发布，hidden-隐藏，deleted-已删除
     */
    @TableField("status")
    private String status = "published";
    
    /**
     * 审核状态：pending-待审核，approved-已通过，rejected-已拒绝
     */
    @TableField("audit_status")
    private String auditStatus = "pending";
    
    /**
     * 审核原因
     */
    @TableField("audit_reason")
    private String auditReason;
    
    /**
     * 审核人ID
     */
    @TableField("audited_by")
    private Long auditedBy;
    
    /**
     * 审核时间
     */
    @TableField("audited_at")
    private LocalDateTime auditedAt;
    
    /**
     * 创建时间
     */
    @TableField(value = "created_at", fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
    
    /**
     * 更新时间
     */
    @TableField(value = "updated_at", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
    
    // ==================== 非持久化字段 ====================
    
    /**
     * 当前用户是否已点赞（非持久化字段）
     */
    @TableField(exist = false)
    private Boolean isLiked = false;
    
    /**
     * 评论者用户名（非持久化字段）
     */
    @TableField(exist = false)
    private String userName;
    
    /**
     * 评论者头像（非持久化字段）
     */
    @TableField(exist = false)
    private String userAvatar;
    
    /**
     * 子评论列表（非持久化字段）
     */
    @TableField(exist = false)
    private java.util.List<CommunityComment> children;
    
    // ==================== 社区身份扩展字段 ====================
    
    /**
     * 社区身份昵称（非持久化字段）
     */
    @TableField(exist = false)
    private String communityNickname;
    
    /**
     * 社区身份头像（非持久化字段）
     */
    @TableField(exist = false)
    private String communityAvatar;
    
    /**
     * 社区身份背景色（非持久化字段）
     */
    @TableField(exist = false)
    private String communityBackgroundColor;
    
    /**
     * 社区身份个人简介（非持久化字段）
     */
    @TableField(exist = false)
    private String communityBio;
    
    // ==================== 作者身份统一字段 ====================
    
    /**
     * 作者昵称（统一显示字段，非持久化）
     */
    @TableField(exist = false)
    private String authorNickname;
    
    /**
     * 作者头像（统一显示字段，非持久化）
     */
    @TableField(exist = false)
    private String authorAvatar;
    
    /**
     * 作者身份类型（统一显示字段，非持久化）
     */
    @TableField(exist = false)
    private String authorIdentityType;
    
    /**
     * 作者背景色（统一显示字段，非持久化）
     */
    @TableField(exist = false)
    private String authorBackgroundColor;
    
    // ==================== 向后兼容的方法 ====================
    
    /**
     * 获取创建时间（兼容旧代码）
     */
    public LocalDateTime getCreatedTime() {
        return this.createdAt;
    }
    
    /**
     * 设置创建时间（兼容旧代码）
     */
    public void setCreatedTime(LocalDateTime createdTime) {
        this.createdAt = createdTime;
    }
    
    /**
     * 获取更新时间（兼容旧代码）
     */
    public LocalDateTime getUpdatedTime() {
        return this.updatedAt;
    }
    
    /**
     * 设置更新时间（兼容旧代码）
     */
    public void setUpdatedTime(LocalDateTime updatedTime) {
        this.updatedAt = updatedTime;
    }
} 