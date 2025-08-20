package com.example.demo03.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.demo03.dto.WindowWithdrawApplyDTO;
import com.example.demo03.entity.WindowBankCard;
import com.example.demo03.entity.WindowWithdrawRecord;
import com.example.demo03.service.WindowBankCardService;
import com.example.demo03.service.WindowWithdrawService;
import com.result.Result;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 窗口提现控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/withdraw")
public class WithdrawController {

    @Autowired
    private WindowWithdrawService windowWithdrawService;
    
    @Autowired
    private WindowBankCardService windowBankCardService;
    
    /**
     * 获取窗口的提现信息汇总（余额、提现次数等）
     * @param windowId 窗口ID
     * @return 提现信息
     */
    @GetMapping("/info")
    public Result<Map<String, Object>> getWithdrawInfo(@RequestParam Long windowId) {
        return windowWithdrawService.getWithdrawInfo(windowId);
    }
    
    /**
     * 申请提现
     * @param applyDTO 提现申请DTO
     * @return 提现记录ID
     */
    @PostMapping("/apply")
    public Result<Long> applyWithdraw(@RequestBody @Valid WindowWithdrawApplyDTO applyDTO) {
        return windowWithdrawService.applyWithdraw(applyDTO);
    }
    
    /**
     * 分页查询窗口提现记录
     * @param windowId 窗口ID
     * @param status 状态（可选）
     * @param startDate 开始日期（可选）
     * @param endDate 结束日期（可选）
     * @param pageNum 页码，默认1
     * @param pageSize 页大小，默认10
     * @return 提现记录分页数据
     */
    @GetMapping("/records")
    public Result<Page<WindowWithdrawRecord>> getWithdrawRecords(
            @RequestParam Long windowId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startDate,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endDate,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        
        return windowWithdrawService.getWithdrawRecords(windowId, status, startDate, endDate, pageNum, pageSize);
    }
    
    /**
     * 获取窗口最近的提现记录
     * @param windowId 窗口ID
     * @param limit 记录数量限制，默认5条
     * @return 提现记录列表
     */
    @GetMapping("/recent")
    public Result<List<WindowWithdrawRecord>> getRecentWithdrawRecords(
            @RequestParam Long windowId,
            @RequestParam(defaultValue = "5") Integer limit) {
        
        return windowWithdrawService.getRecentWithdrawRecords(windowId, limit);
    }
    
    /**
     * 取消提现申请
     * @param windowId 窗口ID
     * @param withdrawId 提现记录ID
     * @return 是否成功
     */
    @PostMapping("/cancel")
    public Result<Boolean> cancelWithdraw(
            @RequestParam Long windowId,
            @RequestParam Long withdrawId) {
        
        return windowWithdrawService.cancelWithdraw(windowId, withdrawId);
    }
    
    /**
     * 获取窗口银行卡/支付账户列表
     * @param windowId 窗口ID
     * @return 银行卡列表
     */
    @GetMapping("/bank-cards")
    public Result<List<WindowBankCard>> getBankCards(@RequestParam Long windowId) {
        return windowBankCardService.getWindowBankCards(windowId);
    }
    
    /**
     * 添加银行卡
     * @param bankCard 银行卡信息
     * @return 添加结果
     */
    @PostMapping("/bank-cards")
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
    @PostMapping("/bank-cards/alipay")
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
    @PostMapping("/bank-cards/wechat")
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
    @PutMapping("/bank-cards/default")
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
    @DeleteMapping("/bank-cards/{cardId}")
    public Result<Boolean> deleteBankCard(
            @RequestParam Long windowId,
            @PathVariable Long cardId) {
        
        return windowBankCardService.deleteBankCard(windowId, cardId);
    }
} 