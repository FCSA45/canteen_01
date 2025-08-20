package com.example.demo03.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.demo03.entity.Order;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 订单服务接口
 */
public interface OrderService {
    
    /**
     * 分页查询订单列表
     * @param page 页码
     * @param limit 每页数量
     * @param params 查询参数
     * @return 分页结果
     */
    IPage<Map<String, Object>> getOrderPage(Integer page, Integer limit, Map<String, Object> params);
    
    /**
     * 获取订单详情（包含关联数据）
     * @param orderId 订单ID
     * @return 订单详情
     */
    Map<String, Object> getOrderDetail(Long orderId);
    
    /**
     * 根据ID查询订单
     * @param id 订单ID
     * @return 订单信息
     */
    Order getById(Long id);
    
    /**
     * 根据订单号查询订单
     * @param orderNo 订单号
     * @return 订单信息
     */
    Order getByOrderNo(String orderNo);
    
    /**
     * 根据用户ID查询订单列表
     * @param userId 用户ID
     * @return 订单列表
     */
    List<Order> getByUserId(Long userId);
    
    /**
     * 根据窗口ID查询订单列表
     * @param windowId 窗口ID
     * @return 订单列表
     */
    List<Order> getByWindowId(Long windowId);
    
    /**
     * 根据餐厅ID查询订单列表
     * @param restaurantId 餐厅ID
     * @return 订单列表
     */
    List<Order> getByRestaurantId(Long restaurantId);
    
    /**
     * 获取订单列表（支持查询条件）
     * @param params 查询参数
     * @return 订单列表
     */
    List<Order> getList(Map<String, Object> params);
    
    /**
     * 创建订单
     * @param order 订单信息
     * @return 创建的订单
     */
    Order createOrder(Order order);
    
    /**
     * 更新订单信息
     * @param id 订单ID
     * @param order 更新数据
     * @return 更新后的订单
     */
    Order updateOrder(Long id, Order order);
    
    /**
     * 删除订单
     * @param id 订单ID
     * @return 是否成功
     */
    boolean deleteOrder(Long id);
    
    /**
     * 批量删除订单
     * @param orderIds 订单ID列表
     * @return 是否成功
     */
    boolean batchDeleteOrders(List<Long> orderIds);
    
    /**
     * 更新订单状态
     * @param orderId 订单ID
     * @param status 新状态
     * @param remark 备注
     * @return 是否成功
     */
    boolean updateOrderStatus(Long orderId, String status, String remark);
    
    /**
     * 批量更新订单状态
     * @param orderIds 订单ID列表
     * @param status 新状态
     * @param remark 备注
     * @return 更新数量
     */
    int batchUpdateStatus(List<Long> orderIds, String status, String remark);
    
    /**
     * 更新支付状态
     * @param orderId 订单ID
     * @param paymentStatus 支付状态
     * @return 是否成功
     */
    boolean updatePaymentStatus(Long orderId, String paymentStatus);
    
    /**
     * 取消订单
     * @param orderId 订单ID
     * @param reason 取消原因
     * @param remark 备注
     * @param refund 是否退款
     * @return 是否成功
     */
    boolean cancelOrder(Long orderId, String reason, String remark, Boolean refund);
    
    /**
     * 处理退款
     * @param orderId 订单ID
     * @param amount 退款金额
     * @param reason 退款原因
     * @param description 描述
     * @return 是否成功
     */
    boolean refundOrder(Long orderId, BigDecimal amount, String reason, String description);
    
    /**
     * 获取仪表盘统计数据
     * @param restaurantId 餐厅ID（可选）
     * @return 统计数据
     */
    Map<String, Object> getDashboardStats(Long restaurantId);
    
    /**
     * 获取订单统计数据
     * @param params 查询条件
     * @return 统计数据
     */
    Map<String, Object> getOrderStatistics(Map<String, Object> params);
    
    /**
     * 获取订单趋势数据
     * @param params 查询参数
     * @return 趋势数据
     */
    Map<String, Object> getOrderTrends(Map<String, Object> params);
    
    /**
     * 获取热门菜品数据
     * @param params 查询参数
     * @return 热门菜品
     */
    Map<String, Object> getHotDishes(Map<String, Object> params);
    
    /**
     * 获取分时段统计数据
     * @param params 查询参数
     * @return 分时段数据
     */
    Map<String, Object> getHourlyStats(Map<String, Object> params);
    
    /**
     * 获取营业额趋势
     * @param days 天数
     * @param restaurantId 餐厅ID（可选）
     * @return 趋势数据
     */
    List<Map<String, Object>> getRevenueTrend(Integer days, Long restaurantId);
    
    /**
     * 获取订单备注列表
     * @param orderId 订单ID
     * @return 备注列表
     */
    List<Map<String, Object>> getOrderNotes(Long orderId);
    
    /**
     * 添加订单备注
     * @param orderId 订单ID
     * @param note 备注内容
     * @param type 备注类型
     * @return 是否成功
     */
    boolean addOrderNote(Long orderId, String note, String type);
    
