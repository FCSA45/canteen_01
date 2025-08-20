package com.example.demo01.controller;

import com.example.demo01.dto.dashboard.DashboardOverviewDTO;
import com.example.demo01.dto.dashboard.DashboardTopWindowsDTO;
import com.example.demo01.pojo.vo.DashboardOverviewVO;
import com.example.demo01.service.DashboardService;

import com.result.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Dashboard控制器
 * 提供数据看板相关的REST API接口
 *
 * @author System
 * @since 2025-06-15
 */
@Slf4j
@RestController
@RequestMapping("/admin/dashboard")
@Tag(name = "Dashboard管理", description = "数据看板相关接口")
public class DashboardController {

    @Autowired
    private DashboardService dashboardService;

    /**
     * 获取系统概览数据
     */
    @GetMapping("/overview")
    @Operation(summary = "获取系统概览数据", description = "获取包含关键指标、运营状态、趋势数据的系统概览信息")
    public Result<DashboardOverviewVO> getOverview(
            @Parameter(description = "时间范围：today, week, month") 
            @RequestParam(value = "timeRange", defaultValue = "today") String timeRange,
            @Parameter(description = "餐厅ID，可选") 
            @RequestParam(value = "restaurantId", required = false) Long restaurantId) {
        
        try {
            log.info("获取系统概览数据，时间范围: {}, 餐厅ID: {}", timeRange, restaurantId);
            
            DashboardOverviewDTO dto = new DashboardOverviewDTO();
            dto.setTimeRange(timeRange);
            dto.setRestaurantId(restaurantId);
            
            DashboardOverviewVO overview = dashboardService.getOverview(dto);
            
            log.info("系统概览数据获取成功");
            return Result.success(overview);
            
        } catch (Exception e) {
            log.error("获取系统概览数据失败", e);
            return Result.error("获取系统概览数据失败：" + e.getMessage());
        }
    }

    /**
     * 获取实时数据
     */
    @GetMapping("/realtime")
    @Operation(summary = "获取实时数据", description = "获取当前系统的实时运营数据")
    public Result<Map<String, Object>> getRealtime(
            @Parameter(description = "餐厅ID，可选") 
            @RequestParam(value = "restaurantId", required = false) Long restaurantId,
            @Parameter(description = "是否包含历史数据") 
            @RequestParam(value = "includeHistory", defaultValue = "false") Boolean includeHistory) {
        
        try {
            log.info("获取实时数据，餐厅ID: {}, 包含历史: {}", restaurantId, includeHistory);
            
            Map<String, Object> realtime = dashboardService.getRealtime(restaurantId, includeHistory);
            
            return Result.success(realtime);
            
        } catch (Exception e) {
            log.error("获取实时数据失败", e);
            return Result.error("获取实时数据失败：" + e.getMessage());
        }
    }

    /**
     * 获取营业额趋势数据
     */
    @GetMapping("/revenue-trend")
    @Operation(summary = "获取营业额趋势", description = "获取指定时间范围内的营业额趋势数据")
    public Result<Map<String, Object>> getRevenueTrend(
            @Parameter(description = "时间范围：today, week, month") 
            @RequestParam(value = "timeRange", defaultValue = "week") String timeRange,
            @Parameter(description = "开始日期，格式：yyyy-MM-dd") 
            @RequestParam(value = "startDate", required = false) String startDate,
            @Parameter(description = "结束日期，格式：yyyy-MM-dd") 
            @RequestParam(value = "endDate", required = false) String endDate,
            @Parameter(description = "餐厅ID，可选") 
            @RequestParam(value = "restaurantId", required = false) Long restaurantId,
            @Parameter(description = "分解维度：hour, day, week") 
            @RequestParam(value = "breakdown", defaultValue = "day") String breakdown) {
        
        try {
            log.info("获取营业额趋势，时间范围: {}, 餐厅ID: {}", timeRange, restaurantId);
            
            Map<String, Object> trend = dashboardService.getRevenueTrend(
                timeRange, startDate, endDate, restaurantId, breakdown);
            
            return Result.success(trend);
            
        } catch (Exception e) {
            log.error("获取营业额趋势失败", e);
            return Result.error("获取营业额趋势失败：" + e.getMessage());
        }
    }

