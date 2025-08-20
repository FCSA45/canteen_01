package com.example.demo01.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.entity.order.Orders;
import com.result.Result;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 订单服务接口
 * @author 35112
 * @description 针对表【orders(订单表)】的数据库操作Service
 * @createDate 2025-05-30 00:26:51
 */
public interface OrdersService extends IService<Orders> {

    /**
     * 分页查询订单列表
     * @param page 页码
     * @param limit 每页数量
     * @param params 查询参数
     * @return 分页结果
     */
    Result<IPage<Map<String, Object>>> getOrderPage(Integer page, Integer limit, Map<String, Object> params);

    /**
     * 获取订单详情（包含关联数据）
     * @param orderId 订单ID
     * @return 订单详情
     */
    Result<Map<String, Object>> getOrderDetail(Long orderId);

    /**
     * 管理员更新订单状态
     * @param orderId 订单ID
     * @param status 新状态
     * @param adminHandlerId 管理员ID
     * @param adminNote 管理员备注
     * @return 操作结果
     */
    Result<Boolean> updateOrderStatusByAdmin(Long orderId, String status, Long adminHandlerId, String adminNote);

    /**
     * 管理员添加订单备注
     * @param orderId 订单ID
     * @param note 备注内容
     * @param adminHandlerId 管理员ID
     * @return 操作结果
     */
    Result<Boolean> addAdminNote(Long orderId, String note, Long adminHandlerId);

    /**
     * 管理员取消订单
     * @param orderId 订单ID
     * @param cancelReason 取消原因
     * @param adminHandlerId 管理员ID
     * @return 操作结果
     */
    Result<Boolean> cancelOrder(Long orderId, String reason, Long adminHandlerId, String adminNote);

    /**
     * 处理退款
     * @param orderId 订单ID
     * @param refundAmount 退款金额
     * @param refundReason 退款原因
     * @param adminHandlerId 管理员ID
     * @return 操作结果
     */
    Result<Boolean> processRefund(Long orderId, BigDecimal refundAmount, String refundReason, Long adminHandlerId);

    /**
     * 批量更新订单状态
     * @param orderIds 订单ID列表
     * @param status 新状态
     * @param adminHandlerId 管理员ID
     * @param adminNote 管理员备注
     * @return 操作结果
     */
    Result<Integer> batchUpdateStatus(List<Long> orderIds, String status, Long adminHandlerId, String adminNote);

    /**
     * 获取仪表盘统计数据
     * @return 统计数据
     */
    Result<Map<String, Object>> getDashboardStats();

    /**
     * 获取营业额趋势数据
     * @param days 天数
     * @return 趋势数据
     */
    Result<List<Map<String, Object>>> getRevenueTrend(Integer days);

    /**
     * 获取热销菜品排行
     * @param period 时间段
     * @param limit 数量限制
     * @return 热销菜品
     */
    Result<List<Map<String, Object>>> getHotDishes(String period, Integer limit);

    /**
     * 获取订单分布统计
     * @param type 统计类型
     * @return 分布统计
     */
    Result<List<Map<String, Object>>> getOrderDistribution(String type);

    /**
     * 获取高峰期分析数据
     * @param type 分析类型
     * @return 高峰期数据
     */
    Result<List<Map<String, Object>>> getPeakHours(String type);

    /**
     * 获取餐厅业绩分析
     * @param metric 指标类型
     * @param period 时间段
     * @return 业绩分析
     */
    Result<List<Map<String, Object>>> getPerformanceAnalysis(String metric, String period);

    /**
     * 获取退款分析数据
     * @return 退款分析
     */
    Result<Map<String, Object>> getRefundAnalysis();

    /**
     * 获取退款原因分析
     * @return 退款原因分析
     */
    Result<List<Map<String, Object>>> getRefundReasons();

    /**
     * 导出订单数据
     * @param params 查询参数
     * @return 订单数据
     */
    Result<List<Map<String, Object>>> exportOrderData(Map<String, Object> params);

    /**
     * 获取订单统计数据
     * @param params 查询参数
     * @return 统计数据
     */
    Result<Map<String, Object>> getOrderStatistics(Map<String, Object> params);

    /**
     * 获取订单趋势数据
     * @param params 查询参数
     * @return 趋势数据
     */
    Result<List<Map<String, Object>>> getOrderTrends(Map<String, Object> params);

    /**
     * 获取热门菜品数据（带参数版本）
     * @param params 查询参数
     * @return 热门菜品
     */
    Result<List<Map<String, Object>>> getHotDishesWithParams(Map<String, Object> params);

    /**
     * 获取分时段订单统计
     * @param params 查询参数
     * @return 分时段统计
     */
    Result<List<Map<String, Object>>> getHourlyOrderStats(Map<String, Object> params);

    /**
     * 获取订单操作日志
     * @param orderId 订单ID
     * @return 操作日志
     */
    Result<List<Map<String, Object>>> getOrderOperationLogs(Long orderId);
}
