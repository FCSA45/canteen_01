package com.example.demo03.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.entity.system.Notifications;
import com.entity.system.NotificationSettings;
import com.example.demo03.entity.Window;
import com.example.demo03.mapper.NotificationsMapper;
import com.example.demo03.mapper.NotificationSettingsMapper;
import com.example.demo03.mapper.WindowMapper;
import com.example.demo03.service.NotificationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 通知管理服务实现类
 */
@Service
@Slf4j
public class NotificationServiceImpl extends ServiceImpl<NotificationsMapper, Notifications> implements NotificationService {

    @Autowired
    private NotificationsMapper notificationsMapper;
    
    @Autowired
    private NotificationSettingsMapper notificationSettingsMapper;
    
    @Autowired
    private WindowMapper windowMapper;

    @Override
    public Map<String, Object> getNotificationList(Long windowId, Integer page, Integer limit, String status, String type) {
        log.info("获取通知列表: windowId={}, page={}, limit={}, status={}, type={}", windowId, page, limit, status, type);
        
        // 获取窗口实体，检查窗口是否存在
        Window window = windowMapper.selectById(windowId);
        log.debug("窗口查询结果: {}", window);
        if (window == null) {
            log.warn("窗口不存在: windowId={}", windowId);
            return createErrorResult("窗口不存在");
        }
        
        // 获取窗口所属的餐厅ID
        Long restaurantId = window.getRestaurantId();
        log.info("窗口所属餐厅ID: {}", restaurantId);
        
        try {
            int offset = (page - 1) * limit;
            List<Notifications> notifications;
            long total = 0;
            
            // 构建查询条件：获取个人通知、餐厅通知和全局通知
            LambdaQueryWrapper<Notifications> wrapper = new LambdaQueryWrapper<>();
            
            // 用户类型必须是window_staff
            wrapper.eq(Notifications::getUserType, "window_staff");
            
            // 核心修改：支持三种类型的通知
            // 1. 个人通知 (userId = windowId AND restaurantId IS NULL)
            // 2. 餐厅通知 (userId IS NULL AND restaurantId = 当前餐厅ID)  
            // 3. 全局通知 (userId IS NULL AND restaurantId IS NULL)
            wrapper.and(w -> w
                .and(w1 -> w1.eq(Notifications::getUserId, windowId).isNull(Notifications::getRestaurantId)) // 个人通知
                .or(w2 -> w2.isNull(Notifications::getUserId).eq(Notifications::getRestaurantId, restaurantId)) // 餐厅通知
                .or(w3 -> w3.isNull(Notifications::getUserId).isNull(Notifications::getRestaurantId)) // 全局通知
            );
            
            // 状态筛选
            if ("read".equals(status)) {
                wrapper.eq(Notifications::getIsRead, 1);
            } else if ("unread".equals(status)) {
                wrapper.eq(Notifications::getIsRead, 0);
            }
            
            // 类型筛选
            if (type != null && !type.isEmpty()) {
                wrapper.eq(Notifications::getType, type);
            }
            
            // 排序：优先级降序，发送时间降序
            wrapper.orderByDesc(Notifications::getPriority)
                   .orderByDesc(Notifications::getSendTime);
            
            // 分页查询
            Page<Notifications> pageResult = notificationsMapper.selectPage(new Page<>(page, limit), wrapper);
            notifications = pageResult.getRecords();
            total = pageResult.getTotal();
            
            log.info("查询结果: 总记录数={}, 当前页记录数={}", total, notifications.size());
            
            // 统计未读数量（使用相同的查询逻辑）
            LambdaQueryWrapper<Notifications> unreadWrapper = new LambdaQueryWrapper<>();
            unreadWrapper.eq(Notifications::getUserType, "window_staff")
                        .and(w -> w
                            .and(w1 -> w1.eq(Notifications::getUserId, windowId).isNull(Notifications::getRestaurantId))
                            .or(w2 -> w2.isNull(Notifications::getUserId).eq(Notifications::getRestaurantId, restaurantId))
                            .or(w3 -> w3.isNull(Notifications::getUserId).isNull(Notifications::getRestaurantId))
                        )
                        .eq(Notifications::getIsRead, 0);
            Integer unreadCount = Math.toIntExact(notificationsMapper.selectCount(unreadWrapper));
            
            // 获取各类型未读数量
            Map<String, Integer> typeUnreadCounts = new HashMap<>();
            Arrays.asList("system", "activity", "order", "promotion").forEach(t -> {
                LambdaQueryWrapper<Notifications> typeWrapper = new LambdaQueryWrapper<>();
                typeWrapper.eq(Notifications::getUserType, "window_staff")
                          .and(w -> w
                              .and(w1 -> w1.eq(Notifications::getUserId, windowId).isNull(Notifications::getRestaurantId))
                              .or(w2 -> w2.isNull(Notifications::getUserId).eq(Notifications::getRestaurantId, restaurantId))
                              .or(w3 -> w3.isNull(Notifications::getUserId).isNull(Notifications::getRestaurantId))
                          )
                          .eq(Notifications::getIsRead, 0)
                          .eq(Notifications::getType, t);
                Integer count = Math.toIntExact(notificationsMapper.selectCount(typeWrapper));
                typeUnreadCounts.put(t + "Unread", count);
            });
            
            Map<String, Object> result = new HashMap<>();
            result.put("notifications", notifications);
            result.put("total", total);
            result.put("page", page);
            result.put("limit", limit);
            result.put("unreadCount", unreadCount);
            result.put("restaurantId", restaurantId); // 添加餐厅ID信息
            result.putAll(typeUnreadCounts);
            
            log.info("返回结果: 通知数量={}, 未读数量={}, 餐厅ID={}", notifications.size(), unreadCount, restaurantId);
            return result;
        } catch (Exception e) {
            log.error("查询通知失败", e);
            return createErrorResult("查询通知失败: " + e.getMessage());
        }
    }
    
