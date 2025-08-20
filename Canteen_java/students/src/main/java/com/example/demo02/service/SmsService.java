package com.example.demo02.service;

import com.result.ResultCodeEnum;

/**
 * 短信服务接口
 */
public interface SmsService {

    /**
     * 发送短信验证码
     *
     * @param phone 手机号
     * @param type  验证码类型
     */
    ResultCodeEnum sendCode(String phone, String type);





} 