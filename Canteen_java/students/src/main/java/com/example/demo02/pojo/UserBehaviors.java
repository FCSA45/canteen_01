package com.example.demo02.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/**
 * 用户行为记录表
 * @TableName user_behaviors
 */
@TableName(value ="user_behaviors")
@Data
public class UserBehaviors {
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
     * 行为类型：view, click, add_cart, order, favorite, search
     */
    private String action;

    /**
     * 目标类型：dish, canteen, window, category
     */
    private String targetType;

    /**
     * 目标ID
     */
    private Long targetId;

    /**
     * 上下文信息
     */
    private Object context;

    /**
     * 会话ID
     */
    private String sessionId;

    /**
     * 设备类型：mobile, web, app
     */
    private String deviceType;

    /**
     * IP地址
     */
    private String ipAddress;

    /**
     * 用户代理
     */
    private String userAgent;

    /**
     * 
     */
    private Date createdAt;
} 