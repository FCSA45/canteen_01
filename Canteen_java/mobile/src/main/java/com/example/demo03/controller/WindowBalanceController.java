package com.example.demo03.controller;

import com.example.demo03.dto.WindowBalanceStats;
import com.example.demo03.service.WindowBalanceService;
import com.example.demo03.service.WindowBalanceStatService;
import com.example.demo03.service.impl.WindowBalanceStatServiceImpl;
import com.result.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;

/**
 * 窗口余额管理控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/mobile/windows")
@CrossOrigin(origins = "*")
@Tag(name = "移动端窗口余额管理", description = "窗口余额统计相关接口")
public class WindowBalanceController {

    @Autowired
    private WindowBalanceService windowBalanceService;

    @Autowired
    private WindowBalanceStatService windowBalanceStatService;

    /**
     * 获取窗口余额统计信息
     * @param windowId 窗口ID
     * @return 余额统计信息
     */
    @GetMapping("/{windowId}/balance-stats")
    @Operation(summary = "获取窗口余额统计", description = "获取窗口的完整余额统计信息")
    public Result<WindowBalanceStats> getBalanceStats(
            @Parameter(description = "窗口ID") 
            @PathVariable("windowId") Long windowId) {
        
        try {
            log.info("获取窗口余额统计信息，窗口ID: {}", windowId);
            return windowBalanceStatService.getBalanceStats(windowId);
        } catch (Exception e) {
            log.error("获取窗口余额统计失败，窗口ID: {}", windowId, e);
            return Result.error("获取余额统计失败：" + e.getMessage());
        }
    }

    /**
     * 获取窗口今日收入
     * @param windowId 窗口ID
     * @return 今日收入
     */
    @GetMapping("/{windowId}/today-income")
    @Operation(summary = "获取窗口今日收入", description = "获取窗口今日的收入金额")
    public Result<BigDecimal> getTodayIncome(
            @Parameter(description = "窗口ID") 
            @PathVariable("windowId") Long windowId) {
        
        try {
            log.info("获取窗口今日收入，窗口ID: {}", windowId);
            return windowBalanceStatService.getTodayIncome(windowId);
        } catch (Exception e) {
            log.error("获取窗口今日收入失败，窗口ID: {}", windowId, e);
            return Result.error("获取今日收入失败：" + e.getMessage());
        }
    }

    /**
     * 获取窗口本月收入
     * @param windowId 窗口ID
     * @return 本月收入
     */
    @GetMapping("/{windowId}/month-income")
    @Operation(summary = "获取窗口本月收入", description = "获取窗口本月的收入金额")
    public Result<BigDecimal> getMonthIncome(
            @Parameter(description = "窗口ID") 
            @PathVariable("windowId") Long windowId) {
        
        try {
            log.info("获取窗口本月收入，窗口ID: {}", windowId);
            return windowBalanceStatService.getMonthIncome(windowId);
        } catch (Exception e) {
            log.error("获取窗口本月收入失败，窗口ID: {}", windowId, e);
            return Result.error("获取本月收入失败：" + e.getMessage());
        }
    }

    /**
     * 获取窗口余额
     * @param windowId 窗口ID
     * @return 当前余额
     */
    @GetMapping("/{windowId}/balance")
    @Operation(summary = "获取窗口余额", description = "获取窗口的当前余额")
    public Result<BigDecimal> getWindowBalance(
            @Parameter(description = "窗口ID") 
            @PathVariable("windowId") Long windowId) {
        
        try {
            log.info("获取窗口余额，窗口ID: {}", windowId);
            return windowBalanceService.getWindowBalance(windowId);
        } catch (Exception e) {
            log.error("获取窗口余额失败，窗口ID: {}", windowId, e);
            return Result.error("获取余额失败：" + e.getMessage());
        }
    }

    /**
     * 刷新窗口余额统计数据
     * @param windowId 窗口ID
     * @return 操作结果
     */
    @PostMapping("/{windowId}/balance-stats/refresh")
    @Operation(summary = "刷新余额统计数据", description = "重新计算和刷新窗口的余额统计数据")
    public Result<String> refreshBalanceStats(
            @Parameter(description = "窗口ID") 
            @PathVariable("windowId") Long windowId) {
        
        try {
            log.info("刷新窗口余额统计数据，窗口ID: {}", windowId);
            return windowBalanceStatService.refreshBalanceStats(windowId);
        } catch (Exception e) {
            log.error("刷新窗口余额统计失败，窗口ID: {}", windowId, e);
            return Result.error("刷新余额统计失败：" + e.getMessage());
        }
    }

    /**
     * 获取窗口收入趋势数据
     * @param windowId 窗口ID
     * @param days 天数，默认30天
     * @return 收入趋势数据
     */
    @GetMapping("/{windowId}/income-trend")
    @Operation(summary = "获取收入趋势", description = "获取窗口的收入趋势数据")
    public Result<Object> getIncomeTrend(
            @Parameter(description = "窗口ID") 
            @PathVariable("windowId") Long windowId,
            @Parameter(description = "统计天数") 
            @RequestParam(value = "days", defaultValue = "30") Integer days) {
        
        try {
            log.info("获取窗口收入趋势，窗口ID: {}, 天数: {}", windowId, days);
            return windowBalanceStatService.getIncomeTrend(windowId, days);
        } catch (Exception e) {
            log.error("获取窗口收入趋势失败，窗口ID: {}", windowId, e);
            return Result.error("获取收入趋势失败：" + e.getMessage());
        }
    }
    
    /**
     * 对比两种本月收入计算方式
     * @param windowId 窗口ID
     * @return 对比结果
     */
    @GetMapping("/{windowId}/month-income/compare")
    @Operation(summary = "对比本月收入计算方式", description = "对比汇总表和日志表两种本月收入计算方式，用于验证数据一致性和性能分析")
    public Result<Map<String, Object>> compareMonthIncomeCalculations(
            @Parameter(description = "窗口ID") 
            @PathVariable("windowId") Long windowId) {
        
        try {
            log.info("对比本月收入计算方式，窗口ID: {}", windowId);
            // 类型转换为具体实现类以访问对比方法
            if (windowBalanceStatService instanceof WindowBalanceStatServiceImpl) {
                WindowBalanceStatServiceImpl impl = (WindowBalanceStatServiceImpl) windowBalanceStatService;
                return impl.compareMonthIncomeCalculations(windowId);
            } else {
                return Result.error("服务实现不支持对比功能");
            }
        } catch (Exception e) {
            log.error("对比本月收入计算方式失败，窗口ID: {}", windowId, e);
            return Result.error("对比计算失败：" + e.getMessage());
        }
    }
} 