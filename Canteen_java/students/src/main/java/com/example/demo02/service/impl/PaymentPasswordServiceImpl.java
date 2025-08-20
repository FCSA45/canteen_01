package com.example.demo02.service.impl;

import com.example.demo02.entity.CampusUser;
import com.example.demo02.entity.UserBalance;
import com.example.demo02.mapper.CampusUserMapper;
import com.example.demo02.mapper.UserBalanceMapper;
import com.example.demo02.service.PaymentPasswordService;
import com.example.demo02.service.EmailCodeService;
import com.example.demo02.service.SmsService;

import com.example.demo02.utils.VerificationCodeManager;
import com.result.Result;
import com.result.ResultCodeEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.DigestUtils;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * 支付密码服务实现类
 * 负责处理所有支付密码相关的业务逻辑
 */
@Service
@Slf4j
public class PaymentPasswordServiceImpl implements PaymentPasswordService {

    @Autowired
    private CampusUserMapper campusUserMapper;

    @Autowired
    private UserBalanceMapper userBalanceMapper;

    @Autowired
    private EmailCodeService emailCodeService;

    @Autowired
    private SmsService smsService;

    @Autowired
    private VerificationCodeManager verificationCodeManager;

    @Override
    public Result<Map<String, Object>> checkPaymentPasswordStatus(Long userId) {
        try {
            log.info("检查用户支付密码状态，用户ID: {}", userId);
            
            CampusUser user = campusUserMapper.selectById(userId);
            if (user == null) {
                return Result.error("用户不存在");
            }
            
            // 检查user_balance表中的支付密码
            UserBalance userBalance = userBalanceMapper.selectByUserId(userId);
            boolean hasPaymentPassword = false;
            
            if (userBalance != null && userBalance.getPaymentPassword() != null && !userBalance.getPaymentPassword().trim().isEmpty()) {
                hasPaymentPassword = true;
            }
            
            Map<String, Object> result = new HashMap<>();
            result.put("hasPaymentPassword", hasPaymentPassword);
            result.put("phone", user.getPhone());
            result.put("email", user.getEmail());
            result.put("userId", userId);
            
            log.info("用户支付密码状态检查完成，用户ID: {}, 已设置密码: {}", userId, hasPaymentPassword);
            return Result.success(result);
            
        } catch (Exception e) {
            log.error("检查用户支付密码状态失败，用户ID: {}", userId, e);
            return Result.error("检查支付密码状态失败：" + e.getMessage());
        }
    }

    @Override
    public Result<Void> sendPaymentVerificationCode(Long userId, String type, String contact) {
        try {
            log.info("发送支付密码验证码，用户ID: {}, 类型: {}, 联系方式: {}", userId, type, contact);
            
            // 验证参数
            if (type == null || contact == null) {
                return Result.error("参数不能为空");
            }
            
            // 验证用户联系方式
            Result<Boolean> contactValidation = validateUserContact(userId, type, contact);
            if (contactValidation.getCode() != 200) {
                return Result.error(contactValidation.getMessage());
            }
            
            // 发送验证码
            if ("email".equals(type)) {
                boolean sent = emailCodeService.sendEmailCode(contact);
                if (sent) {
                    log.info("邮箱验证码发送成功，用户ID: {}, 邮箱: {}", userId, contact);
                    return Result.success(null, "邮箱验证码发送成功");
                } else {
                    return Result.error("邮箱验证码发送失败");
                }
            } else if ("sms".equals(type)) {
                ResultCodeEnum result = smsService.sendCode(contact, "payment-password");
                if (result == ResultCodeEnum.SUCCESS) {
                    log.info("短信验证码发送成功，用户ID: {}, 手机号: {}", userId, contact);
                    return Result.success(null, "短信验证码发送成功");
                } else {
                    return Result.error(result.getCode(), result.getMessage());
                }
            } else {
                return Result.error("不支持的验证方式");
            }
            
        } catch (Exception e) {
            log.error("发送支付密码验证码失败，用户ID: {}", userId, e);
            return Result.error("发送验证码失败：" + e.getMessage());
        }
    }

