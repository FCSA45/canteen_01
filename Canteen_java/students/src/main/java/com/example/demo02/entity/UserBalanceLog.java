package com.example.demo02.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 用户余额变动日志表
 */
@TableName(value = "user_balance_logs")
@Data
public class UserBalanceLog {
    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 用户ID（关联campus_users表）
     */
    private Long userId;

    /**
     * 类型：recharge, payment, refund, freeze, unfreeze
     */
    private String type;

    /**
     * 变动金额
     */
    private BigDecimal amount;

    /**
     * 操作原因
     */
    private String reason;

    /**
     * 关联类型：order, top_up, withdraw, penalty
     */
    private String relatedType;

    /**
     * 关联ID
     */
    private Long relatedId;

    /**
     * 操作前余额
     */
    private BigDecimal balanceBefore;

    /**
     * 操作后余额
     */
    private BigDecimal balanceAfter;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;
} 