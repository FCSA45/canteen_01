package com.example.demo02.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 通知系统DTO - 学生端 (支持多餐厅分类)
 * 
 * @author Admin
 * @since 2025-01-21
 */
@Data
@Schema(description = "通知信息DTO")
public class NotificationDTO implements Serializable {

    @Schema(description = "通知ID")
    private Long id;

    @Schema(description = "用户ID，为空时表示系统广播")
    private Long userId;

    @Schema(description = "用户类型：campus(学生), window_staff(窗口员工), admin(管理员), all(全部)")
    private String userType;

    @Schema(description = "餐厅ID，为空表示全局通知，不为空表示特定餐厅通知")
    private Long restaurantId;

    @Schema(description = "通知类型：order(订单), system(系统), promotion(优惠), academic(学术), social(社交), personal(个人)")
    @NotBlank(message = "通知类型不能为空")
    private String type;

    @Schema(description = "通知状态：draft(草稿), published(已发布), archived(已归档)")
    private String status;

    @Schema(description = "通知标题")
    @NotBlank(message = "通知标题不能为空")
    private String title;

    @Schema(description = "通知内容")
    @NotBlank(message = "通知内容不能为空")
    private String content;

    @Schema(description = "附加数据，JSON格式")
    private String data;

    @Schema(description = "通知图片URL")
    private String image;

    @Schema(description = "链接类型：order(订单), dish(菜品), activity(活动)")
    private String linkType;

    @Schema(description = "链接ID")
    private String linkId;

    @Schema(description = "优先级：1-低，2-中，3-高")
    @NotNull(message = "优先级不能为空")
    private Integer priority;

    @Schema(description = "是否已读：0-未读，1-已读")
    private Integer isRead;

    @Schema(description = "发送时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date sendTime;

    @Schema(description = "阅读时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date readTime;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;
} 