    /**
     * 获取餐厅统计数据
     */
    @GetMapping("/canteen-stats")
    @Operation(summary = "获取餐厅统计", description = "获取各餐厅的统计对比数据")
    public Result<Map<String, Object>> getCanteenStats(
            @Parameter(description = "时间范围：today, week, month") 
            @RequestParam(value = "timeRange", defaultValue = "today") String timeRange,
            @Parameter(description = "统计指标") 
            @RequestParam(value = "metrics", required = false) String[] metrics,
            @Parameter(description = "对比模式：period, restaurant") 
            @RequestParam(value = "compareMode", defaultValue = "restaurant") String compareMode) {
        
        try {
            log.info("获取餐厅统计数据，时间范围: {}, 对比模式: {}", timeRange, compareMode);
            
            Map<String, Object> stats = dashboardService.getCanteenStats(timeRange, metrics, compareMode);
            
            return Result.success(stats);
            
        } catch (Exception e) {
            log.error("获取餐厅统计数据失败", e);
            return Result.error("获取餐厅统计数据失败：" + e.getMessage());
        }
    }

    /**
     * 获取库存总览数据
     */
    @GetMapping("/inventory-overview")
    @Operation(summary = "获取库存总览", description = "获取库存管理的总览数据")
    public Result<Map<String, Object>> getInventoryOverview(
            @Parameter(description = "餐厅ID，可选") 
            @RequestParam(value = "restaurantId", required = false) Long restaurantId) {
        
        try {
            log.info("获取库存总览数据，餐厅ID: {}", restaurantId);
            
            Map<String, Object> inventory = dashboardService.getInventoryOverview(restaurantId);
            
            return Result.success(inventory);
            
        } catch (Exception e) {
            log.error("获取库存总览数据失败", e);
            return Result.error("获取库存总览数据失败：" + e.getMessage());
        }
    }

    /**
     * 获取库存预警信息
     */
    @GetMapping("/inventory-alerts")
    @Operation(summary = "获取库存预警", description = "获取库存预警信息列表")
    public Result<Map<String, Object>> getInventoryAlerts(
            @Parameter(description = "餐厅ID，可选") 
            @RequestParam(value = "restaurantId", required = false) Long restaurantId) {
        
        try {
            log.info("获取库存预警信息，餐厅ID: {}", restaurantId);
            
            Map<String, Object> alerts = dashboardService.getInventoryAlerts(restaurantId);
            
            return Result.success(alerts);
            
        } catch (Exception e) {
            log.error("获取库存预警信息失败", e);
            return Result.error("获取库存预警信息失败：" + e.getMessage());
        }
    }

    /**
     * 获取层级数据
     */
    @GetMapping("/hierarchy")
    @Operation(summary = "获取层级数据", description = "获取餐厅、楼层、窗口的层级结构")
    public Result<Map<String, Object>> getHierarchy(
            @Parameter(description = "餐厅ID") @RequestParam(required = false) Long restaurantId) {
        try {
            Map<String, Object> data = dashboardService.getHierarchy(restaurantId);
            return Result.success(data);
        } catch (Exception e) {
            log.error("获取层级数据失败", e);
            return Result.error("获取层级数据失败");
        }
    }

    /**
     * 获取监控图表数据
     */
    @GetMapping("/monitor-charts")
    @Operation(summary = "获取监控图表数据", description = "获取实时订单流水、系统负载、库存预警等监控数据")
    public Result<Map<String, Object>> getMonitorCharts(
            @Parameter(description = "餐厅ID") @RequestParam(required = false) Long restaurantId) {
        try {
            Map<String, Object> data = dashboardService.getMonitorChartData(restaurantId);
            return Result.success(data);
        } catch (Exception e) {
            log.error("获取监控图表数据失败", e);
            return Result.error("获取监控图表数据失败");
        }
    }

    @GetMapping("/top-windows")
    @Operation(summary = "获取热门窗口", description = "获取热门窗口排行榜")
    public Result getTopWindows(
            @RequestParam(value = "timeRange", defaultValue = "today") String timeRange,
            @RequestParam(value = "sortBy", defaultValue = "revenue") String sortBy,
            @RequestParam(value = "limit", defaultValue = "10") Integer limit,
            @RequestParam(value = "restaurantId", required = false) Long restaurantId) {
        DashboardTopWindowsDTO dto = new DashboardTopWindowsDTO();
        dto.setTimeRange(timeRange);
        dto.setRankBy(sortBy);
        dto.setLimit(limit);
        dto.setRestaurantId(restaurantId);
        return Result.success(dashboardService.getTopWindows(dto));
    }
} 