package com.example.demo03.mapper;

import com.example.demo03.entity.WindowStatistics;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * 统计数据Mapper接口
 * 
 * @author System
 * @since 2025-01-21
 */
@Mapper
public interface StatsMapper {

    /**
     * 获取窗口日统计数据
     * @param windowId 窗口ID
     * @param date 统计日期
     * @return 统计数据
     */
    Map<String, Object> getWindowDailyStats(@Param("windowId") Long windowId, 
                                           @Param("date") String date);

    /**
     * 获取窗口实时统计数据
     * @param windowId 窗口ID
     * @return 实时统计数据
     */
    Map<String, Object> getWindowRealtimeStats(@Param("windowId") Long windowId);

    /**
     * 获取窗口周期统计数据
     * @param windowId 窗口ID
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @param statType 统计类型
     * @return 周期统计数据列表
     */
    List<Map<String, Object>> getWindowPeriodStats(@Param("windowId") Long windowId,
                                                   @Param("startDate") String startDate,
                                                   @Param("endDate") String endDate,
                                                   @Param("statType") String statType);

    /**
     * 获取窗口趋势数据
     * @param windowId 窗口ID
     * @param days 天数
     * @return 趋势数据列表
     */
    List<Map<String, Object>> getWindowTrendData(@Param("windowId") Long windowId,
                                                @Param("days") Integer days);

    /**
     * 获取窗口订单状态统计
     * @param windowId 窗口ID
     * @param date 统计日期
     * @return 订单状态统计
     */
    Map<String, Object> getWindowOrderStatusStats(@Param("windowId") Long windowId,
                                                 @Param("date") String date);

    /**
     * 获取窗口热门菜品排行
     * @param windowId 窗口ID
     * @param timeRange 时间范围
     * @param limit 返回数量
     * @return 热门菜品列表
     */
    List<Map<String, Object>> getWindowHotDishes(@Param("windowId") Long windowId,
                                                @Param("timeRange") String timeRange,
                                                @Param("limit") Integer limit);

    /**
     * 获取窗口营业时段统计
     * @param windowId 窗口ID
     * @param date 统计日期
     * @return 时段统计数据
     */
    List<Map<String, Object>> getWindowHourlyStats(@Param("windowId") Long windowId,
                                                  @Param("date") String date);

    /**
     * 获取窗口支付方式统计
     * @param windowId 窗口ID
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 支付方式统计
     */
    List<Map<String, Object>> getWindowPaymentMethodStats(@Param("windowId") Long windowId,
                                                         @Param("startDate") String startDate,
                                                         @Param("endDate") String endDate);

    /**
     * 保存窗口统计数据
     * @param windowStatistics 统计数据
     * @return 影响行数
     */
    int insertWindowStatistics(WindowStatistics windowStatistics);

    /**
     * 更新窗口统计数据
     * @param windowStatistics 统计数据
     * @return 影响行数
     */
    int updateWindowStatistics(WindowStatistics windowStatistics);

    /**
     * 根据窗口ID和日期查询统计记录
     * @param windowId 窗口ID
     * @param statDate 统计日期
     * @param statType 统计类型
     * @return 统计记录
     */
    WindowStatistics getWindowStatisticsRecord(@Param("windowId") Long windowId,
                                              @Param("statDate") LocalDate statDate,
                                              @Param("statType") String statType);

    /**
     * 删除过期统计数据
     * @param beforeDate 删除此日期之前的数据
     * @return 删除行数
     */
    int deleteExpiredStatistics(@Param("beforeDate") LocalDate beforeDate);

    /**
     * 批量插入窗口统计数据
     * @param statisticsList 统计数据列表
     * @return 插入行数
     */
    int batchInsertWindowStatistics(@Param("list") List<WindowStatistics> statisticsList);

    /**
     * 获取窗口业务洞察数据
     * @param windowId 窗口ID
     * @param analysisType 分析类型
     * @return 洞察数据
     */
    Map<String, Object> getWindowBusinessInsights(@Param("windowId") Long windowId,
                                                 @Param("analysisType") String analysisType);
} 