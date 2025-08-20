package com.example.demo03.controller;

import com.result.Result;
import com.example.demo03.service.StatsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 移动端统计分析控制器
 * 为窗口阿姨端提供营业统计和数据分析功能
 *
 * @author System
 * @since 2025-01-21
 */
@Slf4j
@RestController
@RequestMapping("/api")
@Tag(name = "移动端统计分析", description = "窗口端营业统计和数据分析接口")
@CrossOrigin(origins = "*")
public class MobileStatsController {

    @Autowired
    private StatsService statsService;

    /**
     * 获取窗口日统计数据 - 兼容前端API路径
     * @param windowId 窗口ID
     * @param date 统计日期
     * @return 日统计数据
     */
    @GetMapping("/admin/windows/{windowId}/statistics/daily")
    @Operation(summary = "获取窗口日统计数据", description = "获取指定窗口指定日期的营业统计数据")
    public Result<Map<String, Object>> getWindowDailyStats(
            @Parameter(description = "窗口ID") 
            @PathVariable("windowId") Long windowId,
            @Parameter(description = "统计日期，格式：yyyy-MM-dd") 
            @RequestParam("date") String date) {
        
        try {
            log.info("获取窗口日统计数据，窗口ID: {}, 日期: {}", windowId, date);
            
            Map<String, Object> stats = statsService.getWindowDailyStats(windowId, date);
            return Result.success(stats, "获取日统计数据成功");
            
        } catch (Exception e) {
            log.error("获取窗口日统计失败，窗口ID: {}, 日期: {}", windowId, date, e);
            return Result.error("获取日统计数据失败：" + e.getMessage());
        }
    }

    /**
     * 获取窗口营业统计 - 兼容前端API路径
     * @param windowId 窗口ID
     * @return 营业统计
     */
    @GetMapping("/admin/windows/{windowId}/statistics")
    @Operation(summary = "获取窗口营业统计", description = "获取窗口的营业统计概览")
    public Result<Map<String, Object>> getWindowStats(
            @Parameter(description = "窗口ID") 
            @PathVariable("windowId") Long windowId) {
        
        try {
            log.info("获取窗口营业统计，窗口ID: {}", windowId);
            
            Map<String, Object> stats = statsService.getWindowStats(windowId);
            return Result.success(stats, "获取窗口统计成功");
            
        } catch (Exception e) {
            log.error("获取窗口营业统计失败，窗口ID: {}", windowId, e);
            return Result.error("获取窗口统计失败：" + e.getMessage());
        }
    }

    /**
     * 获取窗口周期统计数据 - 兼容前端API路径
     * @param windowId 窗口ID
     * @param period 统计周期
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 周期统计
     */
    @GetMapping("/admin/windows/{windowId}/statistics/period")
    @Operation(summary = "获取窗口周期统计", description = "获取窗口的周期统计数据")
    public Result<Map<String, Object>> getWindowPeriodStats(
            @Parameter(description = "窗口ID") 
            @PathVariable("windowId") Long windowId,
            @Parameter(description = "统计周期") 
            @RequestParam(value = "period", defaultValue = "week") String period,
            @Parameter(description = "开始日期") 
            @RequestParam(value = "startDate", required = false) String startDate,
            @Parameter(description = "结束日期") 
            @RequestParam(value = "endDate", required = false) String endDate) {
        
        try {
            log.info("获取窗口周期统计，窗口ID: {}, 周期: {}", windowId, period);
            
            Map<String, Object> stats = statsService.getWindowPeriodStats(windowId, period, startDate, endDate);
            return Result.success(stats, "获取周期统计成功");
            
        } catch (Exception e) {
            log.error("获取窗口周期统计失败，窗口ID: {}", windowId, e);
            return Result.error("获取周期统计失败：" + e.getMessage());
        }
    }

    /**
     * 获取今日统计数据
     * @param windowId 窗口ID
     * @return 今日统计
     */
    @GetMapping("/mobile/stats/today")
    @Operation(summary = "获取今日统计数据", description = "获取窗口今日的营业统计数据")
    public Result<Map<String, Object>> getTodayStats(
            @Parameter(description = "窗口ID") 
            @RequestParam("windowId") Long windowId) {
        
        try {
            log.info("获取今日统计数据，窗口ID: {}", windowId);
            
            Map<String, Object> stats = statsService.getTodayStats(windowId);
            return Result.success(stats, "获取今日统计成功");
            
        } catch (Exception e) {
            log.error("获取今日统计失败，窗口ID: {}", windowId, e);
            return Result.error("获取今日统计失败：" + e.getMessage());
        }
    }

