package com.example.demo03.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.demo03.dto.WindowWithdrawApplyDTO;
import com.example.demo03.entity.WindowWithdrawRecord;
import com.result.Result;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 窗口提现服务接口
 */
public interface WindowWithdrawService {

    /**
     * 获取窗口提现信息汇总
     * @param windowId 窗口ID
     * @return 提现信息汇总
     */
    Result<Map<String, Object>> getWithdrawInfo(Long windowId);

    /**
     * 申请提现
     * @param applyDTO 提现申请数据
     * @return 提现记录ID
     */
    Result<Long> applyWithdraw(WindowWithdrawApplyDTO applyDTO);

    /**
     * 分页查询窗口提现记录
     * @param windowId 窗口ID
     * @param status 状态
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @param pageNum 页码
     * @param pageSize 页大小
     * @return 分页结果
     */
    Result<Page<WindowWithdrawRecord>> getWithdrawRecords(Long windowId, String status, 
                                                         LocalDateTime startDate, LocalDateTime endDate, 
                                                         int pageNum, int pageSize);

    /**
     * 获取窗口最近的提现记录
     * @param windowId 窗口ID
     * @param limit 记录数量限制
     * @return 提现记录列表
     */
    Result<List<WindowWithdrawRecord>> getRecentWithdrawRecords(Long windowId, Integer limit);

    /**
     * 获取窗口剩余提现次数
     * @param windowId 窗口ID
     * @return 剩余提现次数
     */
    Result<Integer> getRemainingWithdrawCount(Long windowId);

    /**
     * 获取窗口当天提现总金额
     * @param windowId 窗口ID
     * @return 提现总金额
     */
    Result<BigDecimal> getTodayWithdrawAmount(Long windowId);

    /**
     * 取消提现申请
     * @param windowId 窗口ID
     * @param withdrawId 提现记录ID
     * @return 是否成功
     */
    Result<Boolean> cancelWithdraw(Long windowId, Long withdrawId);
} 