package com.example.demo02.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.entity.system.Notifications;
import com.example.demo02.dto.NotificationDTO;
import com.example.demo02.mapper.NotificationMapper;
import com.example.demo02.mapper.OrderMapper;
import com.example.demo02.service.NotificationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 学生端通知服务实现类 - 支持多餐厅分类
 * 
 * @author Admin
 * @since 2025-01-21
 */
@Service
@Slf4j
public class NotificationServiceImpl extends ServiceImpl<NotificationMapper, Notifications> implements NotificationService {

    @Autowired
    private NotificationMapper notificationMapper;
    
    @Autowired
    private OrderMapper orderMapper;

    @Override
    public Map<String, Object> getStudentNotifications(Long studentId, Integer page, Integer limit, String status, String type) {
        log.info("获取学生通知列表: studentId={}, page={}, limit={}, status={}, type={}", studentId, page, limit, status, type);
        
        try {
            // 获取学生偏好餐厅列表（基于订单历史）
            List<Long> preferredRestaurants = getStudentPreferredRestaurants(studentId);
            log.info("学生偏好餐厅: studentId={}, restaurants={}", studentId, preferredRestaurants);
            
            // 构建查询条件：获取个人通知、偏好餐厅通知和全局通知
            LambdaQueryWrapper<Notifications> wrapper = new LambdaQueryWrapper<>();
            
            // 用户类型必须是campus（学生）
            wrapper.eq(Notifications::getUserType, "campus");
            
            // 核心查询逻辑：支持四种类型的通知
            // 1. 个人通知 (userId = studentId AND restaurantId IS NULL)
            // 2. 偏好餐厅通知 (userId IS NULL AND restaurantId IN 偏好餐厅列表)
            // 3. 全局通知 (userId IS NULL AND restaurantId IS NULL)
            wrapper.and(w -> {
                // 个人通知
                w.and(w1 -> w1.eq(Notifications::getUserId, studentId).isNull(Notifications::getRestaurantId));
                
                // 偏好餐厅通知（如果有偏好餐厅）
                if (preferredRestaurants != null && !preferredRestaurants.isEmpty()) {
                    w.or(w2 -> w2.isNull(Notifications::getUserId).in(Notifications::getRestaurantId, preferredRestaurants));
                }
                
                // 全局通知
                w.or(w3 -> w3.isNull(Notifications::getUserId).isNull(Notifications::getRestaurantId));
            });
            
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
            Page<Notifications> pageResult = notificationMapper.selectPage(new Page<>(page, limit), wrapper);
            List<Notifications> notifications = pageResult.getRecords();
            long total = pageResult.getTotal();
            
            log.info("查询结果: 总记录数={}, 当前页记录数={}", total, notifications.size());
            
            // 统计未读数量（使用相同的查询逻辑）
            Integer unreadCount = getUnreadCountInternal(studentId, preferredRestaurants, null);
            
            // 获取各类型未读数量
            Map<String, Integer> typeUnreadCounts = new HashMap<>();
            Arrays.asList("system", "order", "promotion", "academic").forEach(t -> {
                Integer count = getUnreadCountInternal(studentId, preferredRestaurants, t);
                typeUnreadCounts.put(t + "Unread", count);
            });
            
            Map<String, Object> result = new HashMap<>();
            result.put("notifications", notifications);
            result.put("total", total);
            result.put("page", page);
            result.put("limit", limit);
            result.put("unreadCount", unreadCount);
            result.put("preferredRestaurants", preferredRestaurants); // 添加偏好餐厅信息
            result.putAll(typeUnreadCounts);
            
            log.info("返回结果: 通知数量={}, 未读数量={}, 偏好餐厅数量={}", notifications.size(), unreadCount, preferredRestaurants.size());
            return result;
        } catch (Exception e) {
            log.error("查询学生通知失败", e);
            return createErrorResult("查询通知失败: " + e.getMessage());
        }
    }

