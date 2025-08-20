package com.example.demo01.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * Dashboard数据访问层接口
 * 提供数据看板相关的数据库查询操作
 *
 * @author System
 * @since 2025-06-08
 */
@Mapper
public interface DashboardMapper {

    // ==================== 系统概览核心查询方法 ====================
    
    /**
     * 获取今日营业额
     */
    BigDecimal getTodayRevenue();
    
    /**
     * 获取昨日营业额
     */
    BigDecimal getYesterdayRevenue();
    
    /**
     * 获取今日订单数
     */
    Integer getTodayOrderCount();
    
    /**
     * 获取昨日订单数
     */
    Integer getYesterdayOrderCount();
    
    /**
     * 获取今日客户数
     */
    Integer getTodayCustomerCount();
    
    /**
     * 获取昨日客户数
     */
    Integer getYesterdayCustomerCount();
    
    /**
     * 获取今日平均订单价值
     */
    BigDecimal getTodayAvgOrderValue();
    
    /**
     * 获取昨日平均订单价值
     */
    BigDecimal getYesterdayAvgOrderValue();
    
    /**
     * 获取活跃窗口数
     */
    Integer getActiveWindowCount();
    
    /**
     * 获取活跃餐厅数
     */
    Integer getActiveRestaurantCount();
    
    /**
     * 获取在线员工数
     */
    Integer getOnlineStaffCount();
    
    /**
     * 获取最近7天营业额趋势
     */
    List<Map<String, Object>> getRevenueTrend7Days();
    
    /**
     * 获取最近7天订单趋势
     */
    List<Map<String, Object>> getOrderTrend7Days();
    
    /**
     * 获取热门窗口排行
     */
    List<Map<String, Object>> getTopWindows(@Param("limit") Integer limit);
    
    /**
     * 获取当前小时订单数
     */
    Integer getCurrentHourOrderCount();
    
    /**
     * 获取待处理订单数
     */
    Integer getPendingOrderCount();
    
    /**
     * 获取最新订单
     */
    List<Map<String, Object>> getRecentOrders(@Param("limit") Integer limit);

    // ==================== 原有查询方法 ====================

    /**
     * 获取今日统计数据
     * 
     * @param queryDate 查询日期
     * @param restaurantId 餐厅ID，可选
     * @return 今日统计数据
     */
    Map<String, Object> getTodayStats(@Param("queryDate") LocalDate queryDate, 
                                     @Param("restaurantId") Long restaurantId);

    /**
     * 获取运营状态统计
     * 
     * @param restaurantId 餐厅ID，可选
     * @return 运营状态数据
     */
    Map<String, Object> getOperationalStats(@Param("restaurantId") Long restaurantId);

    /**
     * 获取实时统计数据
     * 
     * @param restaurantId 餐厅ID，可选
     * @return 实时统计数据
     */
    Map<String, Object> getRealTimeStats(@Param("restaurantId") Long restaurantId);

    /**
     * 获取趋势数据
     * 
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @param restaurantId 餐厅ID，可选
     * @param granularity 数据粒度
     * @return 趋势数据列表
     */
    List<Map<String, Object>> getTrendsData(@Param("startDate") LocalDate startDate,
                                           @Param("endDate") LocalDate endDate,
                                           @Param("restaurantId") Long restaurantId,
                                           @Param("granularity") String granularity);

    /**
     * 获取窗口排行数据
     * 
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @param restaurantId 餐厅ID，可选
     * @param rankBy 排序依据
     * @param limit 返回数量限制
     * @return 窗口排行数据
     */
    List<Map<String, Object>> getTopWindowsData(@Param("startDate") LocalDate startDate,
                                               @Param("endDate") LocalDate endDate,
                                               @Param("restaurantId") Long restaurantId,
                                               @Param("rankBy") String rankBy,
                                               @Param("limit") Integer limit);

    /**
     * 获取窗口汇总数据
     * 
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @param restaurantId 餐厅ID，可选
     * @return 窗口汇总数据
     */
    Map<String, Object> getWindowsSummary(@Param("startDate") LocalDate startDate,
                                         @Param("endDate") LocalDate endDate,
                                         @Param("restaurantId") Long restaurantId);

    /**
     * 获取当前状态
     * 
     * @param restaurantId 餐厅ID，可选
     * @return 当前状态数据
     */
    Map<String, Object> getCurrentStatus(@Param("restaurantId") Long restaurantId);

    /**
     * 获取实时订单状态
     * 
     * @param restaurantId 餐厅ID，可选
     * @return 实时订单状态
     */
    Map<String, Object> getOrdersRealTime(@Param("restaurantId") Long restaurantId);

    /**
     * 获取窗口状态
     * 
     * @param restaurantId 餐厅ID，可选
     * @return 窗口状态列表
     */
    List<Map<String, Object>> getWindowStatus(@Param("restaurantId") Long restaurantId);

