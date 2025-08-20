package com.example.demo02.controller;

import com.example.demo02.service.PointsExchangeService;
import com.result.Result;
import com.utils.JwtUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * GUET特色积分兑换控制器
 */
@RestController
@RequestMapping("/api/points/exchange")
@Tag(name = "GUET特色积分兑换管理", description = "GUET食堂特色物品积分兑换相关接口")
@CrossOrigin
@Slf4j
public class PointsExchangeController {

    @Autowired
    private PointsExchangeService pointsExchangeService;

    @GetMapping("/items")
    @Operation(summary = "获取GUET特色兑换物品列表", description = "获取可用积分兑换的GUET特色物品列表")
    public Result<Map<String, Object>> getExchangeItems(
            @Parameter(description = "分类筛选", example = "memorial") @RequestParam(defaultValue = "all") String category,
            @Parameter(description = "排序方式", example = "points_asc") @RequestParam(defaultValue = "sort") String orderBy,
            @Parameter(description = "页码", example = "1") @RequestParam(defaultValue = "1") Integer page,
            @Parameter(description = "每页大小", example = "10") @RequestParam(defaultValue = "10") Integer size) {
        try {
            log.info("获取GUET特色兑换物品列表，category: {}, orderBy: {}, page: {}, size: {}", 
                    category, orderBy, page, size);
            
            return pointsExchangeService.getExchangeItems(category, orderBy, page, size);
            
        } catch (Exception e) {
            log.error("获取兑换物品列表失败", e);
            return Result.error("获取兑换物品列表失败");
        }
    }

    @GetMapping("/categories")
    @Operation(summary = "获取GUET特色物品分类", description = "获取GUET特色兑换物品的分类列表")
    public Result<List<Map<String, Object>>> getExchangeCategories() {
        try {
            return pointsExchangeService.getExchangeCategories();
            
        } catch (Exception e) {
            log.error("获取兑换物品分类失败", e);
            return Result.error("获取兑换物品分类失败");
        }
    }

    @GetMapping("/item/{itemId}")
    @Operation(summary = "获取物品详情", description = "根据ID获取GUET特色物品的详细信息")
    public Result<Map<String, Object>> getExchangeItemDetail(
            @Parameter(description = "物品ID", required = true) @PathVariable Long itemId) {
        try {
            Map<String, Object> item = pointsExchangeService.getExchangeItemById(itemId);
            if (item == null) {
                return Result.error("物品不存在");
            }
            return Result.success(item);
            
        } catch (Exception e) {
            log.error("获取物品详情失败，物品ID: {}", itemId, e);
            return Result.error("获取物品详情失败");
        }
    }

    @PostMapping("/redeem")
    @Operation(summary = "兑换GUET特色物品", description = "使用积分兑换指定的GUET特色物品，生成兑换码")
    public Result<Map<String, Object>> redeemItem(
            @Parameter(description = "物品ID", required = true) @RequestParam Long itemId,
            @Parameter(description = "兑换数量", required = true) @RequestParam(defaultValue = "1") Integer quantity,
            HttpServletRequest request) {
        try {
            // 获取用户ID
            String token = request.getHeader("Authorization");
            if (token == null || !token.startsWith("Bearer ")) {
                return Result.error("未登录或token无效");
            }
            
            token = token.substring(7);
            Long userId = JwtUtil.getUserId(token);
            if (userId == null) {
                return Result.error("token解析失败");
            }
            
            log.info("用户兑换GUET特色物品，用户ID: {}, 物品ID: {}, 数量: {}", userId, itemId, quantity);
            
            return pointsExchangeService.redeemItem(userId, itemId, quantity);
            
        } catch (Exception e) {
            log.error("兑换物品失败", e);
            return Result.error("兑换失败: " + e.getMessage());
        }
    }

    @GetMapping("/records")
    @Operation(summary = "获取兑换记录", description = "获取用户的积分兑换历史记录")
    public Result<Map<String, Object>> getExchangeRecords(
            @Parameter(description = "状态筛选", example = "pending") @RequestParam(required = false) String status,
            @Parameter(description = "页码", example = "1") @RequestParam(defaultValue = "1") Integer page,
            @Parameter(description = "每页大小", example = "10") @RequestParam(defaultValue = "10") Integer size,
            HttpServletRequest request) {
        try {
            // 获取用户ID
            String token = request.getHeader("Authorization");
            if (token == null || !token.startsWith("Bearer ")) {
                return Result.error("未登录或token无效");
            }
            
            token = token.substring(7);
            Long userId = JwtUtil.getUserId(token);
            if (userId == null) {
                return Result.error("token解析失败");
            }
            
            log.info("获取用户兑换记录，用户ID: {}, status: {}, page: {}, size: {}", userId, status, page, size);
            
            return pointsExchangeService.getExchangeRecords(userId, status, page, size);
            
        } catch (Exception e) {
            log.error("获取兑换记录失败", e);
            return Result.error("获取兑换记录失败");
        }
    }

