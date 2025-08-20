package com.example.demo02.service.impl;

import com.aliyun.dysmsapi20170525.Client;
import com.aliyun.dysmsapi20170525.models.SendSmsRequest;
import com.example.demo02.service.SmsService;
import com.example.demo02.utils.VerificationCodeManager;
import com.result.ResultCodeEnum;
import com.sms.AliyunSMSProperties;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * 短信服务实现类
 */
@Service
public class SmsServiceImpl implements SmsService {

    @Autowired
    private Client client;

    @Autowired
    private AliyunSMSProperties aliyunSMSProperties;
    
    @Autowired
    private VerificationCodeManager verificationCodeManager;

    @Override
    public ResultCodeEnum sendCode(String phone, String type) {
        // 1. 检查发送频率限制（防止频繁发送）
        if (verificationCodeManager.hasValidCode(phone, type)) {
            return ResultCodeEnum.APP_SEND_SMS_TOO_OFTEN;
        }

        // 2. 生成验证码
        String code = verificationCodeManager.generateCode(phone, type);
        
        // 在控制台打印验证码（便于开发测试）
        System.out.println("=== 短信验证码 ===");
        System.out.println("手机号: " + phone);
        System.out.println("类型: " + type);
        System.out.println("验证码: " + code);
        System.out.println("================");

        // 3. 构建短信请求
        SendSmsRequest request = new SendSmsRequest();
            request.setPhoneNumbers(phone);
        
        // 4. 根据类型设置短信模板
        if (Objects.equals(type, "login")) {
            request.setSignName(aliyunSMSProperties.getSignName());
            request.setTemplateCode(aliyunSMSProperties.getTemplateCode());
            request.setTemplateParam("{\"code\":\"" + code + "\"}");
        } else if (type.equals("register")) {
            request.setSignName(aliyunSMSProperties.getSignName());
            request.setTemplateCode(aliyunSMSProperties.getTemplateCode());
            request.setTemplateParam("{\"code\":\"" + code + "\"}");
        } else if (type.equals("forgot")) {
            request.setSignName(aliyunSMSProperties.getSignName());
            request.setTemplateCode(aliyunSMSProperties.getTemplateCode());
            request.setTemplateParam("{\"code\":\"" + code + "\"}");
        } else if (type.equals("bind")) {
            // 绑定手机号验证码
            request.setSignName(aliyunSMSProperties.getSignName());
            request.setTemplateCode(aliyunSMSProperties.getTemplateCode());
            request.setTemplateParam("{\"code\":\"" + code + "\"}");
        } else if (type.equals("change-password")) {
            // 修改密码验证码
            request.setSignName(aliyunSMSProperties.getSignName());
            request.setTemplateCode(aliyunSMSProperties.getTemplateCode());
            request.setTemplateParam("{\"code\":\"" + code + "\"}");
        } else {
            return ResultCodeEnum.PARAM_ERROR;
        }

        // 5. 发送短信
        try {
            client.sendSms(request);
            return ResultCodeEnum.SUCCESS;
        } catch (Exception e) {
            // 发送失败时，清除已生成的验证码，避免验证码泄露
            verificationCodeManager.removeCode(phone, type);
            // 记录错误日志
            System.err.println("短信发送失败: " + e.getMessage());
            return ResultCodeEnum.APP_SEND_SMS_ERROR;
        }
    }
    }
