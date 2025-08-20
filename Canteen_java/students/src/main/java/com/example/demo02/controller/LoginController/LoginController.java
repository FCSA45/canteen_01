package com.example.demo02.controller.LoginController;

import com.example.demo02.dto.BindEmailDto;
import com.example.demo02.dto.BindPhoneDto;
import com.example.demo02.dto.ChangePasswordDto;
import com.example.demo02.dto.EmailCodeLoginDto;
import com.example.demo02.dto.LoginDto;
import com.example.demo02.service.LoginService;
import com.example.demo02.service.SmsService;
import com.result.Result;
import com.result.ResultCodeEnum;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;


/**
 * 登录控制器 - 只负责HTTP请求处理，业务逻辑委托给Service层
 */
@RestController
@RequestMapping("/auth")
public class LoginController {

    @Autowired
    private LoginService loginService;
    
    @Autowired
    private SmsService smsService;

    /**
     * 学生账号密码登录
     */
    @PostMapping("/login")
    public Result<String> userLogin(@RequestBody @Valid LoginDto loginDto) {
        try {
            String jwt = loginService.login(loginDto);
            return Result.success(jwt, "登录成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 邮箱验证码登录
     */
    @PostMapping("/email-code-login")
    public Result<String> emailCodeLogin(@RequestBody @Valid EmailCodeLoginDto emailCodeLoginDto) {
        try {
            String jwt = loginService.emailCodeLogin(emailCodeLoginDto);
            return Result.success(jwt, "邮箱验证码登录成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 短信验证码登录
     */
    @PostMapping("/sms-login")
    public Result<String> smsLogin(@RequestBody Map<String, String> params) {
        try {
            String phone = params.get("phone");
            String code = params.get("code");
            
            if (phone == null || phone.trim().isEmpty()) {
                return Result.error(ResultCodeEnum.PARAM_ERROR.getCode(), "手机号不能为空");
            }
            
            if (code == null || code.trim().isEmpty()) {
                return Result.error(ResultCodeEnum.PARAM_ERROR.getCode(), "验证码不能为空");
            }
            
            // 调用登录服务进行短信验证码登录
            String jwt = loginService.smsLogin(phone, code);
            return Result.success(jwt, "短信验证码登录成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 发送邮箱验证码
     */
    @PostMapping("/send-email-code")
    public Result<Void> sendEmailCode(@RequestBody Map<String, String> params) {
        try {
            String email = params.get("email");
            if (email == null || email.trim().isEmpty()) {
                return Result.error(ResultCodeEnum.PARAM_ERROR.getCode(), "邮箱地址不能为空");
            }
            
            boolean sent = loginService.sendEmailVerificationCode(email);
            if (sent) {
                return Result.success(null, "验证码发送成功");
            } else {
                return Result.error("验证码发送失败");
            }
        } catch (Exception e) {
            return Result.error("验证码发送失败：" + e.getMessage());
        }
    }

    /**
     * 发送短信验证码
     */
    @PostMapping("/send-sms")
    public Result<Void> sendSmsCode(@RequestBody Map<String, String> params) {
        try {
            String phone = params.get("phone");
            String type = params.get("type");
            
            if (phone == null || phone.trim().isEmpty()) {
                return Result.error(ResultCodeEnum.PARAM_ERROR.getCode(), "手机号不能为空");
            }
            
            if (type == null || type.trim().isEmpty()) {
                return Result.error(ResultCodeEnum.PARAM_ERROR.getCode(), "验证码类型不能为空");
            }
            
            // 调用短信服务发送验证码
            try {
                ResultCodeEnum result = smsService.sendCode(phone, type);
                if (result == ResultCodeEnum.SUCCESS) {
                    return Result.success(null, "验证码发送成功");
                } else {
                    return Result.error(result.getCode(), result.getMessage());
                }
            } catch (Exception e) {
                return Result.error("验证码发送失败：" + e.getMessage());
            }
        } catch (Exception e) {
            return Result.error("发送验证码时发生异常：" + e.getMessage());
        }
    }

    /**
     * 绑定邮箱
     */
    @PostMapping("/bind-email")
    public Result<Void> bindEmail(@RequestBody @Valid BindEmailDto bindEmailDto, HttpServletRequest request) {
        try {
            String token = extractToken(request);
            if (token == null) {
                return Result.error(ResultCodeEnum.UNAUTHORIZED.getCode(), "用户未登录");
            }
            
            boolean result = loginService.bindEmail(bindEmailDto, token);
            if (result) {
                return Result.success(null, "邮箱绑定成功");
            } else {
                return Result.error("邮箱绑定失败");
            }
        } catch (Exception e) {
            return Result.error("邮箱绑定失败：" + e.getMessage());
        }
    }

    /**
     * 绑定手机号
     */
    @PostMapping("/bind-phone")
    public Result<Void> bindPhone(@RequestBody @Valid BindPhoneDto bindPhoneDto, HttpServletRequest request) {
        try {
            String token = extractToken(request);
            if (token == null) {
                return Result.error(ResultCodeEnum.UNAUTHORIZED.getCode(), "用户未登录");
            }
            
            boolean result = loginService.bindPhone(bindPhoneDto, token);
            if (result) {
                return Result.success(null, "手机号绑定成功");
            } else {
                return Result.error("手机号绑定失败");
            }
        } catch (Exception e) {
            return Result.error("手机号绑定失败：" + e.getMessage());
        }
    }

    /**
     * 获取用户信息
     */
    @GetMapping("/user-info")
    public Result<Object> getUserInfo(HttpServletRequest request) {
        try {
            String token = extractToken(request);
            if (token == null) {
                return Result.error(ResultCodeEnum.UNAUTHORIZED.getCode(), "用户未登录");
            }
            
            Object userInfo = loginService.getCurrentUserInfo(token);
            return Result.success(userInfo, "获取用户信息成功");
        } catch (Exception e) {
            return Result.error("获取用户信息失败：" + e.getMessage());
        }
    }

    /**
     * 修改密码
     */
    @PostMapping("/change-password")
    public Result<Void> changePassword(@RequestBody @Valid ChangePasswordDto changePasswordDto, HttpServletRequest request) {
        try {
            String token = extractToken(request);
            if (token == null) {
                return Result.error(ResultCodeEnum.UNAUTHORIZED.getCode(), "用户未登录");
            }
            
            boolean result = loginService.changePassword(changePasswordDto, token);
            if (result) {
                return Result.success(null, "密码修改成功");
            } else {
                return Result.error("密码修改失败");
            }
        } catch (Exception e) {
            return Result.error("密码修改失败：" + e.getMessage());
        }
    }

    /**
     * 从请求中提取token
     */
    private String extractToken(HttpServletRequest request) {
        String token = request.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            return token.substring(7);
        }
        return null;
    }
}