    @Override
    public Map<String, Object> getUnreadNotifications(Long studentId, Integer limit) {
        log.info("获取学生未读通知: studentId={}, limit={}", studentId, limit);
        
        try {
            // 获取学生偏好餐厅列表
            List<Long> preferredRestaurants = getStudentPreferredRestaurants(studentId);
            
            // 构建查询条件
            LambdaQueryWrapper<Notifications> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Notifications::getUserType, "campus");
            
            // 支持个人通知、偏好餐厅通知和全局通知
            wrapper.and(w -> {
                w.and(w1 -> w1.eq(Notifications::getUserId, studentId).isNull(Notifications::getRestaurantId));
                
                if (preferredRestaurants != null && !preferredRestaurants.isEmpty()) {
                    w.or(w2 -> w2.isNull(Notifications::getUserId).in(Notifications::getRestaurantId, preferredRestaurants));
                }
                
                w.or(w3 -> w3.isNull(Notifications::getUserId).isNull(Notifications::getRestaurantId));
            });
            
            // 未读状态
            wrapper.eq(Notifications::getIsRead, 0);
            
            // 按优先级降序、发送时间降序
            wrapper.orderByDesc(Notifications::getPriority)
                   .orderByDesc(Notifications::getSendTime);
            
            // 限制条数
            wrapper.last("LIMIT " + limit);
            
            List<Notifications> notifications = notificationMapper.selectList(wrapper);
            
            // 统计未读总数
            Integer unreadCount = getUnreadCountInternal(studentId, preferredRestaurants, null);
            
            Map<String, Object> result = new HashMap<>();
            result.put("notifications", notifications);
            result.put("unreadCount", unreadCount);
            result.put("preferredRestaurants", preferredRestaurants);
            result.put("lastUpdate", System.currentTimeMillis());
            
            log.info("返回未读通知: 数量={}, 总未读={}", notifications.size(), unreadCount);
            return result;
        } catch (Exception e) {
            log.error("查询学生未读通知失败", e);
            return createErrorResult("查询未读通知失败: " + e.getMessage());
        }
    }

    @Override
    public Map<String, Object> getRecentNotifications(Long studentId, Integer limit) {
        log.info("获取学生最新通知: studentId={}, limit={}", studentId, limit);
        
        try {
            // 获取学生偏好餐厅列表
            List<Long> preferredRestaurants = getStudentPreferredRestaurants(studentId);
            
            // 构建查询条件
            LambdaQueryWrapper<Notifications> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Notifications::getUserType, "campus");
            
            // 支持个人通知、偏好餐厅通知和全局通知
            wrapper.and(w -> {
                w.and(w1 -> w1.eq(Notifications::getUserId, studentId).isNull(Notifications::getRestaurantId));
                
                if (preferredRestaurants != null && !preferredRestaurants.isEmpty()) {
                    w.or(w2 -> w2.isNull(Notifications::getUserId).in(Notifications::getRestaurantId, preferredRestaurants));
                }
                
                w.or(w3 -> w3.isNull(Notifications::getUserId).isNull(Notifications::getRestaurantId));
            });
            
            // 按发送时间降序
            wrapper.orderByDesc(Notifications::getSendTime);
            
            // 限制条数
            wrapper.last("LIMIT " + limit);
            
            List<Notifications> notifications = notificationMapper.selectList(wrapper);
            
            Map<String, Object> result = new HashMap<>();
            result.put("notifications", notifications);
            result.put("preferredRestaurants", preferredRestaurants);
            result.put("updateTime", System.currentTimeMillis());
            
            log.info("返回最新通知: 数量={}", notifications.size());
            return result;
        } catch (Exception e) {
            log.error("查询学生最新通知失败", e);
            return createErrorResult("查询最新通知失败: " + e.getMessage());
        }
    }

    @Override
    public Map<String, Object> getNotificationDetail(Long notificationId, Long studentId) {
        log.info("获取学生通知详情: notificationId={}, studentId={}", notificationId, studentId);
        
        try {
            // 获取学生偏好餐厅列表
            List<Long> preferredRestaurants = getStudentPreferredRestaurants(studentId);
            
            Notifications notification = notificationMapper.selectById(notificationId);
            if (notification == null) {
                return createErrorResult("通知不存在");
            }
            
            // 权限检查：验证学生是否可以访问该通知
            boolean hasAccess = false;
            String notificationType = "未知";
            
            if (!notification.getUserType().equals("campus")) {
                log.warn("通知用户类型不匹配: 通知类型={}, 期望=campus", notification.getUserType());
                return createErrorResult("无权访问该通知");
            }
            
            // 检查访问权限
            if (notification.getUserId() != null && notification.getUserId().equals(studentId) && notification.getRestaurantId() == null) {
                // 个人通知
                hasAccess = true;
                notificationType = "个人通知";
            } else if (notification.getUserId() == null && notification.getRestaurantId() != null && 
                       preferredRestaurants.contains(notification.getRestaurantId())) {
                // 偏好餐厅通知
                hasAccess = true;
                notificationType = "餐厅通知";
            } else if (notification.getUserId() == null && notification.getRestaurantId() == null) {
                // 全局通知
                hasAccess = true;
                notificationType = "全局通知";
            }
            
            if (!hasAccess) {
                log.warn("无权访问通知: 通知用户ID={}, 通知餐厅ID={}, 学生ID={}, 偏好餐厅={}", 
                        notification.getUserId(), notification.getRestaurantId(), studentId, preferredRestaurants);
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
            result.put("studentId", studentId);
            result.put("notificationRestaurantId", notification.getRestaurantId());
            
            log.info("返回通知详情: 标题={}, 类型={}, 通知餐厅ID={}", 
                    notification.getTitle(), notificationType, notification.getRestaurantId());
            return result;
        } catch (Exception e) {
            log.error("获取学生通知详情失败", e);
            return createErrorResult("获取通知详情失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public Map<String, Object> markAsRead(Long notificationId, Long studentId) {
        log.info("标记学生通知已读: notificationId={}, studentId={}", notificationId, studentId);
        
        try {
            Notifications notification = notificationMapper.selectById(notificationId);
            if (notification == null) {
                return createErrorResult("通知不存在");
            }
            
            // 权限检查（简化版，只检查是否是学生端通知）
            if (!notification.getUserType().equals("campus")) {
                return createErrorResult("无权访问该通知");
            }
            
            // 标记为已读
            Notifications update = new Notifications();
            update.setId(notificationId);
            update.setIsRead(1);
            update.setReadTime(new Date());
            
            notificationMapper.updateById(update);
            
            Map<String, Object> result = new HashMap<>();
            result.put("notificationId", notificationId);
            result.put("isRead", true);
            result.put("readAt", update.getReadTime().getTime());
            
            return result;
        } catch (Exception e) {
            log.error("标记学生通知已读失败", e);
            return createErrorResult("标记已读失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public Map<String, Object> batchMarkAsRead(Long studentId, List<Long> notificationIds) {
        log.info("批量标记学生通知已读: studentId={}, ids={}", studentId, notificationIds);
        
        if (notificationIds == null || notificationIds.isEmpty()) {
            return createErrorResult("通知ID列表为空");
        }
        
        try {
            // 查询所有通知并验证权限
            List<Notifications> notifications = notificationMapper.selectBatchIds(notificationIds);
            
            // 过滤出属于学生端的通知ID
            List<Long> validIds = notifications.stream()
                .filter(n -> n.getUserType().equals("campus"))
                .map(Notifications::getId)
                .collect(Collectors.toList());
            
            int successCount = 0;
            if (!validIds.isEmpty()) {
                // 批量更新
                successCount = notificationMapper.batchMarkAsRead(studentId, validIds);
            }
            
            Map<String, Object> result = new HashMap<>();
            result.put("processedCount", notificationIds.size());
            result.put("successCount", successCount);
            result.put("failedCount", notificationIds.size() - successCount);
            
            return result;
        } catch (Exception e) {
            log.error("批量标记学生通知已读失败", e);
            return createErrorResult("批量标记已读失败: " + e.getMessage());
        }
    }

    @Override
    public List<Long> getStudentPreferredRestaurants(Long studentId) {
        log.debug("获取学生偏好餐厅: studentId={}", studentId);
        
        try {
            // 基于订单历史获取学生常去的餐厅
            // 查询学生最近3个月内的订单，统计餐厅使用频率
            List<Long> restaurantIds = orderMapper.selectStudentPreferredRestaurants(studentId, 90); // 90天内
            
            if (restaurantIds == null || restaurantIds.isEmpty()) {
                log.info("学生暂无偏好餐厅，将接收所有餐厅通知: studentId={}", studentId);
                return new ArrayList<>();
            }
            
            log.debug("学生偏好餐厅: studentId={}, restaurants={}", studentId, restaurantIds);
            return restaurantIds;
        } catch (Exception e) {
            log.error("获取学生偏好餐厅失败: studentId={}", studentId, e);
            // 发生错误时返回空列表，这样学生至少能收到全局通知
            return new ArrayList<>();
        }
    }

    @Override
    public Map<String, Object> getNotificationStats(Long studentId) {
        log.info("获取学生通知统计: studentId={}", studentId);
        
        try {
            List<Long> preferredRestaurants = getStudentPreferredRestaurants(studentId);
            
            Integer totalCount = getTotalCountInternal(studentId, preferredRestaurants);
            Integer unreadCount = getUnreadCountInternal(studentId, preferredRestaurants, null);
            Integer todayCount = getTodayCountInternal(studentId, preferredRestaurants);
            
            // 各类型通知数
            Map<String, Integer> typeCounts = new HashMap<>();
            Arrays.asList("system", "order", "promotion", "academic").forEach(type -> {
                Integer count = getTypeCountInternal(studentId, preferredRestaurants, type);
                typeCounts.put(type + "Notifications", count);
            });
            
            Map<String, Object> stats = new HashMap<>();
            stats.put("totalNotifications", totalCount);
            stats.put("unreadNotifications", unreadCount);
            stats.put("todayNotifications", todayCount);
            stats.put("preferredRestaurants", preferredRestaurants);
            stats.putAll(typeCounts);
            
            return stats;
        } catch (Exception e) {
            log.error("获取学生通知统计失败", e);
            return createErrorResult("获取通知统计失败: " + e.getMessage());
        }
    }

    @Override
    public Integer getUnreadCount(Long studentId, String type) {
        List<Long> preferredRestaurants = getStudentPreferredRestaurants(studentId);
        return getUnreadCountInternal(studentId, preferredRestaurants, type);
    }

    /**
     * 内部方法：获取未读数量
     */
    private Integer getUnreadCountInternal(Long studentId, List<Long> preferredRestaurants, String type) {
        LambdaQueryWrapper<Notifications> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Notifications::getUserType, "campus")
               .eq(Notifications::getIsRead, 0);
        
        // 支持个人通知、偏好餐厅通知和全局通知
        wrapper.and(w -> {
            w.and(w1 -> w1.eq(Notifications::getUserId, studentId).isNull(Notifications::getRestaurantId));
            
            if (preferredRestaurants != null && !preferredRestaurants.isEmpty()) {
                w.or(w2 -> w2.isNull(Notifications::getUserId).in(Notifications::getRestaurantId, preferredRestaurants));
            }
            
            w.or(w3 -> w3.isNull(Notifications::getUserId).isNull(Notifications::getRestaurantId));
        });
        
        if (type != null && !type.isEmpty()) {
            wrapper.eq(Notifications::getType, type);
        }
        
        return Math.toIntExact(notificationMapper.selectCount(wrapper));
    }

    /**
     * 内部方法：获取总数量
     */
    private Integer getTotalCountInternal(Long studentId, List<Long> preferredRestaurants) {
        LambdaQueryWrapper<Notifications> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Notifications::getUserType, "campus");
        
        wrapper.and(w -> {
            w.and(w1 -> w1.eq(Notifications::getUserId, studentId).isNull(Notifications::getRestaurantId));
            
            if (preferredRestaurants != null && !preferredRestaurants.isEmpty()) {
                w.or(w2 -> w2.isNull(Notifications::getUserId).in(Notifications::getRestaurantId, preferredRestaurants));
            }
            
            w.or(w3 -> w3.isNull(Notifications::getUserId).isNull(Notifications::getRestaurantId));
        });
        
        return Math.toIntExact(notificationMapper.selectCount(wrapper));
    }

    /**
     * 内部方法：获取今日数量
     */
    private Integer getTodayCountInternal(Long studentId, List<Long> preferredRestaurants) {
        LambdaQueryWrapper<Notifications> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Notifications::getUserType, "campus")
               .apply("DATE(send_time) = CURDATE()");
        
        wrapper.and(w -> {
            w.and(w1 -> w1.eq(Notifications::getUserId, studentId).isNull(Notifications::getRestaurantId));
            
            if (preferredRestaurants != null && !preferredRestaurants.isEmpty()) {
                w.or(w2 -> w2.isNull(Notifications::getUserId).in(Notifications::getRestaurantId, preferredRestaurants));
            }
            
            w.or(w3 -> w3.isNull(Notifications::getUserId).isNull(Notifications::getRestaurantId));
        });
        
        return Math.toIntExact(notificationMapper.selectCount(wrapper));
    }

    /**
     * 内部方法：获取类型数量
     */
    private Integer getTypeCountInternal(Long studentId, List<Long> preferredRestaurants, String type) {
        LambdaQueryWrapper<Notifications> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Notifications::getUserType, "campus")
               .eq(Notifications::getType, type);
        
        wrapper.and(w -> {
            w.and(w1 -> w1.eq(Notifications::getUserId, studentId).isNull(Notifications::getRestaurantId));
            
            if (preferredRestaurants != null && !preferredRestaurants.isEmpty()) {
                w.or(w2 -> w2.isNull(Notifications::getUserId).in(Notifications::getRestaurantId, preferredRestaurants));
            }
            
            w.or(w3 -> w3.isNull(Notifications::getUserId).isNull(Notifications::getRestaurantId));
        });
        
        return Math.toIntExact(notificationMapper.selectCount(wrapper));
    }

    /**
     * 创建错误结果
     */
    private Map<String, Object> createErrorResult(String message) {
        Map<String, Object> result = new HashMap<>();
        result.put("error", true);
        result.put("message", message);
        return result;
    }
} 