    @Override
    @Transactional
    public Result<Void> setPaymentPassword(Long userId, String type, String contact, String code, String password) {
        try {
            log.info("设置支付密码，用户ID: {}, 验证类型: {}", userId, type);
            
            // 验证参数
            if (type == null || contact == null || code == null || password == null) {
                return Result.error("参数不能为空");
            }
            
            // 验证密码格式
            Result<Boolean> passwordValidation = validatePasswordFormat(password);
            if (passwordValidation.getCode() != 200) {
                return Result.error(passwordValidation.getMessage());
            }
            
            // 验证用户联系方式
            Result<Boolean> contactValidation = validateUserContact(userId, type, contact);
            if (contactValidation.getCode() != 200) {
                return Result.error(contactValidation.getMessage());
            }
            
            // 验证验证码
            boolean codeValid = verifyVerificationCode(type, contact, code);
            if (!codeValid) {
                return Result.error("验证码错误或已过期");
            }
            
            // 设置支付密码
            boolean success = setUserPaymentPassword(userId, password);
            if (success) {
                log.info("设置支付密码成功，用户ID: {}", userId);
                return Result.success(null, "支付密码设置成功");
            } else {
                return Result.error("支付密码设置失败");
            }
            
        } catch (Exception e) {
            log.error("设置支付密码失败，用户ID: {}", userId, e);
            return Result.error("设置支付密码失败：" + e.getMessage());
        }
    }

    @Override
    @Transactional
    public Result<Void> changePaymentPassword(Long userId, String type, String contact, String code, String oldPassword, String newPassword) {
        try {
            log.info("修改支付密码，用户ID: {}, 验证类型: {}", userId, type);
            
            // 验证参数
            if (type == null || contact == null || code == null || newPassword == null) {
                return Result.error("参数不能为空");
            }
            
            // 验证新密码格式
            Result<Boolean> passwordValidation = validatePasswordFormat(newPassword);
            if (passwordValidation.getCode() != 200) {
                return Result.error(passwordValidation.getMessage());
            }
            
            // 验证用户联系方式
            Result<Boolean> contactValidation = validateUserContact(userId, type, contact);
            if (contactValidation.getCode() != 200) {
                return Result.error(contactValidation.getMessage());
            }
            
            // 验证验证码
            boolean codeValid = verifyVerificationCode(type, contact, code);
            if (!codeValid) {
                return Result.error("验证码错误或已过期");
            }
            
            // 检查是否已有支付密码，如果有则需要验证原密码
            Result<Map<String, Object>> statusResult = checkPaymentPasswordStatus(userId);
            if (statusResult.getCode() == 200) {
                Map<String, Object> status = statusResult.getData();
                boolean hasPaymentPassword = (Boolean) status.get("hasPaymentPassword");
                
                if (hasPaymentPassword && oldPassword != null && !oldPassword.trim().isEmpty()) {
                    // 验证原支付密码
                    Result<Boolean> oldPasswordValidation = verifyPaymentPassword(userId, oldPassword);
                    if (oldPasswordValidation.getCode() != 200 || !oldPasswordValidation.getData()) {
                        return Result.error("原支付密码错误");
                    }
                }
            }
            
            // 修改支付密码
            boolean success = setUserPaymentPassword(userId, newPassword);
            if (success) {
                log.info("修改支付密码成功，用户ID: {}", userId);
                return Result.success(null, "支付密码修改成功");
            } else {
                return Result.error("支付密码修改失败");
            }
            
        } catch (Exception e) {
            log.error("修改支付密码失败，用户ID: {}", userId, e);
            return Result.error("修改支付密码失败：" + e.getMessage());
        }
    }

    @Override
    @Transactional
    public Result<Void> resetPaymentPassword(Long userId, String type, String contact, String code, String newPassword) {
        try {
            log.info("重置支付密码（忘记密码），用户ID: {}, 验证类型: {}", userId, type);
            
            // 验证参数
            if (type == null || contact == null || code == null || newPassword == null) {
                return Result.error("参数不能为空");
            }
            
            // 验证新密码格式
            Result<Boolean> passwordValidation = validatePasswordFormat(newPassword);
            if (passwordValidation.getCode() != 200) {
                return Result.error(passwordValidation.getMessage());
            }
            
            // 验证用户联系方式
            Result<Boolean> contactValidation = validateUserContact(userId, type, contact);
            if (contactValidation.getCode() != 200) {
                return Result.error(contactValidation.getMessage());
            }
            
            // 验证验证码
            boolean codeValid = verifyVerificationCode(type, contact, code);
            if (!codeValid) {
                return Result.error("验证码错误或已过期");
            }
            
            // 重置支付密码（忘记密码不需要验证原密码）
            boolean success = setUserPaymentPassword(userId, newPassword);
            if (success) {
                log.info("重置支付密码成功，用户ID: {}", userId);
                return Result.success(null, "支付密码重置成功");
            } else {
                return Result.error("支付密码重置失败");
            }
            
        } catch (Exception e) {
            log.error("重置支付密码失败，用户ID: {}", userId, e);
            return Result.error("重置支付密码失败：" + e.getMessage());
        }
    }

