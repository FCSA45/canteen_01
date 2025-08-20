package com.example.demo03.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 用户银行卡实体类
 */
@Data
@TableName("user_bank_cards")
public class UserBankCard implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 银行卡ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 银行名称
     */
    private String bankName;

    /**
     * 银行代码
     */
    private String bankCode;

    /**
     * 银行卡号(加密)
     */
    private String cardNumber;

    /**
     * 银行卡号(脱敏)
     */
    private String cardNumberMask;

    /**
     * 持卡人姓名
     */
    private String cardHolder;

    /**
     * 卡类型 debit-储蓄卡 credit-信用卡
     */
    private String cardType;

    /**
     * 预留手机号
     */
    private String phone;

    /**
     * 身份证号
     */
    private String idCard;

    /**
     * 是否默认
     */
    private Boolean isDefault;

    /**
     * 状态 1-正常 2-禁用
     */
    private Boolean status;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;
} 