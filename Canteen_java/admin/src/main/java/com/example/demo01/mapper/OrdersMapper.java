package com.example.demo01.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.entity.order.Orders;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 订单数据访问层
 * @author 35112
 * @description 针对表【orders(订单表)】的数据库操作Mapper
 * @createDate 2025-05-30 00:26:51
 */
@Mapper
public interface OrdersMapper extends BaseMapper<Orders> {

    /**
     * 分页查询订单列表（带条件）
     * @param status 订单状态
     * @param canteenId 餐厅ID
     * @param windowId 窗口ID
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @param keyword 关键词
     * @return 订单列表
     */
    List<Map<String, Object>> selectOrderPageWithDetails(
            @Param("status") String status,
            @Param("canteenId") Long canteenId,
            @Param("windowId") Long windowId,
            @Param("startDate") String startDate,
            @Param("endDate") String endDate,
            @Param("keyword") String keyword
    );

    /**
     * 获取订单详情（包含关联数据）
     */
    Map<String, Object> selectOrderDetailById(@Param("orderId") Long orderId);

    /**
     * 获取订单菜品详情
     */
    List<Map<String, Object>> selectOrderItems(@Param("orderId") Long orderId);

    /**
     * 批量更新订单状态
     * @param orderIds 订单ID列表
     * @param status 新状态
     * @param updateTime 更新时间
     * @return 更新数量
     */
    int batchUpdateStatus(
            @Param("orderIds") List<Long> orderIds,
            @Param("status") String status,
            @Param("updateTime") String updateTime
    );

    /**
     * 管理员更新订单状态
     */
    int updateOrderStatusByAdmin(
            @Param("orderId") Long orderId,
            @Param("status") String status,
            @Param("adminHandlerId") Long adminHandlerId,
            @Param("adminNote") String adminNote
    );

    /**
     * 管理员添加订单备注
     */
    int addAdminNote(
            @Param("orderId") Long orderId,
            @Param("note") String note,
            @Param("adminHandlerId") Long adminHandlerId
    );

    /**
     * 管理员处理退款
     */
    int processRefund(
            @Param("orderId") Long orderId,
            @Param("refundAmount") BigDecimal refundAmount,
            @Param("refundReason") String refundReason,
            @Param("adminHandlerId") Long adminHandlerId
    );

    /**
     * 获取仪表盘统计数据
     */
    Map<String, Object> getDashboardStats();

    /**
     * 获取营业额趋势数据
     */
    List<Map<String, Object>> getRevenueTrend(@Param("days") Integer days);

    /**
     * 获取热销菜品排行
     */
    List<Map<String, Object>> getHotDishes(@Param("period") String period, @Param("limit") Integer limit);

    /**
     * 获取订单分布统计
     */
    List<Map<String, Object>> getOrderDistribution(@Param("type") String type);

    /**
     * 获取高峰期分析数据
     */
    List<Map<String, Object>> getPeakHours(@Param("type") String type);

    /**
     * 获取餐厅业绩分析
     */
    List<Map<String, Object>> getPerformanceAnalysis(@Param("metric") String metric, @Param("period") String period);

    /**
     * 获取退款分析数据
     */
    Map<String, Object> getRefundAnalysis();

    /**
     * 获取退款原因分布
     */
    List<Map<String, Object>> getRefundReasons();

    /**
     * 根据条件导出订单数据
     */
    List<Map<String, Object>> selectOrdersForExport(
            @Param("status") String status,
            @Param("canteenId") Long canteenId,
            @Param("windowId") Long windowId,
            @Param("startDate") String startDate,
            @Param("endDate") String endDate,
            @Param("keyword") String keyword
    );

    /**
     * 获取订单统计数据
     */
    Map<String, Object> getOrderStatistics(
            @Param("dateStart") String dateStart,
            @Param("dateEnd") String dateEnd,
            @Param("restaurantId") Long restaurantId,
            @Param("windowId") Long windowId
    );

    /**
     * 获取订单趋势数据
     */
    List<Map<String, Object>> getOrderTrends(
            @Param("period") String period,
            @Param("dateStart") String dateStart,
            @Param("dateEnd") String dateEnd,
            @Param("restaurantId") Long restaurantId
    );

    /**
     * 获取热门菜品数据（带参数版本）
     */
    List<Map<String, Object>> getHotDishesWithParams(
            @Param("dateStart") String dateStart,
            @Param("dateEnd") String dateEnd,
            @Param("restaurantId") Long restaurantId,
            @Param("limit") Integer limit
    );

    /**
     * 获取分时段订单统计
     */
    List<Map<String, Object>> getHourlyOrderStats(
            @Param("date") String date,
            @Param("restaurantId") Long restaurantId,
            @Param("windowId") Long windowId
    );

    /**
     * 获取订单备注列表
     */
    List<Map<String, Object>> getOrderNotes(@Param("orderId") Long orderId);
}




