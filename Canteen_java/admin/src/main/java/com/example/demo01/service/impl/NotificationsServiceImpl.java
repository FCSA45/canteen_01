package com.example.demo01.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.entity.system.Notifications;
import com.example.demo01.dto.NotificationDTO;
import com.example.demo01.mapper.NotificationsMapper;
import com.example.demo01.mapper.RestaurantsMapper;
import com.example.demo01.service.NotificationsService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 通知系统服务实现类 - 重构版本
 * 使用Mapper XML进行数据库操作，实现完整的业务逻辑层
 * 
 * @author Admin
 * @since 2025-01-21
 */
@Slf4j
@Service
@Transactional
public class NotificationsServiceImpl extends ServiceImpl<NotificationsMapper, Notifications> implements NotificationsService {

    @Autowired
    private NotificationsMapper notificationsMapper;

    @Autowired
    private RestaurantsMapper restaurantsMapper;

    @Override
    public List<NotificationDTO> getNotificationList(Long userId, String userType, String status, 
                                                   String type, Integer page, Integer size) {
        try {
            Map<String, Object> params = buildQueryParams(userId, userType, status, type, page, size);
            
            List<NotificationDTO> notifications = notificationsMapper.selectNotificationList(params);
            
            log.info("获取通知列表成功，用户ID: {}, 用户类型: {}, 通知数量: {}", userId, userType, notifications.size());
            return notifications;
        } catch (Exception e) {
            log.error("获取通知列表失败，用户ID: {}, 用户类型: {}", userId, userType, e);
            throw new RuntimeException("获取通知列表失败: " + e.getMessage());
        }
    }

    @Override
    public List<NotificationDTO> getRecentNotifications(Long userId, String userType, Integer limit) {
        try {
            Map<String, Object> params = new HashMap<>();
            params.put("userId", userId);
            params.put("userType", userType);
            params.put("limit", limit != null ? limit : 10);
            
            List<NotificationDTO> notifications = notificationsMapper.selectRecentNotifications(params);
            
            log.info("获取最近通知成功，用户ID: {}, 用户类型: {}, 通知数量: {}", userId, userType, notifications.size());
            return notifications;
        } catch (Exception e) {
            log.error("获取最近通知失败，用户ID: {}, 用户类型: {}", userId, userType, e);
            throw new RuntimeException("获取最近通知失败: " + e.getMessage());
        }
    }

    @Override
    public List<NotificationDTO> getUnreadNotifications(Long userId, String userType) {
        try {
            Map<String, Object> params = new HashMap<>();
            params.put("userId", userId);
            params.put("userType", userType);
            
            List<NotificationDTO> notifications = notificationsMapper.selectUnreadNotifications(params);
            
            log.info("获取未读通知成功，用户ID: {}, 用户类型: {}, 通知数量: {}", userId, userType, notifications.size());
            return notifications;
        } catch (Exception e) {
            log.error("获取未读通知失败，用户ID: {}, 用户类型: {}", userId, userType, e);
            throw new RuntimeException("获取未读通知失败: " + e.getMessage());
        }
    }

    @Override
    public NotificationDTO getNotificationDetail(Long id, Long userId) {
        try {
            if (id == null) {
                throw new IllegalArgumentException("通知ID不能为空");
            }
            
            NotificationDTO notification = notificationsMapper.selectNotificationById(id);
            if (notification == null) {
                log.warn("通知不存在，ID: {}", id);
                return null;
            }
            
            log.info("获取通知详情成功，ID: {}, 标题: {}", id, notification.getTitle());
            return notification;
        } catch (Exception e) {
            log.error("获取通知详情失败，ID: {}", id, e);
            throw new RuntimeException("获取通知详情失败: " + e.getMessage());
        }
    }

    @Override
    public NotificationDTO createNotification(NotificationDTO notificationDTO, Long userId) {
        try {
            validateNotificationData(notificationDTO);
            
            // 设置默认值
            setDefaultValues(notificationDTO);
            
            // 设置创建时间
            if (notificationDTO.getCreatedAt() == null) {
                notificationDTO.setCreatedAt(LocalDateTime.now());
            }
            
            // 如果状态是published，设置发送时间
            if ("published".equals(notificationDTO.getStatus()) && notificationDTO.getSendTime() == null) {
                notificationDTO.setSendTime(LocalDateTime.now());
            }
            
            int result = notificationsMapper.insertNotification(notificationDTO);
            if (result <= 0) {
                throw new RuntimeException("插入通知失败");
            }
            
            log.info("创建通知成功，通知ID: {}, 创建者ID: {}, 标题: {}", 
                    notificationDTO.getId(), userId, notificationDTO.getTitle());
            return notificationDTO;
        } catch (Exception e) {
            log.error("创建通知失败，创建者ID: {}", userId, e);
            throw new RuntimeException("创建通知失败: " + e.getMessage());
        }
    }

