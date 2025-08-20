package com.example.demo02.service.impl;

import com.example.demo02.service.PerformanceMonitorService;
import com.result.Result;
import org.springframework.stereotype.Service;
import lombok.extern.slf4j.Slf4j;

import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

/**
 * 性能监控服务实现类
 * 提供完整的性能监控、分析和预警功能
 */
@Slf4j
@Service
public class PerformanceMonitorServiceImpl implements PerformanceMonitorService {

    // 内存存储（模拟性能数据）
    private final Map<String, List<Map<String, Object>>> performanceData = new ConcurrentHashMap<>();
    private final Map<String, AtomicLong> performanceCounters = new ConcurrentHashMap<>();
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

    // 性能阈值配置
    private static final Map<String, Long> DEFAULT_THRESHOLDS = new HashMap<>();
    static {
        DEFAULT_THRESHOLDS.put("order_submit_max", 3000L);     // 订单提交最大耗时3秒
        DEFAULT_THRESHOLDS.put("payment_process_max", 5000L);  // 支付处理最大耗时5秒
        DEFAULT_THRESHOLDS.put("inventory_check_max", 1000L);  // 库存检查最大耗时1秒
        DEFAULT_THRESHOLDS.put("database_query_max", 500L);    // 数据库查询最大耗时500ms
    }

    @Override
    public Result<String> recordOrderPerformance(Long orderId, String phase, Long duration, Boolean success) {
        try {
            log.info("记录订单性能 - 订单ID: {}, 阶段: {}, 耗时: {}ms, 成功: {}", 
                    orderId, phase, duration, success);
            
            // 创建性能记录
            Map<String, Object> performanceRecord = new HashMap<>();
            performanceRecord.put("type", "order");
            performanceRecord.put("orderId", orderId);
            performanceRecord.put("phase", phase);
            performanceRecord.put("duration", duration);
            performanceRecord.put("success", success);
            performanceRecord.put("timestamp", new Date());
            performanceRecord.put("createTime", dateFormat.format(new Date()));
            
            // 保存到内存
            String key = "order_" + phase;
            performanceData.computeIfAbsent(key, k -> new ArrayList<>()).add(performanceRecord);
            
            // 更新计数器
            performanceCounters.computeIfAbsent(key + "_total", k -> new AtomicLong(0)).incrementAndGet();
            if (success) {
                performanceCounters.computeIfAbsent(key + "_success", k -> new AtomicLong(0)).incrementAndGet();
            } else {
                performanceCounters.computeIfAbsent(key + "_failure", k -> new AtomicLong(0)).incrementAndGet();
            }
            
            // 检查性能异常
            checkPerformanceThreshold("order_" + phase, duration);
            
            log.info("订单性能记录成功 - 订单ID: {}", orderId);
            return Result.success("性能记录成功");
            
        } catch (Exception e) {
            log.error("记录订单性能失败", e);
            return Result.error("记录性能失败：" + e.getMessage());
        }
    }

    @Override
    public Result<String> recordPaymentPerformance(String paymentNo, String method, Long duration, Boolean success) {
        try {
            log.info("记录支付性能 - 支付单号: {}, 方式: {}, 耗时: {}ms, 成功: {}", 
                    paymentNo, method, duration, success);
            
            // 创建性能记录
            Map<String, Object> performanceRecord = new HashMap<>();
            performanceRecord.put("type", "payment");
            performanceRecord.put("paymentNo", paymentNo);
            performanceRecord.put("method", method);
            performanceRecord.put("duration", duration);
            performanceRecord.put("success", success);
            performanceRecord.put("timestamp", new Date());
            performanceRecord.put("createTime", dateFormat.format(new Date()));
            
            // 保存到内存
            String key = "payment_" + method;
            performanceData.computeIfAbsent(key, k -> new ArrayList<>()).add(performanceRecord);
            
            // 更新计数器
            performanceCounters.computeIfAbsent(key + "_total", k -> new AtomicLong(0)).incrementAndGet();
            if (success) {
                performanceCounters.computeIfAbsent(key + "_success", k -> new AtomicLong(0)).incrementAndGet();
            } else {
                performanceCounters.computeIfAbsent(key + "_failure", k -> new AtomicLong(0)).incrementAndGet();
            }
            
            // 检查性能异常
            checkPerformanceThreshold("payment_process", duration);
            
            log.info("支付性能记录成功 - 支付单号: {}", paymentNo);
            return Result.success("性能记录成功");
            
        } catch (Exception e) {
            log.error("记录支付性能失败", e);
            return Result.error("记录性能失败：" + e.getMessage());
        }
    }

