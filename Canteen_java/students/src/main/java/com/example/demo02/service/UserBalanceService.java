package com.example.demo02.service;

import com.example.demo02.entity.UserBalanceLog;
import com.result.Result;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 用户余额服务接口
 */
public interface UserBalanceService {

    /**
     * 充值余额
     * @param userId 用户ID
     * @param amount 充值金额
     * @param paymentMethod 支付方式
     * @param remark 备注
     * @return 操作结果
     */
    boolean rechargeBalance(Long userId, BigDecimal amount, String paymentMethod, String remark);

    /**
     * 扣除余额
     * @param userId 用户ID
     * @param amount 扣除金额
     * @param orderId 关联订单ID
     * @param remark 备注
     * @return 操作结果
     */
    boolean deductBalance(Long userId, BigDecimal amount, Long orderId, String remark);

    /**
     * 退款余额
     * @param userId 用户ID
     * @param amount 退款金额
     * @param orderId 关联订单ID
     * @param remark 备注
     * @return 操作结果
     */
    boolean refundBalance(Long userId, BigDecimal amount, Long orderId, String remark);

    /**
     * 获取用户当前余额
     * @param userId 用户ID
     * @return 当前余额
     */
    BigDecimal getUserBalance(Long userId);

    /**
     * 获取用户余额记录
     * @param userId 用户ID
     * @param limit 限制条数
     * @return 余额记录列表
     */
    List<UserBalanceLog> getUserBalanceLogs(Long userId, Integer limit);

    /**
     * 验证支付密码
     * @param userId 用户ID
     * @param paymentPassword 支付密码
     * @return 验证结果
     */
    boolean verifyPaymentPassword(Long userId, String paymentPassword);

    /**
     * 设置支付密码
     * @param userId 用户ID
     * @param paymentPassword 支付密码
     * @return 操作结果
     */
    boolean setPaymentPassword(Long userId, String paymentPassword);

    /**
     * 检查余额是否足够
     * @param userId 用户ID
     * @param amount 需要的金额
     * @return 是否足够
     */
    boolean hasEnoughBalance(Long userId, BigDecimal amount);

    /**
     * 冻结余额
     * @param userId 用户ID
     * @param amount 冻结金额
     * @param reason 冻结原因
     * @return 操作结果
     */
    boolean freezeBalance(Long userId, BigDecimal amount, String reason);

    /**
     * 解冻余额
     * @param userId 用户ID
     * @param amount 解冻金额
     * @param reason 解冻原因
     * @return 操作结果
     */
    boolean unfreezeBalance(Long userId, BigDecimal amount, String reason);

    /**
     * 获取用户消费统计
     * @param userId 用户ID
     * @return 消费统计信息
     */
    BigDecimal getUserConsumptionTotal(Long userId);

    /**
     * 获取用户充值统计
     * @param userId 用户ID
     * @return 充值统计信息
     */
    BigDecimal getUserRechargeTotal(Long userId);

    /**
     * 获取用户余额信息
     * @param userId 用户ID
     * @return 余额信息
     */
    Result<Map<String, Object>> getUserBalanceInfo(Long userId);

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