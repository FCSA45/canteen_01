package com.example.demo02.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.entity.system.Notifications;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 学生端通知Mapper - 支持多餐厅分类
 * 
 * @author Admin  
 * @since 2025-01-21
 */
@Mapper
public interface NotificationMapper extends BaseMapper<Notifications> {

    /**
     * 批量标记通知为已读
     * @param studentId 学生ID
     * @param notificationIds 通知ID列表
     * @return 更新的记录数
     */
    int batchMarkAsRead(@Param("studentId") Long studentId, @Param("notificationIds") List<Long> notificationIds);

    /**
     * 获取学生的通知数量（按类型统计）
     * @param studentId 学生ID
     * @param type 通知类型
     * @param isRead 是否已读（null表示全部）
     * @return 通知数量
     */
    Integer countStudentNotifications(@Param("studentId") Long studentId, 
                                    @Param("type") String type, 
                                    @Param("isRead") Integer isRead);

    /**
     * 获取学生今日通知数量
     * @param studentId 学生ID
     * @return 今日通知数量
     */
    Integer countTodayNotifications(@Param("studentId") Long studentId);

    /**
     * 删除学生的通知（软删除）
     * @param notificationId 通知ID
     * @param studentId 学生ID
     * @return 删除的记录数
     */
    int deleteStudentNotification(@Param("notificationId") Long notificationId, @Param("studentId") Long studentId);
} 