    @Override
    public Map<String, Object> getUnreadNotifications(Long windowId, Integer limit) {
        log.info("获取未读通知: windowId={}, limit={}", windowId, limit);
        
        // 获取窗口实体，检查窗口是否存在
        Window window = windowMapper.selectById(windowId);
        if (window == null) {
            log.warn("窗口不存在: windowId={}", windowId);
            return createErrorResult("窗口不存在");
        }
        
        // 获取窗口所属的餐厅ID
        Long restaurantId = window.getRestaurantId();
        log.info("窗口所属餐厅ID: {}", restaurantId);
        
        // 构建查询条件：获取个人通知、餐厅通知和全局通知
        LambdaQueryWrapper<Notifications> wrapper = new LambdaQueryWrapper<>();
        
        // 用户类型必须是window_staff
        wrapper.eq(Notifications::getUserType, "window_staff");
        
        // 支持三种类型的通知：个人、餐厅、全局
        wrapper.and(w -> w
            .and(w1 -> w1.eq(Notifications::getUserId, windowId).isNull(Notifications::getRestaurantId)) // 个人通知
            .or(w2 -> w2.isNull(Notifications::getUserId).eq(Notifications::getRestaurantId, restaurantId)) // 餐厅通知
            .or(w3 -> w3.isNull(Notifications::getUserId).isNull(Notifications::getRestaurantId)) // 全局通知
        );
        
        // 未读状态
        wrapper.eq(Notifications::getIsRead, 0);
        
        // 按优先级降序、发送时间降序
        wrapper.orderByDesc(Notifications::getPriority)
               .orderByDesc(Notifications::getSendTime);
        
        // 限制条数
        wrapper.last("LIMIT " + limit);
        
        List<Notifications> notifications = notificationsMapper.selectList(wrapper);
        
        // 统计未读总数（使用相同的查询逻辑）
        LambdaQueryWrapper<Notifications> unreadCountWrapper = new LambdaQueryWrapper<>();
        unreadCountWrapper.eq(Notifications::getUserType, "window_staff")
                         .and(w -> w
                             .and(w1 -> w1.eq(Notifications::getUserId, windowId).isNull(Notifications::getRestaurantId))
                             .or(w2 -> w2.isNull(Notifications::getUserId).eq(Notifications::getRestaurantId, restaurantId))
                             .or(w3 -> w3.isNull(Notifications::getUserId).isNull(Notifications::getRestaurantId))
                         )
                         .eq(Notifications::getIsRead, 0);
        Integer unreadCount = Math.toIntExact(notificationsMapper.selectCount(unreadCountWrapper));
        
        // 获取各类型未读数量
        Map<String, Integer> typeUnreadCounts = new HashMap<>();
        Arrays.asList("system", "activity", "order", "promotion").forEach(type -> {
            LambdaQueryWrapper<Notifications> typeWrapper = new LambdaQueryWrapper<>();
            typeWrapper.eq(Notifications::getUserType, "window_staff")
                      .and(w -> w
                          .and(w1 -> w1.eq(Notifications::getUserId, windowId).isNull(Notifications::getRestaurantId))
                          .or(w2 -> w2.isNull(Notifications::getUserId).eq(Notifications::getRestaurantId, restaurantId))
                          .or(w3 -> w3.isNull(Notifications::getUserId).isNull(Notifications::getRestaurantId))
                      )
                      .eq(Notifications::getIsRead, 0)
                      .eq(Notifications::getType, type);
            Integer count = Math.toIntExact(notificationsMapper.selectCount(typeWrapper));
            typeUnreadCounts.put(type + "Unread", count);
        });
        
        Map<String, Object> result = new HashMap<>();
        result.put("notifications", notifications);
        result.put("unreadCount", unreadCount);
        result.put("restaurantId", restaurantId); // 添加餐厅ID信息
        result.putAll(typeUnreadCounts);
        result.put("lastUpdate", System.currentTimeMillis());
        
        log.info("返回未读通知: 数量={}, 总未读={}, 餐厅ID={}", notifications.size(), unreadCount, restaurantId);
        return result;
    }
    
