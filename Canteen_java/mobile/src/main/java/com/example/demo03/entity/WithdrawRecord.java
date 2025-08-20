package com.example.demo03.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 提现记录实体类
 */
@Data
@TableName("withdraw_records")
public class WithdrawRecord implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 提现记录ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 用户ID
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
     * 状态：pending-待处理, processing-处理中, completed-已完成, rejected-已拒绝, cancelled-已取消
     */
    private String status;

    /**
     * 备注
     */
    private String remark;

    /**
     * 处理时间
     */
    private LocalDateTime processedAt;

    /**
     * 完成时间
     */
    private LocalDateTime completedAt;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;
} 