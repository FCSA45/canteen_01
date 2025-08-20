package com.example.demo01.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.entity.user.AdminUsers;
import com.example.demo01.dto.LoginRequest;
import com.example.demo01.dto.LoginResponse;
import com.example.demo01.dto.PhoneLoginRequest;
import com.example.demo01.dto.RegisterRequest;
import com.example.demo01.dto.EmailCodeLoginDto;
import com.example.demo01.dto.EmailRegisterDto;
import com.result.Result;
import jakarta.servlet.http.HttpSession;

import java.util.Map;

/**
* @author 35112
* @description 针对表【admin_users】的数据库操作Service
* @createDate 2025-05-30 00:26:50
*/
public interface AdminUsersService extends IService<AdminUsers> {

    /**
     * 根据用户名查询管理员
     * @param username 用户名
     * @return 管理员对象
     */
    AdminUsers findByUsername(String username);
    
    /**
     * 根据手机号查询管理员
     * @param phone 手机号
     * @return 管理员对象
     */
    AdminUsers findByPhone(String phone);
    
    /**
     * 根据邮箱查询管理员
     * @param email 邮箱地址
     * @return 管理员对象
     */
    AdminUsers findByEmail(String email);
    
    /**
     * 注册管理员
     * @param user 管理员信息
     * @return 注册结果
     */
    boolean register(AdminUsers user);
    
    /**
     * 更新最后登录信息
     * @param userId 用户ID

     */
    void updateLoginInfo(Long userId);

    /**
     * 管理员账号密码登录
     * @param loginRequest 登录请求
     * @param clientIp 客户端IP
     * @return 登录结果
     */
    Result<LoginResponse> login(LoginRequest loginRequest, String clientIp);

    /**
     * 管理员手机验证码登录
     * @param phoneLoginRequest 手机登录请求

     * @return 登录结果
     */
    Result<LoginResponse> loginWithCode(PhoneLoginRequest phoneLoginRequest, HttpSession session);

    /**
     * 管理员邮箱验证码登录
     * @param emailLoginRequest 邮箱登录请求
     * @param clientIp 客户端IP
     * @return 登录结果
     */
    Result<LoginResponse> emailLogin(EmailCodeLoginDto emailLoginRequest, String clientIp);

    /**
     * 管理员注册
     * @param registerRequest 注册请求
     * @return 注册结果
     */
    Result<Object> registerAdmin(RegisterRequest registerRequest,HttpSession session);

    /**
     * 管理员邮箱注册
     * @param emailRegisterRequest 邮箱注册请求
     * @return 注册结果
     */
    Result<Object> emailRegister(EmailRegisterDto emailRegisterRequest);

    /**
     * 发送短信验证码
     * @param phone 手机号
     * @return 发送结果
     */
    Result<Void> sendSmsCode(String phone, HttpSession session);

    /**
     * 发送邮箱验证码
     * @param email 邮箱地址
     * @return 发送结果
     */
    Result<Void> sendEmailCode(String email);

    /**
     * 更新个人信息
     * @param userId 用户ID
     * @param profileData 个人信息数据
     * @return 更新结果
     */
    boolean updateProfile(Long userId, Map<String, Object> profileData);

    /**
     * 修改密码
     * @param userId 用户ID
     * @param currentPassword 当前密码
     * @param newPassword 新密码
     * @return 修改结果
     */
    boolean changePassword(Long userId, String currentPassword, String newPassword);

    /**
     * 更新头像
     * @param userId 用户ID
     * @param avatarUrl 头像URL
     * @return 更新结果
     */
    boolean updateAvatar(Long userId, String avatarUrl);

}