    @Override
    public Map<String, Object> getRecentNotifications(Long windowId, Integer limit) {
        log.info("获取最新通知: windowId={}, limit={}", windowId, limit);
        
        // 获取窗口实体，检查窗口是否存在
        Window window = windowMapper.selectById(windowId);
        if (window == null) {
            log.warn("窗口不存在: windowId={}", windowId);
            return createErrorResult("窗口不存在");
        }
        
        // 获取窗口所属的餐厅ID
        Long restaurantId = window.getRestaurantId();
        log.info("窗口所属餐厅ID: {}", restaurantId);
        
        // 构建查询条件：获取个人通知、餐厅通知和全局通知
        LambdaQueryWrapper<Notifications> wrapper = new LambdaQueryWrapper<>();
        
        // 用户类型必须是window_staff
        wrapper.eq(Notifications::getUserType, "window_staff");
        
        // 支持三种类型的通知：个人、餐厅、全局
        wrapper.and(w -> w
            .and(w1 -> w1.eq(Notifications::getUserId, windowId).isNull(Notifications::getRestaurantId)) // 个人通知
            .or(w2 -> w2.isNull(Notifications::getUserId).eq(Notifications::getRestaurantId, restaurantId)) // 餐厅通知
            .or(w3 -> w3.isNull(Notifications::getUserId).isNull(Notifications::getRestaurantId)) // 全局通知
        );
        
        // 按发送时间降序
        wrapper.orderByDesc(Notifications::getSendTime);
        
        // 限制条数
        wrapper.last("LIMIT " + limit);
        
        List<Notifications> notifications = notificationsMapper.selectList(wrapper);
        
        Map<String, Object> result = new HashMap<>();
        result.put("notifications", notifications);
        result.put("restaurantId", restaurantId); // 添加餐厅ID信息
        result.put("updateTime", System.currentTimeMillis());
        
        log.info("返回最新通知: 数量={}, 餐厅ID={}", notifications.size(), restaurantId);
        return result;
    }
    
