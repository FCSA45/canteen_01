package com.example.demo01.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 评价数据传输对象
 * 
 * @author AI Assistant
 * @since 2024-12-19
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReviewDTO {

    /**
     * 评价ID
     */
    private Long id;

    /**
     * 用户ID
     */
    @NotNull(message = "用户ID不能为空")
    private Long userId;

    /**
     * 用户类型
     */
    @NotBlank(message = "用户类型不能为空")
    private String userType;

    /**
     * 餐厅ID
     */
    @NotNull(message = "餐厅ID不能为空")
    private Long restaurantId;

    /**
     * 窗口ID
     */
    private Long windowId;

    /**
     * 菜品ID
     */
    private Long dishId;

    /**
     * 评分
     */
    @NotNull(message = "评分不能为空")
    @Min(value = 1, message = "评分最小为1")
    @Max(value = 5, message = "评分最大为5")
    private Integer rating;

    /**
     * 评价内容
     */
    @NotBlank(message = "评价内容不能为空")
    @Size(min = 1, max = 1000, message = "评价内容长度必须在1-1000字符之间")
    private String content;

    /**
     * 评价类型
     */
    private String type;

    /**
     * 图片URL列表
     */
    private List<String> images;

    /**
     * 标签列表
     */
    private List<String> tags;

    /**
     * 状态
     */
    private String status;

    /**
     * 是否匿名
     */
    private Boolean isAnonymous;

    /**
     * 是否置顶
     */
    private Boolean isPinned;

    /**
     * 审核人ID
     */
    private Long reviewedBy;

    /**
     * 审核时间
     */
    private LocalDateTime reviewedAt;

    /**
     * 审核备注
     */
    private String reviewComment;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;

    // ==================== 关联信息 ====================

    /**
     * 用户名
     */
    private String userName;

    /**
     * 用户头像
     */
    private String userAvatar;

    /**
     * 餐厅名称
     */
    private String restaurantName;

    /**
     * 窗口名称
     */
    private String windowName;

    /**
     * 菜品名称
     */
    private String dishName;

    /**
     * 回复数量
     */
    private Integer replyCount;

    /**
     * 点赞数量
     */
    private Integer likeCount;

    /**
     * 是否已点赞
     */
    private Boolean isLiked;

    /**
     * 审核人姓名
     */
    private String reviewerName;

    // ==================== 工具方法 ====================

    /**
     * 检查是否为正面评价
     */
    public boolean isPositive() {
        return this.rating != null && this.rating >= 4;
    }

    /**
     * 检查是否为负面评价
     */
    public boolean isNegative() {
        return this.rating != null && this.rating <= 2;
    }

    /**
     * 检查是否包含图片
     */
    public boolean hasImages() {
        return this.images != null && !this.images.isEmpty();
    }

    /**
     * 检查是否包含标签
     */
    public boolean hasTags() {
        return this.tags != null && !this.tags.isEmpty();
    }

    /**
     * 获取评价状态描述
     */
    public String getStatusDescription() {
        if (this.status == null) {
            return "未知";
        }
        switch (this.status) {
            case "pending":
                return "待审核";
            case "approved":
                return "已通过";
            case "rejected":
                return "已拒绝";
            case "hidden":
                return "已隐藏";
            case "deleted":
                return "已删除";
            default:
                return "未知";
        }
    }

    /**
     * 获取评分描述
     */
    public String getRatingDescription() {
        if (this.rating == null) {
            return "未评分";
        }
        switch (this.rating) {
            case 1:
                return "非常不满意";
            case 2:
                return "不满意";
            case 3:
                return "一般";
            case 4:
                return "满意";
            case 5:
                return "非常满意";
            default:
                return "未知";
        }
    }

    /**
     * 获取图片数量
     */
    public int getImageCount() {
        return this.images != null ? this.images.size() : 0;
    }

    /**
     * 获取标签数量
     */
    public int getTagCount() {
        return this.tags != null ? this.tags.size() : 0;
    }

    /**
     * 添加标签
     */
    public void addTag(String tag) {
        if (this.tags == null) {
            this.tags = new java.util.ArrayList<>();
        }
        if (!this.tags.contains(tag)) {
            this.tags.add(tag);
        }
    }

    /**
     * 移除标签
     */
    public void removeTag(String tag) {
        if (this.tags != null) {
            this.tags.remove(tag);
        }
    }

    /**
     * 添加图片
     */
    public void addImage(String imageUrl) {
        if (this.images == null) {
            this.images = new java.util.ArrayList<>();
        }
        if (!this.images.contains(imageUrl)) {
            this.images.add(imageUrl);
        }
    }

    /**
     * 移除图片
     */
    public void removeImage(String imageUrl) {
        if (this.images != null) {
            this.images.remove(imageUrl);
        }
    }

    @Override
    public String toString() {
        return "ReviewDTO{" +
                "id=" + id +
                ", userId=" + userId +
                ", restaurantId=" + restaurantId +
                ", rating=" + rating +
                ", content='" + content + '\'' +
                ", status='" + status + '\'' +
                ", createdAt=" + createdAt +
                '}';
    }
} 