package com.entity.community;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 社区用户身份实体类
 * 
 * @author System
 * @since 2025-01-21
 */
@Data
@TableName("community_user_profiles")
public class CommunityUserProfile {
    
    /**
     * 社区身份ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 关联的真实用户ID
     */
    @TableField("user_id")
    private Long userId;
    
    /**
     * 社区昵称
     */
    @TableField("community_nickname")
    private String communityNickname;
    
    /**
     * 社区头像
     */
    @TableField("community_avatar")
    private String communityAvatar;
    
    /**
     * 社区个人简介
     */
    @TableField("bio")
    private String bio;
    
    /**
     * 个性标签（JSON格式）
     */
    @TableField("personality_tags")
    private String personalityTags;
    
    /**
     * 背景颜色
     */
    @TableField("background_color")
    private String backgroundColor = "#409eff";
    
    /**
     * 是否为默认身份
     */
    @TableField("is_default")
    private Boolean isDefault = false;
    
    /**
     * 是否激活
     */
    @TableField("is_active")
    private Boolean isActive = true;
    
    /**
     * 发帖数量
     */
    @TableField("post_count")
    private Integer postCount = 0;
    
    /**
     * 评论数量
     */
    @TableField("comment_count")
    private Integer commentCount = 0;
    
    /**
     * 收到的点赞数
     */
    @TableField("like_received_count")
    private Integer likeReceivedCount = 0;
    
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
    
    // ==================== 扩展字段（数据库中不存在） ====================
    
    /**
     * 是否为当前使用的身份
     */
    @TableField(exist = false)
    private Boolean isCurrent = false;
    
    /**
     * 真实用户信息（用于权限验证）
     */
    @TableField(exist = false)
    private String realUsername;
} 