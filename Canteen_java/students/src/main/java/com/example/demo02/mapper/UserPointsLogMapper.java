package com.example.demo02.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.demo02.entity.UserPointsLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 用户积分变动日志Mapper
 */
@Mapper
public interface UserPointsLogMapper extends BaseMapper<UserPointsLog> {
    
    /**
     * 分页查询用户积分变动记录
     */
    IPage<UserPointsLog> selectUserPointsLog(@Param("page") Page<UserPointsLog> page,
                                             @Param("userId") Long userId,
                                             @Param("type") String type);
    
    /**
     * 获取用户最近的积分变动记录
     */
    List<UserPointsLog> selectRecentLogs(@Param("userId") Long userId, 
                                         @Param("limit") Integer limit);

    /**
     * 获取用户积分记录
     */
    List<UserPointsLog> selectUserPointsLogs(@Param("userId") Long userId, 
                                             @Param("limit") Integer limit);

    /**
     * 查询用户今日签到记录数量
     */
    Integer selectTodayCheckInCount(@Param("userId") Long userId);
} 