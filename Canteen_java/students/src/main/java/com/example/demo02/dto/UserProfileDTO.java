package com.example.demo02.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 用户配置文件DTO
 */
@Data
public class UserProfileDTO {
    
    /**
     * 用户ID
     */
    private Long id;
    
    /**
     * 用户名
     */
    private String username;
    
    /**
     * 学号
     */
    private String studentId;
    
    /**
     * 真实姓名
     */
    private String realName;
    
    /**
     * 邮箱
     */
    private String email;
    
    /**
     * 手机号
     */
    private String phone;
    
    /**
     * 头像URL
     */
    private String avatarUrl;
    
    /**
     * 性别 (0-女, 1-男, 2-其他)
     */
    private Integer gender;
    
    /**
     * 生日
     */
    private String birthday;
    
    /**
     * 院系
     */
    private String department;
    
    /**
     * 专业
     */
    private String major;
    
    /**
     * 年级
     */
    private String grade;
    
    /**
     * 班级
     */
    private String classId;
    
    /**
     * 余额
     */
    private BigDecimal balance;
    
    /**
     * 积分
     */
    private Integer points;
    
    /**
     * 收藏数量
     */
    private Integer favoritesCount;
    
    /**
     * 反馈数量
     */
    private Integer feedbacksCount;
    
    /**
     * 注册时间
     */
    private LocalDateTime registrationDate;
    
    /**
     * 最后登录时间
     */
    private LocalDateTime lastLoginTime;
    
    /**
     * 用户状态 (0-正常, 1-禁用)
     */
    private Integer status;
    
    /**
     * 签到状态
     */
    private Boolean checkedIn;
    
    /**
     * 连续签到天数
     */
    private Integer consecutiveCheckInDays;
} 