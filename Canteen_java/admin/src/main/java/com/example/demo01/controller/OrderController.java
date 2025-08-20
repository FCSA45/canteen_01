package com.example.demo01.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.entity.order.Orders;
import com.example.demo01.service.OrdersService;
import com.example.demo01.util.JwtUtil;
import com.result.Result;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.util.StringUtils;
import java.util.*;
import java.math.BigDecimal;

/**
 * 订单管理控制器
 * 提供订单的全生命周期管理功能
 */
@RestController
@RequestMapping("/admin/orders")
@Validated
public class OrderController {

    @Autowired
    private OrdersService ordersService;

    @Autowired
    private JwtUtil jwtUtil;

    /**
     * 获取当前管理员ID（从JWT token中获取）
     * @param request HTTP请求对象
     * @return 管理员ID
     */
    private Long getCurrentAdminId(HttpServletRequest request) {
        try {
            // 从请求头获取Authorization
            String authHeader = request.getHeader("Authorization");
            if (StringUtils.hasText(authHeader) && authHeader.startsWith("Bearer ")) {
                String token = authHeader.substring(7);
                if (jwtUtil.validateToken(token)) {
                    return jwtUtil.getUserIdFromToken(token);
                }
            }
            
            // 如果没有有效的token，尝试从请求头获取Admin-Id作为备用方案
            String adminIdStr = request.getHeader("Admin-Id");
            if (adminIdStr != null) {
                try {
                    return Long.valueOf(adminIdStr);
                } catch (NumberFormatException e) {
                    // 忽略解析错误
                }
            }
        } catch (Exception e) {
            // 日志记录错误，但不抛出异常
            System.err.println("获取管理员ID失败: " + e.getMessage());
        }
        
        // 默认返回1作为系统管理员ID
        return 1L;
    }

