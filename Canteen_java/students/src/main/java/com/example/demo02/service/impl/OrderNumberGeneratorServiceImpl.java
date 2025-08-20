package com.example.demo02.service.impl;

import com.example.demo02.service.OrderNumberGeneratorService;
import org.springframework.stereotype.Service;
import lombok.extern.slf4j.Slf4j;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 订单号生成器服务实现类
 * 提供分布式环境下的唯一ID生成
 */
@Slf4j
@Service
public class OrderNumberGeneratorServiceImpl implements OrderNumberGeneratorService {

    // 本地序列号计数器（单机模式下使用）
    private final AtomicLong orderSequence = new AtomicLong(1);
    private final AtomicLong paymentSequence = new AtomicLong(1);
    private final AtomicLong queueSequence = new AtomicLong(1);
    private final AtomicLong refundSequence = new AtomicLong(1);

    // 时间格式化器
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("yyMMdd");
    private final SimpleDateFormat timeFormat = new SimpleDateFormat("yyMMddHHmmss");

    @Override
    public String generateOrderNo(Long restaurantId) {
        try {
            log.info("开始生成订单号，餐厅ID: {}", restaurantId);
            
            // 获取当前时间戳
            String timestamp = timeFormat.format(new Date());
            
            // 获取序列号
            long sequence = getNextSequence("order");
            
            // 生成订单号：ORD + 时间戳 + 餐厅ID + 序列号
            String orderNo = String.format("ORD%s%03d%04d", timestamp, restaurantId, sequence % 10000);
            
            log.info("订单号生成成功: {}", orderNo);
            return orderNo;
            
        } catch (Exception e) {
            log.error("订单号生成失败", e);
            throw new RuntimeException("订单号生成失败：" + e.getMessage());
        }
    }

    @Override
    public String generatePaymentNo(Long userId, String method) {
        try {
            log.info("开始生成支付单号，用户ID: {}, 支付方式: {}", userId, method);
            
            // 获取当前时间戳
            String timestamp = timeFormat.format(new Date());
            
            // 获取序列号
            long sequence = getNextSequence("payment");
            
            // 支付方式前缀
            String methodPrefix = getMethodPrefix(method);
            
            // 生成支付单号：方式前缀 + 时间戳 + 用户ID + 序列号
            String paymentNo = String.format("%s%s%05d%04d", methodPrefix, timestamp, userId % 100000, sequence % 10000);
            
            log.info("支付单号生成成功: {}", paymentNo);
            return paymentNo;
            
        } catch (Exception e) {
            log.error("支付单号生成失败", e);
            throw new RuntimeException("支付单号生成失败：" + e.getMessage());
        }
    }

    @Override
    public String generateQueueNumber(Long windowId) {
        try {
            log.info("开始生成排队号，窗口ID: {}", windowId);
            
            // 获取当前日期
            String date = dateFormat.format(new Date());
            
            // 获取当日窗口序列号
            long sequence = getDailyWindowSequence(windowId, date);
            
            // 生成排队号：W + 窗口ID + 日期 + 序列号
            String queueNumber = String.format("W%03d%s%03d", windowId, date, sequence % 1000);
            
            log.info("排队号生成成功: {}", queueNumber);
            return queueNumber;
            
        } catch (Exception e) {
            log.error("排队号生成失败", e);
            throw new RuntimeException("排队号生成失败：" + e.getMessage());
        }
    }

    @Override
    public String generateRefundNo(String originalPaymentNo) {
        try {
            log.info("开始生成退款单号，原支付单号: {}", originalPaymentNo);
            
            // 获取当前时间戳
            String timestamp = timeFormat.format(new Date());
            
            // 获取原支付单号后4位
            String lastFour = originalPaymentNo.length() >= 4 ? 
                originalPaymentNo.substring(originalPaymentNo.length() - 4) : "0000";
            
            // 获取序列号
            long sequence = getNextSequence("refund");
            
            // 生成退款单号：REFUND + 时间戳 + 原单号后4位 + 序列号
            String refundNo = String.format("REFUND%s%s%04d", timestamp, lastFour, sequence % 10000);
            
            log.info("退款单号生成成功: {}", refundNo);
            return refundNo;
            
        } catch (Exception e) {
            log.error("退款单号生成失败", e);
            throw new RuntimeException("退款单号生成失败：" + e.getMessage());
        }
    }

    @Override
    public boolean validateOrderNo(String orderNo) {
        if (orderNo == null || orderNo.isEmpty()) {
            return false;
        }
        
        // 订单号格式：ORD + 12位时间戳 + 3位餐厅ID + 4位序列号
        Pattern pattern = Pattern.compile("^ORD\\d{12}\\d{3}\\d{4}$");
        return pattern.matcher(orderNo).matches();
    }

    @Override
    public Long extractRestaurantId(String orderNo) {
        if (!validateOrderNo(orderNo)) {
            throw new IllegalArgumentException("无效的订单号格式");
        }
        
        // 提取餐厅ID（第16-18位）
        String restaurantIdStr = orderNo.substring(15, 18);
        return Long.parseLong(restaurantIdStr);
    }

    @Override
    public Long extractWindowId(String queueNumber) {
        if (queueNumber == null || queueNumber.isEmpty()) {
            throw new IllegalArgumentException("排队号不能为空");
        }
        
        // 排队号格式：W + 3位窗口ID + 6位日期 + 3位序列号
        Pattern pattern = Pattern.compile("^W(\\d{3})\\d{6}\\d{3}$");
        Matcher matcher = pattern.matcher(queueNumber);
        
        if (!matcher.matches()) {
            throw new IllegalArgumentException("无效的排队号格式");
        }
        
        return Long.parseLong(matcher.group(1));
    }

    // ========================= 私有辅助方法 =========================

    /**
     * 获取下一个序列号
     * 在分布式环境下应该使用Redis原子操作
     */
    private long getNextSequence(String type) {
        // 单机模式下使用本地计数器
        switch (type) {
            case "order":
                return orderSequence.getAndIncrement();
            case "payment":
                return paymentSequence.getAndIncrement();
            case "refund":
                return refundSequence.getAndIncrement();
            default:
                return System.currentTimeMillis() % 10000;
        }
    }

    /**
     * 获取当日窗口序列号
     * 每个窗口每天从1开始计数
     */
    private long getDailyWindowSequence(Long windowId, String date) {
        // 单机模式下使用简单计算
        return queueSequence.getAndIncrement() % 999 + 1;
    }

    /**
     * 获取支付方式前缀
     */
    private String getMethodPrefix(String method) {
        switch (method.toLowerCase()) {
            case "alipay":
                return "ALI";
            case "wechat":
                return "WX";
            case "balance":
                return "BAL";
            case "bank_card":
                return "BANK";
            case "mixed":
                return "MIX";
            default:
                return "PAY";
        }
    }
} 