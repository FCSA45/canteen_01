package com.example.demo03.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.demo03.entity.WindowWithdrawRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 窗口提现记录Mapper接口
 */
@Mapper
public interface WindowWithdrawRecordMapper extends BaseMapper<WindowWithdrawRecord> {

    /**
     * 分页查询窗口提现记录
     * @param page 分页参数
     * @param windowId 窗口ID
     * @param status 状态
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 分页结果
     */
    Page<WindowWithdrawRecord> selectWindowWithdrawRecords(
            Page<WindowWithdrawRecord> page,
            @Param("windowId") Long windowId,
            @Param("status") String status,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);
    
    /**
     * 获取窗口最近的提现记录
     * @param windowId 窗口ID
     * @param limit 记录数量限制
     * @return 提现记录列表
     */
    List<WindowWithdrawRecord> selectRecentWithdrawRecords(@Param("windowId") Long windowId, @Param("limit") Integer limit);
    
    /**
     * 获取窗口当天提现次数
     * @param windowId 窗口ID
     * @return 提现次数
     */
    Integer countTodayWithdraws(@Param("windowId") Long windowId);
    
    /**
     * 获取窗口当天提现总金额
     * @param windowId 窗口ID
     * @return 提现总金额
     */
    BigDecimal sumTodayWithdrawAmount(@Param("windowId") Long windowId);
    
    /**
     * 获取窗口的剩余提现次数
     * @param windowId 窗口ID
     * @param maxWithdrawsPerDay 每日最大提现次数
     * @return 剩余提现次数
     */
    Integer getRemainingWithdrawCount(@Param("windowId") Long windowId, @Param("maxWithdrawsPerDay") Integer maxWithdrawsPerDay);
} 