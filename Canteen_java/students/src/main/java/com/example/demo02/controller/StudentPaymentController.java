package com.example.demo02.controller;

import com.example.demo02.service.UserBalanceService;
import com.example.demo02.service.PaymentService;
import com.example.demo02.service.OrderService;
import com.example.demo02.dto.PaymentResponse;
import com.example.demo02.entity.Order;
import com.result.Result;
import com.utils.JwtUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/payment")
@Tag(name = "学生端支付管理")
@Slf4j
public class StudentPaymentController {

    @Autowired
    private UserBalanceService userBalanceService;
    
    @Autowired
    private PaymentService paymentService;

    @Autowired
    private OrderService orderService;

    @PostMapping("/balance")
    @Operation(summary = "余额支付")
    public Result<Map<String, Object>> balancePay(@RequestBody Map<String, Object> request, HttpServletRequest httpRequest) {
        try {
            // 验证必需参数是否存在
            if (request.get("orderId") == null) {
                return Result.error("缺少订单ID参数");
            }
            if (request.get("amount") == null) {
                return Result.error("缺少支付金额参数");
            }
            if (request.get("password") == null) {
                return Result.error("缺少支付密码参数");
            }
            
            // 提取请求参数，添加空值检查
            Long orderId;
            BigDecimal amount;
            String password;
            
            try {
                orderId = Long.valueOf(request.get("orderId").toString());
            } catch (Exception e) {
                return Result.error("订单ID格式错误");
            }
            
            try {
                amount = new BigDecimal(request.get("amount").toString());
                if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                    return Result.error("支付金额必须大于0");
                }
            } catch (Exception e) {
                return Result.error("支付金额格式错误");
            }
            
            try {
                password = request.get("password").toString().trim();
                if (password.isEmpty()) {
                    return Result.error("支付密码不能为空");
                }
            } catch (Exception e) {
                return Result.error("支付密码格式错误");
            }
            
            // 从JWT令牌中获取用户ID
            String token = extractToken(httpRequest);
            if (token == null) {
                return Result.error("缺少认证令牌");
            }
            
            Long userId = JwtUtil.getUserId(token);
            if (userId == null) {
                return Result.error("无效的认证令牌");
            }
            
            log.info("开始处理余额支付请求，用户ID: {}, 订单ID: {}, 金额: {}", userId, orderId, amount);
            
            // 调用支付服务
            Result<PaymentResponse> paymentResult = paymentService.balancePay(userId, orderId, amount, password);
            
            if (paymentResult.getCode() == 200) {
                PaymentResponse paymentResponse = paymentResult.getData();
                
                // 获取更新后的订单信息
                Order updatedOrder = null;
                try {
                    if (orderService != null) {
                        updatedOrder = orderService.getOrderById(orderId);
                    }
                } catch (Exception e) {
                    log.warn("获取订单信息失败，订单ID: {}", orderId, e);
                }
                
                // 格式化返回数据，保持与前端期望的格式一致
                Map<String, Object> response = new HashMap<>();
                response.put("payment_result", "success");
                response.put("paymentNo", paymentResponse.getPaymentNo());
                response.put("orderId", paymentResponse.getOrderId());
                response.put("amount", paymentResponse.getAmount());
                response.put("paymentMethod", paymentResponse.getPaymentMethod());
                response.put("status", paymentResponse.getStatus());
                response.put("paidAt", paymentResponse.getPaidAt());
                response.put("needAction", paymentResponse.getNeedAction());
                
                // 添加订单详细信息
                if (updatedOrder != null) {
                    Map<String, Object> orderInfo = new HashMap<>();
                    orderInfo.put("orderNo", updatedOrder.getOrderNo());
                    orderInfo.put("queueNumber", updatedOrder.getQueueNumber());
                    orderInfo.put("estimatedTime", updatedOrder.getEstimatedTime());
                    orderInfo.put("windowId", updatedOrder.getWindowId());
                    orderInfo.put("restaurantId", updatedOrder.getRestaurantId());
                    orderInfo.put("type", updatedOrder.getType());
                    orderInfo.put("pickupTime", updatedOrder.getPickupTime());
                    orderInfo.put("status", updatedOrder.getStatus());
                    orderInfo.put("paymentStatus", updatedOrder.getPaymentStatus());
                    response.put("orderInfo", orderInfo);
                    
                    // 添加排队信息（如果是堂食）
                    if (updatedOrder.getType() != null && updatedOrder.getType() == 1 && 
                        updatedOrder.getQueueNumber() != null && !updatedOrder.getQueueNumber().isEmpty()) {
                        Map<String, Object> queueInfo = new HashMap<>();
                        queueInfo.put("queueNumber", updatedOrder.getQueueNumber());
                        queueInfo.put("estimatedWaitTime", updatedOrder.getEstimatedTime());
                        queueInfo.put("message", "您的排队号是 " + updatedOrder.getQueueNumber() + "，预计等待时间 " + 
                                (updatedOrder.getEstimatedTime() != null ? updatedOrder.getEstimatedTime() : 15) + " 分钟");
                        response.put("queueInfo", queueInfo);
                    }
                    
                    // 添加取餐提示
                    Map<String, Object> pickupInfo = new HashMap<>();
                    if (updatedOrder.getType() != null) {
                        switch (updatedOrder.getType()) {
                            case 1: // 堂食
                                pickupInfo.put("type", "dine_in");
                                pickupInfo.put("message", "请在餐厅内等待叫号就餐");
                                break;
                            case 2: // 外带
                                pickupInfo.put("type", "takeaway");
                                pickupInfo.put("message", "请到窗口等待取餐");
                                break;
                            case 3: // 预约
                                pickupInfo.put("type", "reservation");
                                pickupInfo.put("message", "请按预约时间到店取餐");
                                if (updatedOrder.getPickupTime() != null) {
                                    pickupInfo.put("pickupTime", updatedOrder.getPickupTime());
                                }
                                break;
                        }
                        response.put("pickupInfo", pickupInfo);
                    }
                }
                
                // 添加支付成功提示信息
                Map<String, Object> successInfo = new HashMap<>();
                successInfo.put("title", "支付成功");
                successInfo.put("message", "您的订单已支付成功，正在为您准备美食");
                successInfo.put("timestamp", new Date());
                response.put("successInfo", successInfo);
                
                log.info("余额支付成功，用户ID: {}, 订单ID: {}, 支付单号: {}", 
                        userId, orderId, paymentResponse.getPaymentNo());
                
                return Result.success(response);
            } else {
                log.warn("余额支付失败，用户ID: {}, 订单ID: {}, 错误: {}", userId, orderId, paymentResult.getMessage());
                return Result.error(paymentResult.getMessage());
            }
            
        } catch (Exception e) {
            log.error("余额支付处理异常", e);
            return Result.error("余额支付失败：" + e.getMessage());
        }
    }

    @Operation(summary = "查询支付结果详情")
    @GetMapping("/result/{paymentNo}")
    public Result<Map<String, Object>> getPaymentResult(@PathVariable String paymentNo, HttpServletRequest httpRequest) {
        try {
            // 验证用户身份
            String token = extractToken(httpRequest);
            if (token == null) {
                return Result.error("缺少认证令牌");
            }
            
            Long userId = JwtUtil.getUserId(token);
            if (userId == null) {
                return Result.error("无效的认证令牌");
            }
            
            log.info("查询支付结果，支付单号: {}, 用户ID: {}", paymentNo, userId);
            
            // 查询支付记录
            Result<Map<String, Object>> paymentResult = paymentService.getPaymentByNo(paymentNo);
            if (paymentResult.getCode() != 200) {
                return Result.error("支付记录不存在");
            }
            
            Map<String, Object> paymentInfo = paymentResult.getData();
            Long orderId = Long.valueOf(paymentInfo.get("orderId").toString());
            
            // 验证支付记录属于当前用户
            Long paymentUserId = Long.valueOf(paymentInfo.get("userId").toString());
            if (!userId.equals(paymentUserId)) {
                return Result.error("无权查看此支付记录");
            }
            
            // 获取订单详细信息
            Order order = null;
            try {
                if (orderService != null) {
                    order = orderService.getOrderById(orderId);
                }
            } catch (Exception e) {
                log.warn("获取订单信息失败，订单ID: {}", orderId, e);
            }
            
            // 构建完整的支付结果信息
            Map<String, Object> response = new HashMap<>();
            response.put("paymentInfo", paymentInfo);
            
            if (order != null) {
                Map<String, Object> orderInfo = new HashMap<>();
                orderInfo.put("orderNo", order.getOrderNo());
                orderInfo.put("queueNumber", order.getQueueNumber());
                orderInfo.put("estimatedTime", order.getEstimatedTime());
                orderInfo.put("windowId", order.getWindowId());
                orderInfo.put("restaurantId", order.getRestaurantId());
                orderInfo.put("type", order.getType());
                orderInfo.put("pickupTime", order.getPickupTime());
                orderInfo.put("status", order.getStatus());
                orderInfo.put("paymentStatus", order.getPaymentStatus());
                orderInfo.put("actualAmount", order.getActualAmount());
                orderInfo.put("totalAmount", order.getTotalAmount());
                response.put("orderInfo", orderInfo);
                
                // 添加状态描述
                Map<String, Object> statusInfo = new HashMap<>();
                if ("paid".equals(order.getStatus())) {
                    statusInfo.put("status", "paid");
                    statusInfo.put("message", "订单已支付，正在准备中");
                    statusInfo.put("canCancel", true);
                } else if ("preparing".equals(order.getStatus())) {
                    statusInfo.put("status", "preparing");
                    statusInfo.put("message", "正在为您准备美食");
                    statusInfo.put("canCancel", false);
                } else if ("ready".equals(order.getStatus())) {
                    statusInfo.put("status", "ready");
                    statusInfo.put("message", "您的订单已准备好，请前往取餐");
                    statusInfo.put("canCancel", false);
                } else if ("completed".equals(order.getStatus())) {
                    statusInfo.put("status", "completed");
                    statusInfo.put("message", "订单已完成，感谢您的光临");
                    statusInfo.put("canCancel", false);
                }
                response.put("statusInfo", statusInfo);
            }
            
            log.info("支付结果查询成功，支付单号: {}", paymentNo);
            return Result.success(response);
            
        } catch (Exception e) {
            log.error("查询支付结果失败", e);
            return Result.error("查询支付结果失败：" + e.getMessage());
        }
    }

    private String extractToken(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            return authHeader.substring(7);
        }
        return null;
    }
}
 