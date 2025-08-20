package com.example.demo03.utils;

import com.example.demo03.entity.Order;
import com.example.demo03.service.PickupCodeSequenceService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.security.SecureRandom;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 取餐码生成工具类
 * 生成6位数字取餐码，确保唯一性和安全性
 * 
 * 编码规则：餐厅ID(1位) + 楼层(1位) + 窗口号(1位) + 时间段(2位) + 序号(1位) = 6位
 */
@Component
@Slf4j
public class PickupCodeGenerator {
    
    private static final SecureRandom RANDOM = new SecureRandom();
    
    @Autowired
    private PickupCodeSequenceService sequenceService;
    
    /**
     * 生成6位数字取餐码（多维度组合编码）
     * 
     * @param order 订单信息
     * @param floorNumber 楼层号
     * @return 6位数字取餐码
     */
    public String generatePickupCode(Order order, Integer floorNumber) {
        try {
            // 获取基础信息
            Long restaurantId = order.getRestaurantId();
            Long windowId = order.getWindowId();
            Long orderId = order.getId();
            
            // 获取当前时间段（30分钟为一个时间段）
            String timeSlot = getCurrentTimeSlot();
            LocalDate dateKey = LocalDate.now();
            
            // 如果楼层号为空，从窗口信息中获取（这里简化处理，实际应该查询窗口表）
            if (floorNumber == null) {
                floorNumber = 1; // 默认楼层
            }
            
            // 获取序号
            Integer sequenceNumber = sequenceService.getNextSequence(
                restaurantId, floorNumber, windowId, timeSlot, dateKey, orderId
            );
            
            // 构建取餐码：餐厅ID(1位) + 楼层(1位) + 窗口号(1位) + 时间段(2位) + 序号(1位)
            String pickupCode = buildPickupCode(restaurantId, floorNumber, windowId, timeSlot, sequenceNumber);
            
            // 检查唯一性，如果冲突则重试
            int retryCount = 0;
            while (sequenceService.existsPickupCode(pickupCode) && retryCount < 3) {
                retryCount++;
                log.warn("取餐码冲突，重新生成：{}, 重试次数：{}", pickupCode, retryCount);
                
                // 重新获取序号
                sequenceNumber = sequenceService.getNextSequence(
                    restaurantId, floorNumber, windowId, timeSlot, dateKey, orderId
                );
                pickupCode = buildPickupCode(restaurantId, floorNumber, windowId, timeSlot, sequenceNumber);
            }
            
            log.info("生成取餐码成功：订单ID={}, 餐厅ID={}, 楼层={}, 窗口ID={}, 时间段={}, 序号={}, 取餐码={}", 
                    orderId, restaurantId, floorNumber, windowId, timeSlot, sequenceNumber, pickupCode);
            
            return pickupCode;
            
        } catch (Exception e) {
            log.error("生成取餐码失败，使用备用方案：订单ID={}", order.getId(), e);
            return generateFallbackPickupCode(order.getId());
        }
    }
    
    /**
     * 兼容旧版本的方法
     */
    public static String generatePickupCode(Long orderId) {
        return new PickupCodeGenerator().generateFallbackPickupCode(orderId);
    }
    
    /**
     * 构建取餐码
     */
    private String buildPickupCode(Long restaurantId, Integer floorNumber, Long windowId, 
                                  String timeSlot, Integer sequenceNumber) {
        // 餐厅ID取最后一位
        String restaurantPart = String.valueOf(restaurantId % 10);
        
        // 楼层号取最后一位
        String floorPart = String.valueOf(floorNumber % 10);
        
        // 窗口ID取最后一位
        String windowPart = String.valueOf(windowId % 10);
        
        // 时间段转换为2位数字（HH:mm -> HH*2 + mm/30）
        String timePart = convertTimeSlotToCode(timeSlot);
        
        // 序号1位
        String sequencePart = String.valueOf(sequenceNumber);
        
        return restaurantPart + floorPart + windowPart + timePart + sequencePart;
    }
    