    @Override
    public Map<String, Object> getNotificationDetail(Long id, Long windowId) {
        log.info("获取通知详情: id={}, windowId={}", id, windowId);
        
        // 获取窗口实体，检查窗口是否存在
        Window window = windowMapper.selectById(windowId);
        if (window == null) {
            log.warn("窗口不存在: windowId={}", windowId);
            return createErrorResult("窗口不存在");
        }
        
        // 获取窗口所属的餐厅ID
        Long restaurantId = window.getRestaurantId();
        
        Notifications notification = notificationsMapper.selectById(id);
        if (notification == null) {
            return createErrorResult("通知不存在");
        }
        
        // 修改权限检查：支持个人通知、餐厅通知和全局通知
        // 1. 必须是window_staff类型的通知
        // 2. 个人通知：userId = windowId AND restaurantId IS NULL
        // 3. 餐厅通知：userId IS NULL AND restaurantId = 当前餐厅ID
        // 4. 全局通知：userId IS NULL AND restaurantId IS NULL
        boolean hasAccess = false;
        String notificationType = "未知";
        
        if (!notification.getUserType().equals("window_staff")) {
            log.warn("通知用户类型不匹配: 通知类型={}, 期望=window_staff", notification.getUserType());
            return createErrorResult("无权访问该通知");
        }
        
        // 检查访问权限
        if (notification.getUserId() != null && notification.getUserId().equals(windowId) && notification.getRestaurantId() == null) {
            // 个人通知
            hasAccess = true;
            notificationType = "个人通知";
        } else if (notification.getUserId() == null && notification.getRestaurantId() != null && notification.getRestaurantId().equals(restaurantId)) {
            // 餐厅通知
            hasAccess = true;
            notificationType = "餐厅通知";
        } else if (notification.getUserId() == null && notification.getRestaurantId() == null) {
            // 全局通知
            hasAccess = true;
            notificationType = "全局通知";
        }
        
        if (!hasAccess) {
            log.warn("无权访问通知: 通知用户ID={}, 通知餐厅ID={}, 请求窗口ID={}, 窗口餐厅ID={}", 
                    notification.getUserId(), notification.getRestaurantId(), windowId, restaurantId);
            return createErrorResult("无权访问该通知");
        }
        
        // 构建返回结果
        Map<String, Object> result = new HashMap<>();
        result.put("id", notification.getId());
        result.put("title", notification.getTitle());
        result.put("content", notification.getContent());
        result.put("type", notification.getType());
        result.put("priority", notification.getPriority());
        result.put("isRead", notification.getIsRead());
        result.put("sendTime", notification.getSendTime());
        result.put("createdAt", notification.getCreatedAt());
        result.put("data", notification.getData());
        result.put("image", notification.getImage());
        result.put("linkType", notification.getLinkType());
        result.put("linkId", notification.getLinkId());
        
        // 添加通知分类信息
        result.put("notificationType", notificationType);
        result.put("isPersonal", notification.getUserId() != null);
        result.put("isRestaurantLevel", notification.getRestaurantId() != null && notification.getUserId() == null);
        result.put("isGlobal", notification.getUserId() == null && notification.getRestaurantId() == null);
        result.put("restaurantId", restaurantId); // 窗口所属餐厅ID
        result.put("notificationRestaurantId", notification.getRestaurantId()); // 通知目标餐厅ID
        
        log.info("返回通知详情: 标题={}, 类型={}, 窗口餐厅ID={}, 通知餐厅ID={}", 
                notification.getTitle(), notificationType, restaurantId, notification.getRestaurantId());
        return result;
    }
    
