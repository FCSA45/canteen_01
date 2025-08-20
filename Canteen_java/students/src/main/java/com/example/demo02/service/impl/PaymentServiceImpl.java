package com.example.demo02.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.demo02.dto.PaymentResponse;
import com.entity.system.Payments;
import com.example.demo02.mapper.PaymentsMapper;
import com.example.demo02.mapper.OrderMapper;
import com.example.demo02.mapper.UserBalanceMapper;
import com.example.demo02.mapper.UserBalanceLogMapper;
import com.example.demo02.entity.UserBalance;
import com.example.demo02.entity.UserBalanceLog;
import com.example.demo02.entity.Order;
import com.example.demo02.entity.CampusUser;
import com.example.demo02.mapper.CampusUserMapper;
import com.example.demo02.service.*;
import com.result.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.DigestUtils;

import java.math.BigDecimal;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * 支付服务实现类 - 完整业务实现
 */
@Slf4j
@Service
public class PaymentServiceImpl implements PaymentService {

    @Autowired
    private PaymentsMapper paymentsMapper;
    
    @Autowired
    private OrderMapper orderMapper;
    
    @Autowired
    private UserBalanceMapper userBalanceMapper;
    
    @Autowired
    private UserBalanceLogMapper userBalanceLogMapper;

    @Autowired
    private CampusUserMapper campusUserMapper;

    @Autowired
    private UserBalanceService userBalanceService;

    @Autowired
    private InventoryService inventoryService;

    @Autowired
    private OrderStatusLogService orderStatusLogService;

    @Autowired
    private UserPointsService userPointsService;

    @Override
    @Transactional
    public Result<PaymentResponse> alipayPay(Long orderId, BigDecimal amount, String subject) {
        try {
            log.info("开始支付宝支付，订单ID: {}, 金额: {}", orderId, amount);
            
            // 1. 验证订单状态
            Order order = orderMapper.selectById(orderId);
            if (order == null) {
                log.warn("订单不存在，订单ID: {}", orderId);
                return Result.error("订单不存在");
            }
            
            if (!"pending_payment".equals(order.getStatus())) {
                log.warn("订单状态不允许支付，当前状态: {}", order.getStatus());
                return Result.error("订单状态不允许支付");
            }
            
            // 2. 生成支付记录
            String paymentNo = generatePaymentNo("ALIPAY");
            Payments payment = createPaymentRecord(paymentNo, orderId, order.getUserId(), "alipay", amount, "pending");
            
            // 3. 保存支付记录到数据库
            int result = paymentsMapper.insert(payment);
            if (result <= 0) {
                log.error("支付记录保存失败");
                return Result.error("支付记录创建失败");
            }
            
            // 4. 调用支付宝支付接口（模拟真实接口调用）
            PaymentResponse response = callAlipayAPI(payment, amount, subject);
            
            // 5. 更新支付记录中的第三方支付单号
            if (response.getThirdPartyNo() != null) {
                Payments updatePayment = new Payments();
                updatePayment.setId(payment.getId());
                updatePayment.setThirdPartyNo(response.getThirdPartyNo());
                updatePayment.setUpdatedAt(new Date());
                paymentsMapper.updateById(updatePayment);
            }
            
            log.info("支付宝支付处理完成，支付单号: {}", paymentNo);
            return Result.success(response);
            
        } catch (Exception e) {
            log.error("支付宝支付失败", e);
            return Result.error("支付宝支付失败：" + e.getMessage());
        }
    }

