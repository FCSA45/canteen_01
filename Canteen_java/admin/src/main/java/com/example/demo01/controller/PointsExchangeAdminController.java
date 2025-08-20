package com.example.demo01.controller;

import com.example.demo01.service.PointsExchangeAdminService;
import com.example.demo01.util.JwtUtil;
import com.example.demo01.utils.ApiResult;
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
 * Admin端积分兑换管理控制器
 */
@RestController
@RequestMapping("/api/admin/points/exchange")
@Tag(name = "Admin积分兑换管理", description = "Admin端GUET特色物品兑换管理相关接口")
@CrossOrigin
@Slf4j
public class PointsExchangeAdminController {

    @Autowired
    private PointsExchangeAdminService pointsExchangeAdminService;

    @Autowired
    private JwtUtil jwtUtil;

    @PostMapping("/verify")
    @Operation(summary = "验证兑换码", description = "验证兑换码并确认物品领取")
    public ApiResult<Map<String, Object>> verifyExchangeCode(
            @Parameter(description = "兑换码", required = true) @RequestParam String exchangeCode,
            @Parameter(description = "领取地点", example = "食堂服务台") @RequestParam(defaultValue = "食堂服务台") String claimLocation,
            HttpServletRequest request) {
        try {
            // 获取工作人员ID
            Long staffId = getStaffIdFromToken(request);
            if (staffId == null) {
                return ApiResult.authError("未登录或token无效");
            }
            
            log.info("Admin验证兑换码，工作人员ID: {}, 兑换码: {}, 地点: {}", staffId, exchangeCode, claimLocation);
            
            return pointsExchangeAdminService.verifyExchangeCode(exchangeCode, staffId, claimLocation);
            
        } catch (Exception e) {
            log.error("验证兑换码失败", e);
            return ApiResult.error("验证兑换码失败: " + e.getMessage());
        }
    }

    @GetMapping("/code/info/{exchangeCode}")
    @Operation(summary = "查询兑换码信息", description = "查询兑换码的详细信息（验证前查看）")
    public ApiResult<Map<String, Object>> getExchangeCodeInfo(
            @Parameter(description = "兑换码", required = true) @PathVariable String exchangeCode,
            HttpServletRequest request) {
        try {
            // 验证工作人员身份
            Long staffId = getStaffIdFromToken(request);
            if (staffId == null) {
                return ApiResult.authError("未登录或token无效");
            }
            
            log.info("Admin查询兑换码信息，工作人员ID: {}, 兑换码: {}", staffId, exchangeCode);
            
            return pointsExchangeAdminService.getExchangeCodeInfo(exchangeCode);
            
        } catch (Exception e) {
            log.error("查询兑换码信息失败，兑换码: {}", exchangeCode, e);
            return ApiResult.error("查询兑换码信息失败");
        }
    }

    @GetMapping("/records")
    @Operation(summary = "获取兑换记录列表", description = "获取所有兑换记录，支持筛选和分页")
    public ApiResult<Map<String, Object>> getExchangeRecords(
            @Parameter(description = "状态筛选", example = "pending") @RequestParam(required = false) String status,
            @Parameter(description = "物品分类", example = "memorial") @RequestParam(required = false) String category,
            @Parameter(description = "用户名搜索") @RequestParam(required = false) String username,
            @Parameter(description = "开始日期", example = "2024-01-01") @RequestParam(required = false) String startDate,
            @Parameter(description = "结束日期", example = "2024-12-31") @RequestParam(required = false) String endDate,
            @Parameter(description = "页码", example = "1") @RequestParam(defaultValue = "1") Integer page,
            @Parameter(description = "每页大小", example = "20") @RequestParam(defaultValue = "20") Integer size,
            HttpServletRequest request) {
        try {
            // 验证工作人员身份
            Long staffId = getStaffIdFromToken(request);
            if (staffId == null) {
                return ApiResult.authError("未登录或token无效");
            }
            
            log.info("Admin获取兑换记录列表，工作人员ID: {}, status: {}, category: {}, page: {}, size: {}", 
                    staffId, status, category, page, size);
            
            return pointsExchangeAdminService.getExchangeRecords(status, category, username, startDate, endDate, page, size);
            
        } catch (Exception e) {
            log.error("获取兑换记录列表失败", e);
            return ApiResult.error("获取兑换记录列表失败");
        }
    }

