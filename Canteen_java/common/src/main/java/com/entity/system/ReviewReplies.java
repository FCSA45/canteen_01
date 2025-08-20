package com.entity.system;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 评价回复表
 * @TableName review_replies
 */
@TableName(value ="review_replies")
@Data
public class ReviewReplies {
    /**
     * 
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 评价ID
     */
    private Long reviewId;

    /**
     * 回复用户ID（关联campus_users表）
     */
    private Long userId;

    /**
     * 父回复ID
     */
    private Long parentId;

    /**
     * 回复内容
     */
    private String content;

    /**
     * 状态：normal, hidden, deleted
     */
    private String status;

    /**
     * 
     */
    private LocalDateTime createdAt;

    /**
     * 
     */
    private LocalDateTime updatedAt;
} 