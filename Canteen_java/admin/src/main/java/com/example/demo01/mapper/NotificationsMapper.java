package com.example.demo01.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.entity.system.Notifications;
import com.example.demo01.dto.NotificationDTO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 通知系统Mapper接口
 * 
 * @author Admin
 * @since 2025-01-21
 */
@Mapper
public interface NotificationsMapper extends BaseMapper<Notifications> {

    /**
     * 根据条件查询通知列表
     */
    List<NotificationDTO> selectNotificationList(@Param("params") Map<String, Object> params);

    /**
     * 根据条件统计通知数量
     */
    Integer countNotifications(@Param("params") Map<String, Object> params);

    /**
     * 根据ID查询通知详情
     */
    NotificationDTO selectNotificationById(@Param("id") Long id);

    /**
     * 插入新通知
     */
    int insertNotification(@Param("notification") NotificationDTO notification);

    /**
     * 批量插入通知
     */
    int batchInsertNotifications(@Param("notifications") List<NotificationDTO> notifications);

    /**
     * 更新通知信息
     */
    int updateNotification(@Param("notification") NotificationDTO notification);

    /**
     * 根据ID删除通知
     */
    int deleteNotificationById(@Param("id") Long id);

    /**
     * 批量删除通知
     */
    int batchDeleteNotifications(@Param("ids") List<Long> ids);

    /**
     * 标记通知为已读
     */
    int markNotificationAsRead(@Param("id") Long id, @Param("userId") Long userId);

    /**
     * 批量标记通知为已读
     */
    int batchMarkAsRead(@Param("ids") List<Long> ids, @Param("userId") Long userId);

    /**
     * 获取用户未读通知数量
     */
    Integer getUnreadCount(@Param("params") Map<String, Object> params);

    /**
     * 获取最近的通知
     */
    List<NotificationDTO> selectRecentNotifications(@Param("params") Map<String, Object> params);

    /**
     * 获取用户未读通知列表
     */
    List<NotificationDTO> selectUnreadNotifications(@Param("params") Map<String, Object> params);

    /**
     * 发布通知（更新状态为published）
     */
    int publishNotification(@Param("id") Long id);

    /**
     * 归档通知（更新状态为archived）
     */
    int archiveNotification(@Param("id") Long id);

    /**
     * 根据条件查询系统公告
     */
    List<NotificationDTO> selectSystemAnnouncements(@Param("params") Map<String, Object> params);

    /**
     * 管理员查询全部通知（不限用户类型）
     */
    List<NotificationDTO> selectAllNotificationsForAdmin(@Param("params") Map<String, Object> params);

    /**
     * 管理员统计全部通知数量
     */
    Integer countAllNotificationsForAdmin(@Param("params") Map<String, Object> params);

    /**
     * 按类型统计通知数量
     */
    Map<String, Integer> countNotificationsByType(@Param("params") Map<String, Object> params);

    /**
     * 按用户类型统计通知数量
     */
    Map<String, Integer> countNotificationsByUserType(@Param("params") Map<String, Object> params);

    /**
     * 按状态统计通知数量
     */
    Map<String, Integer> countNotificationsByStatus(@Param("params") Map<String, Object> params);

    /**
     * 批量更新通知状态
     */
    int batchUpdateNotificationStatus(@Param("ids") List<Long> ids, @Param("status") String status);

    /**
     * 根据模板创建通知
     */
    int insertNotificationFromTemplate(@Param("templateKey") String templateKey, @Param("variables") Map<String, Object> variables, @Param("notification") NotificationDTO notification);

    /**
     * 获取通知模板列表
     */
    List<Map<String, Object>> selectNotificationTemplates(@Param("type") String type, @Param("userType") String userType);

    /**
     * 根据模板key获取模板
     */
    Map<String, Object> selectNotificationTemplateByKey(@Param("templateKey") String templateKey);

    /**
     * 获取用户通知设置
     */
    Map<String, Object> selectUserNotificationSettings(@Param("userId") Long userId, @Param("userType") String userType);

    /**
     * 更新用户通知设置
     */
    int updateUserNotificationSettings(@Param("userId") Long userId, @Param("userType") String userType, @Param("settings") Map<String, Object> settings);

    /**
     * 检查通知是否存在
     */
    boolean existsNotificationById(@Param("id") Long id);

    /**
     * 清理过期通知
     */
    int cleanupExpiredNotifications(@Param("beforeDate") String beforeDate);

    /**
     * 批量发布通知
     */
    int batchPublishNotifications(List<Long> ids);

    /**
     * 批量归档通知
     */
    int batchArchiveNotifications(List<Long> ids);
}




