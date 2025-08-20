package com.example.demo02.service.impl;

import com.example.demo02.service.InventoryService;
import com.result.Result;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;

/**
 * 库存服务实现类 - 基础实现
 * 提供基本的库存管理功能
 */
@Slf4j
@Service
public class InventoryServiceImpl implements InventoryService {

    // 本地缓存（模拟数据库）
    private final Map<Long, Integer> inventoryCache = new ConcurrentHashMap<>();
    private final Map<Long, Integer> reservedCache = new ConcurrentHashMap<>();
    private final Map<Long, Map<Long, Integer>> orderReservations = new ConcurrentHashMap<>();
    
    // 本地锁（单机模式下使用）
    private final Map<Long, ReentrantLock> inventoryLocks = new ConcurrentHashMap<>();

    // 初始化一些测试数据
    {
        inventoryCache.put(1L, 100); // 菜品1库存100
        inventoryCache.put(2L, 50);  // 菜品2库存50
        inventoryCache.put(3L, 80);  // 菜品3库存80
        inventoryCache.put(4L, 5);   // 菜品4库存5（低库存）
        inventoryCache.put(5L, 200); // 菜品5库存200
    }

    @Override
    public Result<Boolean> checkInventory(Long dishId, Integer quantity) {
        try {
            log.info("检查库存，菜品ID: {}, 需要数量: {}", dishId, quantity);
            
            if (dishId == null || quantity == null || quantity <= 0) {
                return Result.error("参数无效");
            }
            
            // 获取当前可用库存（总库存 - 预占库存）
            Integer currentInventory = getCurrentAvailableInventory(dishId);
            boolean sufficient = currentInventory >= quantity;
            
            log.info("库存检查结果 - 菜品ID: {}, 可用库存: {}, 需要数量: {}, 结果: {}", 
                    dishId, currentInventory, quantity, sufficient ? "充足" : "不足");
            
            return Result.success(sufficient);
            
        } catch (Exception e) {
            log.error("检查库存失败", e);
            return Result.error("检查库存失败：" + e.getMessage());
        }
    }

    @Override
    public Result<Map<Long, Boolean>> batchCheckInventory(Map<Long, Integer> items) {
        try {
            log.info("批量检查库存，商品数量: {}", items.size());
            
            Map<Long, Boolean> results = new HashMap<>();
            
            for (Map.Entry<Long, Integer> entry : items.entrySet()) {
                Long dishId = entry.getKey();
                Integer quantity = entry.getValue();
                
                Result<Boolean> checkResult = checkInventory(dishId, quantity);
                results.put(dishId, checkResult.getCode() == 200 && checkResult.getData());
            }
            
            log.info("批量库存检查完成，结果: {}", results);
            return Result.success(results);
            
        } catch (Exception e) {
            log.error("批量检查库存失败", e);
            return Result.error("批量检查库存失败：" + e.getMessage());
        }
    }

    @Override
    @Transactional
    public Result<String> reserveInventory(Long orderId, Map<Long, Integer> items) {
        try {
            log.info("预占库存，订单ID: {}, 商品数量: {}", orderId, items.size());
            
            try {
                // 1. 批量检查库存
                Result<Map<Long, Boolean>> checkResult = batchCheckInventory(items);
                if (checkResult.getCode() != 200) {
                    return Result.error("库存检查失败");
                }
                
                Map<Long, Boolean> checkResults = checkResult.getData();
                for (Map.Entry<Long, Boolean> entry : checkResults.entrySet()) {
                    if (!entry.getValue()) {
                        Long dishId = entry.getKey();
                        log.warn("菜品库存不足，菜品ID: {}", dishId);
                        return Result.error("菜品ID " + dishId + " 库存不足");
                    }
                }
                
                // 2. 预占库存
                Map<Long, Integer> orderReservation = new HashMap<>();
                for (Map.Entry<Long, Integer> entry : items.entrySet()) {
                    Long dishId = entry.getKey();
                    Integer quantity = entry.getValue();
                    
                    // 获取菜品锁
                    ReentrantLock dishLock = getDishLock(dishId);
                    dishLock.lock();
                    try {
                        // 更新预占库存
                        Integer currentReserved = reservedCache.getOrDefault(dishId, 0);
                        reservedCache.put(dishId, currentReserved + quantity);
                        orderReservation.put(dishId, quantity);
                        
                        log.info("预占库存成功 - 菜品ID: {}, 数量: {}", dishId, quantity);
                    } finally {
                        dishLock.unlock();
                    }
                }
                
                // 3. 记录订单预占信息
                orderReservations.put(orderId, orderReservation);
                
                log.info("库存预占成功，订单ID: {}", orderId);
                return Result.success("库存预占成功");
                
            } finally {
            }
            
        } catch (Exception e) {
            log.error("预占库存失败", e);
            return Result.error("预占库存失败：" + e.getMessage());
        }
    }

