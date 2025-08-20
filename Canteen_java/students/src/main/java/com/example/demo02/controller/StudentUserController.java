package com.example.demo02.controller;

import com.example.demo02.service.PaymentPasswordService;
import com.example.demo02.service.UserPointsService;
import com.example.demo02.service.UserBalanceService;
import com.example.demo02.service.EmailCodeService;
import com.example.demo02.service.SmsService;
import com.example.demo02.utils.VerificationCodeManager;
import com.example.demo02.mapper.CampusUserMapper;
import com.example.demo02.utils.UserAuthUtil;
import com.result.Result;
import com.result.ResultCodeEnum;
import com.utils.JwtUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

/**
 * 学生端用户信息控制器
 */
@RestController
@RequestMapping("/api/user")
@Tag(name = "学生端用户信息管理", description = "学生端用户信息相关接口")
@Slf4j
public class StudentUserController {

    @Autowired
    private PaymentPasswordService paymentPasswordService;

    @Autowired
    private UserBalanceService userBalanceService;

    @Autowired
    private EmailCodeService emailCodeService;

    @Autowired
    private SmsService smsService;

    @Autowired
    private VerificationCodeManager verificationCodeManager;

    @Autowired
    private CampusUserMapper campusUserMapper;

    @Autowired
    private UserPointsService userPointsService;

    @GetMapping("/balance")
    @Operation(summary = "获取用户余额", description = "获取当前登录用户的账户余额信息")
    public Result<Map<String, Object>> getUserBalance(HttpServletRequest request) {
        try {
            // JWT认证
            String token = extractToken(request);
            if (token == null) {
                return Result.error("未登录，请先登录");
            }
            
            Long userId = JwtUtil.getUserId(token);
            if (userId == null) {
                return Result.error("认证失败，请重新登录");
            }
            
            // 获取用户余额信息
            BigDecimal balance = userBalanceService.getUserBalance(userId);
            
            // 构建响应数据
            Map<String, Object> balanceInfo = new HashMap<>();
            balanceInfo.put("balance", balance);
            balanceInfo.put("current_balance", balance);
            balanceInfo.put("available_balance", balance);
            balanceInfo.put("userId", userId);
            
            log.info("获取用户余额成功，用户ID: {}, 余额: {}", userId, balance);
            return Result.success(balanceInfo);
            
        } catch (Exception e) {
            log.error("获取用户余额失败", e);
            return Result.error("获取余额信息失败：" + e.getMessage());
        }
    }

    @GetMapping("/balance/history")
    @Operation(summary = "获取余额变动历史", description = "获取用户的余额变动记录")
    public Result<Object> getBalanceHistory(
            @RequestParam(defaultValue = "20") Integer limit,
            HttpServletRequest request) {
        try {
            // JWT认证
            String token = extractToken(request);
            if (token == null) {
                return Result.error("未登录，请先登录");
            }
            
            Long userId = JwtUtil.getUserId(token);
            if (userId == null) {
                return Result.error("认证失败，请重新登录");
            }
            
            // 获取余额变动记录
            return Result.success(userBalanceService.getUserBalanceLogs(userId, limit));
            
        } catch (Exception e) {
            log.error("获取余额变动历史失败", e);
            return Result.error("获取历史记录失败：" + e.getMessage());
        }
    }

    @PostMapping("/payment-password/verify")
    @Operation(summary = "验证支付密码", description = "验证用户支付密码")
    public Result<Boolean> verifyPaymentPassword(
            @RequestBody Map<String, String> requestData,
            HttpServletRequest request) {
        try {
            // JWT认证
            String token = extractToken(request);
            if (token == null) {
                return Result.error("未登录，请先登录");
            }
            
            Long userId = JwtUtil.getUserId(token);
            if (userId == null) {
                return Result.error("认证失败，请重新登录");
            }
            
            String password = requestData.get("password");
            if (password == null || password.trim().isEmpty()) {
                return Result.error("支付密码不能为空");
            }
            
            // 验证支付密码
            boolean isValid = userBalanceService.verifyPaymentPassword(userId, password);
            
            if (isValid) {
                log.info("支付密码验证成功，用户ID: {}", userId);
                return Result.success(true);
            } else {
                log.warn("支付密码验证失败，用户ID: {}", userId);
                return Result.error("支付密码错误");
            }
            
        } catch (Exception e) {
            log.error("验证支付密码失败", e);
            return Result.error("验证支付密码失败：" + e.getMessage());
        }
    }

    // ==================== 用户积分 ====================

