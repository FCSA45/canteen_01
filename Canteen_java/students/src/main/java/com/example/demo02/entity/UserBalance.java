package com.example.demo02.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 用户余额表
 */
@TableName(value = "user_balance")
@Data
public class UserBalance {
    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 账户余额
     */
    private BigDecimal balance;

    /**
     * 冻结余额（用于预扣等场景）
     */
    private BigDecimal frozenBalance;

    /**
     * 总充值金额
     */
    private BigDecimal totalRecharge;

    /**
     * 总消费金额
     */
    private BigDecimal totalConsumption;

    /**
     * 支付密码（MD5加密）
     */
    private String paymentPassword;

    /**
     * 账户状态：normal-正常，frozen-冻结，disabled-禁用
     */
    private String status;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;

    /**
     * 更新时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updatedAt;
} 