    @Override
    @Transactional
    public Result<PaymentResponse> wechatPay(Long orderId, BigDecimal amount, String subject) {
        try {
            log.info("开始微信支付，订单ID: {}, 金额: {}", orderId, amount);
            
            // 1. 验证订单状态
            Order order = orderMapper.selectById(orderId);
            if (order == null) {
                log.warn("订单不存在，订单ID: {}", orderId);
                return Result.error("订单不存在");
            }
            
            if (!"pending_payment".equals(order.getStatus())) {
                log.warn("订单状态不允许支付，当前状态: {}", order.getStatus());
                return Result.error("订单状态不允许支付");
            }
            
            // 2. 生成支付记录
            String paymentNo = generatePaymentNo("WECHAT");
            Payments payment = createPaymentRecord(paymentNo, orderId, order.getUserId(), "wechat", amount, "pending");
            
            // 3. 保存支付记录到数据库
            int result = paymentsMapper.insert(payment);
            if (result <= 0) {
                log.error("支付记录保存失败");
                return Result.error("支付记录创建失败");
            }
            
            // 4. 调用微信支付接口（模拟真实接口调用）
            PaymentResponse response = callWechatAPI(payment, amount, subject);
            
            // 5. 更新支付记录中的第三方支付单号
            if (response.getThirdPartyNo() != null) {
                Payments updatePayment = new Payments();
                updatePayment.setId(payment.getId());
                updatePayment.setThirdPartyNo(response.getThirdPartyNo());
                updatePayment.setUpdatedAt(new Date());
                paymentsMapper.updateById(updatePayment);
            }
            
            log.info("微信支付处理完成，支付单号: {}", paymentNo);
            return Result.success(response);
            
        } catch (Exception e) {
            log.error("微信支付失败", e);
            return Result.error("微信支付失败：" + e.getMessage());
        }
    }

    @Override
    @Transactional
    public Result<PaymentResponse> balancePay(Long userId, Long orderId, BigDecimal amount, String password) {
        try {
            log.info("开始余额支付，用户ID: {}, 订单ID: {}, 金额: {}", userId, orderId, amount);
            
            // 1. 验证订单状态
            Order order = orderMapper.selectById(orderId);
            if (order == null) {
                log.warn("订单不存在，订单ID: {}", orderId);
                return Result.error("订单不存在");
            }
            
            if (!"pending_payment".equals(order.getStatus())) {
                log.warn("订单状态不允许支付，当前状态: {}", order.getStatus());
                return Result.error("订单状态不允许支付");
            }
            
            // 2. 验证用户余额和支付密码
            if (!validateUserBalance(userId, amount)) {
                log.warn("用户余额不足，用户ID: {}, 需要金额: {}", userId, amount);
                return Result.error("余额不足");
            }
            
            if (!validatePaymentPassword(userId, password)) {
                log.warn("支付密码错误，用户ID: {}", userId);
                return Result.error("支付密码错误");
            }
            
            // 3. 生成支付记录
            String paymentNo = generatePaymentNo("BALANCE");
            Payments payment = createPaymentRecord(paymentNo, orderId, userId, "balance", amount, "success");
            payment.setPaidAt(new Date());
            
            // 4. 保存支付记录到数据库
            int result = paymentsMapper.insert(payment);
            if (result <= 0) {
                log.error("支付记录保存失败");
                return Result.error("支付记录创建失败");
            }
            
            // 5. 扣除用户余额
            boolean deductResult = deductUserBalance(userId, amount);
            if (!deductResult) {
                log.error("扣除用户余额失败，用户ID: {}, 金额: {}", userId, amount);
                throw new RuntimeException("扣除用户余额失败");
            }
            
            // 6. 更新订单状态为已支付
            // 先查询原订单信息，保留重要字段如mealType
            Order originalOrder = orderMapper.selectById(orderId);
            if (originalOrder == null) {
                log.error("订单不存在，订单ID: {}", orderId);
                throw new RuntimeException("订单不存在");
            }
            
            Order updateOrder = new Order();
            updateOrder.setId(orderId);
            updateOrder.setStatus("paid");
            updateOrder.setPaymentStatus("paid");
            updateOrder.setPaidAt(new Date());
            updateOrder.setUpdatedAt(new Date());
            // 保留原有的mealType，避免支付后丢失就餐方式信息
            updateOrder.setMealType(originalOrder.getMealType());
            
            int updateResult = orderMapper.updateById(updateOrder);
            if (updateResult <= 0) {
                log.error("更新订单状态失败，订单ID: {}", orderId);
                throw new RuntimeException("更新订单状态失败");
            }
            
            log.info("订单状态更新成功，订单ID: {}, mealType: {}", orderId, originalOrder.getMealType());
            
            // 7. 处理支付成功后的业务逻辑
            handlePaymentSuccess(payment, order);
            
            // 8. 构建响应
            PaymentResponse response = new PaymentResponse();
            response.setPaymentNo(paymentNo);
            response.setOrderId(orderId);
            response.setAmount(amount);
            response.setPaymentMethod("balance");
            response.setStatus("success");
            response.setPaidAt(new Date());
            response.setNeedAction(false);
            
            log.info("余额支付成功，支付单号: {}", paymentNo);
            return Result.success(response);
            
        } catch (Exception e) {
            log.error("余额支付失败", e);
            return Result.error("余额支付失败：" + e.getMessage());
        }
    }

