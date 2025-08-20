package com.example.demo02.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/**
 * 用户签到记录表
 * @TableName user_checkins
 */
@TableName(value ="user_checkins")
@Data
public class UserCheckins {
    /**
     * 
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 签到日期
     */
    private Date checkinDate;

    /**
     * 获得积分
     */
    private Integer pointsEarned;

    /**
     * 连续签到天数
     */
    private Integer consecutiveDays;

    /**
     * 
     */
    private Date createdAt;
} 