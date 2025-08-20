package com.example.demo03.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.demo03.entity.Order;
import com.example.demo03.mapper.OrderMapper;
import com.example.demo03.service.OrderService;
import com.example.demo03.service.AutoAcceptOrderService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * 订单服务实现类
 */
@Service
public class OrderServiceImpl implements OrderService {
    
    private static final Logger log = LoggerFactory.getLogger(OrderServiceImpl.class);
    
    @Autowired
    private OrderMapper orderMapper;
    
    @Autowired
    private AutoAcceptOrderService autoAcceptOrderService;
    
    @Override
    public IPage<Map<String, Object>> getOrderPage(Integer page, Integer limit, Map<String, Object> params) {
        try {
            Page<Map<String, Object>> pageParam = new Page<>(page, limit);
            
            // 提取查询参数
            String status = (String) params.get("status");
            Long restaurantId = (Long) params.get("restaurantId");
            Long windowId = (Long) params.get("windowId");
            Long userId = (Long) params.get("userId");
            String paymentStatus = (String) params.get("paymentStatus");
            String startDate = (String) params.get("startDate");
            String endDate = (String) params.get("endDate");
            String keyword = (String) params.get("keyword");
            String mealType = (String) params.get("mealType");
            String paymentMethod = (String) params.get("paymentMethod");
            BigDecimal amountMin = (BigDecimal) params.get("amountMin");
            BigDecimal amountMax = (BigDecimal) params.get("amountMax");
            
            IPage<Map<String, Object>> pageResult = orderMapper.selectOrderPageWithDetails(pageParam, status, restaurantId, windowId,
                    userId, paymentStatus, startDate, endDate, keyword, mealType, paymentMethod,
                    amountMin, amountMax);
            
            // 为每个订单添加订单项信息
            for (Map<String, Object> order : pageResult.getRecords()) {
                Long orderId = (Long) order.get("id");
                if (orderId != null) {
                    List<Map<String, Object>> orderItems = orderMapper.selectOrderItems(orderId);
                    order.put("items", orderItems);
                }
            }
            
            return pageResult;
        } catch (Exception e) {
            log.error("分页查询订单列表失败", e);
            throw new RuntimeException("查询订单列表失败：" + e.getMessage());
        }
    }
    
    @Override
    public Map<String, Object> getOrderDetail(Long orderId) {
        if (orderId == null) {
            throw new RuntimeException("订单ID不能为空");
        }
        
        try {
            // 获取订单基本信息
            Map<String, Object> orderDetail = orderMapper.selectOrderDetailById(orderId);
            if (orderDetail == null) {
                throw new RuntimeException("订单不存在");
            }
            
            // 获取订单项信息
            List<Map<String, Object>> orderItems = orderMapper.selectOrderItems(orderId);
            orderDetail.put("items", orderItems);
            
            // 获取订单备注
            List<Map<String, Object>> notes = orderMapper.getOrderNotes(orderId);
            orderDetail.put("notes", notes);
            
            return orderDetail;
        } catch (Exception e) {
            log.error("获取订单详情失败，订单ID: {}", orderId, e);
            throw new RuntimeException("获取订单详情失败：" + e.getMessage());
        }
    }
    
    @Override
    public Order getById(Long id) {
        if (id == null) {
            throw new RuntimeException("订单ID不能为空");
        }
        Order order = orderMapper.selectById(id);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        return order;
    }
    
    @Override
    public Order getByOrderNo(String orderNo) {
        if (!StringUtils.hasText(orderNo)) {
            throw new RuntimeException("订单号不能为空");
        }
        Order order = orderMapper.findByOrderNo(orderNo);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        return order;
    }
    
    @Override
    public List<Order> getByUserId(Long userId) {
        if (userId == null) {
            throw new RuntimeException("用户ID不能为空");
        }
        return orderMapper.findByUserId(userId);
    }
    
    @Override
    public List<Order> getByWindowId(Long windowId) {
        if (windowId == null) {
            throw new RuntimeException("窗口ID不能为空");
        }
        return orderMapper.findByWindowId(windowId);
    }
    
    @Override
    public List<Order> getByRestaurantId(Long restaurantId) {
        if (restaurantId == null) {
            throw new RuntimeException("餐厅ID不能为空");
        }
        return orderMapper.findByRestaurantId(restaurantId);
    }
    
