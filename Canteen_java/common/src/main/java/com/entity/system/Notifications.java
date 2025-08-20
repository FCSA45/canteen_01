package com.entity.system;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/**
 * 通知表 - 支持多餐厅分类
 * @TableName notifications
 */
@TableName(value ="notifications")
@Data
public class Notifications {
    /**
     * 
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 用户ID，为空表示系统广播
     */
    private Long userId;

    /**
     * 用户类型：campus, admin, window_staff
     */
    private String userType;

    /**
     * 餐厅ID，为空表示全局通知，不为空表示特定餐厅通知
     */
    private Long restaurantId;

    /**
     * 类型：order, system, promotion, review
     */
    private String type;

    /**
     * 标题
     */
    private String title;

    /**
     * 内容
     */
    private String content;

    /**
     * 附加数据
     */
    private Object data;

    /**
     * 图片
     */
    private String image;

    /**
     * 跳转类型：order, dish, canteen
     */
    private String linkType;

    /**
     * 跳转ID
     */
    private Long linkId;

    /**
     * 优先级：1-低，2-中，3-高
     */
    private Integer priority;

    /**
     * 状态：draft, published, archived
     */
    private String status;

    /**
     * 是否已读
     */
    private Integer isRead;

    /**
     * 发送时间
     */
    private Date sendTime;

    /**
     * 阅读时间
     */
    private Date readTime;

    /**
     * 
     */
    private Date createdAt;
} 