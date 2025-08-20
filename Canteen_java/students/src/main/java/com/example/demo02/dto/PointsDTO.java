package com.example.demo02.dto;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 积分DTO
 */
@Data
public class PointsDTO {
    
    /**
     * 当前积分
     */
    private Integer points;
    
    /**
     * 总获得积分
     */
    private Integer totalEarned;
    
    /**
     * 总消费积分
     */
    private Integer totalSpent;
    
    /**
     * 今日获得积分
     */
    private Integer todayEarned;
    
    /**
     * 本月获得积分
     */
    private Integer monthlyEarned;
    
    /**
     * 连续签到天数
     */
    private Integer consecutiveCheckInDays;
    
    /**
     * 上次签到时间
     */
    private LocalDateTime lastCheckInTime;
    
    /**
     * 积分等级
     */
    private String level;
    
    /**
     * 距离下一等级所需积分
     */
    private Integer pointsToNextLevel;
} 