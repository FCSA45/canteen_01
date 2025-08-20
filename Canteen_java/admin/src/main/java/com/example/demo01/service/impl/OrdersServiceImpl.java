package com.example.demo01.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.entity.order.OrderOperationLog;
import com.entity.order.Orders;
import com.example.demo01.mapper.OrderOperationLogMapper;
import com.example.demo01.mapper.OrdersMapper;
import com.example.demo01.service.OrdersService;
import com.result.Result;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * 订单服务实现类
 * @author 35112
 * @description 针对表【orders(订单表)】的数据库操作Service实现
 * @createDate 2025-05-30 00:26:51
 */
@Service
public class OrdersServiceImpl extends ServiceImpl<OrdersMapper, Orders> implements OrdersService {

    private static final Logger logger = LoggerFactory.getLogger(OrdersServiceImpl.class);

    @Autowired
    private OrdersMapper ordersMapper;

    @Autowired
    private OrderOperationLogMapper orderOperationLogMapper;

    @Override
    public Result<IPage<Map<String, Object>>> getOrderPage(Integer page, Integer limit, Map<String, Object> params) {
        try {
            // 参数验证
            if (page == null || page < 1) page = 1;
            if (limit == null || limit < 1 || limit > 100) limit = 20;

            // 提取查询参数
            String status = (String) params.get("status");
            Long canteenId = params.get("canteenId") != null ? Long.valueOf(params.get("canteenId").toString()) : null;
            Long windowId = params.get("windowId") != null ? Long.valueOf(params.get("windowId").toString()) : null;
            String startDate = (String) params.get("startDate");
            String endDate = (String) params.get("endDate");
            String keyword = (String) params.get("keyword");

            // 查询订单列表
            List<Map<String, Object>> orderList = ordersMapper.selectOrderPageWithDetails(
                    status, canteenId, windowId, startDate, endDate, keyword
            );

            // 为每个订单添加菜品信息
            for (Map<String, Object> order : orderList) {
                Long orderId = (Long) order.get("id");
                if (orderId != null) {
                    // 获取订单菜品信息
                    List<Map<String, Object>> orderItems = ordersMapper.selectOrderItems(orderId);
                    order.put("dishes", orderItems);
                    
                    // 计算商品总数量
                    int totalItems = orderItems.stream()
                            .mapToInt(item -> {
                                Object quantity = item.get("quantity");
                                return quantity != null ? Integer.parseInt(quantity.toString()) : 0;
                            })
                            .sum();
                    order.put("total_items", totalItems);
                    order.put("item_count", totalItems);
                }
            }

            // 手动分页处理
            int total = orderList.size();
            int offset = (page - 1) * limit;
            int endIndex = Math.min(offset + limit, total);
            
            List<Map<String, Object>> pageData = offset < total ? 
                    orderList.subList(offset, endIndex) : new ArrayList<>();

            // 构造分页结果
            Page<Map<String, Object>> pageResult = new Page<>(page, limit, total);
            pageResult.setRecords(pageData);

            return Result.success(pageResult);

        } catch (Exception e) {
            logger.error("获取订单列表失败", e);
            return Result.error("获取订单列表失败：" + e.getMessage());
        }
    }

    @Override
    public Result<Map<String, Object>> getOrderDetail(Long orderId) {
        try {
            if (orderId == null) {
                return Result.error("订单ID不能为空");
            }

            // 获取订单基本信息
            Map<String, Object> orderDetail = ordersMapper.selectOrderDetailById(orderId);
            if (orderDetail == null) {
                return Result.error("订单不存在");
            }

            // 获取订单菜品信息
            List<Map<String, Object>> orderItems = ordersMapper.selectOrderItems(orderId);
            orderDetail.put("items", orderItems);

            // 获取操作日志
            List<Map<String, Object>> operationLogs = orderOperationLogMapper.selectOrderOperationLogs(orderId);
            orderDetail.put("operationLogs", operationLogs);

            return Result.success(orderDetail);

        } catch (Exception e) {
            logger.error("获取订单详情失败，订单ID：{}", orderId, e);
            return Result.error("获取订单详情失败：" + e.getMessage());
        }
    }