    @GetMapping("/items")
    @Operation(summary = "获取兑换物品管理列表", description = "获取所有兑换物品，包含管理信息")
    public ApiResult<Map<String, Object>> getExchangeItemsForAdmin(
            @Parameter(description = "分类筛选", example = "memorial") @RequestParam(defaultValue = "all") String category,
            @Parameter(description = "状态筛选", example = "active") @RequestParam(required = false) String status,
            @Parameter(description = "排序方式", example = "sales_desc") @RequestParam(defaultValue = "sort") String orderBy,
            @Parameter(description = "页码", example = "1") @RequestParam(defaultValue = "1") Integer page,
            @Parameter(description = "每页大小", example = "20") @RequestParam(defaultValue = "20") Integer size,
            HttpServletRequest request) {
        try {
            // 验证工作人员身份
            Long staffId = getStaffIdFromToken(request);
            if (staffId == null) {
                return ApiResult.authError("未登录或token无效");
            }
            
            log.info("Admin获取兑换物品列表，工作人员ID: {}, category: {}, status: {}, orderBy: {}", 
                    staffId, category, status, orderBy);
            
            return pointsExchangeAdminService.getExchangeItemsForAdmin(category, status, orderBy, page, size);
            
        } catch (Exception e) {
            log.error("获取兑换物品管理列表失败", e);
            return ApiResult.error("获取兑换物品管理列表失败");
        }
    }

    @PostMapping("/items")
    @Operation(summary = "添加兑换物品", description = "添加新的GUET特色兑换物品")
    public ApiResult<String> addExchangeItem(
            @RequestBody Map<String, Object> itemData,
            HttpServletRequest request) {
        try {
            // 验证工作人员身份
            Long staffId = getStaffIdFromToken(request);
            if (staffId == null) {
                return ApiResult.authError("未登录或token无效");
            }
            
            log.info("Admin添加兑换物品，工作人员ID: {}", staffId);
            
            return pointsExchangeAdminService.addExchangeItem(itemData, staffId);
            
        } catch (Exception e) {
            log.error("添加兑换物品失败", e);
            return ApiResult.error("添加兑换物品失败");
        }
    }

    @PutMapping("/items/{itemId}")
    @Operation(summary = "更新兑换物品", description = "更新指定的兑换物品信息")
    public ApiResult<String> updateExchangeItem(
            @Parameter(description = "物品ID", required = true) @PathVariable Long itemId,
            @RequestBody Map<String, Object> itemData,
            HttpServletRequest request) {
        try {
            // 验证工作人员身份
            Long staffId = getStaffIdFromToken(request);
            if (staffId == null) {
                return ApiResult.authError("未登录或token无效");
            }
            
            log.info("Admin更新兑换物品，工作人员ID: {}, 物品ID: {}", staffId, itemId);
            
            return pointsExchangeAdminService.updateExchangeItem(itemId, itemData, staffId);
            
        } catch (Exception e) {
            log.error("更新兑换物品失败，物品ID: {}", itemId, e);
            return ApiResult.error("更新兑换物品失败");
        }
    }

    @PutMapping("/items/{itemId}/status")
    @Operation(summary = "更新物品状态", description = "更新兑换物品的状态（上架/下架）")
    public ApiResult<String> updateItemStatus(
            @Parameter(description = "物品ID", required = true) @PathVariable Long itemId,
            @Parameter(description = "状态", required = true) @RequestParam String status,
            HttpServletRequest request) {
        try {
            // 验证工作人员身份
            Long staffId = getStaffIdFromToken(request);
            if (staffId == null) {
                return ApiResult.authError("未登录或token无效");
            }
            
            log.info("Admin更新物品状态，工作人员ID: {}, 物品ID: {}, 状态: {}", staffId, itemId, status);
            
            return pointsExchangeAdminService.updateItemStatus(itemId, status, staffId);
            
        } catch (Exception e) {
            log.error("更新物品状态失败，物品ID: {}", itemId, e);
            return ApiResult.error("更新物品状态失败");
        }
    }

