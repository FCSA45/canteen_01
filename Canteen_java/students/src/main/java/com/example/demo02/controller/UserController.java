package com.example.demo02.controller;

import com.example.demo02.dto.UpdateUserInfoDto;
import com.example.demo02.service.UserInfoService;
import com.example.demo02.service.UserWalletService;
import com.example.demo02.service.UserFavoriteService;
import com.example.demo02.service.ReviewService;
import com.example.demo02.Vo.UserInfoVo;
import com.utils.JwtUtil;
import com.result.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 用户个人中心控制器
 * 统一处理用户相关的所有API操作
 */
@RestController
@RequestMapping("/api/user-info")
@Tag(name = "用户管理", description = "用户个人信息和钱包相关接口")
@CrossOrigin
@Slf4j
public class UserController {
    
    @Autowired
    private UserInfoService userInfoService;
    
    @Autowired
    private UserWalletService userWalletService;
    
    @Autowired
    private UserFavoriteService userFavoriteService;
    
    @Autowired
    private ReviewService reviewService;
    
    // ==================== 用户基本信息管理 ====================
    
    /**
     * 获取用户基本信息（包含余额和积分）
     */
    @GetMapping("/info")
    @Operation(summary = "获取用户基本信息", description = "获取当前登录用户的基本信息")
    public Result<Map<String, Object>> getUserBasicInfo(HttpServletRequest request) {
        try {
            // 从请求头获取token
            String token = request.getHeader("Authorization");
            if (token == null || !token.startsWith("Bearer ")) {
                return Result.error("未登录或token无效");
            }
            
            token = token.substring(7); // 移除 "Bearer " 前缀
            
            // 解析token获取用户ID
            Long userId = JwtUtil.getUserId(token);
            if (userId == null) {
                return Result.error("token解析失败");
            }
            
            log.info("获取用户基本信息，用户ID: {}", userId);
            
            // 获取用户信息
            UserInfoVo userInfo = userInfoService.getUserInfo(userId);
            
            // 组装返回结果
            Map<String, Object> result = new HashMap<>();
            result.put("id", userInfo.getId());
            result.put("username", userInfo.getName());
            result.put("email", userInfo.getEmail());
            result.put("avatar", userInfo.getAvatar());
            result.put("balance", userInfo.getBalance());
            result.put("points", userInfo.getPoints());
            
            return Result.success(result);
            
        } catch (Exception e) {
            log.error("获取用户基本信息失败", e);
            return Result.error("获取用户信息失败: " + e.getMessage());
        }
    }

    /**
     * 获取当前用户信息
     */
    @GetMapping("/profile")
    @Operation(summary = "获取用户详细信息", description = "获取当前登录用户的详细信息")
    public Result<UserInfoVo> getUserInfo(HttpServletRequest request) {
        try {
            // 从请求头获取token
            String token = request.getHeader("Authorization");
            if (token == null || !token.startsWith("Bearer ")) {
                return Result.error("未登录或token无效");
            }
            
            token = token.substring(7); // 移除 "Bearer " 前缀
            
            // 解析token获取用户ID
            Long userId = JwtUtil.getUserId(token);
            if (userId == null) {
                return Result.error("token解析失败");
            }
            
            log.info("获取用户详细信息，用户ID: {}", userId);
            
            // 获取用户信息
            UserInfoVo userInfo = userInfoService.getUserInfo(userId);
            return Result.success(userInfo);
            
        } catch (Exception e) {
            log.error("获取用户详细信息失败", e);
            return Result.error("获取用户信息失败: " + e.getMessage());
        }
    }

    /**
     * 更新用户信息
     */
    @PutMapping("/profile")
    @Operation(summary = "更新用户信息", description = "更新当前登录用户的个人信息")
    public Result<String> updateUserInfo(@Valid @RequestBody UpdateUserInfoDto updateDto,
                                       HttpServletRequest request) {
        try {
            // 从请求头获取token
            String token = request.getHeader("Authorization");
            if (token == null || !token.startsWith("Bearer ")) {
                return Result.error("未登录或token无效");
            }
            
            token = token.substring(7); // 移除 "Bearer " 前缀
            
            // 解析token获取用户ID
            Long userId = JwtUtil.getUserId(token);
            if (userId == null) {
                return Result.error("token解析失败");
            }
            
            log.info("更新用户信息，用户ID: {}", userId);
            
            // 更新用户信息
            userInfoService.updateUserInfo(userId, updateDto);
            return Result.success("用户信息更新成功");
            
        } catch (Exception e) {
            log.error("更新用户信息失败", e);
            return Result.error("更新用户信息失败: " + e.getMessage());
        }
    }