    @Override
    @Transactional
    public Map<String, Object> markAsRead(Long id, Long windowId) {
        log.info("标记通知已读: id={}, windowId={}", id, windowId);
        
        Notifications notification = notificationsMapper.selectById(id);
        if (notification == null) {
            return createErrorResult("通知不存在");
        }
        
        // 检查权限：是否是该窗口的通知
        if (!notification.getUserType().equals("window_staff") || !notification.getUserId().equals(windowId)) {
            return createErrorResult("无权访问该通知");
        }
        
        // 标记为已读
        Notifications update = new Notifications();
        update.setId(id);
        update.setIsRead(1);
        update.setReadTime(new Date());
        
        notificationsMapper.updateById(update);
        
        Map<String, Object> result = new HashMap<>();
        result.put("notificationId", id);
        result.put("isRead", true);
        result.put("readAt", update.getReadTime().getTime());
        
        return result;
    }
    
    @Override
    @Transactional
    public Map<String, Object> batchMarkAsRead(Long windowId, List<Long> notificationIds) {
        log.info("批量标记已读: windowId={}, ids={}", windowId, notificationIds);
        
        if (notificationIds == null || notificationIds.isEmpty()) {
            return createErrorResult("通知ID列表为空");
        }
        
        try {
            // 使用XML中定义的批量更新方法
            int successCount = notificationsMapper.batchMarkAsRead(windowId, notificationIds);
            
            Map<String, Object> result = new HashMap<>();
            result.put("processedCount", notificationIds.size());
            result.put("successCount", successCount);
            result.put("failedCount", notificationIds.size() - successCount);
            
            return result;
        } catch (Exception e) {
            log.error("批量标记已读失败", e);
            return createErrorResult("批量标记已读失败: " + e.getMessage());
        }
    }
    
    @Override
    @Transactional
    public boolean deleteNotification(Long id, Long windowId) {
        log.info("删除通知: id={}, windowId={}", id, windowId);
        
        Notifications notification = notificationsMapper.selectById(id);
        if (notification == null) {
            return false;
        }
        
        // 检查权限：是否是该窗口的通知
        if (!notification.getUserType().equals("window_staff") || !notification.getUserId().equals(windowId)) {
            return false;
        }
        
        return notificationsMapper.deleteById(id) > 0;
    }
    
    @Override
    @Transactional
    public Map<String, Object> batchDeleteNotifications(Long windowId, List<Long> notificationIds) {
        log.info("批量删除通知: windowId={}, ids={}", windowId, notificationIds);
        
        if (notificationIds == null || notificationIds.isEmpty()) {
            return createErrorResult("通知ID列表为空");
        }
        
        try {
            // 查询所有通知
            List<Notifications> notifications = notificationsMapper.selectBatchIds(notificationIds);
            
            // 过滤出属于该窗口的通知ID
            List<Long> validIds = notifications.stream()
                .filter(n -> n.getUserType().equals("window_staff") && n.getUserId().equals(windowId))
                .map(Notifications::getId)
                .collect(Collectors.toList());
            
            int successCount = 0;
            if (!validIds.isEmpty()) {
                // 批量删除
                successCount = notificationsMapper.deleteBatchIds(validIds);
            }
            
            Map<String, Object> result = new HashMap<>();
            result.put("processedCount", notificationIds.size());
            result.put("successCount", successCount);
            result.put("failedCount", notificationIds.size() - successCount);
            
            return result;
        } catch (Exception e) {
            log.error("批量删除通知失败", e);
            return createErrorResult("批量删除通知失败: " + e.getMessage());
        }
    }
    
