package com.example.demo01.service;

import com.example.demo01.dto.dashboard.DashboardOverviewDTO;
import com.example.demo01.dto.dashboard.DashboardTrendsDTO;
import com.example.demo01.dto.dashboard.DashboardTopWindowsDTO;
import com.example.demo01.pojo.vo.DashboardOverviewVO;

import java.util.Map;

/**
 * Dashboard服务接口
 * 提供数据看板相关的业务逻辑处理
 *
 * @author System
 * @since 2025-06-08
 */
public interface DashboardService {

    /**
     * 获取总览数据
     * 包括关键运营指标和实时统计
     *
     * @param dto 查询条件
     * @return 总览数据
     */
    DashboardOverviewVO getOverview(DashboardOverviewDTO dto);

    /**
     * 获取营业趋势数据
     * 支持多种时间维度的趋势分析
     *
     * @param dto 查询条件
     * @return 趋势数据
     */
    Map<String, Object> getTrends(DashboardTrendsDTO dto);

    /**
     * 获取窗口排行数据
     * 按营业额、订单数等指标排序
     *
     * @param dto 查询条件
     * @return 窗口排行数据
     */
    Map<String, Object> getTopWindows(DashboardTopWindowsDTO dto);

    /**
     * 获取实时数据
     * 包括当前客流、订单状态等
     *
     * @param restaurantId 餐厅ID，可选
     * @param includeHistory 是否包含历史数据
     * @return 实时数据
     */
    Map<String, Object> getRealtime(Long restaurantId, Boolean includeHistory);

    /**
     * 获取营业额趋势数据
     * 详细的营业额分析数据
     *
     * @param timeRange 时间范围
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @param restaurantId 餐厅ID
     * @param breakdown 分解维度
     * @return 营业额趋势数据
     */
    Map<String, Object> getRevenueTrend(String timeRange, String startDate, String endDate, 
                                       Long restaurantId, String breakdown);

    /**
     * 获取餐厅统计数据
     * 各餐厅的统计对比数据
     *
     * @param timeRange 时间范围
     * @param metrics 统计指标
     * @param compareMode 对比模式
     * @return 餐厅统计数据
     */
    Map<String, Object> getCanteenStats(String timeRange, String[] metrics, String compareMode);

    /**
     * 获取库存总览数据
     * 
     * @param restaurantId 餐厅ID，可选
     * @return 库存总览数据
     */
    Map<String, Object> getInventoryOverview(Long restaurantId);

    /**
     * 获取库存预警信息
     * 
     * @param restaurantId 餐厅ID，可选
     * @return 库存预警列表
     */
    Map<String, Object> getInventoryAlerts(Long restaurantId);

    /**
     * 获取层级数据
     * 包括餐厅、楼层、窗口的层级关系
     *
     * @param restaurantId 餐厅ID，可选
     * @return 层级数据
     */
    Map<String, Object> getHierarchy(Long restaurantId);

    /**
     * 获取监控图表数据
     * 包括实时订单流水、系统负载、库存预警等监控数据
     *
     * @param restaurantId 餐厅ID，可选
     * @return 监控图表数据
     */
    Map<String, Object> getMonitorChartData(Long restaurantId);

} 