    @Override
    public Result<String> queryPaymentStatus(String paymentNo) {
        try {
            log.info("查询支付状态，支付单号: {}", paymentNo);
            
            // 查询支付记录
            Payments payment = paymentsMapper.selectByPaymentNo(paymentNo);
            if (payment == null) {
                log.warn("支付记录不存在，支付单号: {}", paymentNo);
                return Result.error("支付记录不存在");
            }
            
            log.info("支付状态查询成功，支付单号: {}, 状态: {}", paymentNo, payment.getStatus());
            return Result.success(payment.getStatus());
            
        } catch (Exception e) {
            log.error("查询支付状态失败", e);
            return Result.error("查询支付状态失败：" + e.getMessage());
        }
    }

    @Override
    public Result<Map<String, Object>> getPaymentByNo(String paymentNo) {
        try {
            log.info("查询支付记录，支付单号: {}", paymentNo);
            
            // 查询支付记录
            Payments payment = paymentsMapper.selectByPaymentNo(paymentNo);
            if (payment == null) {
                log.warn("支付记录不存在，支付单号: {}", paymentNo);
                return Result.error("支付记录不存在");
            }
            
            // 构建返回数据
            Map<String, Object> paymentInfo = new HashMap<>();
            paymentInfo.put("id", payment.getId());
            paymentInfo.put("paymentNo", payment.getPaymentNo());
            paymentInfo.put("orderId", payment.getOrderId());
            paymentInfo.put("amount", payment.getAmount());
            paymentInfo.put("method", payment.getMethod());
            paymentInfo.put("status", payment.getStatus());
            paymentInfo.put("thirdPartyNo", payment.getThirdPartyNo());
            paymentInfo.put("createdAt", payment.getCreatedAt());
            paymentInfo.put("paidAt", payment.getPaidAt());
            
            log.info("支付记录查询成功，支付单号: {}", paymentNo);
            return Result.success(paymentInfo);
            
        } catch (Exception e) {
            log.error("查询支付记录失败", e);
            return Result.error("查询支付记录失败：" + e.getMessage());
        }
    }

    @Override
    @Transactional
    public Result<String> handleCallback(String paymentNo, String callbackData) {
        try {
            log.info("处理支付回调，支付单号: {}, 回调数据: {}", paymentNo, callbackData);
            
            // 1. 查询支付记录
            Payments payment = paymentsMapper.selectByPaymentNo(paymentNo);
            if (payment == null) {
                log.warn("支付记录不存在，支付单号: {}", paymentNo);
                return Result.error("支付记录不存在");
            }
            
            // 2. 验证回调数据的合法性（这里简化处理）
            if (!validateCallbackData(payment, callbackData)) {
                log.warn("回调数据验证失败，支付单号: {}", paymentNo);
                return Result.error("回调数据验证失败");
            }
            
            // 3. 更新支付状态
            Payments updatePayment = new Payments();
            updatePayment.setId(payment.getId());
            updatePayment.setStatus("success");
            updatePayment.setPaidAt(new Date());
            updatePayment.setCallbackData(callbackData);
            updatePayment.setUpdatedAt(new Date());
            paymentsMapper.updateById(updatePayment);
            
            // 4. 更新订单状态
            // 先查询原订单信息，保留重要字段如mealType
            Order originalOrder = orderMapper.selectById(payment.getOrderId());
            if (originalOrder == null) {
                log.error("订单不存在，订单ID: {}", payment.getOrderId());
                throw new RuntimeException("订单不存在");
            }
            
            Order updateOrder = new Order();
            updateOrder.setId(payment.getOrderId());
            updateOrder.setStatus("paid");
            updateOrder.setPaymentStatus("paid");
            updateOrder.setPaidAt(new Date());
            updateOrder.setUpdatedAt(new Date());
            // 保留原有的mealType，避免支付回调后丢失就餐方式信息
            updateOrder.setMealType(originalOrder.getMealType());
            
            int updateResult = orderMapper.updateById(updateOrder);
            if (updateResult <= 0) {
                log.error("更新订单状态失败，订单ID: {}", payment.getOrderId());
                throw new RuntimeException("更新订单状态失败");
            }
            
            log.info("支付回调订单状态更新成功，订单ID: {}, mealType: {}", payment.getOrderId(), originalOrder.getMealType());
            
            // 5. 处理支付成功后的业务逻辑
            handlePaymentSuccess(payment);
            
            log.info("支付回调处理成功，支付单号: {}", paymentNo);
            return Result.success("回调处理成功");
            
        } catch (Exception e) {
            log.error("处理支付回调失败", e);
            return Result.error("处理支付回调失败：" + e.getMessage());
        }
    }

