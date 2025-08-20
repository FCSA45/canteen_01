package com.entity.menu;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Date;

/**
 * 菜单管理表
 * @TableName menus
 */
@TableName(value ="menus")
@Data
public class Menus {
    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 餐厅ID
     */
    @com.baomidou.mybatisplus.annotation.TableField("restaurant_id")
    private Long restaurantId;
    
    /**
     * 窗口ID
     */
    private Long windowId;
    
    /**
     * 菜单名称
     */
    private String name;

    /**
     * 菜单日期
     */
    private Date date;
    
    /**
     * 餐次：breakfast, lunch, dinner, snack
     */
    private String mealType;
    
    /**
     * 菜品列表JSON
     */
    private String dishes;

    /**
     * 菜品总数
     */
    private Integer totalDishes;
    
    /**
     * 平均价格
     */
    private BigDecimal avgPrice;

    /**
     * 模板名称
     */
    private String templateName;

    /**
     * 版本号
     */
    private String version;

    /**
     * 是否上架（活跃状态）
     */
    private Boolean isActive;

    /**
     * 显示顺序
     */
    private Integer displayOrder;

    /**
     * 状态：draft, published, archived
     */
    private String status;

    /**
     * 发布时间
     */
    private LocalDateTime publishedAt;

    /**
     * 创建人ID
     */
    private Long createdBy;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;
} 