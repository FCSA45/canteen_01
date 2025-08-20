package com.example.demo03.service;

/**
 * 自动接单服务接口
 */
public interface AutoAcceptOrderService {
    
    /**
     * 启用指定窗口的自动接单功能
     * @param windowId 窗口ID
     * @param defaultEstimatedTime 默认预计时间（分钟）
     * @return 是否成功
     */
    boolean enableAutoAccept(Long windowId, Integer defaultEstimatedTime);
    
    /**
     * 禁用指定窗口的自动接单功能
     * @param windowId 窗口ID
     * @return 是否成功
     */
    boolean disableAutoAccept(Long windowId);
    
    /**
     * 检查指定窗口是否启用了自动接单
     * @param windowId 窗口ID
     * @return 是否启用
     */
    boolean isAutoAcceptEnabled(Long windowId);
    
    /**
     * 获取指定窗口的默认预计时间
     * @param windowId 窗口ID
     * @return 默认预计时间（分钟）
     */
    Integer getDefaultEstimatedTime(Long windowId);
    
    /**
     * 设置指定窗口的默认预计时间
     * @param windowId 窗口ID
     * @param estimatedTime 预计时间（分钟）
     * @return 是否成功
     */
    boolean setDefaultEstimatedTime(Long windowId, Integer estimatedTime);
    
    /**
     * 获取指定窗口的自动接单延迟时间
     * @param windowId 窗口ID
     * @return 延迟时间（秒）
     */
    Integer getAutoAcceptDelay(Long windowId);
    
    /**
     * 设置指定窗口的自动接单延迟时间
     * @param windowId 窗口ID
     * @param delaySeconds 延迟时间（秒）
     * @return 是否成功
     */
    boolean setAutoAcceptDelay(Long windowId, Integer delaySeconds);
    
    /**
     * 处理新订单（检查是否需要自动接单）
     * @param orderId 订单ID
     */
    void handleNewOrder(Long orderId);
    
    /**
     * 开始自动接单定时任务
     */
    void startAutoAcceptTask();
    
    /**
     * 停止自动接单定时任务
     */
    void stopAutoAcceptTask();
} 