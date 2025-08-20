package com.example.demo03.service;

import com.example.demo03.entity.WindowBankCard;
import com.result.Result;

import java.util.List;

/**
 * 窗口银行卡服务接口
 */
public interface WindowBankCardService {

    /**
     * 获取窗口的银行卡/支付账户列表
     * @param windowId 窗口ID
     * @return 银行卡/支付账户列表
     */
    Result<List<WindowBankCard>> getWindowBankCards(Long windowId);

    /**
     * 获取窗口的默认银行卡/支付账户
     * @param windowId 窗口ID
     * @return 默认银行卡/支付账户
     */
    Result<WindowBankCard> getDefaultBankCard(Long windowId);

    /**
     * 添加银行卡
     * @param bankCard 银行卡信息
     * @return 添加结果
     */
    Result<WindowBankCard> addBankCard(WindowBankCard bankCard);

    /**
     * 添加支付宝账户
     * @param windowId 窗口ID
     * @param alipayAccount 支付宝账号
     * @param realName 真实姓名
     * @return 添加结果
     */
    Result<WindowBankCard> addAlipayAccount(Long windowId, String alipayAccount, String realName);

    /**
     * 添加微信账户
     * @param windowId 窗口ID
     * @param wechatOpenId 微信OpenId
     * @param realName 真实姓名
     * @return 添加结果
     */
    Result<WindowBankCard> addWechatAccount(Long windowId, String wechatOpenId, String realName);

    /**
     * 设置默认银行卡
     * @param windowId 窗口ID
     * @param cardId 银行卡ID
     * @return 是否成功
     */
    Result<Boolean> setDefaultBankCard(Long windowId, Long cardId);

    /**
     * 删除银行卡
     * @param windowId 窗口ID
     * @param cardId 银行卡ID
     * @return 是否成功
     */
    Result<Boolean> deleteBankCard(Long windowId, Long cardId);
} 