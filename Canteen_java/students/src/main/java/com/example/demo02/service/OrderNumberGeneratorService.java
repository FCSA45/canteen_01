package com.example.demo02.service;

/**
 * 订单号生成器服务接口
 * 负责生成全局唯一的订单号和排队号
 */
public interface OrderNumberGeneratorService {
    
    /**
     * 生成订单号
     * 格式：ORD + 时间戳 + 餐厅ID + 序列号
     * @param restaurantId 餐厅ID
     * @return 订单号
     */
    String generateOrderNo(Long restaurantId);
    
    /**
     * 生成支付单号
     * 格式：PAY + 时间戳 + 用户ID + 序列号
     * @param userId 用户ID
     * @param method 支付方式
     * @return 支付单号
     */
    String generatePaymentNo(Long userId, String method);
    
    /**
     * 生成排队号
     * 格式：W + 窗口ID + 日期 + 序列号
     * @param windowId 窗口ID
     * @return 排队号
     */
    String generateQueueNumber(Long windowId);
    
    /**
     * 生成退款单号
     * 格式：REFUND + 时间戳 + 原支付单号后4位 + 序列号
     * @param originalPaymentNo 原支付单号
     * @return 退款单号
     */
    String generateRefundNo(String originalPaymentNo);
    
    /**
     * 验证订单号格式是否正确
     * @param orderNo 订单号
     * @return 是否有效
     */
    boolean validateOrderNo(String orderNo);
    
    /**
     * 从订单号中提取餐厅ID
     * @param orderNo 订单号
     * @return 餐厅ID
     */
    Long extractRestaurantId(String orderNo);
    
    /**
     * 从排队号中提取窗口ID
     * @param queueNumber 排队号
     * @return 窗口ID
     */
    Long extractWindowId(String queueNumber);
} 