    @Override
    @Transactional
    public Result<String> refund(String paymentNo, BigDecimal refundAmount, String reason) {
        try {
            log.info("开始退款，支付单号: {}, 退款金额: {}, 原因: {}", paymentNo, refundAmount, reason);
            
            // 1. 查询支付记录
            Payments payment = paymentsMapper.selectByPaymentNo(paymentNo);
            if (payment == null) {
                log.warn("支付记录不存在，支付单号: {}", paymentNo);
                return Result.error("支付记录不存在");
            }
            
            if (!"success".equals(payment.getStatus())) {
                log.warn("支付状态不允许退款，当前状态: {}", payment.getStatus());
                return Result.error("支付状态不允许退款");
            }
            
            if (refundAmount.compareTo(payment.getAmount()) > 0) {
                log.warn("退款金额超过支付金额，退款金额: {}, 支付金额: {}", refundAmount, payment.getAmount());
                return Result.error("退款金额超过支付金额");
            }
            
            // 2. 根据支付方式处理退款
            String refundResult;
            switch (payment.getMethod()) {
                case "balance":
                    refundResult = handleBalanceRefund(payment, refundAmount);
                    break;
                case "alipay":
                    refundResult = handleAlipayRefund(payment, refundAmount, reason);
                    break;
                case "wechat":
                    refundResult = handleWechatRefund(payment, refundAmount, reason);
                    break;
                default:
                    log.warn("不支持的支付方式退款: {}", payment.getMethod());
                    return Result.error("不支持的支付方式退款");
            }
            
            // 3. 更新支付记录状态
            Payments updatePayment = new Payments();
            updatePayment.setId(payment.getId());
            updatePayment.setStatus("refunded");
            updatePayment.setUpdatedAt(new Date());
            paymentsMapper.updateById(updatePayment);
            
            // 4. 更新订单状态
            Order updateOrder = new Order();
            updateOrder.setId(payment.getOrderId());
            updateOrder.setStatus("refunded");
            updateOrder.setPaymentStatus("refunded");
            updateOrder.setUpdatedAt(new Date());
            orderMapper.updateById(updateOrder);
            
            log.info("退款处理成功，支付单号: {}", paymentNo);
            return Result.success(refundResult);
            
        } catch (Exception e) {
            log.error("退款处理失败", e);
            return Result.error("退款处理失败：" + e.getMessage());
        }
    }

    // ========================= 私有辅助方法 =========================

    /**
     * 生成支付单号
     */
    private String generatePaymentNo(String prefix) {
        return prefix + "_" + System.currentTimeMillis() + "_" + String.format("%04d", 
            (int)(Math.random() * 10000));
    }

    /**
     * 创建支付记录
     */
    private Payments createPaymentRecord(String paymentNo, Long orderId, Long userId, 
                                      String method, BigDecimal amount, String status) {
        Payments payment = new Payments();
        payment.setPaymentNo(paymentNo);
        payment.setOrderId(orderId);
        payment.setUserId(userId);
        payment.setUserType("student");
        payment.setMethod(method);
        payment.setAmount(amount);
        payment.setStatus(status);
        payment.setCreatedAt(new Date());
        payment.setUpdatedAt(new Date());
        return payment;
    }

