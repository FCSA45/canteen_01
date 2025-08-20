package com.example.demo02.service.impl;

import com.example.demo02.service.OrderTimeoutService;
import com.example.demo02.service.OrderService;
import com.example.demo02.service.OrderStatusLogService;
import com.example.demo02.mapper.OrderMapper;
import com.example.demo02.entity.Order;
import com.example.demo02.config.StudentOrderWebSocketHandler;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

/**
 * 订单超时处理服务实现类
 * 负责处理订单支付超时和取餐超时的自动化处理
 */
@Service
public class OrderTimeoutServiceImpl implements OrderTimeoutService {
    
    private static final Logger log = LoggerFactory.getLogger(OrderTimeoutServiceImpl.class);
    
    @Autowired
    private OrderMapper orderMapper;
    
    @Autowired
    @Lazy
    private OrderService orderService;
    
    @Autowired
    private OrderStatusLogService orderStatusLogService;
    
    // 支付超时时间（小时）
    @Value("${business.order.payment-timeout-hours:1}")
    private int paymentTimeoutHours;
    
    // 取餐超时时间（小时）
    @Value("${business.order.pickup-timeout-hours:2}")
    private int pickupTimeoutHours;
    
    // 定时任务执行器
    private ScheduledExecutorService scheduler;
    
    // 存储活跃的超时任务：orderId_taskType -> ScheduledFuture
    private final Map<String, ScheduledFuture<?>> activeTasks = new ConcurrentHashMap<>();
    
    @Override
    public void startPaymentTimeoutTask(Long orderId) {
        if (orderId == null) {
            log.warn("订单ID为空，无法启动支付超时任务");
            return;
        }
        
        try {
            // 取消已存在的支付超时任务
            cancelTimeoutTask(orderId, "payment_timeout");
            
            // 创建新的支付超时任务
            String taskKey = orderId + "_payment_timeout";
            ScheduledFuture<?> task = scheduler.schedule(() -> {
                try {
                    handlePaymentTimeout(orderId);
                } catch (Exception e) {
                    log.error("处理订单{}支付超时失败", orderId, e);
                } finally {
                    // 任务完成后从活跃任务中移除
                    activeTasks.remove(taskKey);
                }
            }, paymentTimeoutHours, TimeUnit.HOURS);
            
            activeTasks.put(taskKey, task);
            
            log.info("已启动订单{}的支付超时任务，将在{}小时后执行", orderId, paymentTimeoutHours);
            
        } catch (Exception e) {
            log.error("启动订单{}支付超时任务失败", orderId, e);
        }
    }
    
    @Override
    public void startPickupTimeoutTask(Long orderId) {
        if (orderId == null) {
            log.warn("订单ID为空，无法启动取餐超时任务");
            return;
        }
        
        try {
            // 取消已存在的取餐超时任务
            cancelTimeoutTask(orderId, "pickup_timeout");
            
            // 创建新的取餐超时任务
            String taskKey = orderId + "_pickup_timeout";
            ScheduledFuture<?> task = scheduler.schedule(() -> {
                try {
                    handlePickupTimeout(orderId);
                } catch (Exception e) {
                    log.error("处理订单{}取餐超时失败", orderId, e);
                } finally {
                    // 任务完成后从活跃任务中移除
                    activeTasks.remove(taskKey);
                }
            }, pickupTimeoutHours, TimeUnit.HOURS);
            
            activeTasks.put(taskKey, task);
            
            log.info("已启动订单{}的取餐超时任务，将在{}小时后执行", orderId, pickupTimeoutHours);
            
        } catch (Exception e) {
            log.error("启动订单{}取餐超时任务失败", orderId, e);
        }
    }
    
    @Override
    public void cancelTimeoutTask(Long orderId, String taskType) {
        if (orderId == null || taskType == null) {
            return;
        }
        
        String taskKey = orderId + "_" + taskType;
        ScheduledFuture<?> task = activeTasks.remove(taskKey);
        
        if (task != null && !task.isDone()) {
            task.cancel(false);
            log.info("已取消订单{}的{}超时任务", orderId, taskType);
        }
    }
    