    @Override
    @Transactional
    public Result<Boolean> updateOrderStatusByAdmin(Long orderId, String status, Long adminHandlerId, String adminNote) {
        try {
            if (orderId == null || status == null || adminHandlerId == null) {
                return Result.error("参数不能为空");
            }

            // 获取原订单信息
            Orders originalOrder = this.getById(orderId);
            if (originalOrder == null) {
                return Result.error("订单不存在");
            }

            // 验证状态转换的合法性
            if (!isValidStatusTransition(originalOrder.getStatus(), status)) {
                return Result.error("无效的状态转换");
            }

            // 更新订单状态
            int updateCount = ordersMapper.updateOrderStatusByAdmin(orderId, status, adminHandlerId, adminNote);
            if (updateCount <= 0) {
                return Result.error("更新订单状态失败");
            }

            // 记录操作日志
            recordOperationLog(orderId, adminHandlerId, "admin", "status_update", 
                    "订单状态更新", originalOrder.getStatus(), status, adminNote);

            return Result.success(true);

        } catch (Exception e) {
            logger.error("更新订单状态失败，订单ID：{}", orderId, e);
            return Result.error("更新订单状态失败：" + e.getMessage());
        }
    }

    @Override
    @Transactional
    public Result<Boolean> addAdminNote(Long orderId, String note, Long adminHandlerId) {
        try {
            if (orderId == null || note == null || note.trim().isEmpty() || adminHandlerId == null) {
                return Result.error("参数不能为空");
            }

            // 检查订单是否存在
            Orders order = this.getById(orderId);
            if (order == null) {
                return Result.error("订单不存在");
            }

            // 添加管理员备注
            int updateCount = ordersMapper.addAdminNote(orderId, note.trim(), adminHandlerId);
            if (updateCount <= 0) {
                return Result.error("添加备注失败");
            }

            // 记录操作日志
            recordOperationLog(orderId, adminHandlerId, "admin", "note_add", 
                    "添加管理员备注", null, note.trim(), "管理员添加备注");

            return Result.success(true);

        } catch (Exception e) {
            logger.error("添加管理员备注失败，订单ID：{}", orderId, e);
            return Result.error("添加管理员备注失败：" + e.getMessage());
        }
    }

    @Override
    @Transactional
    public Result<Boolean> cancelOrder(Long orderId, String reason, Long adminHandlerId, String adminNote) {
        try {
            if (orderId == null || reason == null || adminHandlerId == null) {
                return Result.error("参数不能为空");
            }

            // 获取原订单信息
            Orders originalOrder = this.getById(orderId);
            if (originalOrder == null) {
                return Result.error("订单不存在");
            }

            // 检查订单是否可以取消
            if (!canCancelOrder(originalOrder.getStatus())) {
                return Result.error("当前状态的订单不能取消");
            }

            // 更新订单为取消状态
            Orders updateOrder = new Orders();
            updateOrder.setId(orderId);
            updateOrder.setStatus("cancelled");
            updateOrder.setCancelReason(reason);
            updateOrder.setAdminHandlerId(adminHandlerId);
            updateOrder.setAdminNote(adminNote);
            updateOrder.setAdminProcessedAt(new Date());
            updateOrder.setCancelledAt(new Date());
            updateOrder.setUpdatedAt(new Date());

            boolean updateResult = this.updateById(updateOrder);
            if (!updateResult) {
                return Result.error("取消订单失败");
            }

            // 记录操作日志
            recordOperationLog(orderId, adminHandlerId, "admin", "cancel", 
                    "管理员取消订单", originalOrder.getStatus(), "cancelled", reason);

            return Result.success(true);

        } catch (Exception e) {
            logger.error("取消订单失败，订单ID：{}", orderId, e);
            return Result.error("取消订单失败：" + e.getMessage());
        }
    }

