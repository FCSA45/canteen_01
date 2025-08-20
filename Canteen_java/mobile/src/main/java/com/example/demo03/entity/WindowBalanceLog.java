package com.example.demo03.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 窗口余额变动日志实体类
 */
@Data
@TableName("window_balance_logs")
public class WindowBalanceLog implements Serializable {

    private static final long serialVersionUID = 1L;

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
     * 变动金额
     */
    private BigDecimal amount;

    /**
     * 类型：income-收入, withdraw-提现, freeze-冻结, unfreeze-解冻
     */
    private String type;

    /**
     * 来源
     */
    private String source;

    /**
     * 描述
     */
    private String description;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;
} 