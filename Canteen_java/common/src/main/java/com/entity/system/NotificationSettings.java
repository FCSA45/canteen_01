package com.entity.system;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/**
 * 通知设置表
 * @TableName notification_settings
 */
@TableName(value ="notification_settings")
@Data
public class NotificationSettings {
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
     * 订单状态通知
     */
    private Integer orderStatus;

    /**
     * 优惠活动通知
     */
    private Integer promotion;

    /**
     * 系统消息通知
     */
    private Integer systemMessage;

    /**
     * 评价回复通知
     */
    private Integer reviewReply;

    /**
     * 新品推荐通知
     */
    private Integer newDish;

    /**
     * 余额变动通知
     */
    private Integer balanceChange;

    /**
     * 
     */
    private Date createdAt;

    /**
     * 
     */
    private Date updatedAt;
} 