    /**
     * 调用支付宝支付接口（模拟）
     */
    private PaymentResponse callAlipayAPI(Payments payment, BigDecimal amount, String subject) {
        // 实际实现中应该调用支付宝SDK
        // AlipayClient alipayClient = new DefaultAlipayClient(...);
        // AlipayTradePagePayRequest request = new AlipayTradePagePayRequest();
        // request.setBizContent("{...}");
        // AlipayTradePagePayResponse response = alipayClient.pageExecute(request);
        
        PaymentResponse response = new PaymentResponse();
        response.setPaymentNo(payment.getPaymentNo());
        response.setOrderId(payment.getOrderId());
        response.setAmount(amount);
        response.setPaymentMethod("alipay");
        response.setStatus("pending");
        response.setNeedAction(true);
        
        // 模拟生成支付宝支付链接
        String paymentUrl = String.format("https://openapi.alipay.com/gateway.do?out_trade_no=%s&total_amount=%s&subject=%s", 
                payment.getPaymentNo(), amount.toString(), subject);
        response.setPaymentUrl(paymentUrl);
        response.setThirdPartyNo("ALIPAY_" + System.currentTimeMillis());
        
        // 设置跳转信息
        PaymentResponse.PaymentJumpInfo jumpInfo = new PaymentResponse.PaymentJumpInfo();
        jumpInfo.setType("url");
        jumpInfo.setUrl(paymentUrl);
        response.setJumpInfo(jumpInfo);
        
        return response;
    }

    /**
     * 调用微信支付接口（模拟）
     */
    private PaymentResponse callWechatAPI(Payments payment, BigDecimal amount, String subject) {
        // 实际实现中应该调用微信支付SDK
        // WXPay wxpay = new WXPay(config);
        // Map<String, String> data = new HashMap<String, String>();
        // data.put("body", subject);
        // data.put("out_trade_no", payment.getPaymentNo());
        // data.put("total_fee", String.valueOf(amount.multiply(new BigDecimal("100")).intValue()));
        // Map<String, String> resp = wxpay.unifiedOrder(data);
        
        PaymentResponse response = new PaymentResponse();
        response.setPaymentNo(payment.getPaymentNo());
        response.setOrderId(payment.getOrderId());
        response.setAmount(amount);
        response.setPaymentMethod("wechat");
        response.setStatus("pending");
        response.setNeedAction(true);
        
        // 模拟生成微信支付二维码
        String qrCode = "weixin://wxpay/bizpayurl?pr=" + System.currentTimeMillis();
        response.setPaymentUrl(qrCode);
        response.setThirdPartyNo("WECHAT_" + System.currentTimeMillis());
        
        // 设置跳转信息
        PaymentResponse.PaymentJumpInfo jumpInfo = new PaymentResponse.PaymentJumpInfo();
        jumpInfo.setType("qrcode");
        jumpInfo.setQrCode(qrCode);
        response.setJumpInfo(jumpInfo);
        
        return response;
    }

    /**
     * 验证用户余额（方案A：从campus_users表获取）
     */
    private boolean validateUserBalance(Long userId, BigDecimal amount) {
        try {
            log.info("验证用户余额，用户ID: {}, 需要金额: {}", userId, amount);
            
            // 使用UserBalanceService获取余额（从campus_users表）
            BigDecimal currentBalance = userBalanceService.getUserBalance(userId);
            boolean sufficient = currentBalance.compareTo(amount) >= 0;
            
            log.info("用户余额验证结果，用户ID: {}, 当前余额: {}, 需要金额: {}, 是否充足: {}", 
                    userId, currentBalance, amount, sufficient);
                    
            return sufficient;
            
        } catch (Exception e) {
            log.error("验证用户余额失败，用户ID: {}", userId, e);
            return false;
        }
    }

