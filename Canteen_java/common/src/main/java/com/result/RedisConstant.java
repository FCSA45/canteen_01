package com.result;

/**
 * Redis相关常量
 */
public class RedisConstant {

    /**
     * APP登录验证码前缀
     */
    public static final String APP_LOGIN_PREFIX = "app:login:";

    /**
     * 验证码有效期（秒）- 5分钟
     */
    public static final long APP_LOGIN_CODE_TTL_SEC = 300;

    /**
     * 验证码重新发送间隔（秒）- 60秒
     */
    public static final long APP_LOGIN_CODE_RESEND_TIME_SEC = 60;

    /**
     * 注册验证码前缀
     */
    public static final String APP_REGISTER_PREFIX = "app:register:";

    /**
     * 注册验证码有效期（秒）- 10分钟
     */
    public static final long APP_REGISTER_CODE_TTL_SEC = 600;

    /**
     * 注册验证码重新发送间隔（秒）- 60秒
     */
    public static final long APP_REGISTER_CODE_RESEND_TIME_SEC = 60;
} 