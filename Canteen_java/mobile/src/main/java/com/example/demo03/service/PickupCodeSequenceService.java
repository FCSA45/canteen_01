package com.example.demo03.service;

import java.time.LocalDate;

/**
 * 取餐码序号管理服务接口
 */
public interface PickupCodeSequenceService {
    
    /**
     * 获取下一个序号
     * 
     * @param restaurantId 餐厅ID
     * @param floorNumber 楼层号
     * @param windowId 窗口ID
     * @param timeSlot 时间段
     * @param dateKey 日期
     * @param orderId 订单ID
     * @return 序号(1-9)
     */
    Integer getNextSequence(Long restaurantId, Integer floorNumber, Long windowId, 
                           String timeSlot, LocalDate dateKey, Long orderId);
    
    /**
     * 检查取餐码是否已存在
     * 
     * @param pickupCode 取餐码
     * @return 是否存在
     */
    boolean existsPickupCode(String pickupCode);
    
    /**
     * 清理过期的序号记录
     * 
     * @param expireDays 过期天数，默认7天
     * @return 清理的记录数
     */
    int cleanupExpiredSequences(int expireDays);
} 