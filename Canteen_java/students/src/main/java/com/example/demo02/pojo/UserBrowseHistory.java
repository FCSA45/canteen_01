package com.example.demo02.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/**
 * 浏览历史表
 * @TableName user_browse_history
 */
@TableName(value ="user_browse_history")
@Data
public class UserBrowseHistory {
    /**
     * 
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 菜品ID
     */
    private Long dishId;

    /**
     * 浏览次数
     */
    private Integer browseCount;

    /**
     * 最后浏览时间
     */
    private Date lastBrowseAt;

    /**
     * 
     */
    private Date createdAt;

    /**
     * 
     */
    private Date updatedAt;
} 