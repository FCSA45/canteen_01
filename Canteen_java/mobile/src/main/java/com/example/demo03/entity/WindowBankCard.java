package com.example.demo03.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 窗口银行卡/支付账户实体类
 */
@Data
@TableName("window_bank_cards")
public class WindowBankCard implements Serializable {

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
     * 账户类型：bank-银行卡，alipay-支付宝，wechat-微信
     */
    private String accountType;

    /**
     * 开户银行/支付平台
     */
    private String bankName;

    /**
     * 银行代码
     */
    private String bankCode;

    /**
     * 账号
     */
    private String accountNumber;

    /**
     * 持卡人/账户实名
     */
    private String holderName;

    /**
     * 是否默认账户
     */
    private Boolean isDefault;

    /**
     * 图标
     */
    private String icon;

    /**
     * 账户展示名称
     */
    private String label;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;

    /**
     * 状态：0-禁用，1-启用
     */
    private Integer status;
} 