    @Override
    public Result<String> recordInventoryPerformance(String operation, Integer itemCount, Long duration, Boolean success) {
        try {
            log.info("记录库存性能 - 操作: {}, 商品数: {}, 耗时: {}ms, 成功: {}", 
                    operation, itemCount, duration, success);
            
            // 创建性能记录
            Map<String, Object> performanceRecord = new HashMap<>();
            performanceRecord.put("type", "inventory");
            performanceRecord.put("operation", operation);
            performanceRecord.put("itemCount", itemCount);
            performanceRecord.put("duration", duration);
            performanceRecord.put("success", success);
            performanceRecord.put("timestamp", new Date());
            performanceRecord.put("createTime", dateFormat.format(new Date()));
            
            // 保存到内存
            String key = "inventory_" + operation;
            performanceData.computeIfAbsent(key, k -> new ArrayList<>()).add(performanceRecord);
            
            // 更新计数器
            performanceCounters.computeIfAbsent(key + "_total", k -> new AtomicLong(0)).incrementAndGet();
            if (success) {
                performanceCounters.computeIfAbsent(key + "_success", k -> new AtomicLong(0)).incrementAndGet();
            } else {
                performanceCounters.computeIfAbsent(key + "_failure", k -> new AtomicLong(0)).incrementAndGet();
            }
            
            // 检查性能异常
            checkPerformanceThreshold("inventory_check", duration);
            
            log.info("库存性能记录成功 - 操作: {}", operation);
            return Result.success("性能记录成功");
            
        } catch (Exception e) {
            log.error("记录库存性能失败", e);
            return Result.error("记录性能失败：" + e.getMessage());
        }
    }

    @Override
    public Result<Map<String, Object>> getOrderPerformanceStats(String startTime, String endTime) {
        try {
            log.info("获取订单性能统计 - 时间范围: {} 到 {}", startTime, endTime);
            
            Map<String, Object> stats = new HashMap<>();
            
            // 计算各阶段平均耗时
            Map<String, Double> avgDurations = new HashMap<>();
            avgDurations.put("submit", calculateAverageDuration("order_submit"));
            avgDurations.put("payment", calculateAverageDuration("order_payment"));
            avgDurations.put("prepare", calculateAverageDuration("order_prepare"));
            avgDurations.put("complete", calculateAverageDuration("order_complete"));
            
            // 计算成功率
            Map<String, Double> successRates = new HashMap<>();
            successRates.put("submit", calculateSuccessRate("order_submit"));
            successRates.put("payment", calculateSuccessRate("order_payment"));
            successRates.put("prepare", calculateSuccessRate("order_prepare"));
            successRates.put("complete", calculateSuccessRate("order_complete"));
            
            // 计算总量
            Map<String, Long> totalCounts = new HashMap<>();
            totalCounts.put("submit", getTotalCount("order_submit_total"));
            totalCounts.put("payment", getTotalCount("order_payment_total"));
            totalCounts.put("prepare", getTotalCount("order_prepare_total"));
            totalCounts.put("complete", getTotalCount("order_complete_total"));
            
            stats.put("avgDurations", avgDurations);
            stats.put("successRates", successRates);
            stats.put("totalCounts", totalCounts);
            stats.put("startTime", startTime);
            stats.put("endTime", endTime);
            stats.put("generateTime", dateFormat.format(new Date()));
            
            log.info("订单性能统计获取成功");
            return Result.success(stats);
            
        } catch (Exception e) {
            log.error("获取订单性能统计失败", e);
            return Result.error("获取性能统计失败：" + e.getMessage());
        }
    }

