package com.entity.user;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/**
 * 积分记录表
 * @TableName user_points_logs
 */
@TableName(value ="user_points_logs")
@Data
public class UserPointsLogs {
    /**
     * 
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 用户ID（关联campus_users表）
     */
    private Long userId;

    /**
     * 类型：earn, consume, expire, gift
     */
    private String type;

    /**
     * 积分数量
     */
    private Integer points;

    /**
     * 操作原因
     */
    private String reason;

    /**
     * 关联类型：order, checkin, invite, review
     */
    private String relatedType;

    /**
     * 关联ID
     */
    private Long relatedId;

    /**
     * 操作前积分
     */
    private Integer balanceBefore;

    /**
     * 操作后积分
     */
    private Integer balanceAfter;

    /**
     * 积分过期时间
     */
    private Date expiresAt;

    /**
     * 
     */
    private Date createdAt;
} 