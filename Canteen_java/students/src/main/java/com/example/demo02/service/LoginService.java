package com.example.demo02.service;

import com.example.demo02.dto.BindEmailDto;
import com.example.demo02.dto.BindPhoneDto;
import com.example.demo02.dto.ChangePasswordDto;
import com.example.demo02.dto.EmailCodeLoginDto;
import com.example.demo02.dto.LoginDto;


public interface LoginService {

    /**
     * 学号密码登录
     */
    String login(LoginDto loginDto);
    

    
    /**
     * 邮箱验证码登录
     */
    String emailCodeLogin(EmailCodeLoginDto emailCodeLoginDto);
    
    /**
     * 短信验证码登录
     */
    String smsLogin(String phone, String code);
    
    /**
     * 绑定邮箱
     */
    boolean bindEmail(BindEmailDto bindEmailDto, String token);
    
    /**
     * 绑定手机号
     */
    boolean bindPhone(BindPhoneDto bindPhoneDto, String token);
    
    /**
     * 修改密码
     */
    boolean changePassword(ChangePasswordDto changePasswordDto, String token);
    
    /**
     * 获取当前用户信息
     */
    Object getCurrentUserInfo(String token);
    
    /**
     * 发送邮箱验证码
     */
    boolean sendEmailVerificationCode(String email);
}