    @Override
    public Map<String, Object> getNotificationStats(Long windowId) {
        log.info("获取通知统计: windowId={}", windowId);
        
        try {
            // 构建查询条件：窗口通知
            QueryWrapper<Notifications> baseWrapper = new QueryWrapper<>();
            baseWrapper.eq("user_type", "window_staff")
                      .eq("user_id", windowId);
            
            // 总通知数
            long totalCount = notificationsMapper.selectCount(baseWrapper);
            
            // 未读通知数
            Integer unreadCount = notificationsMapper.countUnreadNotifications(windowId);
            
            // 今日通知数
            Integer todayCount = notificationsMapper.countTodayNotifications(windowId);
            
            // 各类型通知数
            Map<String, Integer> typeCounts = new HashMap<>();
            List<String> types = Arrays.asList("system", "order", "activity", "promotion");
            
            for (String type : types) {
                // 修复：不要将 baseWrapper 作为构造函数参数传递，而是创建新的 wrapper 并添加相同条件
                QueryWrapper<Notifications> typeWrapper = new QueryWrapper<>();
                typeWrapper.eq("user_type", "window_staff")
                          .eq("user_id", windowId);
                typeWrapper.eq("type", type);
                long typeCount = notificationsMapper.selectCount(typeWrapper);
                typeCounts.put(type + "Notifications", (int)typeCount);
            }
            
            // 返回结果
            Map<String, Object> stats = new HashMap<>();
            stats.put("totalNotifications", totalCount);
            stats.put("unreadNotifications", unreadCount);
            stats.put("todayNotifications", todayCount);
            stats.putAll(typeCounts);
            
            return stats;
        } catch (Exception e) {
            log.error("获取通知统计失败", e);
            return createErrorResult("获取通知统计失败: " + e.getMessage());
        }
    }
    
    @Override
    public Map<String, Object> setNotificationPreferences(Long windowId, Map<String, Object> preferences) {
        log.info("设置通知偏好: windowId={}, preferences={}", windowId, preferences);
        
        // 检查窗口是否存在
        Window window = windowMapper.selectById(windowId);
        if (window == null) {
            return createErrorResult("窗口不存在");
        }
        
        try {
            // 构建通知设置对象
            NotificationSettings settings = new NotificationSettings();
            settings.setUserId(windowId);
            settings.setOrderStatus(convertToInteger(preferences.get("enableOrder")));
            settings.setPromotion(convertToInteger(preferences.get("enablePromotion")));
            settings.setSystemMessage(convertToInteger(preferences.get("enableSystem")));
            settings.setReviewReply(convertToInteger(preferences.get("enableReviewReply")));
            settings.setNewDish(convertToInteger(preferences.get("enableNewDish")));
            settings.setBalanceChange(convertToInteger(preferences.get("enableBalanceChange")));
            
            // 保存设置
            notificationSettingsMapper.insertOrUpdateSettings(settings);
            
            // 返回结果
            Map<String, Object> result = new HashMap<>();
            result.put("windowId", windowId);
            result.put("preferences", preferences);
            result.put("updateTime", System.currentTimeMillis());
            
            return result;
        } catch (Exception e) {
            log.error("设置通知偏好失败", e);
            return createErrorResult("设置通知偏好失败: " + e.getMessage());
        }
    }
    
