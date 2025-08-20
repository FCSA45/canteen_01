package com.example.demo03.controller;

import com.example.demo03.entity.WindowBankCard;
import com.example.demo03.service.WindowBankCardService;
import com.result.Result;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 窗口银行卡控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/bank-cards")
public class BankCardController {

    @Autowired
    private WindowBankCardService windowBankCardService;

    /**
     * 获取窗口银行卡列表
     * @param windowId 窗口ID
     * @return 银行卡列表
     */
    @GetMapping("/list")
    public Result<List<WindowBankCard>> getBankCards(@RequestParam Long windowId) {
        return windowBankCardService.getWindowBankCards(windowId);
    }
    
    /**
     * 获取窗口默认银行卡
     * @param windowId 窗口ID
     * @return 默认银行卡
     */
    @GetMapping("/default")
    public Result<WindowBankCard> getDefaultBankCard(@RequestParam Long windowId) {
        return windowBankCardService.getDefaultBankCard(windowId);
    }
    
    /**
     * 添加银行卡
     * @param bankCard 银行卡信息
     * @return 银行卡ID
     */
    @PostMapping("/add")
    public Result<WindowBankCard> addBankCard(@RequestBody @Valid WindowBankCard bankCard) {
        return windowBankCardService.addBankCard(bankCard);
    }
    
    /**
     * 添加支付宝账户
     * @param windowId 窗口ID
     * @param alipayAccount 支付宝账号
     * @param realName 真实姓名
     * @return 添加结果
     */
    @PostMapping("/alipay")
    public Result<WindowBankCard> addAlipayAccount(
            @RequestParam Long windowId,
            @RequestParam String alipayAccount,
            @RequestParam String realName) {
        
        return windowBankCardService.addAlipayAccount(windowId, alipayAccount, realName);
    }
    
    /**
     * 添加微信账户
     * @param windowId 窗口ID
     * @param wechatOpenId 微信OpenId
     * @param realName 真实姓名
     * @return 添加结果
     */
    @PostMapping("/wechat")
    public Result<WindowBankCard> addWechatAccount(
            @RequestParam Long windowId,
            @RequestParam String wechatOpenId,
            @RequestParam String realName) {
        
        return windowBankCardService.addWechatAccount(windowId, wechatOpenId, realName);
    }
    
    /**
     * 设置默认银行卡
     * @param windowId 窗口ID
     * @param cardId 银行卡ID
     * @return 是否成功
     */
    @PutMapping("/default")
    public Result<Boolean> setDefaultBankCard(
            @RequestParam Long windowId,
            @RequestParam Long cardId) {
        
        return windowBankCardService.setDefaultBankCard(windowId, cardId);
    }
    
    /**
     * 删除银行卡
     * @param windowId 窗口ID
     * @param cardId 银行卡ID
     * @return 是否成功
     */
    @DeleteMapping("/{cardId}")
    public Result<Boolean> deleteBankCard(
            @RequestParam Long windowId,
            @PathVariable Long cardId) {
        
        return windowBankCardService.deleteBankCard(windowId, cardId);
    }
} 