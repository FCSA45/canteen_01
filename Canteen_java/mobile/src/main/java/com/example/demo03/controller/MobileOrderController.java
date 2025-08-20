package com.example.demo03.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.demo03.entity.Order;
import com.example.demo03.service.OrderService;
import com.example.demo03.service.WindowOrderService;
import com.result.Result;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 移动端订单管理控制器
 */
@RestController
@RequestMapping("/api/mobile/orders")
@CrossOrigin(origins = "*")
public class MobileOrderController {
    
    @Autowired
    private OrderService orderService;
    
    @Autowired
    private WindowOrderService windowOrderService;
    
    /**
     * 获取订单列表（分页）
     * @param page 页码
     * @param limit 每页数量
     * @param status 订单状态（可选）
     * @param paymentStatus 支付状态（可选）
     * @param userId 用户ID（可选）
     * @param windowId 窗口ID（可选）
     * @param restaurantId 餐厅ID（可选）
     * @param keyword 搜索关键词（可选）
     * @param mealType 就餐方式（可选）
     * @param paymentMethod 支付方式（可选）
     * @param startDate 开始日期（可选）
     * @param endDate 结束日期（可选）
     * @param amountMin 最小金额（可选）
     * @param amountMax 最大金额（可选）
     * @return 订单列表
     */
    @GetMapping
    public Result<Map<String, Object>> getOrderList(
            @RequestParam(value = "page", defaultValue = "1") Integer page,
            @RequestParam(value = "limit", defaultValue = "20") Integer limit,
            @RequestParam(value = "status", required = false) String status,
            @RequestParam(value = "paymentStatus", required = false) String paymentStatus,
            @RequestParam(value = "userId", required = false) Long userId,
            @RequestParam(value = "windowId", required = false) Long windowId,
            @RequestParam(value = "restaurantId", required = false) Long restaurantId,
            @RequestParam(value = "keyword", required = false) String keyword,
            @RequestParam(value = "mealType", required = false) String mealType,
            @RequestParam(value = "paymentMethod", required = false) String paymentMethod,
            @RequestParam(value = "startDate", required = false) String startDate,
            @RequestParam(value = "endDate", required = false) String endDate,
            @RequestParam(value = "amountMin", required = false) BigDecimal amountMin,
            @RequestParam(value = "amountMax", required = false) BigDecimal amountMax) {
        try {
            Map<String, Object> params = new HashMap<>();
            if (status != null) params.put("status", status);
            if (paymentStatus != null) params.put("paymentStatus", paymentStatus);
            if (userId != null) params.put("userId", userId);
            if (windowId != null) params.put("windowId", windowId);
            if (restaurantId != null) params.put("restaurantId", restaurantId);
            if (keyword != null) params.put("keyword", keyword);
            if (mealType != null) params.put("mealType", mealType);
            if (paymentMethod != null) params.put("paymentMethod", paymentMethod);
            if (startDate != null) params.put("startDate", startDate);
            if (endDate != null) params.put("endDate", endDate);
            if (amountMin != null) params.put("amountMin", amountMin);
            if (amountMax != null) params.put("amountMax", amountMax);
            
            IPage<Map<String, Object>> pageResult = orderService.getOrderPage(page, limit, params);
            
            Map<String, Object> data = new HashMap<>();
            data.put("list", pageResult.getRecords());
            data.put("total", pageResult.getTotal());
            data.put("page", page);
            data.put("limit", limit);
            
            return Result.success(data, "获取订单列表成功");
        } catch (Exception e) {
            return Result.error("获取订单列表失败：" + e.getMessage());
        }
    }
    
