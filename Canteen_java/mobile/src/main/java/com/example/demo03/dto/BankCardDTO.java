package com.example.demo03.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;


import java.io.Serializable;

/**
 * 银行卡DTO
 */
@Data
public class BankCardDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 银行卡ID
     */
    private Long id;

    /**
     * 银行名称
     */
    @NotBlank(message = "银行名称不能为空")
    private String bankName;

    /**
     * 银行代码
     */
    private String bankCode;

    /**
     * 银行卡号
     */
    @NotBlank(message = "银行卡号不能为空")
    private String cardNumber;

    /**
     * 银行卡号(脱敏)
     */
    private String cardNumberMask;

    /**
     * 持卡人姓名
     */
    @NotBlank(message = "持卡人姓名不能为空")
    private String cardHolder;

    /**
     * 卡类型 debit-储蓄卡 credit-信用卡
     */
    @NotBlank(message = "卡类型不能为空")
    private String cardType;

    /**
     * 预留手机号
     */
    @NotBlank(message = "预留手机号不能为空")
    private String phone;

    /**
     * 身份证号
     */
    private String idCard;

    /**
     * 是否默认
     */
    private Boolean isDefault;
} 