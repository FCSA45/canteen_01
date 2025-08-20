package com.example.demo01.service;

import com.example.demo01.dto.LoginDto;

/**
 * 登录服务接口
 */
public interface LoginService {

    /**
     * 获取短信验证码
     *
     * @param phone 手机号
     */
    void getSMSCode(String phone);

    /**
     * 登录
     *
     * @param loginDto 登录信息
     * @return JWT令牌
     */
    String login(LoginDto loginDto);
} 