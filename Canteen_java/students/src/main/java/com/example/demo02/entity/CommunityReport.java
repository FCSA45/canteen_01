package com.example.demo02.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 社区举报实体类
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("community_report")
@Schema(description = "社区举报")
public class CommunityReport {

    @TableId(value = "id", type = IdType.AUTO)
    @Schema(description = "举报ID")
    private Long id;

    @Schema(description = "举报用户ID")
    private Long reporterId;

    @Schema(description = "被举报用户ID")
    private Long reportedUserId;

    @Schema(description = "帖子ID（举报帖子时使用）")
    private Long postId;

    @Schema(description = "评论ID（举报评论时使用）")
    private Long commentId;

    @Schema(description = "举报类型：spam-垃圾信息，inappropriate-不当内容，harassment-骚扰，other-其他")
    private String reportType;

    @Schema(description = "举报原因")
    private String reason;

    @Schema(description = "处理状态：pending-待处理，processed-已处理，rejected-已驳回")
    private String status;

    @Schema(description = "处理结果")
    private String result;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "创建时间")
    private LocalDateTime createdAt;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "更新时间")
    private LocalDateTime updatedAt;
}