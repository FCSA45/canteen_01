package com.entity.user;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/**
 * 用户优惠券表
 * @TableName user_coupons
 */
@TableName(value ="user_coupons")
@Data
public class UserCoupons {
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
     * 优惠券ID
     */
    private Long couponId;

    /**
     * 状态：unused, used, expired
     */
    private String status;

    /**
     * 使用时间
     */
    private Date usedAt;

    /**
     * 使用的订单ID
     */
    private Long orderId;

    /**
     * 过期时间
     */
    private Date expireAt;

    /**
     * 
     */
    private Date createdAt;
} 