    /**
     * 获取周期统计数据
     * @param windowId 窗口ID
     * @param period 统计周期
     * @param date 基准日期
     * @return 周期统计
     */
    @GetMapping("/mobile/stats/period")
    @Operation(summary = "获取周期统计数据", description = "获取窗口指定周期的统计数据")
    public Result<Map<String, Object>> getPeriodStats(
            @Parameter(description = "窗口ID") 
            @RequestParam("windowId") Long windowId,
            @Parameter(description = "统计周期：week, month, quarter, year") 
            @RequestParam(value = "period", defaultValue = "week") String period,
            @Parameter(description = "基准日期，格式：yyyy-MM-dd") 
            @RequestParam(value = "date", required = false) String date) {
        
        try {
            log.info("获取周期统计数据，窗口ID: {}, 周期: {}, 日期: {}", windowId, period, date);
            
            Map<String, Object> stats = statsService.getPeriodStats(windowId, period, date);
            return Result.success(stats, "获取周期统计成功");
            
        } catch (Exception e) {
            log.error("获取周期统计失败，窗口ID: {}", windowId, e);
            return Result.error("获取周期统计失败：" + e.getMessage());
        }
    }

    /**
     * 获取订单状态统计
     * @param windowId 窗口ID
     * @return 订单状态统计
     */
    @GetMapping("/mobile/stats/order-status")
    @Operation(summary = "获取订单状态统计", description = "获取窗口的订单状态分布统计")
    public Result<Map<String, Object>> getOrderStatusStats(
            @Parameter(description = "窗口ID") 
            @RequestParam("windowId") Long windowId) {
        
        try {
            log.info("获取订单状态统计，窗口ID: {}", windowId);
            
            Map<String, Object> stats = statsService.getOrderStatusStats(windowId);
            return Result.success(stats, "获取订单状态统计成功");
            
        } catch (Exception e) {
            log.error("获取订单状态统计失败，窗口ID: {}", windowId, e);
            return Result.error("获取订单状态统计失败：" + e.getMessage());
        }
    }

    /**
     * 获取热门菜品排行
     * @param windowId 窗口ID
     * @param timeRange 时间范围
     * @param limit 返回数量
     * @return 热门菜品排行
     */
    @GetMapping("/mobile/stats/hot-dishes")
    @Operation(summary = "获取热门菜品排行", description = "获取窗口的热门菜品销售排行")
    public Result<Map<String, Object>> getHotDishesRanking(
            @Parameter(description = "窗口ID") 
            @RequestParam("windowId") Long windowId,
            @Parameter(description = "时间范围：today, week, month") 
            @RequestParam(value = "timeRange", defaultValue = "today") String timeRange,
            @Parameter(description = "返回数量") 
            @RequestParam(value = "limit", defaultValue = "10") Integer limit) {
        
        try {
            log.info("获取热门菜品排行，窗口ID: {}, 时间范围: {}, 数量: {}", windowId, timeRange, limit);
            
            Map<String, Object> ranking = statsService.getHotDishesRanking(windowId, timeRange, limit);
            return Result.success(ranking, "获取热门菜品排行成功");
            
        } catch (Exception e) {
            log.error("获取热门菜品排行失败，窗口ID: {}", windowId, e);
            return Result.error("获取热门菜品排行失败：" + e.getMessage());
        }
    }

