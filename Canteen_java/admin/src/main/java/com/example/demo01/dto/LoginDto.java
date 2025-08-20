package com.example.demo01.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 登录VO类
 */
@Data
public class LoginDto {

    /**
     * 手机号
     */
    @NotBlank(message = "手机号不能为空")
    private String phone;

    /**
     * 验证码
     */
    @NotBlank(message = "验证码不能为空")
    private String code;

    /**
     * 用户类型（可选）
     */
    private String userType;
} 