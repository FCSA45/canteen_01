package com.example.demo02.service.impl;

import com.example.demo02.mapper.UserBalanceMapper;
import com.example.demo02.service.UserWalletService;
import com.result.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 用户钱包服务实现类
 */
@Service
public class UserWalletServiceImpl implements UserWalletService {
    
    @Autowired
    private UserBalanceMapper userBalanceMapper;
    
    @Override
    public Result<Map<String, Object>> getUserBalance(Long userId) {
        try {
            // 获取用户余额信息
            Map<String, Object> balanceInfo = userBalanceMapper.getUserBalanceInfo(userId);
            
            if (balanceInfo == null) {
                // 如果用户没有余额记录，创建默认记录
                balanceInfo = new HashMap<>();
                balanceInfo.put("balance", BigDecimal.ZERO);
                balanceInfo.put("frozenBalance", BigDecimal.ZERO);
                balanceInfo.put("totalRecharge", BigDecimal.ZERO);
                balanceInfo.put("totalConsumption", BigDecimal.ZERO);
                balanceInfo.put("status", "normal");
            }
            
            return Result.success(balanceInfo);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("获取用户余额失败：" + e.getMessage());
        }
    }
    
    @Override
    public Result<Map<String, Object>> getUserBalanceLogs(Long userId, Integer page, Integer size, 
                                                          String type, String startDate, String endDate) {
        try {
            if (page == null || page <= 0) page = 1;
            if (size == null || size <= 0) size = 10;
            
            int offset = (page - 1) * size;
            
            // 查询余额日志
            List<Map<String, Object>> logs = userBalanceMapper.getUserBalanceLogsPage(
                userId, offset, size, type, startDate, endDate);
            
            // 查询总数
            Integer total = userBalanceMapper.countUserBalanceLogs(userId, type, startDate, endDate);
            
            // 计算分页信息
            int totalPages = (total + size - 1) / size;
            
            Map<String, Object> result = new HashMap<>();
            result.put("records", logs);
            result.put("total", total);
            result.put("pages", totalPages);
            result.put("current", page);
            result.put("size", size);
            result.put("hasNext", page < totalPages);
            result.put("hasPrevious", page > 1);
            
            return Result.success(result);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("获取余额日志失败：" + e.getMessage());
        }
    }
    
    @Override
    public Result<Map<String, Object>> getUserConsumptionStats(Long userId, String period) {
        try {
            LocalDate now = LocalDate.now();
            LocalDate startDate;
            
            // 根据统计周期确定开始日期
            switch (period) {
                case "month":
                    startDate = now.withDayOfMonth(1);
                    break;
                case "quarter":
                    int currentMonth = now.getMonthValue();
                    int quarterStartMonth = ((currentMonth - 1) / 3) * 3 + 1;
                    startDate = now.withMonth(quarterStartMonth).withDayOfMonth(1);
                    break;
                case "year":
                    startDate = now.withDayOfYear(1);
                    break;
                default:
                    startDate = now.withDayOfMonth(1); // 默认为当月
            }
            
            String startDateStr = startDate.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
            String endDateStr = now.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
            
            // 获取消费统计
            Map<String, Object> stats = userBalanceMapper.getUserConsumptionStats(
                userId, startDateStr, endDateStr);
            
            if (stats == null) {
                stats = new HashMap<>();
                stats.put("totalConsumption", BigDecimal.ZERO);
                stats.put("totalRecharge", BigDecimal.ZERO);
                stats.put("transactionCount", 0);
            }
            
            // 添加周期信息
            stats.put("period", period);
            stats.put("startDate", startDateStr);
            stats.put("endDate", endDateStr);
            
            return Result.success(stats);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("获取消费统计失败：" + e.getMessage());
        }
    }
    
    @Override
    public Result<Map<String, Object>> rechargeBalance(Long userId, BigDecimal amount, String paymentMethod) {
        try {
            // 这里应该集成支付系统，目前返回模拟结果
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("orderId", "R" + System.currentTimeMillis());
            result.put("amount", amount);
            result.put("paymentMethod", paymentMethod);
            result.put("message", "充值订单创建成功，请完成支付");
            
            return Result.success(result);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("创建充值订单失败：" + e.getMessage());
        }
    }
    
    @Override
    public Result<Boolean> checkBalanceSufficient(Long userId, BigDecimal amount) {
        try {
            Map<String, Object> balanceInfo = userBalanceMapper.getUserBalanceInfo(userId);
            
            if (balanceInfo == null) {
                return Result.success(false);
            }
            
            BigDecimal balance = (BigDecimal) balanceInfo.get("balance");
            boolean sufficient = balance != null && balance.compareTo(amount) >= 0;
            
            return Result.success(sufficient);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("检查余额失败：" + e.getMessage());
        }
    }
} 