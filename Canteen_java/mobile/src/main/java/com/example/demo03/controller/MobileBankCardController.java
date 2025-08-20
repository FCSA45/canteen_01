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
 * Mobile端窗口银行卡控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/mobile/window-bank-card")
public class MobileBankCardController {

    @Autowired
    private WindowBankCardService windowBankCardService;
    
    /**
     * 获取窗口银行卡/支付账户列表
     * @param windowId 窗口ID
     * @return 银行卡列表
     */
    @GetMapping("/list")
    public Result<List<WindowBankCard>> getBankCards(@RequestParam Long windowId) {
        log.info("获取窗口银行卡列表，窗口ID：{}", windowId);
        return windowBankCardService.getWindowBankCards(windowId);
    }
    
    /**
     * 添加银行卡
     * @param bankCard 银行卡信息
     * @return 添加结果
     */
    @PostMapping("/add-bank")
    public Result<WindowBankCard> addBankCard(@RequestBody @Valid WindowBankCard bankCard) {
        log.info("添加银行卡，参数：{}", bankCard);
        return windowBankCardService.addBankCard(bankCard);
    }
    
    /**
     * 添加支付宝账户
     * @param windowId 窗口ID
     * @param alipayAccount 支付宝账号
     * @param realName 真实姓名
     * @return 添加结果
     */
    @PostMapping("/add-alipay")
    public Result<WindowBankCard> addAlipayAccount(
            @RequestParam Long windowId,
            @RequestParam String alipayAccount,
            @RequestParam String realName) {
        
        log.info("添加支付宝账户，窗口ID：{}，支付宝账号：{}，真实姓名：{}", windowId, alipayAccount, realName);
        return windowBankCardService.addAlipayAccount(windowId, alipayAccount, realName);
    }
    
    /**
     * 添加微信账户
     * @param windowId 窗口ID
     * @param wechatOpenId 微信OpenId
     * @param realName 真实姓名
     * @return 添加结果
     */
    @PostMapping("/add-wechat")
    public Result<WindowBankCard> addWechatAccount(
            @RequestParam Long windowId,
            @RequestParam String wechatOpenId,
            @RequestParam String realName) {
        
        log.info("添加微信账户，窗口ID：{}，微信OpenId：{}，真实姓名：{}", windowId, wechatOpenId, realName);
        return windowBankCardService.addWechatAccount(windowId, wechatOpenId, realName);
    }
    
    /**
     * 设置默认银行卡
     * @param cardId 银行卡ID
     * @return 是否成功
     */
    @PutMapping("/set-default/{cardId}")
    public Result<Boolean> setDefaultBankCard(@PathVariable Long cardId) {
        log.info("设置默认银行卡，银行卡ID：{}", cardId);
        // 这里需要从当前用户信息获取windowId，暂时先不传
        return windowBankCardService.setDefaultBankCard(null, cardId);
    }
    
    /**
     * 删除银行卡
     * @param cardId 银行卡ID
     * @return 是否成功
     */
    @DeleteMapping("/delete/{cardId}")
    public Result<Boolean> deleteBankCard(@PathVariable Long cardId) {
        log.info("删除银行卡，银行卡ID：{}", cardId);
        // 这里需要从当前用户信息获取windowId，暂时先不传
        return windowBankCardService.deleteBankCard(null, cardId);
    }
} 