    @Override
    public NotificationDTO updateNotification(Long id, NotificationDTO notificationDTO, Long userId) {
        try {
            if (id == null) {
                throw new IllegalArgumentException("通知ID不能为空");
            }
            
            // 检查通知是否存在
            boolean exists = notificationsMapper.existsNotificationById(id);
            if (!exists) {
                throw new RuntimeException("通知不存在，ID: " + id);
            }
            
            validateNotificationData(notificationDTO);
            
            // 设置要更新的ID
            notificationDTO.setId(id);
            
            // 如果状态变为published且之前不是published，设置发送时间
            NotificationDTO existing = notificationsMapper.selectNotificationById(id);
            if ("published".equals(notificationDTO.getStatus()) && 
                !"published".equals(existing.getStatus()) && 
                notificationDTO.getSendTime() == null) {
                notificationDTO.setSendTime(LocalDateTime.now());
            }
            
            int result = notificationsMapper.updateNotification(notificationDTO);
            if (result <= 0) {
                throw new RuntimeException("更新通知失败");
            }
            
            log.info("更新通知成功，通知ID: {}, 更新者ID: {}", id, userId);
            return notificationsMapper.selectNotificationById(id);
        } catch (Exception e) {
            log.error("更新通知失败，通知ID: {}, 更新者ID: {}", id, userId, e);
            throw new RuntimeException("更新通知失败: " + e.getMessage());
        }
    }

    @Override
    public boolean deleteNotification(Long id, Long userId) {
        try {
            if (id == null) {
                throw new IllegalArgumentException("通知ID不能为空");
            }
            
            // 检查通知是否存在
            boolean exists = notificationsMapper.existsNotificationById(id);
            if (!exists) {
                log.warn("删除通知失败，通知不存在，ID: {}", id);
                return false;
            }
            
            int result = notificationsMapper.deleteNotificationById(id);
            boolean success = result > 0;
            
            if (success) {
                log.info("删除通知成功，通知ID: {}, 删除者ID: {}", id, userId);
            } else {
                log.warn("删除通知失败，通知ID: {}, 删除者ID: {}", id, userId);
            }
            
            return success;
        } catch (Exception e) {
            log.error("删除通知失败，通知ID: {}, 删除者ID: {}", id, userId, e);
            throw new RuntimeException("删除通知失败: " + e.getMessage());
        }
    }

    @Override
    public boolean markAsRead(Long id, Long userId) {
        try {
            if (id == null) {
                throw new IllegalArgumentException("通知ID不能为空");
            }
            
            int result = notificationsMapper.markNotificationAsRead(id, userId);
            boolean success = result > 0;
            
            if (success) {
                log.info("标记通知已读成功，通知ID: {}, 用户ID: {}", id, userId);
            } else {
                log.warn("标记通知已读失败，通知ID: {}, 用户ID: {}", id, userId);
            }
            
            return success;
        } catch (Exception e) {
            log.error("标记通知已读失败，通知ID: {}, 用户ID: {}", id, userId, e);
            throw new RuntimeException("标记通知已读失败: " + e.getMessage());
        }
    }

    @Override
    public int batchMarkAsRead(List<Long> ids, Long userId) {
        try {
            if (ids == null || ids.isEmpty()) {
                return 0;
            }
            
            int result = notificationsMapper.batchMarkAsRead(ids, userId);
            
            log.info("批量标记通知已读完成，成功数量: {}, 用户ID: {}", result, userId);
            return result;
        } catch (Exception e) {
            log.error("批量标记通知已读失败，用户ID: {}", userId, e);
            throw new RuntimeException("批量标记通知已读失败: " + e.getMessage());
        }
    }

