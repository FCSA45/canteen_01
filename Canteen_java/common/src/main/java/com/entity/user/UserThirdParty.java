package com.entity.user;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/**
 * 第三方账号绑定表
 * @TableName user_third_party
 */
@TableName(value ="user_third_party")
@Data
public class UserThirdParty {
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
     * 平台：wechat, alipay, qq
     */
    private String platform;

    /**
     * 平台用户ID
     */
    private String openid;

    /**
     * 联合ID
     */
    private String unionid;

    /**
     * 平台昵称
     */
    private String nickname;

    /**
     * 平台头像
     */
    private String avatar;

    /**
     * 访问令牌
     */
    private String accessToken;

    /**
     * 刷新令牌
     */
    private String refreshToken;

    /**
     * 令牌过期时间
     */
    private Date expiresAt;

    /**
     * 
     */
    private Date createdAt;

    /**
     * 
     */
    private Date updatedAt;
} 