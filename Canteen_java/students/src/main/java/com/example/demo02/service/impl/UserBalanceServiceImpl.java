package com.example.demo02.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.demo02.entity.CampusUser;
import com.example.demo02.entity.UserBalance;
import com.example.demo02.entity.UserBalanceLog;
import com.example.demo02.mapper.CampusUserMapper;
import com.example.demo02.mapper.UserBalanceMapper;
import com.example.demo02.mapper.UserBalanceLogMapper;
import com.example.demo02.service.UserBalanceService;
import com.result.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.DigestUtils;

import java.math.BigDecimal;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 用户余额服务实现类
 * 
 * 设计原则：
 * 1. campus_users表作为唯一的余额数据源
 * 2. user_balance表仅用于存储支付密码、账户状态等辅助信息
 * 3. user_balance_logs表用于审计日志
 * 4. 消除数据冗余，避免不一致问题
 */
@Slf4j
@Service
public class UserBalanceServiceImpl implements UserBalanceService {

    @Autowired
    private CampusUserMapper campusUserMapper;
    
    @Autowired
    private UserBalanceMapper userBalanceMapper;
    
    @Autowired
    private UserBalanceLogMapper userBalanceLogMapper;

    @Override
    public BigDecimal getUserBalance(Long userId) {
        try {
            log.info("获取用户余额信息，用户ID: {}", userId);
            
            // 直接从campus_users表获取余额（单一数据源）
            CampusUser campusUser = campusUserMapper.selectById(userId);
            if (campusUser == null) {
                log.warn("用户不存在，用户ID: {}", userId);
                return BigDecimal.ZERO;
            }
            
            BigDecimal balance = campusUser.getBalance() != null ? campusUser.getBalance() : BigDecimal.ZERO;
            log.info("获取用户余额成功，用户ID: {}, 余额: {}", userId, balance);
            
            return balance;
            
        } catch (Exception e) {
            log.error("获取用户余额失败", e);
            return BigDecimal.ZERO;
        }
    }

    @Override
    public boolean verifyPaymentPassword(Long userId, String paymentPassword) {
        try {
            log.info("验证支付密码，用户ID: {}", userId);
            
            if (paymentPassword == null || paymentPassword.isEmpty()) {
                return false;
            }

            // 从user_balance表获取支付密码（辅助功能）
            UserBalance userBalance = userBalanceMapper.selectByUserId(userId);
            if (userBalance == null || userBalance.getPaymentPassword() == null) {
                return false;
            }
            
            String encryptedPassword = DigestUtils.md5DigestAsHex(paymentPassword.getBytes());
            return encryptedPassword.equals(userBalance.getPaymentPassword());
            
        } catch (Exception e) {
            log.error("验证支付密码失败", e);
            return false;
        }
    }

    @Override
    public boolean hasEnoughBalance(Long userId, BigDecimal amount) {
        try {
            BigDecimal currentBalance = getUserBalance(userId);
            return currentBalance.compareTo(amount) >= 0;
        } catch (Exception e) {
            log.error("检查用户余额失败", e);
            return false;
        }
    }