    @Override
    public Result<Map<String, Object>> getPaymentPerformanceStats(String startTime, String endTime) {
        try {
            log.info("获取支付性能统计 - 时间范围: {} 到 {}", startTime, endTime);
            
            Map<String, Object> stats = new HashMap<>();
            
            // 按支付方式统计
            Map<String, Map<String, Object>> methodStats = new HashMap<>();
            String[] methods = {"alipay", "wechat", "balance"};
            
            for (String method : methods) {
                Map<String, Object> methodStat = new HashMap<>();
                methodStat.put("avgDuration", calculateAverageDuration("payment_" + method));
                methodStat.put("successRate", calculateSuccessRate("payment_" + method));
                methodStat.put("totalCount", getTotalCount("payment_" + method + "_total"));
                methodStats.put(method, methodStat);
            }
            
            stats.put("methodStats", methodStats);
            stats.put("startTime", startTime);
            stats.put("endTime", endTime);
            stats.put("generateTime", dateFormat.format(new Date()));
            
            log.info("支付性能统计获取成功");
            return Result.success(stats);
            
        } catch (Exception e) {
            log.error("获取支付性能统计失败", e);
            return Result.error("获取性能统计失败：" + e.getMessage());
        }
    }

    @Override
    public Result<Map<String, Object>> getInventoryPerformanceStats(String startTime, String endTime) {
        try {
            log.info("获取库存性能统计 - 时间范围: {} 到 {}", startTime, endTime);
            
            Map<String, Object> stats = new HashMap<>();
            
            // 按操作类型统计
            Map<String, Map<String, Object>> operationStats = new HashMap<>();
            String[] operations = {"check", "reserve", "deduct", "release"};
            
            for (String operation : operations) {
                Map<String, Object> operationStat = new HashMap<>();
                operationStat.put("avgDuration", calculateAverageDuration("inventory_" + operation));
                operationStat.put("successRate", calculateSuccessRate("inventory_" + operation));
                operationStat.put("totalCount", getTotalCount("inventory_" + operation + "_total"));
                operationStats.put(operation, operationStat);
            }
            
            stats.put("operationStats", operationStats);
            stats.put("startTime", startTime);
            stats.put("endTime", endTime);
            stats.put("generateTime", dateFormat.format(new Date()));
            
            log.info("库存性能统计获取成功");
            return Result.success(stats);
            
        } catch (Exception e) {
            log.error("获取库存性能统计失败", e);
            return Result.error("获取性能统计失败：" + e.getMessage());
        }
    }

    @Override
    public Result<Map<String, Object>> getSystemPerformanceOverview() {
        try {
            log.info("获取系统性能概览");
            
            Map<String, Object> overview = new HashMap<>();
            
            // 整体统计
            overview.put("totalOrders", getTotalCount("order_submit_total"));
            overview.put("totalPayments", getTotalCount("payment_alipay_total") + 
                                        getTotalCount("payment_wechat_total") + 
                                        getTotalCount("payment_balance_total"));
            overview.put("totalInventoryOps", getTotalCount("inventory_check_total"));
            
            // 平均性能
            overview.put("avgOrderDuration", calculateAverageDuration("order_submit"));
            overview.put("avgPaymentDuration", (calculateAverageDuration("payment_alipay") + 
                                              calculateAverageDuration("payment_wechat") + 
                                              calculateAverageDuration("payment_balance")) / 3);
            overview.put("avgInventoryDuration", calculateAverageDuration("inventory_check"));
            
            // 成功率
            overview.put("orderSuccessRate", calculateSuccessRate("order_submit"));
            overview.put("paymentSuccessRate", (calculateSuccessRate("payment_alipay") + 
                                               calculateSuccessRate("payment_wechat") + 
                                               calculateSuccessRate("payment_balance")) / 3);
            overview.put("inventorySuccessRate", calculateSuccessRate("inventory_check"));
            
            overview.put("generateTime", dateFormat.format(new Date()));
            
            log.info("系统性能概览获取成功");
            return Result.success(overview);
            
        } catch (Exception e) {
            log.error("获取系统性能概览失败", e);
            return Result.error("获取性能概览失败：" + e.getMessage());
        }
    }

