package com.example.demo03.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;


/**
 * 登录请求DTO
 */
@Data
public class LoginRequest {
    
    /**
     * 登录账号（支持用户名/工号/手机号）
     */
    @NotBlank(message = "登录账号不能为空")
    private String account;
    
    /**
     * 密码
     */
    @NotBlank(message = "密码不能为空")
    private String password;
} 