    /**
     * 更新订单优先级
     * @param orderId 订单ID
     * @param priority 优先级
     * @param reason 调整原因
     * @return 是否成功
     */
    boolean updateOrderPriority(Long orderId, String priority, String reason);
    
    /**
     * 发送催单提醒
     * @param orderId 订单ID
     * @return 是否成功
     */
    boolean sendOrderReminder(Long orderId);
    
    /**
     * 获取用户订单数量统计
     * @param userId 用户ID
     * @param status 订单状态
     * @return 订单数量
     */
    Integer getUserOrderCount(Long userId, String status);
    
    /**
     * 生成订单号
     * @return 订单号
     */
    String generateOrderNo();
    
    // ==================== 移动端专用方法 ====================
    
    /**
     * 搜索订单（移动端专用）
     * @param page 页码
     * @param limit 每页数量
     * @param params 搜索参数
     * @return 搜索结果
     */
    IPage<Map<String, Object>> searchOrders(Integer page, Integer limit, Map<String, Object> params);
    
    /**
     * 获取窗口今日统计数据
     * @param windowId 窗口ID
     * @return 今日统计
     */
    Map<String, Object> getWindowTodayStats(Long windowId);
    
    /**
     * 获取窗口订单状态统计
     * @param windowId 窗口ID
     * @return 状态统计
     */
    Map<String, Object> getWindowOrderStatusCount(Long windowId);
    
    /**
     * 接受订单（窗口管理员操作）
     * @param orderId 订单ID
     * @param windowId 窗口ID
     * @param remark 备注
     * @param estimatedTime 预计时间（分钟）
     * @return 是否成功
     */
    boolean acceptOrder(Long orderId, Long windowId, String remark, Integer estimatedTime);
    
    /**
     * 拒绝订单（窗口管理员操作）
     * @param orderId 订单ID
     * @param reason 拒绝原因
     * @param remark 备注
     * @return 是否成功
     */
    boolean rejectOrder(Long orderId, String reason, String remark);
    
    /**
     * 完成订单（窗口管理员操作）
     * @param orderId 订单ID
     * @param remark 备注
     * @return 是否成功
     */
    boolean completeOrder(Long orderId, String remark);
    
    /**
     * 获取退款申请列表
     * @param page 页码
     * @param limit 每页数量
     * @param params 查询参数
     * @return 退款申请列表
     */
    IPage<Map<String, Object>> getRefundRequests(Integer page, Integer limit, Map<String, Object> params);
    
    /**
     * 处理退款申请
     * @param orderId 订单ID
     * @param action 处理动作（approve/reject）
     * @param reason 处理原因
     * @param remark 备注
     * @return 是否成功
     */
    boolean handleRefundRequest(Long orderId, String action, String reason, String remark);
    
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
     * @return 订单列表
     */
    List<Map<String, Object>> advancedSearchOrders(String keyword, String filterType, String filterValue,
                                                   Long windowId, String dateStart, String dateEnd,
                                                   BigDecimal priceMin, BigDecimal priceMax, String sortBy);
    
    /**
     * 获取实时订单状态变更
     * @param lastUpdateTimeStr 上次更新时间字符串
     * @param windowId 窗口ID
     * @param restaurantId 餐厅ID
     * @return 状态变更列表
     */
    List<Map<String, Object>> getOrderStatusChanges(String lastUpdateTimeStr, Long windowId, Long restaurantId);
    
    /**
     * 获取新订单（用于实时监听）
     * @param lastCheckTimeStr 上次检查时间字符串
     * @param windowId 窗口ID
     * @param restaurantId 餐厅ID
     * @return 新订单列表
     */
    List<Map<String, Object>> getNewOrders(String lastCheckTimeStr, Long windowId, Long restaurantId);
    
    /**
     * 更新订单状态并记录时间
     * @param orderId 订单ID
     * @param status 状态
     * @param remark 备注
     * @param estimatedTime 预计时间
     * @return 是否成功
     */
    boolean updateOrderStatusWithTime(Long orderId, String status, String remark, Integer estimatedTime);
    
    /**
     * 获取搜索建议（用于搜索自动补全）
     * @param type 类型（order_no, window, restaurant, user）
     * @param keyword 关键词
     * @return 建议列表
     */
    List<String> getSearchSuggestions(String type, String keyword);
    
    /**
     * 根据条件统计订单数量
     * @param status 状态
     * @param windowId 窗口ID
     * @param restaurantId 餐厅ID
     * @param dateStart 开始日期
     * @param dateEnd 结束日期
     * @return 订单数量
     */
    Integer countOrdersByCondition(String status, Long windowId, Long restaurantId, String dateStart, String dateEnd);
    
    /**
     * 获取订单打印数据
     * @param orderId 订单ID
     * @return 打印数据
     */
    Map<String, Object> getOrderPrintData(Long orderId);
    
    /**
     * 批量获取订单打印数据
     * @param orderIds 订单ID列表
     * @return 打印数据列表
     */
    List<Map<String, Object>> getBatchOrderPrintData(List<Long> orderIds);
} 