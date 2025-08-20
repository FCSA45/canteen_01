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
 * 社区点赞实体类
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("community_like")
@Schema(description = "社区点赞")
public class CommunityLike {

    @TableId(value = "id", type = IdType.AUTO)
    @Schema(description = "点赞ID")
    private Long id;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "帖子ID（点赞帖子时使用）")
    private Long postId;

    @Schema(description = "评论ID（点赞评论时使用）")
    private Long commentId;

    @Schema(description = "是否激活")
    private Boolean isActive;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "创建时间")
    private LocalDateTime createdAt;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "更新时间")
    private LocalDateTime updatedAt;
}