package com.example.demo02.service;

import com.result.Result;
import java.math.BigDecimal;
import java.util.Map;

/**
 * 用户钱包服务接口
 */
public interface UserWalletService {
    
    /**
     * 获取用户余额信息
     * @param userId 用户ID
     * @return 余额信息
     */
    Result<Map<String, Object>> getUserBalance(Long userId);
    
    /**
     * 获取用户余额日志（分页）
     * @param userId 用户ID
     * @param page 页码
     * @param size 每页大小
     * @param type 类型筛选（可选）
     * @param startDate 开始日期（可选）
     * @param endDate 结束日期（可选）
     * @return 分页的余额日志
     */
    Result<Map<String, Object>> getUserBalanceLogs(Long userId, Integer page, Integer size, 
                                                   String type, String startDate, String endDate);
    
    /**
     * 获取用户消费统计
     * @param userId 用户ID
     * @param period 统计周期（month/quarter/year）
     * @return 消费统计数据
     */
    Result<Map<String, Object>> getUserConsumptionStats(Long userId, String period);
    
    /**
     * 用户充值
     * @param userId 用户ID
     * @param amount 充值金额
     * @param paymentMethod 支付方式
     * @return 充值结果
     */
    Result<Map<String, Object>> rechargeBalance(Long userId, BigDecimal amount, String paymentMethod);
    
    /**
     * 检查用户余额是否充足
     * @param userId 用户ID
     * @param amount 需要的金额
     * @return 是否充足
     */
    Result<Boolean> checkBalanceSufficient(Long userId, BigDecimal amount);
} 