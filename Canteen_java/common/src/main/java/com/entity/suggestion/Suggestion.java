package com.entity.suggestion;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.Builder;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 建议实体类（统一版本）
 * 对应数据库suggestions表
 * 
 * @author AI Assistant
 * @since 2025-01-27
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName(value = "suggestions")
public class Suggestion {

    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 用户ID
     */
    @NotNull(message = "用户ID不能为空")
    @TableField("user_id")
    private Long userId;

    /**
     * 用户类型：campus, window_staff
     */
    @TableField("user_type")
    private String userType;

    /**
     * 关联餐厅ID
     */
    @TableField("restaurant_id")
    private Long restaurantId;

    /**
     * 建议类型：service-服务，food-菜品，environment-环境，facility-设施，other-其他
     */
    @NotBlank(message = "建议类型不能为空")
    @TableField("type")
    private String type;

    /**
     * 建议标题
     */
    @NotBlank(message = "建议标题不能为空")
    @Size(max = 200, message = "建议标题长度不能超过200字符")
    @TableField("title")
    private String title;

    /**
     * 建议内容
     */
    @NotBlank(message = "建议内容不能为空")
    @TableField("content")
    private String content;

    /**
     * 联系方式
     */
    @Size(max = 100, message = "联系方式长度不能超过100字符")
    @TableField("contact_info")
    private String contactInfo;

    /**
     * 图片附件（JSON格式）
     */
    @TableField("images")
    private String images;

    /**
     * 优先级：1-低，2-中，3-高
     */
    @TableField("priority")
    private Integer priority;

    /**
     * 状态：pending-待处理，processing-处理中，resolved-已解决，rejected-已拒绝
     */
    @TableField("status")
    private String status;

    /**
     * 管理员回复
     */
    @TableField("admin_reply")
    private String adminReply;

    /**
     * 回复人ID
     */
    @TableField("replied_by")
    private Long repliedBy;

    /**
     * 回复时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField("replied_at")
    private LocalDateTime repliedAt;

    /**
     * 标签（JSON格式）
     */
    @TableField("tags")
    private String tags;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField("created_at")
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField("updated_at")
    private LocalDateTime updatedAt;

    // ==================== 额外的辅助字段（不映射到数据库） ====================

    /**
     * 用户名（关联查询）
     */
    @TableField(exist = false)
    private String username;

    /**
     * 用户头像（关联查询）
     */
    @TableField(exist = false)
    private String userAvatar;

    /**
     * 餐厅名称（关联查询）
     */
    @TableField(exist = false)
    private String restaurantName;

    /**
     * 图片列表（解析后的）
     */
    @TableField(exist = false)
    private List<String> imageList;

    /**
     * 标签列表（解析后的）
     */
    @TableField(exist = false)
    private List<String> tagList;

    /**
     * 回复人姓名（关联查询）
     */
    @TableField(exist = false)
    private String repliedByName;

    // ==================== 业务方法 ====================

    /**
     * 创建建议
     */
    public static Suggestion createSuggestion(Long userId, String userType, Long restaurantId, 
                                             String type, String title, String content, 
                                             String contactInfo, Integer priority) {
        return Suggestion.builder()
                .userId(userId)
                .userType(userType != null ? userType : "campus")
                .restaurantId(restaurantId)
                .type(type)
                .title(title)
                .content(content)
                .contactInfo(contactInfo)
                .priority(priority != null ? priority : 2)
                .status("pending")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }

    /**
     * 获取类型描述
     */
    public String getTypeDescription() {
        switch (this.type) {
            case "service": return "服务建议";
            case "food": return "菜品建议";
            case "environment": return "环境建议";
            case "facility": return "设施建议";
            case "other": return "其他建议";
            default: return "未知类型";
        }
    }

    /**
     * 获取优先级描述
     */
    public String getPriorityDescription() {
        switch (this.priority) {
            case 1: return "低优先级";
            case 2: return "中优先级";
            case 3: return "高优先级";
            default: return "未知";
        }
    }

    /**
     * 获取状态描述
     */
    public String getStatusDescription() {
        switch (this.status) {
            case "pending": return "待处理";
            case "processing": return "处理中";
            case "resolved": return "已解决";
            case "rejected": return "已拒绝";
            default: return "未知状态";
        }
    }

    /**
     * 是否已回复
     */
    public boolean hasReply() {
        return adminReply != null && !adminReply.trim().isEmpty();
    }

    /**
     * 是否已完成
     */
    public boolean isCompleted() {
        return "resolved".equals(status) || "rejected".equals(status);
    }

    /**
     * 验证建议数据
     */
    public boolean isValid() {
        return userId != null && type != null && !type.trim().isEmpty()
               && title != null && !title.trim().isEmpty()
               && content != null && !content.trim().isEmpty();
    }

    /**
     * 更新状态
     */
    public void updateStatus(String newStatus, String reply, Long adminId) {
        this.status = newStatus;
        this.adminReply = reply;
        this.repliedBy = adminId;
        this.repliedAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }
} 