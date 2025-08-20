package com.example.demo03.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 窗口提现记录实体类
 */
@Data
@TableName("window_withdraw_records")
public class WindowWithdrawRecord implements Serializable {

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
     * 提现金额
     */
    private BigDecimal amount;

    /**
     * 提现状态：pending-处理中，success-成功，failed-失败
     */
    private String status;

    /**
     * 提现账户ID
     */
    private Long bankCardId;

    /**
     * 银行/支付平台信息
     */
    private String bankInfo;

    /**
     * 申请时间
     */
    private LocalDateTime createTime;

    /**
     * 完成时间
     */
    private LocalDateTime finishTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;

    /**
     * 失败原因
     */
    private String failReason;

    /**
     * 备注
     */
    private String remark;
} 