    @Override
    public boolean publishNotification(Long id, Long userId) {
        try {
            if (id == null) {
                throw new IllegalArgumentException("通知ID不能为空");
            }
            
            // 检查通知是否存在
            boolean exists = notificationsMapper.existsNotificationById(id);
            if (!exists) {
                throw new RuntimeException("通知不存在，ID: " + id);
            }
            
            int result = notificationsMapper.publishNotification(id);
            boolean success = result > 0;
            
            if (success) {
                log.info("发布通知成功，通知ID: {}, 发布者ID: {}", id, userId);
            } else {
                log.warn("发布通知失败，通知ID: {}, 发布者ID: {}", id, userId);
            }
            
            return success;
        } catch (Exception e) {
            log.error("发布通知失败，通知ID: {}, 发布者ID: {}", id, userId, e);
            throw new RuntimeException("发布通知失败: " + e.getMessage());
        }
    }

    @Override
    public List<NotificationDTO> createSystemBroadcast(String title, String content, String type, 
                                                     List<String> targetUserTypes, Integer priority,
                                                     Object data, Long adminId) {
        try {
            if (!StringUtils.hasText(title)) {
                throw new IllegalArgumentException("广播标题不能为空");
            }
            if (!StringUtils.hasText(content)) {
                throw new IllegalArgumentException("广播内容不能为空");
            }
            if (targetUserTypes == null || targetUserTypes.isEmpty()) {
                throw new IllegalArgumentException("目标用户类型不能为空");
            }
            
            List<NotificationDTO> createdNotifications = new ArrayList<>();
            Date now = new Date();
            
            for (String userType : targetUserTypes) {
                NotificationDTO notification = new NotificationDTO();
                notification.setUserId(null); // 系统广播不指定特定用户
                notification.setUserType(userType);
                notification.setType(type != null ? type : "system");
                notification.setStatus("published");
                notification.setTitle(title);
                notification.setContent(content);
                notification.setData(data != null ? data.toString() : null);
                notification.setPriority(priority != null ? priority : 2);
                notification.setIsRead(false);
                notification.setSendTime(LocalDateTime.now());
                notification.setCreatedAt(LocalDateTime.now());
                
                int result = notificationsMapper.insertNotification(notification);
                if (result > 0) {
                    createdNotifications.add(notification);
                }
            }
            
            log.info("创建系统广播成功，标题: {}, 目标用户类型: {}, 创建数量: {}, 管理员ID: {}", 
                    title, targetUserTypes, createdNotifications.size(), adminId);
            
            return createdNotifications;
        } catch (Exception e) {
            log.error("创建系统广播失败，管理员ID: {}", adminId, e);
            throw new RuntimeException("创建系统广播失败: " + e.getMessage());
        }
    }

    @Override
    public Integer countNotifications(String userType, String status, String type) {
        try {
            Map<String, Object> params = new HashMap<>();
            params.put("userType", userType);
            params.put("status", status);
            params.put("type", type);
            
            Integer count = notificationsMapper.countNotifications(params);
            
            log.debug("统计通知数量，用户类型: {}, 状态: {}, 类型: {}, 数量: {}", userType, status, type, count);
            return count != null ? count : 0;
        } catch (Exception e) {
            log.error("统计通知数量失败，用户类型: {}, 状态: {}, 类型: {}", userType, status, type, e);
            throw new RuntimeException("统计通知数量失败: " + e.getMessage());
        }
    }

    /**
     * 获取用户未读通知数量
     */
    public Integer getUnreadCount(Long userId, String userType, String type) {
        try {
            Map<String, Object> params = new HashMap<>();
            params.put("userId", userId);
            params.put("userType", userType);
            params.put("type", type);
            
            Integer count = notificationsMapper.getUnreadCount(params);
            
            log.debug("获取未读通知数量，用户ID: {}, 用户类型: {}, 类型: {}, 数量: {}", userId, userType, type, count);
            return count != null ? count : 0;
        } catch (Exception e) {
            log.error("获取未读通知数量失败，用户ID: {}, 用户类型: {}, 类型: {}", userId, userType, type, e);
            throw new RuntimeException("获取未读通知数量失败: " + e.getMessage());
        }
    }

    /**
     * 管理员获取所有通知（不限用户类型）
     */
    public List<NotificationDTO> getAllNotificationsForAdmin(Map<String, Object> params) {
        try {
            List<NotificationDTO> notifications = notificationsMapper.selectAllNotificationsForAdmin(params);
            
            log.info("管理员获取所有通知成功，通知数量: {}", notifications.size());
            return notifications;
        } catch (Exception e) {
            log.error("管理员获取所有通知失败", e);
            throw new RuntimeException("管理员获取所有通知失败: " + e.getMessage());
        }
    }

