package com.example.demo03.service;

import com.example.demo03.dto.BankCardDTO;

import java.util.List;

/**
 * 银行卡服务接口
 */
public interface IBankCardService {

    /**
     * 获取用户银行卡列表
     *
     * @param userId 用户ID
     * @return 银行卡列表
     */
    List<BankCardDTO> listUserBankCards(Long userId);
    
    /**
     * 添加银行卡
     *
     * @param userId 用户ID
     * @param bankCardDTO 银行卡信息
     * @return 银行卡ID
     */
    Long addBankCard(Long userId, BankCardDTO bankCardDTO);
    
    /**
     * 设置默认银行卡
     *
     * @param userId 用户ID
     * @param bankCardId 银行卡ID
     * @return 是否成功
     */
    boolean setDefaultBankCard(Long userId, Long bankCardId);
    
    /**
     * 删除银行卡
     *
     * @param userId 用户ID
     * @param bankCardId 银行卡ID
     * @return 是否成功
     */
    boolean deleteBankCard(Long userId, Long bankCardId);
    
    /**
     * 获取银行卡详情
     *
     * @param userId 用户ID
     * @param bankCardId 银行卡ID
     * @return 银行卡信息
     */
    BankCardDTO getBankCardDetail(Long userId, Long bankCardId);
} 