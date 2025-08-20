package com.entity.user;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/**
 * 用户收藏表
 * @TableName user_favorites
 */
@TableName(value ="user_favorites")
@Data
public class UserFavorites {
    /**
     * 
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 用户ID（关联campus_users表）
     */
    private Long userId;

    /**
     * 收藏类型：dish, canteen, window
     */
    private String targetType;

    /**
     * 目标ID
     */
    private Long targetId;

    /**
     * 
     */
    private Date createdAt;
} 