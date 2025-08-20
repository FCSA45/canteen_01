package com.example.demo03.controller;


import com.example.demo03.entity.Order;
import com.example.demo03.service.WindowOrderService;
import com.result.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 窗口订单管理控制器
 */
@RestController
@RequestMapping("/api/orders")
@Tag(name = "窗口订单管理", description = "窗口阿姨端订单管理接口")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin
public class WindowOrderController {
    
    private final WindowOrderService windowOrderService;
    
    /**
     * 获取待处理订单列表（已支付，待接单）
     */
    @GetMapping("/pending")
    @Operation(summary = "获取待处理订单", description = "获取已支付待接单的订单列表")
    public Result<List<Order>> getPendingOrders(
            @Parameter(description = "窗口ID", required = true) @RequestParam Long windowId) {
        log.info("API调用：获取待处理订单，窗口ID: {}", windowId);
        return windowOrderService.getPendingOrders(windowId);
    }
    
    /**
     * 获取制作中订单列表
     */
    @GetMapping("/processing")
    @Operation(summary = "获取制作中订单", description = "获取正在制作中的订单列表")
    public Result<List<Order>> getProcessingOrders(
            @Parameter(description = "窗口ID", required = true) @RequestParam Long windowId) {
        log.info("API调用：获取制作中订单，窗口ID: {}", windowId);
        return windowOrderService.getProcessingOrders(windowId);
    }
    
    /**
     * 获取已完成订单列表
     */
    @GetMapping("/completed")
    @Operation(summary = "获取已完成订单", description = "获取今日已完成的订单列表")
    public Result<List<Order>> getCompletedOrders(
            @Parameter(description = "窗口ID", required = true) @RequestParam Long windowId) {
        log.info("API调用：获取已完成订单，窗口ID: {}", windowId);
        return windowOrderService.getCompletedOrders(windowId);
    }
    
    /**
     * 接单操作
     */
    @PostMapping("/{orderId}/accept")
    @Operation(summary = "接单", description = "窗口阿姨接单操作")
    public Result<String> acceptOrder(
            @Parameter(description = "订单ID", required = true) @PathVariable Long orderId,
            @Parameter(description = "窗口ID", required = true) @RequestParam Long windowId) {
        log.info("API调用：接单，订单ID: {}，窗口ID: {}", orderId, windowId);
        return windowOrderService.acceptOrder(orderId, windowId);
    }
    
    /**
     * 完成制作操作（状态改为ready）
     */
    @PostMapping("/{orderId}/complete")
    @Operation(summary = "完成制作", description = "标记订单制作完成，等待顾客取餐")
    public Result<String> completeOrder(
            @Parameter(description = "订单ID", required = true) @PathVariable Long orderId,
            @Parameter(description = "窗口ID", required = true) @RequestParam Long windowId) {
        log.info("API调用：完成制作，订单ID: {}，窗口ID: {}", orderId, windowId);
        return windowOrderService.completeOrder(orderId, windowId);
    }
    
    /**
     * 验证取餐码并完成订单
     */
    @PostMapping("/{orderId}/verify-pickup")
    @Operation(summary = "验证取餐码", description = "验证取餐码并完成订单")
    public Result<String> verifyPickupCode(
            @Parameter(description = "订单ID", required = true) @PathVariable Long orderId,
            @Parameter(description = "窗口ID", required = true) @RequestParam Long windowId,
            @Parameter(description = "取餐码", required = true) @RequestParam String pickupCode) {
        log.info("API调用：验证取餐码，订单ID: {}，窗口ID: {}，取餐码: {}", orderId, windowId, pickupCode);
        return windowOrderService.verifyPickupCodeAndComplete(orderId, windowId, pickupCode);
    }
    
    /**
     * 取消订单
     */
    @PostMapping("/{orderId}/cancel")
    @Operation(summary = "取消订单", description = "取消订单操作")
    public Result<String> cancelOrder(
            @Parameter(description = "订单ID", required = true) @PathVariable Long orderId,
            @Parameter(description = "窗口ID", required = true) @RequestParam Long windowId,
            @Parameter(description = "取消原因") @RequestParam(required = false) String reason) {
        log.info("API调用：取消订单，订单ID: {}，窗口ID: {}，原因: {}", orderId, windowId, reason);
        return windowOrderService.cancelOrder(orderId, windowId, reason);
    }
    
    /**
     * 获取订单详情
     */
    @GetMapping("/{orderId}")
    @Operation(summary = "获取订单详情", description = "获取订单详细信息")
    public Result<Map<String, Object>> getOrderDetail(
            @Parameter(description = "订单ID", required = true) @PathVariable Long orderId,
            @Parameter(description = "窗口ID", required = true) @RequestParam Long windowId) {
        log.info("API调用：获取订单详情，订单ID: {}，窗口ID: {}", orderId, windowId);
        return windowOrderService.getOrderDetail(orderId, windowId);
    }
    
    /**
     * 获取今日统计数据
     */
    @GetMapping("/stats/today")
    @Operation(summary = "获取今日统计", description = "获取窗口今日订单统计数据")
    public Result<Map<String, Object>> getTodayStats(
            @Parameter(description = "窗口ID", required = true) @RequestParam Long windowId) {
        log.info("API调用：获取今日统计，窗口ID: {}", windowId);
        return windowOrderService.getTodayStats(windowId);
    }
    
    /**
     * 获取订单状态统计
     */
    @GetMapping("/stats/status")
    @Operation(summary = "获取状态统计", description = "获取各状态订单数量统计")
    public Result<List<Map<String, Object>>> getOrderStatusStats(
            @Parameter(description = "窗口ID", required = true) @RequestParam Long windowId) {
        log.info("API调用：获取状态统计，窗口ID: {}", windowId);
        return windowOrderService.getOrderStatusStats(windowId);
    }
    
    /**
     * 获取退款订单列表
     */
    @GetMapping("/refund")
    @Operation(summary = "获取退款订单", description = "获取需要处理退款的订单列表")
    public Result<List<Order>> getRefundOrders(
            @Parameter(description = "窗口ID", required = true) @RequestParam Long windowId) {
        log.info("API调用：获取退款订单，窗口ID: {}", windowId);
        return windowOrderService.getRefundOrders(windowId);
    }
} 