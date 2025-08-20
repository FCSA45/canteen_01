package com.example.demo01.pojo;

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

/**
 * 敏感词实体类
 * 对应数据库sensitive_words表
 * 
 * @author AI Assistant
 * @since 2024-12-19
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName(value = "sensitive_words")
public class SensitiveWords {

    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 敏感词
     */
    @NotBlank(message = "敏感词不能为空")
    @Size(max = 50, message = "敏感词长度不能超过50字符")
    @TableField("word")
    private String word;

    /**
     * 类型：general-通用，profanity-脏话，spam-垃圾信息
     */
    @TableField("type")
    private String type;

    /**
     * 严重程度：1-轻微，2-中等，3-严重
     */
    @TableField("severity")
    private Integer severity;

    /**
     * 处理方式：replace-替换，block-阻止，review-审核
     */
    @TableField("action")
    private String action;

    /**
     * 替换文本
     */
    @Size(max = 50, message = "替换文本长度不能超过50字符")
    @TableField("replacement")
    private String replacement;

    /**
     * 状态：1-启用，0-禁用
     */
    @TableField("status")
    private Integer status;

    /**
     * 创建人ID
     */
    @TableField("created_by")
    private Long createdBy;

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

    // ==================== 业务方法 ====================

    /**
     * 创建敏感词
     */
    public static SensitiveWords createSensitiveWord(String word, String type, Integer severity, 
                                                   String action, String replacement, Long createdBy) {
        return SensitiveWords.builder()
                .word(word)
                .type(type != null ? type : "general")
                .severity(severity != null ? severity : 1)
                .action(action != null ? action : "replace")
                .replacement(replacement != null ? replacement : "***")
                .status(1)
                .createdBy(createdBy)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }

    /**
     * 获取类型描述
     */
    public String getTypeDescription() {
        switch (this.type) {
            case "general": return "通用";
            case "profanity": return "脏话";
            case "spam": return "垃圾信息";
            default: return "未知";
        }
    }

    /**
     * 获取严重程度描述
     */
    public String getSeverityDescription() {
        switch (this.severity) {
            case 1: return "轻微";
            case 2: return "中等";
            case 3: return "严重";
            default: return "未知";
        }
    }

    /**
     * 获取处理方式描述
     */
    public String getActionDescription() {
        switch (this.action) {
            case "replace": return "替换";
            case "block": return "阻止";
            case "review": return "审核";
            default: return "未知";
        }
    }

    /**
     * 是否启用
     */
    public boolean isEnabled() {
        return status != null && status == 1;
    }

    /**
     * 验证敏感词数据
     */
    public boolean isValid() {
        return word != null && !word.trim().isEmpty() 
               && type != null && severity != null && action != null;
    }
} 