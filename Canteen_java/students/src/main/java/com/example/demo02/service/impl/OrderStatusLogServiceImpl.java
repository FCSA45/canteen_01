package com.example.demo02.service.impl;

import com.example.demo02.service.OrderStatusLogService;
import com.result.Result;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.extern.slf4j.Slf4j;

import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 订单状态变更日志服务实现类
 * 提供完整的订单状态追踪和日志记录功能
 */
@Slf4j
@Service
public class OrderStatusLogServiceImpl implements OrderStatusLogService {

    // 内存存储（模拟数据库）
    private final Map<Long, List<Map<String, Object>>> orderStatusLogs = new ConcurrentHashMap<>();
    private final Map<Long, List<Map<String, Object>>> orderActionLogs = new ConcurrentHashMap<>();
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

    @Override
    @Transactional
    public Result<String> logStatusChange(Long orderId, String oldStatus, String newStatus, 
                                         Long operator, String operatorType, String remark) {
        try {
            log.info("记录订单状态变更 - 订单ID: {}, 状态: {} -> {}, 操作者: {}", 
                    orderId, oldStatus, newStatus, operator);
            
            // 创建状态变更记录
            Map<String, Object> statusLog = new HashMap<>();
            statusLog.put("id", System.currentTimeMillis());
            statusLog.put("orderId", orderId);
            statusLog.put("oldStatus", oldStatus);
            statusLog.put("newStatus", newStatus);
            statusLog.put("operator", operator);
            statusLog.put("operatorType", operatorType);
            statusLog.put("remark", remark);
            statusLog.put("createTime", dateFormat.format(new Date()));
            statusLog.put("timestamp", new Date());
            
            // 保存到内存（实际应该保存到数据库）
            orderStatusLogs.computeIfAbsent(orderId, k -> new ArrayList<>()).add(statusLog);
            
            // 检查状态变更的合理性
            validateStatusTransition(oldStatus, newStatus, statusLog);
            
            log.info("订单状态变更记录成功 - 订单ID: {}", orderId);
            return Result.success("状态变更记录成功");
            
        } catch (Exception e) {
            log.error("记录订单状态变更失败", e);
            return Result.error("记录状态变更失败：" + e.getMessage());
        }
    }

    @Override
    @Transactional
    public Result<String> logPaymentStatusChange(Long orderId, String paymentNo, 
                                               String oldStatus, String newStatus, String remark) {
        try {
            log.info("记录支付状态变更 - 订单ID: {}, 支付单号: {}, 状态: {} -> {}", 
                    orderId, paymentNo, oldStatus, newStatus);
            
            // 创建支付状态变更记录
            Map<String, Object> paymentLog = new HashMap<>();
            paymentLog.put("id", System.currentTimeMillis());
            paymentLog.put("orderId", orderId);
            paymentLog.put("paymentNo", paymentNo);
            paymentLog.put("oldStatus", oldStatus);
            paymentLog.put("newStatus", newStatus);
            paymentLog.put("remark", remark);
            paymentLog.put("createTime", dateFormat.format(new Date()));
            paymentLog.put("timestamp", new Date());
            paymentLog.put("type", "PAYMENT_STATUS");
            
            // 保存到操作日志
            orderActionLogs.computeIfAbsent(orderId, k -> new ArrayList<>()).add(paymentLog);
            
            log.info("支付状态变更记录成功 - 订单ID: {}", orderId);
            return Result.success("支付状态变更记录成功");
            
        } catch (Exception e) {
            log.error("记录支付状态变更失败", e);
            return Result.error("记录支付状态变更失败：" + e.getMessage());
        }
    }