    @Override
    @Transactional
    public Result<Boolean> processRefund(Long orderId, BigDecimal refundAmount, String refundReason, Long adminHandlerId) {
        try {
            if (orderId == null || refundAmount == null || refundReason == null || adminHandlerId == null) {
                return Result.error("参数不能为空");
            }

            // 获取原订单信息
            Orders originalOrder = this.getById(orderId);
            if (originalOrder == null) {
                return Result.error("订单不存在");
            }

            // 验证退款金额
            if (refundAmount.compareTo(BigDecimal.ZERO) <= 0 || 
                refundAmount.compareTo(originalOrder.getActualAmount()) > 0) {
                return Result.error("退款金额无效");
            }

            // 处理退款
            int updateCount = ordersMapper.processRefund(orderId, refundAmount, refundReason, adminHandlerId);
            if (updateCount <= 0) {
                return Result.error("处理退款失败");
            }

            // 记录操作日志
            recordOperationLog(orderId, adminHandlerId, "admin", "refund", 
                    "管理员处理退款", originalOrder.getStatus(), "refunded", 
                    String.format("退款金额：%s，退款原因：%s", refundAmount, refundReason));

            return Result.success(true);

        } catch (Exception e) {
            logger.error("处理退款失败，订单ID：{}", orderId, e);
            return Result.error("处理退款失败：" + e.getMessage());
        }
    }

    @Override
    @Transactional
    public Result<Integer> batchUpdateStatus(List<Long> orderIds, String status, Long adminHandlerId, String adminNote) {
        try {
            if (orderIds == null || orderIds.isEmpty() || status == null || adminHandlerId == null) {
                return Result.error("参数不能为空");
            }

            // 批量更新订单状态
            String updateTime = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            int updateCount = ordersMapper.batchUpdateStatus(orderIds, status, updateTime);

            // 记录操作日志
            for (Long orderId : orderIds) {
                recordOperationLog(orderId, adminHandlerId, "admin", "batch_status_update", 
                        "批量更新订单状态", null, status, adminNote);
            }

            return Result.success(updateCount);

        } catch (Exception e) {
            logger.error("批量更新订单状态失败", e);
            return Result.error("批量更新订单状态失败：" + e.getMessage());
        }
    }

    @Override
    public Result<Map<String, Object>> getDashboardStats() {
        try {
            Map<String, Object> stats = ordersMapper.getDashboardStats();
            return Result.success(stats);
        } catch (Exception e) {
            logger.error("获取仪表盘统计数据失败", e);
            return Result.error("获取仪表盘统计数据失败：" + e.getMessage());
        }
    }

    @Override
    public Result<List<Map<String, Object>>> getRevenueTrend(Integer days) {
        try {
            if (days == null || days <= 0) days = 7;
            List<Map<String, Object>> trend = ordersMapper.getRevenueTrend(days);
            return Result.success(trend);
        } catch (Exception e) {
            logger.error("获取营业额趋势数据失败", e);
            return Result.error("获取营业额趋势数据失败：" + e.getMessage());
        }
    }

    @Override
    public Result<List<Map<String, Object>>> getHotDishes(String period, Integer limit) {
        try {
            if (period == null) period = "week";
            if (limit == null || limit <= 0) limit = 10;
            List<Map<String, Object>> hotDishes = ordersMapper.getHotDishes(period, limit);
            return Result.success(hotDishes);
        } catch (Exception e) {
            logger.error("获取热销菜品排行失败", e);
            return Result.error("获取热销菜品排行失败：" + e.getMessage());
        }
    }

    @Override
    public Result<List<Map<String, Object>>> getOrderDistribution(String type) {
        try {
            if (type == null) type = "status";
            List<Map<String, Object>> distribution = ordersMapper.getOrderDistribution(type);
            return Result.success(distribution);
        } catch (Exception e) {
            logger.error("获取订单分布统计失败", e);
            return Result.error("获取订单分布统计失败：" + e.getMessage());
        }
    }

