package com.example.demo03.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.entity.system.Notifications;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 通知表数据访问接口
 * 
 * @author System
 * @since 2025-01-21
 */
@Mapper
public interface NotificationsMapper extends BaseMapper<Notifications> {
    // 继承BaseMapper，使用MyBatis-Plus提供的默认CRUD方法
    
    /**
     * 根据窗口ID查询通知列表
     * 
     * @param windowId 窗口ID
     * @param limit 限制数量
     * @param offset 偏移量
     * @return 通知列表
     */
    List<Notifications> selectNotificationsByWindowId(@Param("windowId") Long windowId, 
                                                    @Param("limit") Integer limit, 
                                                    @Param("offset") Integer offset);
    
    /**
     * 统计窗口未读通知数量
     * 
     * @param windowId 窗口ID
     * @return 未读通知数量
     */
    Integer countUnreadNotifications(@Param("windowId") Long windowId);
    
    /**
     * 根据窗口ID和类型统计未读通知数量
     * 
     * @param windowId 窗口ID
     * @param type 通知类型
     * @return 未读通知数量
     */
    Integer countUnreadNotificationsByType(@Param("windowId") Long windowId, @Param("type") String type);
    
    /**
     * 批量将通知标记为已读
     * 
     * @param windowId 窗口ID
     * @param ids 通知ID列表
     * @return 更新行数
     */
    int batchMarkAsRead(@Param("windowId") Long windowId, @Param("ids") List<Long> ids);
    
    /**
     * 统计窗口今日通知数量
     * 
     * @param windowId 窗口ID
     * @return 今日通知数量
     */
    Integer countTodayNotifications(@Param("windowId") Long windowId);
    
    /**
     * 通过窗口ID和订单ID查询通知
     * 
     * @param windowId 窗口ID
     * @param orderId 订单ID
     * @return 通知列表
     */
    List<Notifications> findByWindowIdAndOrderId(@Param("windowId") Long windowId, @Param("orderId") Long orderId);
} 