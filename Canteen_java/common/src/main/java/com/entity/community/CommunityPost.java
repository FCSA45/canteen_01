package com.entity.community;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 社区帖子实体类
 * 
 * @author System
 * @since 2025-01-21
 */
@Data
@TableName("community_posts")
public class CommunityPost {
    
    /**
     * 帖子ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 发布用户ID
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
     * 分类ID
     */
    @TableField("category_id")
    private Long categoryId;
    
    /**
     * 帖子标题
     */
    @TableField("title")
    private String title;
    
    /**
     * 帖子内容
     */
    @TableField("content")
    private String content;
    
    /**
     * 内容类型：text-纯文本，rich-富文本，markdown
     */
    @TableField("content_type")
    private String contentType = "text";
    
    /**
     * 图片列表（JSON格式）
     */
    @TableField("images")
    private String images;
    
    /**
     * 视频列表（JSON格式）
     */
    @TableField("videos")
    private String videos;
    
    /**
     * 附件列表（JSON格式）
     */
    @TableField("attachments")
    private String attachments;
    
    /**
     * 标签列表（JSON格式）
     */
    @TableField("tags")
    private String tags;
    
    /**
     * 关联餐厅ID
     */
    @TableField("restaurant_id")
    private Long restaurantId;
    
    /**
     * 关联菜品ID
     */
    @TableField("dish_id")
    private Long dishId;
    
    /**
     * 关联窗口ID
     */
    @TableField("window_id")
    private Long windowId;
    
    /**
     * 位置信息
     */
    @TableField("location")
    private String location;
    
    /**
     * 浏览次数
     */
    @TableField("view_count")
    private Integer viewCount = 0;
    
    /**
     * 点赞数
     */
    @TableField("like_count")
    private Integer likeCount = 0;
    
    /**
     * 评论数
     */
    @TableField("comment_count")
    private Integer commentCount = 0;
    
    /**
     * 分享数
     */
    @TableField("share_count")
    private Integer shareCount = 0;
    
    /**
     * 收藏数
     */
    @TableField("collect_count")
    private Integer collectCount = 0;
    
    /**
     * 是否置顶
     */
    @TableField("is_top")
    private Boolean isTop = false;
    
    /**
     * 是否热门
     */
    @TableField("is_hot")
    private Boolean isHot = false;
    
    /**
     * 是否精华
     */
    @TableField("is_essence")
    private Boolean isEssence = false;
    
    /**
     * 是否匿名发布
     */
    @TableField("is_anonymous")
    private Boolean isAnonymous = false;
    
    /**
     * 是否允许评论
     */
    @TableField("allow_comment")
    private Boolean allowComment = true;
    
    /**
     * 状态：draft-草稿，published-已发布，hidden-隐藏，deleted-已删除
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
     * 最后评论时间
     */
    @TableField("last_comment_at")
    private LocalDateTime lastCommentAt;
    
    /**
     * 创建时间
     */
    @TableField(value = "created_at", fill = FieldFill.INSERT)
    private LocalDateTime createdTime;
    
    /**
     * 更新时间
     */
    @TableField(value = "updated_at", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedTime;
    
    // ==================== 非持久化字段 ====================
    
    /**
     * 当前用户是否已点赞（非持久化字段）
     */
    @TableField(exist = false)
    private Boolean isLiked = false;
    
    /**
     * 当前用户是否已收藏（非持久化字段）
     */
    @TableField(exist = false)
    private Boolean isCollected = false;
    
    /**
     * 当前用户是否已关注作者（非持久化字段）
     */
    @TableField(exist = false)
    private Boolean isFollowed = false;
    
    /**
     * 作者用户名（非持久化字段）
     */
    @TableField(exist = false)
    private String authorName;
    
    /**
     * 作者头像（非持久化字段）
     */
    @TableField(exist = false)
    private String authorAvatar;
    
    /**
     * 分类名称（非持久化字段）
     */
    @TableField(exist = false)
    private String categoryName;
    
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
     * 作者身份类型（统一显示字段，非持久化）
     */
    @TableField(exist = false)
    private String authorIdentityType;
    

} 