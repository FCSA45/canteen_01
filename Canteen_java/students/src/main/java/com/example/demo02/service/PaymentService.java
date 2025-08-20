package com.example.demo02.service;

import com.example.demo02.dto.PaymentRequest;
import com.example.demo02.dto.PaymentResponse;
import com.result.Result;

import java.math.BigDecimal;
import java.util.Map;

/**
 * 支付服务接口
 */
public interface PaymentService {
    
    /**
     * 支付宝支付
     * @param orderId 订单ID
     * @param amount 金额
     * @param subject 商品描述
     * @return 支付响应
     */
    Result<PaymentResponse> alipayPay(Long orderId, BigDecimal amount, String subject);
    
    /**
     * 微信支付
     * @param orderId 订单ID
     * @param amount 金额
     * @param subject 商品描述
     * @return 支付响应
     */
    Result<PaymentResponse> wechatPay(Long orderId, BigDecimal amount, String subject);
    
    /**
     * 余额支付
     * @param userId 用户ID
     * @param orderId 订单ID
     * @param amount 金额
     * @param password 支付密码
     * @return 支付响应
     */
    Result<PaymentResponse> balancePay(Long userId, Long orderId, BigDecimal amount, String password);
    
    /**
     * 查询支付状态
     * @param paymentNo 支付单号
     * @return 支付状态
     */
    Result<String> queryPaymentStatus(String paymentNo);
    
    /**
     * 根据支付单号获取支付记录
     * @param paymentNo 支付单号
     * @return 支付记录详情
     */
    Result<Map<String, Object>> getPaymentByNo(String paymentNo);
    
    /**
     * 处理支付回调
     * @param paymentNo 支付单号
     * @param callbackData 回调数据
     * @return 处理结果
     */
    Result<String> handleCallback(String paymentNo, String callbackData);
    
    /**
     * 退款
     * @param paymentNo 支付单号
     * @param refundAmount 退款金额
     * @param reason 退款原因
     * @return 退款结果
     */
    Result<String> refund(String paymentNo, BigDecimal refundAmount, String reason);
} 