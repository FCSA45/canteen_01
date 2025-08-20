package com.example.demo02.service;

import com.example.demo02.dto.RegisterDto;
import com.example.demo02.dto.EmailRegisterDto;
import jakarta.validation.Valid;

import java.util.Map;

/**
 * 注册服务接口
 */
public interface RegisterService {

    /**
     * 手机号注册
     * @param registerDto 手机号注册信息
     * @return 注册结果
     */
    String register(@Valid RegisterDto registerDto);

    /**
     * 邮箱注册
     * @param emailRegisterDto 邮箱注册信息
     * @return 注册结果
     */
    String emailRegister(@Valid EmailRegisterDto emailRegisterDto);
}
