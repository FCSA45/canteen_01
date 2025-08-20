package com.entity.menu;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 菜单切换记录实体类
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("menu_switch_record")
public class MenuSwitchRecord implements Serializable {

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
     * 餐次类型
     */
    @TableField("meal_type")
    private String mealType;

    /**
     * 切换日期
     */
    @TableField("switch_date")
    private LocalDate switchDate;

    /**
     * 切换时间
     */
    @TableField("switch_time")
    private LocalDateTime switchTime;

    /**
     * 切换类型：backup_to_current,template_to_current,manual
     */
    @TableField("switch_type")
    private String switchType;

    /**
     * 来源备用菜单配置ID
     */
    @TableField("source_backup_id")
    private Long sourceBackupId;

    /**
     * 切换的菜品数量
     */
    @TableField("dishes_count")
    private Integer dishesCount;

    /**
     * 切换原因
     */
    @TableField("switch_reason")
    private String switchReason;

    /**
     * 操作员ID
     */
    @TableField("operator_id")
    private Long operatorId;

    /**
     * 操作员姓名
     */
    @TableField("operator_name")
    private String operatorName;

    /**
     * 状态：success成功,failed失败,partial部分成功
     */
    @TableField("status")
    private String status;

    /**
     * 错误信息
     */
    @TableField("error_message")
    private String errorMessage;

    /**
     * 创建时间
     */
    @TableField(value = "created_at", fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}
