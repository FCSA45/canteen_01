package com.example.demo02.service;

import com.result.Result;
import java.util.List;
import java.util.Map;

/**
 * 库存管理服务接口
 * 负责菜品库存检查、扣减、恢复等操作
 */
public interface InventoryService {
    
    /**
     * 检查菜品库存是否充足
     * @param dishId 菜品ID
     * @param quantity 需要数量
     * @return 是否充足
     */
    Result<Boolean> checkInventory(Long dishId, Integer quantity);
    
    /**
     * 批量检查菜品库存
     * @param items 菜品ID和数量的映射
     * @return 检查结果
     */
    Result<Map<Long, Boolean>> batchCheckInventory(Map<Long, Integer> items);
    
    /**
     * 预占库存（下单时调用）
     * @param orderId 订单ID
     * @param items 菜品ID和数量的映射
     * @return 预占结果
     */
    Result<String> reserveInventory(Long orderId, Map<Long, Integer> items);
    
    /**
     * 确认库存扣减（支付成功后调用）
     * @param orderId 订单ID
     * @return 扣减结果
     */
    Result<String> confirmInventoryDeduction(Long orderId);
    
    /**
     * 释放预占库存（订单取消时调用）
     * @param orderId 订单ID
     * @return 释放结果
     */
    Result<String> releaseReservedInventory(Long orderId);
    
    /**
     * 恢复库存（退款时调用）
     * @param orderId 订单ID
     * @param items 需要恢复的菜品ID和数量
     * @return 恢复结果
     */
    Result<String> restoreInventory(Long orderId, Map<Long, Integer> items);
    
    /**
     * 获取菜品当前库存
     * @param dishId 菜品ID
     * @return 库存数量
     */
    Result<Integer> getCurrentInventory(Long dishId);
    
    /**
     * 批量获取菜品库存
     * @param dishIds 菜品ID列表
     * @return 库存信息
     */
    Result<Map<Long, Integer>> batchGetInventory(List<Long> dishIds);
    
    /**
     * 更新菜品库存
     * @param dishId 菜品ID
     * @param quantity 新库存数量
     * @return 更新结果
     */
    Result<String> updateInventory(Long dishId, Integer quantity);
    
    /**
     * 获取库存预警信息
     * @param threshold 预警阈值
     * @return 预警菜品列表
     */
    Result<List<Map<String, Object>>> getInventoryAlerts(Integer threshold);
    
    /**
     * 获取库存变动记录
     * @param dishId 菜品ID
     * @param limit 记录数量限制
     * @return 变动记录
     */
    Result<List<Map<String, Object>>> getInventoryHistory(Long dishId, Integer limit);
} 