    @Override
    @Transactional
    public Result<String> confirmInventoryDeduction(Long orderId) {
        try {
            log.info("确认扣减库存，订单ID: {}", orderId);
            
            // 获取订单预占信息
            Map<Long, Integer> reservedItems = orderReservations.get(orderId);
            if (reservedItems == null || reservedItems.isEmpty()) {
                log.warn("未找到订单预占信息，订单ID: {}", orderId);
                return Result.error("未找到订单预占信息");
            }
            
            try {
                // 确认扣减库存
                for (Map.Entry<Long, Integer> entry : reservedItems.entrySet()) {
                    Long dishId = entry.getKey();
                    Integer quantity = entry.getValue();
                    
                    ReentrantLock dishLock = getDishLock(dishId);
                    dishLock.lock();
                    try {
                        // 扣减实际库存
                        Integer currentInventory = inventoryCache.getOrDefault(dishId, 0);
                        inventoryCache.put(dishId, Math.max(0, currentInventory - quantity));
                        
                        // 减少预占库存
                        Integer currentReserved = reservedCache.getOrDefault(dishId, 0);
                        reservedCache.put(dishId, Math.max(0, currentReserved - quantity));
                        
                        log.info("确认扣减库存 - 菜品ID: {}, 数量: {}, 剩余库存: {}", 
                                dishId, quantity, inventoryCache.get(dishId));
                        
                        // 检查库存预警
                        checkInventoryAlert(dishId);
                        
                    } finally {
                        dishLock.unlock();
                    }
                }
                
                // 移除订单预占记录
                orderReservations.remove(orderId);
                
                log.info("库存扣减确认成功，订单ID: {}", orderId);
                return Result.success("库存扣减确认成功");
                
            } finally {
            }
            
        } catch (Exception e) {
            log.error("确认扣减库存失败", e);
            return Result.error("确认扣减库存失败：" + e.getMessage());
        }
    }

    @Override
    @Transactional
    public Result<String> releaseReservedInventory(Long orderId) {
        try {
            log.info("释放预占库存，订单ID: {}", orderId);
            
            // 获取订单预占信息
            Map<Long, Integer> reservedItems = orderReservations.get(orderId);
            if (reservedItems == null || reservedItems.isEmpty()) {
                log.warn("未找到订单预占信息，订单ID: {}", orderId);
                return Result.success("无预占库存需要释放");
            }
            
            // 释放预占库存
            for (Map.Entry<Long, Integer> entry : reservedItems.entrySet()) {
                Long dishId = entry.getKey();
                Integer quantity = entry.getValue();
                
                ReentrantLock dishLock = getDishLock(dishId);
                dishLock.lock();
                try {
                    // 减少预占库存
                    Integer currentReserved = reservedCache.getOrDefault(dishId, 0);
                    reservedCache.put(dishId, Math.max(0, currentReserved - quantity));
                    
                    log.info("释放预占库存 - 菜品ID: {}, 数量: {}", dishId, quantity);
                } finally {
                    dishLock.unlock();
                }
            }
            
            // 移除订单预占记录
            orderReservations.remove(orderId);
            
            log.info("预占库存释放成功，订单ID: {}", orderId);
            return Result.success("预占库存释放成功");
            
        } catch (Exception e) {
            log.error("释放预占库存失败", e);
            return Result.error("释放预占库存失败：" + e.getMessage());
        }
    }

    @Override
    @Transactional
    public Result<String> restoreInventory(Long orderId, Map<Long, Integer> items) {
        try {
            log.info("恢复库存，订单ID: {}, 商品数量: {}", orderId, items.size());
            
            // 恢复库存
            for (Map.Entry<Long, Integer> entry : items.entrySet()) {
                Long dishId = entry.getKey();
                Integer quantity = entry.getValue();
                
                ReentrantLock dishLock = getDishLock(dishId);
                dishLock.lock();
                try {
                    // 增加库存
                    Integer currentInventory = inventoryCache.getOrDefault(dishId, 0);
                    inventoryCache.put(dishId, currentInventory + quantity);
                    
                    log.info("恢复库存 - 菜品ID: {}, 数量: {}, 当前库存: {}", 
                            dishId, quantity, inventoryCache.get(dishId));
                } finally {
                    dishLock.unlock();
                }
            }
            
            log.info("库存恢复成功，订单ID: {}", orderId);
            return Result.success("库存恢复成功");
            
        } catch (Exception e) {
            log.error("恢复库存失败", e);
            return Result.error("恢复库存失败：" + e.getMessage());
        }
    }