    /**
     * 按类型统计通知数量
     */
    public Map<String, Integer> countNotificationsByType(String userType, String status) {
        try {
            Map<String, Object> params = new HashMap<>();
            params.put("userType", userType);
            params.put("status", status);
            
            Map<String, Integer> result = notificationsMapper.countNotificationsByType(params);
            
            log.debug("按类型统计通知数量完成，用户类型: {}, 状态: {}", userType, status);
            return result != null ? result : new HashMap<>();
        } catch (Exception e) {
            log.error("按类型统计通知数量失败，用户类型: {}, 状态: {}", userType, status, e);
            throw new RuntimeException("按类型统计通知数量失败: " + e.getMessage());
        }
    }

    /**
     * 归档通知
     */
    public boolean archiveNotification(Long id, Long userId) {
        try {
            if (id == null) {
                throw new IllegalArgumentException("通知ID不能为空");
            }
            
            // 检查通知是否存在
            boolean exists = notificationsMapper.existsNotificationById(id);
            if (!exists) {
                throw new RuntimeException("通知不存在，ID: " + id);
            }
            
            int result = notificationsMapper.archiveNotification(id);
            boolean success = result > 0;
            
            if (success) {
                log.info("归档通知成功，通知ID: {}, 操作者ID: {}", id, userId);
            } else {
                log.warn("归档通知失败，通知ID: {}, 操作者ID: {}", id, userId);
            }
            
            return success;
        } catch (Exception e) {
            log.error("归档通知失败，通知ID: {}, 操作者ID: {}", id, userId, e);
            throw new RuntimeException("归档通知失败: " + e.getMessage());
        }
    }

    /**
     * 批量删除通知
     */
    public int batchDeleteNotifications(List<Long> ids, Long userId) {
        try {
            if (ids == null || ids.isEmpty()) {
                return 0;
            }
            
            int result = notificationsMapper.batchDeleteNotifications(ids);
            
            log.info("批量删除通知完成，成功数量: {}, 操作者ID: {}", result, userId);
            return result;
        } catch (Exception e) {
            log.error("批量删除通知失败，操作者ID: {}", userId, e);
            throw new RuntimeException("批量删除通知失败: " + e.getMessage());
        }
    }

    /**
     * 清理过期通知
     */
    public int cleanupExpiredNotifications(int daysBeforeNow) {
        try {
            LocalDateTime beforeDate = LocalDateTime.now().minusDays(daysBeforeNow);
            String beforeDateStr = beforeDate.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            
            int result = notificationsMapper.cleanupExpiredNotifications(beforeDateStr);
            
            log.info("清理过期通知完成，清理数量: {}, 清理条件: {}天前", result, daysBeforeNow);
            return result;
        } catch (Exception e) {
            log.error("清理过期通知失败", e);
            throw new RuntimeException("清理过期通知失败: " + e.getMessage());
        }
    }

    @Override
    public Map<String, Object> getNotificationStatistics(String userType, String startDate, String endDate) {
        try {
            Map<String, Object> params = new HashMap<>();
            params.put("userType", userType);
            params.put("startDate", startDate);
            params.put("endDate", endDate);
            
            Map<String, Object> statistics = new HashMap<>();
            
            // 总体统计
            statistics.put("total", notificationsMapper.countNotifications(params));
            
            // 按状态统计
            Map<String, Integer> statusStats = new HashMap<>();
            statusStats.put("draft", notificationsMapper.countNotifications(addParam(params, "status", "draft")));
            statusStats.put("published", notificationsMapper.countNotifications(addParam(params, "status", "published")));
            statusStats.put("archived", notificationsMapper.countNotifications(addParam(params, "status", "archived")));
            statistics.put("draft", statusStats.get("draft"));
            statistics.put("published", statusStats.get("published"));
            statistics.put("archived", statusStats.get("archived"));
            
            // 按用户类型统计
            Map<String, Integer> userTypeStats = notificationsMapper.countNotificationsByUserType(params);
            statistics.put("byUserType", userTypeStats);
            
            // 按通知类型统计
            Map<String, Integer> typeStats = notificationsMapper.countNotificationsByType(params);
            statistics.put("byType", typeStats);
            
            log.debug("获取通知统计概览完成，用户类型: {}", userType);
            return statistics;
        } catch (Exception e) {
            log.error("获取通知统计概览失败，用户类型: {}", userType, e);
            throw new RuntimeException("获取通知统计概览失败: " + e.getMessage());
        }
    }

