package com.example.demo01.controller;



import com.example.demo01.dto.LoginRequest;
import com.example.demo01.dto.LoginResponse;
import com.example.demo01.dto.PhoneLoginRequest;
import com.example.demo01.dto.RegisterRequest;
import com.example.demo01.dto.EmailCodeLoginDto;
import com.example.demo01.dto.EmailRegisterDto;

import com.example.demo01.service.AdminUsersService;
import com.result.Result;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 认证控制器
 */
@Slf4j
@RestController
@RequestMapping("/admin")
public class AuthController {

    @Autowired
    private AdminUsersService adminUsersService;

    /**
     * 账号密码登录
     *
     * @param loginRequest 登录请求
     * @param request HTTP请求
     * @return 登录结果
     */
    @PostMapping("/login")
    public Result<LoginResponse> login(@Valid @RequestBody LoginRequest loginRequest, HttpServletRequest request) {
        return adminUsersService.login(loginRequest, request.getRemoteAddr());
    }

    /**
     * 手机验证码登录
     *
     * @param phoneLoginRequest 手机登录请求

     * @return 登录结果
     */
    @PostMapping("/loginWithCode")
    public Result<LoginResponse> loginWithCode(@Valid @RequestBody PhoneLoginRequest phoneLoginRequest, HttpSession session) {
        return adminUsersService.loginWithCode(phoneLoginRequest,session);
    }

    /**
     * 邮箱验证码登录
     *
     * @param emailLoginRequest 邮箱登录请求
     * @param request HTTP请求
     * @return 登录结果
     */
    @PostMapping("/email-login")
    public Result<LoginResponse> emailLogin(@Valid @RequestBody EmailCodeLoginDto emailLoginRequest, HttpServletRequest request) {
        String clientIp = request.getRemoteAddr();
        log.info("邮箱登录尝试: email={}, ip={}", emailLoginRequest.getEmail(), clientIp);
        
        Result<LoginResponse> result = adminUsersService.emailLogin(emailLoginRequest, clientIp);
        if (result.getCode() == 200) {
            log.info("邮箱登录成功: email={}", emailLoginRequest.getEmail());
        } else {
            log.warn("邮箱登录失败: email={}, reason={}", emailLoginRequest.getEmail(), result.getMessage());
        }
        
        return result;
    }

    /**
     * 管理员注册
     *
     * @param registerRequest 注册请求
     * @return 注册结果
     */
    @PostMapping("/register")
    public Result<Object> register(@Valid @RequestBody RegisterRequest registerRequest ,HttpSession session) {
        return adminUsersService.registerAdmin(registerRequest,session);
    }

    /**
     * 邮箱注册
     *
     * @param emailRegisterRequest 邮箱注册请求
     * @return 注册结果
     */
    @PostMapping("/email-register")
    public Result<Object> emailRegister(@Valid @RequestBody EmailRegisterDto emailRegisterRequest) {
        log.info("邮箱注册尝试: email={}, username={}", emailRegisterRequest.getEmail(), emailRegisterRequest.getUsername());
        
        Result<Object> result = adminUsersService.emailRegister(emailRegisterRequest);
        if (result.getCode() == 200) {
            log.info("邮箱注册成功: email={}, username={}", emailRegisterRequest.getEmail(), emailRegisterRequest.getUsername());
        } else {
            log.warn("邮箱注册失败: email={}, reason={}", emailRegisterRequest.getEmail(), result.getMessage());
        }
        
        return result;
    }

    /**
     * 发送短信验证码
     *
     * @param params 请求参数
     * @return 发送结果
     */
    @PostMapping("/send-sms-code")
    public Result<Void> sendSmsCode(@RequestBody Map<String, String> params, HttpSession session) {
        String phone = params.get("phone");
        if (phone == null || phone.trim().isEmpty()) {
            return Result.error("手机号不能为空");
        }
        return adminUsersService.sendSmsCode(phone, session);
    }

    /**
     * 发送邮箱验证码
     *
     * @param params 请求参数
     * @return 发送结果
     */
    @PostMapping("/send-email-code")
    public Result<Void> sendEmailCode(@RequestBody Map<String, String> params) {
        try {
            String email = params.get("email");
            if (email == null || email.trim().isEmpty()) {
                return Result.error("邮箱地址不能为空");
            }
            
            log.info("发送邮箱验证码: email={}", email);
            
            Result<Void> result = adminUsersService.sendEmailCode(email);
            if (result.getCode() == 200) {
                log.info("邮箱验证码发送成功: email={}", email);
            } else {
                log.warn("邮箱验证码发送失败: email={}, reason={}", email, result.getMessage());
            }
            
            return result;
        } catch (Exception e) {
            log.error("发送邮箱验证码异常", e);
            return Result.error("验证码发送失败：" + e.getMessage());
        }
    }


} 