    /**
     * 获取最近趋势
     * 
     * @param restaurantId 餐厅ID，可选
     * @return 最近趋势数据
     */
    List<Map<String, Object>> getRecentTrends(@Param("restaurantId") Long restaurantId);

    /**
     * 获取告警信息
     * 
     * @param restaurantId 餐厅ID，可选
     * @return 告警信息列表
     */
    List<Map<String, Object>> getAlerts(@Param("restaurantId") Long restaurantId);

    /**
     * 获取营业额趋势数据
     * 
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @param restaurantId 餐厅ID，可选
     * @param breakdown 分解维度
     * @return 营业额趋势数据
     */
    List<Map<String, Object>> getRevenueTrendData(@Param("startDate") LocalDate startDate,
                                                 @Param("endDate") LocalDate endDate,
                                                 @Param("restaurantId") Long restaurantId,
                                                 @Param("breakdown") String breakdown);

    /**
     * 获取营业额汇总
     * 
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @param restaurantId 餐厅ID，可选
     * @return 营业额汇总数据
     */
    Map<String, Object> getRevenueSummary(@Param("startDate") LocalDate startDate,
                                         @Param("endDate") LocalDate endDate,
                                         @Param("restaurantId") Long restaurantId);

    /**
     * 获取峰值分析
     * 
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @param restaurantId 餐厅ID，可选
     * @return 峰值分析数据
     */
    Map<String, Object> getPeakAnalysis(@Param("startDate") LocalDate startDate,
                                       @Param("endDate") LocalDate endDate,
                                       @Param("restaurantId") Long restaurantId);

        /**
     * 获取餐厅统计数据
     * 
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @param metrics 统计指标
     * @param compareMode 对比模式
     * @return 餐厅统计数据
     */
    List<Map<String, Object>> getCanteenStatsData(@Param("startDate") LocalDate startDate,
                                                 @Param("endDate") LocalDate endDate,
                                                 @Param("metrics") String[] metrics,
                                                 @Param("compareMode") String compareMode);

    /**
     * 获取总体汇总数据
     * 
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 总体汇总数据
     */
    Map<String, Object> getTotalSummary(@Param("startDate") LocalDate startDate,
                                       @Param("endDate") LocalDate endDate);

    /**
     * 获取库存基础统计
     * 
     * @param restaurantId 餐厅ID，可选
     * @return 库存基础统计数据
     */
    Map<String, Object> getInventoryBasicStats(@Param("restaurantId") Long restaurantId);

    /**
     * 获取库存预警统计
     * 
     * @param restaurantId 餐厅ID，可选
     * @return 库存预警统计数据
     */
    Map<String, Object> getInventoryAlertStats(@Param("restaurantId") Long restaurantId);

    /**
     * 获取库存价值统计
     * 
     * @param restaurantId 餐厅ID，可选
     * @return 库存价值统计数据
     */
    Map<String, Object> getInventoryValueStats(@Param("restaurantId") Long restaurantId);

    /**
     * 获取库存预警详细数据
     * 
     * @param restaurantId 餐厅ID，可选
     * @return 库存预警详细列表
     */
    List<Map<String, Object>> getInventoryAlertsData(@Param("restaurantId") Long restaurantId);

    /**
     * 获取层级数据
     * 查询餐厅、楼层、窗口的层级结构
     * 
     * @param restaurantId 餐厅ID，可选
     * @return 层级数据列表
     */
    List<Map<String, Object>> getHierarchyData(@Param("restaurantId") Long restaurantId);

    // ==================== 监控图表专用查询方法 ====================
    
    /**
     * 获取实时订单流水数据
     * 
     * @param restaurantId 餐厅ID，可选
     * @return 订单流水数据列表
     */
    List<Map<String, Object>> getOrderFlowData(@Param("restaurantId") Long restaurantId);
    
    /**
     * 获取系统负载监控数据
     * 
     * @param restaurantId 餐厅ID，可选
     * @return 系统负载数据列表
     */
    List<Map<String, Object>> getSystemLoadData(@Param("restaurantId") Long restaurantId);
    
    /**
     * 获取库存预警仪表盘数据
     * 
     * @param restaurantId 餐厅ID，可选
     * @return 库存预警数据
     */
    Map<String, Object> getInventoryGaugeData(@Param("restaurantId") Long restaurantId);
    
    /**
     * 获取实时订单统计
     * 
     * @param restaurantId 餐厅ID，可选
     * @return 实时订单统计数据
     */
    Map<String, Object> getRealtimeOrderStats(@Param("restaurantId") Long restaurantId);
    
    /**
     * 获取餐厅运营效率数据
     * 
     * @param restaurantId 餐厅ID，可选
     * @return 餐厅运营效率数据列表
     */
    List<Map<String, Object>> getRestaurantEfficiencyData(@Param("restaurantId") Long restaurantId);
} 