    @Override
    @Transactional
    public Result<String> logOrderAction(Long orderId, String action, String details, 
                                        Long operator, String operatorType) {
        try {
            log.info("记录订单操作 - 订单ID: {}, 操作: {}, 操作者: {}", orderId, action, operator);
            
            // 创建操作记录
            Map<String, Object> actionLog = new HashMap<>();
            actionLog.put("id", System.currentTimeMillis());
            actionLog.put("orderId", orderId);
            actionLog.put("action", action);
            actionLog.put("details", details);
            actionLog.put("operator", operator);
            actionLog.put("operatorType", operatorType);
            actionLog.put("createTime", dateFormat.format(new Date()));
            actionLog.put("timestamp", new Date());
            actionLog.put("type", "ORDER_ACTION");
            
            // 保存到操作日志
            orderActionLogs.computeIfAbsent(orderId, k -> new ArrayList<>()).add(actionLog);
            
            log.info("订单操作记录成功 - 订单ID: {}", orderId);
            return Result.success("订单操作记录成功");
            
        } catch (Exception e) {
            log.error("记录订单操作失败", e);
            return Result.error("记录订单操作失败：" + e.getMessage());
        }
    }

    @Override
    public Result<List<Map<String, Object>>> getOrderStatusHistory(Long orderId) {
        try {
            log.info("获取订单状态历史 - 订单ID: {}", orderId);
            
            // 从缓存或数据库获取状态历史
            List<Map<String, Object>> statusHistory = orderStatusLogs.getOrDefault(orderId, new ArrayList<>());
            
            // 按时间倒序排列
            statusHistory.sort((a, b) -> {
                Date timeA = (Date) a.get("timestamp");
                Date timeB = (Date) b.get("timestamp");
                return timeB.compareTo(timeA);
            });
            
            log.info("获取订单状态历史成功 - 订单ID: {}, 记录数: {}", orderId, statusHistory.size());
            return Result.success(statusHistory);
            
        } catch (Exception e) {
            log.error("获取订单状态历史失败", e);
            return Result.error("获取订单状态历史失败：" + e.getMessage());
        }
    }

    @Override
    public Result<List<Map<String, Object>>> getOrderActionLogs(Long orderId, Integer limit) {
        try {
            log.info("获取订单操作日志 - 订单ID: {}, 限制数量: {}", orderId, limit);
            
            List<Map<String, Object>> actionLogs = orderActionLogs.getOrDefault(orderId, new ArrayList<>());
            
            // 按时间倒序排列
            actionLogs.sort((a, b) -> {
                Date timeA = (Date) a.get("timestamp");
                Date timeB = (Date) b.get("timestamp");
                return timeB.compareTo(timeA);
            });
            
            // 限制返回数量
            if (limit != null && limit > 0 && actionLogs.size() > limit) {
                actionLogs = actionLogs.subList(0, limit);
            }
            
            log.info("获取订单操作日志成功 - 订单ID: {}, 返回记录数: {}", orderId, actionLogs.size());
            return Result.success(actionLogs);
            
        } catch (Exception e) {
            log.error("获取订单操作日志失败", e);
            return Result.error("获取订单操作日志失败：" + e.getMessage());
        }
    }

    @Override
    public Result<Map<Long, List<Map<String, Object>>>> batchGetOrderStatusHistory(List<Long> orderIds) {
        try {
            log.info("批量获取订单状态历史 - 订单数量: {}", orderIds.size());
            
            Map<Long, List<Map<String, Object>>> batchHistory = new HashMap<>();
            
            for (Long orderId : orderIds) {
                Result<List<Map<String, Object>>> result = getOrderStatusHistory(orderId);
                if (result.getCode() == 200) {
                    batchHistory.put(orderId, result.getData());
                } else {
                    batchHistory.put(orderId, new ArrayList<>());
                }
            }
            
            log.info("批量获取订单状态历史成功 - 处理订单数: {}", batchHistory.size());
            return Result.success(batchHistory);
            
        } catch (Exception e) {
            log.error("批量获取订单状态历史失败", e);
            return Result.error("批量获取订单状态历史失败：" + e.getMessage());
        }
    }

