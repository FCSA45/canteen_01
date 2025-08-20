package com.example.demo02.service;

import com.result.Result;
import java.util.Map;

/**
 * 支付密码服务接口
 * 负责处理所有支付密码相关的业务逻辑
 */
public interface PaymentPasswordService {

    /**
     * 检查用户是否已设置支付密码
     * @param userId 用户ID
     * @return 检查结果，包含支付密码状态和用户联系方式
     */
    Result<Map<String, Object>> checkPaymentPasswordStatus(Long userId);

    /**
     * 发送支付密码验证码
     * @param userId 用户ID
     * @param type 验证类型（email/sms）
     * @param contact 联系方式（邮箱或手机号）
     * @return 发送结果
     */
    Result<Void> sendPaymentVerificationCode(Long userId, String type, String contact);

    /**
     * 设置支付密码
     * @param userId 用户ID
     * @param type 验证类型（email/sms）
     * @param contact 联系方式（邮箱或手机号）
     * @param code 验证码
     * @param password 新支付密码
     * @return 设置结果
     */
    Result<Void> setPaymentPassword(Long userId, String type, String contact, String code, String password);

    /**
     * 修改支付密码
     * @param userId 用户ID
     * @param type 验证类型（email/sms）
     * @param contact 联系方式（邮箱或手机号）
     * @param code 验证码
     * @param oldPassword 原支付密码（可选）
     * @param newPassword 新支付密码
     * @return 修改结果
     */
    Result<Void> changePaymentPassword(Long userId, String type, String contact, String code, String oldPassword, String newPassword);

    /**
     * 忘记支付密码 - 重新设置
     * @param userId 用户ID
     * @param type 验证类型（email/sms）
     * @param contact 联系方式（邮箱或手机号）
     * @param code 验证码
     * @param newPassword 新支付密码
     * @return 重置结果
     */
    Result<Void> resetPaymentPassword(Long userId, String type, String contact, String code, String newPassword);

    /**
     * 验证支付密码
     * @param userId 用户ID
     * @param password 支付密码
     * @return 验证结果
     */
    Result<Boolean> verifyPaymentPassword(Long userId, String password);

    /**
     * 验证用户联系方式是否匹配
     * @param userId 用户ID
     * @param type 验证类型（email/sms）
     * @param contact 联系方式
     * @return 验证结果
     */
    Result<Boolean> validateUserContact(Long userId, String type, String contact);

    /**
     * 验证支付密码格式
     * @param password 支付密码
     * @return 验证结果
     */
    Result<Boolean> validatePasswordFormat(String password);

    /**
     * 检查用户是否有权限进行支付密码操作
     * @param userId 用户ID
     * @return 权限检查结果
     */
    Result<Boolean> checkUserPermission(Long userId);
} 