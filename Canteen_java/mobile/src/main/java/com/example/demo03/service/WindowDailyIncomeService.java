package com.example.demo03.service;


import com.example.demo03.entity.WindowDailyIncome;
import com.result.Result;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * 窗口每日收入服务接口
 */
public interface WindowDailyIncomeService {

    /**
     * 获取窗口指定日期的收入信息
     * @param windowId 窗口ID
     * @param date 日期
     * @return 结果
     */
    Result<WindowDailyIncome> getDailyIncome(Long windowId, LocalDate date);

    /**
     * 获取窗口指定日期范围的收入信息列表
     * @param windowId 窗口ID
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 结果
     */
    Result<List<WindowDailyIncome>> getIncomeRange(Long windowId, LocalDate startDate, LocalDate endDate);

    /**
     * 获取窗口当月收入总和
     * @param windowId 窗口ID
     * @return 结果
     */
    Result<BigDecimal> getCurrentMonthIncome(Long windowId);

    /**
     * 获取窗口指定月份的收入总和
     * @param windowId 窗口ID
     * @param year 年份
     * @param month 月份
     * @return 结果
     */
    Result<BigDecimal> getMonthlyIncome(Long windowId, Integer year, Integer month);

    /**
     * 获取窗口指定日期范围内的收入统计
     * @param windowId 窗口ID
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 结果
     */
    Result<Map<String, Object>> getIncomeSummary(Long windowId, LocalDate startDate, LocalDate endDate);

    /**
     * 同步每日收入数据（从window_balance_logs到window_daily_income）
     * @param date 指定日期，为空则同步昨日数据
     * @return 结果
     */
    Result<Boolean> syncDailyIncome(LocalDate date);
} 