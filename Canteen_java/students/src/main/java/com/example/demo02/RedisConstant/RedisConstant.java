package com.example.demo02.RedisConstant;

/**
 * Redis常量类
 */
public class RedisConstant {
    
    /**
     * 短信验证码前缀
     */
    public static final String SMS_CODE_PREFIX = "sms:code:";
    
    /**
     * 短信发送时间前缀（用于频率限制）
     */
    public static final String SMS_SEND_TIME_PREFIX = "sms:send_time:";
    
    /**
     * 短信验证码过期时间（分钟）
     */
    public static final long SMS_CODE_TTL_MINUTES = 1;
} 