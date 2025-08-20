package com.example.demo03.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;

import com.example.demo03.entity.Order;
import com.example.demo03.entity.OrderItem;
import com.example.demo03.mapper.OrderItemMapper;
import com.example.demo03.mapper.OrderMapper;
import com.example.demo03.mapper.CampusUsersMapper;
import com.example.demo03.service.WindowOrderService;
import com.example.demo03.service.AutoAcceptOrderService;
import com.example.demo03.utils.PickupCodeGenerator;
import com.result.Result;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;
import java.util.ArrayList;

/**
 * 窗口订单服务实现类
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class WindowOrderServiceImpl implements WindowOrderService {
    
    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;
    private final PickupCodeGenerator pickupCodeGenerator;
    private final CampusUsersMapper campusUsersMapper;
    
    @Autowired
    private AutoAcceptOrderService autoAcceptOrderService;
    
    @Override
    public Result<List<Order>> getPendingOrders(Long windowId) {
        try {
            log.info("获取窗口{}的待处理订单", windowId);
            
            // 查询待支付和已支付的订单（待接单）
            QueryWrapper<Order> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("window_id", windowId)
                       .in("status", "pending_payment", "paid")  // 包含待支付和已支付的订单
                       .orderByAsc("created_at");
            List<Order> orders = orderMapper.selectList(queryWrapper);
            
            // 填充订单的额外信息
            for (Order order : orders) {
                // 获取客户信息
                populateCustomerInfo(order);
                // 获取订单项信息
                populateOrderItems(order);
                
                // 检查并触发自动接单（仅对已支付的订单）
                if ("paid".equals(order.getStatus()) && order.getPaymentStatus() != null && 
                    ("paid".equals(order.getPaymentStatus()) || "success".equals(order.getPaymentStatus()))) {
                    try {
                        // 检查窗口是否启用自动接单
                        boolean autoAcceptEnabled = autoAcceptOrderService.isAutoAcceptEnabled(windowId);
                        log.debug("窗口{}自动接单状态: {}, 订单ID: {}", windowId, autoAcceptEnabled, order.getId());
                        
                        if (autoAcceptEnabled) {
                            // 触发自动接单检查
                            autoAcceptOrderService.handleNewOrder(order.getId());
                            log.info("已触发订单{}的自动接单检查", order.getId());
                        }
                    } catch (Exception e) {
                        log.warn("触发订单{}自动接单检查失败: {}", order.getId(), e.getMessage());
                        // 不影响获取订单列表的操作
                    }
                }
            }
            
            log.info("获取到{}个待处理订单", orders.size());
            return Result.success(orders);
            
        } catch (Exception e) {
            log.error("获取待处理订单失败", e);
            return Result.error("获取待处理订单失败：" + e.getMessage());
        }
    }
    
    @Override
    public Result<List<Order>> getProcessingOrders(Long windowId) {
        try {
            log.info("获取窗口{}的制作中订单", windowId);
            
            // 查询制作中的订单
            QueryWrapper<Order> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("window_id", windowId)
                       .in("status", "ordered", "preparing")
                       .orderByAsc("created_at");
            List<Order> orders = orderMapper.selectList(queryWrapper);
            
            // 填充订单的额外信息
            for (Order order : orders) {
                populateCustomerInfo(order);
                populateOrderItems(order);
            }
            
            log.info("获取到{}个制作中订单", orders.size());
            return Result.success(orders);
            
        } catch (Exception e) {
            log.error("获取制作中订单失败", e);
            return Result.error("获取制作中订单失败：" + e.getMessage());
        }
    }
    
    @Override
    public Result<List<Order>> getCompletedOrders(Long windowId) {
        try {
            log.info("获取窗口{}的已完成订单", windowId);
            
            // 查询今日已完成的订单
            QueryWrapper<Order> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("window_id", windowId)
                       .in("status", "ready", "completed")
                       .ge("created_at", LocalDateTime.of(LocalDateTime.now().toLocalDate(), LocalTime.MIN))
                       .le("created_at", LocalDateTime.of(LocalDateTime.now().toLocalDate(), LocalTime.MAX))
                       .orderByDesc("completed_at", "created_at");
            
            List<Order> orders = orderMapper.selectList(queryWrapper);
            
            // 填充订单的额外信息
            for (Order order : orders) {
                populateCustomerInfo(order);
                populateOrderItems(order);
                
                // 检查并补充取餐码（兼容历史数据）
                if (order.getPickupCode() == null || order.getPickupCode().trim().isEmpty()) {
                    try {
                        String pickupCode;
                        try {
                            // 使用新的多维度编码方案
                            pickupCode = pickupCodeGenerator.generatePickupCode(order, 1); // 默认楼层为1
                        } catch (Exception e) {
                            log.warn("使用新方案生成取餐码失败，使用简单方案：订单ID={}", order.getId(), e);
                            pickupCode = com.example.demo03.utils.PickupCodeGenerator.generatePickupCode(order.getId());
                        }
                        
                        // 更新数据库中的取餐码
                        order.setPickupCode(pickupCode);
                        orderMapper.updateById(order);
                        
                        log.info("为历史订单{}补充取餐码：{}", order.getId(), pickupCode);
                    } catch (Exception e) {
                        log.error("为订单{}生成取餐码失败", order.getId(), e);
                        // 设置一个默认的取餐码，避免前端显示异常
                        order.setPickupCode(String.format("%06d", order.getId() % 1000000));
                    }
                }
            }
            
            log.info("获取到{}个已完成订单", orders.size());
            return Result.success(orders);
            
        } catch (Exception e) {
            log.error("获取已完成订单失败", e);
            return Result.error("获取已完成订单失败：" + e.getMessage());
        }
    }
    
    /**
     * 填充客户信息
     */
    private void populateCustomerInfo(Order order) {
        try {
            if (order.getUserId() != null) {
                // 查询用户真实信息
                String userInfo = getUserInfo(order.getUserId(), order.getUserType());
                order.setCustomerName(userInfo);
            } else {
                order.setCustomerName("匿名用户");
            }
        } catch (Exception e) {
            log.warn("获取客户信息失败，订单ID: {}", order.getId(), e);
            order.setCustomerName("用户ID:" + order.getUserId());
        }
    }
    
    /**
     * 获取用户信息
     */
    private String getUserInfo(Long userId, String userType) {
        try {
            if ("student".equals(userType)) {
                // 查询学生用户真实姓名
                String realName = campusUsersMapper.getRealNameById(userId);
                if (realName != null && !realName.trim().isEmpty()) {
                    return realName;
                } else {
                    // 如果没有真实姓名，返回学生用户+ID
                    return String.format("学生用户 (ID:%d)", userId);
                }
            } else {
                // 查询其他类型用户信息
                return String.format("用户 (ID:%d)", userId);
            }
        } catch (Exception e) {
            log.warn("查询用户信息失败，用户ID: {}, 用户类型: {}", userId, userType, e);
            return String.format("用户ID:%d", userId);
        }
    }
    
    /**
     * 填充订单项信息
     */
    private void populateOrderItems(Order order) {
        try {
            List<OrderItem> items = orderItemMapper.findByOrderId(order.getId());
            order.setItems(items != null ? items : new ArrayList<>());
        } catch (Exception e) {
            log.warn("获取订单项失败，订单ID: {}", order.getId(), e);
            order.setItems(new ArrayList<>());
        }
    }
    
    @Override
    @Transactional
    public Result<String> acceptOrder(Long orderId, Long windowId) {
        try {
            log.info("窗口{}接单，订单ID: {}", windowId, orderId);
            
            // 验证订单状态
            Order order = orderMapper.selectById(orderId);
            if (order == null) {
                return Result.error("订单不存在");
            }
            
            if (!order.getWindowId().equals(windowId)) {
                return Result.error("订单不属于当前窗口");
            }
            
            // 优化状态检查逻辑
            if ("preparing".equals(order.getStatus())) {
                // 如果订单已经是preparing状态，说明已经被接单，直接返回成功
                log.info("订单{}已经是preparing状态，无需重复接单", orderId);
                return Result.success("订单已接单");
            }
            
            if (!Arrays.asList("pending_payment", "paid").contains(order.getStatus())) {
                return Result.error("订单状态不允许接单，当前状态：" + order.getStatus());
            }
            
            // 更新订单状态为preparing - 使用updateOrderStatusWithTime方法
            int result = orderMapper.updateOrderStatusWithTime(orderId, "preparing", "窗口已接单，开始制作", null);
            if (result <= 0) {
                return Result.error("接单失败");
            }
            
            log.info("接单成功，订单ID: {}", orderId);
            return Result.success("接单成功");
            
        } catch (Exception e) {
            log.error("接单失败", e);
            return Result.error("接单失败：" + e.getMessage());
        }
    }
    
    @Override
    @Transactional
    public Result<String> completeOrder(Long orderId, Long windowId) {
        try {
            log.info("窗口{}完成制作，订单ID: {}", windowId, orderId);
            
            // 验证订单状态
            Order order = orderMapper.selectById(orderId);
            if (order == null) {
                return Result.error("订单不存在");
            }

            if (!order.getWindowId().equals(windowId)) {
                return Result.error("订单不属于当前窗口");
            }

            if (!"preparing".equals(order.getStatus())) {
                return Result.error("订单状态不允许完成，当前状态：" + order.getStatus());
            }

            // 生成取餐码（使用新的多维度编码方案）
            String pickupCode;
            try {
                // 使用新的取餐码生成器，传入完整的订单信息
                pickupCode = pickupCodeGenerator.generatePickupCode(order, 1); // 默认楼层为1，实际应从窗口信息获取
            } catch (Exception e) {
                log.error("使用新方案生成取餐码失败，回退到旧方案：订单ID={}", orderId, e);
                pickupCode = com.example.demo03.utils.PickupCodeGenerator.generatePickupCode(orderId);
            }
            
            // 更新订单状态为ready（待取餐）并设置取餐码
            order.setStatus("ready");
            order.setPickupCode(pickupCode);
            order.setReadyAt(LocalDateTime.now());
            order.setUpdatedAt(LocalDateTime.now());
            order.setRemark("制作完成，等待顾客取餐。取餐码：" + pickupCode);
            
            int result = orderMapper.updateById(order);
            if (result <= 0) {
                return Result.error("完成制作失败");
            }

            log.info("完成制作成功，订单ID: {}，状态已更新为ready，取餐码：{}", orderId, pickupCode);
            return Result.success("制作完成，等待顾客取餐。取餐码：" + pickupCode);
            
        } catch (Exception e) {
            log.error("完成制作失败", e);
            return Result.error("完成制作失败：" + e.getMessage());
        }
    }
    
    @Override
    @Transactional
    public Result<String> verifyPickupCodeAndComplete(Long orderId, Long windowId, String pickupCode) {
        try {
            log.info("验证取餐码并完成订单，订单ID: {}，窗口ID: {}，取餐码: {}", orderId, windowId, pickupCode);
            
            // 验证取餐码格式
            if (!com.example.demo03.utils.PickupCodeGenerator.isValidPickupCode(pickupCode)) {
                return Result.error("取餐码格式不正确，请输入6位数字");
            }
            
            // 查询订单
            Order order = orderMapper.selectById(orderId);
            if (order == null) {
                return Result.error("订单不存在");
            }
            
            // 验证窗口权限
            if (!order.getWindowId().equals(windowId)) {
                return Result.error("订单不属于当前窗口");
            }
            
            // 验证订单状态
            if (!"ready".equals(order.getStatus())) {
                return Result.error("订单状态不正确，当前状态：" + order.getStatus());
            }
            
            // 验证取餐码
            if (!pickupCode.equals(order.getPickupCode())) {
                return Result.error("取餐码不正确，请核对后重试");
            }
            
            // 更新订单状态为completed
            order.setStatus("completed");
            order.setCompletedAt(LocalDateTime.now());
            order.setUpdatedAt(LocalDateTime.now());
            order.setRemark(order.getRemark() + "。已验证取餐码，订单完成");
            
            int result = orderMapper.updateById(order);
            if (result <= 0) {
                return Result.error("完成订单失败");
            }
            
            log.info("验证取餐码成功，订单已完成，订单ID: {}", orderId);
            return Result.success("取餐码验证成功，订单已完成");
            
        } catch (Exception e) {
            log.error("验证取餐码失败", e);
            return Result.error("验证取餐码失败：" + e.getMessage());
        }
    }
    
    @Override
    @Transactional
    public Result<String> cancelOrder(Long orderId, Long windowId, String reason) {
        try {
            log.info("窗口{}取消订单，订单ID: {}，原因: {}", windowId, orderId, reason);
            
            // 验证订单状态
            Order order = orderMapper.selectById(orderId);
            if (order == null) {
                return Result.error("订单不存在");
            }
            
            if (!order.getWindowId().equals(windowId)) {
                return Result.error("订单不属于当前窗口");
            }
            
            if (!Arrays.asList("pending_payment", "paid", "preparing").contains(order.getStatus())) {
                return Result.error("订单状态不允许取消，当前状态：" + order.getStatus());
            }
            
            // 更新订单状态为cancelled - 使用updateOrderStatusWithTime方法
            String cancelRemark = "窗口取消订单" + (reason != null && !reason.trim().isEmpty() ? "，原因：" + reason : "");
            int result = orderMapper.updateOrderStatusWithTime(orderId, "cancelled", cancelRemark, null);
            if (result <= 0) {
                return Result.error("取消订单失败");
            }
            
            log.info("取消订单成功，订单ID: {}", orderId);
            return Result.success("订单已取消");
            
        } catch (Exception e) {
            log.error("取消订单失败", e);
            return Result.error("取消订单失败：" + e.getMessage());
        }
    }
    
    @Override
    public Result<Map<String, Object>> getOrderDetail(Long orderId, Long windowId) {
        try {
            log.info("获取订单详情，订单ID: {}", orderId);
            
            // 查询订单主信息
            Order order = orderMapper.selectById(orderId);
            if (order == null) {
                return Result.error("订单不存在");
            }
            
            if (!order.getWindowId().equals(windowId)) {
                return Result.error("订单不属于当前窗口");
            }
            
            // 查询订单项信息
            List<OrderItem> orderItems = orderItemMapper.findByOrderId(orderId);
            
            // 构建详情对象
            Map<String, Object> orderDetail = new HashMap<>();
            orderDetail.put("order", order);
            orderDetail.put("items", orderItems);
            orderDetail.put("canAccept", Arrays.asList("pending_payment", "paid").contains(order.getStatus()));
            orderDetail.put("canComplete", "preparing".equals(order.getStatus()));
            orderDetail.put("canCancel", Arrays.asList("pending_payment", "paid", "preparing").contains(order.getStatus()));
            
            log.info("获取订单详情成功");
            return Result.success(orderDetail);
            
        } catch (Exception e) {
            log.error("获取订单详情失败", e);
            return Result.error("获取订单详情失败：" + e.getMessage());
        }
    }
    
    @Override
    public Result<Map<String, Object>> getTodayStats(Long windowId) {
        try {
            log.info("获取窗口{}今日统计", windowId);
            
            LocalDateTime startTime = LocalDateTime.of(LocalDateTime.now().toLocalDate(), LocalTime.MIN);
            LocalDateTime endTime = LocalDateTime.of(LocalDateTime.now().toLocalDate(), LocalTime.MAX);
            
            // 使用QueryWrapper查询今日订单统计
            QueryWrapper<Order> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("window_id", windowId)
                       .ge("created_at", startTime)
                       .le("created_at", endTime);
            
            List<Order> todayOrders = orderMapper.selectList(queryWrapper);
            
            Map<String, Object> stats = new HashMap<>();
            stats.put("orderCount", todayOrders.size());
            stats.put("revenue", todayOrders.stream()
                .filter(order -> order.getTotalAmount() != null)
                .mapToDouble(order -> order.getTotalAmount().doubleValue())
                .sum());
            stats.put("avgTime", 0); // 暂时设置为0，后续可以根据需求计算
            
            log.info("获取今日统计成功");
            return Result.success(stats);
            
        } catch (Exception e) {
            log.error("获取今日统计失败", e);
            return Result.error("获取今日统计失败：" + e.getMessage());
        }
    }
    
    @Override
    public Result<List<Map<String, Object>>> getOrderStatusStats(Long windowId) {
        try {
            log.info("获取窗口{}订单状态统计", windowId);
            
            // 使用QueryWrapper查询各状态的订单数量
            QueryWrapper<Order> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("window_id", windowId);
            
            List<Order> allOrders = orderMapper.selectList(queryWrapper);
            
            // 统计各状态的订单数量
            Map<String, Long> statusCount = new HashMap<>();
            statusCount.put("pending", allOrders.stream().filter(order -> "pending".equals(order.getStatus())).count());
            statusCount.put("paid", allOrders.stream().filter(order -> "paid".equals(order.getStatus())).count());
            statusCount.put("preparing", allOrders.stream().filter(order -> "preparing".equals(order.getStatus())).count());
            statusCount.put("ready", allOrders.stream().filter(order -> "ready".equals(order.getStatus())).count());
            statusCount.put("completed", allOrders.stream().filter(order -> "completed".equals(order.getStatus())).count());
            statusCount.put("cancelled", allOrders.stream().filter(order -> "cancelled".equals(order.getStatus())).count());
            
            // 转换为List<Map<String, Object>>格式
            List<Map<String, Object>> stats = statusCount.entrySet().stream()
                .map(entry -> {
                    Map<String, Object> stat = new HashMap<>();
                    stat.put("status", entry.getKey());
                    stat.put("count", entry.getValue());
                    return stat;
                })
                .collect(java.util.stream.Collectors.toList());
            
            log.info("获取订单状态统计成功");
            return Result.success(stats);
            
        } catch (Exception e) {
            log.error("获取订单状态统计失败", e);
            return Result.error("获取订单状态统计失败：" + e.getMessage());
        }
    }
    
    @Override
    public Result<List<Order>> getRefundOrders(Long windowId) {
        try {
            log.info("获取窗口{}的退款订单", windowId);
            
            // 查询退款相关状态的订单
            QueryWrapper<Order> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("window_id", windowId)
                       .in("status", "refunded", "refund_pending")  // 包含已退款和待退款的订单
                       .orderByDesc("created_at");
            List<Order> orders = orderMapper.selectList(queryWrapper);
            
            // 填充订单的额外信息
            for (Order order : orders) {
                populateCustomerInfo(order);
                populateOrderItems(order);
            }
            
            log.info("获取到{}个退款订单", orders.size());
            return Result.success(orders);
            
        } catch (Exception e) {
            log.error("获取退款订单失败", e);
            return Result.error("获取退款订单失败：" + e.getMessage());
        }
    }
} 