    @Override
    public Result<List<Map<String, Object>>> getPeakHours(String type) {
        try {
            if (type == null) type = "week";
            List<Map<String, Object>> peakHours = ordersMapper.getPeakHours(type);
            return Result.success(peakHours);
        } catch (Exception e) {
            logger.error("获取高峰期分析数据失败", e);
            return Result.error("获取高峰期分析数据失败：" + e.getMessage());
        }
    }

    @Override
    public Result<List<Map<String, Object>>> getPerformanceAnalysis(String metric, String period) {
        try {
            if (metric == null) metric = "revenue";
            if (period == null) period = "month";
            List<Map<String, Object>> performance = ordersMapper.getPerformanceAnalysis(metric, period);
            return Result.success(performance);
        } catch (Exception e) {
            logger.error("获取餐厅业绩分析失败", e);
            return Result.error("获取餐厅业绩分析失败：" + e.getMessage());
        }
    }

    @Override
    public Result<Map<String, Object>> getRefundAnalysis() {
        try {
            Map<String, Object> refundAnalysis = ordersMapper.getRefundAnalysis();
            return Result.success(refundAnalysis);
        } catch (Exception e) {
            logger.error("获取退款分析数据失败", e);
            return Result.error("获取退款分析数据失败：" + e.getMessage());
        }
    }

    @Override
    public Result<List<Map<String, Object>>> getRefundReasons() {
        try {
            List<Map<String, Object>> refundReasons = ordersMapper.getRefundReasons();
            return Result.success(refundReasons);
        } catch (Exception e) {
            logger.error("获取退款原因分析失败", e);
            return Result.error("获取退款原因分析失败：" + e.getMessage());
        }
    }

    @Override
    public Result<List<Map<String, Object>>> exportOrderData(Map<String, Object> params) {
        try {
            String status = (String) params.get("status");
            Long canteenId = params.get("canteenId") != null ? Long.valueOf(params.get("canteenId").toString()) : null;
            Long windowId = params.get("windowId") != null ? Long.valueOf(params.get("windowId").toString()) : null;
            String startDate = (String) params.get("startDate");
            String endDate = (String) params.get("endDate");
            String keyword = (String) params.get("keyword");

            List<Map<String, Object>> exportData = ordersMapper.selectOrdersForExport(
                    status, canteenId, windowId, startDate, endDate, keyword
            );
            return Result.success(exportData);
        } catch (Exception e) {
            logger.error("导出订单数据失败", e);
            return Result.error("导出订单数据失败：" + e.getMessage());
        }
    }

    @Override
    public Result<Map<String, Object>> getOrderStatistics(Map<String, Object> params) {
        try {
            String dateStart = (String) params.get("dateStart");
            String dateEnd = (String) params.get("dateEnd");
            Long restaurantId = params.get("restaurantId") != null ? Long.valueOf(params.get("restaurantId").toString()) : null;
            Long windowId = params.get("windowId") != null ? Long.valueOf(params.get("windowId").toString()) : null;

            Map<String, Object> statistics = ordersMapper.getOrderStatistics(dateStart, dateEnd, restaurantId, windowId);
            return Result.success(statistics);
        } catch (Exception e) {
            logger.error("获取订单统计数据失败", e);
            return Result.error("获取订单统计数据失败：" + e.getMessage());
        }
    }

    @Override
    public Result<List<Map<String, Object>>> getOrderTrends(Map<String, Object> params) {
        try {
            String period = (String) params.get("period");
            String dateStart = (String) params.get("dateStart");
            String dateEnd = (String) params.get("dateEnd");
            Long restaurantId = params.get("restaurantId") != null ? Long.valueOf(params.get("restaurantId").toString()) : null;

            List<Map<String, Object>> trends = ordersMapper.getOrderTrends(period, dateStart, dateEnd, restaurantId);
            return Result.success(trends);
        } catch (Exception e) {
            logger.error("获取订单趋势数据失败", e);
            return Result.error("获取订单趋势数据失败：" + e.getMessage());
        }
    }

