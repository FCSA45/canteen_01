package com.entity.community;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 社区审核日志实体类
 * 
 * @author System
 * @since 2025-01-21
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("community_audit_logs")
public class CommunityAuditLog implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    
    /**
     * 审核目标类型
     */
    @TableField("target_type")
    private String targetType;
    
    /**
     * 审核目标ID
     */
    @TableField("target_id")
    private Long targetId;
    
    /**
     * 操作类型
     */
    @TableField("action")
    private String action;
    
    /**
     * 原状态
     */
    @TableField("old_status")
    private String oldStatus;
    
    /**
     * 新状态
     */
    @TableField("new_status")
    private String newStatus;
    
    /**
     * 操作管理员ID
     */
    @TableField("admin_id")
    private Long adminId;
    
    /**
     * 操作原因
     */
    @TableField("reason")
    private String reason;
    
    /**
     * 备注
     */
    @TableField("remark")
    private String remark;
    
    /**
     * IP地址
     */
    @TableField("ip_address")
    private String ipAddress;
    
    /**
     * 用户代理
     */
    @TableField("user_agent")
    private String userAgent;
    
    /**
     * 创建时间
     */
    @TableField("created_at")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;
    
    // ==================== 扩展字段 ====================
    
    /**
     * 管理员姓名（关联查询）
     */
    @TableField(exist = false)
    private String adminName;
    
    /**
     * 目标标题（关联查询）
     */
    @TableField(exist = false)
    private String targetTitle;
} 