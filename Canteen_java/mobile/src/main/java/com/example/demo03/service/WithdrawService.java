package com.example.demo03.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.demo03.entity.WithdrawRecord;
import com.result.Result;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 提现服务接口
 */
public interface WithdrawService {

    /**
     * 获取窗口提现记录，分页
     * @param windowId 窗口ID
     * @param status 状态
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @param page 页码
     * @param pageSize 每页大小
     * @return 提现记录分页结果
     */
    Result<Page<WithdrawRecord>> getWithdrawRecords(Long windowId, String status,
                                                   LocalDateTime startDate, LocalDateTime endDate,
                                                   Integer page, Integer pageSize);
    
    /**
     * 获取窗口最近的提现记录
     * @param windowId 窗口ID
     * @param limit 数量限制
     * @return 提现记录列表
     */
    Result<List<WithdrawRecord>> getRecentWithdrawRecords(Long windowId, Integer limit);
    
    /**
     * 申请提现
     * @param windowId 窗口ID
     * @param amount 提现金额
     * @param bankCardId 银行卡ID
     * @return 提现结果
     */
    Result<WithdrawRecord> applyWithdraw(Long windowId, BigDecimal amount, Long bankCardId);
    
    /**
     * 获取窗口当天剩余提现次数
     * @param windowId 窗口ID
     * @return 剩余提现次数
     */
    Result<Integer> getRemainingWithdrawalCount(Long windowId);
    
    /**
     * 获取提现详情
     * @param id 提现记录ID
     * @return 提现详情
     */
    Result<WithdrawRecord> getWithdrawDetail(Long id);
} 