    @Override
    public Map<String, Integer> countNotificationsByUserType(String type, String status) {
        try {
            Map<String, Object> params = new HashMap<>();
            params.put("type", type);
            params.put("status", status);
            
            Map<String, Integer> result = notificationsMapper.countNotificationsByUserType(params);
            
            log.debug("按用户类型统计通知数量完成，类型: {}, 状态: {}", type, status);
            return result != null ? result : new HashMap<>();
        } catch (Exception e) {
            log.error("按用户类型统计通知数量失败，类型: {}, 状态: {}", type, status, e);
            throw new RuntimeException("按用户类型统计通知数量失败: " + e.getMessage());
        }
    }

    @Override
    public Map<String, Integer> countNotificationsByStatus(String userType, String type) {
        try {
            Map<String, Object> params = new HashMap<>();
            params.put("userType", userType);
            params.put("type", type);
            
            Map<String, Integer> result = new HashMap<>();
            result.put("draft", notificationsMapper.countNotifications(addParam(params, "status", "draft")));
            result.put("published", notificationsMapper.countNotifications(addParam(params, "status", "published")));
            result.put("archived", notificationsMapper.countNotifications(addParam(params, "status", "archived")));
            
            log.debug("按状态统计通知数量完成，用户类型: {}, 类型: {}", userType, type);
            return result;
        } catch (Exception e) {
            log.error("按状态统计通知数量失败，用户类型: {}, 类型: {}", userType, type, e);
            throw new RuntimeException("按状态统计通知数量失败: " + e.getMessage());
        }
    }

    @Override
    public int batchPublishNotifications(List<Long> ids, Long userId) {
        try {
            if (ids == null || ids.isEmpty()) {
                return 0;
            }
            
            int result = notificationsMapper.batchPublishNotifications(ids);
            
            log.info("批量发布通知完成，成功数量: {}, 操作者ID: {}", result, userId);
            return result;
        } catch (Exception e) {
            log.error("批量发布通知失败，操作者ID: {}", userId, e);
            throw new RuntimeException("批量发布通知失败: " + e.getMessage());
        }
    }

    @Override
    public int batchArchiveNotifications(List<Long> ids, Long userId) {
        try {
            if (ids == null || ids.isEmpty()) {
                return 0;
            }
            
            int result = notificationsMapper.batchArchiveNotifications(ids);
            
            log.info("批量归档通知完成，成功数量: {}, 操作者ID: {}", result, userId);
            return result;
        } catch (Exception e) {
            log.error("批量归档通知失败，操作者ID: {}", userId, e);
            throw new RuntimeException("批量归档通知失败: " + e.getMessage());
        }
    }

    /**
     * 辅助方法：添加参数到现有参数Map中
     */
    private Map<String, Object> addParam(Map<String, Object> originalParams, String key, Object value) {
        Map<String, Object> newParams = new HashMap<>(originalParams);
        newParams.put(key, value);
        return newParams;
    }

    /**
     * 构建查询参数
     */
    private Map<String, Object> buildQueryParams(Long userId, String userType, String status, 
                                                String type, Integer page, Integer size) {
        Map<String, Object> params = new HashMap<>();
        params.put("userId", userId);
        params.put("userType", userType);
        params.put("status", status);
        params.put("type", type);
        
        if (page != null && size != null) {
            int offset = (page - 1) * size;
            params.put("offset", offset);
            params.put("limit", size);
        }
        
        return params;
    }

