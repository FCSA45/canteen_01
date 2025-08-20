package com.example.demo03.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.demo03.entity.Order;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 订单数据访问层接口
 */
@Mapper
public interface OrderMapper extends BaseMapper<Order> {
    
    /**
     * 分页查询订单列表（带关联信息）
     */
    IPage<Map<String, Object>> selectOrderPageWithDetails(
            Page<Map<String, Object>> page,
            @Param("status") String status,
            @Param("restaurantId") Long restaurantId,
            @Param("windowId") Long windowId,
            @Param("userId") Long userId,
            @Param("paymentStatus") String paymentStatus,
            @Param("startDate") String startDate,
            @Param("endDate") String endDate,
            @Param("keyword") String keyword,
            @Param("mealType") String mealType,
            @Param("paymentMethod") String paymentMethod,
            @Param("amountMin") BigDecimal amountMin,
            @Param("amountMax") BigDecimal amountMax
    );
    
    /**
     * 获取订单详情（包含关联数据）
     */
    Map<String, Object> selectOrderDetailById(@Param("orderId") Long orderId);
    
    /**
     * 获取订单项详情
     */
    List<Map<String, Object>> selectOrderItems(@Param("orderId") Long orderId);
    
    /**
     * 批量更新订单状态
     */
    int batchUpdateStatus(@Param("orderIds") List<Long> orderIds, 
                         @Param("status") String status,
                         @Param("updateTime") LocalDateTime updateTime);
    
    /**
     * 更新订单状态
     */
    @Update("UPDATE orders SET status = #{status}, updated_at = NOW() WHERE id = #{orderId}")
    int updateOrderStatus(@Param("orderId") Long orderId, @Param("status") String status);
    
    /**
     * 更新订单支付状态
     */
    @Update("UPDATE orders SET payment_status = #{paymentStatus}, paid_at = #{paidAt}, updated_at = NOW() WHERE id = #{orderId}")
    int updatePaymentStatus(@Param("orderId") Long orderId, 
                           @Param("paymentStatus") String paymentStatus,
                           @Param("paidAt") LocalDateTime paidAt);
    
    /**
     * 获取仪表盘统计数据
     */
    Map<String, Object> getDashboardStats(@Param("restaurantId") Long restaurantId);
    
    /**
     * 获取营业额趋势数据
     */
    List<Map<String, Object>> getRevenueTrend(@Param("days") Integer days, 
                                            @Param("restaurantId") Long restaurantId);
    
    /**
     * 获取订单趋势数据
     */
    List<Map<String, Object>> getOrderTrends(@Param("period") String period,
                                           @Param("dateStart") String dateStart,
                                           @Param("dateEnd") String dateEnd,
                                           @Param("restaurantId") Long restaurantId);
    
    /**
     * 获取热门菜品排行
     */
    List<Map<String, Object>> getHotDishes(@Param("limit") Integer limit,
                                         @Param("dateStart") String dateStart,
                                         @Param("dateEnd") String dateEnd,
                                         @Param("restaurantId") Long restaurantId);
    
    /**
     * 获取分时段订单统计
     */
    List<Map<String, Object>> getHourlyStats(@Param("date") String date,
                                           @Param("restaurantId") Long restaurantId,
                                           @Param("windowId") Long windowId);
    
    /**
     * 获取订单统计数据
     */
    Map<String, Object> getOrderStatistics(@Param("dateStart") String dateStart,
                                         @Param("dateEnd") String dateEnd,
                                         @Param("restaurantId") Long restaurantId,
                                         @Param("windowId") Long windowId);
    
    /**
     * 获取订单备注列表
     */
    List<Map<String, Object>> getOrderNotes(@Param("orderId") Long orderId);
    
    /**
     * 根据用户ID查询订单
     */
    @Select("SELECT * FROM orders WHERE user_id = #{userId} AND deleted_at IS NULL ORDER BY created_at DESC")
    List<Order> findByUserId(@Param("userId") Long userId);
    
    /**
     * 根据窗口ID查询订单
     */
    @Select("SELECT * FROM orders WHERE window_id = #{windowId} AND deleted_at IS NULL ORDER BY created_at DESC")
    List<Order> findByWindowId(@Param("windowId") Long windowId);
    
    /**
     * 根据餐厅ID查询订单
     */
    @Select("SELECT * FROM orders WHERE restaurant_id = #{restaurantId} AND deleted_at IS NULL ORDER BY created_at DESC")
    List<Order> findByRestaurantId(@Param("restaurantId") Long restaurantId);
    
    /**
     * 根据订单号查询订单
     */
    @Select("SELECT * FROM orders WHERE order_no = #{orderNo} AND deleted_at IS NULL")
    Order findByOrderNo(@Param("orderNo") String orderNo);
    
    /**
     * 获取用户订单数量统计
     */
    @Select("SELECT COUNT(*) FROM orders WHERE user_id = #{userId} AND status = #{status} AND deleted_at IS NULL")
    Integer countUserOrders(@Param("userId") Long userId, @Param("status") String status);
    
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
     * @return 订单列表
     */
    List<Map<String, Object>> advancedSearchOrders(@Param("keyword") String keyword,
                                                   @Param("filterType") String filterType,
                                                   @Param("filterValue") String filterValue,
                                                   @Param("windowId") Long windowId,
                                                   @Param("dateStart") String dateStart,
                                                   @Param("dateEnd") String dateEnd,
                                                   @Param("priceMin") BigDecimal priceMin,
                                                   @Param("priceMax") BigDecimal priceMax,
                                                   @Param("sortBy") String sortBy);
    
