package com.example.demo03.service;

import com.result.ResultCodeEnum;

/**
 * 短信服务接口
 */
public interface SmsService {
    
    /**
     * 发送登录验证码
     * @param phone 手机号
     * @return 是否发送成功
     */
    boolean sendLoginCode(String phone);
    
    /**
     * 发送重置密码验证码
     * @param phone 手机号
     * @return 是否发送成功
     */
    boolean sendResetCode(String phone);
    
    /**
     * 验证验证码
     * @param phone 手机号
     * @param code 验证码
     * @param type 类型：login-登录, reset-重置密码
     * @return 是否验证成功
     */
    boolean verifyCode(String phone, String code, String type);
    
    /**
     * 清除验证码
     * @param phone 手机号
     * @param type 类型
     */
    void clearCode(String phone, String type);
    
    /**
     * 发送短信验证码（按类型）
     * @param phone 手机号
     * @param type 验证码类型
     * @return 发送结果
     */
    ResultCodeEnum sendCode(String phone, String type);
    
    /**
     * 发送短信验证码（指定验证码）
     * @param phone 手机号
     * @param code 验证码
     */
    void sendSmsCode(String phone, String code);
} 