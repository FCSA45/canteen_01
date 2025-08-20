package com.example.demo03.controller;

import com.example.demo03.dto.*;
import com.example.demo03.service.AuthService;
import com.result.Result;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 认证控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*", allowedHeaders = "*", methods = {RequestMethod.GET, RequestMethod.POST, RequestMethod.PUT, RequestMethod.DELETE, RequestMethod.OPTIONS})
public class AuthController {
    
    @Autowired
    private AuthService authService;
    
    /**
     * 账号密码登录
     */
    @PostMapping("/login")
    public Result<LoginResponse> login(@Valid @RequestBody LoginRequest request,
                                     HttpServletRequest httpRequest) {
        String clientIp = getClientIp(httpRequest);
        log.info("用户登录尝试: account={}, ip={}", request.getAccount(), clientIp);
        
        Result<LoginResponse> result = authService.login(request, clientIp);
        if (result.getCode() == 200) {
            log.info("用户登录成功: account={}", request.getAccount());
        } else {
            log.warn("用户登录失败: account={}, reason={}", request.getAccount(), result.getMessage());
        }
        
        return result;
    }
    
    /**
     * 手机号验证码登录
     */
    @PostMapping("/phone-login")
    public Result<LoginResponse> phoneLogin(@Valid @RequestBody PhoneLoginRequest request,
                                          HttpServletRequest httpRequest) {
        String clientIp = getClientIp(httpRequest);
        log.info("手机号登录尝试: phone={}, ip={}", request.getPhone(), clientIp);
        
        Result<LoginResponse> result = authService.phoneLogin(request, clientIp);
        if (result.getCode() == 200) {
            log.info("手机号登录成功: phone={}", request.getPhone());
        } else {
            log.warn("手机号登录失败: phone={}, reason={}", request.getPhone(), result.getMessage());
        }
        
        return result;
    }

    /**
     * 邮箱验证码登录
     */
    @PostMapping("/email-code-login")
    public Result<LoginResponse> emailCodeLogin(@Valid @RequestBody EmailCodeLoginDto request,
                                              HttpServletRequest httpRequest) {
        String clientIp = getClientIp(httpRequest);
        log.info("邮箱登录尝试: email={}, ip={}", request.getEmail(), clientIp);
        
        Result<LoginResponse> result = authService.emailCodeLogin(request, clientIp);
        if (result.getCode() == 200) {
            log.info("邮箱登录成功: email={}", request.getEmail());
        } else {
            log.warn("邮箱登录失败: email={}, reason={}", request.getEmail(), result.getMessage());
        }
        
        return result;
    }
    
    /**
     * 发送登录验证码
     */
    @PostMapping("/send-code")
    public Result<Void> sendLoginCode(@Valid @RequestBody SendCodeRequest request) {
        log.info("发送登录验证码: phone={}", request.getPhone());
        
        Result<Void> result = authService.sendLoginCode(request);
        if (result.getCode() == 200) {
            log.info("登录验证码发送成功: phone={}", request.getPhone());
        } else {
            log.warn("登录验证码发送失败: phone={}, reason={}", request.getPhone(), result.getMessage());
        }
        
        return result;
    }

    /**
     * 发送邮箱验证码
     */
    @PostMapping("/send-email-code")
    public Result<Void> sendEmailCode(@RequestBody Map<String, String> params) {
        try {
            String email = params.get("email");
            if (email == null || email.trim().isEmpty()) {
                return Result.error("邮箱地址不能为空");
            }
            
            log.info("发送邮箱验证码: email={}", email);
            
            Result<Void> result = authService.sendEmailCode(email);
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
    
    /**
     * 发送重置密码验证码
     */
    @PostMapping("/send-reset-code")
    public Result<Void> sendResetCode(@Valid @RequestBody SendCodeRequest request) {
        log.info("发送重置验证码: phone={}", request.getPhone());
        
        Result<Void> result = authService.sendResetCode(request);
        if (result.getCode() == 200) {
            log.info("重置验证码发送成功: phone={}", request.getPhone());
        } else {
            log.warn("重置验证码发送失败: phone={}, reason={}", request.getPhone(), result.getMessage());
        }
        
        return result;
    }
    
    /**
     * 重置密码
     */
    @PostMapping("/reset-password")
    public Result<Void> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        log.info("重置密码: phone={}", request.getPhone());
        
        Result<Void> result = authService.resetPassword(request);
        if (result.getCode() == 200) {
            log.info("密码重置成功: phone={}", request.getPhone());
        } else {
            log.warn("密码重置失败: phone={}, reason={}", request.getPhone(), result.getMessage());
        }
        
        return result;
    }
    
    /**
     * 登出
     */
    @PostMapping("/logout")
    public Result<Void> logout(HttpServletRequest request) {
        String token = extractToken(request);
        log.info("用户登出: token={}", token != null ? "***" : "null");
        
        return authService.logout(token);
    }
    
    /**
     * 获取当前用户信息
     */
    @GetMapping("/current-user")
    public Result<LoginResponse.UserInfo> getCurrentUser(HttpServletRequest request) {
        String token = extractToken(request);
        if (token == null) {
            return Result.error("未提供认证token");
        }
        
        return authService.getCurrentUser(token);
    }
    
    /**
     * 获取客户端IP地址
     */
    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_CLIENT_IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_X_FORWARDED_FOR");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        return ip;
    }
    
    /**
     * 从请求中提取token
     */
    private String extractToken(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (bearerToken != null && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }
} 