package com.example.demo01.service.impl;

import com.example.demo01.dto.dashboard.DashboardOverviewDTO;
import com.example.demo01.dto.dashboard.DashboardTrendsDTO;
import com.example.demo01.dto.dashboard.DashboardTopWindowsDTO;
import com.example.demo01.mapper.DashboardMapper;
import com.example.demo01.pojo.vo.DashboardOverviewVO;
import com.example.demo01.service.DashboardService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

/**
 * Dashboard服务实现类
 * 实现数据看板相关的业务逻辑
 *
 * @author System
 * @since 2025-06-08
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {

    private final DashboardMapper dashboardMapper;

    /**
     * 获取总览数据
     */
    @Override
    public DashboardOverviewVO getOverview(DashboardOverviewDTO dto) {
        try {
            log.info("获取系统概览数据，时间范围: {}", dto != null ? dto.getTimeRange() : "today");
            
            // 设置默认时间范围
            String timeRange = (dto != null && dto.getTimeRange() != null) ? dto.getTimeRange() : "today";
            
            DashboardOverviewVO overview = new DashboardOverviewVO();
            
            // 获取关键指标
            Map<String, Object> keyMetrics = getKeyMetrics(timeRange);
            overview.setKeyMetrics(keyMetrics);
            
            // 获取运营状态
            Map<String, Object> operationalStatus = getOperationalStatus();
            overview.setOperationalStatus(operationalStatus);
            
            // 获取趋势数据
            Map<String, Object> trends = getTrendData(timeRange);
            overview.setTrends(trends);
            
            // 获取实时数据
            Map<String, Object> realtime = getRealtimeData();
            overview.setRealtime(realtime);
            
            log.info("系统概览数据获取成功");
            return overview;
            
        } catch (Exception e) {
            log.error("获取系统概览数据失败", e);
            // 返回默认数据，确保前端不会崩溃
            return getDefaultOverview();
        }
    }

    /**
     * 获取关键指标数据
     */
    private Map<String, Object> getKeyMetrics(String timeRange) {
        Map<String, Object> keyMetrics = new HashMap<>();
        
        try {
            // 今日营业额
            Map<String, Object> totalRevenue = new HashMap<>();
            BigDecimal todayRevenue = dashboardMapper.getTodayRevenue();
            BigDecimal yesterdayRevenue = dashboardMapper.getYesterdayRevenue();
            
            totalRevenue.put("value", todayRevenue != null ? todayRevenue : BigDecimal.ZERO);
            totalRevenue.put("change", calculateChangePercentage(todayRevenue, yesterdayRevenue));
            totalRevenue.put("trend", getTrendDirection(todayRevenue, yesterdayRevenue));
            keyMetrics.put("totalRevenue", totalRevenue);
            
            // 订单总数
            Map<String, Object> totalOrders = new HashMap<>();
            Integer todayOrders = dashboardMapper.getTodayOrderCount();
            Integer yesterdayOrders = dashboardMapper.getYesterdayOrderCount();
            
            totalOrders.put("value", todayOrders != null ? todayOrders : 0);
            totalOrders.put("change", calculateChangePercentage(todayOrders, yesterdayOrders));
            totalOrders.put("trend", getTrendDirection(todayOrders, yesterdayOrders));
            keyMetrics.put("totalOrders", totalOrders);
            
            // 客流量
            Map<String, Object> totalCustomers = new HashMap<>();
            Integer todayCustomers = dashboardMapper.getTodayCustomerCount();
            Integer yesterdayCustomers = dashboardMapper.getYesterdayCustomerCount();
            
            totalCustomers.put("value", todayCustomers != null ? todayCustomers : 0);
            totalCustomers.put("change", calculateChangePercentage(todayCustomers, yesterdayCustomers));
            totalCustomers.put("trend", getTrendDirection(todayCustomers, yesterdayCustomers));
            keyMetrics.put("totalCustomers", totalCustomers);
            
            // 平均订单价值
            Map<String, Object> avgOrderValue = new HashMap<>();
            BigDecimal todayAvg = dashboardMapper.getTodayAvgOrderValue();
            BigDecimal yesterdayAvg = dashboardMapper.getYesterdayAvgOrderValue();
            
            avgOrderValue.put("value", todayAvg != null ? todayAvg : BigDecimal.ZERO);
            avgOrderValue.put("change", calculateChangePercentage(todayAvg, yesterdayAvg));
            avgOrderValue.put("trend", getTrendDirection(todayAvg, yesterdayAvg));
            keyMetrics.put("avgOrderValue", avgOrderValue);
            
        } catch (Exception e) {
            log.error("获取关键指标数据失败", e);
            // 返回默认数据
            keyMetrics = getDefaultKeyMetrics();
        }
        
        return keyMetrics;
    }

    /**
     * 获取运营状态数据
     */
    private Map<String, Object> getOperationalStatus() {
        Map<String, Object> status = new HashMap<>();
        
        try {
            // 活跃窗口数
            Integer activeWindows = dashboardMapper.getActiveWindowCount();
            status.put("activeWindows", activeWindows != null ? activeWindows : 0);
            
            // 活跃餐厅数
            Integer activeRestaurants = dashboardMapper.getActiveRestaurantCount();
            status.put("activeRestaurants", activeRestaurants != null ? activeRestaurants : 0);
            
            // 在线员工数
            Integer onlineStaff = dashboardMapper.getOnlineStaffCount();
            status.put("onlineStaff", onlineStaff != null ? onlineStaff : 0);
            
            // 系统状态
            status.put("systemStatus", "normal");
            status.put("lastUpdateTime", new Date());
            
        } catch (Exception e) {
            log.error("获取运营状态数据失败", e);
            status.put("activeWindows", 0);
            status.put("activeRestaurants", 0);
            status.put("onlineStaff", 0);
            status.put("systemStatus", "unknown");
            status.put("lastUpdateTime", new Date());
        }
        
        return status;
    }

    /**
     * 获取趋势数据
     */
    private Map<String, Object> getTrendData(String timeRange) {
        Map<String, Object> trends = new HashMap<>();
        
        try {
            // 最近7天的营业额趋势
            List<Map<String, Object>> revenueTrend = dashboardMapper.getRevenueTrend7Days();
            trends.put("revenueTrend", revenueTrend != null ? revenueTrend : new ArrayList<>());
            
            // 最近7天的订单趋势
            List<Map<String, Object>> orderTrend = dashboardMapper.getOrderTrend7Days();
            trends.put("orderTrend", orderTrend != null ? orderTrend : new ArrayList<>());
            
            // 热门窗口排行
            List<Map<String, Object>> topWindows = dashboardMapper.getTopWindows(5);
            trends.put("topWindows", topWindows != null ? topWindows : new ArrayList<>());
            
        } catch (Exception e) {
            log.error("获取趋势数据失败", e);
            trends.put("revenueTrend", new ArrayList<>());
            trends.put("orderTrend", new ArrayList<>());
            trends.put("topWindows", new ArrayList<>());
        }
        
        return trends;
    }

    /**
     * 获取实时数据
     */
    private Map<String, Object> getRealtimeData() {
        Map<String, Object> realtime = new HashMap<>();
        
        try {
            // 当前小时订单数
            Integer currentHourOrders = dashboardMapper.getCurrentHourOrderCount();
            realtime.put("currentHourOrders", currentHourOrders != null ? currentHourOrders : 0);
            
            // 待处理订单数
            Integer pendingOrders = dashboardMapper.getPendingOrderCount();
            realtime.put("pendingOrders", pendingOrders != null ? pendingOrders : 0);
            
            // 最新订单
            List<Map<String, Object>> recentOrders = dashboardMapper.getRecentOrders(5);
            realtime.put("recentOrders", recentOrders != null ? recentOrders : new ArrayList<>());
            
            // 系统负载（模拟数据）
            realtime.put("systemLoad", Math.random() * 100);
            realtime.put("memoryUsage", Math.random() * 100);
            realtime.put("cpuUsage", Math.random() * 100);
            
        } catch (Exception e) {
            log.error("获取实时数据失败", e);
            realtime.put("currentHourOrders", 0);
            realtime.put("pendingOrders", 0);
            realtime.put("recentOrders", new ArrayList<>());
            realtime.put("systemLoad", 0);
            realtime.put("memoryUsage", 0);
            realtime.put("cpuUsage", 0);
        }
        
        return realtime;
    }

    /**
     * 计算变化百分比
     */
    private Double calculateChangePercentage(Number current, Number previous) {
        if (previous == null || previous.doubleValue() == 0) {
            return current != null && current.doubleValue() > 0 ? 100.0 : 0.0;
        }
        
        if (current == null) {
            return -100.0;
        }
        
        double change = ((current.doubleValue() - previous.doubleValue()) / previous.doubleValue()) * 100;
        return Math.round(change * 100.0) / 100.0; // 保留两位小数
    }

    /**
     * 获取趋势方向
     */
    private String getTrendDirection(Number current, Number previous) {
        if (current == null || previous == null) {
            return "stable";
        }
        
        double currentVal = current.doubleValue();
        double previousVal = previous.doubleValue();
        
        if (currentVal > previousVal) {
            return "up";
        } else if (currentVal < previousVal) {
            return "down";
        } else {
            return "stable";
        }
    }

    /**
     * 获取默认概览数据
     */
    private DashboardOverviewVO getDefaultOverview() {
        DashboardOverviewVO overview = new DashboardOverviewVO();
        overview.setKeyMetrics(getDefaultKeyMetrics());
        overview.setOperationalStatus(getDefaultOperationalStatus());
        overview.setTrends(getDefaultTrends());
        overview.setRealtime(getDefaultRealtime());
        return overview;
    }

    /**
     * 获取默认关键指标
     */
    private Map<String, Object> getDefaultKeyMetrics() {
        Map<String, Object> keyMetrics = new HashMap<>();
        
        Map<String, Object> totalRevenue = new HashMap<>();
        totalRevenue.put("value", BigDecimal.ZERO);
        totalRevenue.put("change", 0.0);
        totalRevenue.put("trend", "stable");
        keyMetrics.put("totalRevenue", totalRevenue);
        
        Map<String, Object> totalOrders = new HashMap<>();
        totalOrders.put("value", 0);
        totalOrders.put("change", 0.0);
        totalOrders.put("trend", "stable");
        keyMetrics.put("totalOrders", totalOrders);
        
        Map<String, Object> totalCustomers = new HashMap<>();
        totalCustomers.put("value", 0);
        totalCustomers.put("change", 0.0);
        totalCustomers.put("trend", "stable");
        keyMetrics.put("totalCustomers", totalCustomers);
        
        Map<String, Object> avgOrderValue = new HashMap<>();
        avgOrderValue.put("value", BigDecimal.ZERO);
        avgOrderValue.put("change", 0.0);
        avgOrderValue.put("trend", "stable");
        keyMetrics.put("avgOrderValue", avgOrderValue);
        
        return keyMetrics;
    }

    /**
     * 获取默认运营状态
     */
    private Map<String, Object> getDefaultOperationalStatus() {
        Map<String, Object> status = new HashMap<>();
        status.put("activeWindows", 0);
        status.put("activeRestaurants", 0);
        status.put("onlineStaff", 0);
        status.put("systemStatus", "unknown");
        status.put("lastUpdateTime", new Date());
        return status;
    }

    /**
     * 获取默认趋势数据
     */
    private Map<String, Object> getDefaultTrends() {
        Map<String, Object> trends = new HashMap<>();
        trends.put("revenueTrend", new ArrayList<>());
        trends.put("orderTrend", new ArrayList<>());
        trends.put("topWindows", new ArrayList<>());
        return trends;
    }

    /**
     * 获取默认实时数据
     */
    private Map<String, Object> getDefaultRealtime() {
        Map<String, Object> realtime = new HashMap<>();
        realtime.put("currentHourOrders", 0);
        realtime.put("pendingOrders", 0);
        realtime.put("recentOrders", new ArrayList<>());
        realtime.put("systemLoad", 0);
        realtime.put("memoryUsage", 0);
        realtime.put("cpuUsage", 0);
        return realtime;
    }

    /**
     * 获取营业趋势数据
     */
    @Override
    public Map<String, Object> getTrends(DashboardTrendsDTO dto) {
        log.info("获取营业趋势数据, 参数: {}", dto);
        
        try {
            // 计算时间范围
            DateRange dateRange = calculateDateRange(dto.getTimeRange(), dto.getStartDate(), dto.getEndDate());
            
            // 查询趋势数据
            List<Map<String, Object>> trendsData = dashboardMapper.getTrendsData(
                dateRange.getStartDate(), dateRange.getEndDate(), dto.getRestaurantId(), dto.getGranularity());
            
            // 构建响应数据
            Map<String, Object> result = new HashMap<>();
            result.put("time_range", dateRange.getStartDate() + " 至 " + dateRange.getEndDate());
            result.put("granularity", dto.getGranularity() != null ? dto.getGranularity() : "day");
            result.put("total_points", trendsData.size());
            result.put("series", buildTrendsSeries(trendsData, dto.getMetrics()));
            result.put("summary", buildTrendsSummary(trendsData));
            
            return result;
            
        } catch (Exception e) {
            log.error("获取营业趋势数据失败", e);
            throw new RuntimeException("获取趋势数据失败", e);
        }
    }

    /**
     * 获取窗口排行数据
     */
    @Override
    public Map<String, Object> getTopWindows(DashboardTopWindowsDTO dto) {
        log.info("获取窗口排行数据, 参数: {}", dto);
        
        try {
            // 参数验证
            if (dto == null) {
                dto = new DashboardTopWindowsDTO();
            }
            
            // 设置默认值
            if (dto.getTimeRange() == null) {
                dto.setTimeRange("today");
            }
            if (dto.getRankBy() == null) {
                dto.setRankBy("revenue");
            }
            if (dto.getLimit() == null) {
                dto.setLimit(10);
            }
            
            log.info("处理后的参数: timeRange={}, rankBy={}, limit={}, restaurantId={}", 
                dto.getTimeRange(), dto.getRankBy(), dto.getLimit(), dto.getRestaurantId());
            
            // 计算时间范围
            DateRange dateRange = calculateDateRange(dto.getTimeRange(), null, null);
            log.info("计算的日期范围: {} 到 {}", dateRange.getStartDate(), dateRange.getEndDate());
            
            // 查询窗口排行数据
            List<Map<String, Object>> windowsData = null;
            try {
                windowsData = dashboardMapper.getTopWindowsData(
                    dateRange.getStartDate(), dateRange.getEndDate(), dto.getRestaurantId(), 
                    dto.getRankBy(), dto.getLimit());
                log.info("查询到窗口数据: {} 条", windowsData != null ? windowsData.size() : 0);
            } catch (Exception e) {
                log.error("查询窗口排行数据失败", e);
                windowsData = new ArrayList<>();
            }
            
            // 查询汇总信息
            Map<String, Object> summary = null;
            try {
                summary = dashboardMapper.getWindowsSummary(
                    dateRange.getStartDate(), dateRange.getEndDate(), dto.getRestaurantId());
                log.info("查询到汇总数据: {}", summary);
            } catch (Exception e) {
                log.error("查询窗口汇总数据失败", e);
                summary = new HashMap<>();
                summary.put("total_windows", 0);
                summary.put("active_windows", 0);
                summary.put("total_revenue", 0);
                summary.put("avg_efficiency", 0);
            }
            
            // 空值检查
            if (windowsData == null) {
                windowsData = new ArrayList<>();
            }
            if (summary == null) {
                summary = new HashMap<>();
            }
            
            // 构建响应数据
            Map<String, Object> result = new HashMap<>();
            result.put("time_range", getTimeRangeDescription(dto.getTimeRange()));
            result.put("rank_by", dto.getRankBy());
            result.put("last_updated", LocalDateTime.now());
            result.put("rankings", buildWindowRankings(windowsData));
            result.put("summary", summary);
            
            log.info("窗口排行数据构建完成，返回 {} 条记录", windowsData.size());
            return result;
            
        } catch (Exception e) {
            log.error("获取窗口排行数据失败", e);
            // 返回默认数据而不是抛出异常
            Map<String, Object> defaultResult = new HashMap<>();
            defaultResult.put("time_range", "今日");
            defaultResult.put("rank_by", "revenue");
            defaultResult.put("last_updated", LocalDateTime.now());
            defaultResult.put("rankings", new ArrayList<>());
            defaultResult.put("summary", new HashMap<String, Object>() {{
                put("total_windows", 0);
                put("active_windows", 0);
                put("total_revenue", 0);
                put("avg_efficiency", 0);
            }});
            return defaultResult;
        }
    }

    /**
     * 获取实时数据
     */
    @Override
    public Map<String, Object> getRealtime(Long restaurantId, Boolean includeHistory) {
        log.info("获取实时数据, 餐厅ID: {}, 包含历史: {}", restaurantId, includeHistory);
        
        try {
            Map<String, Object> result = new HashMap<>();
            result.put("timestamp", LocalDateTime.now());
            
            // 获取当前状态
            Map<String, Object> currentStatus = dashboardMapper.getCurrentStatus(restaurantId);
            if (currentStatus == null) {
                currentStatus = new HashMap<>();
                currentStatus.put("total_customers", 0);
                currentStatus.put("total_queue", 0);
                currentStatus.put("total_serving", 0);
                currentStatus.put("avg_wait_time", 0);
                currentStatus.put("serving_rate", 0);
                currentStatus.put("service_efficiency", 85);
            }
            
            // 添加系统状态信息
            int customers = getInteger(currentStatus, "total_customers");
            int queue = getInteger(currentStatus, "total_queue");
            currentStatus.put("system_load", Math.min(100, Math.max(0, (queue * 2 + customers) / 10)));
            currentStatus.put("system_health", "excellent");
            
            result.put("current_status", currentStatus);
            
            // 获取实时订单状态
            Map<String, Object> ordersRealTime = dashboardMapper.getOrdersRealTime(restaurantId);
            result.put("orders_real_time", ordersRealTime);
            
            // 获取窗口状态
            List<Map<String, Object>> windowStatus = dashboardMapper.getWindowStatus(restaurantId);
            result.put("window_status", windowStatus);
            
            // 如果需要包含历史趋势
            if (includeHistory != null && includeHistory) {
                List<Map<String, Object>> recentTrends = dashboardMapper.getRecentTrends(restaurantId);
                result.put("recent_trends", recentTrends);
            }
            
            // 获取告警信息
            List<Map<String, Object>> alerts = dashboardMapper.getAlerts(restaurantId);
            result.put("alerts", alerts);
            
            return result;
            
        } catch (Exception e) {
            log.error("获取实时数据失败", e);
            throw new RuntimeException("获取实时数据失败", e);
        }
    }

    /**
     * 获取营业额趋势数据
     */
    @Override
    public Map<String, Object> getRevenueTrend(String timeRange, String startDate, String endDate, 
                                              Long restaurantId, String breakdown) {
        log.info("获取营业额趋势数据, 时间范围: {}, 餐厅ID: {}, 分解维度: {}", timeRange, restaurantId, breakdown);
        
        try {
            // 解析时间范围
            DateRange dateRange = parseCustomDateRange(timeRange, startDate, endDate);
            
            // 查询营业额趋势
            List<Map<String, Object>> revenueData = dashboardMapper.getRevenueTrendData(
                dateRange.getStartDate(), dateRange.getEndDate(), restaurantId, breakdown);
            
            // 查询营业额汇总
            Map<String, Object> revenueSummary = dashboardMapper.getRevenueSummary(
                dateRange.getStartDate(), dateRange.getEndDate(), restaurantId);
            
            // 空值检查和默认值处理
            if (revenueSummary == null) {
                revenueSummary = new HashMap<>();
                revenueSummary.put("total_revenue", BigDecimal.ZERO);
                revenueSummary.put("daily_average", BigDecimal.ZERO);
            }
            
            if (revenueData == null) {
                revenueData = new ArrayList<>();
            }
            
            // 根据breakdown类型构建不同格式的返回数据
            Map<String, Object> result = new HashMap<>();
            result.put("time_range", dateRange.getStartDate() + " 至 " + dateRange.getEndDate());
            result.put("breakdown", breakdown != null ? breakdown : "daily");
            result.put("total_revenue", revenueSummary.get("total_revenue"));
            result.put("daily_average", revenueSummary.get("daily_average"));
            
            if ("daily".equals(breakdown)) {
                // 前端期望的时间序列格式
                result.put("time_series", revenueData);
            } else {
                // 分类数据格式
                result.put("category_breakdown", revenueData);
            }
            
            // 添加峰值分析
            Map<String, Object> peakAnalysis = dashboardMapper.getPeakAnalysis(
                dateRange.getStartDate(), dateRange.getEndDate(), restaurantId);
            result.put("peak_analysis", peakAnalysis != null ? peakAnalysis : new HashMap<>());
            
            return result;
            
        } catch (Exception e) {
            log.error("获取营业额趋势数据失败", e);
            throw new RuntimeException("获取营业额趋势数据失败", e);
        }
    }

    /**
     * 获取餐厅统计数据
     */
    @Override
    public Map<String, Object> getCanteenStats(String timeRange, String[] metrics, String compareMode) {
        log.info("获取餐厅统计数据, 时间范围: {}, 指标: {}, 对比模式: {}", timeRange, Arrays.toString(metrics), compareMode);
        
        try {
            // 计算时间范围
            DateRange dateRange = parseCustomDateRange(timeRange, null, null);
            
            // 查询餐厅统计数据
            List<Map<String, Object>> canteenStats = dashboardMapper.getCanteenStatsData(
                dateRange.getStartDate(), dateRange.getEndDate(), metrics, compareMode);
            
            // 查询总体汇总
            Map<String, Object> totalSummary = dashboardMapper.getTotalSummary(
                dateRange.getStartDate(), dateRange.getEndDate());
            
            // 空值检查
            if (canteenStats == null) {
                canteenStats = new ArrayList<>();
            }
            if (totalSummary == null) {
                totalSummary = new HashMap<>();
                totalSummary.put("total_restaurants", 0);
                totalSummary.put("total_orders", 0);
                totalSummary.put("total_revenue", BigDecimal.ZERO);
                totalSummary.put("total_customers", 0);
            }
            
            // 构建响应数据
            Map<String, Object> result = new HashMap<>();
            result.put("time_range", getTimeRangeDescription(timeRange));
            result.put("last_updated", LocalDateTime.now());
            result.put("total_summary", totalSummary);
            result.put("rankings", canteenStats); // 前端期望的字段名
            result.put("insights", generateInsights(canteenStats));
            
            return result;
            
        } catch (Exception e) {
            log.error("获取餐厅统计数据失败", e);
            throw new RuntimeException("获取餐厅统计数据失败", e);
        }
    }

    // =========================== 私有辅助方法 ===========================

    /**
     * 计算日期范围
     */
    private DateRange calculateDateRange(String timeRange, LocalDate startDate, LocalDate endDate) {
        LocalDate start, end;
        
        if (startDate != null && endDate != null) {
            start = startDate;
            end = endDate;
        } else {
            end = LocalDate.now();
            switch (timeRange) {
                case "today":
                    start = end;
                    break;
                case "week":
                    start = end.minusDays(6);
                    break;
                case "month":
                    start = end.minusDays(29);
                    break;
                default:
                    start = end.minusDays(6);
            }
        }
        
        return new DateRange(start, end);
    }

    /**
     * 解析自定义日期范围
     */
    private DateRange parseCustomDateRange(String timeRange, String startDate, String endDate) {
        if (startDate != null && endDate != null) {
            return new DateRange(LocalDate.parse(startDate), LocalDate.parse(endDate));
        }
        
        LocalDate end = LocalDate.now();
        LocalDate start;
        
        // 处理前端传来的时间格式
        switch (timeRange) {
            case "7d":
                start = end.minusDays(6); // 包含今天共7天
                break;
            case "30d":
                start = end.minusDays(29); // 包含今天共30天
                break;
            case "today":
                start = end;
                break;
            case "week":
                start = end.minusDays(6);
                break;
            case "month":
                start = end.minusDays(29);
                break;
            default:
                start = end.minusDays(6);
        }
        
        return new DateRange(start, end);
    }

    /**
     * 获取时间范围描述
     */
    private String getTimeRangeDescription(String timeRange) {
        switch (timeRange) {
            case "today": return "今日";
            case "week": return "本周";
            case "month": return "本月";
            default: return "今日";
        }
    }

    /**
     * 构建趋势序列数据
     */
    private List<Map<String, Object>> buildTrendsSeries(List<Map<String, Object>> trendsData, List<String> metrics) {
        // 实现趋势序列数据构建逻辑
        List<Map<String, Object>> series = new ArrayList<>();
        // 这里可以根据metrics参数来构建不同的数据序列
        return series;
    }

    /**
     * 构建趋势汇总
     */
    private Map<String, Object> buildTrendsSummary(List<Map<String, Object>> trendsData) {
        Map<String, Object> summary = new HashMap<>();
        // 实现汇总逻辑
        return summary;
    }

    /**
     * 构建窗口排行
     */
    private List<Map<String, Object>> buildWindowRankings(List<Map<String, Object>> windowsData) {
        // 为每个窗口添加排名
        for (int i = 0; i < windowsData.size(); i++) {
            windowsData.get(i).put("rank", i + 1);
        }
        return windowsData;
    }

    /**
     * 生成洞察信息
     */
    private List<Map<String, Object>> generateInsights(List<Map<String, Object>> canteenStats) {
        List<Map<String, Object>> insights = new ArrayList<>();
        // 根据统计数据生成洞察信息
        return insights;
    }

    // 辅助方法
    private BigDecimal getBigDecimal(Map<String, Object> map, String key) {
        Object value = map != null ? map.get(key) : null;
        if (value == null) return BigDecimal.ZERO;
        if (value instanceof BigDecimal) return (BigDecimal) value;
        if (value instanceof Number) return BigDecimal.valueOf(((Number) value).doubleValue());
        return BigDecimal.ZERO;
    }

    private Integer getInteger(Map<String, Object> map, String key) {
        Object value = map != null ? map.get(key) : null;
        if (value == null) return 0;
        if (value instanceof Integer) return (Integer) value;
        if (value instanceof Number) return ((Number) value).intValue();
        return 0;
    }

    private String getString(Map<String, Object> map, String key) {
        Object value = map != null ? map.get(key) : null;
        return value != null ? value.toString() : "";
    }

    /**
     * 日期范围内部类
     */
    private static class DateRange {
        private final LocalDate startDate;
        private final LocalDate endDate;

        public DateRange(LocalDate startDate, LocalDate endDate) {
            this.startDate = startDate;
            this.endDate = endDate;
        }

        public LocalDate getStartDate() { return startDate; }
        public LocalDate getEndDate() { return endDate; }
    }

    /**
     * 获取库存总览数据
     */
    @Override
    public Map<String, Object> getInventoryOverview(Long restaurantId) {
        log.info("获取库存总览数据, 餐厅ID: {}", restaurantId);
        
        try {
            Map<String, Object> result = new HashMap<>();
            
            // 查询库存基础统计
            Map<String, Object> basicStats = dashboardMapper.getInventoryBasicStats(restaurantId);
            
            // 查询库存预警统计
            Map<String, Object> alertStats = dashboardMapper.getInventoryAlertStats(restaurantId);
            
            // 查询库存价值统计
            Map<String, Object> valueStats = dashboardMapper.getInventoryValueStats(restaurantId);
            
            // 空值检查和默认值处理
            if (basicStats == null) {
                basicStats = new HashMap<>();
                basicStats.put("total_materials", 0);
            }
            
            if (alertStats == null) {
                alertStats = new HashMap<>();
                alertStats.put("low_stock_count", 0);
                alertStats.put("out_of_stock_count", 0);
            }
            
            if (valueStats == null) {
                valueStats = new HashMap<>();
                valueStats.put("total_value", BigDecimal.ZERO);
            }
            
            // 构建返回数据
            result.put("totalMaterials", getInteger(basicStats, "total_materials"));
            result.put("lowStockCount", getInteger(alertStats, "low_stock_count"));
            result.put("outOfStockCount", getInteger(alertStats, "out_of_stock_count"));
            result.put("totalValue", formatCurrency(getBigDecimal(valueStats, "total_value")));
            result.put("lastUpdated", LocalDateTime.now());
            
            return result;
            
        } catch (Exception e) {
            log.error("获取库存总览数据失败", e);
            throw new RuntimeException("获取库存总览数据失败", e);
        }
    }

    /**
     * 获取库存预警信息
     */
    @Override
    public Map<String, Object> getInventoryAlerts(Long restaurantId) {
        log.info("获取库存预警信息, 餐厅ID: {}", restaurantId);
        
        try {
            // 查询库存预警列表
            List<Map<String, Object>> alertsData = dashboardMapper.getInventoryAlertsData(restaurantId);
            
            // 构建预警列表
            List<Map<String, Object>> alerts = new ArrayList<>();
            if (alertsData != null) {
                for (Map<String, Object> alert : alertsData) {
                    Map<String, Object> alertItem = new HashMap<>();
                    alertItem.put("id", alert.get("material_id"));
                    alertItem.put("materialName", alert.get("material_name"));
                    alertItem.put("currentStock", alert.get("current_stock"));
                    alertItem.put("unit", alert.get("unit"));
                    alertItem.put("alertThreshold", alert.get("alert_threshold"));
                    
                    // 判断状态
                    BigDecimal currentStock = getBigDecimal(alert, "current_stock");
                    BigDecimal alertThreshold = getBigDecimal(alert, "alert_threshold");
                    String status = currentStock.compareTo(BigDecimal.ZERO) == 0 ? "out_of_stock" : "low_stock";
                    alertItem.put("status", status);
                    
                    alerts.add(alertItem);
                }
            }
            
            Map<String, Object> result = new HashMap<>();
            result.put("data", alerts);
            result.put("total", alerts.size());
            result.put("lastUpdated", LocalDateTime.now());
            
            return result;
            
        } catch (Exception e) {
            log.error("获取库存预警信息失败", e);
            throw new RuntimeException("获取库存预警信息失败", e);
        }
    }

    /**
     * 格式化货币显示（转换为万元）
     */
    private String formatCurrency(BigDecimal value) {
        if (value == null) {
            return "0.00";
        }
        // 转换为万元，保留2位小数
        BigDecimal tenThousand = new BigDecimal("10000");
        return value.divide(tenThousand, 2, RoundingMode.HALF_UP).toString();
    }

    /**
     * 获取层级数据
     */
    @Override
    public Map<String, Object> getHierarchy(Long restaurantId) {
        log.info("获取层级数据, 餐厅ID: {}", restaurantId);
        
        try {
            // 查询层级数据
            List<Map<String, Object>> hierarchyData = dashboardMapper.getHierarchyData(restaurantId);
            
            // 构建层级树结构
            List<Map<String, Object>> restaurants = buildHierarchyTree(hierarchyData);
            
            Map<String, Object> result = new HashMap<>();
            result.put("restaurants", restaurants);
            result.put("total_restaurants", restaurants.size());
            result.put("lastUpdated", LocalDateTime.now());
            
            return result;
            
        } catch (Exception e) {
            log.error("获取层级数据失败", e);
            throw new RuntimeException("获取层级数据失败", e);
        }
    }

    /**
     * 构建层级树结构
     */
    private List<Map<String, Object>> buildHierarchyTree(List<Map<String, Object>> hierarchyData) {
        Map<Long, Map<String, Object>> restaurantMap = new LinkedHashMap<>();
        Map<Long, Map<String, Object>> floorMap = new LinkedHashMap<>();
        
        for (Map<String, Object> item : hierarchyData) {
            Long restaurantId = getLong(item, "restaurant_id");
            Long floorId = getLong(item, "floor_id");
            Long windowId = getLong(item, "window_id");
            
            // 构建餐厅节点
            if (!restaurantMap.containsKey(restaurantId)) {
                Map<String, Object> restaurant = new HashMap<>();
                restaurant.put("id", restaurantId);
                restaurant.put("name", getString(item, "restaurant_name"));
                restaurant.put("type", "restaurant");
                restaurant.put("children", new ArrayList<>());
                restaurantMap.put(restaurantId, restaurant);
            }
            
            // 构建楼层节点
            if (floorId != null && !floorMap.containsKey(floorId)) {
                Map<String, Object> floor = new HashMap<>();
                floor.put("id", floorId);
                floor.put("name", getString(item, "floor_name"));
                floor.put("type", "floor");
                floor.put("children", new ArrayList<>());
                floorMap.put(floorId, floor);
                
                // 添加到餐厅的children中
                List<Map<String, Object>> restaurantChildren = 
                    (List<Map<String, Object>>) restaurantMap.get(restaurantId).get("children");
                restaurantChildren.add(floor);
            }
            
            // 构建窗口节点
            if (windowId != null && floorId != null) {
                Map<String, Object> window = new HashMap<>();
                window.put("id", windowId);
                window.put("name", getString(item, "window_name"));
                window.put("type", "window");
                
                // 添加到楼层的children中
                Map<String, Object> floor = floorMap.get(floorId);
                if (floor != null) {
                    List<Map<String, Object>> floorChildren = 
                        (List<Map<String, Object>>) floor.get("children");
                    floorChildren.add(window);
                }
            }
        }
        
        return new ArrayList<>(restaurantMap.values());
    }

    private Long getLong(Map<String, Object> map, String key) {
        Object value = map != null ? map.get(key) : null;
        if (value == null) return null;
        if (value instanceof Long) return (Long) value;
        if (value instanceof Number) return ((Number) value).longValue();
        return null;
    }

    /**
     * 获取监控图表数据
     */
    @Override
    public Map<String, Object> getMonitorChartData(Long restaurantId) {
        log.info("获取监控图表数据, 餐厅ID: {}", restaurantId);
        
        try {
            Map<String, Object> result = new HashMap<>();
            
            // 获取实时订单流水数据
            List<Map<String, Object>> orderFlowData = dashboardMapper.getOrderFlowData(restaurantId);
            result.put("orderFlow", orderFlowData != null ? orderFlowData : new ArrayList<>());
            
            // 获取系统负载监控数据
            List<Map<String, Object>> systemLoadData = dashboardMapper.getSystemLoadData(restaurantId);
            result.put("systemLoad", systemLoadData != null ? systemLoadData : new ArrayList<>());
            
            // 获取库存预警仪表盘数据
            Map<String, Object> inventoryGaugeData = dashboardMapper.getInventoryGaugeData(restaurantId);
            result.put("inventoryGauge", inventoryGaugeData != null ? inventoryGaugeData : new HashMap<>());
            
            // 获取实时订单统计
            Map<String, Object> realtimeOrderStats = dashboardMapper.getRealtimeOrderStats(restaurantId);
            result.put("realtimeStats", realtimeOrderStats != null ? realtimeOrderStats : new HashMap<>());
            
            // 获取餐厅运营效率数据
            List<Map<String, Object>> efficiencyData = dashboardMapper.getRestaurantEfficiencyData(restaurantId);
            result.put("efficiency", efficiencyData != null ? efficiencyData : new ArrayList<>());
            
            result.put("lastUpdated", LocalDateTime.now());
            result.put("restaurantId", restaurantId);
            
            return result;
            
        } catch (Exception e) {
            log.error("获取监控图表数据失败", e);
            throw new RuntimeException("获取监控图表数据失败", e);
        }
    }
} 