    @GetMapping("/points")
    @Operation(summary = "获取当前用户积分")
    public Result<Map<String, Object>> getCurrentPoints(HttpServletRequest request) {
        try {
            String token = extractToken(request);
            if (token == null) return Result.error("未登录或token无效");
            Long userId = JwtUtil.getUserId(token);
            if (userId == null) return Result.error("token解析失败");
            Integer points = userPointsService.getCurrentPoints(userId);
            Map<String, Object> data = new HashMap<>();
            data.put("points", points != null ? points : 0);
            data.put("userId", userId);
            return Result.success(data);
        } catch (Exception e) {
            log.error("获取积分失败", e);
            return Result.error("获取积分失败");
        }
    }

    @GetMapping("/points/history")
    @Operation(summary = "获取当前用户积分历史")
    public Result<Map<String, Object>> getPointsHistory(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            HttpServletRequest request) {
        try {
            String token = extractToken(request);
            if (token == null) return Result.error("未登录或token无效");
            Long userId = JwtUtil.getUserId(token);
            if (userId == null) return Result.error("token解析失败");
            return userPointsService.getPointsHistory(userId, page, size, type, startDate, endDate);
        } catch (Exception e) {
            log.error("获取积分历史失败", e);
            return Result.error("获取积分历史失败");
        }
    }

    @PostMapping("/payment-password/set")
    @Operation(summary = "设置支付密码", description = "设置用户支付密码")
    public Result<Boolean> setPaymentPassword(
            @RequestBody Map<String, String> requestData,
            HttpServletRequest request) {
        try {
            // JWT认证
            String token = extractToken(request);
            if (token == null) {
                return Result.error("未登录，请先登录");
            }
            
            Long userId = JwtUtil.getUserId(token);
            if (userId == null) {
                return Result.error("认证失败，请重新登录");
            }
            
            String password = requestData.get("password");
            if (password == null || password.trim().isEmpty()) {
                return Result.error("支付密码不能为空");
            }
            if (password.length() < 6) {
                return Result.error("支付密码长度不能少于6位");
            }
            
            // 设置支付密码
            boolean success = userBalanceService.setPaymentPassword(userId, password);
            
            if (success) {
                log.info("设置支付密码成功，用户ID: {}", userId);
                return Result.success(true);
            } else {
                log.warn("设置支付密码失败，用户ID: {}", userId);
                return Result.error("设置支付密码失败");
            }
            
        } catch (Exception e) {
            log.error("设置支付密码失败", e);
            return Result.error("设置支付密码失败：" + e.getMessage());
        }
    }

    @PostMapping("/balance/recharge")
    @Operation(summary = "账户充值", description = "为当前登录用户充值")
    public Result<Map<String, Object>> rechargeBalance(
            @RequestBody Map<String, Object> request,
            HttpServletRequest httpRequest) {
        try {
            // JWT认证
            String token = extractToken(httpRequest);
            if (token == null) {
                return Result.error("未登录，请先登录");
            }
            
            Long userId = JwtUtil.getUserId(token);
            if (userId == null) {
                return Result.error("认证失败，请重新登录");
            }
            
            // 参数提取和验证
            if (request.get("amount") == null) {
                return Result.error("充值金额不能为空");
            }
            if (request.get("paymentMethod") == null) {
                return Result.error("支付方式不能为空");
            }
            
            BigDecimal amount;
            try {
                amount = new BigDecimal(request.get("amount").toString());
                if (amount.compareTo(BigDecimal.valueOf(10)) < 0) {
                    return Result.error("充值金额不能低于10元");
                }
            } catch (Exception e) {
                return Result.error("充值金额格式错误");
            }
            
            String paymentMethod = request.get("paymentMethod").toString();
            
            // 调用充值服务
            boolean success = userBalanceService.rechargeBalance(userId, amount, paymentMethod, "学生端充值");
            
            if (success) {
                // 组装返回结果
                Map<String, Object> result = new HashMap<>();
                result.put("success", true);
                result.put("orderId", "R" + System.currentTimeMillis());
                result.put("amount", amount);
                result.put("paymentMethod", paymentMethod);
                result.put("message", "充值成功");
                result.put("newBalance", userBalanceService.getUserBalance(userId));
                
                log.info("用户充值成功，用户ID: {}, 金额: {}", userId, amount);
                return Result.success(result);
            } else {
                return Result.error("充值失败，请稍后重试");
            }
            
        } catch (Exception e) {
            log.error("用户充值失败", e);
            return Result.error("充值失败：" + e.getMessage());
        }
    }

    /**
     * 发送支付密码验证码
     */
    @PostMapping("/send-payment-code")
    public Result<Void> sendPaymentCode(@RequestBody Map<String, String> params) {
        try {
            String type = params.get("type"); // email 或 sms
            String contact = params.get("contact"); // 邮箱或手机号
            
            if (type == null || contact == null) {
                return Result.error("参数不能为空");
            }
            
            // 获取当前用户ID
            Long userId = UserAuthUtil.getCurrentUserId();
            if (userId == null) {
                return Result.error("用户未登录");
            }
            
            // 调用支付密码服务发送验证码
            return paymentPasswordService.sendPaymentVerificationCode(userId, type, contact);
            
        } catch (Exception e) {
            log.error("发送支付密码验证码失败", e);
            return Result.error("发送验证码失败：" + e.getMessage());
        }
    }