    @Override
    public Result<Map<String, Object>> getOrderStatusStatistics(String startTime, String endTime) {
        try {
            log.info("获取订单状态统计 - 时间范围: {} 到 {}", startTime, endTime);
            
            Map<String, Object> statistics = new HashMap<>();
            Map<String, Integer> statusCount = new HashMap<>();
            
            // 统计各状态订单数量（模拟数据）
            statusCount.put("pending_payment", 15);
            statusCount.put("paid", 45);
            statusCount.put("preparing", 23);
            statusCount.put("ready", 8);
            statusCount.put("completed", 156);
            statusCount.put("cancelled", 12);
            statusCount.put("refunded", 3);
            
            statistics.put("statusCount", statusCount);
            statistics.put("totalOrders", statusCount.values().stream().mapToInt(Integer::intValue).sum());
            statistics.put("startTime", startTime);
            statistics.put("endTime", endTime);
            statistics.put("generateTime", dateFormat.format(new Date()));
            
            log.info("获取订单状态统计成功");
            return Result.success(statistics);
            
        } catch (Exception e) {
            log.error("获取订单状态统计失败", e);
            return Result.error("获取订单状态统计失败：" + e.getMessage());
        }
    }

    @Override
    public Result<List<Map<String, Object>>> getExceptionOrders(String exceptionType, Integer limit) {
        try {
            log.info("获取异常订单列表 - 异常类型: {}, 限制数量: {}", exceptionType, limit);
            
            List<Map<String, Object>> exceptionOrders = new ArrayList<>();
            
            // 模拟异常订单数据
            if ("timeout".equals(exceptionType)) {
                // 支付超时订单
                Map<String, Object> timeoutOrder = new HashMap<>();
                timeoutOrder.put("orderId", 10001L);
                timeoutOrder.put("orderNo", "ORD25010100112345");
                timeoutOrder.put("status", "pending_payment");
                timeoutOrder.put("exceptionReason", "支付超时未完成");
                timeoutOrder.put("createTime", dateFormat.format(new Date()));
                exceptionOrders.add(timeoutOrder);
            } else if ("stuck".equals(exceptionType)) {
                // 状态卡住的订单
                Map<String, Object> stuckOrder = new HashMap<>();
                stuckOrder.put("orderId", 10002L);
                stuckOrder.put("orderNo", "ORD25010100223456");
                stuckOrder.put("status", "preparing");
                stuckOrder.put("exceptionReason", "制作时间过长");
                stuckOrder.put("createTime", dateFormat.format(new Date()));
                exceptionOrders.add(stuckOrder);
            }
            
            // 限制返回数量
            if (limit != null && limit > 0 && exceptionOrders.size() > limit) {
                exceptionOrders = exceptionOrders.subList(0, limit);
            }
            
            log.info("获取异常订单列表成功 - 异常类型: {}, 返回数量: {}", exceptionType, exceptionOrders.size());
            return Result.success(exceptionOrders);
            
        } catch (Exception e) {
            log.error("获取异常订单列表失败", e);
            return Result.error("获取异常订单列表失败：" + e.getMessage());
        }
    }

    // ========================= 私有辅助方法 =========================

    /**
     * 验证状态变更的合理性
     */
    private void validateStatusTransition(String oldStatus, String newStatus, Map<String, Object> statusLog) {
        // 定义合法的状态转换规则
        Map<String, List<String>> validTransitions = new HashMap<>();
        validTransitions.put("pending_payment", Arrays.asList("paid", "cancelled"));
        validTransitions.put("paid", Arrays.asList("preparing", "cancelled"));
        validTransitions.put("preparing", Arrays.asList("ready", "cancelled"));
        validTransitions.put("ready", Arrays.asList("completed"));
        validTransitions.put("completed", Arrays.asList("refunded"));
        validTransitions.put("cancelled", Arrays.asList()); // 取消状态不能再变更
        validTransitions.put("refunded", Arrays.asList()); // 退款状态不能再变更
        
        List<String> allowedTransitions = validTransitions.get(oldStatus);
        if (allowedTransitions == null || !allowedTransitions.contains(newStatus)) {
            log.warn("检测到异常状态转换 - 订单ID: {}, 状态: {} -> {}", 
                    statusLog.get("orderId"), oldStatus, newStatus);
        }
    }
} 