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
 * 社区评论实体类
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("community_comment")
@Schema(description = "社区评论")
public class CommunityComment {

    @TableId(value = "id", type = IdType.AUTO)
    @Schema(description = "评论ID")
    private Long id;

    @Schema(description = "帖子ID")
    private Long postId;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "父评论ID（用于回复功能）")
    private Long parentId;

    @Schema(description = "评论内容")
    private String content;

    @Schema(description = "点赞次数")
    private Integer likeCount;

    @Schema(description = "状态：published-已发布，deleted-已删除")
    private String status;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "创建时间")
    private LocalDateTime createdAt;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "更新时间")
    private LocalDateTime updatedAt;
}