    @Override
    public Result<List<Map<String, Object>>> checkPerformanceAnomalies(Map<String, Object> thresholds) {
        try {
            log.info("检查性能异常");
            
            List<Map<String, Object>> anomalies = new ArrayList<>();
            
            // 使用默认阈值或传入的阈值
            Map<String, Long> checkThresholds = thresholds != null ? 
                convertThresholds(thresholds) : DEFAULT_THRESHOLDS;
            
            // 检查各项指标
            for (Map.Entry<String, Long> entry : checkThresholds.entrySet()) {
                String metric = entry.getKey();
                Long threshold = entry.getValue();
                
                // 模拟异常检查
                if (metric.contains("order")) {
                    Double avgDuration = calculateAverageDuration("order_submit");
                    if (avgDuration > threshold) {
                        Map<String, Object> anomaly = new HashMap<>();
                        anomaly.put("type", "performance_anomaly");
                        anomaly.put("metric", metric);
                        anomaly.put("currentValue", avgDuration);
                        anomaly.put("threshold", threshold);
                        anomaly.put("severity", avgDuration > threshold * 2 ? "HIGH" : "MEDIUM");
                        anomaly.put("detectTime", dateFormat.format(new Date()));
                        anomalies.add(anomaly);
                    }
                }
            }
            
            log.info("性能异常检查完成，发现异常: {} 个", anomalies.size());
            return Result.success(anomalies);
            
        } catch (Exception e) {
            log.error("检查性能异常失败", e);
            return Result.error("检查性能异常失败：" + e.getMessage());
        }
    }

    @Override
    public Result<Map<String, Object>> getPerformanceTrend(String metric, String period) {
        try {
            log.info("获取性能趋势 - 指标: {}, 周期: {}", metric, period);
            
            Map<String, Object> trend = new HashMap<>();
            
            // 模拟趋势数据
            List<Map<String, Object>> trendData = new ArrayList<>();
            for (int i = 0; i < 24; i++) { // 24小时趋势
                Map<String, Object> point = new HashMap<>();
                point.put("time", String.format("%02d:00", i));
                point.put("value", Math.random() * 1000 + 500); // 模拟数据
                trendData.add(point);
            }
            
            trend.put("metric", metric);
            trend.put("period", period);
            trend.put("data", trendData);
            trend.put("generateTime", dateFormat.format(new Date()));
            
            log.info("性能趋势获取成功 - 指标: {}", metric);
            return Result.success(trend);
            
        } catch (Exception e) {
            log.error("获取性能趋势失败", e);
            return Result.error("获取性能趋势失败：" + e.getMessage());
        }
    }

    // ========================= 私有辅助方法 =========================

    /**
     * 计算平均耗时
     */
    private Double calculateAverageDuration(String key) {
        List<Map<String, Object>> records = performanceData.get(key);
        if (records == null || records.isEmpty()) {
            return 0.0;
        }
        
        double totalDuration = records.stream()
                .mapToLong(record -> (Long) record.get("duration"))
                .average()
                .orElse(0.0);
        
        return totalDuration;
    }

    /**
     * 计算成功率
     */
    private Double calculateSuccessRate(String key) {
        Long total = getTotalCount(key + "_total");
        Long success = getTotalCount(key + "_success");
        
        if (total == 0) {
            return 0.0;
        }
        
        return (double) success / total * 100;
    }

    /**
     * 获取总计数
     */
    private Long getTotalCount(String key) {
        AtomicLong counter = performanceCounters.get(key);
        return counter != null ? counter.get() : 0L;
    }

    /**
     * 检查性能阈值
     */
    private void checkPerformanceThreshold(String metric, Long duration) {
        Long threshold = DEFAULT_THRESHOLDS.get(metric + "_max");
        if (threshold != null && duration > threshold) {
            log.warn("性能异常 - 指标: {}, 耗时: {}ms, 阈值: {}ms", metric, duration, threshold);
        }
    }

    /**
     * 转换阈值配置
     */
    private Map<String, Long> convertThresholds(Map<String, Object> thresholds) {
        Map<String, Long> converted = new HashMap<>();
        for (Map.Entry<String, Object> entry : thresholds.entrySet()) {
            converted.put(entry.getKey(), Long.valueOf(entry.getValue().toString()));
        }
        return converted;
    }
} 