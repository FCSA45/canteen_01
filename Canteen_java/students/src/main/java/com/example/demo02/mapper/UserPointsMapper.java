package com.example.demo02.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 用户积分Mapper接口
 */
@Mapper
public interface UserPointsMapper {
    
    /**
     * 获取用户当前积分
     */
    Integer getCurrentPoints(@Param("userId") Long userId);
    
    /**
     * 分页查询用户积分历史
     */
    List<Map<String, Object>> getPointsHistoryPage(@Param("userId") Long userId,
                                                    @Param("type") String type,
                                                    @Param("startDate") String startDate,
                                                    @Param("endDate") String endDate,
                                                    @Param("offset") Integer offset,
                                                    @Param("size") Integer size);
    
    /**
     * 统计用户积分历史总数
     */
    Long countPointsHistory(@Param("userId") Long userId,
                           @Param("type") String type,
                           @Param("startDate") String startDate,
                           @Param("endDate") String endDate);
    
    /**
     * 获取用户积分统计
     */
    Map<String, Object> getPointsStats(@Param("userId") Long userId);
    
    /**
     * 插入积分记录
     */
    int insertPointsLog(@Param("userId") Long userId,
                       @Param("type") String type,
                       @Param("points") Integer points,
                       @Param("reason") String reason,
                       @Param("relatedType") String relatedType,
                       @Param("relatedId") Long relatedId,
                       @Param("balanceBefore") Integer balanceBefore,
                       @Param("balanceAfter") Integer balanceAfter);
    
    /**
     * 获取用户最近的积分余额
     */
    Integer getLastPointsBalance(@Param("userId") Long userId);
} 