    @Override
    public Result<List<Map<String, Object>>> getHotDishesWithParams(Map<String, Object> params) {
        try {
            String dateStart = (String) params.get("dateStart");
            String dateEnd = (String) params.get("dateEnd");
            Long restaurantId = params.get("restaurantId") != null ? Long.valueOf(params.get("restaurantId").toString()) : null;
            Integer limit = params.get("limit") != null ? Integer.valueOf(params.get("limit").toString()) : 10;

            List<Map<String, Object>> hotDishes = ordersMapper.getHotDishesWithParams(dateStart, dateEnd, restaurantId, limit);
            return Result.success(hotDishes);
        } catch (Exception e) {
            logger.error("获取热门菜品数据失败", e);
            return Result.error("获取热门菜品数据失败：" + e.getMessage());
        }
    }

    @Override
    public Result<List<Map<String, Object>>> getHourlyOrderStats(Map<String, Object> params) {
        try {
            String date = (String) params.get("date");
            Long restaurantId = params.get("restaurantId") != null ? Long.valueOf(params.get("restaurantId").toString()) : null;
            Long windowId = params.get("windowId") != null ? Long.valueOf(params.get("windowId").toString()) : null;

            List<Map<String, Object>> hourlyStats = ordersMapper.getHourlyOrderStats(date, restaurantId, windowId);
            return Result.success(hourlyStats);
        } catch (Exception e) {
            logger.error("获取分时段订单统计失败", e);
            return Result.error("获取分时段订单统计失败：" + e.getMessage());
        }
    }

    @Override
    public Result<List<Map<String, Object>>> getOrderOperationLogs(Long orderId) {
        try {
            if (orderId == null) {
                return Result.error("订单ID不能为空");
            }

            List<Map<String, Object>> operationLogs = orderOperationLogMapper.selectOrderOperationLogs(orderId);
            return Result.success(operationLogs);
        } catch (Exception e) {
            logger.error("获取订单操作日志失败，订单ID：{}", orderId, e);
            return Result.error("获取订单操作日志失败：" + e.getMessage());
        }
    }

    /**
     * 记录操作日志
     */
    private void recordOperationLog(Long orderId, Long operatorId, String operatorType, 
                                   String operationType, String operationDesc, 
                                   String oldValue, String newValue, String remark) {
        try {
            OrderOperationLog log = new OrderOperationLog();
            log.setOrderId(orderId);
            log.setOperatorId(operatorId);
            log.setOperatorType(operatorType);
            log.setOperationType(operationType);
            log.setOperationDesc(operationDesc);
            log.setOldValue(oldValue);
            log.setNewValue(newValue);
            log.setRemark(remark);
            log.setCreatedAt(LocalDateTime.now());

            orderOperationLogMapper.insert(log);
        } catch (Exception e) {
            logger.error("记录操作日志失败", e);
        }
    }

    /**
     * 验证状态转换的合法性
     */
    private boolean isValidStatusTransition(String fromStatus, String toStatus) {
        // 定义合法的状态转换规则
        Map<String, List<String>> validTransitions = new HashMap<>();
        validTransitions.put("pending_payment", Arrays.asList("paid", "cancelled"));
        validTransitions.put("paid", Arrays.asList("preparing", "cancelled", "refunded"));
        validTransitions.put("preparing", Arrays.asList("ready", "cancelled"));
        validTransitions.put("ready", Arrays.asList("completed", "cancelled"));
        validTransitions.put("completed", Arrays.asList("refunded"));
        validTransitions.put("cancelled", Arrays.asList("refunded"));

        List<String> allowedTransitions = validTransitions.get(fromStatus);
        return allowedTransitions != null && allowedTransitions.contains(toStatus);
    }

    /**
     * 检查订单是否可以取消
     */
    private boolean canCancelOrder(String status) {
        return Arrays.asList("pending_payment", "paid", "preparing").contains(status);
    }
}