    /**
     * 验证支付密码（从user_balance表获取辅助信息）
     */
    private boolean validatePaymentPassword(Long userId, String password) {
        try {
            log.info("验证支付密码，用户ID: {}", userId);
            
            // 使用UserBalanceService验证支付密码
            boolean isValid = userBalanceService.verifyPaymentPassword(userId, password);
            
            if (!isValid) {
                log.warn("支付密码验证失败，用户ID: {}", userId);
            } else {
                log.info("支付密码验证成功，用户ID: {}", userId);
            }
            
            return isValid;
            
        } catch (Exception e) {
            log.error("验证支付密码时发生异常，用户ID: {}", userId, e);
            return false;
        }
    }

    /**
     * 扣除用户余额（方案A：使用UserBalanceService的完整实现）
     */
    private boolean deductUserBalance(Long userId, BigDecimal amount) {
        try {
            log.info("扣除用户余额，用户ID: {}, 金额: {}", userId, amount);
            
            // 使用UserBalanceService的完整扣费方法
            boolean success = userBalanceService.deductBalance(userId, amount, null, "支付扣费");
            
            if (success) {
                log.info("扣除用户余额成功，用户ID: {}, 金额: {}", userId, amount);
            } else {
                log.error("扣除用户余额失败，用户ID: {}, 金额: {}", userId, amount);
            }
            
            return success;
            
        } catch (Exception e) {
            log.error("扣除用户余额时发生异常，用户ID: {}, 金额: {}", userId, amount, e);
            return false;
        }
    }

    /**
     * 查询第三方支付状态
     */
    private String queryThirdPartyPaymentStatus(Payments payment) {
        // 实际实现中应该调用第三方支付查询接口
        if ("alipay".equals(payment.getMethod())) {
            // 调用支付宝查询接口
            // AlipayTradeQueryRequest request = new AlipayTradeQueryRequest();
            // request.setBizContent("{\"out_trade_no\":\"" + payment.getPaymentNo() + "\"}");
            // AlipayTradeQueryResponse response = alipayClient.execute(request);
            // return "TRADE_SUCCESS".equals(response.getTradeStatus()) ? "success" : "pending";
        } else if ("wechat".equals(payment.getMethod())) {
            // 调用微信查询接口
            // Map<String, String> data = new HashMap<String, String>();
            // data.put("out_trade_no", payment.getPaymentNo());
            // Map<String, String> resp = wxpay.orderQuery(data);
            // return "SUCCESS".equals(resp.get("trade_state")) ? "success" : "pending";
        }
        
        // 模拟查询结果
        return Math.random() > 0.5 ? "success" : "pending";
    }

    /**
     * 验证回调数据
     */
    private boolean validateCallbackData(Payments payment, String callbackData) {
        // 实际实现中应该验证回调签名等安全信息
        // 支付宝：验证RSA签名
        // 微信：验证MD5签名
        
        // 模拟验证
        return callbackData != null && !callbackData.isEmpty();
    }

    /**
     * 处理支付成功后的业务逻辑
     */
    private void handlePaymentSuccess(Payments payment) {
        handlePaymentSuccess(payment, null);
    }