    /**
     * 上传头像
     */
    @PostMapping("/upload-avatar")
    @Operation(summary = "上传头像", description = "上传用户头像图片")
    public Result<String> uploadAvatar(@RequestParam("file") MultipartFile file,
                                     HttpServletRequest request) {
        try {
            // 从请求头获取token
            String token = request.getHeader("Authorization");
            if (token == null || !token.startsWith("Bearer ")) {
                return Result.error("未登录或token无效");
            }
            
            token = token.substring(7); // 移除 "Bearer " 前缀
            
            // 解析token获取用户ID
            Long userId = JwtUtil.getUserId(token);
            if (userId == null) {
                return Result.error("token解析失败");
            }
            
            log.info("上传头像，用户ID: {}", userId);
            
            // 验证文件
            if (file.isEmpty()) {
                return Result.error("上传文件为空");
            }
            
            // 检查文件类型
            String contentType = file.getContentType();
            if (contentType == null || !contentType.startsWith("image/")) {
                return Result.error("只能上传图片文件");
            }
            
            // 检查文件大小 (5MB)
            if (file.getSize() > 5 * 1024 * 1024) {
                return Result.error("文件大小不能超过5MB");
            }
            
            // 上传头像并获取URL
            String avatarUrl = userInfoService.uploadAvatar(userId, file);
            return Result.success(avatarUrl);
            
        } catch (Exception e) {
            log.error("头像上传失败", e);
            return Result.error("头像上传失败: " + e.getMessage());
        }
    }
    
    // ==================== 用户钱包管理 ====================

    /**
     * 获取当前用户余额信息（从token自动获取用户ID）
     */
    @GetMapping("/balance")
    @Operation(summary = "获取当前用户余额信息", description = "从token自动获取用户ID并返回余额信息")
    public Result<Map<String, Object>> getCurrentUserBalance(HttpServletRequest request) {
        try {
            // 从请求头获取token
            String token = request.getHeader("Authorization");
            if (token == null || !token.startsWith("Bearer ")) {
                return Result.error("未登录或token无效");
            }
            
            token = token.substring(7); // 移除 "Bearer " 前缀
            
            // 解析token获取用户ID
            Long userId = JwtUtil.getUserId(token);
            if (userId == null) {
                return Result.error("token解析失败");
            }
            
            log.info("获取当前用户余额信息，用户ID: {}", userId);
            
            // 调用钱包服务获取余额信息
            return userWalletService.getUserBalance(userId);
            
        } catch (Exception e) {
            log.error("获取当前用户余额信息失败", e);
            return Result.error("获取余额信息失败: " + e.getMessage());
        }
    }

    /**
     * 获取用户余额信息
     */
    @GetMapping("/{userId}/balance")
    public Result<Map<String, Object>> getUserBalance(@PathVariable Long userId) {
        return userWalletService.getUserBalance(userId);
    }
    
    /**
     * 获取用户余额日志（消费记录）
     */
    @GetMapping("/{userId}/balance-logs")
    public Result<Map<String, Object>> getUserBalanceLogs(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        return userWalletService.getUserBalanceLogs(userId, page, size, type, startDate, endDate);
    }
    
