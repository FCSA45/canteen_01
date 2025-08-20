package com.example.demo03.service;


import com.example.demo03.entity.Order;
import com.result.Result;

import java.util.List;
import java.util.Map;

/**
 * 窗口订单服务接口
 */
public interface WindowOrderService {
    
    /**
     * 获取待处理订单列表
     */
    Result<List<Order>> getPendingOrders(Long windowId);
    
    /**
     * 获取制作中订单列表
     */
    Result<List<Order>> getProcessingOrders(Long windowId);
    
    /**
     * 获取已完成订单列表
     */
    Result<List<Order>> getCompletedOrders(Long windowId);
    
    /**
     * 接单操作
     */
    Result<String> acceptOrder(Long orderId, Long windowId);
    
    /**
     * 完成制作操作（状态改为ready）
     */
    Result<String> completeOrder(Long orderId, Long windowId);
    
    /**
     * 验证取餐码并完成订单
     */
    Result<String> verifyPickupCodeAndComplete(Long orderId, Long windowId, String pickupCode);
    
    /**
     * 取消订单
     */
    Result<String> cancelOrder(Long orderId, Long windowId, String reason);
    
    /**
     * 获取订单详情
     */
    Result<Map<String, Object>> getOrderDetail(Long orderId, Long windowId);
    
    /**
     * 获取今日订单统计
     */
    Result<Map<String, Object>> getTodayStats(Long windowId);
    
    /**
     * 获取订单状态统计
     */
    Result<List<Map<String, Object>>> getOrderStatusStats(Long windowId);
    
    /**
     * 获取退款订单列表
     */
    Result<List<Order>> getRefundOrders(Long windowId);
} 