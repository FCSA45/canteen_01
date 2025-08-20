package com.example.demo03.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.example.demo03.entity.AutoAcceptConfig;
import com.example.demo03.entity.Order;
import com.example.demo03.mapper.AutoAcceptConfigMapper;
import com.example.demo03.mapper.OrderMapper;
import com.example.demo03.service.AutoAcceptOrderService;
import com.example.demo03.service.OrderService;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * 自动接单服务实现类 - 混合存储优化版本
 * 集成数据库持久化和内存缓存的双重机制
 */
@Service
public class AutoAcceptOrderServiceImpl implements AutoAcceptOrderService {
    
    private static final Logger log = LoggerFactory.getLogger(AutoAcceptOrderServiceImpl.class);
    
    @Autowired
    private OrderMapper orderMapper;
    
    @Autowired
    @Lazy
    private OrderService orderService;
    
    @Autowired
    private AutoAcceptConfigMapper configMapper;
    
    // 窗口自动接单配置缓存：windowId -> enabled
    private final Map<Long, Boolean> autoAcceptEnabled = new ConcurrentHashMap<>();
    
    // 窗口默认预计时间配置缓存：windowId -> estimatedTime
    private final Map<Long, Integer> defaultEstimatedTime = new ConcurrentHashMap<>();
    
    // 窗口自动接单延迟时间配置缓存：windowId -> delaySeconds
    private final Map<Long, Integer> autoAcceptDelay = new ConcurrentHashMap<>();
    
    // 定时任务执行器
    private ScheduledExecutorService scheduler;
    
    @Override
    @Transactional
    public boolean enableAutoAccept(Long windowId, Integer defaultEstimatedTime) {
        try {
            log.info("启用窗口{}的自动接单功能，默认预计时间: {}分钟", windowId, defaultEstimatedTime);
            
            // 验证参数
            if (windowId == null || windowId <= 0) {
                log.warn("无效的窗口ID: {}", windowId);
                return false;
            }
            
            if (defaultEstimatedTime == null || defaultEstimatedTime < 5 || defaultEstimatedTime > 120) {
                log.warn("无效的预计时间: {}分钟，使用默认值15分钟", defaultEstimatedTime);
                defaultEstimatedTime = 15;
            }
            
            // 使用MyBatis Plus方法查询和更新配置
            QueryWrapper<AutoAcceptConfig> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("window_id", windowId);
            AutoAcceptConfig existingConfig = configMapper.selectOne(queryWrapper);
            
            boolean success;
            if (existingConfig == null) {
                // 插入新配置
                AutoAcceptConfig newConfig = new AutoAcceptConfig(windowId, true, defaultEstimatedTime, 30);
                success = configMapper.insert(newConfig) > 0;
            } else {
                // 更新现有配置
                UpdateWrapper<AutoAcceptConfig> updateWrapper = new UpdateWrapper<>();
                updateWrapper.eq("window_id", windowId)
                           .set("enabled", true)
                           .set("default_estimated_time", defaultEstimatedTime)
                           .set("updated_at", LocalDateTime.now());
                success = configMapper.update(null, updateWrapper) > 0;
            }
            
            if (success) {
                // 更新内存缓存
                autoAcceptEnabled.put(windowId, true);
                this.defaultEstimatedTime.put(windowId, defaultEstimatedTime);
                
                log.info("成功启用窗口{}的自动接单功能，配置已持久化", windowId);
                return true;
            } else {
                log.error("数据库更新失败，窗口ID: {}", windowId);
                return false;
            }
        } catch (Exception e) {
            log.error("启用自动接单失败，窗口ID: {}", windowId, e);
            return false;
        }
    }
    
    @Override
    @Transactional
    public boolean disableAutoAccept(Long windowId) {
        try {
            log.info("禁用窗口{}的自动接单功能", windowId);
            
            if (windowId == null || windowId <= 0) {
                log.warn("无效的窗口ID: {}", windowId);
                return false;
            }
            
            // 使用MyBatis Plus方法更新配置
            UpdateWrapper<AutoAcceptConfig> updateWrapper = new UpdateWrapper<>();
            updateWrapper.eq("window_id", windowId)
                       .set("enabled", false)
                       .set("updated_at", LocalDateTime.now());
            
            int result = configMapper.update(null, updateWrapper);
            if (result > 0) {
                // 更新内存缓存
                autoAcceptEnabled.put(windowId, false);
                
                log.info("成功禁用窗口{}的自动接单功能", windowId);
                return true;
            } else {
                // 如果数据库中没有记录，创建一个禁用的配置
                AutoAcceptConfig config = new AutoAcceptConfig(windowId, false, 15, 30);
                configMapper.insert(config);
                autoAcceptEnabled.put(windowId, false);
                
                log.info("为窗口{}创建了禁用配置", windowId);
                return true;
            }
        } catch (Exception e) {
            log.error("禁用自动接单失败，窗口ID: {}", windowId, e);
            return false;
        }
    }
    
