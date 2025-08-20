package com.example.demo02.controller;

import com.example.demo02.service.UserBalanceService;
import com.result.Result;
import com.utils.JwtUtil;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

/**
 * 余额充值控制器
 */
@RestController
@RequestMapping("/api/recharge")
@Tag(name = "余额充值管理")
@Slf4j
public class RechargeController {

    @Autowired
    private UserBalanceService userBalanceService;

    @PostMapping("/recharge")
    @Operation(summary = "余额充值")
    public Result<Map<String, Object>> recharge(
            @RequestBody Map<String, Object> requestData,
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
            
            // 获取充值参数
            BigDecimal amount = new BigDecimal(requestData.get("amount").toString());
            String paymentMethod = requestData.get("paymentMethod").toString();
            String remark = requestData.containsKey("remark") ? requestData.get("remark").toString() : null;
            
            // 验证充值金额
            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                return Result.error("充值金额必须大于0");
            }
            
            if (amount.compareTo(new BigDecimal("5000")) > 0) {
                return Result.error("单次充值金额不能超过5000元");
            }
            
            // 执行充值
            boolean success = userBalanceService.rechargeBalance(userId, amount, paymentMethod, remark);
            
            if (success) {
                // 获取充值后的余额
                BigDecimal newBalance = userBalanceService.getUserBalance(userId);
                
                Map<String, Object> result = new HashMap<>();
                result.put("success", true);
                result.put("amount", amount);
                result.put("newBalance", newBalance);
                result.put("message", "充值成功");
                
                return Result.success(result);
            } else {
                return Result.error("充值失败，请重试");
            }
            
        } catch (NumberFormatException e) {
            log.error("充值金额格式错误", e);
            return Result.error("充值金额格式错误");
        } catch (Exception e) {
            log.error("余额充值失败", e);
            return Result.error("充值失败：" + e.getMessage());
        }
    }

    @GetMapping("/history")
    @Operation(summary = "获取余额变动历史")
    public Result<Object> getBalanceHistory(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer page,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "20") Integer limit,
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