package com.example.demo03.service;

import com.entity.system.Notifications;

import java.util.List;
import java.util.Map;

/**
 * 通知管理服务接口
 * 处理阿姨端通知的相关操作
 */
public interface NotificationService {

    /**
     * 获取窗口的通知列表
     * @param windowId 窗口ID
     * @param page 页码
     * @param limit 每页数量
     * @param status 读取状态（all/read/unread）
     * @param type 通知类型
     * @return 通知列表和统计信息
     */
    Map<String, Object> getNotificationList(Long windowId, Integer page, Integer limit, String status, String type);

    /**
     * 获取窗口的未读通知
     * @param windowId 窗口ID
     * @param limit 数量限制
     * @return 未读通知列表和统计信息
     */
    Map<String, Object> getUnreadNotifications(Long windowId, Integer limit);

    /**
     * 获取窗口的最新通知
     * @param windowId 窗口ID
     * @param limit 数量限制
     * @return 最新通知列表和更新时间
     */
    Map<String, Object> getRecentNotifications(Long windowId, Integer limit);

    /**
     * 获取通知详情
     * @param id 通知ID
     * @param windowId 窗口ID
     * @return 通知详情
     */
    Map<String, Object> getNotificationDetail(Long id, Long windowId);

    /**
     * 标记通知已读
     * @param id 通知ID
     * @param windowId 窗口ID
     * @return 已读结果
     */
    Map<String, Object> markAsRead(Long id, Long windowId);

    /**
     * 批量标记通知已读
     * @param windowId 窗口ID
     * @param notificationIds 通知ID列表
     * @return 批量标记结果
     */
    Map<String, Object> batchMarkAsRead(Long windowId, List<Long> notificationIds);

    /**
     * 删除通知
     * @param id 通知ID
     * @param windowId 窗口ID
     * @return 删除结果
     */
    boolean deleteNotification(Long id, Long windowId);

    /**
     * 批量删除通知
     * @param windowId 窗口ID
     * @param notificationIds 通知ID列表
     * @return 批量删除结果
     */
    Map<String, Object> batchDeleteNotifications(Long windowId, List<Long> notificationIds);

    /**
     * 获取通知统计
     * @param windowId 窗口ID
     * @return 统计信息
     */
    Map<String, Object> getNotificationStats(Long windowId);

    /**
     * 设置通知偏好
     * @param windowId 窗口ID
     * @param preferences 偏好设置
     * @return 设置结果
     */
    Map<String, Object> setNotificationPreferences(Long windowId, Map<String, Object> preferences);

    /**
     * 获取通知偏好
     * @param windowId 窗口ID
     * @return 偏好设置
     */
    Map<String, Object> getNotificationPreferences(Long windowId);

    /**
     * 清空所有通知
     * @param windowId 窗口ID
     * @param onlyRead 是否只清空已读
     * @return 清空结果
     */
    Map<String, Object> clearAllNotifications(Long windowId, Boolean onlyRead);
} 