    /**
     * 根据ID获取订单详情
     * @param id 订单ID
     * @return 订单详情
     */
    @GetMapping("/{id}")
    public Result<Map<String, Object>> getOrderDetail(@PathVariable("id") Long id) {
        try {
            Map<String, Object> order = orderService.getOrderDetail(id);
            return Result.success(order, "获取订单详情成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 根据订单号获取订单信息
     * @param orderNo 订单号
     * @return 订单信息
     */
    @GetMapping("/order-no/{orderNo}")
    public Result<Order> getOrderByNo(@PathVariable("orderNo") String orderNo) {
        try {
            Order order = orderService.getByOrderNo(orderNo);
            return Result.success(order, "获取订单信息成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 根据用户ID获取订单列表
     * @param userId 用户ID
     * @return 订单列表
     */
    @GetMapping("/user/{userId}")
    public Result<List<Order>> getOrdersByUserId(@PathVariable("userId") Long userId) {
        try {
            List<Order> orders = orderService.getByUserId(userId);
            return Result.success(orders, "获取用户订单列表成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 根据窗口ID获取订单列表
     * @param windowId 窗口ID
     * @return 订单列表
     */
    @GetMapping("/window/{windowId}")
    public Result<List<Order>> getOrdersByWindowId(@PathVariable("windowId") Long windowId) {
        try {
            List<Order> orders = orderService.getByWindowId(windowId);
            return Result.success(orders, "获取窗口订单列表成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 根据餐厅ID获取订单列表
     * @param restaurantId 餐厅ID
     * @return 订单列表
     */
    @GetMapping("/restaurant/{restaurantId}")
    public Result<List<Order>> getOrdersByRestaurantId(@PathVariable("restaurantId") Long restaurantId) {
        try {
            List<Order> orders = orderService.getByRestaurantId(restaurantId);
            return Result.success(orders, "获取餐厅订单列表成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 创建订单
     * @param order 订单信息
     * @return 创建结果
     */
    @PostMapping
    public Result<Order> createOrder(@Valid @RequestBody Order order) {
        try {
            Order createdOrder = orderService.createOrder(order);
            
            // 触发新订单WebSocket推送
            triggerNewOrderNotification(createdOrder.getId());
            
            return Result.success(createdOrder, "创建订单成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 更新订单信息
     * @param id 订单ID
     * @param order 更新数据
     * @return 更新结果
     */
    @PutMapping("/{id}")
    public Result<Order> updateOrder(
            @PathVariable("id") Long id,
            @RequestBody Order order) {
        try {
            Order updatedOrder = orderService.updateOrder(id, order);
            return Result.success(updatedOrder, "更新订单成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 删除订单
     * @param id 订单ID
     * @return 删除结果
     */
    @DeleteMapping("/{id}")
    public Result<String> deleteOrder(@PathVariable("id") Long id) {
        try {
            boolean success = orderService.deleteOrder(id);
            if (success) {
                return Result.success("删除订单成功");
            } else {
                return Result.error("删除订单失败");
            }
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 批量删除订单
     * @param orderIds 订单ID列表
     * @return 删除结果
     */
    @DeleteMapping("/batch")
    public Result<String> batchDeleteOrders(@RequestBody List<Long> orderIds) {
        try {
            boolean success = orderService.batchDeleteOrders(orderIds);
            if (success) {
                return Result.success("批量删除订单成功");
            } else {
                return Result.error("批量删除订单失败");
            }
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 更新订单状态
     * @param id 订单ID
     * @param request 状态更新请求
     * @return 更新结果
     */
    @PutMapping("/{id}/status")
    public Result<Map<String, Object>> updateOrderStatus(
            @PathVariable("id") Long id,
            @RequestBody Map<String, Object> request) {
        try {
            String status = (String) request.get("status");
            String remark = (String) request.get("remark");
            
            boolean success = orderService.updateOrderStatus(id, status, remark);
            
            if (success) {
                Map<String, Object> data = new HashMap<>();
                data.put("id", id);
                data.put("status", status);
                
                return Result.success(data, "订单状态更新成功");
            } else {
                return Result.error("订单状态更新失败");
            }
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 批量更新订单状态
     * @param request 批量状态更新请求
     * @return 更新结果
     */
    @PutMapping("/batch-status")
    public Result<Map<String, Object>> batchUpdateStatus(@RequestBody Map<String, Object> request) {
        try {
            @SuppressWarnings("unchecked")
            List<Long> orderIds = (List<Long>) request.get("orderIds");
            String status = (String) request.get("status");
            String remark = (String) request.get("remark");
            
            int updatedCount = orderService.batchUpdateStatus(orderIds, status, remark);
            
            Map<String, Object> data = new HashMap<>();
            data.put("updatedCount", updatedCount);
            data.put("status", status);
            
            return Result.success(data, "批量更新订单状态成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 更新支付状态
     * @param id 订单ID
     * @param request 支付状态更新请求
     * @return 更新结果
     */
    @PutMapping("/{id}/payment-status")
    public Result<String> updatePaymentStatus(
            @PathVariable("id") Long id,
            @RequestBody Map<String, Object> request) {
        try {
            String paymentStatus = (String) request.get("paymentStatus");
            
            boolean success = orderService.updatePaymentStatus(id, paymentStatus);
            if (success) {
                return Result.success("支付状态更新成功");
            } else {
                return Result.error("支付状态更新失败");
            }
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 取消订单
     * @param id 订单ID
     * @param request 取消订单请求
     * @return 取消结果
     */
    @PutMapping("/{id}/cancel")
    public Result<Map<String, Object>> cancelOrder(
            @PathVariable("id") Long id,
            @RequestBody Map<String, Object> request) {
        try {
            String reason = (String) request.get("reason");
            String remark = (String) request.get("remark");
            Boolean refund = (Boolean) request.getOrDefault("refund", true);
            
            boolean success = orderService.cancelOrder(id, reason, remark, refund);
            
            if (success) {
                Map<String, Object> data = new HashMap<>();
                data.put("id", id);
                data.put("status", "cancelled");
                data.put("cancelReason", reason);
                
                return Result.success(data, "订单取消成功");
            } else {
                return Result.error("订单取消失败");
            }
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 处理退款
     * @param id 订单ID
     * @param request 退款请求
     * @return 退款结果
     */
    @PostMapping("/{id}/refund")
    public Result<Map<String, Object>> refundOrder(
            @PathVariable("id") Long id,
            @RequestBody Map<String, Object> request) {
        try {
            BigDecimal amount = new BigDecimal(request.get("amount").toString());
            String reason = (String) request.get("reason");
            String description = (String) request.get("description");
            
            boolean success = orderService.refundOrder(id, amount, reason, description);
            
            if (success) {
                Map<String, Object> data = new HashMap<>();
                data.put("id", id);
                data.put("refundAmount", amount);
                data.put("refundReason", reason);
                data.put("status", "refunded");
                
                return Result.success(data, "退款处理成功");
            } else {
                return Result.error("退款处理失败");
            }
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 获取仪表盘统计数据
     * @param restaurantId 餐厅ID（可选）
     * @return 统计数据
     */
    @GetMapping("/dashboard-stats")
    public Result<Map<String, Object>> getDashboardStats(
            @RequestParam(value = "restaurantId", required = false) Long restaurantId) {
        try {
            Map<String, Object> stats = orderService.getDashboardStats(restaurantId);
            return Result.success(stats, "获取仪表盘统计成功");
        } catch (Exception e) {
            return Result.error("获取统计数据失败：" + e.getMessage());
        }
    }
    
    /**
     * 获取订单统计数据
     * @param restaurantId 餐厅ID（可选）
     * @param windowId 窗口ID（可选）
     * @param dateStart 开始日期（可选）
     * @param dateEnd 结束日期（可选）
     * @return 统计数据
     */
    @GetMapping("/statistics")
    public Result<Map<String, Object>> getOrderStatistics(
            @RequestParam(value = "restaurantId", required = false) Long restaurantId,
            @RequestParam(value = "windowId", required = false) Long windowId,
            @RequestParam(value = "dateStart", required = false) String dateStart,
            @RequestParam(value = "dateEnd", required = false) String dateEnd) {
        try {
            Map<String, Object> params = new HashMap<>();
            if (restaurantId != null) params.put("restaurantId", restaurantId);
            if (windowId != null) params.put("windowId", windowId);
            if (dateStart != null) params.put("dateStart", dateStart);
            if (dateEnd != null) params.put("dateEnd", dateEnd);
            
            Map<String, Object> statistics = orderService.getOrderStatistics(params);
            return Result.success(statistics, "获取订单统计成功");
        } catch (Exception e) {
            return Result.error("获取订单统计失败：" + e.getMessage());
        }
    }
    
    /**
     * 获取订单趋势数据
     * @param period 统计周期（可选）
     * @param dateStart 开始日期（可选）
     * @param dateEnd 结束日期（可选）
     * @param restaurantId 餐厅ID（可选）
     * @return 趋势数据
     */
    @GetMapping("/trends")
    public Result<Map<String, Object>> getOrderTrends(
            @RequestParam(value = "period", required = false) String period,
            @RequestParam(value = "dateStart", required = false) String dateStart,
            @RequestParam(value = "dateEnd", required = false) String dateEnd,
            @RequestParam(value = "restaurantId", required = false) Long restaurantId) {
        try {
            Map<String, Object> params = new HashMap<>();
            params.put("period", period != null ? period : "week");
            if (dateStart != null) params.put("dateStart", dateStart);
            if (dateEnd != null) params.put("dateEnd", dateEnd);
            if (restaurantId != null) params.put("restaurantId", restaurantId);
            
            Map<String, Object> trends = orderService.getOrderTrends(params);
            return Result.success(trends, "获取订单趋势成功");
        } catch (Exception e) {
            return Result.error("获取订单趋势失败：" + e.getMessage());
        }
    }
    
    /**
     * 获取热门菜品数据
     * @param limit 数量限制（可选）
     * @param dateStart 开始日期（可选）
     * @param dateEnd 结束日期（可选）
     * @param restaurantId 餐厅ID（可选）
     * @return 热门菜品
     */
    @GetMapping("/hot-dishes")
    public Result<Map<String, Object>> getHotDishes(
            @RequestParam(value = "limit", required = false) Integer limit,
            @RequestParam(value = "dateStart", required = false) String dateStart,
            @RequestParam(value = "dateEnd", required = false) String dateEnd,
            @RequestParam(value = "restaurantId", required = false) Long restaurantId) {
        try {
            Map<String, Object> params = new HashMap<>();
            params.put("limit", limit != null ? limit : 10);
            if (dateStart != null) params.put("dateStart", dateStart);
            if (dateEnd != null) params.put("dateEnd", dateEnd);
            if (restaurantId != null) params.put("restaurantId", restaurantId);
            
            Map<String, Object> hotDishes = orderService.getHotDishes(params);
            return Result.success(hotDishes, "获取热门菜品成功");
        } catch (Exception e) {
            return Result.error("获取热门菜品失败：" + e.getMessage());
        }
    }
    
    /**
     * 获取分时段统计数据
     * @param date 日期（可选）
     * @param restaurantId 餐厅ID（可选）
     * @param windowId 窗口ID（可选）
     * @return 分时段数据
     */
    @GetMapping("/hourly-stats")
    public Result<Map<String, Object>> getHourlyStats(
            @RequestParam(value = "date", required = false) String date,
            @RequestParam(value = "restaurantId", required = false) Long restaurantId,
            @RequestParam(value = "windowId", required = false) Long windowId) {
        try {
            Map<String, Object> params = new HashMap<>();
            if (date != null) params.put("date", date);
            if (restaurantId != null) params.put("restaurantId", restaurantId);
            if (windowId != null) params.put("windowId", windowId);
            
            Map<String, Object> hourlyStats = orderService.getHourlyStats(params);
            return Result.success(hourlyStats, "获取分时段统计成功");
        } catch (Exception e) {
            return Result.error("获取分时段统计失败：" + e.getMessage());
        }
    }
    
    /**
     * 获取营业额趋势
     * @param days 天数（可选）
     * @param restaurantId 餐厅ID（可选）
     * @return 趋势数据
     */
    @GetMapping("/revenue-trend")
    public Result<List<Map<String, Object>>> getRevenueTrend(
            @RequestParam(value = "days", required = false) Integer days,
            @RequestParam(value = "restaurantId", required = false) Long restaurantId) {
        try {
            List<Map<String, Object>> trends = orderService.getRevenueTrend(days, restaurantId);
            return Result.success(trends, "获取营业额趋势成功");
        } catch (Exception e) {
            return Result.error("获取营业额趋势失败：" + e.getMessage());
        }
    }
    
    /**
     * 获取订单备注列表
     * @param id 订单ID
     * @return 备注列表
     */
    @GetMapping("/{id}/notes")
    public Result<List<Map<String, Object>>> getOrderNotes(@PathVariable("id") Long id) {
        try {
            List<Map<String, Object>> notes = orderService.getOrderNotes(id);
            return Result.success(notes, "获取订单备注成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 添加订单备注
     * @param id 订单ID
     * @param request 备注请求
     * @return 添加结果
     */
    @PostMapping("/{id}/notes")
    public Result<Map<String, Object>> addOrderNote(
            @PathVariable("id") Long id,
            @RequestBody Map<String, Object> request) {
        try {
            String note = (String) request.get("note");
            String type = (String) request.getOrDefault("type", "normal");
            
            boolean success = orderService.addOrderNote(id, note, type);
            
            if (success) {
                Map<String, Object> data = new HashMap<>();
                data.put("orderId", id);
                data.put("note", note);
                data.put("type", type);
                
                return Result.success(data, "添加订单备注成功");
            } else {
                return Result.error("添加订单备注失败");
            }
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 更新订单优先级
     * @param id 订单ID
     * @param request 优先级更新请求
     * @return 更新结果
     */
    @PutMapping("/{id}/priority")
    public Result<Map<String, Object>> updateOrderPriority(
            @PathVariable("id") Long id,
            @RequestBody Map<String, Object> request) {
        try {
            String priority = (String) request.get("priority");
            String reason = (String) request.get("reason");
            
            boolean success = orderService.updateOrderPriority(id, priority, reason);
            
            if (success) {
                Map<String, Object> data = new HashMap<>();
                data.put("id", id);
                data.put("priority", priority);
                
                return Result.success(data, "订单优先级更新成功");
            } else {
                return Result.error("订单优先级更新失败");
            }
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 发送催单提醒
     * @param id 订单ID
     * @return 发送结果
     */
    @PostMapping("/{id}/remind")
    public Result<Map<String, Object>> sendOrderReminder(@PathVariable("id") Long id) {
        try {
            boolean success = orderService.sendOrderReminder(id);
            
            if (success) {
                Map<String, Object> data = new HashMap<>();
                data.put("id", id);
                
                return Result.success(data, "催单提醒发送成功");
            } else {
                return Result.error("催单提醒发送失败");
            }
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 获取用户订单数量统计
     * @param userId 用户ID
     * @param status 订单状态（可选）
     * @return 订单数量
     */
    @GetMapping("/user/{userId}/count")
    public Result<Map<String, Object>> getUserOrderCount(
            @PathVariable("userId") Long userId,
            @RequestParam(value = "status", required = false) String status) {
        try {
            Integer count = orderService.getUserOrderCount(userId, status);
            
            Map<String, Object> data = new HashMap<>();
            data.put("userId", userId);
            data.put("status", status);
            data.put("count", count);
            
            return Result.success(data, "获取用户订单数量成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 生成订单号
     * @return 订单号
     */
    @GetMapping("/generate-order-no")
    public Result<Map<String, Object>> generateOrderNo() {
        try {
            String orderNo = orderService.generateOrderNo();
            
            Map<String, Object> data = new HashMap<>();
            data.put("orderNo", orderNo);
            
            return Result.success(data, "生成订单号成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    // ==================== 移动端窗口管理员专用接口 ====================
    
    /**
     * 根据窗口ID和状态获取订单列表（移动端专用）
     * @param windowId 窗口ID
     * @param status 订单状态
     * @param page 页码
     * @param limit 每页数量
     * @return 订单列表
     */
    @GetMapping("/window/{windowId}/status/{status}")
    public Result<Map<String, Object>> getOrdersByWindowAndStatus(
            @PathVariable("windowId") Long windowId,
            @PathVariable("status") String status,
            @RequestParam(value = "page", defaultValue = "1") Integer page,
            @RequestParam(value = "limit", defaultValue = "20") Integer limit) {
        try {
            // 对于已完成订单，使用WindowOrderService以支持取餐码逻辑
            if ("completed".equals(status)) {
                Result<List<Order>> windowServiceResult = windowOrderService.getCompletedOrders(windowId);
                if (windowServiceResult.getCode() == 200) {
                    List<Order> orders = windowServiceResult.getData();
                    
                    // 分页处理
                    int start = (page - 1) * limit;
                    int end = Math.min(start + limit, orders.size());
                    List<Order> pagedOrders = orders.subList(start, end);
                    
                    Map<String, Object> data = new HashMap<>();
                    data.put("list", pagedOrders);
                    data.put("total", orders.size());
                    data.put("page", page);
                    data.put("limit", limit);
                    
                    return Result.success(data, "获取订单列表成功");
                } else {
                    return Result.error("获取订单列表失败：" + windowServiceResult.getMessage());
                }
            }
            
            // 其他状态使用原有逻辑
            Map<String, Object> params = new HashMap<>();
            params.put("windowId", windowId);
            params.put("status", status);
            
            IPage<Map<String, Object>> pageResult = orderService.getOrderPage(page, limit, params);
            
            Map<String, Object> data = new HashMap<>();
            data.put("list", pageResult.getRecords());
            data.put("total", pageResult.getTotal());
            data.put("page", page);
            data.put("limit", limit);
            
            return Result.success(data, "获取订单列表成功");
        } catch (Exception e) {
            return Result.error("获取订单列表失败：" + e.getMessage());
        }
    }
    
    /**
     * 获取窗口今日统计数据
     * @param windowId 窗口ID
     * @return 统计数据
     */
    @GetMapping("/window/{windowId}/today-stats")
    public Result<Map<String, Object>> getWindowTodayStats(@PathVariable("windowId") Long windowId) {
        try {
            Map<String, Object> stats = orderService.getWindowTodayStats(windowId);
            return Result.success(stats, "获取窗口今日统计成功");
        } catch (Exception e) {
            return Result.error("获取窗口统计失败：" + e.getMessage());
        }
    }
    
    /**
     * 获取窗口订单状态统计
     * @param windowId 窗口ID
     * @return 状态统计
     */
    @GetMapping("/window/{windowId}/status-count")
    public Result<Map<String, Object>> getWindowOrderStatusCount(@PathVariable("windowId") Long windowId) {
        try {
            Map<String, Object> statusCount = orderService.getWindowOrderStatusCount(windowId);
            return Result.success(statusCount, "获取订单状态统计成功");
        } catch (Exception e) {
            return Result.error("获取订单状态统计失败：" + e.getMessage());
        }
    }
    
    /**
     * 接受订单（窗口管理员操作）
     * @param id 订单ID
     * @param request 接单请求
     * @return 处理结果
     */
    @PutMapping("/{id}/accept")
    public Result<Map<String, Object>> acceptOrder(
            @PathVariable("id") Long id,
            @RequestBody Map<String, Object> request) {
        try {
            Long windowId = Long.valueOf(request.get("windowId").toString());
            String remark = (String) request.get("remark");
            Integer estimatedTime = (Integer) request.get("estimatedTime");
            
            boolean success = orderService.acceptOrder(id, windowId, remark, estimatedTime);
            
            if (success) {
                Map<String, Object> data = new HashMap<>();
                data.put("id", id);
                data.put("status", "preparing");
                data.put("windowId", windowId);
                
                return Result.success(data, "接单成功");
            } else {
                return Result.error("接单失败");
            }
        } catch (Exception e) {
            return Result.error("接单失败：" + e.getMessage());
        }
    }
    
    /**
     * 拒绝订单
     * @param id 订单ID
     * @param request 拒单请求
     * @return 处理结果
     */
    @PutMapping("/{id}/reject")
    public Result<Map<String, Object>> rejectOrder(
            @PathVariable("id") Long id,
            @RequestBody Map<String, Object> request) {
        try {
            String reason = (String) request.get("reason");
            String remark = (String) request.get("remark");
            
            boolean success = orderService.rejectOrder(id, reason, remark);
            
            if (success) {
                Map<String, Object> data = new HashMap<>();
                data.put("id", id);
                data.put("status", "cancelled");
                data.put("rejectReason", reason);
                
                return Result.success(data, "拒绝订单成功");
            } else {
                return Result.error("拒绝订单失败");
            }
        } catch (Exception e) {
            return Result.error("拒绝订单失败：" + e.getMessage());
        }
    }
    
    /**
     * 处理退款申请
     * @param id 订单ID
     * @param request 退款处理请求
     * @return 处理结果
     */
    @PutMapping("/{id}/handle-refund")
    public Result<Map<String, Object>> handleRefundRequest(
            @PathVariable("id") Long id,
            @RequestBody Map<String, Object> request) {
        try {
            Boolean approve = (Boolean) request.get("approve");
            String reason = (String) request.get("reason");
            String remark = (String) request.get("remark");
            
            String action = approve ? "approve" : "reject";
            boolean success = orderService.handleRefundRequest(id, action, reason, remark);
            
            if (success) {
                Map<String, Object> data = new HashMap<>();
                data.put("id", id);
                data.put("refundStatus", approve ? "approved" : "rejected");
                data.put("handleReason", reason);
                
                return Result.success(data, approve ? "同意退款成功" : "拒绝退款成功");
            } else {
                return Result.error("退款处理失败");
            }
        } catch (Exception e) {
            return Result.error("退款处理失败：" + e.getMessage());
        }
    }
    
    /**
     * 验证取餐码并完成订单（移动端专用）
     * @param id 订单ID
     * @param windowId 窗口ID
     * @param pickupCode 取餐码
     * @return 验证结果
     */
    @PostMapping("/{id}/verify-pickup")
    public Result<Map<String, Object>> verifyPickupCode(
            @PathVariable("id") Long id,
            @RequestParam("windowId") Long windowId,
            @RequestParam("pickupCode") String pickupCode) {
        try {
            Result<String> windowServiceResult = windowOrderService.verifyPickupCodeAndComplete(id, windowId, pickupCode);
            
            if (windowServiceResult.getCode() == 200) {
                Map<String, Object> data = new HashMap<>();
                data.put("id", id);
                data.put("status", "completed");
                data.put("message", windowServiceResult.getData());
                
                return Result.success(data, "取餐码验证成功");
            } else {
                return Result.error("验证失败：" + windowServiceResult.getMessage());
            }
        } catch (Exception e) {
            return Result.error("验证取餐码失败：" + e.getMessage());
        }
    }
    
    /**
     * 获取退款申请列表
     * @param windowId 窗口ID
     * @param page 页码
     * @param limit 每页数量
     * @return 退款申请列表
     */
    @GetMapping("/window/{windowId}/refund-requests")
    public Result<Map<String, Object>> getRefundRequests(
            @PathVariable("windowId") Long windowId,
            @RequestParam(value = "page", defaultValue = "1") Integer page,
            @RequestParam(value = "limit", defaultValue = "20") Integer limit) {
        try {
            Map<String, Object> params = new HashMap<>();
            params.put("windowId", windowId);
            params.put("status", "refund_requested");
            
            IPage<Map<String, Object>> pageResult = orderService.getRefundRequests(page, limit, params);
            
            Map<String, Object> data = new HashMap<>();
            data.put("list", pageResult.getRecords());
            data.put("total", pageResult.getTotal());
            data.put("page", page);
            data.put("limit", limit);
            
            return Result.success(data, "获取退款申请列表成功");
        } catch (Exception e) {
            return Result.error("获取退款申请列表失败：" + e.getMessage());
        }
    }
    
    /**
     * 搜索订单（移动端专用）
     * @param windowId 窗口ID
     * @param keyword 搜索关键词
     * @param filterType 筛选类型
     * @param filterValue 筛选值
     * @param dateStart 开始日期
     * @param dateEnd 结束日期
     * @param priceMin 最小价格
     * @param priceMax 最大价格
     * @param page 页码
     * @param limit 每页数量
     * @return 搜索结果
     */
    @GetMapping("/window/{windowId}/search")
    public Result<Map<String, Object>> searchOrders(
            @PathVariable("windowId") Long windowId,
            @RequestParam(value = "keyword", required = false) String keyword,
            @RequestParam(value = "filterType", required = false) String filterType,
            @RequestParam(value = "filterValue", required = false) String filterValue,
            @RequestParam(value = "dateStart", required = false) String dateStart,
            @RequestParam(value = "dateEnd", required = false) String dateEnd,
            @RequestParam(value = "priceMin", required = false) BigDecimal priceMin,
            @RequestParam(value = "priceMax", required = false) BigDecimal priceMax,
            @RequestParam(value = "page", defaultValue = "1") Integer page,
            @RequestParam(value = "limit", defaultValue = "20") Integer limit) {
        try {
            Map<String, Object> params = new HashMap<>();
            params.put("windowId", windowId);
            if (keyword != null) params.put("keyword", keyword);
            if (filterType != null) params.put("filterType", filterType);
            if (filterValue != null) params.put("filterValue", filterValue);
            if (dateStart != null) params.put("dateStart", dateStart);
            if (dateEnd != null) params.put("dateEnd", dateEnd);
            if (priceMin != null) params.put("priceMin", priceMin);
            if (priceMax != null) params.put("priceMax", priceMax);
            
            IPage<Map<String, Object>> pageResult = orderService.searchOrders(page, limit, params);
            
            Map<String, Object> data = new HashMap<>();
            data.put("list", pageResult.getRecords());
            data.put("total", pageResult.getTotal());
            data.put("page", page);
            data.put("limit", limit);
            
            return Result.success(data, "搜索订单成功");
        } catch (Exception e) {
            return Result.error("搜索订单失败：" + e.getMessage());
        }
    }
    
    // ==================== 新增搜索、监听和打印功能 ====================
    
    /**
     * 高级搜索订单
     * @param keyword 关键词
     * @param filterType 筛选类型
     * @param filterValue 筛选值
     * @param windowId 窗口ID
     * @param dateStart 开始日期
     * @param dateEnd 结束日期
     * @param priceMin 最小价格
     * @param priceMax 最大价格
     * @param sortBy 排序方式
     * @return 搜索结果
     */
    @GetMapping("/advanced-search")
    public Result<List<Map<String, Object>>> advancedSearchOrders(
            @RequestParam(value = "keyword", required = false) String keyword,
            @RequestParam(value = "filterType", required = false) String filterType,
            @RequestParam(value = "filterValue", required = false) String filterValue,
            @RequestParam(value = "windowId", required = false) Long windowId,
            @RequestParam(value = "dateStart", required = false) String dateStart,
            @RequestParam(value = "dateEnd", required = false) String dateEnd,
            @RequestParam(value = "priceMin", required = false) BigDecimal priceMin,
            @RequestParam(value = "priceMax", required = false) BigDecimal priceMax,
            @RequestParam(value = "sortBy", defaultValue = "time") String sortBy) {
        try {
            List<Map<String, Object>> results = orderService.advancedSearchOrders(
                    keyword, filterType, filterValue, windowId, dateStart, dateEnd, 
                    priceMin, priceMax, sortBy);
            return Result.success(results, "高级搜索订单成功");
        } catch (Exception e) {
            return Result.error("高级搜索订单失败：" + e.getMessage());
        }
    }
    
    /**
     * 获取实时订单状态变更
     * @param lastUpdateTime 上次更新时间
     * @param windowId 窗口ID
     * @param restaurantId 餐厅ID
     * @return 状态变更列表
     */
    @GetMapping("/status-changes")
    public Result<List<Map<String, Object>>> getOrderStatusChanges(
            @RequestParam(value = "lastUpdateTime", required = false) String lastUpdateTime,
            @RequestParam(value = "windowId", required = false) Long windowId,
            @RequestParam(value = "restaurantId", required = false) Long restaurantId) {
        try {
            List<Map<String, Object>> changes = orderService.getOrderStatusChanges(lastUpdateTime, windowId, restaurantId);
            return Result.success(changes, "获取订单状态变更成功");
        } catch (Exception e) {
            return Result.error("获取订单状态变更失败：" + e.getMessage());
        }
    }
    
    /**
     * 获取新订单（用于实时监听）
     * @param lastCheckTime 上次检查时间
     * @param windowId 窗口ID
     * @param restaurantId 餐厅ID
     * @return 新订单列表
     */
    @GetMapping("/new-orders")
    public Result<List<Map<String, Object>>> getNewOrders(
            @RequestParam(value = "lastCheckTime", required = false) String lastCheckTime,
            @RequestParam(value = "windowId", required = false) Long windowId,
            @RequestParam(value = "restaurantId", required = false) Long restaurantId) {
        try {
            List<Map<String, Object>> newOrders = orderService.getNewOrders(lastCheckTime, windowId, restaurantId);
            return Result.success(newOrders, "获取新订单成功");
        } catch (Exception e) {
            return Result.error("获取新订单失败：" + e.getMessage());
        }
    }
    
    /**
     * 更新订单状态并记录时间
     * @param id 订单ID
     * @param request 请求参数
     * @return 更新结果
     */
    @PutMapping("/{id}/status-with-time")
    public Result<String> updateOrderStatusWithTime(
            @PathVariable("id") Long id,
            @RequestBody Map<String, Object> request) {
        try {
            String status = (String) request.get("status");
            String remark = (String) request.get("remark");
            Integer estimatedTime = (Integer) request.get("estimatedTime");
            
            boolean success = orderService.updateOrderStatusWithTime(id, status, remark, estimatedTime);
            
            if (success) {
                // 触发WebSocket推送
                triggerOrderStatusChangeNotification(id, status);
                return Result.success("更新订单状态成功");
            } else {
                return Result.error("更新订单状态失败");
            }
        } catch (Exception e) {
            return Result.error("更新订单状态失败：" + e.getMessage());
        }
    }
    
    /**
     * 获取搜索建议
     * @param type 类型
     * @param keyword 关键词
     * @return 建议列表
     */
    @GetMapping("/search-suggestions")
    public Result<List<String>> getSearchSuggestions(
            @RequestParam("type") String type,
            @RequestParam("keyword") String keyword) {
        try {
            List<String> suggestions = orderService.getSearchSuggestions(type, keyword);
            return Result.success(suggestions, "获取搜索建议成功");
        } catch (Exception e) {
            return Result.error("获取搜索建议失败：" + e.getMessage());
        }
    }
    
    /**
     * 统计订单数量
     * @param status 状态
     * @param windowId 窗口ID
     * @param restaurantId 餐厅ID
     * @param dateStart 开始日期
     * @param dateEnd 结束日期
     * @return 订单数量
     */
    @GetMapping("/count")
    public Result<Integer> countOrdersByCondition(
            @RequestParam(value = "status", required = false) String status,
            @RequestParam(value = "windowId", required = false) Long windowId,
            @RequestParam(value = "restaurantId", required = false) Long restaurantId,
            @RequestParam(value = "dateStart", required = false) String dateStart,
            @RequestParam(value = "dateEnd", required = false) String dateEnd) {
        try {
            Integer count = orderService.countOrdersByCondition(status, windowId, restaurantId, dateStart, dateEnd);
            return Result.success(count, "统计订单数量成功");
        } catch (Exception e) {
            return Result.error("统计订单数量失败：" + e.getMessage());
        }
    }
    
    /**
     * 获取订单打印数据
     * @param id 订单ID
     * @return 打印数据
     */
    @GetMapping("/{id}/print-data")
    public Result<Map<String, Object>> getOrderPrintData(@PathVariable("id") Long id) {
        try {
            Map<String, Object> printData = orderService.getOrderPrintData(id);
            return Result.success(printData, "获取订单打印数据成功");
        } catch (Exception e) {
            return Result.error("获取订单打印数据失败：" + e.getMessage());
        }
    }
    
    /**
     * 批量获取订单打印数据
     * @param request 包含订单ID列表的请求
     * @return 打印数据列表
     */
    @PostMapping("/batch-print-data")
    public Result<List<Map<String, Object>>> getBatchOrderPrintData(@RequestBody Map<String, Object> request) {
        try {
            @SuppressWarnings("unchecked")
            List<Long> orderIds = (List<Long>) request.get("orderIds");
            
            if (orderIds == null || orderIds.isEmpty()) {
                return Result.error("订单ID列表不能为空");
            }
            
            List<Map<String, Object>> printDataList = orderService.getBatchOrderPrintData(orderIds);
            return Result.success(printDataList, "批量获取订单打印数据成功");
        } catch (Exception e) {
            return Result.error("批量获取订单打印数据失败：" + e.getMessage());
        }
    }
    
    // ==================== 私有辅助方法 ====================
    
    /**
     * 触发订单状态变更通知
     * @param orderId 订单ID
     * @param status 新状态
     */
    private void triggerOrderStatusChangeNotification(Long orderId, String status) {
        try {
            // 获取订单详情，用于WebSocket推送
            Map<String, Object> orderDetail = orderService.getOrderDetail(orderId);
            
            // 触发WebSocket推送
            Long windowId = (Long) orderDetail.get("window_id");
            Long restaurantId = (Long) orderDetail.get("restaurant_id");
            Long userId = (Long) orderDetail.get("user_id");
            
            if (windowId != null) {
                com.example.demo03.config.OrderWebSocketHandler.broadcastOrderStatusChange(windowId, orderDetail);
            }
            if (restaurantId != null) {
                com.example.demo03.config.OrderWebSocketHandler.broadcastOrderStatusChangeToRestaurant(restaurantId, orderDetail);
            }
            if (userId != null) {
                com.example.demo03.config.OrderWebSocketHandler.broadcastOrderStatusChangeToUser(userId, orderDetail);
            }
        } catch (Exception e) {
            // 通知发送失败不应该影响主业务流程
            System.err.println("发送订单状态变更通知失败: " + e.getMessage());
        }
    }
    
    /**
     * 触发新订单WebSocket推送
     * @param orderId 订单ID
     */
    private void triggerNewOrderNotification(Long orderId) {
        try {
            // 获取订单详情，用于WebSocket推送
            Map<String, Object> orderDetail = orderService.getOrderDetail(orderId);
            
            // 触发WebSocket推送
            Long windowId = (Long) orderDetail.get("window_id");
            Long restaurantId = (Long) orderDetail.get("restaurant_id");
            
            if (windowId != null) {
                com.example.demo03.config.NewOrderWebSocketHandler.broadcastNewOrder(windowId, orderDetail);
            }
            if (restaurantId != null) {
                com.example.demo03.config.NewOrderWebSocketHandler.broadcastNewOrderToRestaurant(restaurantId, orderDetail);
            }
        } catch (Exception e) {
            // 通知发送失败不应该影响主业务流程
            System.err.println("发送新订单通知失败: " + e.getMessage());
        }
    }
} 