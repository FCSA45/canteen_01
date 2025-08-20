package com.entity.menu;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 当前菜单配置实体类
 * 用于配置和管理当前上架的菜单信息
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("menu_current_config")
public class CurrentMenuConfig implements Serializable {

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
     * 配置日期
     */
    @TableField("config_date")
    private LocalDate configDate;

    /**
     * 显示顺序
     */
    @TableField("display_order")
    private Integer displayOrder;

    /**
     * 是否可用/上架
     */
    @TableField("is_available")
    private Boolean isAvailable;

    /**
     * 是否推荐
     */
    @TableField("is_recommended")
    private Boolean isRecommended;

    /**
     * 是否热销
     */
    @TableField("is_hot")
    private Boolean isHot;

    /**
     * 是否新品
     */
    @TableField("is_new")
    private Boolean isNew;

    /**
     * 特殊价格（覆盖菜品原价）
     */
    @TableField("special_price")
    private BigDecimal specialPrice;

    /**
     * 当日限量
     */
    @TableField("daily_limit")
    private Integer dailyLimit;

    /**
     * 当前库存
     */
    @TableField("current_stock")
    private Integer currentStock;

    /**
     * 售出数量
     */
    @TableField("sold_count")
    private Integer soldCount;

    /**
     * 促销信息
     */
    @TableField("promotion_info")
    private String promotionInfo;

    /**
     * 标签
     */
    @TableField("tags")
    private String tags;

    /**
     * 备注
     */
    @TableField("notes")
    private String notes;

    /**
     * 配置来源：manual手动,backup备用菜单,template模板,auto自动
     */
    @TableField("config_source")
    private String configSource;

    /**
     * 来源配置ID（如备用菜单配置ID或模板ID）
     */
    @TableField("source_config_id")
    private Long sourceConfigId;

    /**
     * 生效开始时间
     */
    @TableField("start_time")
    private LocalDateTime startTime;

    /**
     * 生效结束时间
     */
    @TableField("end_time")
    private LocalDateTime endTime;

    /**
     * 配置状态：active活跃,inactive非活跃,expired过期
     */
    @TableField("config_status")
    private String configStatus;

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
     * 菜品原价
     */
    @TableField(exist = false)
    private BigDecimal dishPrice;

    /**
     * 菜品描述
     */
    @TableField(exist = false)
    private String dishDescription;

    /**
     * 菜品分类名称
     */
    @TableField(exist = false)
    private String categoryName;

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

    /**
     * 实际售价（特殊价格优先，否则使用菜品原价）
     */
    @TableField(exist = false)
    private BigDecimal actualPrice;

    /**
     * 剩余库存
     */
    @TableField(exist = false)
    private Integer remainingStock;

    /**
     * 销售率
     */
    @TableField(exist = false)
    private BigDecimal saleRate;
}
