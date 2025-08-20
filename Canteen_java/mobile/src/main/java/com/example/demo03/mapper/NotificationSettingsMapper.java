package com.example.demo03.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.entity.system.NotificationSettings;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 通知设置表数据访问接口
 * 
 * @author System
 * @since 2025-01-21
 */
@Mapper
public interface NotificationSettingsMapper extends BaseMapper<NotificationSettings> {
    
    /**
     * 根据用户ID查询通知设置
     * 
     * @param userId 用户ID
     * @return 通知设置对象
     */
    NotificationSettings selectByUserId(@Param("userId") Long userId);
    
    /**
     * 根据窗口ID查询通知设置
     * 
     * @param windowId 窗口ID
     * @return 通知设置对象
     */
    NotificationSettings selectByWindowId(@Param("windowId") Long windowId);
    
    /**
     * 新增或更新通知设置
     * 
     * @param settings 通知设置对象
     * @return 影响行数
     */
    int insertOrUpdateSettings(NotificationSettings settings);
} 