    @GetMapping("/code/{exchangeCode}")
    @Operation(summary = "获取兑换码详情", description = "根据兑换码获取兑换详情和状态")
    public Result<Map<String, Object>> getExchangeCodeDetail(
            @Parameter(description = "兑换码", required = true) @PathVariable String exchangeCode,
            HttpServletRequest request) {
        try {
            // 获取用户ID
            String token = request.getHeader("Authorization");
            if (token == null || !token.startsWith("Bearer ")) {
                return Result.error("未登录或token无效");
            }
            
            token = token.substring(7);
            Long userId = JwtUtil.getUserId(token);
            if (userId == null) {
                return Result.error("token解析失败");
            }
            
            log.info("查询兑换码详情，用户ID: {}, 兑换码: {}", userId, exchangeCode);
            
            return pointsExchangeService.getExchangeCodeDetail(userId, exchangeCode);
            
        } catch (Exception e) {
            log.error("获取兑换码详情失败，兑换码: {}", exchangeCode, e);
            return Result.error("获取兑换码详情失败");
        }
    }

    @PostMapping("/cancel/{recordId}")
    @Operation(summary = "取消兑换", description = "取消未领取的兑换记录，退还积分")
    public Result<String> cancelExchange(
            @Parameter(description = "兑换记录ID", required = true) @PathVariable Long recordId,
            HttpServletRequest request) {
        try {
            // 获取用户ID
            String token = request.getHeader("Authorization");
            if (token == null || !token.startsWith("Bearer ")) {
                return Result.error("未登录或token无效");
            }
            
            token = token.substring(7);
            Long userId = JwtUtil.getUserId(token);
            if (userId == null) {
                return Result.error("token解析失败");
            }
            
            log.info("取消兑换，用户ID: {}, 记录ID: {}", userId, recordId);
            
            return pointsExchangeService.cancelExchange(userId, recordId);
            
        } catch (Exception e) {
            log.error("取消兑换失败，记录ID: {}", recordId, e);
            return Result.error("取消兑换失败");
        }
    }

    @GetMapping("/stats")
    @Operation(summary = "获取兑换统计", description = "获取用户的兑换统计信息")
    public Result<Map<String, Object>> getExchangeStats(HttpServletRequest request) {
        try {
            // 获取用户ID
            String token = request.getHeader("Authorization");
            if (token == null || !token.startsWith("Bearer ")) {
                return Result.error("未登录或token无效");
            }
            
            token = token.substring(7);
            Long userId = JwtUtil.getUserId(token);
            if (userId == null) {
                return Result.error("token解析失败");
            }
            
            log.info("获取用户兑换统计，用户ID: {}", userId);
            
            return pointsExchangeService.getExchangeStats(userId);
            
        } catch (Exception e) {
            log.error("获取兑换统计失败", e);
            return Result.error("获取兑换统计失败");
        }
    }

    /**
     * 获取可用兑换地点列表
     */
    @GetMapping("/locations")
    @Operation(summary = "获取可用兑换地点", description = "获取所有可用的兑换地点列表")
    public Result<List<Map<String, Object>>> getAvailableExchangeLocations() {
        try {
            log.info("获取可用兑换地点列表");
            return pointsExchangeService.getAvailableExchangeLocations();
        } catch (Exception e) {
            log.error("获取兑换地点列表失败", e);
            return Result.error("获取兑换地点列表失败");
        }
    }

    /**
     * 根据物品ID获取可用兑换地点
     */
    @GetMapping("/item/{itemId}/locations")
    @Operation(summary = "获取物品可用兑换地点", description = "根据物品ID获取该物品的可用兑换地点列表")
    public Result<List<Map<String, Object>>> getLocationsByItemId(
            @Parameter(description = "物品ID", required = true) @PathVariable Long itemId) {
        try {
            log.info("获取物品可用兑换地点，物品ID: {}", itemId);
            return pointsExchangeService.getLocationsByItemId(itemId);
        } catch (Exception e) {
            log.error("获取物品兑换地点失败，物品ID: {}", itemId, e);
            return Result.error("获取物品兑换地点失败");
        }
    }

    /**
     * 兑换GUET特色物品（带地点选择）
     */
    @PostMapping("/redeem-with-location")
    @Operation(summary = "兑换物品（选择地点）", description = "使用积分兑换指定的GUET特色物品，并选择兑换地点")
    public Result<Map<String, Object>> redeemItemWithLocation(
            @Parameter(description = "物品ID", required = true) @RequestParam Long itemId,
            @Parameter(description = "兑换数量", required = true) @RequestParam(defaultValue = "1") Integer quantity,
            @Parameter(description = "兑换地点ID", required = true) @RequestParam Long locationId,
            HttpServletRequest request) {
        try {
            // 获取用户ID
            String token = request.getHeader("Authorization");
            if (token == null || !token.startsWith("Bearer ")) {
                return Result.error("未登录或token无效");
            }
            
            token = token.substring(7);
            Long userId = JwtUtil.getUserId(token);
            if (userId == null) {
                return Result.error("token解析失败");
            }
            
            log.info("用户兑换GUET特色物品（选择地点），用户ID: {}, 物品ID: {}, 数量: {}, 地点ID: {}", 
                    userId, itemId, quantity, locationId);
            
            return pointsExchangeService.redeemItemWithLocation(userId, itemId, quantity, locationId);
            
        } catch (Exception e) {
            log.error("兑换物品失败", e);
            return Result.error("兑换失败: " + e.getMessage());
        }
    }
} 