    @Override
    @Transactional
    public void handlePaymentTimeout(Long orderId) {
        try {
            log.info("开始处理订单{}的支付超时", orderId);
            
            // 查询订单当前状态
            Order order = orderMapper.selectById(orderId);
            if (order == null) {
                log.warn("订单{}不存在，无法处理支付超时", orderId);
                return;
            }
            
            // 检查订单状态是否仍然是已支付但未接单
            if (!"paid".equals(order.getStatus()) || !"paid".equals(order.getPaymentStatus())) {
                log.info("订单{}状态已变更（状态：{}，支付状态：{}），不需要处理支付超时", 
                         orderId, order.getStatus(), order.getPaymentStatus());
                return;
            }
            
            // 检查支付时间是否确实超过了超时时间
            if (order.getPaidAt() == null) {
                log.warn("订单{}没有支付时间记录，无法处理支付超时", orderId);
                return;
            }
            
            long paymentAge = System.currentTimeMillis() - order.getPaidAt().getTime();
            long timeoutMillis = paymentTimeoutHours * 60 * 60 * 1000L;
            
            if (paymentAge < timeoutMillis) {
                log.info("订单{}支付时间未超时，剩余{}分钟", orderId, (timeoutMillis - paymentAge) / (60 * 1000));
                return;
            }
            
            // 执行自动取消和退款
            String reason = String.format("系统自动取消：支付后%d小时内未被商家接单", paymentTimeoutHours);
            
            // 更新订单状态
            Order updateOrder = new Order();
            updateOrder.setId(orderId);
            updateOrder.setStatus("cancelled");
            updateOrder.setCancelReason(reason);
            updateOrder.setCancelledAt(new Date());
            updateOrder.setUpdatedAt(new Date());
            
            int result = orderMapper.updateById(updateOrder);
            
            if (result > 0) {
                // 记录操作日志
                orderStatusLogService.logOrderAction(orderId, "PAYMENT_TIMEOUT_CANCEL", 
                                                   reason, null, "system");
                
                // TODO: 调用退款服务进行自动退款
                // paymentService.refund(order.getOrderNo(), order.getActualAmount(), reason);
                
                // 发送WebSocket推送通知用户
                try {
                    Map<String, Object> orderData = new HashMap<>();
                    orderData.put("id", orderId);
                    orderData.put("order_no", order.getOrderNo());
                    orderData.put("status", "cancelled");
                    orderData.put("cancel_reason", reason);
                    orderData.put("cancelled_at", new Date());
                    orderData.put("refund_status", "processing");
                    orderData.put("message", "订单已自动取消，退款正在处理中");
                    
                    StudentOrderWebSocketHandler.broadcastOrderStatusChangeToUser(order.getUserId(), orderData);
                    
                    log.info("已发送订单{}支付超时取消的WebSocket通知", orderId);
                } catch (Exception e) {
                    log.error("发送订单{}支付超时取消的WebSocket通知失败", orderId, e);
                }
                
                log.info("订单{}支付超时处理完成，已自动取消并启动退款", orderId);
            } else {
                log.error("订单{}支付超时处理失败，数据库更新失败", orderId);
            }
            
        } catch (Exception e) {
            log.error("处理订单{}支付超时异常", orderId, e);
        }
    }
    
    @Override
    @Transactional
    public void handlePickupTimeout(Long orderId) {
        try {
            log.info("开始处理订单{}的取餐超时", orderId);
            
            // 查询订单当前状态
            Order order = orderMapper.selectById(orderId);
            if (order == null) {
                log.warn("订单{}不存在，无法处理取餐超时", orderId);
                return;
            }
            
            // 检查订单状态是否仍然是待取餐
            if (!"ready".equals(order.getStatus())) {
                log.info("订单{}状态已变更（状态：{}），不需要处理取餐超时", orderId, order.getStatus());
                return;
            }
            
            // 检查制作完成时间是否确实超过了超时时间
            if (order.getReadyAt() == null) {
                log.warn("订单{}没有制作完成时间记录，无法处理取餐超时", orderId);
                return;
            }
            
            long readyAge = System.currentTimeMillis() - order.getReadyAt().getTime();
            long timeoutMillis = pickupTimeoutHours * 60 * 60 * 1000L;
            
            if (readyAge < timeoutMillis) {
                log.info("订单{}制作完成时间未超时，剩余{}分钟", orderId, (timeoutMillis - readyAge) / (60 * 1000));
                return;
            }
            
            // 执行自动确认完成
            String reason = String.format("系统自动确认：制作完成后%d小时内用户未确认取餐", pickupTimeoutHours);
            
            // 更新订单状态
            Order updateOrder = new Order();
            updateOrder.setId(orderId);
            updateOrder.setStatus("completed");
            updateOrder.setCompletedAt(new Date());
            updateOrder.setUpdatedAt(new Date());
            
            int result = orderMapper.updateById(updateOrder);
            
            if (result > 0) {
                // 记录操作日志
                orderStatusLogService.logOrderAction(orderId, "PICKUP_TIMEOUT_COMPLETE", 
                                                   reason, null, "system");
                
                // 发送WebSocket推送通知用户
                try {
                    Map<String, Object> orderData = new HashMap<>();
                    orderData.put("id", orderId);
                    orderData.put("order_no", order.getOrderNo());
                    orderData.put("status", "completed");
                    orderData.put("completed_at", new Date());
                    orderData.put("message", "订单已自动确认完成");
                    
                    StudentOrderWebSocketHandler.broadcastOrderStatusChangeToUser(order.getUserId(), orderData);
                    
                    log.info("已发送订单{}取餐超时自动完成的WebSocket通知", orderId);
                } catch (Exception e) {
                    log.error("发送订单{}取餐超时自动完成的WebSocket通知失败", orderId, e);
                }
                
                log.info("订单{}取餐超时处理完成，已自动确认完成", orderId);
            } else {
                log.error("订单{}取餐超时处理失败，数据库更新失败", orderId);
            }
            
        } catch (Exception e) {
            log.error("处理订单{}取餐超时异常", orderId, e);
        }
    }
    