    @Override
    public boolean isAutoAcceptEnabled(Long windowId) {
        if (windowId == null) {
            return false;
        }
        
        // 先从内存缓存获取
        Boolean enabled = autoAcceptEnabled.get(windowId);
        if (enabled != null) {
            return enabled;
        }
        
        // 内存中没有，从数据库查询并缓存
        try {
            QueryWrapper<AutoAcceptConfig> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("window_id", windowId);
            AutoAcceptConfig config = configMapper.selectOne(queryWrapper);
            
            if (config != null) {
                autoAcceptEnabled.put(windowId, config.getEnabled());
                defaultEstimatedTime.put(windowId, config.getDefaultEstimatedTime());
                autoAcceptDelay.put(windowId, config.getAutoAcceptDelay());
                
                log.debug("从数据库加载窗口{}的配置到缓存", windowId);
                return config.getEnabled();
            } else {
                // 数据库中没有配置，使用默认值并缓存
                autoAcceptEnabled.put(windowId, false);
                defaultEstimatedTime.put(windowId, 15);
                autoAcceptDelay.put(windowId, 30);
                
                log.debug("窗口{}使用默认配置", windowId);
                return false;
            }
        } catch (Exception e) {
            log.error("查询窗口{}的自动接单状态失败", windowId, e);
            return false;
        }
    }
    
    @Override
    public Integer getDefaultEstimatedTime(Long windowId) {
        if (windowId == null) {
            return 15;
        }
        
        // 确保配置已加载
        isAutoAcceptEnabled(windowId);
        return defaultEstimatedTime.getOrDefault(windowId, 15);
    }
    
    @Override
    @Transactional
    public boolean setDefaultEstimatedTime(Long windowId, Integer estimatedTime) {
        try {
            if (windowId == null || estimatedTime == null || estimatedTime < 5 || estimatedTime > 120) {
                log.warn("无效的参数，窗口ID: {}, 预计时间: {}", windowId, estimatedTime);
                return false;
            }
            
            // 使用MyBatis Plus方法更新配置
            UpdateWrapper<AutoAcceptConfig> updateWrapper = new UpdateWrapper<>();
            updateWrapper.eq("window_id", windowId)
                       .set("default_estimated_time", estimatedTime)
                       .set("updated_at", LocalDateTime.now());
            
            int result = configMapper.update(null, updateWrapper);
            if (result > 0) {
                // 更新内存缓存
                defaultEstimatedTime.put(windowId, estimatedTime);
                log.info("成功设置窗口{}的默认预计时间为{}分钟", windowId, estimatedTime);
                return true;
            } else {
                // 如果数据库中没有记录，创建一个新的配置
                AutoAcceptConfig config = new AutoAcceptConfig(windowId, false, estimatedTime, 30);
                configMapper.insert(config);
                defaultEstimatedTime.put(windowId, estimatedTime);
                
                log.info("为窗口{}创建了新的配置，预计时间: {}分钟", windowId, estimatedTime);
                return true;
            }
        } catch (Exception e) {
            log.error("设置默认预计时间失败，窗口ID: {}, 时间: {}", windowId, estimatedTime, e);
            return false;
        }
    }
    
    @Override
    public Integer getAutoAcceptDelay(Long windowId) {
        if (windowId == null) {
            return 30;
        }
        
        // 确保配置已加载
        isAutoAcceptEnabled(windowId);
        return autoAcceptDelay.getOrDefault(windowId, 30);
    }
    