    @PutMapping("/items/{itemId}/stock")
    @Operation(summary = "更新物品库存", description = "更新兑换物品的库存数量")
    public ApiResult<String> updateItemStock(
            @Parameter(description = "物品ID", required = true) @PathVariable Long itemId,
            @Parameter(description = "库存数量", required = true) @RequestParam Integer stock,
            @Parameter(description = "操作类型", example = "set") @RequestParam(defaultValue = "set") String operation,
            HttpServletRequest request) {
        try {
            // 验证工作人员身份
            Long staffId = getStaffIdFromToken(request);
            if (staffId == null) {
                return ApiResult.authError("未登录或token无效");
            }
            
            log.info("Admin更新物品库存，工作人员ID: {}, 物品ID: {}, 库存: {}, 操作: {}", 
                    staffId, itemId, stock, operation);
            
            return pointsExchangeAdminService.updateItemStock(itemId, stock, operation, staffId);
            
        } catch (Exception e) {
            log.error("更新物品库存失败，物品ID: {}", itemId, e);
            return ApiResult.error("更新物品库存失败");
        }
    }

    @DeleteMapping("/items/{itemId}")
    @Operation(summary = "删除兑换物品", description = "删除指定的兑换物品；若存在历史记录，改为状态inactive")
    public ApiResult<String> deleteExchangeItem(
            @Parameter(description = "物品ID", required = true) @PathVariable Long itemId,
            HttpServletRequest request) {
        try {
            Long staffId = getStaffIdFromToken(request);
            if (staffId == null) {
                return ApiResult.authError("未登录或token无效");
            }

            log.info("Admin删除兑换物品，工作人员ID: {}, 物品ID: {}", staffId, itemId);
            return pointsExchangeAdminService.deleteExchangeItem(itemId, staffId);
        } catch (Exception e) {
            log.error("删除兑换物品失败，物品ID: {}", itemId, e);
            return ApiResult.error("删除兑换物品失败");
        }
    }

    @GetMapping("/statistics/overview")
    @Operation(summary = "获取兑换统计概览", description = "获取积分兑换系统的统计概览数据")
    public ApiResult<Map<String, Object>> getExchangeStatisticsOverview(
            @Parameter(description = "统计时间范围", example = "7") @RequestParam(defaultValue = "7") Integer days,
            HttpServletRequest request) {
        try {
            // 验证工作人员身份
            Long staffId = getStaffIdFromToken(request);
            if (staffId == null) {
                return ApiResult.authError("未登录或token无效");
            }
            
            log.info("Admin获取兑换统计概览，工作人员ID: {}, 天数: {}", staffId, days);
            
            return pointsExchangeAdminService.getExchangeStatisticsOverview(days);
            
        } catch (Exception e) {
            log.error("获取兑换统计概览失败", e);
            return ApiResult.error("获取兑换统计概览失败");
        }
    }

    @GetMapping("/statistics/items")
    @Operation(summary = "获取物品统计", description = "获取各个物品的兑换统计数据")
    public ApiResult<List<Map<String, Object>>> getItemStatistics(
            @Parameter(description = "统计时间范围", example = "30") @RequestParam(defaultValue = "30") Integer days,
            @Parameter(description = "排序方式", example = "sales_desc") @RequestParam(defaultValue = "sales_desc") String orderBy,
            @Parameter(description = "限制数量", example = "10") @RequestParam(defaultValue = "10") Integer limit,
            HttpServletRequest request) {
        try {
            // 验证工作人员身份
            Long staffId = getStaffIdFromToken(request);
            if (staffId == null) {
                return ApiResult.authError("未登录或token无效");
            }
            
            log.info("Admin获取物品统计，工作人员ID: {}, 天数: {}, 排序: {}, 限制: {}", 
                    staffId, days, orderBy, limit);
            
            return pointsExchangeAdminService.getItemStatistics(days, orderBy, limit);
            
        } catch (Exception e) {
            log.error("获取物品统计失败", e);
            return ApiResult.error("获取物品统计失败");
        }
    }

    /**
     * 从请求中获取工作人员ID
     */
    private Long getStaffIdFromToken(HttpServletRequest request) {
        try {
            String token = request.getHeader("Authorization");
            if (token == null || !token.startsWith("Bearer ")) {
                return null;
            }
            
            token = token.substring(7);
            if (!jwtUtil.validateToken(token)) {
                return null;
            }
            
            return jwtUtil.getUserIdFromToken(token);
        } catch (Exception e) {
            log.error("解析token失败", e);
            return null;
        }
    }
} 