    /**
     * 获取实时订单状态变更
     * @param lastUpdateTime 上次更新时间
     * @param windowId 窗口ID
     * @param restaurantId 餐厅ID
     * @return 状态变更列表
     */
    List<Map<String, Object>> getOrderStatusChanges(@Param("lastUpdateTime") LocalDateTime lastUpdateTime,
                                                    @Param("windowId") Long windowId,
                                                    @Param("restaurantId") Long restaurantId);
    
    /**
     * 获取新订单（用于实时监听）
     * @param lastCheckTime 上次检查时间
     * @param windowId 窗口ID
     * @param restaurantId 餐厅ID
     * @return 新订单列表
     */
    List<Map<String, Object>> getNewOrders(@Param("lastCheckTime") LocalDateTime lastCheckTime,
                                          @Param("windowId") Long windowId,
                                          @Param("restaurantId") Long restaurantId);
    
    /**
     * 更新订单状态并记录时间
     * @param orderId 订单ID
     * @param status 状态
     * @param remark 备注
     * @param estimatedTime 预计时间
     * @return 影响行数
     */
    int updateOrderStatusWithTime(@Param("orderId") Long orderId,
                                 @Param("status") String status,
                                 @Param("remark") String remark,
                                 @Param("estimatedTime") Integer estimatedTime);
    
    /**
     * 获取搜索建议（用于搜索自动补全）
     * @param type 类型（order_no, window, restaurant, user）
     * @param keyword 关键词
     * @return 建议列表
     */
    List<String> getSearchSuggestions(@Param("type") String type, @Param("keyword") String keyword);
    
    /**
     * 根据条件统计订单数量
     * @param status 状态
     * @param windowId 窗口ID
     * @param restaurantId 餐厅ID
     * @param dateStart 开始日期
     * @param dateEnd 结束日期
     * @return 订单数量
     */
    @Select("SELECT COUNT(*) FROM orders WHERE deleted_at IS NULL " +
            "AND (#{status} IS NULL OR status = #{status}) " +
            "AND (#{windowId} IS NULL OR window_id = #{windowId}) " +
            "AND (#{restaurantId} IS NULL OR restaurant_id = #{restaurantId}) " +
            "AND (#{dateStart} IS NULL OR DATE(created_at) >= #{dateStart}) " +
            "AND (#{dateEnd} IS NULL OR DATE(created_at) <= #{dateEnd})")
    Integer countOrdersByCondition(@Param("status") String status,
                                  @Param("windowId") Long windowId,
                                  @Param("restaurantId") Long restaurantId,
                                  @Param("dateStart") String dateStart,
                                  @Param("dateEnd") String dateEnd);

    /**
     * 查询指定窗口的符合自动接单条件的订单
     * @param windowId 窗口ID
     * @return 符合条件的订单列表
     */
    @Select("SELECT * FROM orders WHERE window_id = #{windowId} " +
            "AND status IN ('pending', 'paid', 'confirmed') " +
            "AND payment_status IN ('paid', 'success') " +
            "AND total_amount > 0 " +
            "AND deleted_at IS NULL " +
            "ORDER BY created_at ASC")
    List<Order> selectEligibleOrdersForAutoAccept(@Param("windowId") Long windowId);

    /**
     * 查询所有符合自动接单条件的订单
     * @return 符合条件的订单列表
     */
    @Select("SELECT * FROM orders WHERE " +
            "window_id IS NOT NULL " +
            "AND status IN ('pending', 'paid', 'confirmed') " +
            "AND payment_status IN ('paid', 'success') " +
            "AND total_amount > 0 " +
            "AND deleted_at IS NULL " +
            "ORDER BY window_id, created_at ASC")
    List<Order> selectAllEligibleOrdersForAutoAccept();

    /**
     * 获取窗口今日统计数据
     * @param windowId 窗口ID
     * @return 统计数据
     */
    Map<String, Object> getWindowTodayStats(@Param("windowId") Long windowId);

    /**
     * 获取窗口订单状态统计
     * @param windowId 窗口ID
     * @return 状态统计
     */
    Map<String, Object> getWindowOrderStatusCount(@Param("windowId") Long windowId);

    /**
     * 获取退款申请列表
     * @param page 分页对象
     * @param status 状态
     * @param windowId 窗口ID
     * @param dateStart 开始日期
     * @param dateEnd 结束日期
     * @return 退款申请列表
     */
    IPage<Map<String, Object>> getRefundRequests(Page<Map<String, Object>> page,
                                                 @Param("status") String status,
                                                 @Param("windowId") Long windowId,
                                                 @Param("dateStart") String dateStart,
                                                 @Param("dateEnd") String dateEnd);

    /**
     * 获取订单打印数据
     * @param orderId 订单ID
     * @return 打印数据
     */
    Map<String, Object> getOrderPrintData(@Param("orderId") Long orderId);

    /**
     * 批量获取订单打印数据
     * @param orderIds 订单ID列表
     * @return 打印数据列表
     */
    List<Map<String, Object>> getBatchOrderPrintData(@Param("orderIds") List<Long> orderIds);
} 