    @Override
    public List<Order> getList(Map<String, Object> params) {
        QueryWrapper<Order> queryWrapper = new QueryWrapper<>();
        queryWrapper.isNull("deleted_at");
        
        // 添加查询条件
        if (params != null) {
            if (params.containsKey("userId") && params.get("userId") != null) {
                queryWrapper.eq("user_id", params.get("userId"));
            }
            if (params.containsKey("windowId") && params.get("windowId") != null) {
                queryWrapper.eq("window_id", params.get("windowId"));
            }
            if (params.containsKey("restaurantId") && params.get("restaurantId") != null) {
                queryWrapper.eq("restaurant_id", params.get("restaurantId"));
            }
            if (params.containsKey("status") && params.get("status") != null) {
                queryWrapper.eq("status", params.get("status"));
            }
            if (params.containsKey("paymentStatus") && params.get("paymentStatus") != null) {
                queryWrapper.eq("payment_status", params.get("paymentStatus"));
            }
            if (params.containsKey("mealType") && params.get("mealType") != null) {
                queryWrapper.eq("meal_type", params.get("mealType"));
            }
        }
        
        // 默认按创建时间倒序
        queryWrapper.orderByDesc("created_at");
        
        return orderMapper.selectList(queryWrapper);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Order createOrder(Order order) {
        if (order == null) {
            throw new RuntimeException("订单信息不能为空");
        }
        
        // 生成订单号
        if (!StringUtils.hasText(order.getOrderNo())) {
            order.setOrderNo(generateOrderNo());
        }
        
        // 设置默认值
        if (order.getStatus() == null) {
            order.setStatus("pending_payment");
        }
        if (order.getPaymentStatus() == null) {
            order.setPaymentStatus("unpaid");
        }
        if (order.getCreatedAt() == null) {
            order.setCreatedAt(LocalDateTime.now());
        }
        if (order.getUpdatedAt() == null) {
            order.setUpdatedAt(LocalDateTime.now());
        }
        
        int result = orderMapper.insert(order);
        if (result <= 0) {
            throw new RuntimeException("创建订单失败");
        }
        
        return order;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Order updateOrder(Long id, Order order) {
        if (id == null) {
            throw new RuntimeException("订单ID不能为空");
        }
        if (order == null) {
            throw new RuntimeException("更新数据不能为空");
        }
        
        // 检查订单是否存在
        Order existingOrder = orderMapper.selectById(id);
        if (existingOrder == null) {
            throw new RuntimeException("订单不存在");
        }
        
        // 更新字段
        order.setId(id);
        order.setUpdatedAt(LocalDateTime.now());
        
        int result = orderMapper.updateById(order);
        if (result <= 0) {
            throw new RuntimeException("更新订单失败");
        }
        
        return orderMapper.selectById(id);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteOrder(Long id) {
        if (id == null) {
            throw new RuntimeException("订单ID不能为空");
        }
        
        Order order = orderMapper.selectById(id);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        
        // 软删除
        order.setDeletedAt(LocalDateTime.now());
        int result = orderMapper.updateById(order);
        return result > 0;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean batchDeleteOrders(List<Long> orderIds) {
        if (orderIds == null || orderIds.isEmpty()) {
            throw new RuntimeException("订单ID列表不能为空");
        }
        
        QueryWrapper<Order> queryWrapper = new QueryWrapper<>();
        queryWrapper.in("id", orderIds);
        
        Order updateOrder = new Order();
        updateOrder.setDeletedAt(LocalDateTime.now());
        
        int result = orderMapper.update(updateOrder, queryWrapper);
        return result > 0;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateOrderStatus(Long orderId, String status, String remark) {
        if (orderId == null) {
            throw new RuntimeException("订单ID不能为空");
        }
        if (!StringUtils.hasText(status)) {
            throw new RuntimeException("订单状态不能为空");
        }
        
        try {
            // 查询订单是否存在
            Order order = orderMapper.selectById(orderId);
            if (order == null) {
                log.warn("订单不存在，无法更新状态，订单ID: {}", orderId);
                return false;
            }
            
            // 更新订单状态
            order.setStatus(status);
            order.setUpdatedAt(LocalDateTime.now());
            
            // 根据状态设置相应时间
            LocalDateTime now = LocalDateTime.now();
            switch (status) {
                case "paid":
                    order.setPaidAt(now);
                    // 同时更新支付状态
                    order.setPaymentStatus("paid");
                    break;
                case "completed":
                    order.setCompletedAt(now);
                    break;
                case "cancelled":
                    order.setCancelledAt(now);
                    break;
            }
            
            int result = orderMapper.updateById(order);
            
            // 优化自动接单触发逻辑 - 支持多种状态触发条件
            if (result > 0) {
                boolean shouldTriggerAutoAccept = false;
                String triggerReason = "";
                
                // 检查是否需要触发自动接单
                if ("paid".equals(status)) {
                    shouldTriggerAutoAccept = true;
                    triggerReason = "订单状态更新为已支付";
                } else if ("confirmed".equals(status)) {
                    shouldTriggerAutoAccept = true;
                    triggerReason = "订单状态更新为已确认";
                }
                
                // 如果需要触发自动接单检查
                if (shouldTriggerAutoAccept) {
                    try {
                        // 额外验证：确保订单具备自动接单条件
                        if (isOrderEligibleForAutoAccept(order)) {
                            autoAcceptOrderService.handleNewOrder(orderId);
                            log.info("{}，已触发订单{}的自动接单检查", triggerReason, orderId);
                        } else {
                            log.debug("订单{}不符合自动接单条件，跳过触发", orderId);
                        }
                    } catch (Exception e) {
                        log.warn("触发自动接单检查失败，订单ID: {}，原因: {}", orderId, e.getMessage(), e);
                        // 不影响订单状态更新的成功
                    }
                }
            }
            
            if (result > 0) {
                log.info("订单状态更新成功，订单ID: {}，新状态: {}", orderId, status);
            } else {
                log.error("订单状态更新失败，订单ID: {}", orderId);
            }
            
            return result > 0;
        } catch (Exception e) {
            log.error("更新订单状态失败，订单ID: {}", orderId, e);
            throw new RuntimeException("更新订单状态失败：" + e.getMessage());
        }
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int batchUpdateStatus(List<Long> orderIds, String status, String remark) {
        if (orderIds == null || orderIds.isEmpty()) {
            throw new RuntimeException("订单ID列表不能为空");
        }
        if (!StringUtils.hasText(status)) {
            throw new RuntimeException("订单状态不能为空");
        }
        
        try {
            int result = orderMapper.batchUpdateStatus(orderIds, status, LocalDateTime.now());
            log.info("批量更新订单状态成功，更新数量: {}，状态: {}", result, status);
            return result;
        } catch (Exception e) {
            log.error("批量更新订单状态失败", e);
            throw new RuntimeException("批量更新订单状态失败：" + e.getMessage());
        }
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updatePaymentStatus(Long orderId, String paymentStatus) {
        if (orderId == null) {
            throw new RuntimeException("订单ID不能为空");
        }
        if (!StringUtils.hasText(paymentStatus)) {
            throw new RuntimeException("支付状态不能为空");
        }
        
        try {
            LocalDateTime paidAt = "paid".equals(paymentStatus) ? LocalDateTime.now() : null;
            int result = orderMapper.updatePaymentStatus(orderId, paymentStatus, paidAt);
            
            // 优化支付成功后的自动接单触发逻辑
            if (result > 0 && "paid".equals(paymentStatus)) {
                try {
                    // 获取订单信息进行额外验证
                    Order order = orderMapper.selectById(orderId);
                    if (order != null && isOrderEligibleForAutoAccept(order)) {
                        autoAcceptOrderService.handleNewOrder(orderId);
                        log.info("支付状态更新为已支付，已触发订单{}的自动接单检查", orderId);
                    } else {
                        log.debug("订单{}支付成功但不符合自动接单条件", orderId);
                    }
                } catch (Exception e) {
                    log.warn("触发自动接单检查失败，订单ID: {}，原因: {}", orderId, e.getMessage(), e);
                    // 不影响支付状态更新的成功
                }
            }
            
            return result > 0;
        } catch (Exception e) {
            log.error("更新支付状态失败，订单ID: {}", orderId, e);
            throw new RuntimeException("更新支付状态失败：" + e.getMessage());
        }
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean cancelOrder(Long orderId, String reason, String remark, Boolean refund) {
        if (orderId == null) {
            throw new RuntimeException("订单ID不能为空");
        }
        
        try {
            // 查询订单是否存在
            Order order = orderMapper.selectById(orderId);
            if (order == null) {
                log.warn("订单不存在，无法取消，订单ID: {}", orderId);
                return false;
            }
            
            // 检查订单状态是否可以取消
            if ("completed".equals(order.getStatus()) || "cancelled".equals(order.getStatus())) {
                log.warn("订单状态不允许取消，订单ID: {}，当前状态: {}", orderId, order.getStatus());
                return false;
            }
            
            // 更新订单状态为已取消
            order.setStatus("cancelled");
            order.setRemark(reason);
            order.setCancelledAt(LocalDateTime.now());
            order.setUpdatedAt(LocalDateTime.now());
            
            int result = orderMapper.updateById(order);
            
            if (result > 0 && refund != null && refund) {
                // 如果需要退款，调用退款处理
                result = refundOrder(orderId, order.getTotalAmount(), reason, remark) ? 1 : 0;
            }
            
            if (result > 0) {
                log.info("订单取消成功，订单ID: {}，原因: {}", orderId, reason);
            } else {
                log.error("订单取消失败，订单ID: {}", orderId);
            }
            
            return result > 0;
        } catch (Exception e) {
            log.error("取消订单失败，订单ID: {}", orderId, e);
            throw new RuntimeException("取消订单失败：" + e.getMessage());
        }
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean refundOrder(Long orderId, BigDecimal amount, String reason, String description) {
        if (orderId == null) {
            throw new RuntimeException("订单ID不能为空");
        }
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("退款金额必须大于0");
        }
        
        try {
            // 查询订单是否存在
            Order order = orderMapper.selectById(orderId);
            if (order == null) {
                throw new RuntimeException("订单不存在");
            }
            
            // 检查是否已支付
            if (!"paid".equals(order.getPaymentStatus())) {
                throw new RuntimeException("订单未支付，无法退款");
            }
            
            // 检查退款金额是否超过实付金额
            if (amount.compareTo(order.getActualAmount()) > 0) {
                throw new RuntimeException("退款金额不能超过实付金额");
            }
            
            // 更新订单状态为已退款
            order.setStatus("refunded");
            order.setPaymentStatus("refunded");
            order.setUpdatedAt(LocalDateTime.now());
            
            int result = orderMapper.updateById(order);
            
            // TODO: 实际的退款处理逻辑（调用支付接口）
            // 这里可以集成支付宝、微信等退款接口
            
            if (result > 0) {
                log.info("订单退款成功，订单ID: {}，退款金额: {}", orderId, amount);
            } else {
                log.error("订单退款失败，订单ID: {}", orderId);
            }
            
            return result > 0;
        } catch (Exception e) {
            log.error("处理退款失败，订单ID: {}", orderId, e);
            throw new RuntimeException("退款处理失败：" + e.getMessage());
        }
    }
    
    @Override
    public Map<String, Object> getDashboardStats(Long restaurantId) {
        try {
            return orderMapper.getDashboardStats(restaurantId);
        } catch (Exception e) {
            log.error("获取仪表盘统计失败", e);
            throw new RuntimeException("获取统计数据失败：" + e.getMessage());
        }
    }
    
    @Override
    public Map<String, Object> getOrderStatistics(Map<String, Object> params) {
        try {
            String dateStart = (String) params.get("dateStart");
            String dateEnd = (String) params.get("dateEnd");
            Long restaurantId = (Long) params.get("restaurantId");
            Long windowId = (Long) params.get("windowId");
            
            return orderMapper.getOrderStatistics(dateStart, dateEnd, restaurantId, windowId);
        } catch (Exception e) {
            log.error("获取订单统计失败", e);
            throw new RuntimeException("获取订单统计失败：" + e.getMessage());
        }
    }
    
    @Override
    public Map<String, Object> getOrderTrends(Map<String, Object> params) {
        try {
            String period = (String) params.getOrDefault("period", "week");
            String dateStart = (String) params.get("dateStart");
            String dateEnd = (String) params.get("dateEnd");
            Long restaurantId = (Long) params.get("restaurantId");
            
            List<Map<String, Object>> trends = orderMapper.getOrderTrends(period, dateStart, dateEnd, restaurantId);
            
            Map<String, Object> result = new HashMap<>();
            result.put("trends", trends);
            result.put("period", period);
            
            return result;
        } catch (Exception e) {
            log.error("获取订单趋势失败", e);
            throw new RuntimeException("获取订单趋势失败：" + e.getMessage());
        }
    }
    
    @Override
    public Map<String, Object> getHotDishes(Map<String, Object> params) {
        try {
            Integer limit = (Integer) params.getOrDefault("limit", 10);
            String dateStart = (String) params.get("dateStart");
            String dateEnd = (String) params.get("dateEnd");
            Long restaurantId = (Long) params.get("restaurantId");
            
            List<Map<String, Object>> hotDishes = orderMapper.getHotDishes(limit, dateStart, dateEnd, restaurantId);
            
            Map<String, Object> result = new HashMap<>();
            result.put("dishes", hotDishes);
            result.put("limit", limit);
            
            return result;
        } catch (Exception e) {
            log.error("获取热门菜品失败", e);
            throw new RuntimeException("获取热门菜品失败：" + e.getMessage());
        }
    }
    
    @Override
    public Map<String, Object> getHourlyStats(Map<String, Object> params) {
        try {
            String date = (String) params.get("date");
            Long restaurantId = (Long) params.get("restaurantId");
            Long windowId = (Long) params.get("windowId");
            
            List<Map<String, Object>> hourlyStats = orderMapper.getHourlyStats(date, restaurantId, windowId);
            
            Map<String, Object> result = new HashMap<>();
            result.put("stats", hourlyStats);
            result.put("date", date);
            
            return result;
        } catch (Exception e) {
            log.error("获取分时段统计失败", e);
            throw new RuntimeException("获取分时段统计失败：" + e.getMessage());
        }
    }
    
    @Override
    public List<Map<String, Object>> getRevenueTrend(Integer days, Long restaurantId) {
        try {
            return orderMapper.getRevenueTrend(days != null ? days : 7, restaurantId);
        } catch (Exception e) {
            log.error("获取营业额趋势失败", e);
            throw new RuntimeException("获取营业额趋势失败：" + e.getMessage());
        }
    }
    
    @Override
    public List<Map<String, Object>> getOrderNotes(Long orderId) {
        if (orderId == null) {
            throw new RuntimeException("订单ID不能为空");
        }
        
        try {
            return orderMapper.getOrderNotes(orderId);
        } catch (Exception e) {
            log.error("获取订单备注失败，订单ID: {}", orderId, e);
            throw new RuntimeException("获取订单备注失败：" + e.getMessage());
        }
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean addOrderNote(Long orderId, String note, String type) {
        if (orderId == null) {
            throw new RuntimeException("订单ID不能为空");
        }
        if (!StringUtils.hasText(note)) {
            throw new RuntimeException("备注内容不能为空");
        }
        
        try {
            // 这里可以创建一个独立的order_notes表来存储备注
            // 目前先简单地更新订单的remark字段
            Order order = orderMapper.selectById(orderId);
            if (order == null) {
                throw new RuntimeException("订单不存在");
            }
            
            // 追加备注
            String existingRemark = order.getRemark();
            String newRemark = StringUtils.hasText(existingRemark) ? 
                    existingRemark + "\n[" + type + "] " + note :
                    "[" + type + "] " + note;
            
            order.setRemark(newRemark);
            order.setUpdatedAt(LocalDateTime.now());
            
            int result = orderMapper.updateById(order);
            return result > 0;
        } catch (Exception e) {
            log.error("添加订单备注失败，订单ID: {}", orderId, e);
            throw new RuntimeException("添加订单备注失败：" + e.getMessage());
        }
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateOrderPriority(Long orderId, String priority, String reason) {
        if (orderId == null) {
            throw new RuntimeException("订单ID不能为空");
        }
        
        try {
            // 这里可以扩展Order实体类增加priority字段
            // 目前先在备注中记录优先级调整
            return addOrderNote(orderId, "优先级调整为: " + priority + "，原因: " + reason, "优先级");
        } catch (Exception e) {
            log.error("更新订单优先级失败，订单ID: {}", orderId, e);
            throw new RuntimeException("更新订单优先级失败：" + e.getMessage());
        }
    }
    
    @Override
    public boolean sendOrderReminder(Long orderId) {
        if (orderId == null) {
            throw new RuntimeException("订单ID不能为空");
        }
        
        try {
            // TODO: 实现催单提醒逻辑
            // 可以发送短信、推送通知等
            log.info("发送催单提醒，订单ID: {}", orderId);
            return true;
        } catch (Exception e) {
            log.error("发送催单提醒失败，订单ID: {}", orderId, e);
            throw new RuntimeException("发送催单提醒失败：" + e.getMessage());
        }
    }
    
    @Override
    public Integer getUserOrderCount(Long userId, String status) {
        if (userId == null) {
            throw new RuntimeException("用户ID不能为空");
        }
        
        try {
            return orderMapper.countUserOrders(userId, status);
        } catch (Exception e) {
            log.error("获取用户订单数量失败，用户ID: {}", userId, e);
            throw new RuntimeException("获取用户订单数量失败：" + e.getMessage());
        }
    }
    
    @Override
    public String generateOrderNo() {
        // 生成订单号：日期 + 时间戳 + 随机数
        String datePart = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String timePart = String.valueOf(System.currentTimeMillis() % 100000);
        String randomPart = String.valueOf((int) (Math.random() * 1000));
        
        return "ORD" + datePart + timePart + String.format("%03d", Integer.parseInt(randomPart));
    }
    
    // ==================== 移动端专用方法 ====================
    
    /**
     * 搜索订单（移动端专用）
     */
    @Override
    public IPage<Map<String, Object>> searchOrders(Integer page, Integer limit, Map<String, Object> params) {
        try {
            log.info("搜索订单，参数: {}", params);
            
            Page<Map<String, Object>> pageObj = new Page<>(page, limit);
            
            // 构建基础查询参数
            Map<String, Object> queryParams = new HashMap<>();
            
            // 窗口ID条件
            Long windowId = (Long) params.get("windowId");
            if (windowId != null) {
                queryParams.put("windowId", windowId);
            }
            
            // 关键词搜索
            String keyword = (String) params.get("keyword");
            if (StringUtils.hasText(keyword)) {
                queryParams.put("keyword", keyword);
            }
            
            // 筛选类型
            String filterType = (String) params.get("filterType");
            String filterValue = (String) params.get("filterValue");
            if (StringUtils.hasText(filterType) && StringUtils.hasText(filterValue)) {
                queryParams.put(filterType, filterValue);
            }
            
            // 日期范围
            String dateStart = (String) params.get("dateStart");
            String dateEnd = (String) params.get("dateEnd");
            if (StringUtils.hasText(dateStart)) {
                queryParams.put("dateStart", dateStart);
            }
            if (StringUtils.hasText(dateEnd)) {
                queryParams.put("dateEnd", dateEnd);
            }
            
            // 价格范围
            BigDecimal priceMin = (BigDecimal) params.get("priceMin");
            BigDecimal priceMax = (BigDecimal) params.get("priceMax");
            if (priceMin != null) {
                queryParams.put("priceMin", priceMin);
            }
            if (priceMax != null) {
                queryParams.put("priceMax", priceMax);
            }
            
            // 调用通用分页查询方法
            IPage<Map<String, Object>> result = getOrderPage(page, limit, queryParams);
            
            log.info("搜索订单完成，总数: {}", result.getTotal());
            return result;
        } catch (Exception e) {
            log.error("搜索订单失败", e);
            throw new RuntimeException("搜索订单失败：" + e.getMessage());
        }
    }
    
    /**
     * 获取窗口今日统计数据
     */
    @Override
    public Map<String, Object> getWindowTodayStats(Long windowId) {
        try {
            log.info("获取窗口今日统计，窗口ID: {}", windowId);
            
            Map<String, Object> stats = new HashMap<>();
            
            // 获取今日日期字符串
            String today = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
            
            // 构建查询参数
            Map<String, Object> queryParams = new HashMap<>();
            queryParams.put("windowId", windowId);
            queryParams.put("dateStart", today);
            queryParams.put("dateEnd", today);
            
            // 今日订单数量（使用现有的分页查询方法获取总数）
            IPage<Map<String, Object>> todayOrders = getOrderPage(1, 1, queryParams);
            Integer todayOrderCount = (int) todayOrders.getTotal();
            
            // 今日已完成订单数量
            queryParams.put("status", "completed");
            IPage<Map<String, Object>> completedOrders = getOrderPage(1, 1, queryParams);
            Integer completedOrderCount = (int) completedOrders.getTotal();
            
            // 计算完成率
            double completionRate = todayOrderCount > 0 ? 
                    (double) completedOrderCount / todayOrderCount * 100 : 0.0;
            
            // 模拟营业额计算（实际应该从数据库汇总）
            BigDecimal todayRevenue = BigDecimal.valueOf(completedOrderCount * 25.5); // 假设平均25.5元
            
            // 模拟平均处理时间
            Integer avgProcessTime = 15; // 假设平均15分钟
            
            // 使用前端期望的字段名
            stats.put("orderCount", todayOrderCount);
            stats.put("revenue", todayRevenue.doubleValue());
            stats.put("avgProcessingTime", avgProcessTime); // 前端期望的字段名
            stats.put("completedCount", completedOrderCount);
            stats.put("completionRate", Math.round(completionRate * 100.0) / 100.0);
            stats.put("date", today);
            
            log.info("窗口今日统计完成: {}", stats);
            return stats;
        } catch (Exception e) {
            log.error("获取窗口今日统计失败，窗口ID: {}", windowId, e);
            throw new RuntimeException("获取窗口统计失败：" + e.getMessage());
        }
    }
    
    /**
     * 获取窗口订单状态统计
     */
    @Override
    public Map<String, Object> getWindowOrderStatusCount(Long windowId) {
        try {
            log.info("获取窗口订单状态统计，窗口ID: {}", windowId);
            
            Map<String, Object> statusCount = new HashMap<>();
            
            // 基础查询参数
            Map<String, Object> baseParams = new HashMap<>();
            baseParams.put("windowId", windowId);
            
            // 查询各状态订单数量
            String[] statuses = {"pending", "processing", "completed", "cancelled", "refund_requested"};
            int total = 0;
            
            for (String status : statuses) {
                baseParams.put("status", status);
                IPage<Map<String, Object>> statusOrders = getOrderPage(1, 1, baseParams);
                int count = (int) statusOrders.getTotal();
                
                switch (status) {
                    case "pending":
                        statusCount.put("pending", count);
                        break;
                    case "processing":
                        statusCount.put("processing", count);
                        break;
                    case "completed":
                        statusCount.put("completed", count);
                        break;
                    case "cancelled":
                        statusCount.put("cancelled", count);
                        break;
                    case "refund_requested":
                        statusCount.put("refundRequested", count);
                        break;
                }
                
                if (!status.equals("cancelled")) {
                    total += count;
                }
                
                // 移除status参数，为下次查询准备
                baseParams.remove("status");
            }
            
            statusCount.put("total", total);
            
            log.info("窗口订单状态统计完成: {}", statusCount);
            return statusCount;
        } catch (Exception e) {
            log.error("获取窗口订单状态统计失败，窗口ID: {}", windowId, e);
            throw new RuntimeException("获取订单状态统计失败：" + e.getMessage());
        }
    }
    
    /**
     * 接受订单（窗口管理员操作）
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean acceptOrder(Long orderId, Long windowId, String remark, Integer estimatedTime) {
        try {
            log.info("接受订单，订单ID: {}，窗口ID: {}，预计时间: {}分钟", orderId, windowId, estimatedTime);
            
            // 查询订单
            Order order = orderMapper.selectById(orderId);
            if (order == null) {
                throw new RuntimeException("订单不存在");
            }
            
            // 优化状态检查逻辑
            if ("preparing".equals(order.getStatus())) {
                // 如果订单已经是preparing状态，说明已经被接单，直接返回成功
                log.info("订单{}已经是preparing状态，无需重复接单", orderId);
                return true;
            }
            
            // 检查订单状态 - 修改为允许已支付的订单被接单
                if (!("paid".equals(order.getStatus()) || "pending_payment".equals(order.getStatus()))) {
                throw new RuntimeException("订单状态不允许接单，当前状态：" + order.getStatus());
            }
            
            // 更新订单状态为制作中
            order.setStatus("preparing");
            order.setWindowId(windowId);
            if (StringUtils.hasText(remark)) {
                String existingRemark = order.getRemark();
                order.setRemark(StringUtils.hasText(existingRemark) ? 
                        existingRemark + "\n接单备注：" + remark : "接单备注：" + remark);
            }
            // 若为未支付即接单，补充说明，便于后续追踪
            if ("pending_payment".equals(order.getStatus())) {
                String existingRemark = order.getRemark();
                String extra = "（未支付即接单）";
                if (!StringUtils.hasText(existingRemark) || !existingRemark.contains(extra)) {
                    order.setRemark((StringUtils.hasText(existingRemark) ? existingRemark + "\n" : "") + extra);
                }
            }
            // 设置预计制作时间
            if (estimatedTime != null && estimatedTime > 0) {
                order.setEstimatedTime(estimatedTime);
            }
            order.setUpdatedAt(LocalDateTime.now());
            
            int result = orderMapper.updateById(order);
            
            if (result > 0) {
                log.info("接单成功，订单ID: {}", orderId);
            } else {
                log.error("接单失败，订单ID: {}", orderId);
            }
            
            return result > 0;
        } catch (Exception e) {
            log.error("接单失败，订单ID: {}", orderId, e);
            throw new RuntimeException("接单失败：" + e.getMessage());
        }
    }
    
    /**
     * 拒绝订单（窗口管理员操作）
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean rejectOrder(Long orderId, String reason, String remark) {
        try {
            log.info("拒绝订单，订单ID: {}，原因: {}", orderId, reason);
            
            // 查询订单
            Order order = orderMapper.selectById(orderId);
            if (order == null) {
                throw new RuntimeException("订单不存在");
            }
            
            // 检查订单状态 - 修改为允许已支付的订单被拒单
            if (!"paid".equals(order.getStatus())) {
                throw new RuntimeException("订单状态不允许拒单，当前状态：" + order.getStatus());
            }
            
            // 更新订单状态为已取消
            order.setStatus("cancelled");
            // 如果数据库有cancelReason字段，可以设置
            // order.setCancelReason(reason);
            if (StringUtils.hasText(remark)) {
                String existingRemark = order.getRemark();
                String newRemark = "拒单原因：" + reason + (StringUtils.hasText(remark) ? "，备注：" + remark : "");
                order.setRemark(StringUtils.hasText(existingRemark) ? 
                        existingRemark + "\n" + newRemark : newRemark);
            }
            order.setCancelledAt(LocalDateTime.now());
            order.setUpdatedAt(LocalDateTime.now());
            
            int result = orderMapper.updateById(order);
            
            // 如果订单已支付，需要处理退款
            if (result > 0 && "paid".equals(order.getPaymentStatus())) {
                refundOrder(orderId, order.getActualAmount(), reason, "拒单自动退款");
            }
            
            if (result > 0) {
                log.info("拒单成功，订单ID: {}", orderId);
            } else {
                log.error("拒单失败，订单ID: {}", orderId);
            }
            
            return result > 0;
        } catch (Exception e) {
            log.error("拒单失败，订单ID: {}", orderId, e);
            throw new RuntimeException("拒单失败：" + e.getMessage());
        }
    }
    
    /**
     * 完成订单（窗口管理员操作）
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean completeOrder(Long orderId, String remark) {
        try {
            log.info("完成订单，订单ID: {}", orderId);
            
            // 查询订单
            Order order = orderMapper.selectById(orderId);
            if (order == null) {
                throw new RuntimeException("订单不存在");
            }
            
            // 检查订单状态 - 允许制作中的订单被完成
            if (!"preparing".equals(order.getStatus()) && !"ready".equals(order.getStatus())) {
                throw new RuntimeException("订单状态不允许完成，当前状态：" + order.getStatus());
            }
            
            // 更新订单状态为已完成
            order.setStatus("completed");
            if (StringUtils.hasText(remark)) {
                String existingRemark = order.getRemark();
                order.setRemark(StringUtils.hasText(existingRemark) ? 
                        existingRemark + "\n完成备注：" + remark : "完成备注：" + remark);
            }
            order.setCompletedAt(LocalDateTime.now());
            order.setUpdatedAt(LocalDateTime.now());
            
            int result = orderMapper.updateById(order);
            
            if (result > 0) {
                log.info("订单完成成功，订单ID: {}", orderId);
            } else {
                log.error("订单完成失败，订单ID: {}", orderId);
            }
            
            return result > 0;
        } catch (Exception e) {
            log.error("完成订单失败，订单ID: {}", orderId, e);
            throw new RuntimeException("完成订单失败：" + e.getMessage());
        }
    }
    
    /**
     * 获取退款申请列表
     */
    @Override
    public IPage<Map<String, Object>> getRefundRequests(Integer page, Integer limit, Map<String, Object> params) {
        try {
            log.info("获取退款申请列表，参数: {}", params);
            
            // 添加退款申请状态筛选
            Map<String, Object> queryParams = new HashMap<>(params);
            queryParams.put("status", "refund_requested");
            
            IPage<Map<String, Object>> result = getOrderPage(page, limit, queryParams);
            
            log.info("获取退款申请列表完成，总数: {}", result.getTotal());
            return result;
        } catch (Exception e) {
            log.error("获取退款申请列表失败", e);
            throw new RuntimeException("获取退款申请列表失败：" + e.getMessage());
        }
    }
    
    /**
     * 处理退款申请
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean handleRefundRequest(Long orderId, String action, String reason, String remark) {
        try {
            log.info("处理退款申请，订单ID: {}，操作: {}，原因: {}", orderId, action, reason);
            
            // 查询订单
            Order order = orderMapper.selectById(orderId);
            if (order == null) {
                throw new RuntimeException("订单不存在");
            }
            
            // 检查订单状态
            if (!"refund_requested".equals(order.getStatus())) {
                throw new RuntimeException("订单状态不是退款申请，无法处理");
            }
            
            if ("approve".equals(action)) {
                // 同意退款
                boolean refundSuccess = refundOrder(orderId, order.getActualAmount(), reason, remark);
                if (refundSuccess) {
                    order.setStatus("refunded");
                    order.setPaymentStatus("refunded");
                } else {
                    throw new RuntimeException("退款处理失败");
                }
            } else if ("reject".equals(action)) {
                // 拒绝退款，恢复到原状态
                order.setStatus("completed"); // 或者根据业务逻辑设置为其他状态
            } else {
                throw new RuntimeException("无效的处理操作：" + action);
            }
            
            if (StringUtils.hasText(remark)) {
                String existingRemark = order.getRemark();
                String newRemark = "退款处理：" + action + "，原因：" + reason + 
                        (StringUtils.hasText(remark) ? "，备注：" + remark : "");
                order.setRemark(StringUtils.hasText(existingRemark) ? 
                        existingRemark + "\n" + newRemark : newRemark);
            }
            order.setUpdatedAt(LocalDateTime.now());
            
            int result = orderMapper.updateById(order);
            
            if (result > 0) {
                log.info("退款申请处理成功，订单ID: {}，操作: {}", orderId, action);
            } else {
                log.error("退款申请处理失败，订单ID: {}", orderId);
            }
            
            return result > 0;
        } catch (Exception e) {
            log.error("处理退款申请失败，订单ID: {}", orderId, e);
            throw new RuntimeException("处理退款申请失败：" + e.getMessage());
        }
    }
    
    // ==================== 新增搜索、监听和打印功能实现 ====================
    
    @Override
    public List<Map<String, Object>> advancedSearchOrders(String keyword, String filterType, String filterValue,
                                                          Long windowId, String dateStart, String dateEnd,
                                                          BigDecimal priceMin, BigDecimal priceMax, String sortBy) {
        try {
            log.info("高级搜索订单，关键词: {}, 筛选类型: {}, 筛选值: {}", keyword, filterType, filterValue);
            
            return orderMapper.advancedSearchOrders(keyword, filterType, filterValue, windowId,
                    dateStart, dateEnd, priceMin, priceMax, sortBy);
        } catch (Exception e) {
            log.error("高级搜索订单失败", e);
            throw new RuntimeException("高级搜索订单失败：" + e.getMessage());
        }
    }
    
    @Override
    public List<Map<String, Object>> getOrderStatusChanges(String lastUpdateTimeStr, Long windowId, Long restaurantId) {
        try {
            LocalDateTime lastUpdateTime;
            if (StringUtils.hasText(lastUpdateTimeStr)) {
                lastUpdateTime = LocalDateTime.parse(lastUpdateTimeStr, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            } else {
                // 如果没有提供时间，则默认获取最近5分钟的变更
                lastUpdateTime = LocalDateTime.now().minusMinutes(5);
            }
            
            return orderMapper.getOrderStatusChanges(lastUpdateTime, windowId, restaurantId);
        } catch (Exception e) {
            log.error("获取订单状态变更失败", e);
            throw new RuntimeException("获取订单状态变更失败：" + e.getMessage());
        }
    }
    
    @Override
    public List<Map<String, Object>> getNewOrders(String lastCheckTimeStr, Long windowId, Long restaurantId) {
        try {
            LocalDateTime lastCheckTime;
            if (StringUtils.hasText(lastCheckTimeStr)) {
                lastCheckTime = LocalDateTime.parse(lastCheckTimeStr, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            } else {
                // 如果没有提供时间，则默认获取最近5分钟的新订单
                lastCheckTime = LocalDateTime.now().minusMinutes(5);
            }
            
            List<Map<String, Object>> newOrders = orderMapper.getNewOrders(lastCheckTime, windowId, restaurantId);
            log.info("获取到 {} 个新订单", newOrders.size());
            
            return newOrders;
        } catch (Exception e) {
            log.error("获取新订单失败", e);
            throw new RuntimeException("获取新订单失败：" + e.getMessage());
        }
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateOrderStatusWithTime(Long orderId, String status, String remark, Integer estimatedTime) {
        if (orderId == null) {
            throw new RuntimeException("订单ID不能为空");
        }
        if (!StringUtils.hasText(status)) {
            throw new RuntimeException("订单状态不能为空");
        }
        
        try {
            log.info("更新订单状态，订单ID: {}, 状态: {}, 备注: {}", orderId, status, remark);
            
            int result = orderMapper.updateOrderStatusWithTime(orderId, status, remark, estimatedTime);
            return result > 0;
        } catch (Exception e) {
            log.error("更新订单状态失败，订单ID: {}", orderId, e);
            throw new RuntimeException("更新订单状态失败：" + e.getMessage());
        }
    }
    
    @Override
    public List<String> getSearchSuggestions(String type, String keyword) {
        if (!StringUtils.hasText(type) || !StringUtils.hasText(keyword)) {
            return new ArrayList<>();
        }
        
        try {
            return orderMapper.getSearchSuggestions(type, keyword);
        } catch (Exception e) {
            log.error("获取搜索建议失败", e);
            return new ArrayList<>();
        }
    }
    
    @Override
    public Integer countOrdersByCondition(String status, Long windowId, Long restaurantId, String dateStart, String dateEnd) {
        try {
            return orderMapper.countOrdersByCondition(status, windowId, restaurantId, dateStart, dateEnd);
        } catch (Exception e) {
            log.error("统计订单数量失败", e);
            throw new RuntimeException("统计订单数量失败：" + e.getMessage());
        }
    }
    
    @Override
    public Map<String, Object> getOrderPrintData(Long orderId) {
        if (orderId == null) {
            throw new RuntimeException("订单ID不能为空");
        }
        
        try {
            // 获取订单详情（包含所有相关信息）
            Map<String, Object> orderDetail = getOrderDetail(orderId);
            
            // 添加打印时间戳
            orderDetail.put("printTime", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            
            // 计算菜品总数量
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> items = (List<Map<String, Object>>) orderDetail.get("items");
            if (items != null) {
                int totalQuantity = items.stream()
                        .mapToInt(item -> (Integer) item.getOrDefault("quantity", 0))
                        .sum();
                orderDetail.put("totalQuantity", totalQuantity);
            }
            
            // 格式化金额显示
            if (orderDetail.containsKey("total_amount")) {
                BigDecimal totalAmount = (BigDecimal) orderDetail.get("total_amount");
                orderDetail.put("totalAmountStr", String.format("%.2f", totalAmount));
            }
            
            if (orderDetail.containsKey("actual_amount")) {
                BigDecimal actualAmount = (BigDecimal) orderDetail.get("actual_amount");
                orderDetail.put("actualAmountStr", String.format("%.2f", actualAmount));
            }
            
            log.info("获取订单打印数据成功，订单ID: {}", orderId);
            return orderDetail;
        } catch (Exception e) {
            log.error("获取订单打印数据失败，订单ID: {}", orderId, e);
            throw new RuntimeException("获取订单打印数据失败：" + e.getMessage());
        }
    }
    
    @Override
    public List<Map<String, Object>> getBatchOrderPrintData(List<Long> orderIds) {
        if (orderIds == null || orderIds.isEmpty()) {
            throw new RuntimeException("订单ID列表不能为空");
        }
        
        try {
            List<Map<String, Object>> printDataList = new ArrayList<>();
            
            for (Long orderId : orderIds) {
                try {
                    Map<String, Object> printData = getOrderPrintData(orderId);
                    printDataList.add(printData);
                } catch (Exception e) {
                    log.warn("获取订单 {} 的打印数据失败: {}", orderId, e.getMessage());
                    // 继续处理其他订单，不中断整个流程
                }
            }
            
            log.info("批量获取订单打印数据成功，共 {} 个订单", printDataList.size());
            return printDataList;
        } catch (Exception e) {
            log.error("批量获取订单打印数据失败", e);
            throw new RuntimeException("批量获取订单打印数据失败：" + e.getMessage());
        }
    }
    
    /**
     * 检查订单是否符合自动接单条件
     * @param order 订单对象
     * @return 是否符合条件
     */
    private boolean isOrderEligibleForAutoAccept(Order order) {
        if (order == null) {
            return false;
        }
        
        // 条件1：订单必须已分配窗口
        if (order.getWindowId() == null) {
            log.debug("订单{}未分配窗口，不符合自动接单条件", order.getId());
            return false;
        }
        
        // 条件2：订单状态必须是可接单状态
        String status = order.getStatus();
        if (!"pending".equalsIgnoreCase(status) && !"paid".equalsIgnoreCase(status) 
            && !"confirmed".equalsIgnoreCase(status)) {
            log.debug("订单{}状态为{}，不符合自动接单条件", order.getId(), status);
            return false;
        }
        
        // 条件3：支付状态必须是已支付
        String paymentStatus = order.getPaymentStatus();
        if (!"paid".equalsIgnoreCase(paymentStatus) && !"success".equalsIgnoreCase(paymentStatus)) {
            log.debug("订单{}支付状态为{}，不符合自动接单条件", order.getId(), paymentStatus);
            return false;
        }
        
        // 条件4：订单金额必须大于0
        if (order.getTotalAmount() == null || order.getTotalAmount().compareTo(BigDecimal.ZERO) <= 0) {
            log.debug("订单{}金额无效，不符合自动接单条件", order.getId());
            return false;
        }
        
        log.debug("订单{}符合自动接单条件检查", order.getId());
        return true;
    }
    
    /**
     * 批量触发自动接单检查（用于系统恢复或补偿处理）
     * @param windowId 窗口ID，为空时检查所有窗口
     */
    public void batchTriggerAutoAcceptCheck(Long windowId) {
        try {
            List<Order> eligibleOrders;
            if (windowId != null) {
                // 查询指定窗口的符合条件订单
                eligibleOrders = orderMapper.selectEligibleOrdersForAutoAccept(windowId);
                log.info("开始批量触发窗口{}的自动接单检查，待检查订单数: {}", windowId, eligibleOrders.size());
            } else {
                // 查询所有符合条件的订单
                eligibleOrders = orderMapper.selectAllEligibleOrdersForAutoAccept();
                log.info("开始批量触发所有窗口的自动接单检查，待检查订单数: {}", eligibleOrders.size());
            }
            
            int triggeredCount = 0;
            for (Order order : eligibleOrders) {
                if (isOrderEligibleForAutoAccept(order)) {
                    try {
                        autoAcceptOrderService.handleNewOrder(order.getId());
                        triggeredCount++;
                    } catch (Exception e) {
                        log.warn("批量触发自动接单失败，订单ID: {}", order.getId(), e);
                    }
                }
            }
            
            log.info("批量触发自动接单检查完成，成功触发: {}个订单", triggeredCount);
        } catch (Exception e) {
            log.error("批量触发自动接单检查失败", e);
        }
    }
} 