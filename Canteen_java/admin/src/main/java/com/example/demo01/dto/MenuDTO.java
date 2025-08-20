package com.example.demo01.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 菜单数据传输对象
 */
@Data
public class MenuDTO {
    
    /**
     * ID
     */
    private Long id;
    
    /**
     * 餐厅ID
     */
    private Long restaurantId;
    
    /**
     * 餐厅名称
     */
    private String restaurantName;
    
    /**
     * 窗口ID
     */
    private Long windowId;
    
    /**
     * 窗口名称
     */
    private String windowName;
    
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
     * 菜品列表
     */
    private List<DishDTO> dishes;
    
    /**
     * 菜品总数
     */
    private Integer totalDishes;
    
    /**
     * 平均价格
     */
    private BigDecimal avgPrice;
    
    /**
     * 状态：draft, published, archived
     */
    private String status;
    
    /**
     * 发布时间
     */
    private Date publishedAt;
    
    /**
     * 创建人ID
     */
    private Long createdBy;
    
    /**
     * 创建时间
     */
    private Date createdAt;
    
    /**
     * 更新时间
     */
    private Date updatedAt;
} 