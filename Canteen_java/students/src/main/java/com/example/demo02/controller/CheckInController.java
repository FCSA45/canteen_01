package com.example.demo02.controller;

import com.example.demo02.service.UserPointsService;
import com.result.Result;
import com.utils.JwtUtil;

import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 用户签到控制器
 */
@RestController
@RequestMapping("/api/user")
@Tag(name = "用户签到管理")
@Slf4j
public class CheckInController {

    @Autowired
    private UserPointsService userPointsService;

    @PostMapping("/checkin")
    @Operation(summary = "用户签到")
    public Result<Map<String, Object>> checkIn(HttpServletRequest request) {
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
            
            // 执行签到奖励
            Integer rewardPoints = userPointsService.rewardPointsForCheckIn(userId);
            
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("points", rewardPoints);
            result.put("message", "签到成功！获得" + rewardPoints + "积分");
            
            return Result.success(result);
            
        } catch (RuntimeException e) {
            // 处理今日已签到的情况
            log.info("用户签到失败: {}", e.getMessage());
            return Result.error(e.getMessage());
        } catch (Exception e) {
            log.error("用户签到失败", e);
            return Result.error("签到失败：" + e.getMessage());
        }
    }

    @GetMapping("/checkin/status")
    @Operation(summary = "获取签到状态")
    public Result<Map<String, Object>> getCheckInStatus(HttpServletRequest request) {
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
            
            // 检查今日是否已签到
            boolean hasCheckedIn = userPointsService.hasCheckedInToday(userId);
            
            Map<String, Object> result = new HashMap<>();
            result.put("hasCheckedIn", hasCheckedIn);
            result.put("rewardPoints", 10); // 签到奖励积分
            
            return Result.success(result);
            
        } catch (Exception e) {
            log.error("获取签到状态失败", e);
            return Result.error("获取签到状态失败：" + e.getMessage());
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