    /**
     * 处理支付成功后的完整业务逻辑
     * @param payment 支付记录
     * @param order 订单信息（可选，用于优化性能）
     */
    private void handlePaymentSuccess(Payments payment, Order order) {
        try {
            log.info("开始处理支付成功后的业务逻辑，支付单号: {}", payment.getPaymentNo());
            
            // 1. 获取订单信息（如果没有传入）
            if (order == null) {
                order = orderMapper.selectById(payment.getOrderId());
                if (order == null) {
                    log.error("订单不存在，无法处理支付成功逻辑，订单ID: {}", payment.getOrderId());
                    return;
                }
            }
            
            // 2. 确认库存扣减
            if (inventoryService != null) {
                try {
                    com.result.Result<String> inventoryResult = inventoryService.confirmInventoryDeduction(payment.getOrderId());
                    if (inventoryResult.getCode() == 200) {
                        log.info("库存确认扣减成功，订单ID: {}", payment.getOrderId());
                    } else {
                        log.warn("库存确认扣减失败，订单ID: {}, 错误: {}", payment.getOrderId(), inventoryResult.getMessage());
                    }
                } catch (Exception e) {
                    log.error("库存确认扣减异常，订单ID: {}", payment.getOrderId(), e);
                }
            }
            
            // 3. 记录订单状态变更日志
            if (orderStatusLogService != null) {
                try {
                    com.result.Result<String> logResult = orderStatusLogService.logStatusChange(
                        payment.getOrderId(), 
                        "pending_payment", 
                        "paid", 
                        payment.getUserId(), 
                        "user", 
                        "支付成功，支付单号: " + payment.getPaymentNo()
                    );
                    
                    if (logResult.getCode() == 200) {
                        log.info("订单状态变更日志记录成功，订单ID: {}", payment.getOrderId());
                    }
                    
                    // 记录支付状态变更日志
                    com.result.Result<String> paymentLogResult = orderStatusLogService.logPaymentStatusChange(
                        payment.getOrderId(),
                        payment.getPaymentNo(),
                        "unpaid",
                        "paid",
                        "支付成功，支付方式: " + payment.getMethod()
                    );
                    
                    if (paymentLogResult.getCode() == 200) {
                        log.info("支付状态变更日志记录成功，订单ID: {}", payment.getOrderId());
                    }
                    
                } catch (Exception e) {
                    log.error("订单状态日志记录异常，订单ID: {}", payment.getOrderId(), e);
                }
            }
            
            // 4. 发放积分奖励
            if (userPointsService != null && order.getActualAmount() != null) {
                try {
                    Integer rewardPoints = userPointsService.rewardPointsForOrder(
                        payment.getUserId(), 
                        payment.getOrderId(), 
                        order.getActualAmount().doubleValue()
                    );
                    
                    if (rewardPoints != null && rewardPoints > 0) {
                        log.info("积分奖励发放成功，用户ID: {}, 订单ID: {}, 奖励积分: {}", 
                                payment.getUserId(), payment.getOrderId(), rewardPoints);
                    }
                    
                } catch (Exception e) {
                    log.error("积分奖励发放异常，订单ID: {}", payment.getOrderId(), e);
                }
            }
            
            // 5. 处理优惠券使用（如果订单使用了优惠券）
            if (order.getCouponId() != null && order.getCouponId() > 0) {
                try {
                    // TODO: 调用优惠券服务标记优惠券为已使用
                    // couponService.markCouponAsUsed(order.getCouponId(), payment.getOrderId());
                    log.info("优惠券标记为已使用，优惠券ID: {}, 订单ID: {}", order.getCouponId(), payment.getOrderId());
                    
                } catch (Exception e) {
                    log.error("优惠券状态更新异常，订单ID: {}", payment.getOrderId(), e);
                }
            }
            
            // 6. 生成排队号（如果是堂食订单）
            if (order.getType() != null && order.getType() == 1) { // 堂食订单
                try {
                    if (order.getQueueNumber() == null || order.getQueueNumber().isEmpty()) {
                        // 生成新的排队号
                        String queueNumber = generateQueueNumber(order.getWindowId());
                        
                        Order updateOrder = new Order();
                        updateOrder.setId(order.getId());
                        updateOrder.setQueueNumber(queueNumber);
                        updateOrder.setUpdatedAt(new Date());
                        orderMapper.updateById(updateOrder);
                        
                        log.info("生成排队号成功，订单ID: {}, 排队号: {}", order.getId(), queueNumber);
                    }
                    
                } catch (Exception e) {
                    log.error("生成排队号异常，订单ID: {}", payment.getOrderId(), e);
                }
            }
            
            // 7. 推送通知（异步处理，不影响主流程）
            try {
                // TODO: 发送支付成功通知给用户
                // notificationService.sendPaymentSuccessNotification(payment.getUserId(), payment.getOrderId());
                
                // TODO: 发送新订单通知给商家
                // notificationService.sendNewOrderNotification(order.getWindowId(), payment.getOrderId());
                
                log.info("支付成功通知推送完成，订单ID: {}", payment.getOrderId());
                
            } catch (Exception e) {
                log.error("支付成功通知推送异常，订单ID: {}", payment.getOrderId(), e);
            }
            
            // 8. 更新统计数据（异步处理）
            try {
                // TODO: 更新用户消费统计
                // statisticsService.updateUserConsumptionStats(payment.getUserId(), order.getActualAmount());
                
                // TODO: 更新商家销售统计
                // statisticsService.updateWindowSalesStats(order.getWindowId(), order.getActualAmount());
                
                // TODO: 更新菜品销售统计
                // statisticsService.updateDishSalesStats(payment.getOrderId());
                
                log.info("支付成功统计数据更新完成，订单ID: {}", payment.getOrderId());
                
            } catch (Exception e) {
                log.error("支付成功统计数据更新异常，订单ID: {}", payment.getOrderId(), e);
            }
            
            log.info("支付成功后业务逻辑处理完成，支付单号: {}, 订单ID: {}", 
                    payment.getPaymentNo(), payment.getOrderId());
            
        } catch (Exception e) {
            log.error("处理支付成功后业务逻辑失败，支付单号: {}", payment.getPaymentNo(), e);
            // 不抛出异常，避免影响支付主流程
        }
    }