    /**
     * 获取营业趋势数据
     * @param windowId 窗口ID
     * @param type 数据类型
     * @param period 统计周期
     * @param days 天数
     * @return 趋势数据
     */
    @GetMapping("/mobile/stats/trends")
    @Operation(summary = "获取营业趋势数据", description = "获取窗口的营业趋势分析数据")
    public Result<Map<String, Object>> getTrendsData(
            @Parameter(description = "窗口ID") 
            @RequestParam("windowId") Long windowId,
            @Parameter(description = "数据类型：revenue, orders, customers") 
            @RequestParam(value = "type", defaultValue = "revenue") String type,
            @Parameter(description = "统计周期：hour, day, week") 
            @RequestParam(value = "period", defaultValue = "day") String period,
            @Parameter(description = "统计天数") 
            @RequestParam(value = "days", defaultValue = "7") Integer days) {
        
        try {
            log.info("获取营业趋势数据，窗口ID: {}, 类型: {}, 周期: {}, 天数: {}", windowId, type, period, days);
            
            Map<String, Object> trends = statsService.getTrendsData(windowId, type, period, days);
            return Result.success(trends, "获取营业趋势数据成功");
            
        } catch (Exception e) {
            log.error("获取营业趋势数据失败，窗口ID: {}", windowId, e);
            return Result.error("获取营业趋势数据失败：" + e.getMessage());
        }
    }

    /**
     * 获取业务洞察数据
     * @param windowId 窗口ID
     * @param analysisType 分析类型
     * @return 业务洞察
     */
    @GetMapping("/mobile/stats/insights")
    @Operation(summary = "获取业务洞察数据", description = "获取窗口的业务洞察和建议")
    public Result<Map<String, Object>> getBusinessInsights(
            @Parameter(description = "窗口ID") 
            @RequestParam("windowId") Long windowId,
            @Parameter(description = "分析类型：performance, recommendation, alert") 
            @RequestParam(value = "analysisType", defaultValue = "performance") String analysisType) {
        
        try {
            log.info("获取业务洞察数据，窗口ID: {}, 分析类型: {}", windowId, analysisType);
            
            Map<String, Object> insights = statsService.getBusinessInsights(windowId, analysisType);
            return Result.success(insights, "获取业务洞察成功");
            
        } catch (Exception e) {
            log.error("获取业务洞察失败，窗口ID: {}", windowId, e);
            return Result.error("获取业务洞察失败：" + e.getMessage());
        }
    }

    /**
     * 导出统计报告
     * @param request 导出请求
     * @return 导出结果
     */
    @PostMapping("/mobile/stats/export")
    @Operation(summary = "导出统计报告", description = "导出窗口的统计报告文件")
    public Result<Map<String, Object>> exportStatsReport(
            @RequestBody Map<String, Object> request) {
        
        try {
            log.info("导出统计报告，请求参数: {}", request);
            
            Map<String, Object> result = statsService.exportStatsReport(request);
            return Result.success(result, "报告导出任务已创建");
            
        } catch (Exception e) {
            log.error("导出统计报告失败", e);
            return Result.error("导出报告失败：" + e.getMessage());
        }
    }

    /**
     * 刷新统计缓存
     * @param windowId 窗口ID
     * @return 刷新结果
     */
    @PostMapping("/mobile/stats/refresh-cache")
    @Operation(summary = "刷新统计缓存", description = "刷新指定窗口的统计数据缓存")
    public Result<String> refreshStatsCache(
            @Parameter(description = "窗口ID") 
            @RequestParam("windowId") Long windowId) {
        
        try {
            log.info("刷新统计缓存，窗口ID: {}", windowId);
            
            statsService.refreshStatsCache(windowId);
            return Result.success("缓存刷新成功");
            
        } catch (Exception e) {
            log.error("刷新统计缓存失败，窗口ID: {}", windowId, e);
            return Result.error("缓存刷新失败：" + e.getMessage());
        }
    }

    /**
     * 计算并保存日统计数据
     * @param windowId 窗口ID
     * @param date 统计日期
     * @return 计算结果
     */
    @PostMapping("/mobile/stats/calculate-daily")
    @Operation(summary = "计算日统计数据", description = "计算并保存指定窗口的日统计数据")
    public Result<String> calculateDailyStats(
            @Parameter(description = "窗口ID") 
            @RequestParam("windowId") Long windowId,
            @Parameter(description = "统计日期") 
            @RequestParam("date") String date) {
        
        try {
            log.info("计算日统计数据，窗口ID: {}, 日期: {}", windowId, date);
            
            statsService.calculateAndSaveDailyStats(windowId, date);
            return Result.success("日统计数据计算完成");
            
        } catch (Exception e) {
            log.error("计算日统计数据失败，窗口ID: {}, 日期: {}", windowId, date, e);
            return Result.error("日统计数据计算失败：" + e.getMessage());
        }
    }
} 