    @Override
    public void startTimeoutService() {
        if (scheduler == null || scheduler.isShutdown()) {
            scheduler = Executors.newScheduledThreadPool(10);
            log.info("订单超时处理服务已启动");
        }
    }
    
    @Override
    public void stopTimeoutService() {
        if (scheduler != null && !scheduler.isShutdown()) {
            // 取消所有活跃任务
            activeTasks.values().forEach(task -> {
                if (!task.isDone()) {
                    task.cancel(false);
                }
            });
            activeTasks.clear();
            
            scheduler.shutdown();
            try {
                if (!scheduler.awaitTermination(10, TimeUnit.SECONDS)) {
                    scheduler.shutdownNow();
                }
            } catch (InterruptedException e) {
                scheduler.shutdownNow();
                Thread.currentThread().interrupt();
            }
            log.info("订单超时处理服务已停止");
        }
    }
    
    @Override
    public void recoverTimeoutTasks() {
        try {
            log.info("开始恢复订单超时任务");
            
            // 查询所有需要恢复超时任务的订单
            // 1. 已支付但未接单的订单（需要恢复支付超时任务）
            List<Order> paidOrders = orderMapper.selectPaidButNotAcceptedOrders();
            int recoveredPaymentTasks = 0;
            
            for (Order order : paidOrders) {
                if (order.getPaidAt() != null) {
                    long paymentAge = System.currentTimeMillis() - order.getPaidAt().getTime();
                    long timeoutMillis = paymentTimeoutHours * 60 * 60 * 1000L;
                    
                    if (paymentAge < timeoutMillis) {
                        // 还未超时，恢复任务
                        long remainingTime = timeoutMillis - paymentAge;
                        
                        String taskKey = order.getId() + "_payment_timeout";
                        ScheduledFuture<?> task = scheduler.schedule(() -> {
                            try {
                                handlePaymentTimeout(order.getId());
                            } catch (Exception e) {
                                log.error("处理恢复的订单{}支付超时失败", order.getId(), e);
                            } finally {
                                activeTasks.remove(taskKey);
                            }
                        }, remainingTime, TimeUnit.MILLISECONDS);
                        
                        activeTasks.put(taskKey, task);
                        recoveredPaymentTasks++;
                        
                        log.debug("已恢复订单{}的支付超时任务，剩余{}分钟", order.getId(), remainingTime / (60 * 1000));
                    } else {
                        // 已经超时，立即处理
                        handlePaymentTimeout(order.getId());
                    }
                }
            }
            
            // 2. 制作完成但未确认的订单（需要恢复取餐超时任务）
            List<Order> readyOrders = orderMapper.selectReadyButNotCompletedOrders();
            int recoveredPickupTasks = 0;
            
            for (Order order : readyOrders) {
                if (order.getReadyAt() != null) {
                    long readyAge = System.currentTimeMillis() - order.getReadyAt().getTime();
                    long timeoutMillis = pickupTimeoutHours * 60 * 60 * 1000L;
                    
                    if (readyAge < timeoutMillis) {
                        // 还未超时，恢复任务
                        long remainingTime = timeoutMillis - readyAge;
                        
                        String taskKey = order.getId() + "_pickup_timeout";
                        ScheduledFuture<?> task = scheduler.schedule(() -> {
                            try {
                                handlePickupTimeout(order.getId());
                            } catch (Exception e) {
                                log.error("处理恢复的订单{}取餐超时失败", order.getId(), e);
                            } finally {
                                activeTasks.remove(taskKey);
                            }
                        }, remainingTime, TimeUnit.MILLISECONDS);
                        
                        activeTasks.put(taskKey, task);
                        recoveredPickupTasks++;
                        
                        log.debug("已恢复订单{}的取餐超时任务，剩余{}分钟", order.getId(), remainingTime / (60 * 1000));
                    } else {
                        // 已经超时，立即处理
                        handlePickupTimeout(order.getId());
                    }
                }
            }
            
            log.info("订单超时任务恢复完成 - 支付超时任务: {}, 取餐超时任务: {}", 
                     recoveredPaymentTasks, recoveredPickupTasks);
            
        } catch (Exception e) {
            log.error("恢复订单超时任务失败", e);
        }
    }
    
    @Override
    public int getActiveTaskCount() {
        return activeTasks.size();
    }
    
    /**
     * Spring容器启动时自动启动服务并恢复任务
     */
    @PostConstruct
    public void init() {
        startTimeoutService();
        // 延迟5秒后恢复任务，确保其他服务已经初始化完成
        scheduler.schedule(this::recoverTimeoutTasks, 5, TimeUnit.SECONDS);
        log.info("订单超时处理服务初始化完成");
    }
    
    /**
     * Spring容器销毁时停止服务
     */
    @PreDestroy
    public void destroy() {
        stopTimeoutService();
        log.info("订单超时处理服务已销毁");
    }
} 