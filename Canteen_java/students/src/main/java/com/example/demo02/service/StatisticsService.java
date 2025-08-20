package com.example.demo02.service;

/**
 * 统计服务接口
 */
public interface StatisticsService {
    void updateOrderStatistics(Long restaurantId, Long orderId);
    void updateCancelledOrderStatistics(Long orderId);
} 