    @Override
    @Transactional
    public boolean setAutoAcceptDelay(Long windowId, Integer delaySeconds) {
        try {
            if (windowId == null || delaySeconds == null || delaySeconds < 5 || delaySeconds > 300) {
                log.warn("无效的参数，窗口ID: {}, 延迟时间: {}秒", windowId, delaySeconds);
                return false;
            }
            
            // 使用MyBatis Plus方法更新配置
            UpdateWrapper<AutoAcceptConfig> updateWrapper = new UpdateWrapper<>();
            updateWrapper.eq("window_id", windowId)
                       .set("auto_accept_delay", delaySeconds)
                       .set("updated_at", LocalDateTime.now());
            
            int result = configMapper.update(null, updateWrapper);
            if (result > 0) {
                // 更新内存缓存
                autoAcceptDelay.put(windowId, delaySeconds);
                log.info("成功设置窗口{}的自动接单延迟时间为{}秒", windowId, delaySeconds);
                return true;
            } else {
                // 如果数据库中没有记录，创建一个新的配置
                AutoAcceptConfig config = new AutoAcceptConfig(windowId, false, 15, delaySeconds);
                configMapper.insert(config);
                autoAcceptDelay.put(windowId, delaySeconds);
                
                log.info("为窗口{}创建了新的配置，延迟时间: {}秒", windowId, delaySeconds);
                return true;
            }
        } catch (Exception e) {
            log.error("设置自动接单延迟时间失败，窗口ID: {}, 延迟时间: {}", windowId, delaySeconds, e);
            return false;
        }
    }
    
    @Override
    @Async
    public void handleNewOrder(Long orderId) {
        log.info("开始处理新订单的自动接单检查，订单ID: {}", orderId);
        
        try {
            // 获取订单信息
            Order order = orderMapper.selectById(orderId);
            if (order == null) {
                log.warn("订单不存在，ID: {}", orderId);
                return;
            }
            
            log.debug("订单信息 - ID: {}, 状态: {}, 支付状态: {}, 窗口ID: {}", 
                     order.getId(), order.getStatus(), order.getPaymentStatus(), order.getWindowId());
            
            // 优化的订单状态检查逻辑 - 支持多种状态判断方式
            boolean isPaid = checkOrderPaidStatus(order);
            if (!isPaid) {
                log.debug("订单状态不符合自动接单条件，跳过自动接单，订单ID: {}, 订单状态: {}, 支付状态: {}", 
                         orderId, order.getStatus(), order.getPaymentStatus());
                return;
            }
            
            // 检查窗口是否启用自动接单
            Long windowId = order.getWindowId();
            if (windowId == null) {
                log.warn("订单未分配窗口，跳过自动接单，订单ID: {}", orderId);
                return;
            }
            
            boolean autoAcceptEnabled = isAutoAcceptEnabled(windowId);
            log.info("窗口{}自动接单状态: {}", windowId, autoAcceptEnabled);
            
            if (!autoAcceptEnabled) {
                log.debug("窗口{}未启用自动接单，跳过", windowId);
                return;
            }
            
            // 获取延迟时间
            Integer delaySeconds = getAutoAcceptDelay(windowId);
            log.info("订单{}符合自动接单条件，将在{}秒后执行自动接单", orderId, delaySeconds);
            
            // 提交延迟任务
            if (scheduler != null && !scheduler.isShutdown()) {
                scheduler.schedule(() -> autoAcceptOrder(orderId, windowId), delaySeconds, TimeUnit.SECONDS);
            } else {
                log.warn("任务调度器未启动，无法执行自动接单，订单ID: {}", orderId);
            }
            
        } catch (Exception e) {
            log.error("处理新订单自动接单失败，订单ID: {}", orderId, e);
        }
    }
    
    /**
     * 优化的订单支付状态检查逻辑
     */
    private boolean checkOrderPaidStatus(Order order) {
        if (order == null) {
            return false;
        }
        
        // 支持多种状态检查方式
        String status = order.getStatus();
        String paymentStatus = order.getPaymentStatus();
        
        // 方式1：检查订单状态
        if ("paid".equalsIgnoreCase(status) || "confirmed".equalsIgnoreCase(status)) {
            return true;
        }
        
        // 方式2：检查支付状态
        if ("paid".equalsIgnoreCase(paymentStatus) || "success".equalsIgnoreCase(paymentStatus)) {
            return true;
        }
        
        // 方式3：检查订单状态为pending且支付状态为paid
        if ("pending".equalsIgnoreCase(status) && "paid".equalsIgnoreCase(paymentStatus)) {
            return true;
        }
        
        return false;
    }
    
