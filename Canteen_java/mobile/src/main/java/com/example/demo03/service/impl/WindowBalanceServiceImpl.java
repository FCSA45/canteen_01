package com.example.demo03.service.impl;

import com.example.demo03.entity.WindowBalance;
import com.example.demo03.entity.WindowBalanceLog;
import com.example.demo03.mapper.WindowBalanceLogMapper;
import com.example.demo03.mapper.WindowBalanceMapper;
import com.example.demo03.service.WindowBalanceService;
import com.result.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 窗口余额服务实现类
 */
@Slf4j
@Service
public class WindowBalanceServiceImpl implements WindowBalanceService {

    @Autowired
    private WindowBalanceMapper windowBalanceMapper;

    @Autowired
    private WindowBalanceLogMapper windowBalanceLogMapper;

    @Override
    public Result<BigDecimal> getWindowBalance(Long windowId) {
        try {
            if (windowId == null) {
                return Result.error("窗口ID不能为空");
            }

            WindowBalance windowBalance = windowBalanceMapper.selectByWindowId(windowId);
            if (windowBalance == null) {
                // 如果窗口余额记录不存在，先初始化
                Result<Boolean> initResult = initWindowBalance(windowId);
                if (!initResult.isSuccess()) {
                    return Result.error("初始化窗口余额失败");
                }
                return Result.success(BigDecimal.ZERO);
            }

            BigDecimal balance = windowBalance.getBalance() != null ? windowBalance.getBalance() : BigDecimal.ZERO;
            return Result.success(balance);

        } catch (Exception e) {
            log.error("获取窗口余额失败", e);
            return Result.error("获取窗口余额失败：" + e.getMessage());
        }
    }