    /**
     * 验证通知数据 - 简化版，匹配前端字段
     */
    private void validateNotificationData(NotificationDTO notificationDTO) {
        // === 验证前端必填字段 ===
        if (!StringUtils.hasText(notificationDTO.getTitle())) {
            throw new IllegalArgumentException("通知标题不能为空");
        }
        if (!StringUtils.hasText(notificationDTO.getContent())) {
            throw new IllegalArgumentException("通知内容不能为空");
        }
        if (!StringUtils.hasText(notificationDTO.getUserType())) {
            throw new IllegalArgumentException("目标用户类型不能为空");
        }
        
        // === 验证字段长度 ===
        if (notificationDTO.getTitle().length() > 100) {
            throw new IllegalArgumentException("通知标题不能超过100个字符");
        }
        if (notificationDTO.getContent().length() > 2000) {
            throw new IllegalArgumentException("通知内容不能超过2000个字符");
        }
        
        // === 验证枚举值 ===
        if (StringUtils.hasText(notificationDTO.getUserType())) {
            String userType = notificationDTO.getUserType();
            if (!"all".equals(userType) && !"campus".equals(userType) && 
                !"window_staff".equals(userType) && !"admin".equals(userType)) {
                throw new IllegalArgumentException("无效的用户类型: " + userType);
            }
        }
        
        if (StringUtils.hasText(notificationDTO.getType())) {
            String type = notificationDTO.getType();
            if (!"meal".equals(type) && !"order".equals(type) && !"promotion".equals(type) && 
                !"campus".equals(type) && !"canteen".equals(type) && !"system".equals(type) && 
                !"activity".equals(type)) {
                throw new IllegalArgumentException("无效的通知类型: " + type);
            }
        }
        
        if (StringUtils.hasText(notificationDTO.getStatus())) {
            String status = notificationDTO.getStatus();
            if (!"draft".equals(status) && !"published".equals(status) && !"archived".equals(status)) {
                throw new IllegalArgumentException("无效的通知状态: " + status);
            }
        }
        
        log.debug("通知数据验证通过，标题: {}, 用户类型: {}, 通知类型: {}", 
                 notificationDTO.getTitle(), 
                 notificationDTO.getUserType(), 
                 notificationDTO.getType());
    }

    /**
     * 设置默认值 - 简化版，匹配前端简化字段
     */
    private void setDefaultValues(NotificationDTO notificationDTO) {
        // === 前端保留的核心字段 ===
        // title - 通知标题 (前端必填，不设置默认值)
        // content - 通知内容 (前端必填，不设置默认值)
        // userType - 目标用户 (前端必填，不设置默认值)
        // type - 通知类型 (前端必填，但设置兜底默认值)
        if (notificationDTO.getType() == null || notificationDTO.getType().trim().isEmpty()) {
            notificationDTO.setType("system");
        }
        
        // status - 通知状态 (前端选择，设置兜底默认值)
        if (notificationDTO.getStatus() == null || notificationDTO.getStatus().trim().isEmpty()) {
            notificationDTO.setStatus("draft");
        }
        
        // === 前端移除的字段设置默认值 ===
        // priority - 优先级 (前端已移除，设置默认值)
        if (notificationDTO.getPriority() == null) {
            notificationDTO.setPriority(1); // 默认普通优先级
        }
        
        // isRead - 阅读状态 (系统字段，默认未读)
        if (notificationDTO.getIsRead() == null) {
            notificationDTO.setIsRead(false);
        }
        
        // === 处理可能为空字符串的字段，避免数据库错误 ===
        // data - 附加数据Object (前端已移除，处理空值 - Object类型不调用trim)
        if (notificationDTO.getData() != null) {
            // 如果data是String类型且为空字符串，设置为null
            if (notificationDTO.getData() instanceof String && 
                ((String) notificationDTO.getData()).trim().isEmpty()) {
                notificationDTO.setData(null);
            }
        }
        
        // image - 图片URL String (前端已移除，清理空字符串)
        if (notificationDTO.getImage() != null && notificationDTO.getImage().trim().isEmpty()) {
            notificationDTO.setImage(null);
        }
        
        // linkId - 链接ID Long (前端已移除，不需要trim - Long类型)
        // Long类型不需要trim()，但可以检查是否需要设置默认值
        
        // linkType - 链接类型 String (前端已移除，清理空字符串)
        if (notificationDTO.getLinkType() != null && notificationDTO.getLinkType().trim().isEmpty()) {
            notificationDTO.setLinkType(null);
        }
        
        // sendTime - 发送时间 (前端已移除，发布时自动设置)
        // userId - 用户ID (对于全局通知保持为null)
        
        log.debug("设置通知默认值完成，类型: {}, 状态: {}, 用户类型: {}", 
                 notificationDTO.getType(), 
                 notificationDTO.getStatus(), 
                 notificationDTO.getUserType());
    }

    @Override
    public List<Map<String, Object>> getRestaurantsForNotification() {
        try {
            // 获取所有活跃状态的餐厅，只返回必要的字段
            List<Map<String, Object>> restaurants = restaurantsMapper.selectRestaurantsForNotification();
            
            log.info("获取餐厅列表成功，餐厅数量: {}", restaurants.size());
            return restaurants;
        } catch (Exception e) {
            log.error("获取餐厅列表失败", e);
            throw new RuntimeException("获取餐厅列表失败: " + e.getMessage());
        }
    }
} 