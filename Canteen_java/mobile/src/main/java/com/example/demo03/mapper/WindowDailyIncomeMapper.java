package com.example.demo03.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.demo03.entity.WindowDailyIncome;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * 窗口每日收入汇总Mapper接口
 */
@Mapper
public interface WindowDailyIncomeMapper extends BaseMapper<WindowDailyIncome> {

    /**
     * 获取窗口指定日期的收入信息
     * @param windowId 窗口ID
     * @param date 日期
     * @return 收入信息
     */
    WindowDailyIncome selectByWindowIdAndDate(@Param("windowId") Long windowId, 
                                             @Param("date") LocalDate date);

    /**
     * 获取窗口指定日期范围的收入信息列表
     * @param windowId 窗口ID
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 收入信息列表
     */
    List<WindowDailyIncome> selectByWindowIdAndDateRange(@Param("windowId") Long windowId, 
                                                       @Param("startDate") LocalDate startDate,
                                                       @Param("endDate") LocalDate endDate);

    /**
     * 获取窗口指定月份的收入总和
     * @param windowId 窗口ID
     * @param year 年份
     * @param month 月份
     * @return 月收入总和
     */
    BigDecimal sumMonthlyIncome(@Param("windowId") Long windowId,
                               @Param("year") Integer year, 
                               @Param("month") Integer month);

    /**
     * 获取窗口指定日期范围内的收入统计
     * @param windowId 窗口ID
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 统计数据
     */
    Map<String, Object> getIncomeSummary(@Param("windowId") Long windowId,
                                        @Param("startDate") LocalDate startDate,
                                        @Param("endDate") LocalDate endDate);

    /**
     * 从窗口余额日志同步到每日收入表
     * @param date 日期
     * @return 影响行数
     */
    int syncFromBalanceLogs(@Param("date") LocalDate date);
} 