    /**
     * 获取当前时间段（30分钟为一个时间段）
     */
    private String getCurrentTimeSlot() {
        LocalDateTime now = LocalDateTime.now();
        int hour = now.getHour();
        int minute = now.getMinute();
        
        // 将分钟数归整到30分钟时间段
        int slotMinute = (minute / 30) * 30;
        
        return String.format("%02d:%02d", hour, slotMinute);
    }
    
    /**
     * 将时间段转换为2位编码
     * 例如：10:30 -> 21 (10*2 + 30/30 = 20+1)
     */
    private String convertTimeSlotToCode(String timeSlot) {
        try {
            String[] parts = timeSlot.split(":");
            int hour = Integer.parseInt(parts[0]);
            int minute = Integer.parseInt(parts[1]);
            
            // 时间编码：小时*2 + 分钟段(0或1)
            int code = (hour % 12) * 2 + (minute / 30);
            
            // 确保是2位数
            return String.format("%02d", code % 100);
        } catch (Exception e) {
            log.warn("时间段转换失败：{}, 使用默认编码", timeSlot, e);
            return "00";
        }
    }
    
    /**
     * 备用取餐码生成方案（原有逻辑）
     */
    private String generateFallbackPickupCode(Long orderId) {
        // 获取当前时间戳的后4位
        long timestamp = System.currentTimeMillis();
        String timestampStr = String.valueOf(timestamp);
        String timePart = timestampStr.substring(timestampStr.length() - 4);
        
        // 获取订单ID的后1位
        String orderPart = String.valueOf(orderId % 10);
        
        // 生成1位随机数
        String randomPart = String.valueOf(RANDOM.nextInt(10));
        
        // 组合成6位取餐码
        return timePart + orderPart + randomPart;
    }
    
    /**
     * 生成纯随机6位数字取餐码（备用方案）
     * 
     * @return 6位数字取餐码
     */
    public static String generateRandomPickupCode() {
        StringBuilder code = new StringBuilder();
        for (int i = 0; i < 6; i++) {
            code.append(RANDOM.nextInt(10));
        }
        return code.toString();
    }
    
    /**
     * 验证取餐码格式
     * 
     * @param pickupCode 取餐码
     * @return 是否为有效格式
     */
    public static boolean isValidPickupCode(String pickupCode) {
        if (pickupCode == null || pickupCode.length() != 6) {
            return false;
        }
        
        // 检查是否全为数字
        return pickupCode.matches("\\d{6}");
    }
    
    /**
     * 格式化取餐码显示（添加空格分隔）
     * 
     * @param pickupCode 取餐码
     * @return 格式化后的取餐码，如：123 456
     */
    public static String formatPickupCode(String pickupCode) {
        if (!isValidPickupCode(pickupCode)) {
            return pickupCode;
        }
        
        return pickupCode.substring(0, 3) + " " + pickupCode.substring(3);
    }
    
    /**
     * 解析取餐码信息（用于调试和管理）
     * 
     * @param pickupCode 取餐码
     * @return 解析结果
     */
    public static String parsePickupCode(String pickupCode) {
        if (!isValidPickupCode(pickupCode)) {
            return "无效的取餐码格式";
        }
        
        try {
            String restaurantPart = pickupCode.substring(0, 1);
            String floorPart = pickupCode.substring(1, 2);
            String windowPart = pickupCode.substring(2, 3);
            String timePart = pickupCode.substring(3, 5);
            String sequencePart = pickupCode.substring(5, 6);
            
            return String.format("餐厅:%s, 楼层:%s, 窗口:%s, 时间段:%s, 序号:%s", 
                    restaurantPart, floorPart, windowPart, timePart, sequencePart);
        } catch (Exception e) {
            return "取餐码解析失败";
        }
    }
} 