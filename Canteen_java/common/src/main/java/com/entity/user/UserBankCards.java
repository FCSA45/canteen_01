package com.entity.user;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/**
 * 银行卡表
 * @TableName user_bank_cards
 */
@TableName(value ="user_bank_cards")
@Data
public class UserBankCards {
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
    private Integer isDefault;

    /**
     * 状态 1-正常 2-禁用
     */
    private Integer status;

    /**
     * 
     */
    private Date createdAt;

    /**
     * 
     */
    private Date updatedAt;
} 