package com.example.demo02.controller;

import com.example.demo02.dto.OrderSubmitRequest;
import com.example.demo02.dto.PaymentRequest;
import com.example.demo02.dto.PaymentResponse;
import com.example.demo02.service.OrderService;
import com.example.demo02.Vo.WindowBusinessHoursVO;
import com.result.Result;
import com.utils.JwtUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * 学生端订单控制器
 */
@Tag(name = "订单管理", description = "学生端订单相关接口")
@RestController
@RequestMapping("/api/orders")
public class OrderController {

    @Autowired
    private OrderService orderService;

    /**
     * 提交订单
     */
    @Operation(summary = "提交订单", description = "提交新订单")
    @PostMapping
    public Result<?> submitOrder(@RequestBody OrderSubmitRequest request, HttpServletRequest httpRequest) {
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
            
            return orderService.submitOrder(request, userId);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("订单提交失败：" + e.getMessage());
        }
    }

    /**
     * 获取窗口营业时间
     */
    @Operation(summary = "获取窗口营业时间", description = "获取指定窗口的营业时间信息")
    @GetMapping("/window/{windowId}/business-hours")
    public Result<WindowBusinessHoursVO> getWindowBusinessHours(@PathVariable Long windowId) {
        return orderService.getWindowBusinessHours(windowId);
    }

    /**
     * 获取可选取餐时间
     */
    @Operation(summary = "获取可选取餐时间", description = "根据窗口、日期和餐时类型获取可选的取餐时间")
    @GetMapping("/window/{windowId}/available-times")
    public Result<List<String>> getAvailablePickupTimes(
            @PathVariable Long windowId,
            @RequestParam String date,
            @RequestParam String mealType) {
        try {
            LocalDate pickupDate = LocalDate.parse(date);
            return orderService.getAvailablePickupTimes(windowId, pickupDate, mealType);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("获取可选时间失败：" + e.getMessage());
        }
    }

    /**
     * 发起支付
     */
    @Operation(summary = "发起支付", description = "为订单发起支付")
    @PostMapping("/payment")
    public Result<PaymentResponse> initiatePayment(@RequestBody PaymentRequest request, HttpServletRequest httpRequest) {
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
            
            return orderService.initiatePayment(request, userId);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("发起支付失败：" + e.getMessage());
        }
    }

    /**
     * 支付回调
     */
    @Operation(summary = "支付回调", description = "处理第三方支付回调")
    @PostMapping("/payment/callback/{paymentNo}")
    public Result<String> paymentCallback(@PathVariable String paymentNo, @RequestBody String callbackData) {
        return orderService.handlePaymentCallback(paymentNo, callbackData);
    }

    /**
     * 获取用户订单列表
     */
    @Operation(summary = "获取订单列表", description = "获取用户的订单列表")
    @GetMapping
    public Result<Object> getOrderList(
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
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
            
            return orderService.getUserOrders(userId, status, page, size);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("获取订单列表失败：" + e.getMessage());
        }
    }

    /**
     * 获取订单详情
     */
    @Operation(summary = "获取订单详情", description = "根据订单ID获取订单详情")
    @GetMapping("/{orderId}")
    public Result<Object> getOrderDetail(@PathVariable Long orderId, HttpServletRequest httpRequest) {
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
            
            return orderService.getOrderDetail(orderId, userId);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("获取订单详情失败：" + e.getMessage());
        }
    }

    /**
     * 取消订单
     */
    @Operation(summary = "取消订单", description = "取消指定订单")
    @PostMapping("/{orderId}/cancel")
    public Result<String> cancelOrder(
            @PathVariable Long orderId, 
            @RequestParam(required = false) String reason,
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
            
            return orderService.cancelOrder(orderId, userId, reason);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("取消订单失败：" + e.getMessage());
        }
    }

    /**
     * 确认收餐
     */
    @Operation(summary = "确认收餐", description = "确认已收到餐品")
    @PostMapping("/{orderId}/confirm")
    public Result<String> confirmOrder(@PathVariable Long orderId, HttpServletRequest httpRequest) {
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
            
            return orderService.confirmOrder(orderId, userId);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("确认收餐失败：" + e.getMessage());
        }
    }

    /**
     * 获取订单状态
     */
    @Operation(summary = "获取订单状态", description = "获取订单当前状态")
    @GetMapping("/{orderId}/status")
    public Result<Object> getOrderStatus(@PathVariable Long orderId, HttpServletRequest httpRequest) {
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
            
            return orderService.getOrderStatus(orderId, userId);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("获取订单状态失败：" + e.getMessage());
        }
    }

    /**
     * 获取完整的订单详情
     */
    @Operation(summary = "获取完整订单详情", description = "获取包含菜品、窗口、餐厅信息的完整订单详情")
    @GetMapping("/{orderId}/full")
    public Result<Object> getOrderDetailWithFullInfo(@PathVariable Long orderId, HttpServletRequest httpRequest) {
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
            
            return orderService.getOrderDetailWithFullInfo(orderId, userId);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("获取订单详情失败：" + e.getMessage());
        }
    }

    /**
     * 获取用户订单列表（支持筛选）
     */
    @Operation(summary = "获取订单列表", description = "获取用户订单列表，支持状态、日期筛选和分页")
    @GetMapping("/filter")
    public Result<Object> getUserOrdersWithFilter(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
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
            
            return orderService.getUserOrdersWithFilter(userId, status, startDate, endDate, page, size);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("获取订单列表失败：" + e.getMessage());
        }
    }

    /**
     * 再来一单
     */
    @Operation(summary = "再来一单", description = "基于原订单重新下单")
    @PostMapping("/{orderId}/reorder")
    public Result<Object> reorder(@PathVariable Long orderId, HttpServletRequest httpRequest) {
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
            
            return orderService.reorder(orderId, userId);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("再来一单失败：" + e.getMessage());
        }
    }

    /**
     * 获取进行中的订单
     */
    @Operation(summary = "获取进行中订单", description = "获取用户当前进行中的订单（已支付、制作中、待取餐状态）")
    @GetMapping("/ongoing")
    public Result<Object> getOngoingOrders(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size,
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
            
            // 查询进行中的订单状态：paid(已支付), preparing(制作中), ready(待取餐)
            String ongoingStatuses = "paid,preparing,ready";
            return orderService.getUserOrdersWithFilter(userId, ongoingStatuses, null, null, page, size);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("获取进行中订单失败：" + e.getMessage());
        }
    }

    /**
     * 获取未支付订单
     */
    @Operation(summary = "获取未支付订单", description = "获取用户当前未支付的订单列表")
    @GetMapping("/unpaid")
    public Result<Object> getUnpaidOrders(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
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
            
            return orderService.getUnpaidOrders(userId, page, size);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("获取未支付订单失败：" + e.getMessage());
        }
    }

    /**
     * 从请求头中提取JWT token
     */
    private String extractToken(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            return authHeader.substring(7);
        }
        return null;
    }
} 