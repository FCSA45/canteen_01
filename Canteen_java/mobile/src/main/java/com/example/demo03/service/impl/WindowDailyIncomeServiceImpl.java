package com.example.demo03.service.impl;

import com.example.demo03.entity.WindowDailyIncome;
import com.example.demo03.mapper.WindowDailyIncomeMapper;
import com.example.demo03.service.WindowDailyIncomeService;
import com.result.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 窗口每日收入服务实现类
 */
@Slf4j
@Service
public class WindowDailyIncomeServiceImpl implements WindowDailyIncomeService {

    @Autowired
    private WindowDailyIncomeMapper windowDailyIncomeMapper;

    @Override
    public Result<WindowDailyIncome> getDailyIncome(Long windowId, LocalDate date) {
        try {
            log.info("获取窗口每日收入，窗口ID: {}, 日期: {}", windowId, date);
            
            if (windowId == null) {
                return Result.error("窗口ID不能为空");
            }
            
            if (date == null) {
                date = LocalDate.now();
            }
            
            WindowDailyIncome income = windowDailyIncomeMapper.selectByWindowIdAndDate(windowId, date);
            
            if (income == null) {
                log.info("未找到窗口每日收入记录，窗口ID: {}, 日期: {}", windowId, date);
                return Result.success(null, "未找到收入记录");
            }
            
            return Result.success(income, "获取成功");
        } catch (Exception e) {
            log.error("获取窗口每日收入异常，窗口ID: {}, 日期: {}", windowId, date, e);
            return Result.error("获取窗口每日收入失败: " + e.getMessage());
        }
    }

    @Override
    public Result<List<WindowDailyIncome>> getIncomeRange(Long windowId, LocalDate startDate, LocalDate endDate) {
        try {
            log.info("获取窗口收入范围，窗口ID: {}, 开始日期: {}, 结束日期: {}", windowId, startDate, endDate);
            
            if (windowId == null) {
                return Result.error("窗口ID不能为空");
            }
            
            if (startDate == null || endDate == null) {
                return Result.error("开始日期和结束日期不能为空");
            }
            
            List<WindowDailyIncome> incomeList = windowDailyIncomeMapper.selectByWindowIdAndDateRange(
                    windowId, startDate, endDate);
            
            return Result.success(incomeList, "获取成功");
        } catch (Exception e) {
            log.error("获取窗口收入范围异常，窗口ID: {}, 开始日期: {}, 结束日期: {}", 
                    windowId, startDate, endDate, e);
            return Result.error("获取窗口收入范围失败: " + e.getMessage());
        }
    }

    @Override
    public Result<BigDecimal> getCurrentMonthIncome(Long windowId) {
        try {
            log.info("获取窗口当月收入，窗口ID: {}", windowId);
            
            if (windowId == null) {
                return Result.error("窗口ID不能为空");
            }
            
            LocalDate now = LocalDate.now();
            int year = now.getYear();
            int month = now.getMonthValue();
            
            BigDecimal monthlyIncome = windowDailyIncomeMapper.sumMonthlyIncome(windowId, year, month);
            
            log.info("窗口当月收入，窗口ID: {}, 收入: {}", windowId, monthlyIncome);
            return Result.success(monthlyIncome, "获取成功");
        } catch (Exception e) {
            log.error("获取窗口当月收入异常，窗口ID: {}", windowId, e);
            return Result.error("获取窗口当月收入失败: " + e.getMessage());
        }
    }

    @Override
    public Result<BigDecimal> getMonthlyIncome(Long windowId, Integer year, Integer month) {
        try {
            log.info("获取窗口月度收入，窗口ID: {}, 年份: {}, 月份: {}", windowId, year, month);
            
            if (windowId == null) {
                return Result.error("窗口ID不能为空");
            }
            
            if (year == null || month == null) {
                return Result.error("年份和月份不能为空");
            }
            
            BigDecimal monthlyIncome = windowDailyIncomeMapper.sumMonthlyIncome(windowId, year, month);
            
            log.info("窗口月度收入，窗口ID: {}, 年份: {}, 月份: {}, 收入: {}", 
                    windowId, year, month, monthlyIncome);
            return Result.success(monthlyIncome, "获取成功");
        } catch (Exception e) {
            log.error("获取窗口月度收入异常，窗口ID: {}, 年份: {}, 月份: {}", 
                    windowId, year, month, e);
            return Result.error("获取窗口月度收入失败: " + e.getMessage());
        }
    }

    @Override
    public Result<Map<String, Object>> getIncomeSummary(Long windowId, LocalDate startDate, LocalDate endDate) {
        try {
            log.info("获取窗口收入汇总，窗口ID: {}, 开始日期: {}, 结束日期: {}", 
                    windowId, startDate, endDate);
            
            if (windowId == null) {
                return Result.error("窗口ID不能为空");
            }
            
            if (startDate == null || endDate == null) {
                return Result.error("开始日期和结束日期不能为空");
            }
            
            Map<String, Object> summary = windowDailyIncomeMapper.getIncomeSummary(
                    windowId, startDate, endDate);
            
            if (summary == null || summary.isEmpty()) {
                log.info("未找到窗口收入汇总数据，窗口ID: {}, 开始日期: {}, 结束日期: {}", 
                        windowId, startDate, endDate);
                
                // 返回一个空的汇总数据结构
                Map<String, Object> emptySummary = new HashMap<>();
                emptySummary.put("start_date", startDate);
                emptySummary.put("end_date", endDate);
                emptySummary.put("total_income", BigDecimal.ZERO);
                emptySummary.put("order_income", BigDecimal.ZERO);
                emptySummary.put("other_income", BigDecimal.ZERO);
                emptySummary.put("total_orders", 0);
                emptySummary.put("avg_order_amount", BigDecimal.ZERO);
                emptySummary.put("days_count", 0);
                
                return Result.success(emptySummary, "未找到收入汇总数据");
            }
            
            return Result.success(summary, "获取成功");
        } catch (Exception e) {
            log.error("获取窗口收入汇总异常，窗口ID: {}, 开始日期: {}, 结束日期: {}", 
                    windowId, startDate, endDate, e);
            return Result.error("获取窗口收入汇总失败: " + e.getMessage());
        }
    }

    @Override
    public Result<Boolean> syncDailyIncome(LocalDate date) {
        try {
            if (date == null) {
                date = LocalDate.now().minusDays(1); // 默认同步昨日数据
            }
            
            log.info("同步窗口每日收入数据，日期: {}", date);
            
            int rows = windowDailyIncomeMapper.syncFromBalanceLogs(date);
            
            log.info("同步窗口每日收入完成，日期: {}, 影响行数: {}", date, rows);
            return Result.success(true, "同步成功，影响行数: " + rows);
        } catch (Exception e) {
            log.error("同步窗口每日收入异常，日期: {}", date, e);
            return Result.error("同步窗口每日收入失败: " + e.getMessage());
        }
    }
} 