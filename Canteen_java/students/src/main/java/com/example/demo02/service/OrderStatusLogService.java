package com.example.demo02.service;

import com.result.Result;
import java.util.List;
import java.util.Map;

/**
 * 订单状态变更日志服务接口
 * 记录订单生命周期中的所有状态变更
 */
public interface OrderStatusLogService {
    
    /**
     * 记录订单状态变更
     * @param orderId 订单ID
     * @param oldStatus 原状态
     * @param newStatus 新状态
     * @param operator 操作者
     * @param operatorType 操作者类型（user/admin/system）
     * @param remark 备注
     * @return 操作结果
     */
    Result<String> logStatusChange(Long orderId, String oldStatus, String newStatus, 
                                  Long operator, String operatorType, String remark);
    
    /**
     * 记录支付状态变更
     * @param orderId 订单ID
     * @param paymentNo 支付单号
     * @param oldStatus 原支付状态
     * @param newStatus 新支付状态
     * @param remark 备注
     * @return 操作结果
     */
    Result<String> logPaymentStatusChange(Long orderId, String paymentNo, 
                                         String oldStatus, String newStatus, String remark);
    
    /**
     * 记录订单关键操作
     * @param orderId 订单ID
     * @param action 操作类型
     * @param details 操作详情
     * @param operator 操作者
     * @param operatorType 操作者类型
     * @return 操作结果
     */
    Result<String> logOrderAction(Long orderId, String action, String details, 
                                 Long operator, String operatorType);
    
    /**
     * 获取订单状态变更历史
     * @param orderId 订单ID
     * @return 状态变更历史
     */
    Result<List<Map<String, Object>>> getOrderStatusHistory(Long orderId);
    
    /**
     * 获取订单操作日志
     * @param orderId 订单ID
     * @param limit 记录数量限制
     * @return 操作日志
     */
    Result<List<Map<String, Object>>> getOrderActionLogs(Long orderId, Integer limit);
    
    /**
     * 批量获取订单状态历史
     * @param orderIds 订单ID列表
     * @return 状态历史映射
     */
    Result<Map<Long, List<Map<String, Object>>>> batchGetOrderStatusHistory(List<Long> orderIds);
    
    /**
     * 统计订单状态分布
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 状态分布统计
     */
    Result<Map<String, Object>> getOrderStatusStatistics(String startTime, String endTime);
    
    /**
     * 获取异常订单列表
     * @param exceptionType 异常类型
     * @param limit 记录数量限制
     * @return 异常订单列表
     */
    Result<List<Map<String, Object>>> getExceptionOrders(String exceptionType, Integer limit);
} 