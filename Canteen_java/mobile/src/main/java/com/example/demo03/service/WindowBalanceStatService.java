package com.example.demo03.service;

import com.example.demo03.dto.WindowBalanceStats;
import com.result.Result;

import java.math.BigDecimal;

/**
 * 窗口余额统计服务接口
 */
public interface WindowBalanceStatService {
    
    /**
     * 获取窗口余额统计信息
     * @param windowId 窗口ID
     * @return 余额统计信息
     */
    Result<WindowBalanceStats> getBalanceStats(Long windowId);
    
    /**
     * 获取窗口今日收入
     * @param windowId 窗口ID
     * @return 今日收入
     */
    Result<BigDecimal> getTodayIncome(Long windowId);
    
    /**
     * 获取窗口本月收入
     * @param windowId 窗口ID
     * @return 本月收入
     */
    Result<BigDecimal> getMonthIncome(Long windowId);
    
    /**
     * 刷新窗口余额统计数据
     * @param windowId 窗口ID
     * @return 操作结果
     */
    Result<String> refreshBalanceStats(Long windowId);
    
    /**
     * 获取窗口收入趋势数据
     * @param windowId 窗口ID
     * @param days 天数
     * @return 收入趋势数据
     */
    Result<Object> getIncomeTrend(Long windowId, Integer days);
} 