    @Override
    public Map<String, Object> getNotificationPreferences(Long windowId) {
        log.info("获取通知偏好: windowId={}", windowId);
        
        // 检查窗口是否存在
        Window window = windowMapper.selectById(windowId);
        if (window == null) {
            return createErrorResult("窗口不存在");
        }
        
        try {
            // 查询通知偏好设置
            NotificationSettings settings = notificationSettingsMapper.selectByWindowId(windowId);
            
            // 如果不存在，返回默认设置
            if (settings == null) {
                Map<String, Object> defaultPreferences = new HashMap<>();
                defaultPreferences.put("enableSystem", true);
                defaultPreferences.put("enableOrder", true);
                defaultPreferences.put("enableInventory", true);
                defaultPreferences.put("enablePromotion", false);
                defaultPreferences.put("enableReviewReply", true);
                defaultPreferences.put("enableNewDish", true);
                defaultPreferences.put("enableBalanceChange", true);
                defaultPreferences.put("soundEnabled", true);
                defaultPreferences.put("vibrationEnabled", true);
                
                return defaultPreferences;
            }
            
            // 返回查询到的设置
            Map<String, Object> preferences = new HashMap<>();
            preferences.put("enableSystem", convertToBoolean(settings.getSystemMessage()));
            preferences.put("enableOrder", convertToBoolean(settings.getOrderStatus()));
            preferences.put("enableInventory", true); // 默认值，数据库中可能没有此字段
            preferences.put("enablePromotion", convertToBoolean(settings.getPromotion()));
            preferences.put("enableReviewReply", convertToBoolean(settings.getReviewReply()));
            preferences.put("enableNewDish", convertToBoolean(settings.getNewDish()));
            preferences.put("enableBalanceChange", convertToBoolean(settings.getBalanceChange()));
            preferences.put("soundEnabled", true); // 默认值，数据库中可能没有此字段
            preferences.put("vibrationEnabled", true); // 默认值，数据库中可能没有此字段
            
            return preferences;
        } catch (Exception e) {
            log.error("获取通知偏好失败", e);
            return createErrorResult("获取通知偏好失败: " + e.getMessage());
        }
    }
    
    @Override
    @Transactional
    public Map<String, Object> clearAllNotifications(Long windowId, Boolean onlyRead) {
        log.info("清空所有通知: windowId={}, onlyRead={}", windowId, onlyRead);
        
        // 检查窗口是否存在
        Window window = windowMapper.selectById(windowId);
        if (window == null) {
            return createErrorResult("窗口不存在");
        }
        
        try {
            // 构建删除条件
            QueryWrapper<Notifications> deleteWrapper = new QueryWrapper<>();
            deleteWrapper.eq("user_type", "window_staff")
                         .eq("user_id", windowId);
            
            if (onlyRead) {
                deleteWrapper.eq("is_read", 1);
            }
            
            int clearedCount = notificationsMapper.delete(deleteWrapper);
            
            Map<String, Object> result = new HashMap<>();
            result.put("windowId", windowId);
            result.put("clearedCount", clearedCount);
            result.put("clearTime", System.currentTimeMillis());
            result.put("onlyRead", onlyRead);
            
            return result;
        } catch (Exception e) {
            log.error("清空通知失败", e);
            return createErrorResult("清空通知失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取窗口未读通知数量
     * @param windowId 窗口ID
     * @return 未读数量
     */
    private int getUnreadCount(Long windowId) {
        Integer count = notificationsMapper.countUnreadNotifications(windowId);
        return count != null ? count : 0;
    }
    
    /**
     * 创建错误结果
     * @param message 错误消息
     * @return 错误结果Map
     */
    private Map<String, Object> createErrorResult(String message) {
        Map<String, Object> result = new HashMap<>();
        result.put("error", true);
        result.put("message", message);
        return result;
    }
    
    /**
     * 将Object转换为Integer
     * @param obj 输入对象
     * @return Integer值，默认为1
     */
    private Integer convertToInteger(Object obj) {
        if (obj == null) {
            return 1;
        }
        
        if (obj instanceof Boolean) {
            return (Boolean)obj ? 1 : 0;
        } else if (obj instanceof Number) {
            return ((Number)obj).intValue();
        } else if (obj instanceof String) {
            try {
                return Integer.valueOf((String)obj);
            } catch (NumberFormatException e) {
                return "true".equalsIgnoreCase((String)obj) ? 1 : 0;
            }
        }
        
        return 1;
    }
    
    /**
     * 将Integer转换为Boolean
     * @param value 输入值
     * @return Boolean值，null或0为false，其他为true
     */
    private Boolean convertToBoolean(Integer value) {
        return value != null && value != 0;
    }
} 