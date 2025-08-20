package com.example.demo03.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 窗口每日收入汇总实体类
 */
@Data
@TableName("window_daily_income")
public class WindowDailyIncome {
    
    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    
    /**
     * 窗口ID
     */
    private Long windowId;
    
    /**
     * 收入日期
     */
    private LocalDate incomeDate;
    
    /**
     * 当日总收入
     */
    private BigDecimal totalIncome;
    
    /**
     * 订单收入
     */
    private BigDecimal orderIncome;
    
    /**
     * 其他收入
     */
    private BigDecimal otherIncome;
    
    /**
     * 订单数量
     */
    private Integer totalOrders;
    
    /**
     * 平均订单金额
     */
    private BigDecimal avgOrderAmount;
    
    /**
     * 创建时间
     */
    private LocalDateTime createdAt;
    
    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;
}