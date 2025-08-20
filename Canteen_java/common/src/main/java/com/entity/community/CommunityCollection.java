package com.entity.community;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 社区收藏实体类
 * 
 * @author System
 * @since 2025-01-21
 */
@Data
@TableName("community_collections")
public class CommunityCollection {
    
    /**
     * 收藏ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 用户ID
     */
    @TableField("user_id")
    private Long userId;
    
    /**
     * 帖子ID
     */
    @TableField("post_id")
    private Long postId;
    
    /**
     * 收藏夹名称
     */
    @TableField("folder_name")
    private String folderName = "默认收藏夹";
    
    /**
     * 收藏状态：1-收藏，0-取消收藏
     */
    @TableField("status")
    private Boolean status = true;
    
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
} 