package com.entity.user;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 余额记录表
 * @TableName user_balance_logs
 */
@TableName(value ="user_balance_logs")
@Data
public class UserBalanceLogs {
    /**
     * 
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 用户ID（关联campus_users表）
     */
    private Long userId;

    /**
     * 类型：recharge, consume, refund, withdraw, reward
     */
    private String type;

    /**
     * 金额
     */
    private BigDecimal amount;

    /**
     * 操作原因
     */
    private String reason;

    /**
     * 关联类型：order, payment, withdraw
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
     * 
     */
    private Date createdAt;
} 