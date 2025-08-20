package com.entity.menu;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 备用菜单配置实体类
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("backup_menu_config")
public class BackupMenuConfig implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 餐厅ID
     */
    @TableField("restaurant_id")
    private Long restaurantId;

    /**
     * 窗口ID
     */
    @TableField("window_id")
    private Long windowId;

    /**
     * 菜品ID
     */
    @TableField("dish_id")
    private Long dishId;

    /**
     * 餐次类型：breakfast早餐,lunch午餐,dinner晚餐,snack小食
     */
    @TableField("meal_type")
    private String mealType;

    /**
     * 备用菜单名称
     */
    @TableField("backup_name")
    private String backupName;

    /**
     * 显示顺序
     */
    @TableField("display_order")
    private Integer displayOrder;

    /**
     * 是否激活
     */
    @TableField("is_active")
    private Boolean isActive;

    /**
     * 备用类型：manual手动,auto自动,scheduled定时
     */
    @TableField("backup_type")
    private String backupType;

    /**
     * 应用条件JSON
     */
    @TableField("apply_conditions")
    private String applyConditions;

    /**
     * 特殊价格
     */
    @TableField("special_price")
    private BigDecimal specialPrice;

    /**
     * 每日限量
     */
    @TableField("daily_limit")
    private Integer dailyLimit;

    /**
     * 优先级：数值越高优先级越高
     */
    @TableField("priority_level")
    private Integer priorityLevel;

    /**
     * 是否自动应用
     */
    @TableField("auto_apply")
    private Boolean autoApply;

    /**
     * 生效开始日期
     */
    @TableField("valid_from")
    private LocalDate validFrom;

    /**
     * 生效结束日期
     */
    @TableField("valid_to")
    private LocalDate validTo;

    /**
     * 标签
     */
    @TableField("tags")
    private String tags;

    /**
     * 备注信息
     */
    @TableField("backup_notes")
    private String backupNotes;

    /**
     * 创建人
     */
    @TableField("created_by")
    private Long createdBy;

    /**
     * 更新人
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

    // 关联字段（用于查询结果映射，不对应数据库字段）
    
    /**
     * 菜品名称
     */
    @TableField(exist = false)
    private String dishName;

    /**
     * 菜品图片
     */
    @TableField(exist = false)
    private String dishImage;

    /**
     * 菜品价格
     */
    @TableField(exist = false)
    private BigDecimal dishPrice;

    /**
     * 菜品描述
     */
    @TableField(exist = false)
    private String dishDescription;

    /**
     * 窗口名称
     */
    @TableField(exist = false)
    private String windowName;

    /**
     * 餐厅名称
     */
    @TableField(exist = false)
    private String restaurantName;
}