    @Override
    public Result<WindowBalance> getWindowBalanceInfo(Long windowId) {
        try {
            if (windowId == null) {
                return Result.error("窗口ID不能为空");
            }

            WindowBalance windowBalance = windowBalanceMapper.selectByWindowId(windowId);
            if (windowBalance == null) {
                // 如果窗口余额记录不存在，先初始化
                Result<Boolean> initResult = initWindowBalance(windowId);
                if (!initResult.isSuccess()) {
                    return Result.error("初始化窗口余额失败");
                }
                windowBalance = windowBalanceMapper.selectByWindowId(windowId);
            }

            return Result.success(windowBalance);

        } catch (Exception e) {
            log.error("获取窗口余额信息失败", e);
            return Result.error("获取窗口余额信息失败：" + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<Boolean> addIncome(Long windowId, BigDecimal amount, String source, String description) {
        try {
            if (windowId == null || amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
                return Result.error("参数无效");
            }

            // 确保窗口余额记录存在
            WindowBalance windowBalance = windowBalanceMapper.selectByWindowId(windowId);
            if (windowBalance == null) {
                Result<Boolean> initResult = initWindowBalance(windowId);
                if (!initResult.isSuccess()) {
                    return Result.error("初始化窗口余额失败");
                }
            }

            // 增加余额
            int result = windowBalanceMapper.addBalance(windowId, amount);
            if (result <= 0) {
                return Result.error("增加余额失败");
            }

            // 更新累计收入和今日收入
            windowBalanceMapper.addTotalIncome(windowId, amount);
            windowBalanceMapper.updateTodayIncome(windowId, amount);

            // 记录日志
            recordBalanceLog(windowId, amount, "income", source, description);

            return Result.success(true, "收入增加成功");

        } catch (Exception e) {
            log.error("增加收入失败", e);
            return Result.error("增加收入失败：" + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<Boolean> freezeBalance(Long windowId, BigDecimal amount) {
        try {
            if (windowId == null || amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
                return Result.error("参数无效");
            }

            // 检查余额是否充足
            Result<Boolean> enoughResult = hasEnoughBalance(windowId, amount);
            if (!enoughResult.isSuccess() || !enoughResult.getData()) {
                return Result.error("余额不足，无法冻结");
            }

            // 冻结余额
            int result = windowBalanceMapper.freezeBalance(windowId, amount);
            if (result <= 0) {
                return Result.error("冻结余额失败");
            }

            // 记录日志
            recordBalanceLog(windowId, amount, "freeze", "withdraw", "提现申请冻结余额");

            return Result.success(true, "余额冻结成功");

        } catch (Exception e) {
            log.error("冻结余额失败", e);
            return Result.error("冻结余额失败：" + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<Boolean> unfreezeBalance(Long windowId, BigDecimal amount) {
        try {
            if (windowId == null || amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
                return Result.error("参数无效");
            }

            // 解冻余额
            int result = windowBalanceMapper.unfreezeBalance(windowId, amount);
            if (result <= 0) {
                return Result.error("解冻余额失败，冻结余额不足");
            }

            // 记录日志
            recordBalanceLog(windowId, amount, "unfreeze", "withdraw", "取消提现申请解冻余额");

            return Result.success(true, "余额解冻成功");

        } catch (Exception e) {
            log.error("解冻余额失败", e);
            return Result.error("解冻余额失败：" + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<Boolean> withdrawDeduct(Long windowId, BigDecimal amount, String description) {
        try {
            if (windowId == null || amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
                return Result.error("参数无效");
            }

            WindowBalance windowBalance = windowBalanceMapper.selectByWindowId(windowId);
            if (windowBalance == null) {
                return Result.error("窗口余额记录不存在");
            }

            // 检查冻结余额是否充足
            if (windowBalance.getFrozenBalance().compareTo(amount) < 0) {
                return Result.error("冻结余额不足");
            }

            // 从冻结余额中扣除（实际提现完成）
            windowBalance.setFrozenBalance(windowBalance.getFrozenBalance().subtract(amount));
            windowBalance.setUpdateTime(LocalDateTime.now());
            
            int result = windowBalanceMapper.updateById(windowBalance);
            if (result <= 0) {
                return Result.error("扣除冻结余额失败");
            }

            // 更新累计提现
            windowBalanceMapper.addTotalWithdraw(windowId, amount);

            // 记录日志
            recordBalanceLog(windowId, amount, "withdraw", "withdraw", description);

            return Result.success(true, "提现扣除成功");

        } catch (Exception e) {
            log.error("提现扣除失败", e);
            return Result.error("提现扣除失败：" + e.getMessage());
        }
    }

    @Override
    public Result<Boolean> hasEnoughBalance(Long windowId, BigDecimal amount) {
        try {
            if (windowId == null || amount == null) {
                return Result.error("参数无效");
            }

            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                return Result.success(true);
            }

            Result<BigDecimal> balanceResult = getWindowBalance(windowId);
            if (!balanceResult.isSuccess()) {
                return Result.error(balanceResult.getMessage());
            }

            boolean enough = balanceResult.getData().compareTo(amount) >= 0;
            return Result.success(enough);

        } catch (Exception e) {
            log.error("检查余额是否充足失败", e);
            return Result.error("检查余额失败：" + e.getMessage());
        }
    }

    @Override
    public Result<List<WindowBalanceLog>> getBalanceLogs(Long windowId, Integer limit) {
        try {
            if (windowId == null) {
                return Result.error("窗口ID不能为空");
            }

            List<WindowBalanceLog> logs = windowBalanceLogMapper.selectWindowBalanceLogs(windowId, 
                    limit != null ? limit : 20);
            return Result.success(logs);

        } catch (Exception e) {
            log.error("获取余额变动日志失败", e);
            return Result.error("获取余额变动日志失败：" + e.getMessage());
        }
    }

    @Override
    public Result<Map<String, Object>> getBalanceStats(Long windowId) {
        try {
            if (windowId == null) {
                return Result.error("窗口ID不能为空");
            }

            Result<WindowBalance> balanceResult = getWindowBalanceInfo(windowId);
            if (!balanceResult.isSuccess()) {
                return Result.error(balanceResult.getMessage());
            }

            WindowBalance windowBalance = balanceResult.getData();
            Map<String, Object> stats = new HashMap<>();
            
            stats.put("balance", windowBalance.getBalance() != null ? windowBalance.getBalance() : BigDecimal.ZERO);
            stats.put("frozenBalance", windowBalance.getFrozenBalance() != null ? windowBalance.getFrozenBalance() : BigDecimal.ZERO);
            stats.put("totalIncome", windowBalance.getTotalIncome() != null ? windowBalance.getTotalIncome() : BigDecimal.ZERO);
            stats.put("todayIncome", windowBalance.getTodayIncome() != null ? windowBalance.getTodayIncome() : BigDecimal.ZERO);
            stats.put("totalWithdraw", windowBalance.getTotalWithdraw() != null ? windowBalance.getTotalWithdraw() : BigDecimal.ZERO);
            
            // 计算可用余额
            BigDecimal availableBalance = ((BigDecimal) stats.get("balance"));
            stats.put("availableBalance", availableBalance);
            
            // 计算净收入
            BigDecimal netIncome = ((BigDecimal) stats.get("totalIncome")).subtract((BigDecimal) stats.get("totalWithdraw"));
            stats.put("netIncome", netIncome);

            return Result.success(stats);

        } catch (Exception e) {
            log.error("获取余额统计信息失败", e);
            return Result.error("获取余额统计信息失败：" + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<Boolean> initWindowBalance(Long windowId) {
        try {
            if (windowId == null) {
                return Result.error("窗口ID不能为空");
            }

            // 检查是否已存在
            WindowBalance existing = windowBalanceMapper.selectByWindowId(windowId);
            if (existing != null) {
                return Result.success(true, "窗口余额已存在");
            }

            // 创建新的余额记录
            WindowBalance windowBalance = new WindowBalance();
            windowBalance.setWindowId(windowId);
            windowBalance.setBalance(BigDecimal.ZERO);
            windowBalance.setFrozenBalance(BigDecimal.ZERO);
            windowBalance.setTotalIncome(BigDecimal.ZERO);
            windowBalance.setTodayIncome(BigDecimal.ZERO);
            windowBalance.setTotalWithdraw(BigDecimal.ZERO);
            windowBalance.setCreateTime(LocalDateTime.now());
            windowBalance.setUpdateTime(LocalDateTime.now());

            int result = windowBalanceMapper.insert(windowBalance);
            if (result > 0) {
                // 记录初始化日志
                recordBalanceLog(windowId, BigDecimal.ZERO, "init", "system", "窗口余额账户初始化");
                return Result.success(true, "窗口余额初始化成功");
            } else {
                return Result.error("窗口余额初始化失败");
            }

        } catch (Exception e) {
            log.error("初始化窗口余额失败", e);
            return Result.error("初始化窗口余额失败：" + e.getMessage());
        }
    }

    /**
     * 记录余额变动日志
     */
    private void recordBalanceLog(Long windowId, BigDecimal amount, String type, String source, String description) {
        try {
            WindowBalanceLog log = new WindowBalanceLog();
            log.setWindowId(windowId);
            log.setAmount(amount);
            log.setType(type);
            log.setSource(source);
            log.setDescription(description);
            log.setCreateTime(LocalDateTime.now());

            windowBalanceLogMapper.insert(log);

        } catch (Exception e) {
            log.error("记录余额变动日志失败", e);
            // 不抛出异常，避免影响主业务流程
        }
    }
} 