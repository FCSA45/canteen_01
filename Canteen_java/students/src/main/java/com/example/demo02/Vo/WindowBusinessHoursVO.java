package com.example.demo02.Vo;

import lombok.Data;
import java.util.List;
import java.util.Map;

/**
 * 窗口营业时间VO
 */
@Data
public class WindowBusinessHoursVO {
    
    /**
     * 窗口ID
     */
    private Long windowId;
    
    /**
     * 窗口名称
     */
    private String windowName;
    
    /**
     * 一周营业时间安排
     */
    private Map<String, DayBusinessHours> weeklyHours;
    
    /**
     * 当前营业状态
     */
    private String currentStatus; // open, closed, break
    
    /**
     * 下一个营业时间段
     */
    private String nextOpenTime;
    
    /**
     * 每日营业时间
     */
    @Data
    public static class DayBusinessHours {
        /**
         * 是否营业
         */
        private Boolean enabled;
        
        /**
         * 早餐时间段
         */
        private TimeSlot breakfast;
        
        /**
         * 午餐时间段
         */
        private TimeSlot lunch;
        
        /**
         * 晚餐时间段
         */
        private TimeSlot dinner;
    }
    
    /**
     * 时间段
     */
    @Data
    public static class TimeSlot {
        /**
         * 开始时间 HH:mm
         */
        private String start;
        
        /**
         * 结束时间 HH:mm
         */
        private String end;
        
        /**
         * 是否可预约
         */
        private Boolean bookable;
        
        /**
         * 可选择的时间点列表
         */
        private List<String> availableTimes;
    }
} 