    @Override
    public Result<Integer> getCurrentInventory(Long dishId) {
        try {
            Integer inventory = inventoryCache.getOrDefault(dishId, 0);
            log.info("获取当前库存 - 菜品ID: {}, 库存: {}", dishId, inventory);
            return Result.success(inventory);
        } catch (Exception e) {
            log.error("获取库存失败", e);
            return Result.error("获取库存失败：" + e.getMessage());
        }
    }

    @Override
    public Result<Map<Long, Integer>> batchGetInventory(List<Long> dishIds) {
        try {
            Map<Long, Integer> inventoryMap = new HashMap<>();
            for (Long dishId : dishIds) {
                inventoryMap.put(dishId, inventoryCache.getOrDefault(dishId, 0));
            }
            log.info("批量获取库存完成，商品数量: {}", dishIds.size());
            return Result.success(inventoryMap);
        } catch (Exception e) {
            log.error("批量获取库存失败", e);
            return Result.error("批量获取库存失败：" + e.getMessage());
        }
    }

    @Override
    @Transactional
    public Result<String> updateInventory(Long dishId, Integer quantity) {
        try {
            log.info("更新库存，菜品ID: {}, 新库存: {}", dishId, quantity);
            
            ReentrantLock dishLock = getDishLock(dishId);
            dishLock.lock();
            try {
                Integer oldInventory = inventoryCache.getOrDefault(dishId, 0);
                inventoryCache.put(dishId, quantity);
                
                // 检查库存预警
                checkInventoryAlert(dishId);
                
                log.info("库存更新成功 - 菜品ID: {}, 原库存: {}, 新库存: {}", dishId, oldInventory, quantity);
                return Result.success("库存更新成功");
            } finally {
                dishLock.unlock();
            }
            
        } catch (Exception e) {
            log.error("更新库存失败", e);
            return Result.error("更新库存失败：" + e.getMessage());
        }
    }

    @Override
    public Result<List<Map<String, Object>>> getInventoryAlerts(Integer threshold) {
        try {
            List<Map<String, Object>> alerts = new ArrayList<>();
            
            for (Map.Entry<Long, Integer> entry : inventoryCache.entrySet()) {
                Long dishId = entry.getKey();
                Integer inventory = entry.getValue();
                
                if (inventory <= threshold) {
                    Map<String, Object> alert = new HashMap<>();
                    alert.put("dishId", dishId);
                    alert.put("currentInventory", inventory);
                    alert.put("threshold", threshold);
                    alert.put("alertLevel", inventory == 0 ? "CRITICAL" : "WARNING");
                    alerts.add(alert);
                }
            }
            
            log.info("获取库存预警，阈值: {}, 预警数量: {}", threshold, alerts.size());
            return Result.success(alerts);
            
        } catch (Exception e) {
            log.error("获取库存预警失败", e);
            return Result.error("获取库存预警失败：" + e.getMessage());
        }
    }

    @Override
    public Result<List<Map<String, Object>>> getInventoryHistory(Long dishId, Integer limit) {
        try {
            // 模拟库存变动历史记录
            List<Map<String, Object>> history = new ArrayList<>();
            
            // 实际实现中应该从数据库查询库存变动记录
            Map<String, Object> record = new HashMap<>();
            record.put("dishId", dishId);
            record.put("action", "UPDATE");
            record.put("quantity", inventoryCache.getOrDefault(dishId, 0));
            record.put("timestamp", new Date());
            record.put("remark", "当前库存");
            history.add(record);
            
            log.info("获取库存历史，菜品ID: {}, 记录数: {}", dishId, history.size());
            return Result.success(history);
            
        } catch (Exception e) {
            log.error("获取库存历史失败", e);
            return Result.error("获取库存历史失败：" + e.getMessage());
        }
    }

    // ========================= 私有辅助方法 =========================

    /**
     * 获取当前可用库存（总库存 - 预占库存）
     */
    private Integer getCurrentAvailableInventory(Long dishId) {
        Integer totalInventory = inventoryCache.getOrDefault(dishId, 0);
        Integer reservedInventory = reservedCache.getOrDefault(dishId, 0);
        return Math.max(0, totalInventory - reservedInventory);
    }

    /**
     * 获取菜品锁
     */
    private ReentrantLock getDishLock(Long dishId) {
        return inventoryLocks.computeIfAbsent(dishId, k -> new ReentrantLock());
    }

    /**
     * 检查库存预警
     */
    private void checkInventoryAlert(Long dishId) {
        Integer inventory = inventoryCache.getOrDefault(dishId, 0);
        
        // 库存预警阈值
        int warningThreshold = 10;
        int criticalThreshold = 0;
        
        if (inventory <= criticalThreshold) {
            log.warn("库存严重不足 - 菜品ID: {}, 当前库存: {}", dishId, inventory);
            
        } else if (inventory <= warningThreshold) {
            log.warn("库存不足预警 - 菜品ID: {}, 当前库存: {}", dishId, inventory);
        }
    }
} 