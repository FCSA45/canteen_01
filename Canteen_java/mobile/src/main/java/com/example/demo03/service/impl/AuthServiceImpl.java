package com.example.demo03.service.impl;

import com.example.demo03.dto.*;
import com.example.demo03.entity.WindowAdmin;
import com.example.demo03.mapper.WindowAdminMapper;
import com.example.demo03.service.AuthService;
import com.example.demo03.service.EmailCodeService;
import com.example.demo03.service.SmsService;
import com.result.Result;
import com.result.ResultCodeEnum;
import com.utils.JwtUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 认证服务实现类
 */
@Slf4j
@Service
public class AuthServiceImpl implements AuthService {
    
    @Autowired
    private WindowAdminMapper windowAdminMapper;
    
    @Autowired
    private SmsService smsService;
    
    @Autowired
    private EmailCodeService emailCodeService;
    
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    
    @Override
    public Result<LoginResponse> login(LoginRequest request, String clientIp) {
        try {
            // 智能识别登录账号类型并查找用户（忽略状态）
            WindowAdmin user = findUserByAccountIgnoreStatus(request.getAccount());
            if (user == null) {
                return Result.error("账号不存在");
            }
            
            // 检查用户状态
            if (user.getStatus() != 1) {
                return Result.error("账号被禁用，请联系管理员");
            }
            
            // 验证密码
            if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
                return Result.error("密码错误");
            }
            
            // 更新登录信息
            windowAdminMapper.updateLastLoginInfo(user.getId(), clientIp);
            
            // 生成token和响应
            return generateLoginResponse(user);
            
        } catch (Exception e) {
            log.error("登录失败", e);
            return Result.error("登录失败");
        }
    }
    
    @Override
    public Result<LoginResponse> phoneLogin(PhoneLoginRequest request, String clientIp) {
        try {
            // 验证验证码
            if (!smsService.verifyCode(request.getPhone(), request.getCode(), "login")) {
                return Result.error("验证码错误或已过期");
            }
            
            // 查找用户
            WindowAdmin user = windowAdminMapper.findByPhone(request.getPhone());
            if (user == null) {
                return Result.error("手机号未绑定员工账号");
            }
            
            // 检查用户状态
            if (user.getStatus() != 1) {
                return Result.error("账号已被禁用");
            }
            
            // 清除已使用的验证码
            smsService.clearCode(request.getPhone(), "login");
            
            // 更新登录信息
            windowAdminMapper.updateLastLoginInfo(user.getId(), clientIp);
            
            // 生成token和响应
            return generateLoginResponse(user);
            
        } catch (Exception e) {
            log.error("手机号登录失败", e);
            return Result.error("登录失败");
        }
    }
    
    @Override
    public Result<Void> sendLoginCode(SendCodeRequest request) {
        try {
            // 检查手机号是否存在（忽略状态）
            WindowAdmin user = windowAdminMapper.findByPhoneIgnoreStatus(request.getPhone());
            if (user == null) {
                return Result.error("手机号未绑定员工账号");
            }
            
            // 检查用户状态
            if (user.getStatus() != 1) {
                return Result.error("账号已被禁用，请联系管理员");
            }
            
            // 直接使用SmsService发送验证码，而不是通过VerificationCodeManager
            if (smsService.sendLoginCode(request.getPhone())) {
                return Result.success();
            } else {
                return Result.error("发送验证码失败");
            }
        } catch (Exception e) {
            log.error("发送登录验证码失败", e);
            return Result.error("发送验证码失败");
        }
    }
    
    @Override
    public Result<Void> sendResetCode(SendCodeRequest request) {
        try {
            // 检查手机号是否存在（忽略状态，允许禁用用户重置密码）
            WindowAdmin user = windowAdminMapper.findByPhoneIgnoreStatus(request.getPhone());
            if (user == null) {
                return Result.error("手机号未绑定员工账号");
            }
            
            // 对于忘记密码功能，我们允许禁用用户重置密码
            // 但会在重置成功后提示用户联系管理员启用账号
            
            // 直接使用SmsService发送验证码
            if (smsService.sendResetCode(request.getPhone())) {
                return Result.success();
            } else {
                return Result.error("发送验证码失败");
            }
        } catch (Exception e) {
            log.error("发送重置验证码失败", e);
            return Result.error("发送验证码失败");
        }
    }
    
    @Override
    public Result<Void> resetPassword(ResetPasswordRequest request) {
        try {
            // 使用SmsService验证验证码，保持与发送时一致
            if (!smsService.verifyCode(request.getPhone(), request.getCode(), "reset")) {
                return Result.error("验证码错误或已过期");
            }
            
            // 检查用户是否存在（忽略状态）
            WindowAdmin user = windowAdminMapper.findByPhoneIgnoreStatus(request.getPhone());
            if (user == null) {
                return Result.error("手机号未绑定员工账号");
            }
            
            // 加密新密码
            String encryptedPassword = passwordEncoder.encode(request.getPassword());
            
            // 更新密码
            int result = windowAdminMapper.updatePasswordByPhone(request.getPhone(), encryptedPassword);
            if (result > 0) {
                // 清除已使用的验证码
                smsService.clearCode(request.getPhone(), "reset");
                
                // 如果用户之前被禁用，提示联系管理员
                if (user.getStatus() != 1) {
                    return Result.<Void>success(null, "密码重置成功！您的账号当前处于禁用状态，请联系管理员启用后再登录。");
                } else {
                    return Result.<Void>success(null, "密码重置成功，请使用新密码登录");
                }
            } else {
                return Result.error("重置密码失败");
            }
        } catch (Exception e) {
            log.error("重置密码失败", e);
            return Result.error("重置密码失败");
        }
    }
    
    @Override
    public Result<Void> logout(String token) {
        try {
            // 这里可以将token加入黑名单，实现真正的登出
            // 目前简化实现，只是返回成功
            return Result.success();
        } catch (Exception e) {
            log.error("登出失败", e);
            return Result.error("登出失败");
        }
    }
    
    @Override
    public Result<LoginResponse.UserInfo> getCurrentUser(String token) {
        try {
            if (!StringUtils.hasText(token)) {
                return Result.error("Token不能为空");
            }
            
            // 从token中解析用户ID
            Long userId = JwtUtil.getUserId(token);
            if (userId == null) {
                return Result.error("Token无效");
            }
            
            // 查询用户信息
            WindowAdmin user = windowAdminMapper.selectById(userId);
            if (user == null) {
                return Result.error("用户不存在");
            }
            
            // 构建用户信息
            LoginResponse.UserInfo userInfo = new LoginResponse.UserInfo();
            userInfo.setId(user.getId());
            userInfo.setStaffId(user.getStaffId());
            userInfo.setUsername(user.getUsername());
            userInfo.setRealName(user.getRealName());
            userInfo.setNickname(user.getNickname());
            userInfo.setAvatar(user.getAvatar());
            userInfo.setPhone(user.getPhone());
            userInfo.setWindowId(user.getWindowId());
            userInfo.setRestaurantId(user.getRestaurantId());
            userInfo.setRole("window_staff");
            
            return Result.success(userInfo);
        } catch (Exception e) {
            log.error("获取用户信息失败", e);
            return Result.error("获取用户信息失败");
        }
    }
    
    @Override
    public Result<LoginResponse> emailCodeLogin(EmailCodeLoginDto request, String clientIp) {
        try {
            // 验证邮箱验证码
            if (!emailCodeService.verifyEmailCode(request.getEmail(), request.getCode())) {
                return Result.error("验证码错误或已过期");
            }
            
            // 根据邮箱查找用户
            WindowAdmin user = windowAdminMapper.findByEmail(request.getEmail());
            if (user == null) {
                return Result.error("邮箱未绑定员工账号");
            }
            
            // 检查用户状态
            if (user.getStatus() != 1) {
                return Result.error("账号已被禁用");
            }
            
            // 清除已使用的验证码
            emailCodeService.clearEmailCode(request.getEmail());
            
            // 更新登录信息
            windowAdminMapper.updateLastLoginInfo(user.getId(), clientIp);
            
            // 生成token和响应
            return generateLoginResponse(user);
            
        } catch (Exception e) {
            log.error("邮箱登录失败", e);
            return Result.error("登录失败");
        }
    }
    
    @Override
    public Result<Void> sendEmailCode(String email) {
        try {
            // 检查邮箱是否存在（忽略状态）
            WindowAdmin user = windowAdminMapper.findByEmailIgnoreStatus(email);
            if (user == null) {
                return Result.error("邮箱未绑定员工账号");
            }
            
            // 检查用户状态
            if (user.getStatus() != 1) {
                return Result.error("账号已被禁用，请联系管理员");
            }
            
            // 发送邮箱验证码
            boolean sent = emailCodeService.sendEmailCode(email);
            if (sent) {
                return Result.success();
            } else {
                return Result.error("邮箱验证码发送失败");
            }
        } catch (Exception e) {
            log.error("发送邮箱验证码失败", e);
            return Result.error("发送验证码失败");
        }
    }
    
    /**
     * 智能识别账号类型并查找用户
     */
    private WindowAdmin findUserByAccount(String account) {
        // 判断是否为手机号（11位数字）
        if (account.matches("^1[3-9]\\d{9}$")) {
            return windowAdminMapper.findByPhone(account);
        }
        
        // 先尝试按工号查找
        WindowAdmin user = windowAdminMapper.findByStaffId(account);
        if (user != null) {
            return user;
        }
        
        // 再尝试按用户名查找
        return windowAdminMapper.findByUsername(account);
    }
    
    /**
     * 智能识别账号类型并查找用户（忽略状态）
     */
    private WindowAdmin findUserByAccountIgnoreStatus(String account) {
        // 判断是否为手机号（11位数字）
        if (account.matches("^1[3-9]\\d{9}$")) {
            return windowAdminMapper.findByPhoneIgnoreStatus(account);
        }
        
        // 先尝试按工号查找
        WindowAdmin user = windowAdminMapper.findByStaffIdIgnoreStatus(account);
        if (user != null) {
            return user;
        }
        
        // 再尝试按用户名查找
        return windowAdminMapper.findByUsernameIgnoreStatus(account);
    }
    
    /**
     * 生成登录响应
     */
    private Result<LoginResponse> generateLoginResponse(WindowAdmin user) {
        try {
            // 生成JWT token
            String token = JwtUtil.createToken(user.getId(), user.getStaffId());
            
            // 构建用户信息
            LoginResponse.UserInfo userInfo = new LoginResponse.UserInfo();
            userInfo.setId(user.getId());
            userInfo.setStaffId(user.getStaffId());
            userInfo.setUsername(user.getUsername());
            userInfo.setRealName(user.getRealName());
            userInfo.setNickname(user.getNickname());
            userInfo.setAvatar(user.getAvatar());
            userInfo.setPhone(user.getPhone());
            
            // 确保windowId不为null
            if (user.getWindowId() != null) {
                userInfo.setWindowId(user.getWindowId());
                log.info("用户 {} 登录成功，窗口ID: {}", user.getUsername(), user.getWindowId());
            } else {
                log.warn("用户 {} 未分配窗口ID，将无法使用菜单管理功能", user.getUsername());
            }
            
            userInfo.setRestaurantId(user.getRestaurantId());
            userInfo.setRole("window_staff");
            
            // 构建登录响应
            LoginResponse response = new LoginResponse();
            response.setToken(token);
            response.setUserInfo(userInfo);
            
            return Result.success(response);
        } catch (Exception e) {
            log.error("生成登录响应失败", e);
            return Result.error("登录失败");
        }
    }
} 