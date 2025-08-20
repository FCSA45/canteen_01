package com.example.demo02.service;

import com.result.Result;

import java.util.List;
import java.util.Map;

/**
 * 性能监控服务接口
 * 提供系统性能监控、分析和预警功能
 */
public interface PerformanceMonitorService {

    /**
     * 记录订单性能数据
     * @param orderId 订单ID
     * @param phase 处理阶段（如：submit、validate、process等）
     * @param duration 处理耗时（毫秒）
     * @param success 是否成功
     * @return 操作结果
     */
    Result<String> recordOrderPerformance(Long orderId, String phase, Long duration, Boolean success);

    /**
     * 记录支付性能数据
     * @param paymentNo 支付单号
     * @param method 支付方式（alipay、wechat、balance）
     * @param duration 处理耗时（毫秒）
     * @param success 是否成功
     * @return 操作结果
     */
    Result<String> recordPaymentPerformance(String paymentNo, String method, Long duration, Boolean success);

    /**
     * 记录库存操作性能数据
     * @param operation 操作类型（check、reserve、deduct、release）
     * @param itemCount 涉及商品数量
     * @param duration 处理耗时（毫秒）
     * @param success 是否成功
     * @return 操作结果
     */
    Result<String> recordInventoryPerformance(String operation, Integer itemCount, Long duration, Boolean success);

    /**
     * 获取订单性能统计
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 订单性能统计数据
     */
    Result<Map<String, Object>> getOrderPerformanceStats(String startTime, String endTime);

    /**
     * 获取支付性能统计
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 支付性能统计数据
     */
    Result<Map<String, Object>> getPaymentPerformanceStats(String startTime, String endTime);

    /**
     * 获取库存操作性能统计
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 库存性能统计数据
     */
    Result<Map<String, Object>> getInventoryPerformanceStats(String startTime, String endTime);

    /**
     * 获取系统性能概览
     * @return 系统整体性能数据
     */
    Result<Map<String, Object>> getSystemPerformanceOverview();

    /**
     * 检查性能异常
     * @param thresholds 性能阈值配置
     * @return 性能异常列表
     */
    Result<List<Map<String, Object>>> checkPerformanceAnomalies(Map<String, Object> thresholds);

    /**
     * 获取性能趋势分析
     * @param metric 指标名称
     * @param period 时间周期（hour、day、week、month）
     * @return 性能趋势数据
     */
    Result<Map<String, Object>> getPerformanceTrend(String metric, String period);
} 