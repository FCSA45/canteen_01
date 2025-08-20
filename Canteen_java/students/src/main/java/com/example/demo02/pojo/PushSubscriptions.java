package com.example.demo02.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/**
 * 推送订阅表
 * @TableName push_subscriptions
 */
@TableName(value ="push_subscriptions")
@Data
public class PushSubscriptions {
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
     * 平台：ios, android, web
     */
    private String platform;

    /**
     * 设备令牌
     */
    private String deviceToken;

    /**
     * 设备ID
     */
    private String deviceId;

    /**
     * 设备型号
     */
    private String deviceModel;

    /**
     * APP版本
     */
    private String appVersion;

    /**
     * 是否活跃
     */
    private Integer isActive;

    /**
     * 最后使用时间
     */
    private Date lastUsedAt;

    /**
     * 
     */
    private Date createdAt;

    /**
     * 
     */
    private Date updatedAt;
} 