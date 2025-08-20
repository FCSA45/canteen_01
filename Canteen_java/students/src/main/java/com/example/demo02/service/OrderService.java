package com.example.demo02.service;

import com.example.demo02.dto.OrderSubmitRequest;
import com.example.demo02.dto.PaymentRequest;
import com.example.demo02.dto.PaymentResponse;
import com.example.demo02.Vo.WindowBusinessHoursVO;
import com.example.demo02.entity.Order;
import com.result.Result;

import java.time.LocalDate;
import java.util.List;

/**
 * 订单服务接口
 */
public interface OrderService {
    
    /**
     * 提交订单
     * @param request 订单提交请求
     * @param userId 用户ID
     * @return 订单信息
     */
    Result<Order> submitOrder(OrderSubmitRequest request, Long userId);
    
    /**
     * 获取窗口营业时间
     * @param windowId 窗口ID
     * @return 营业时间信息
     */
    Result<WindowBusinessHoursVO> getWindowBusinessHours(Long windowId);
    
    /**
     * 验证取餐时间是否在营业时间内
     * @param windowId 窗口ID
     * @param pickupDate 取餐日期
     * @param pickupTime 取餐时间
     * @param mealType 餐时类型
     * @return 是否有效
     */
    boolean validatePickupTime(Long windowId, LocalDate pickupDate, String pickupTime, String mealType);
    
    /**
     * 获取可选取餐时间
     * @param windowId 窗口ID
     * @param date 日期
     * @param mealType 餐时类型
     * @return 可选时间列表
     */
    Result<List<String>> getAvailablePickupTimes(Long windowId, LocalDate date, String mealType);
    
    /**
     * 发起支付
     * @param request 支付请求
     * @param userId 用户ID
     * @return 支付响应
     */
    Result<PaymentResponse> initiatePayment(PaymentRequest request, Long userId);
    
    /**
     * 支付回调处理
     * @param paymentNo 支付单号
     * @param callbackData 回调数据
     * @return 处理结果
     */
    Result<String> handlePaymentCallback(String paymentNo, String callbackData);
    
    /**
     * 取消订单
     * @param orderId 订单ID
     * @param userId 用户ID
     * @param reason 取消原因
     * @return 取消结果
     */
    Result<String> cancelOrder(Long orderId, Long userId, String reason);
    
    /**
     * 确认收餐
     * @param orderId 订单ID
     * @param userId 用户ID
     * @return 确认结果
     */
    Result<String> confirmOrder(Long orderId, Long userId);
    
    /**
     * 获取用户订单列表
     * @param userId 用户ID
     * @param status 订单状态（可选）
     * @param page 页码
     * @param size 每页大小
     * @return 订单列表
     */
    Result<Object> getUserOrders(Long userId, String status, Integer page, Integer size);
    
    /**
     * 获取订单详情
     * @param orderId 订单ID
     * @param userId 用户ID
     * @return 订单详情
     */
    Result<Object> getOrderDetail(Long orderId, Long userId);
    
    /**
     * 获取订单状态
     * @param orderId 订单ID
     * @param userId 用户ID
     * @return 订单状态
     */
    Result<Object> getOrderStatus(Long orderId, Long userId);
    
    /**
     * 获取完整的订单详情（包括菜品、窗口、餐厅信息）
     * @param orderId 订单ID
     * @param userId 用户ID
     * @return 完整订单详情
     */
    Result<Object> getOrderDetailWithFullInfo(Long orderId, Long userId);
    
    /**
     * 根据订单ID获取订单信息
     * @param orderId 订单ID
     * @return 订单信息
     */
    Order getOrderById(Long orderId);
    
    /**
     * 获取用户订单列表（支持筛选和分页）
     * @param userId 用户ID
     * @param status 订单状态（可选）
     * @param startDate 开始日期（可选）
     * @param endDate 结束日期（可选）
     * @param page 页码
     * @param size 每页大小
     * @return 订单列表
     */
    Result<Object> getUserOrdersWithFilter(Long userId, String status, String startDate, String endDate, Integer page, Integer size);
    
    /**
     * 再来一单
     * @param orderId 原订单ID
     * @param userId 用户ID
     * @return 再来一单结果
     */
    Result<Object> reorder(Long orderId, Long userId);

    /**
     * 获取未支付订单列表
     * @param userId 用户ID
     * @param page 页码
     * @param size 每页大小
     * @return 未支付订单列表
     */
    Result<Object> getUnpaidOrders(Long userId, Integer page, Integer size);
} 