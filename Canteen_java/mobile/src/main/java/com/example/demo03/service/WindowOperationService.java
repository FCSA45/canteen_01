package com.example.demo03.service;

/**
 * 窗口操作服务接口
 * 专为窗口阿姨提供的业务功能
 */
public interface WindowOperationService {
    
    /**
     * 开始营业
     * @param windowId 窗口ID
     * @return 操作结果
     */
    boolean openWindow(Long windowId);
    
    /**
     * 停止营业/打烊
     * @param windowId 窗口ID
     * @return 操作结果
     */
    boolean closeWindow(Long windowId);
    
    /**
     * 更新菜品库存
     * @param windowId 窗口ID
     * @param dishId 菜品ID
     * @param stock 库存数量
     * @return 操作结果
     */
    boolean updateDishStock(Long windowId, Long dishId, Integer stock);
    
    /**
     * 菜品上架
     * @param windowId 窗口ID
     * @param dishId 菜品ID
     * @return 操作结果
     */
    boolean addDishToWindow(Long windowId, Long dishId);
    
    /**
     * 菜品下架
     * @param windowId 窗口ID
     * @param dishId 菜品ID
     * @return 操作结果
     */
    boolean removeDishFromWindow(Long windowId, Long dishId);
    
    /**
     * 获取今日销售统计
     * @param windowId 窗口ID
     * @return 销售统计数据
     */
    Object getTodaySalesStatistics(Long windowId);
} 