    /**
     * 获取订单列表
     * GET /admin/orders
     */
    @GetMapping
    public Result<Map<String, Object>> getOrderList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer limit,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String payStatus,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) Long windowId,
            @RequestParam(required = false) Long canteenId,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(required = false) BigDecimal amountMin,
            @RequestParam(required = false) BigDecimal amountMax,
            @RequestParam(required = false) String paymentMethod,
            @RequestParam(required = false) String sort,
            @RequestParam(required = false) String order) {
        
        try {
            // 构建查询参数
            Map<String, Object> params = new HashMap<>();
            params.put("keyword", keyword);
            params.put("status", status);
            params.put("payStatus", payStatus);
            params.put("userId", userId);
            params.put("windowId", windowId);
            params.put("canteenId", canteenId);
            params.put("startDate", startDate);
            params.put("endDate", endDate);
            params.put("amountMin", amountMin);
            params.put("amountMax", amountMax);
            params.put("paymentMethod", paymentMethod);
            params.put("sort", sort);
            params.put("order", order);
            
            // 调用service层获取分页数据
            Result<IPage<Map<String, Object>>> serviceResult = ordersService.getOrderPage(page, limit, params);
            
            if (serviceResult.isSuccess()) {
                IPage<Map<String, Object>> pageResult = serviceResult.getData();
                Map<String, Object> data = new HashMap<>();
                data.put("list", pageResult.getRecords());
                data.put("total", pageResult.getTotal());
                data.put("page", page);
                data.put("limit", limit);
                
                return Result.success(data, "获取成功");
            } else {
                return Result.error(serviceResult.getMessage());
            }
        } catch (Exception e) {
            return Result.error("获取订单列表失败: " + e.getMessage());
        }
    }

    /**
     * 获取订单详情
     * GET /admin/orders/{id}
     */
    @GetMapping("/{id}")
    public Result<Map<String, Object>> getOrderDetail(@PathVariable Long id) {
        try {
            Result<Map<String, Object>> serviceResult = ordersService.getOrderDetail(id);
            
            if (serviceResult.isSuccess()) {
                return Result.success(serviceResult.getData(), "获取成功");
            } else {
                return Result.error(serviceResult.getMessage());
            }
        } catch (Exception e) {
            return Result.error("获取订单详情失败: " + e.getMessage());
        }
    }

    /**
     * 更新订单状态
     * PUT /admin/orders/{id}/status
     */
    @PutMapping("/{id}/status")
    public Result<Map<String, Object>> updateOrderStatus(
            @PathVariable Long id,
            @Valid @RequestBody Map<String, Object> request,
            HttpServletRequest httpRequest) {
        
        try {
            String status = (String) request.get("status");
            String adminNote = (String) request.get("adminNote");
            Long adminHandlerId = getCurrentAdminId(httpRequest);
            
            Result<Boolean> serviceResult = ordersService.updateOrderStatusByAdmin(id, status, adminHandlerId, adminNote);
            
            if (serviceResult.isSuccess()) {
                Map<String, Object> data = new HashMap<>();
                data.put("id", id);
                data.put("status", status);
                data.put("updated_at", new Date().toString());
                
                return Result.success(data, "订单状态更新成功");
            } else {
                return Result.error(serviceResult.getMessage());
            }
        } catch (Exception e) {
            return Result.error("更新订单状态失败: " + e.getMessage());
        }
    }

    /**
     * 取消订单
     * PUT /admin/orders/{id}/cancel
     */
    @PutMapping("/{id}/cancel")
    public Result<Map<String, Object>> cancelOrder(
            @PathVariable Long id,
            @Valid @RequestBody Map<String, Object> request,
            HttpServletRequest httpRequest) {
        
        try {
            String reason = (String) request.get("reason");
            String adminNote = (String) request.get("adminNote");
            Long adminHandlerId = getCurrentAdminId(httpRequest);
            
            Result<Boolean> serviceResult = ordersService.cancelOrder(id, reason, adminHandlerId, adminNote);
            
            if (serviceResult.isSuccess()) {
                Map<String, Object> data = new HashMap<>();
                data.put("id", id);
                data.put("status", "cancelled");
                data.put("cancel_reason", reason);
                data.put("updated_at", new Date().toString());
                
                return Result.success(data, "订单取消成功");
            } else {
                return Result.error(serviceResult.getMessage());
            }
        } catch (Exception e) {
            return Result.error("取消订单失败: " + e.getMessage());
        }
    }

    /**
     * 处理退款
     * POST /admin/orders/{id}/refund
     */
    @PostMapping("/{id}/refund")
    public Result<Map<String, Object>> refundOrder(
            @PathVariable Long id,
            @Valid @RequestBody Map<String, Object> request,
            HttpServletRequest httpRequest) {
        
        try {
            BigDecimal amount = new BigDecimal(request.get("amount").toString());
            String reason = (String) request.get("reason");
            Long adminHandlerId = getCurrentAdminId(httpRequest);
            
            Result<Boolean> serviceResult = ordersService.processRefund(id, amount, reason, adminHandlerId);
            
            if (serviceResult.isSuccess()) {
                Map<String, Object> data = new HashMap<>();
                data.put("id", id);
                data.put("refund_amount", amount);
                data.put("refund_reason", reason);
                data.put("refund_time", new Date().toString());
                data.put("status", "refunded");
                
                return Result.success(data, "退款处理成功");
            } else {
                return Result.error(serviceResult.getMessage());
            }
        } catch (Exception e) {
            return Result.error("退款处理失败: " + e.getMessage());
        }
    }

    /**
     * 批量更新订单状态
     * PUT /admin/orders/batch-status
     */
    @PutMapping("/batch-status")
    public Result<Map<String, Object>> batchUpdateStatus(
            @Valid @RequestBody Map<String, Object> request,
            HttpServletRequest httpRequest) {
        
        try {
            @SuppressWarnings("unchecked")
            List<Long> ids = (List<Long>) request.get("ids");
            String status = (String) request.get("status");
            String adminNote = (String) request.get("adminNote");
            Long adminHandlerId = getCurrentAdminId(httpRequest);
            
            Result<Integer> serviceResult = ordersService.batchUpdateStatus(ids, status, adminHandlerId, adminNote);
            
            if (serviceResult.isSuccess()) {
                Map<String, Object> data = new HashMap<>();
                data.put("updated_count", serviceResult.getData());
                data.put("status", status);
                
                return Result.success(data, "批量更新成功");
            } else {
                return Result.error(serviceResult.getMessage());
            }
        } catch (Exception e) {
            return Result.error("批量更新失败: " + e.getMessage());
        }
    }

    /**
     * 获取订单统计数据
     * GET /admin/orders/statistics
     */
    @GetMapping("/statistics")
    public Result<Map<String, Object>> getOrderStatistics(
            @RequestParam(required = false) String dateStart,
            @RequestParam(required = false) String dateEnd,
            @RequestParam(required = false) Long restaurantId,
            @RequestParam(required = false) Long windowId) {
        
        try {
            Map<String, Object> params = new HashMap<>();
            params.put("dateStart", dateStart);
            params.put("dateEnd", dateEnd);
            params.put("restaurantId", restaurantId);
            params.put("windowId", windowId);
            
            Result<Map<String, Object>> serviceResult = ordersService.getOrderStatistics(params);
            
            if (serviceResult.isSuccess()) {
                return Result.success(serviceResult.getData(), "获取成功");
            } else {
                return Result.error(serviceResult.getMessage());
            }
        } catch (Exception e) {
            return Result.error("获取统计数据失败: " + e.getMessage());
        }
    }

    /**
     * 获取仪表盘统计数据
     * GET /admin/orders/dashboard-stats
     */
    @GetMapping("/dashboard-stats")
    public Result<Map<String, Object>> getDashboardStats() {
        try {
            Result<Map<String, Object>> serviceResult = ordersService.getDashboardStats();
            
            if (serviceResult.isSuccess()) {
                return Result.success(serviceResult.getData(), "获取成功");
            } else {
                return Result.error(serviceResult.getMessage());
            }
        } catch (Exception e) {
            return Result.error("获取统计数据失败: " + e.getMessage());
        }
    }

    /**
     * 获取订单趋势数据
     * GET /admin/orders/trends
     */
    @GetMapping("/trends")
    public Result<Map<String, Object>> getOrderTrends(
            @RequestParam(required = false) String period,
            @RequestParam(required = false) String dateStart,
            @RequestParam(required = false) String dateEnd,
            @RequestParam(required = false) Long restaurantId) {
        
        try {
            Map<String, Object> params = new HashMap<>();
            params.put("period", period);
            params.put("dateStart", dateStart);
            params.put("dateEnd", dateEnd);
            params.put("restaurantId", restaurantId);
            
            Result<List<Map<String, Object>>> serviceResult = ordersService.getOrderTrends(params);
            
            if (serviceResult.isSuccess()) {
                Map<String, Object> data = new HashMap<>();
                data.put("trends", serviceResult.getData());
                return Result.success(data, "获取成功");
            } else {
                return Result.error(serviceResult.getMessage());
            }
        } catch (Exception e) {
            return Result.error("获取趋势数据失败: " + e.getMessage());
        }
    }

    /**
     * 获取热销菜品
     * GET /admin/orders/hot-dishes
     */
    @GetMapping("/hot-dishes")
    public Result<Map<String, Object>> getHotDishes(
            @RequestParam(defaultValue = "10") Integer limit,
            @RequestParam(required = false) String dateStart,
            @RequestParam(required = false) String dateEnd,
            @RequestParam(required = false) Long restaurantId) {
        
        try {
            Map<String, Object> params = new HashMap<>();
            params.put("limit", limit);
            params.put("dateStart", dateStart);
            params.put("dateEnd", dateEnd);
            params.put("restaurantId", restaurantId);
            
            Result<List<Map<String, Object>>> serviceResult = ordersService.getHotDishesWithParams(params);
            
            if (serviceResult.isSuccess()) {
                Map<String, Object> data = new HashMap<>();
                data.put("hotDishes", serviceResult.getData());
                return Result.success(data, "获取成功");
            } else {
                return Result.error(serviceResult.getMessage());
            }
        } catch (Exception e) {
            return Result.error("获取热销菜品失败: " + e.getMessage());
        }
    }

    /**
     * 获取分时段订单统计
     * GET /admin/orders/hourly-stats
     */
    @GetMapping("/hourly-stats")
    public Result<Map<String, Object>> getHourlyStats(
            @RequestParam(required = false) String date,
            @RequestParam(required = false) Long restaurantId,
            @RequestParam(required = false) Long windowId) {
        
        try {
            Map<String, Object> params = new HashMap<>();
            params.put("date", date);
            params.put("restaurantId", restaurantId);
            params.put("windowId", windowId);
            
            Result<List<Map<String, Object>>> serviceResult = ordersService.getHourlyOrderStats(params);
            
            if (serviceResult.isSuccess()) {
                Map<String, Object> data = new HashMap<>();
                data.put("hourlyStats", serviceResult.getData());
                return Result.success(data, "获取成功");
            } else {
                return Result.error(serviceResult.getMessage());
            }
        } catch (Exception e) {
            return Result.error("获取分时段统计失败: " + e.getMessage());
        }
    }

    /**
     * 获取订单操作日志
     * GET /admin/orders/{id}/logs
     */
    @GetMapping("/{id}/logs")
    public Result<Map<String, Object>> getOrderOperationLogs(@PathVariable Long id) {
        try {
            Result<List<Map<String, Object>>> serviceResult = ordersService.getOrderOperationLogs(id);
            
            if (serviceResult.isSuccess()) {
                Map<String, Object> data = new HashMap<>();
                data.put("logs", serviceResult.getData());
                return Result.success(data, "获取成功");
            } else {
                return Result.error(serviceResult.getMessage());
            }
        } catch (Exception e) {
            return Result.error("获取操作日志失败: " + e.getMessage());
        }
    }

    /**
     * 添加订单备注
     * POST /admin/orders/{id}/notes
     */
    @PostMapping("/{id}/notes")
    public Result<Map<String, Object>> addOrderNote(
            @PathVariable Long id,
            @Valid @RequestBody Map<String, Object> request,
            HttpServletRequest httpRequest) {
        
        try {
            String note = (String) request.get("note");
            Long adminHandlerId = getCurrentAdminId(httpRequest);
            
            Result<Boolean> serviceResult = ordersService.addAdminNote(id, note, adminHandlerId);
            
            if (serviceResult.isSuccess()) {
                Map<String, Object> data = new HashMap<>();
                data.put("id", id);
                data.put("note", note);
                data.put("created_at", new Date().toString());
                
                return Result.success(data, "备注添加成功");
            } else {
                return Result.error(serviceResult.getMessage());
            }
        } catch (Exception e) {
            return Result.error("添加备注失败: " + e.getMessage());
        }
    }

    /**
     * 导出订单数据
     * GET /admin/orders/export
     */
    @GetMapping("/export")
    public Result<Map<String, Object>> exportOrders(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long canteenId,
            @RequestParam(required = false) Long windowId,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(required = false) String keyword) {
        
        try {
            Map<String, Object> params = new HashMap<>();
            params.put("status", status);
            params.put("canteenId", canteenId);
            params.put("windowId", windowId);
            params.put("startDate", startDate);
            params.put("endDate", endDate);
            params.put("keyword", keyword);
            
            Result<List<Map<String, Object>>> serviceResult = ordersService.exportOrderData(params);
            
            if (serviceResult.isSuccess()) {
                Map<String, Object> data = new HashMap<>();
                data.put("exportData", serviceResult.getData());
                data.put("exportTime", new Date().toString());
                
                return Result.success(data, "导出成功");
            } else {
                return Result.error(serviceResult.getMessage());
            }
        } catch (Exception e) {
            return Result.error("导出失败: " + e.getMessage());
        }
    }

    /**
     * 获取营业额趋势
     * GET /admin/orders/revenue-trend
     */
    @GetMapping("/revenue-trend")
    public Result<Map<String, Object>> getRevenueTrend(
            @RequestParam(defaultValue = "7") Integer days) {
        
        try {
            Result<List<Map<String, Object>>> serviceResult = ordersService.getRevenueTrend(days);
            
            if (serviceResult.isSuccess()) {
                Map<String, Object> data = new HashMap<>();
                data.put("revenueTrend", serviceResult.getData());
                return Result.success(data, "获取成功");
            } else {
                return Result.error(serviceResult.getMessage());
            }
        } catch (Exception e) {
            return Result.error("获取营业额趋势失败: " + e.getMessage());
        }
    }

    /**
     * 获取订单分布统计
     * GET /admin/orders/distribution
     */
    @GetMapping("/distribution")
    public Result<Map<String, Object>> getOrderDistribution(
            @RequestParam(defaultValue = "status") String type) {
        
        try {
            Result<List<Map<String, Object>>> serviceResult = ordersService.getOrderDistribution(type);
            
            if (serviceResult.isSuccess()) {
                Map<String, Object> data = new HashMap<>();
                data.put("distribution", serviceResult.getData());
                return Result.success(data, "获取成功");
            } else {
                return Result.error(serviceResult.getMessage());
            }
        } catch (Exception e) {
            return Result.error("获取订单分布失败: " + e.getMessage());
        }
    }

    /**
     * 获取高峰期分析
     * GET /admin/orders/peak-hours
     */
    @GetMapping("/peak-hours")
    public Result<Map<String, Object>> getPeakHours(
            @RequestParam(defaultValue = "week") String type) {
        
        try {
            Result<List<Map<String, Object>>> serviceResult = ordersService.getPeakHours(type);
            
            if (serviceResult.isSuccess()) {
                Map<String, Object> data = new HashMap<>();
                data.put("peakHours", serviceResult.getData());
                return Result.success(data, "获取成功");
            } else {
                return Result.error(serviceResult.getMessage());
            }
        } catch (Exception e) {
            return Result.error("获取高峰期分析失败: " + e.getMessage());
        }
    }

    /**
     * 获取餐厅业绩分析
     * GET /admin/orders/performance
     */
    @GetMapping("/performance")
    public Result<Map<String, Object>> getPerformanceAnalysis(
            @RequestParam(defaultValue = "revenue") String metric,
            @RequestParam(defaultValue = "month") String period) {
        
        try {
            Result<List<Map<String, Object>>> serviceResult = ordersService.getPerformanceAnalysis(metric, period);
            
            if (serviceResult.isSuccess()) {
                Map<String, Object> data = new HashMap<>();
                data.put("performance", serviceResult.getData());
                return Result.success(data, "获取成功");
            } else {
                return Result.error(serviceResult.getMessage());
            }
        } catch (Exception e) {
            return Result.error("获取业绩分析失败: " + e.getMessage());
        }
    }

    /**
     * 获取退款分析
     * GET /admin/orders/refund-analysis
     */
    @GetMapping("/refund-analysis")
    public Result<Map<String, Object>> getRefundAnalysis() {
        try {
            Result<Map<String, Object>> serviceResult = ordersService.getRefundAnalysis();
            
            if (serviceResult.isSuccess()) {
                return Result.success(serviceResult.getData(), "获取成功");
            } else {
                return Result.error(serviceResult.getMessage());
            }
        } catch (Exception e) {
            return Result.error("获取退款分析失败: " + e.getMessage());
        }
    }

    /**
     * 获取退款原因分析
     * GET /admin/orders/refund-reasons
     */
    @GetMapping("/refund-reasons")
    public Result<Map<String, Object>> getRefundReasons() {
        try {
            Result<List<Map<String, Object>>> serviceResult = ordersService.getRefundReasons();
            
            if (serviceResult.isSuccess()) {
                Map<String, Object> data = new HashMap<>();
                data.put("refundReasons", serviceResult.getData());
                return Result.success(data, "获取成功");
            } else {
                return Result.error(serviceResult.getMessage());
            }
        } catch (Exception e) {
            return Result.error("获取退款原因分析失败: " + e.getMessage());
        }
    }
}