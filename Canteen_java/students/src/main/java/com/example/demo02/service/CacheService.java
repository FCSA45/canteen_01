package com.example.demo02.service;

/**
 * 缓存服务接口
 */
public interface CacheService {
    void updateOrderStatusCache(Long orderId, String newStatus);
} 