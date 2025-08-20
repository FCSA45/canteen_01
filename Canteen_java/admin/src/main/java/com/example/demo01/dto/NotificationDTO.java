package com.example.demo01.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 系统公告数据传输对象 - 支持多餐厅分类
 * 
 * @author Admin
 * @since 2024-12-20
 */
@Data
@Schema(description = "系统公告数据传输对象")
public class NotificationDTO {

    @Schema(description = "公告ID")
    private Long id;

    @Schema(description = "用户ID，为空表示系统广播")
    private Long userId;

    @Schema(description = "用户类型：campus, admin, window_staff")
    private String userType;

    @Schema(description = "餐厅ID，为空表示全局通知，不为空表示特定餐厅通知")
    private Long restaurantId;

    @Schema(description = "公告类型：system, maintenance, promotion, announcement")
    private String type;

    @Schema(description = "公告标题", required = true)
    private String title;

    @Schema(description = "公告内容", required = true)
    private String content;

    @Schema(description = "附加数据")
    private Object data;

    @Schema(description = "公告图片")
    private String image;

    @Schema(description = "跳转类型：order, dish, canteen, url")
    private String linkType;

    @Schema(description = "跳转ID")
    private Long linkId;

    @Schema(description = "是否已读")
    private Boolean isRead = false;

    @Schema(description = "优先级：1-低，2-中，3-高")
    private Integer priority = 1;

    @Schema(description = "状态：draft, published, archived")
    private String status = "published";

    @Schema(description = "发布时间")
    private LocalDateTime publishTime;

    @Schema(description = "过期时间")
    private LocalDateTime expireTime;

    @Schema(description = "发送时间")
    private LocalDateTime sendTime;

    @Schema(description = "阅读时间")
    private LocalDateTime readTime;

    @Schema(description = "创建时间")
    private LocalDateTime createdAt;

    @Schema(description = "更新时间")
    private LocalDateTime updatedAt;
} 