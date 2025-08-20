package com.example.demo03.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

/**
 * 打印模板实体类
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("print_templates")
public class PrintTemplate {
    
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    
    /**
     * 模板名称
     */
    @TableField("name")
    @NotBlank(message = "模板名称不能为空")
    @Size(max = 100, message = "模板名称长度不能超过100个字符")
    private String name;
    
    /**
     * 模板类型（order: 订单, receipt: 收据, label: 标签）
     */
    @TableField("type")
    @NotBlank(message = "模板类型不能为空")
    private String type;
    
    /**
     * 模板内容
     */
    @TableField("content")
    @NotBlank(message = "模板内容不能为空")
    private String content;
    
    /**
     * 模板描述
     */
    @TableField("description")
    private String description;
    
    /**
     * 纸张大小（A4, A5, 58mm, 80mm等）
     */
    @TableField("paper_size")
    private String paperSize;
    
    /**
     * 打印机类型（thermal: 热敏, inkjet: 喷墨, laser: 激光）
     */
    @TableField("printer_type")
    private String printerType;
    
    /**
     * 是否为默认模板
     */
    @TableField("is_default")
    private Boolean isDefault = false;
    
    /**
     * 是否启用
     */
    @TableField("is_enabled")
    private Boolean isEnabled = true;
    
    /**
     * 排序
     */
    @TableField("sort")
    private Integer sort = 0;
    
    /**
     * 所属餐厅ID（null表示全局模板）
     */
    @TableField("restaurant_id")
    private Long restaurantId;
    
    /**
     * 所属窗口ID（null表示餐厅级模板）
     */
    @TableField("window_id")
    private Long windowId;
    
    /**
     * 创建者ID
     */
    @TableField("created_by")
    private Long createdBy;
    
    /**
     * 更新者ID
     */
    @TableField("updated_by")
    private Long updatedBy;
    
    /**
     * 创建时间
     */
    @TableField(value = "created_at", fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
    
    /**
     * 更新时间
     */
    @TableField(value = "updated_at", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
    
    /**
     * 软删除时间
     */
    @TableField("deleted_at")
    @TableLogic(value = "NULL", delval = "NOW()")
    private LocalDateTime deletedAt;
} 