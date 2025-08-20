package com.example.demo02.controller;

import com.example.demo02.entity.UserBalanceLog;
import com.example.demo02.service.UserBalanceService;
import com.result.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 用户余额控制器
 */
@RestController
@RequestMapping("/api/balance")
@Tag(name = "用户余额管理", description = "用户余额相关接口")
@Slf4j
public class UserBalanceController {

    @Autowired
    private UserBalanceService userBalanceService;

    @GetMapping("/{userId}")
    @Operation(summary = "获取用户当前余额", description = "获取指定用户的当前余额")
    public Result<BigDecimal> getUserBalance(
            @Parameter(description = "用户ID", required = true) @PathVariable Long userId) {
        try {
            BigDecimal balance = userBalanceService.getUserBalance(userId);
            return Result.success(balance);
        } catch (Exception e) {
            log.error("获取用户余额失败，用户ID: {}", userId, e);
            return Result.error("获取用户余额失败");
        }
    }

    @GetMapping("/logs/{userId}")
    @Operation(summary = "获取用户余额记录", description = "获取用户的余额变动记录")
    public Result<List<UserBalanceLog>> getUserBalanceLogs(
            @Parameter(description = "用户ID", required = true) @PathVariable Long userId,
            @Parameter(description = "限制条数") @RequestParam(defaultValue = "20") Integer limit) {
        try {
            List<UserBalanceLog> logs = userBalanceService.getUserBalanceLogs(userId, limit);
            return Result.success(logs);
        } catch (Exception e) {
            log.error("获取用户余额记录失败，用户ID: {}", userId, e);
            return Result.error("获取用户余额记录失败");
        }
    }

    @PostMapping("/recharge")
    @Operation(summary = "充值余额", description = "为用户账户充值")
    public Result<Boolean> rechargeBalance(
            @Parameter(description = "用户ID", required = true) @RequestParam Long userId,
            @Parameter(description = "充值金额", required = true) @RequestParam BigDecimal amount,
            @Parameter(description = "支付方式", required = true) @RequestParam String paymentMethod,
            @Parameter(description = "备注") @RequestParam(required = false) String remark) {
        try {
            boolean success = userBalanceService.rechargeBalance(userId, amount, paymentMethod, remark);
            return Result.success(success);
        } catch (Exception e) {
            log.error("充值余额失败，用户ID: {}, 金额: {}", userId, amount, e);
            return Result.error("充值余额失败");
        }
    }

    @PostMapping("/verify-password")
    @Operation(summary = "验证支付密码", description = "验证用户的支付密码")
    public Result<Boolean> verifyPaymentPassword(
            @Parameter(description = "用户ID", required = true) @RequestParam Long userId,
            @Parameter(description = "支付密码", required = true) @RequestParam String paymentPassword) {
        try {
            boolean verified = userBalanceService.verifyPaymentPassword(userId, paymentPassword);
            return Result.success(verified);
        } catch (Exception e) {
            log.error("验证支付密码失败，用户ID: {}", userId, e);
            return Result.error("验证支付密码失败");
        }
    }

    @PostMapping("/set-password")
    @Operation(summary = "设置支付密码", description = "设置用户的支付密码")
    public Result<Boolean> setPaymentPassword(
            @Parameter(description = "用户ID", required = true) @RequestParam Long userId,
            @Parameter(description = "支付密码", required = true) @RequestParam String paymentPassword) {
        try {
            boolean success = userBalanceService.setPaymentPassword(userId, paymentPassword);
            return Result.success(success);
        } catch (Exception e) {
            log.error("设置支付密码失败，用户ID: {}", userId, e);
            return Result.error("设置支付密码失败");
        }
    }

    @GetMapping("/check/{userId}")
    @Operation(summary = "检查余额是否足够", description = "检查用户余额是否满足需求")
    public Result<Boolean> hasEnoughBalance(
            @Parameter(description = "用户ID", required = true) @PathVariable Long userId,
            @Parameter(description = "需要的金额", required = true) @RequestParam BigDecimal amount) {
        try {
            boolean hasEnough = userBalanceService.hasEnoughBalance(userId, amount);
            return Result.success(hasEnough);
        } catch (Exception e) {
            log.error("检查用户余额失败，用户ID: {}", userId, e);
            return Result.error("检查用户余额失败");
        }
    }

    @GetMapping("/summary/{userId}")
    @Operation(summary = "获取用户余额汇总信息", description = "获取用户余额的汇总统计信息")
    public Result<Map<String, Object>> getUserBalanceSummary(
            @Parameter(description = "用户ID", required = true) @PathVariable Long userId) {
        try {
            Map<String, Object> summary = new HashMap<>();
            
            // 当前余额
            BigDecimal currentBalance = userBalanceService.getUserBalance(userId);
            summary.put("currentBalance", currentBalance);
            
            // 总消费金额
            BigDecimal totalConsumption = userBalanceService.getUserConsumptionTotal(userId);
            summary.put("totalConsumption", totalConsumption);
            
            // 总充值金额
            BigDecimal totalRecharge = userBalanceService.getUserRechargeTotal(userId);
            summary.put("totalRecharge", totalRecharge);
            
            // 最近余额记录
            List<UserBalanceLog> recentLogs = userBalanceService.getUserBalanceLogs(userId, 10);
            summary.put("recentLogs", recentLogs);
            
            return Result.success(summary);
        } catch (Exception e) {
            log.error("获取用户余额汇总失败，用户ID: {}", userId, e);
            return Result.error("获取用户余额汇总失败");
        }
    }

    @PostMapping("/freeze")
    @Operation(summary = "冻结余额", description = "冻结用户账户余额")
    public Result<Boolean> freezeBalance(
            @Parameter(description = "用户ID", required = true) @RequestParam Long userId,
            @Parameter(description = "冻结金额", required = true) @RequestParam BigDecimal amount,
            @Parameter(description = "冻结原因", required = true) @RequestParam String reason) {
        try {
            boolean success = userBalanceService.freezeBalance(userId, amount, reason);
            return Result.success(success);
        } catch (Exception e) {
            log.error("冻结余额失败，用户ID: {}, 金额: {}", userId, amount, e);
            return Result.error("冻结余额失败");
        }
    }

    @PostMapping("/unfreeze")
    @Operation(summary = "解冻余额", description = "解冻用户账户余额")
    public Result<Boolean> unfreezeBalance(
            @Parameter(description = "用户ID", required = true) @RequestParam Long userId,
            @Parameter(description = "解冻金额", required = true) @RequestParam BigDecimal amount,
            @Parameter(description = "解冻原因", required = true) @RequestParam String reason) {
        try {
            boolean success = userBalanceService.unfreezeBalance(userId, amount, reason);
            return Result.success(success);
        } catch (Exception e) {
            log.error("解冻余额失败，用户ID: {}, 金额: {}", userId, amount, e);
            return Result.error("解冻余额失败");
        }
    }
} 