    /**
     * 设置支付密码
     */
    @PostMapping("/set-payment-password")
    public Result<Void> setPaymentPassword(@RequestBody Map<String, String> params) {
        try {
            String type = params.get("type"); // email 或 sms
            String contact = params.get("contact"); // 邮箱或手机号
            String code = params.get("code"); // 验证码
            String password = params.get("password"); // 支付密码
            
            if (type == null || contact == null || code == null || password == null) {
                return Result.error("参数不能为空");
            }
            
            // 获取当前用户ID
            Long userId = UserAuthUtil.getCurrentUserId();
            if (userId == null) {
                return Result.error("用户未登录");
            }
            
            // 调用支付密码服务设置密码
            return paymentPasswordService.setPaymentPassword(userId, type, contact, code, password);
            
        } catch (Exception e) {
            log.error("设置支付密码失败", e);
            return Result.error("设置支付密码失败：" + e.getMessage());
        }
    }

    /**
     * 修改支付密码
     */
    @PostMapping("/change-payment-password")
    public Result<Void> changePaymentPassword(@RequestBody Map<String, String> params) {
        try {
            String type = params.get("type"); // email 或 sms
            String contact = params.get("contact"); // 邮箱或手机号
            String code = params.get("code"); // 验证码
            String oldPassword = params.get("oldPassword"); // 原支付密码
            String newPassword = params.get("newPassword"); // 新支付密码
            
            if (type == null || contact == null || code == null || newPassword == null) {
                return Result.error("参数不能为空");
            }
            
            // 获取当前用户ID
            Long userId = UserAuthUtil.getCurrentUserId();
            if (userId == null) {
                return Result.error("用户未登录");
            }
            
            // 调用支付密码服务修改密码
            return paymentPasswordService.changePaymentPassword(userId, type, contact, code, oldPassword, newPassword);
            
        } catch (Exception e) {
            log.error("修改支付密码失败", e);
            return Result.error("修改支付密码失败：" + e.getMessage());
        }
    }

    /**
     * 忘记支付密码 - 重新设置
     */
    @PostMapping("/forgot-payment-password")
    public Result<Void> forgotPaymentPassword(@RequestBody Map<String, String> params) {
        try {
            String type = params.get("type"); // email 或 sms
            String contact = params.get("contact"); // 邮箱或手机号
            String code = params.get("code"); // 验证码
            String newPassword = params.get("newPassword"); // 新支付密码
            
            if (type == null || contact == null || code == null || newPassword == null) {
                return Result.error("参数不能为空");
            }
            
            // 获取当前用户ID
            Long userId = UserAuthUtil.getCurrentUserId();
            if (userId == null) {
                return Result.error("用户未登录");
            }
            
            // 调用支付密码服务重置密码
            return paymentPasswordService.resetPaymentPassword(userId, type, contact, code, newPassword);
            
        } catch (Exception e) {
            log.error("忘记支付密码重置失败", e);
            return Result.error("重置支付密码失败：" + e.getMessage());
        }
    }

    /**
     * 发送忘记支付密码验证码
     */
    @PostMapping("/send-forgot-payment-code")
    public Result<Void> sendForgotPaymentCode(@RequestBody Map<String, String> params) {
        try {
            String type = params.get("type"); // email 或 sms
            String contact = params.get("contact"); // 邮箱或手机号
            
            if (type == null || contact == null) {
                return Result.error("参数不能为空");
            }
            
            // 获取当前用户ID
            Long userId = UserAuthUtil.getCurrentUserId();
            if (userId == null) {
                return Result.error("用户未登录");
            }
            
            // 调用支付密码服务发送验证码
            return paymentPasswordService.sendPaymentVerificationCode(userId, type, contact);
            
        } catch (Exception e) {
            log.error("发送忘记支付密码验证码失败", e);
            return Result.error("发送验证码失败：" + e.getMessage());
        }
    }

    /**
     * 检查是否已设置支付密码
     */
    @GetMapping("/check-payment-password")
    public Result<Map<String, Object>> checkPaymentPassword() {
        try {
            Long userId = UserAuthUtil.getCurrentUserId();
            if (userId == null) {
                return Result.error("用户未登录");
            }
            
            // 调用支付密码服务检查状态
            return paymentPasswordService.checkPaymentPasswordStatus(userId);
            
        } catch (Exception e) {
            log.error("检查支付密码状态失败", e);
            return Result.error("检查支付密码状态失败：" + e.getMessage());
        }
    }

    /**
     * 提取JWT Token
     */
    private String extractToken(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            return authHeader.substring(7);
        }
        return null;
    }
} 