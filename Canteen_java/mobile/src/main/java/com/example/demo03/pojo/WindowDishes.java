package com.example.demo03.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 窗口菜品关联表
 * @TableName window_dishes
 */
@TableName(value ="window_dishes")
@Data
public class WindowDishes {
    /**
     * 
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 窗口ID
     */
    private Long windowId;

    /**
     * 菜品ID
     */
    private Long dishId;

    /**
     * 窗口专属价格（为空则使用菜品默认价格）
     */
    private BigDecimal price;

    /**
     * 窗口库存
     */
    private Integer stock;

    /**
     * 窗口每日库存
     */
    private Integer dailyStock;

    /**
     * 在该窗口的状态
     */
    private String status;

    /**
     * 排序
     */
    private Integer sort;

    /**
     * 
     */
    private LocalDateTime createdAt;

    /**
     * 
     */
    private LocalDateTime updatedAt;
} 