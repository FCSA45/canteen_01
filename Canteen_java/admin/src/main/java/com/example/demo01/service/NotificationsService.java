package com.example.demo01.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.entity.system.Notifications;
import com.example.demo01.dto.NotificationDTO;

import java.util.List;
import java.util.Map;

/**
 * 通知系统服务接口 - 重构版本
 * 
 * @author Admin
 * @since 2025-01-21
 */
public interface NotificationsService extends IService<Notifications> {

    /**
     * 获取通知列表
     * 
     * @param userId 用户ID
     * @param userType 用户类型
     * @param status 状态
     * @param type 类型
     * @param page 页码
     * @param size 页大小
     * @return 通知列表
     */
    List<NotificationDTO> getNotificationList(Long userId, String userType, String status, 
                                            String type, Integer page, Integer size);

    /**
     * 获取最近通知
     * 
     * @param userId 用户ID
     * @param userType 用户类型
     * @param limit 限制数量
     * @return 最近通知列表
     */
    List<NotificationDTO> getRecentNotifications(Long userId, String userType, Integer limit);

    /**
     * 获取未读通知
     * 
     * @param userId 用户ID
     * @param userType 用户类型
     * @return 未读通知列表
     */
    List<NotificationDTO> getUnreadNotifications(Long userId, String userType);

    /**
     * 获取通知详情
     * 
     * @param id 通知ID
     * @param userId 用户ID
     * @return 通知详情
     */
    NotificationDTO getNotificationDetail(Long id, Long userId);

    /**
     * 创建通知
     * 
     * @param notificationDTO 通知数据
     * @param userId 创建者ID
     * @return 创建的通知
     */
    NotificationDTO createNotification(NotificationDTO notificationDTO, Long userId);

    /**
     * 更新通知
     * 
     * @param id 通知ID
     * @param notificationDTO 通知数据
     * @param userId 用户ID
     * @return 更新的通知
     */
    NotificationDTO updateNotification(Long id, NotificationDTO notificationDTO, Long userId);

    /**
     * 删除通知
     * 
     * @param id 通知ID
     * @param userId 用户ID
     * @return 是否删除成功
     */
    boolean deleteNotification(Long id, Long userId);

    /**
     * 标记已读
     * 
     * @param id 通知ID
     * @param userId 用户ID
     * @return 是否操作成功
     */
    boolean markAsRead(Long id, Long userId);

    /**
     * 批量标记已读
     * 
     * @param ids 通知ID列表
     * @param userId 用户ID
     * @return 标记成功的数量
     */
    int batchMarkAsRead(List<Long> ids, Long userId);

    /**
     * 发布通知
     * 
     * @param id 通知ID
     * @param userId 用户ID
     * @return 是否发布成功
     */
    boolean publishNotification(Long id, Long userId);

    /**
     * 创建系统广播通知
     * 
     * @param title 通知标题
     * @param content 通知内容
     * @param type 通知类型，如system、maintenance等
     * @param targetUserTypes 目标用户类型列表，如["campus", "window_staff"]
     * @param priority 优先级：1-低，2-中，3-高
     * @param data 附加数据
     * @param adminId 创建者ID
     * @return 创建的通知DTO列表
     */
    List<NotificationDTO> createSystemBroadcast(String title, String content, String type, 
                                              List<String> targetUserTypes, Integer priority,
                                              Object data, Long adminId);

    /**
     * 获取通知总数
     * 
     * @param userType 用户类型
     * @param status 状态
     * @param type 类型
     * @return 通知总数
     */
    Integer countNotifications(String userType, String status, String type);

    /**
     * 获取用户未读通知数量
     * 
     * @param userId 用户ID
     * @param userType 用户类型
     * @param type 通知类型
     * @return 未读通知数量
     */
    Integer getUnreadCount(Long userId, String userType, String type);

    /**
     * 管理员获取所有通知（不限用户类型）
     * 
     * @param params 查询参数
     * @return 通知列表
     */
    List<NotificationDTO> getAllNotificationsForAdmin(Map<String, Object> params);

    /**
     * 按类型统计通知数量
     * 
     * @param userType 用户类型
     * @param status 状态
     * @return 类型统计Map
     */
    Map<String, Integer> countNotificationsByType(String userType, String status);

    /**
     * 归档通知
     * 
     * @param id 通知ID
     * @param userId 操作者ID
     * @return 是否归档成功
     */
    boolean archiveNotification(Long id, Long userId);

    /**
     * 批量删除通知
     * 
     * @param ids 通知ID列表
     * @param userId 操作者ID
     * @return 删除成功的数量
     */
    int batchDeleteNotifications(List<Long> ids, Long userId);

    /**
     * 清理过期通知
     * 
     * @param daysBeforeNow 清理多少天前的数据
     * @return 清理数量
     */
    int cleanupExpiredNotifications(int daysBeforeNow);

    /**
     * 获取通知统计概览
     * 
     * @param userType 用户类型
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 统计数据
     */
    Map<String, Object> getNotificationStatistics(String userType, String startDate, String endDate);

    /**
     * 按用户类型统计通知数量
     * 
     * @param type 通知类型
     * @param status 状态
     * @return 用户类型统计Map
     */
    Map<String, Integer> countNotificationsByUserType(String type, String status);

    /**
     * 按状态统计通知数量
     * 
     * @param userType 用户类型
     * @param type 通知类型
     * @return 状态统计Map
     */
    Map<String, Integer> countNotificationsByStatus(String userType, String type);

    /**
     * 批量发布通知
     * 
     * @param ids 通知ID列表
     * @param userId 操作者ID
     * @return 发布成功的数量
     */
    int batchPublishNotifications(List<Long> ids, Long userId);

    /**
     * 批量归档通知
     * 
     * @param ids 通知ID列表
     * @param userId 操作者ID
     * @return 归档成功的数量
     */
    int batchArchiveNotifications(List<Long> ids, Long userId);

    /**
     * 获取餐厅列表（供通知发布使用）
     * 
     * @return 餐厅列表，包含id、name等基本信息
     */
    List<Map<String, Object>> getRestaurantsForNotification();
}
