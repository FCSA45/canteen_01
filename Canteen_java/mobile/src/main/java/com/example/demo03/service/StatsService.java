package com.example.demo03.service;

import java.util.Map;

/**
 * 统计服务接口
 * 
 * @author System
 * @since 2025-01-21
 */
public interface StatsService {

    /**
     * 获取窗口日统计数据
     * @param windowId 窗口ID
     * @param date 统计日期
     * @return 日统计数据
     */
    Map<String, Object> getWindowDailyStats(Long windowId, String date);

    /**
     * 获取窗口营业统计概览
     * @param windowId 窗口ID
     * @return 营业统计概览
     */
    Map<String, Object> getWindowStats(Long windowId);

    /**
     * 获取窗口周期统计数据
     * @param windowId 窗口ID
     * @param period 统计周期
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 周期统计数据
     */
    Map<String, Object> getWindowPeriodStats(Long windowId, String period, String startDate, String endDate);

    /**
     * 获取今日统计数据
     * @param windowId 窗口ID
     * @return 今日统计数据
     */
    Map<String, Object> getTodayStats(Long windowId);

    /**
     * 获取周期统计数据（简化版）
     * @param windowId 窗口ID
     * @param period 统计周期
     * @param date 基准日期
     * @return 周期统计数据
     */
    Map<String, Object> getPeriodStats(Long windowId, String period, String date);

    /**
     * 获取订单状态统计
     * @param windowId 窗口ID
     * @return 订单状态统计
     */
    Map<String, Object> getOrderStatusStats(Long windowId);

    /**
     * 获取热门菜品排行
     * @param windowId 窗口ID
     * @param timeRange 时间范围
     * @param limit 返回数量
     * @return 热门菜品排行
     */
    Map<String, Object> getHotDishesRanking(Long windowId, String timeRange, Integer limit);

    /**
     * 获取营业趋势数据
     * @param windowId 窗口ID
     * @param type 数据类型
     * @param period 统计周期
     * @param days 天数
     * @return 趋势数据
     */
    Map<String, Object> getTrendsData(Long windowId, String type, String period, Integer days);

    /**
     * 获取业务洞察数据
     * @param windowId 窗口ID
     * @param analysisType 分析类型
     * @return 业务洞察数据
     */
    Map<String, Object> getBusinessInsights(Long windowId, String analysisType);

    /**
     * 导出统计报告
     * @param request 导出请求参数
     * @return 导出结果
     */
    Map<String, Object> exportStatsReport(Map<String, Object> request);

    /**
     * 刷新统计缓存
     * @param windowId 窗口ID
     */
    void refreshStatsCache(Long windowId);

    /**
     * 计算并保存日统计数据
     * @param windowId 窗口ID
     * @param date 统计日期
     */
    void calculateAndSaveDailyStats(Long windowId, String date);
} 