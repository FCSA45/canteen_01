package com.example.demo02.service;

/**
 * 邮箱验证码服务接口
 */
public interface EmailCodeService {
    
    /**
     * 发送邮箱验证码
     * @param email 邮箱地址
     * @return 发送结果
     */
    boolean sendEmailCode(String email);
    
    /**
     * 验证邮箱验证码
     * @param email 邮箱地址
     * @param code 验证码
     * @return 验证结果
     */
    boolean verifyEmailCode(String email, String code);
    
    /**
     * 清除邮箱验证码
     * @param email 邮箱地址
     */
    void clearEmailCode(String email);
} 