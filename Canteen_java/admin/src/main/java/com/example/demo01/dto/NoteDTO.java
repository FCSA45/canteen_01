package com.example.demo01.dto;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 便签数据传输对象
 * 
 * @author Admin
 * @since 2024-12-20
 */
@Data
@Schema(description = "便签数据传输对象")
public class NoteDTO {

    @Schema(description = "便签ID")
    private Long id;

    @Schema(description = "便签标题")
    private String title;

    @Schema(description = "便签内容", required = true)
    private String content;

    @Schema(description = "便签分类：general, important, reminder, todo")
    private String category = "general";

    @Schema(description = "优先级：1-低，2-中，3-高")
    private Integer priority = 1;

    @Schema(description = "便签颜色")
    private String color = "#409EFF";

    @Schema(description = "是否置顶")
    private Boolean isPinned = false;

    @Schema(description = "提醒时间")
    private LocalDateTime remindTime;

    @Schema(description = "状态：active, completed, archived")
    private String status = "active";

    @Schema(description = "完成时间")
    private LocalDateTime completedAt;

    @Schema(description = "排序")
    private Integer sort = 0;

    @Schema(description = "标签列表")
    private List<String> tags;

    @Schema(description = "创建时间")
    private LocalDateTime createdAt;

    @Schema(description = "更新时间")
    private LocalDateTime updatedAt;
} 