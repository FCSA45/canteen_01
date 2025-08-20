package com.entity.community;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 社区举报实体类
 * 
 * @author System
 * @since 2025-01-21
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("community_reports")
public class CommunityReport implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * 举报ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    
    /**
     * 举报人ID
     */
    @TableField("reporter_id")
    private Long reporterId;
    
    /**
     * 举报目标类型：post-帖子, comment-评论, user-用户
     */
    @TableField("target_type")
    private String targetType;
    
    /**
     * 举报目标ID
     */
    @TableField("target_id")
    private Long targetId;
    
    /**
     * 举报类型
     */
    @TableField("report_type")
    private String reportType;
    
    /**
     * 举报原因
     */
    @TableField("reason")
    private String reason;
    
    /**
     * 详细描述
     */
    @TableField("description")
    private String description;
    
    /**
     * 处理状态：pending-待处理, processing-处理中, resolved-已解决, rejected-已拒绝
     */
    @TableField("status")
    private String status;
    
    /**
     * 处理人ID
     */
    @TableField("handler_id")
    private Long handlerId;
    
    /**
     * 处理时间
     */
    @TableField("handle_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime handleTime;
    
    /**
     * 处理结果
     */
    @TableField("handle_result")
    private String handleResult;
    
    /**
     * 证据图片URLs（JSON格式）
     */
    @TableField("evidence_urls")
    private String evidenceUrls;
    
    /**
     * 创建时间
     */
    @TableField(value = "created_at", fill = FieldFill.INSERT)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;
    
    /**
     * 更新时间
     */
    @TableField(value = "updated_at", fill = FieldFill.INSERT_UPDATE)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedAt;
    
    // ==================== 扩展字段 ====================
    
    /**
     * 举报人姓名（关联查询）
     */
    @TableField(exist = false)
    private String reporterName;
    
    /**
     * 处理人姓名（关联查询）
     */
    @TableField(exist = false)
    private String handlerName;
    
    /**
     * 举报目标标题（关联查询）
     */
    @TableField(exist = false)
    private String targetTitle;
    
    /**
     * 举报目标内容（关联查询）
     */
    @TableField(exist = false)
    private String targetContent;
    
    /**
     * 证据图片URL列表（解析后）
     */
    @TableField(exist = false)
    private List<String> evidenceUrlList;
} 