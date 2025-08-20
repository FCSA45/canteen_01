package com.example.demo03.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.example.demo03.entity.PickupCodeSequence;
import com.example.demo03.mapper.PickupCodeSequenceMapper;
import com.example.demo03.service.PickupCodeSequenceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 取餐码序号管理服务实现类
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class PickupCodeSequenceServiceImpl implements PickupCodeSequenceService {
    
    private final PickupCodeSequenceMapper sequenceMapper;
    
    @Override
    @Transactional
    public Integer getNextSequence(Long restaurantId, Integer floorNumber, Long windowId, 
                                 String timeSlot, LocalDate dateKey, Long orderId) {
        try {
            // 查询当前序号记录
            QueryWrapper<PickupCodeSequence> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("restaurant_id", restaurantId)
                       .eq("floor_number", floorNumber)
                       .eq("window_id", windowId)
                       .eq("time_slot", timeSlot)
                       .eq("date_key", dateKey);
            
            PickupCodeSequence sequence = sequenceMapper.selectOne(queryWrapper);
            
            if (sequence == null) {
                // 创建新的序号记录
                sequence = new PickupCodeSequence();
                sequence.setRestaurantId(restaurantId);
                sequence.setFloorNumber(floorNumber);
                sequence.setWindowId(windowId);
                sequence.setTimeSlot(timeSlot);
                sequence.setDateKey(dateKey);
                sequence.setSequenceNumber(1);
                sequence.setLastOrderId(orderId);
                sequence.setCreatedAt(LocalDateTime.now());
                sequence.setUpdatedAt(LocalDateTime.now());
                
                sequenceMapper.insert(sequence);
                log.info("创建新的取餐码序号记录：餐厅ID={}, 楼层={}, 窗口ID={}, 时间段={}, 日期={}, 序号={}", 
                        restaurantId, floorNumber, windowId, timeSlot, dateKey, 1);
                return 1;
            } else {
                // 更新现有序号记录
                Integer nextSequence = sequence.getSequenceNumber() >= 9 ? 1 : sequence.getSequenceNumber() + 1;
                
                UpdateWrapper<PickupCodeSequence> updateWrapper = new UpdateWrapper<>();
                updateWrapper.eq("id", sequence.getId())
                           .set("sequence_number", nextSequence)
                           .set("last_order_id", orderId)
                           .set("updated_at", LocalDateTime.now());
                
                sequenceMapper.update(null, updateWrapper);
                log.info("更新取餐码序号记录：餐厅ID={}, 楼层={}, 窗口ID={}, 时间段={}, 日期={}, 序号={}", 
                        restaurantId, floorNumber, windowId, timeSlot, dateKey, nextSequence);
                return nextSequence;
            }
        } catch (Exception e) {
            log.error("获取取餐码序号失败：餐厅ID={}, 楼层={}, 窗口ID={}, 时间段={}, 日期={}", 
                     restaurantId, floorNumber, windowId, timeSlot, dateKey, e);
            // 发生异常时返回一个基于时间的随机序号
            return (int) (System.currentTimeMillis() % 9) + 1;
        }
    }
    
    @Override
    public boolean existsPickupCode(String pickupCode) {
        try {
            return sequenceMapper.existsPickupCode(pickupCode);
        } catch (Exception e) {
            log.error("检查取餐码是否存在失败：{}", pickupCode, e);
            return false;
        }
    }
    
    @Override
    @Transactional
    public int cleanupExpiredSequences(int expireDays) {
        try {
            int deletedCount = sequenceMapper.cleanupExpiredSequences(expireDays);
            log.info("清理过期取餐码序号记录，清理{}天前的记录，共清理{}条", expireDays, deletedCount);
            return deletedCount;
        } catch (Exception e) {
            log.error("清理过期取餐码序号记录失败", e);
            return 0;
        }
    }
} 