    @Override
    @Transactional
    public boolean rechargeBalance(Long userId, BigDecimal amount, String paymentMethod, String remark) {
        try {
            log.info("用户充值余额，用户ID: {}, 金额: {}, 支付方式: {}", userId, amount, paymentMethod);
            
            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                log.error("充值金额必须大于0，用户ID: {}, 金额: {}", userId, amount);
                return false;
            }
            
            // 获取当前余额（从campus_users表）
            CampusUser campusUser = campusUserMapper.selectById(userId);
            if (campusUser == null) {
                log.error("用户不存在，用户ID: {}", userId);
                return false;
            }
            
            BigDecimal balanceBefore = campusUser.getBalance() != null ? campusUser.getBalance() : BigDecimal.ZERO;
            BigDecimal balanceAfter = balanceBefore.add(amount);
            
            // 更新campus_users表余额（单一数据源）
            int updateResult = campusUserMapper.updateUserBalance(userId, balanceAfter);
            if (updateResult <= 0) {
                log.error("更新用户余额失败，用户ID: {}", userId);
                return false;
            }
            
            // 更新user_balance表的统计信息（如果存在）
            updateUserBalanceStats(userId, amount, "recharge");
            
            // 记录充值日志
            recordBalanceLog(userId, "recharge", amount, balanceBefore, balanceAfter, 
                           remark != null ? remark : "余额充值", "recharge", null);
            
            log.info("用户充值成功，用户ID: {}, 充值金额: {}, 余额变化: {} -> {}", 
                    userId, amount, balanceBefore, balanceAfter);
            return true;
            
        } catch (Exception e) {
            log.error("用户充值失败", e);
            return false;
        }
    }

    @Override
    @Transactional
    public boolean deductBalance(Long userId, BigDecimal amount, Long orderId, String remark) {
        try {
            log.info("扣除用户余额，用户ID: {}, 金额: {}, 订单ID: {}", userId, amount, orderId);
            
            // 检查campus_users表的余额（单一数据源）
            CampusUser campusUser = campusUserMapper.selectById(userId);
            if (campusUser == null) {
                log.error("用户不存在，用户ID: {}", userId);
                return false;
            }
            
            BigDecimal balanceBefore = campusUser.getBalance() != null ? campusUser.getBalance() : BigDecimal.ZERO;
            if (balanceBefore.compareTo(amount) < 0) {
                log.warn("用户余额不足，用户ID: {}, 需要金额: {}, 当前余额: {}", userId, amount, balanceBefore);
                return false;
            }
            
            BigDecimal balanceAfter = balanceBefore.subtract(amount);
            
            // 更新campus_users表余额（单一数据源）
            int updateResult = campusUserMapper.updateUserBalance(userId, balanceAfter);
            if (updateResult <= 0) {
                log.error("更新用户余额失败，用户ID: {}", userId);
                return false;
            }
            
            // 更新user_balance表的统计信息（如果存在）
            updateUserBalanceStats(userId, amount, "payment");
            
            // 记录扣费日志
            recordBalanceLog(userId, "payment", amount.negate(), balanceBefore, balanceAfter, 
                           remark != null ? remark : "订单支付", "order", orderId);
            
            log.info("扣除用户余额成功，用户ID: {}, 扣除金额: {}, 余额变化: {} -> {}", 
                    userId, amount, balanceBefore, balanceAfter);
            return true;
            
        } catch (Exception e) {
            log.error("扣除用户余额失败", e);
            return false;
        }
    }

    @Override
    @Transactional
    public boolean refundBalance(Long userId, BigDecimal amount, Long orderId, String remark) {
        try {
            log.info("退款用户余额，用户ID: {}, 金额: {}, 订单ID: {}", userId, amount, orderId);
            
            // 获取当前余额（从campus_users表）
            CampusUser campusUser = campusUserMapper.selectById(userId);
            if (campusUser == null) {
                log.error("用户不存在，用户ID: {}", userId);
                return false;
            }
            
            BigDecimal balanceBefore = campusUser.getBalance() != null ? campusUser.getBalance() : BigDecimal.ZERO;
            BigDecimal balanceAfter = balanceBefore.add(amount);
            
            // 更新campus_users表余额（单一数据源）
            int updateResult = campusUserMapper.updateUserBalance(userId, balanceAfter);
            if (updateResult <= 0) {
                log.error("更新用户余额失败，用户ID: {}", userId);
                return false;
            }
            
            // 记录退款日志
            recordBalanceLog(userId, "refund", amount, balanceBefore, balanceAfter, 
                           remark != null ? remark : "订单退款", "order", orderId);
            
            log.info("退款用户余额成功，用户ID: {}, 退款金额: {}, 余额变化: {} -> {}", 
                    userId, amount, balanceBefore, balanceAfter);
            return true;
            
        } catch (Exception e) {
            log.error("退款用户余额失败", e);
            return false;
        }
    }

    @Override
    @Transactional
    public boolean setPaymentPassword(Long userId, String paymentPassword) {
        try {
            log.info("设置支付密码，用户ID: {}", userId);
            
            if (paymentPassword == null || paymentPassword.length() < 6) {
                log.warn("支付密码长度不足，用户ID: {}", userId);
                return false;
            }
            
            // 确保user_balance记录存在
            UserBalance userBalance = userBalanceMapper.selectByUserId(userId);
            if (userBalance == null) {
                createUserBalanceAccount(userId);
                userBalance = userBalanceMapper.selectByUserId(userId);
            }
            
            // 加密密码
            String encryptedPassword = DigestUtils.md5DigestAsHex(paymentPassword.getBytes());
            
            // 更新支付密码
            userBalance.setPaymentPassword(encryptedPassword);
            userBalance.setUpdatedAt(new Date());
            
            int updateResult = userBalanceMapper.updateById(userBalance);
            return updateResult > 0;
            
        } catch (Exception e) {
            log.error("设置支付密码失败", e);
            return false;
        }
    }

    @Override
    public List<UserBalanceLog> getUserBalanceLogs(Long userId, Integer limit) {
        try {
            log.info("获取用户余额记录，用户ID: {}, 限制数量: {}", userId, limit);
            return userBalanceLogMapper.selectUserBalanceLogs(userId, limit);
        } catch (Exception e) {
            log.error("获取用户余额记录失败", e);
            return List.of();
        }
    }

    @Override
    @Transactional
    public boolean freezeBalance(Long userId, BigDecimal amount, String reason) {
        try {
            log.info("冻结用户余额，用户ID: {}, 金额: {}, 原因: {}", userId, amount, reason);
            
            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                log.error("冻结金额必须大于0，用户ID: {}, 金额: {}", userId, amount);
                return false;
            }
            
            // 检查campus_users表的可用余额（单一数据源）
            CampusUser campusUser = campusUserMapper.selectById(userId);
            if (campusUser == null) {
                log.error("用户不存在，用户ID: {}", userId);
                return false;
            }
            
            BigDecimal currentBalance = campusUser.getBalance() != null ? campusUser.getBalance() : BigDecimal.ZERO;
            if (currentBalance.compareTo(amount) < 0) {
                log.warn("用户余额不足以冻结，用户ID: {}, 需要冻结: {}, 当前余额: {}", userId, amount, currentBalance);
                return false;
            }
            
            // 确保user_balance记录存在
            UserBalance userBalance = userBalanceMapper.selectByUserId(userId);
            if (userBalance == null) {
                createUserBalanceAccount(userId);
                userBalance = userBalanceMapper.selectByUserId(userId);
            }
            
            // 从campus_users扣除余额，增加user_balance的冻结余额
            BigDecimal newBalance = currentBalance.subtract(amount);
            BigDecimal newFrozenBalance = userBalance.getFrozenBalance().add(amount);
            
            // 更新campus_users表余额
            int updateCampusResult = campusUserMapper.updateUserBalance(userId, newBalance);
            if (updateCampusResult <= 0) {
                log.error("更新用户余额失败，用户ID: {}", userId);
                return false;
            }
            
            // 更新user_balance表的冻结余额
            userBalance.setFrozenBalance(newFrozenBalance);
            userBalance.setUpdatedAt(new Date());
            int updateBalanceResult = userBalanceMapper.updateById(userBalance);
            if (updateBalanceResult <= 0) {
                log.error("更新用户冻结余额失败，用户ID: {}", userId);
                // 回滚campus_users的更新
                campusUserMapper.updateUserBalance(userId, currentBalance);
                return false;
            }
            
            // 记录冻结日志
            recordBalanceLog(userId, "freeze", amount.negate(), currentBalance, newBalance, 
                           reason != null ? reason : "余额冻结", "freeze", null);
            
            log.info("冻结用户余额成功，用户ID: {}, 冻结金额: {}, 余额变化: {} -> {}, 冻结余额: {}", 
                    userId, amount, currentBalance, newBalance, newFrozenBalance);
            return true;
            
        } catch (Exception e) {
            log.error("冻结用户余额失败", e);
            return false;
        }
    }

    @Override
    @Transactional
    public boolean unfreezeBalance(Long userId, BigDecimal amount, String reason) {
        try {
            log.info("解冻用户余额，用户ID: {}, 金额: {}, 原因: {}", userId, amount, reason);
            
            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                log.error("解冻金额必须大于0，用户ID: {}, 金额: {}", userId, amount);
                return false;
            }
            
            // 检查user_balance表的冻结余额
            UserBalance userBalance = userBalanceMapper.selectByUserId(userId);
            if (userBalance == null) {
                log.error("用户余额账户不存在，用户ID: {}", userId);
                return false;
            }
            
            BigDecimal currentFrozenBalance = userBalance.getFrozenBalance() != null ? userBalance.getFrozenBalance() : BigDecimal.ZERO;
            if (currentFrozenBalance.compareTo(amount) < 0) {
                log.warn("用户冻结余额不足以解冻，用户ID: {}, 需要解冻: {}, 当前冻结余额: {}", userId, amount, currentFrozenBalance);
                return false;
            }
            
            // 获取campus_users表的当前余额
            CampusUser campusUser = campusUserMapper.selectById(userId);
            if (campusUser == null) {
                log.error("用户不存在，用户ID: {}", userId);
                return false;
            }
            
            BigDecimal currentBalance = campusUser.getBalance() != null ? campusUser.getBalance() : BigDecimal.ZERO;
            BigDecimal newBalance = currentBalance.add(amount);
            BigDecimal newFrozenBalance = currentFrozenBalance.subtract(amount);
            
            // 更新campus_users表余额（解冻回到可用余额）
            int updateCampusResult = campusUserMapper.updateUserBalance(userId, newBalance);
            if (updateCampusResult <= 0) {
                log.error("更新用户余额失败，用户ID: {}", userId);
                return false;
            }
            
            // 更新user_balance表的冻结余额
            userBalance.setFrozenBalance(newFrozenBalance);
            userBalance.setUpdatedAt(new Date());
            int updateBalanceResult = userBalanceMapper.updateById(userBalance);
            if (updateBalanceResult <= 0) {
                log.error("更新用户冻结余额失败，用户ID: {}", userId);
                // 回滚campus_users的更新
                campusUserMapper.updateUserBalance(userId, currentBalance);
                return false;
            }
            
            // 记录解冻日志
            recordBalanceLog(userId, "unfreeze", amount, currentBalance, newBalance, 
                           reason != null ? reason : "余额解冻", "unfreeze", null);
            
            log.info("解冻用户余额成功，用户ID: {}, 解冻金额: {}, 余额变化: {} -> {}, 冻结余额: {}", 
                    userId, amount, currentBalance, newBalance, newFrozenBalance);
            return true;
            
        } catch (Exception e) {
            log.error("解冻用户余额失败", e);
            return false;
        }
    }

    @Override
    public BigDecimal getUserConsumptionTotal(Long userId) {
        try {
            return userBalanceLogMapper.sumUserConsumption(userId);
        } catch (Exception e) {
            log.error("获取用户消费统计失败", e);
            return BigDecimal.ZERO;
        }
    }

    @Override
    public BigDecimal getUserRechargeTotal(Long userId) {
        try {
            return userBalanceLogMapper.sumUserRecharge(userId);
        } catch (Exception e) {
            log.error("获取用户充值统计失败", e);
            return BigDecimal.ZERO;
        }
    }

    /**
     * 创建用户余额账户 (私有方法)
     * 注意：只创建user_balance表记录用于支付密码等辅助功能，不存储余额
     */
    private void createUserBalanceAccount(Long userId) {
        try {
            UserBalance userBalance = new UserBalance();
            userBalance.setUserId(userId);
            userBalance.setBalance(BigDecimal.ZERO); // 不再使用此字段，保持为0
            userBalance.setFrozenBalance(BigDecimal.ZERO);
            userBalance.setTotalRecharge(BigDecimal.ZERO);
            userBalance.setTotalConsumption(BigDecimal.ZERO);
            userBalance.setStatus("normal");
            userBalance.setCreatedAt(new Date());
            userBalance.setUpdatedAt(new Date());
            
            userBalanceMapper.insert(userBalance);
            log.info("创建用户余额账户成功，用户ID: {}", userId);
        } catch (Exception e) {
            log.error("创建用户余额账户失败，用户ID: {}", userId, e);
        }
    }

    /**
     * 更新user_balance表的统计信息
     */
    private void updateUserBalanceStats(Long userId, BigDecimal amount, String type) {
        try {
            UserBalance userBalance = userBalanceMapper.selectByUserId(userId);
            if (userBalance == null) {
                createUserBalanceAccount(userId);
                userBalance = userBalanceMapper.selectByUserId(userId);
            }
            
            if ("recharge".equals(type)) {
                userBalance.setTotalRecharge(userBalance.getTotalRecharge().add(amount));
            } else if ("payment".equals(type)) {
                userBalance.setTotalConsumption(userBalance.getTotalConsumption().add(amount));
            }
            
            userBalance.setUpdatedAt(new Date());
            userBalanceMapper.updateById(userBalance);
            
        } catch (Exception e) {
            log.error("更新用户余额统计失败，用户ID: {}", userId, e);
        }
    }

    /**
     * 记录余额变动日志
     */
    private void recordBalanceLog(Long userId, String type, BigDecimal amount, 
                                BigDecimal balanceBefore, BigDecimal balanceAfter, 
                                String reason, String relatedType, Long relatedId) {
        try {
            UserBalanceLog balanceLog = new UserBalanceLog();
            balanceLog.setUserId(userId);
            balanceLog.setType(type);
            balanceLog.setAmount(amount);
            balanceLog.setBalanceBefore(balanceBefore);
            balanceLog.setBalanceAfter(balanceAfter);
            balanceLog.setReason(reason);
            balanceLog.setRelatedType(relatedType);
            balanceLog.setRelatedId(relatedId);
            balanceLog.setCreatedAt(new Date());
            
            userBalanceLogMapper.insert(balanceLog);
            
        } catch (Exception e) {
            log.error("记录余额变动日志失败，用户ID: {}", userId, e);
        }
    }

    /**
     * 获取用户冻结余额
     */
    public BigDecimal getUserFrozenBalance(Long userId) {
        try {
            log.info("获取用户冻结余额，用户ID: {}", userId);
            
            UserBalance userBalance = userBalanceMapper.selectByUserId(userId);
            if (userBalance == null) {
                return BigDecimal.ZERO;
            }
            
            BigDecimal frozenBalance = userBalance.getFrozenBalance() != null ? userBalance.getFrozenBalance() : BigDecimal.ZERO;
            log.info("获取用户冻结余额成功，用户ID: {}, 冻结余额: {}", userId, frozenBalance);
            
            return frozenBalance;
            
        } catch (Exception e) {
            log.error("获取用户冻结余额失败", e);
            return BigDecimal.ZERO;
        }
    }

    /**
     * 获取用户可用余额（总余额 = campus_users.balance，冻结余额在user_balance表中单独管理）
     */
    public BigDecimal getUserAvailableBalance(Long userId) {
        try {
            log.info("获取用户可用余额，用户ID: {}", userId);
            
            // 可用余额就是campus_users表的余额（单一数据源）
            BigDecimal totalBalance = getUserBalance(userId);
            
            log.info("获取用户可用余额成功，用户ID: {}, 可用余额: {}", userId, totalBalance);
            return totalBalance;
            
        } catch (Exception e) {
            log.error("获取用户可用余额失败", e);
            return BigDecimal.ZERO;
        }
    }

    /**
     * 检查数据一致性
     */
    public boolean checkDataConsistency(Long userId) {
        try {
            log.info("检查用户数据一致性，用户ID: {}", userId);
            
            // 检查campus_users记录是否存在
            CampusUser campusUser = campusUserMapper.selectById(userId);
            if (campusUser == null) {
                log.warn("campus_users记录不存在，用户ID: {}", userId);
                return false;
            }
            
            // 检查user_balance记录
            UserBalance userBalance = userBalanceMapper.selectByUserId(userId);
            if (userBalance == null) {
                log.info("user_balance记录不存在，为用户创建，用户ID: {}", userId);
                createUserBalanceAccount(userId);
                return true;
            }
            
            // 检查user_balance.balance是否为0（按方案A设计）
            if (userBalance.getBalance().compareTo(BigDecimal.ZERO) != 0) {
                log.warn("user_balance.balance不为0，需要修复，用户ID: {}, 当前值: {}", userId, userBalance.getBalance());
                userBalance.setBalance(BigDecimal.ZERO);
                userBalance.setUpdatedAt(new Date());
                userBalanceMapper.updateById(userBalance);
                log.info("已修复user_balance.balance为0，用户ID: {}", userId);
            }
            
            log.info("用户数据一致性检查通过，用户ID: {}", userId);
            return true;
            
        } catch (Exception e) {
            log.error("检查用户数据一致性失败，用户ID: {}", userId, e);
            return false;
        }
    }

    /**
     * 获取用户完整的余额信息
     */
    public Map<String, Object> getUserCompleteBalanceInfo(Long userId) {
        try {
            log.info("获取用户完整余额信息，用户ID: {}", userId);
            
            Map<String, Object> balanceInfo = new HashMap<>();
            
            // 主余额（从campus_users表获取）
            BigDecimal mainBalance = getUserBalance(userId);
            balanceInfo.put("balance", mainBalance);
            balanceInfo.put("availableBalance", mainBalance);
            
            // 辅助信息（从user_balance表获取）
            UserBalance userBalance = userBalanceMapper.selectByUserId(userId);
            if (userBalance != null) {
                balanceInfo.put("frozenBalance", userBalance.getFrozenBalance());
                balanceInfo.put("totalRecharge", userBalance.getTotalRecharge());
                balanceInfo.put("totalConsumption", userBalance.getTotalConsumption());
                balanceInfo.put("status", userBalance.getStatus());
                balanceInfo.put("hasPaymentPassword", userBalance.getPaymentPassword() != null);
            } else {
                balanceInfo.put("frozenBalance", BigDecimal.ZERO);
                balanceInfo.put("totalRecharge", BigDecimal.ZERO);
                balanceInfo.put("totalConsumption", BigDecimal.ZERO);
                balanceInfo.put("status", "normal");
                balanceInfo.put("hasPaymentPassword", false);
            }
            
            // 统计信息
            balanceInfo.put("totalBalance", mainBalance.add((BigDecimal) balanceInfo.get("frozenBalance")));
            balanceInfo.put("netBalance", ((BigDecimal) balanceInfo.get("totalRecharge")).subtract((BigDecimal) balanceInfo.get("totalConsumption")));
            
            log.info("获取用户完整余额信息成功，用户ID: {}", userId);
            return balanceInfo;
            
        } catch (Exception e) {
            log.error("获取用户完整余额信息失败，用户ID: {}", userId, e);
            return Map.of("balance", BigDecimal.ZERO, "error", "获取失败");
        }
    }

    /**
     * 批量检查用户余额是否足够
     */
    public Map<Long, Boolean> batchCheckEnoughBalance(Map<Long, BigDecimal> userAmountMap) {
        Map<Long, Boolean> resultMap = new HashMap<>();
        
        for (Map.Entry<Long, BigDecimal> entry : userAmountMap.entrySet()) {
            Long userId = entry.getKey();
            BigDecimal amount = entry.getValue();
            resultMap.put(userId, hasEnoughBalance(userId, amount));
        }
        
        return resultMap;
    }

    // ==================== 接口required方法实现 ====================

    @Override
    public Result<Map<String, Object>> getUserBalanceInfo(Long userId) {
        try {
            log.info("获取用户余额信息（API版本），用户ID: {}", userId);
            
            Map<String, Object> balanceInfo = getUserCompleteBalanceInfo(userId);
            
            return Result.success(balanceInfo);
        } catch (Exception e) {
            log.error("获取用户余额信息失败", e);
            return Result.error("获取用户余额信息失败：" + e.getMessage());
        }
    }

    @Override
    public Result<Map<String, Object>> getUserBalanceLogs(Long userId, Integer page, Integer size, 
                                                          String type, String startDate, String endDate) {
        try {
            log.info("获取用户余额日志（分页），用户ID: {}, 页码: {}, 大小: {}", userId, page, size);
            
            if (page == null || page <= 0) page = 1;
            if (size == null || size <= 0) size = 10;
            
            int offset = (page - 1) * size;
            
            // 使用UserBalanceMapper的现有方法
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
            log.error("获取用户余额日志失败", e);
            return Result.error("获取用户余额日志失败：" + e.getMessage());
        }
    }

    @Override
    public Result<Map<String, Object>> getUserConsumptionStats(Long userId, String period) {
        try {
            log.info("获取用户消费统计，用户ID: {}, 周期: {}", userId, period);
            
            if (period == null || period.isEmpty()) {
                period = "month";
            }
            
            // 计算时间范围
            java.time.LocalDate now = java.time.LocalDate.now();
            java.time.LocalDate startLocalDate;
            
            switch (period.toLowerCase()) {
                case "month":
                    startLocalDate = now.withDayOfMonth(1);
                    break;
                case "quarter":
                    int currentMonth = now.getMonthValue();
                    int quarterStartMonth = ((currentMonth - 1) / 3) * 3 + 1;
                    startLocalDate = now.withMonth(quarterStartMonth).withDayOfMonth(1);
                    break;
                case "year":
                    startLocalDate = now.withDayOfYear(1);
                    break;
                default:
                    startLocalDate = now.withDayOfMonth(1);
                    period = "month";
            }
            
            String startDateStr = startLocalDate.format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd"));
            String endDateStr = now.format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd"));
            
            // 使用UserBalanceMapper的现有方法
            Map<String, Object> stats = userBalanceMapper.getUserConsumptionStats(
                userId, startDateStr, endDateStr);
            
            if (stats == null) {
                stats = new HashMap<>();
                stats.put("totalConsumption", BigDecimal.ZERO);
                stats.put("totalRecharge", BigDecimal.ZERO);
                stats.put("transactionCount", 0);
                stats.put("averageConsumption", BigDecimal.ZERO);
            }
            
            // 添加周期信息
            stats.put("period", period);
            stats.put("startDate", startDateStr);
            stats.put("endDate", endDateStr);
            
            // 获取当前余额
            BigDecimal currentBalance = getUserBalance(userId);
            stats.put("currentBalance", currentBalance);
            
            return Result.success(stats);
        } catch (Exception e) {
            log.error("获取用户消费统计失败", e);
            return Result.error("获取用户消费统计失败：" + e.getMessage());
        }
    }

    @Override
    public Result<Map<String, Object>> rechargeBalance(Long userId, BigDecimal amount, String paymentMethod) {
        try {
            log.info("用户充值（API版本），用户ID: {}, 金额: {}, 支付方式: {}", userId, amount, paymentMethod);
            
            if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
                return Result.error("充值金额必须大于0");
            }
            
            if (paymentMethod == null || paymentMethod.trim().isEmpty()) {
                return Result.error("请选择支付方式");
            }
            
            // 调用现有的充值方法
            boolean success = rechargeBalance(userId, amount, paymentMethod, "用户充值");
            
            if (success) {
                // 组装返回结果
                Map<String, Object> result = new HashMap<>();
                result.put("success", true);
                result.put("orderId", "R" + System.currentTimeMillis());
                result.put("amount", amount);
                result.put("paymentMethod", paymentMethod);
                result.put("message", "充值成功");
                result.put("newBalance", getUserBalance(userId));
                
                return Result.success(result);
            } else {
                return Result.error("充值失败，请稍后重试");
            }
        } catch (Exception e) {
            log.error("用户充值失败", e);
            return Result.error("充值失败：" + e.getMessage());
        }
    }

    @Override
    public Result<Boolean> checkBalanceSufficient(Long userId, BigDecimal amount) {
        try {
            log.info("检查用户余额是否充足（API版本），用户ID: {}, 需要金额: {}", userId, amount);
            
            if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
                return Result.error("检查金额必须大于0");
            }
            
            boolean sufficient = hasEnoughBalance(userId, amount);
            
            log.info("用户余额检查结果，用户ID: {}, 需要金额: {}, 是否充足: {}", userId, amount, sufficient);
            
            return Result.success(sufficient);
        } catch (Exception e) {
            log.error("检查用户余额失败", e);
            return Result.error("检查余额失败：" + e.getMessage());
        }
    }

} 