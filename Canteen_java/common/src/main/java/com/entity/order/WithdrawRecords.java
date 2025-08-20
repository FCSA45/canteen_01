package com.entity.order;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 提现记录表
 * @TableName withdraw_records
 */
@TableName(value ="withdraw_records")
@Data
public class WithdrawRecords {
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
     * 提现单号
     */
    private String withdrawNo;

    /**
     * 提现金额
     */
    private BigDecimal amount;

    /**
     * 手续费
     */
    private BigDecimal fee;

    /**
     * 实际到账金额
     */
    private BigDecimal actualAmount;

    /**
     * 银行卡ID
     */
    private Long bankCardId;

    /**
     * 银行名称
     */
    private String bankName;

    /**
     * 银行账号
     */
    private String bankAccount;

    /**
     * 开户姓名
     */
    private String accountName;

    /**
     * 状态：pending, processing, completed, rejected, cancelled
     */
    private String status;

    /**
     * 备注
     */
    private String remark;

    /**
     * 处理时间
     */
    private Date processedAt;

    /**
     * 完成时间
     */
    private Date completedAt;

    /**
     * 
     */
    private Date createdAt;

    /**
     * 
     */
    private Date updatedAt;
} 