    @Override
    public Result<Boolean> verifyPaymentPassword(Long userId, String password) {
        try {
            log.info("验证支付密码，用户ID: {}", userId);
            
            if (password == null || password.isEmpty()) {
                return Result.error("支付密码不能为空");
            }
            
            // 从user_balance表获取支付密码
            UserBalance userBalance = userBalanceMapper.selectByUserId(userId);
            if (userBalance == null || userBalance.getPaymentPassword() == null) {
                return Result.error("用户未设置支付密码");
            }
            
            String encryptedPassword = DigestUtils.md5DigestAsHex(password.getBytes());
            boolean isValid = encryptedPassword.equals(userBalance.getPaymentPassword());
            
            log.info("支付密码验证结果，用户ID: {}, 验证结果: {}", userId, isValid);
            return Result.success(isValid);
            
        } catch (Exception e) {
            log.error("验证支付密码失败，用户ID: {}", userId, e);
            return Result.error("验证支付密码失败：" + e.getMessage());
        }
    }

    @Override
    public Result<Boolean> validateUserContact(Long userId, String type, String contact) {
        try {
            log.info("验证用户联系方式，用户ID: {}, 类型: {}, 联系方式: {}", userId, type, contact);
            
            CampusUser user = campusUserMapper.selectById(userId);
            if (user == null) {
                return Result.error("用户不存在");
            }
            
            boolean isValid = false;
            if ("email".equals(type)) {
                isValid = contact.equals(user.getEmail());
                if (!isValid) {
                    return Result.error("邮箱地址与账户不匹配");
                }
            } else if ("sms".equals(type)) {
                isValid = contact.equals(user.getPhone());
                if (!isValid) {
                    return Result.error("手机号与账户不匹配");
                }
            } else {
                return Result.error("不支持的验证方式");
            }
            
            log.info("用户联系方式验证通过，用户ID: {}, 类型: {}", userId, type);
            return Result.success(true);
            
        } catch (Exception e) {
            log.error("验证用户联系方式失败，用户ID: {}", userId, e);
            return Result.error("验证联系方式失败：" + e.getMessage());
        }
    }

    @Override
    public Result<Boolean> validatePasswordFormat(String password) {
        try {
            if (password == null || password.trim().isEmpty()) {
                return Result.error("支付密码不能为空");
            }
            
            // 验证密码格式（6位数字）
            if (!password.matches("^\\d{6}$")) {
                return Result.error("支付密码必须是6位数字");
            }
            
            return Result.success(true);
            
        } catch (Exception e) {
            log.error("验证支付密码格式失败", e);
            return Result.error("验证密码格式失败：" + e.getMessage());
        }
    }

    @Override
    public Result<Boolean> checkUserPermission(Long userId) {
        try {
            log.info("检查用户权限，用户ID: {}", userId);
            
            if (userId == null) {
                return Result.error("用户ID不能为空");
            }
            
            CampusUser user = campusUserMapper.selectById(userId);
            if (user == null) {
                return Result.error("用户不存在");
            }
            
            // 检查用户状态
            if (user.getStatus() == null || user.getStatus() != 1) {
                return Result.error("用户账户已被禁用");
            }
            
            log.info("用户权限检查通过，用户ID: {}", userId);
            return Result.success(true);
            
        } catch (Exception e) {
            log.error("检查用户权限失败，用户ID: {}", userId, e);
            return Result.error("检查用户权限失败：" + e.getMessage());
        }
    }

    // ==================== 私有辅助方法 ====================

    /**
     * 验证验证码
     */
    private boolean verifyVerificationCode(String type, String contact, String code) {
        try {
            if ("email".equals(type)) {
                return emailCodeService.verifyEmailCode(contact, code);
            } else if ("sms".equals(type)) {
                return verificationCodeManager.verifyCode(contact, "payment-password", code);
            }
            return false;
        } catch (Exception e) {
            log.error("验证验证码失败", e);
            return false;
        }
    }

    /**
     * 设置用户支付密码
     */
    private boolean setUserPaymentPassword(Long userId, String password) {
        try {
            // 确保user_balance记录存在
            UserBalance userBalance = userBalanceMapper.selectByUserId(userId);
            if (userBalance == null) {
                // 创建用户余额账户
                userBalanceMapper.createUserBalance(userId);
                userBalance = userBalanceMapper.selectByUserId(userId);
            }
            
            // 加密密码
            String encryptedPassword = DigestUtils.md5DigestAsHex(password.getBytes());
            
            // 更新支付密码
            userBalance.setPaymentPassword(encryptedPassword);
            userBalance.setUpdatedAt(new Date());
            
            int updateResult = userBalanceMapper.updateById(userBalance);
            return updateResult > 0;
            
        } catch (Exception e) {
            log.error("设置用户支付密码失败，用户ID: {}", userId, e);
            return false;
        }
    }
} 