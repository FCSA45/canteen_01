package com.example.demo03.service;

import com.example.demo03.dto.*;
import com.result.Result;

/**
 * 认证服务接口
 */
public interface AuthService {
    
    /**
     * 账号密码登录
     * @param request 登录请求
     * @param clientIp 客户端IP
     * @return 登录结果
     */
    Result<LoginResponse> login(LoginRequest request, String clientIp);
    
    /**
     * 手机号验证码登录
     * @param request 手机号登录请求
     * @param clientIp 客户端IP
     * @return 登录结果
     */
    Result<LoginResponse> phoneLogin(PhoneLoginRequest request, String clientIp);

    /**
     * 邮箱验证码登录
     * @param request 邮箱登录请求
     * @param clientIp 客户端IP
     * @return 登录结果
     */
    Result<LoginResponse> emailCodeLogin(EmailCodeLoginDto request, String clientIp);
    
    /**
     * 发送登录验证码
     * @param request 发送验证码请求
     * @return 发送结果
     */
    Result<Void> sendLoginCode(SendCodeRequest request);

    /**
     * 发送邮箱验证码
     * @param email 邮箱地址
     * @return 发送结果
     */
    Result<Void> sendEmailCode(String email);
    
    /**
     * 发送重置密码验证码
     * @param request 发送验证码请求
     * @return 发送结果
     */
    Result<Void> sendResetCode(SendCodeRequest request);
    
    /**
     * 重置密码
     * @param request 重置密码请求
     * @return 重置结果
     */
    Result<Void> resetPassword(ResetPasswordRequest request);
    
    /**
     * 登出
     * @param token JWT token
     * @return 登出结果
     */
    Result<Void> logout(String token);
    
    /**
     * 获取当前用户信息
     * @param token JWT token
     * @return 用户信息
     */
    Result<LoginResponse.UserInfo> getCurrentUser(String token);
} 