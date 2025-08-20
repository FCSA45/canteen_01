package com.example.demo02.service;

/**
 * 订单超时处理服务接口
 * 负责处理订单的各种超时场景
 */
public interface OrderTimeoutService {
    
    /**
     * 启动订单支付后的超时检查任务
     * 如果1小时内mobile端不接单，则自动取消订单并退款
     * @param orderId 订单ID
     */
    void startPaymentTimeoutTask(Long orderId);
    
    /**
     * 启动订单制作完成后的超时检查任务
     * 如果2小时内用户不确认取餐，则自动确认完成
     * @param orderId 订单ID
     */
    void startPickupTimeoutTask(Long orderId);
    
    /**
     * 取消订单的超时任务
     * @param orderId 订单ID
     * @param taskType 任务类型（payment_timeout, pickup_timeout）
     */
    void cancelTimeoutTask(Long orderId, String taskType);
    
    /**
     * 处理支付超时的订单（自动取消并退款）
     * @param orderId 订单ID
     */
    void handlePaymentTimeout(Long orderId);
    
    /**
     * 处理取餐超时的订单（自动确认完成）
     * @param orderId 订单ID
     */
    void handlePickupTimeout(Long orderId);
    
    /**
     * 启动超时处理服务
     */
    void startTimeoutService();
    
    /**
     * 停止超时处理服务
     */
    void stopTimeoutService();
    
    /**
     * 从数据库恢复未完成的超时任务
     * 服务重启时调用，重新创建超时任务
     */
    void recoverTimeoutTasks();
    
    /**
     * 获取当前活跃的超时任务数量
     * @return 任务数量统计
     */
    int getActiveTaskCount();
} 