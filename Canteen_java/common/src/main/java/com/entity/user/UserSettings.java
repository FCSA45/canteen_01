package com.entity.user;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/**
 * 用户设置表
 * @TableName user_settings
 */
@TableName(value ="user_settings")
@Data
public class UserSettings {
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
     * 是否开启推送
     */
    private Integer pushEnabled;

    /**
     * 订单状态推送
     */
    private Integer orderPush;

    /**
     * 优惠活动推送
     */
    private Integer promotionPush;

    /**
     * 系统消息推送
     */
    private Integer systemPush;

    /**
     * 是否开启声音
     */
    private Integer soundEnabled;

    /**
     * 是否开启震动
     */
    private Integer vibrationEnabled;

    /**
     * 隐私设置
     */
    private Object privacySettings;

    /**
     * 语言设置
     */
    private String language;

    /**
     * 主题设置
     */
    private String theme;

    /**
     * 
     */
    private Date createdAt;

    /**
     * 
     */
    private Date updatedAt;
} 