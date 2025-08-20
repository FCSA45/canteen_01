package com.entity.admin;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableLogic;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 管理员便签实体类
 * @TableName admin_notes
 */
@TableName(value = "admin_notes")
@Data
public class AdminNote {
    
    /**
     * 便签ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 管理员用户ID
     */
    private Long userId;

    /**
     * 用户类型：admin, window_staff
     */
    private String userType;

    /**
     * 便签标题
     */
    private String title;

    /**
     * 便签内容
     */
    private String content;

    /**
     * 便签分类：general, important, reminder, todo
     */
    private String category;

    /**
     * 优先级：1-低，2-中，3-高
     */
    private Integer priority;

    /**
     * 便签颜色
     */
    private String color;

    /**
     * 是否置顶
     */
    private Boolean isPinned;

    /**
     * 提醒时间
     */
    private LocalDateTime remindTime;

    /**
     * 是否已提醒
     */
    private Boolean isReminded;

    /**
     * 状态：active, completed, archived
     */
    private String status;

    /**
     * 完成时间
     */
    private LocalDateTime completedAt;

    /**
     * 排序
     */
    private Integer sort;

    /**
     * 标签（JSON格式）
     */
    private String tags;

    /**
     * 软删除时间
     */
    @TableLogic
    private LocalDateTime deletedAt;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;
} 