    /**
     * 执行自动接单
     */
    private void autoAcceptOrder(Long orderId, Long windowId) {
        try {
            log.info("开始执行自动接单，订单ID: {}, 窗口ID: {}", orderId, windowId);
            
            // 再次检查订单状态
            Order order = orderMapper.selectById(orderId);
            if (order == null) {
                log.warn("订单不存在，取消自动接单，订单ID: {}", orderId);
                return;
            }
            
            // 检查订单是否已被处理
            if (!"pending".equalsIgnoreCase(order.getStatus()) && !checkOrderPaidStatus(order)) {
                log.info("订单状态已变更，取消自动接单，订单ID: {}, 当前状态: {}", orderId, order.getStatus());
                return;
            }
            
            // 检查窗口是否仍然启用自动接单
            if (!isAutoAcceptEnabled(windowId)) {
                log.info("窗口{}已禁用自动接单，取消执行，订单ID: {}", windowId, orderId);
                return;
            }
            
            // 获取默认预计时间
            Integer estimatedTime = getDefaultEstimatedTime(windowId);
            
            // 执行接单
            boolean success = orderService.acceptOrder(orderId, windowId, "系统自动接单", estimatedTime);
            
            if (success) {
                log.info("自动接单成功，订单ID: {}, 窗口ID: {}, 预计时间: {}分钟", orderId, windowId, estimatedTime);
            } else {
                log.warn("自动接单失败，订单ID: {}, 窗口ID: {}", orderId, windowId);
            }
            
        } catch (Exception e) {
            log.error("执行自动接单失败，订单ID: {}, 窗口ID: {}", orderId, windowId, e);
        }
    }
    
    @Override
    public void startAutoAcceptTask() {
        if (scheduler == null || scheduler.isShutdown()) {
            scheduler = Executors.newScheduledThreadPool(5);
            log.info("自动接单定时任务已启动");
        }
    }
    
    @Override
    public void stopAutoAcceptTask() {
        if (scheduler != null && !scheduler.isShutdown()) {
            scheduler.shutdown();
            try {
                if (!scheduler.awaitTermination(10, TimeUnit.SECONDS)) {
                    scheduler.shutdownNow();
                }
            } catch (InterruptedException e) {
                scheduler.shutdownNow();
                Thread.currentThread().interrupt();
            }
            log.info("自动接单定时任务已停止");
        }
    }
    
    /**
     * Spring容器启动时自动启动定时任务并加载配置
     */
    @PostConstruct
    public void init() {
        startAutoAcceptTask();
        loadConfigsFromDatabase();
        log.info("自动接单服务初始化完成");
    }
    
    /**
     * 从数据库加载所有配置到内存缓存
     */
    private void loadConfigsFromDatabase() {
        try {
            List<AutoAcceptConfig> configs = configMapper.selectAllEnabled();
            int loadedCount = 0;
            
            for (AutoAcceptConfig config : configs) {
                if (config != null && config.getWindowId() != null) {
                    autoAcceptEnabled.put(config.getWindowId(), config.getEnabled());
                    defaultEstimatedTime.put(config.getWindowId(), config.getDefaultEstimatedTime());
                    autoAcceptDelay.put(config.getWindowId(), config.getAutoAcceptDelay());
                    loadedCount++;
                }
            }
            
            log.info("从数据库加载了{}个窗口的自动接单配置到内存缓存", loadedCount);
        } catch (Exception e) {
            log.error("从数据库加载配置失败", e);
        }
    }
    
    /**
     * 配置缓存失效恢复机制
     */
    public void recoverConfigFromDatabase(Long windowId) {
        try {
            QueryWrapper<AutoAcceptConfig> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("window_id", windowId);
            AutoAcceptConfig config = configMapper.selectOne(queryWrapper);
            
            if (config != null) {
                autoAcceptEnabled.put(windowId, config.getEnabled());
                defaultEstimatedTime.put(windowId, config.getDefaultEstimatedTime());
                autoAcceptDelay.put(windowId, config.getAutoAcceptDelay());
                
                log.info("已从数据库恢复窗口{}的配置", windowId);
            }
        } catch (Exception e) {
            log.error("从数据库恢复窗口{}的配置失败", windowId, e);
        }
    }
    
    /**
     * Spring容器销毁时停止定时任务
     */
    @PreDestroy
    public void destroy() {
        stopAutoAcceptTask();
        log.info("自动接单服务已销毁");
    }
} 