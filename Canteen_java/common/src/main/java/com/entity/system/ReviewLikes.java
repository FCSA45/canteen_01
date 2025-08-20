package com.entity.system;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 评价点赞表
 * @TableName review_likes
 */
@TableName(value ="review_likes")
@Data
public class ReviewLikes {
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
     * 评价ID
     */
    private Long reviewId;

    /**
     * 
     */
    private LocalDateTime createdAt;
} 