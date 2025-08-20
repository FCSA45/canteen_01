package com.entity.community;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 社区点赞实体类
 * 
 * @author System
 * @since 2025-01-21
 */
@Data
@TableName("community_likes")
public class CommunityLike {
    
    /**
     * 点赞ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 用户ID
     */
    @TableField("user_id")
    private Long userId;
    
    /**
     * 点赞目标类型：post-帖子，comment-评论
     */
    @TableField("target_type")
    private String targetType;
    
    /**
     * 目标ID
     */
    @TableField("target_id")
    private Long targetId;
    
    /**
     * 点赞状态：1-点赞，0-取消点赞
     */
    @TableField("status")
    private Boolean status = true;
    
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
} 