    /**
     * 获取用户消费统计
     */
    @GetMapping("/{userId}/consumption-stats")
    public Result<Map<String, Object>> getUserConsumptionStats(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "month") String period) {
        return userWalletService.getUserConsumptionStats(userId, period);
    }
    
    /**
     * 用户充值
     */
    @PostMapping("/{userId}/recharge")
    public Result<Map<String, Object>> rechargeBalance(
            @PathVariable Long userId,
            @RequestParam BigDecimal amount,
            @RequestParam String paymentMethod) {
        return userWalletService.rechargeBalance(userId, amount, paymentMethod);
    }
    
    /**
     * 检查余额是否充足
     */
    @GetMapping("/{userId}/balance-check")
    public Result<Boolean> checkBalanceSufficient(
            @PathVariable Long userId,
            @RequestParam BigDecimal amount) {
        return userWalletService.checkBalanceSufficient(userId, amount);
    }
    
    // ==================== 用户收藏管理 ====================
    
    /**
     * 获取用户收藏的菜品列表（专用接口）
     */
    @GetMapping("/favorite-dishes")
    @Operation(summary = "获取用户收藏的菜品列表", description = "获取当前登录用户收藏的所有菜品")
    public Result<Map<String, Object>> getFavoriteDishes(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            HttpServletRequest request) {
        try {
            // 从请求头获取token
            String token = request.getHeader("Authorization");
            if (token == null || !token.startsWith("Bearer ")) {
                return Result.error("未登录或token无效");
            }
            
            token = token.substring(7); // 移除 "Bearer " 前缀
            
            // 解析token获取用户ID
            Long userId = JwtUtil.getUserId(token);
            if (userId == null) {
                return Result.error("token解析失败");
            }
            
            log.info("获取用户收藏菜品列表，用户ID: {}, page: {}, size: {}", userId, page, size);
            
            // 调用收藏服务，专门获取菜品类型的收藏
            return userFavoriteService.getUserFavorites(userId, page, size, "dish");
            
        } catch (Exception e) {
            log.error("获取用户收藏菜品列表失败", e);
            return Result.error("获取收藏菜品列表失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取用户收藏列表
     */
    @GetMapping("/{userId}/favorites")
    public Result<Map<String, Object>> getUserFavorites(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String type) {
        return userFavoriteService.getUserFavorites(userId, page, size, type);
    }
    
    /**
     * 添加收藏
     */
    @PostMapping("/{userId}/favorites")
    public Result<String> addFavorite(
            @PathVariable Long userId,
            @RequestParam String targetType,
            @RequestParam Long targetId) {
        return userFavoriteService.addFavorite(userId, targetType, targetId);
    }
    
    /**
     * 取消收藏
     */
    @DeleteMapping("/{userId}/favorites")
    public Result<String> removeFavorite(
            @PathVariable Long userId,
            @RequestParam String targetType,
            @RequestParam Long targetId) {
        return userFavoriteService.removeFavorite(userId, targetType, targetId);
    }
    
    /**
     * 检查是否已收藏
     */
    @GetMapping("/{userId}/favorites/check")
    public Result<Boolean> isFavorited(
            @PathVariable Long userId,
            @RequestParam String targetType,
            @RequestParam Long targetId) {
        return userFavoriteService.isFavorited(userId, targetType, targetId);
    }
    
    /**
     * 获取用户收藏统计
     */
    @GetMapping("/{userId}/favorite-stats")
    public Result<Map<String, Object>> getUserFavoriteStats(@PathVariable Long userId) {
        return userFavoriteService.getUserFavoriteStats(userId);
    }
    
    // ==================== 用户评价管理 ====================
    
    /**
     * 获取用户历史评价
     */
    @GetMapping("/{userId}/reviews")
    public Result<Map<String, Object>> getUserReviews(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        try {
            // 如果有日期筛选参数，使用带时间筛选的方法
            if (startDate != null && endDate != null) {
                Map<String, Object> result = reviewService.getUserReviewsWithTimeFilter(userId, page, size, type, startDate, endDate);
                return Result.success(result);
            } else {
                // 否则使用普通的分页方法
                Map<String, Object> result = reviewService.getUserReviewsPage(userId, page, size, type);
                return Result.success(result);
            }
        } catch (Exception e) {
            log.error("获取用户历史评价失败，用户ID: {}", userId, e);
            return Result.error("获取用户历史评价失败: " + e.getMessage());
        }
    }

    // ==================== 用户积分管理 ====================
    
    /**
     * 获取当前用户积分历史
     */
    @GetMapping("/points/history")
    @Operation(summary = "获取当前用户积分历史", description = "从token自动获取用户ID并返回积分变动历史")
    public Result<Map<String, Object>> getCurrentUserPointsHistory(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            HttpServletRequest request) {
        try {
            // 从请求头获取token
            String token = request.getHeader("Authorization");
            if (token == null || !token.startsWith("Bearer ")) {
                return Result.error("未登录或token无效");
            }
            
            token = token.substring(7); // 移除 "Bearer " 前缀
            
            // 解析token获取用户ID
            Long userId = JwtUtil.getUserId(token);
            if (userId == null) {
                return Result.error("token解析失败");
            }
            
            log.info("获取用户积分历史，用户ID: {}, page: {}, size: {}, type: {}", userId, page, size, type);
            
            // 获取积分历史记录
            return getUserPointsHistory(userId, page, size, type, startDate, endDate);
            
        } catch (Exception e) {
            log.error("获取当前用户积分历史失败", e);
            return Result.error("获取积分历史失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取用户积分历史（内部方法）
     */
    private Result<Map<String, Object>> getUserPointsHistory(
            Long userId,
            Integer page,
            Integer size,
            String type,
            String startDate,
            String endDate) {
        try {
            // 这里使用现有的UserPointsService，但需要扩展支持分页和筛选
            // 暂时返回模拟数据，后续需要实现完整的分页查询
            Map<String, Object> result = new HashMap<>();
            
            // 模拟分页数据
            List<Map<String, Object>> records = new ArrayList<>();
            
            // 获取积分记录（这里需要调用service层方法）
            // List<UserPointsLog> logs = userPointsService.getUserPointsLogs(userId, size);
            
            // 模拟数据
            for (int i = 0; i < Math.min(size, 5); i++) {
                Map<String, Object> record = new HashMap<>();
                record.put("id", i + 1);
                record.put("type", i % 2 == 0 ? "earn" : "consume");
                record.put("points", i % 2 == 0 ? 10 + i * 5 : -(5 + i * 2));
                record.put("reason", i % 2 == 0 ? "订单完成奖励" : "积分兑换");
                record.put("relatedType", i % 2 == 0 ? "order" : "exchange");
                record.put("balanceBefore", 100 + i * 10);
                record.put("balanceAfter", i % 2 == 0 ? 110 + i * 15 : 95 + i * 8);
                record.put("createdAt", "2025-01-" + String.format("%02d", 15 + i) + " 12:00:00");
                records.add(record);
            }
            
            result.put("records", records);
            result.put("total", 50L); // 模拟总数
            result.put("page", page);
            result.put("size", size);
            result.put("pages", (50 + size - 1) / size);
            
            return Result.success(result);
            
        } catch (Exception e) {
            log.error("获取用户积分历史失败，用户ID: {}", userId, e);
            return Result.error("获取积分历史失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取当前用户积分统计
     */
    @GetMapping("/points/stats")
    @Operation(summary = "获取当前用户积分统计", description = "获取当前用户的积分统计信息")
    public Result<Map<String, Object>> getCurrentUserPointsStats(HttpServletRequest request) {
        try {
            // 从请求头获取token
            String token = request.getHeader("Authorization");
            if (token == null || !token.startsWith("Bearer ")) {
                return Result.error("未登录或token无效");
            }
            
            token = token.substring(7); // 移除 "Bearer " 前缀
            
            // 解析token获取用户ID
            Long userId = JwtUtil.getUserId(token);
            if (userId == null) {
                return Result.error("token解析失败");
            }
            
            log.info("获取用户积分统计，用户ID: {}", userId);
            
            // 获取用户积分统计信息
            Map<String, Object> stats = new HashMap<>();
            
            // 获取当前积分（需要调用实际service）
            // Integer currentPoints = userPointsService.getUserPoints(userId);
            Integer currentPoints = 433; // 模拟数据
            
            stats.put("currentPoints", currentPoints);
            stats.put("totalEarned", 1000); // 累计获得
            stats.put("totalSpent", 567);   // 累计消费
            stats.put("todayEarned", 25);   // 今日获得
            stats.put("monthlyEarned", 180); // 本月获得
            stats.put("level", calculateUserLevel(currentPoints)); // 用户等级
            stats.put("nextLevelPoints", getNextLevelPoints(currentPoints)); // 下一等级所需积分
            
            return Result.success(stats);
            
        } catch (Exception e) {
            log.error("获取用户积分统计失败", e);
            return Result.error("获取积分统计失败: " + e.getMessage());
        }
    }
    
    /**
     * 计算用户等级
     */
    private String calculateUserLevel(Integer points) {
        if (points < 100) return "青铜";
        else if (points < 300) return "白银";
        else if (points < 600) return "黄金";
        else if (points < 1000) return "铂金";
        else return "钻石";
    }
    
    /**
     * 获取下一等级所需积分
     */
    private Integer getNextLevelPoints(Integer currentPoints) {
        if (currentPoints < 100) return 100 - currentPoints;
        else if (currentPoints < 300) return 300 - currentPoints;
        else if (currentPoints < 600) return 600 - currentPoints;
        else if (currentPoints < 1000) return 1000 - currentPoints;
        else return 0; // 已达到最高等级
    }
} 