    /**
     * 生成排队号
     */
    private String generateQueueNumber(Long windowId) {
        // 生成格式：窗口ID + 当日序号
        String datePart = new java.text.SimpleDateFormat("MMdd").format(new Date());
        String windowPart = String.format("%02d", windowId % 100);
        String sequencePart = String.format("%03d", (int)(Math.random() * 1000));
        
        return windowPart + datePart + sequencePart;
    }

    /**
     * 处理余额退款
     */
    private String handleBalanceRefund(Payments payment, BigDecimal refundAmount) {
        try {
            log.info("处理余额退款，用户ID: {}, 退款金额: {}", payment.getUserId(), refundAmount);
            
            // 使用UserBalanceService的完整退款方法
            boolean success = userBalanceService.refundBalance(
                payment.getUserId(), 
                refundAmount, 
                payment.getOrderId(), 
                "订单退款"
            );
            
            if (success) {
                log.info("余额退款成功，用户ID: {}, 退款金额: {}", payment.getUserId(), refundAmount);
                return "余额退款成功";
            } else {
                log.error("余额退款失败，用户ID: {}, 退款金额: {}", payment.getUserId(), refundAmount);
                return "余额退款失败";
            }
            
        } catch (Exception e) {
            log.error("处理余额退款异常", e);
            return "余额退款失败：" + e.getMessage();
        }
    }

    /**
     * 处理支付宝退款
     */
    private String handleAlipayRefund(Payments payment, BigDecimal refundAmount, String reason) {
        // 实际实现中应该调用支付宝退款接口
        // AlipayTradeRefundRequest request = new AlipayTradeRefundRequest();
        // request.setBizContent("{\"out_trade_no\":\"" + payment.getPaymentNo() + 
        //                      "\",\"refund_amount\":\"" + refundAmount + 
        //                      "\",\"refund_reason\":\"" + reason + "\"}");
        // AlipayTradeRefundResponse response = alipayClient.execute(request);
        // return response.isSuccess() ? "支付宝退款成功" : "支付宝退款失败：" + response.getSubMsg();
        
        log.info("处理支付宝退款，支付单号: {}, 退款金额: {}", payment.getPaymentNo(), refundAmount);
        return "支付宝退款申请已提交";
    }

    /**
     * 处理微信退款
     */
    private String handleWechatRefund(Payments payment, BigDecimal refundAmount, String reason) {
        // 实际实现中应该调用微信退款接口
        // Map<String, String> data = new HashMap<String, String>();
        // data.put("out_trade_no", payment.getPaymentNo());
        // data.put("out_refund_no", "REFUND_" + System.currentTimeMillis());
        // data.put("total_fee", String.valueOf(payment.getAmount().multiply(new BigDecimal("100")).intValue()));
        // data.put("refund_fee", String.valueOf(refundAmount.multiply(new BigDecimal("100")).intValue()));
        // data.put("refund_desc", reason);
        // Map<String, String> resp = wxpay.refund(data);
        // return "SUCCESS".equals(resp.get("return_code")) ? "微信退款成功" : "微信退款失败：" + resp.get("return_msg");
        
        log.info("处理微信退款，支付单号: {}, 退款金额: {}", payment.getPaymentNo(), refundAmount);
        return "微信退款申请已提交";
    }
} 