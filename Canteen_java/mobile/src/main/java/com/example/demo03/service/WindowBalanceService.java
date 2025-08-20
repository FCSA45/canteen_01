package com.example.demo03.service;

import com.example.demo03.entity.WindowBalance;
import com.example.demo03.entity.WindowBalanceLog;
import com.result.Result;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 窗口余额服务接口
 */
public interface WindowBalanceService {

    /**
     * 获取窗口余额
     * @param windowId 窗口ID
     * @return 当前余额
     */
    Result<BigDecimal> getWindowBalance(Long windowId);

    /**
     * 获取窗口余额信息
     * @param windowId 窗口ID
     * @return 余额信息
     */
    Result<WindowBalance> getWindowBalanceInfo(Long windowId);

    /**
     * 增加收入
     * @param windowId 窗口ID
     * @param amount 金额
     * @param source 来源
     * @param description 描述
     * @return 操作结果
     */
    Result<Boolean> addIncome(Long windowId, BigDecimal amount, String source, String description);

    /**
     * 冻结余额
     * @param windowId 窗口ID
     * @param amount 冻结金额
     * @return 操作结果
     */
    Result<Boolean> freezeBalance(Long windowId, BigDecimal amount);

    /**
     * 解冻余额
     * @param windowId 窗口ID
     * @param amount 解冻金额
     * @return 操作结果
     */
    Result<Boolean> unfreezeBalance(Long windowId, BigDecimal amount);

    /**
     * 提现扣除（从冻结余额中扣除）
     * @param windowId 窗口ID
     * @param amount 提现金额
     * @param description 描述
     * @return 操作结果
     */
    Result<Boolean> withdrawDeduct(Long windowId, BigDecimal amount, String description);

    /**
     * 检查余额是否充足
     * @param windowId 窗口ID
     * @param amount 需要的金额
     * @return 是否充足
     */
    Result<Boolean> hasEnoughBalance(Long windowId, BigDecimal amount);

    /**
     * 获取窗口余额变动日志
     * @param windowId 窗口ID
     * @param limit 限制条数
     * @return 日志列表
     */
    Result<List<WindowBalanceLog>> getBalanceLogs(Long windowId, Integer limit);

    /**
     * 获取窗口余额统计信息
     * @param windowId 窗口ID
     * @return 统计信息
     */
    Result<Map<String, Object>> getBalanceStats(Long windowId);

    /**
     * 初始化窗口余额账户
     * @param windowId 窗口ID
     * @return 操作结果
     */
    Result<Boolean> initWindowBalance(Long windowId);
} 