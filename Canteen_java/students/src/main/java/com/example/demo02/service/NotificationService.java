package com.example.demo02.service;

import com.example.demo02.dto.NotificationDTO;

import java.util.List;
import java.util.Map;

/**
 * 学生端通知服务接口 - 支持多餐厅分类
 * 
 * @author Admin
 * @since 2025-01-21
 */
public interface NotificationService {

    /**
     * 获取学生的通知列表
     * @param studentId 学生ID
     * @param page 页码
     * @param limit 每页数量
     * @param status 读取状态（all/read/unread）
     * @param type 通知类型
     * @return 通知列表和统计信息
     */
    Map<String, Object> getStudentNotifications(Long studentId, Integer page, Integer limit, String status, String type);

    /**
     * 获取学生的未读通知
     * @param studentId 学生ID
     * @param limit 数量限制
     * @return 未读通知列表和统计信息
     */
    Map<String, Object> getUnreadNotifications(Long studentId, Integer limit);

    /**
     * 获取学生的最新通知
     * @param studentId 学生ID
     * @param limit 数量限制
     * @return 最新通知列表和更新时间
     */
    Map<String, Object> getRecentNotifications(Long studentId, Integer limit);

    /**
     * 获取通知详情
     * @param notificationId 通知ID
     * @param studentId 学生ID
     * @return 通知详情
     */
    Map<String, Object> getNotificationDetail(Long notificationId, Long studentId);

    /**
     * 标记通知已读
     * @param notificationId 通知ID
     * @param studentId 学生ID
     * @return 操作结果
     */
    Map<String, Object> markAsRead(Long notificationId, Long studentId);

    /**
     * 批量标记通知已读
     * @param studentId 学生ID
     * @param notificationIds 通知ID列表
     * @return 操作结果
     */
    Map<String, Object> batchMarkAsRead(Long studentId, List<Long> notificationIds);

    /**
     * 获取学生偏好餐厅列表（基于订单历史）
     * @param studentId 学生ID
     * @return 餐厅ID列表
     */
    List<Long> getStudentPreferredRestaurants(Long studentId);

    /**
     * 获取通知统计信息
     * @param studentId 学生ID
     * @return 统计信息
     */
    Map<String, Object> getNotificationStats(Long studentId);

    /**
     * 获取未读通知数量
     * @param studentId 学生ID
     * @param type 通知类型
     * @return 未读数量
     */
    Integer getUnreadCount(Long studentId, String type);
} 