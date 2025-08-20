package com.example.demo03.task;


import com.example.demo03.service.WindowDailyIncomeService;
import com.result.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

/**
 * 窗口每日收入同步任务
 */
@Slf4j
@Component
public class WindowDailyIncomeSyncTask {

    @Autowired
    private WindowDailyIncomeService windowDailyIncomeService;

    /**
     * 每天凌晨1点执行，同步前一天的收入数据
     */
    @Scheduled(cron = "0 0 1 * * ?")
    public void syncDailyIncome() {
        log.info("开始执行窗口每日收入同步任务...");
        LocalDate yesterday = LocalDate.now().minusDays(1);
        
        try {
            Result<Boolean> result = windowDailyIncomeService.syncDailyIncome(yesterday);
            if (result.isSuccess()) {
                log.info("窗口每日收入同步任务执行成功，日期：{}", yesterday);
            } else {
                log.error("窗口每日收入同步任务执行失败，日期：{}，原因：{}", yesterday, result.getMessage());
            }
        } catch (Exception e) {
            log.error("窗口每日收入同步任务异常，日期：{}", yesterday, e);
        }
    }

    /**
     * 每月1号凌晨2点执行，重新同步上个月的所有日期数据（修复可能的数据缺失）
     */
    @Scheduled(cron = "0 0 2 1 * ?")
    public void syncMonthlyIncome() {
        log.info("开始执行窗口月度收入同步任务...");
        
        // 获取上个月的起始日期和结束日期
        LocalDate now = LocalDate.now();
        LocalDate lastMonth = now.minusMonths(1);
        LocalDate startDate = lastMonth.withDayOfMonth(1);
        LocalDate endDate = lastMonth.withDayOfMonth(lastMonth.lengthOfMonth());
        
        log.info("同步月度数据范围：{} 至 {}", startDate, endDate);
        
        // 逐天同步
        for (LocalDate date = startDate; !date.isAfter(endDate); date = date.plusDays(1)) {
            try {
                Result<Boolean> result = windowDailyIncomeService.syncDailyIncome(date);
                if (result.isSuccess()) {
                    log.info("窗口每日收入同步成功，日期：{}", date);
                } else {
                    log.error("窗口每日收入同步失败，日期：{}，原因：{}", date, result.getMessage());
                }
            } catch (Exception e) {
                log.error("窗口每日收入同步异常，日期：{}", date, e);
            }
        }
        
        log.info("窗口月度收入同步任务完成");
    }
} 