package com.example.demo03.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.demo03.dto.WindowWithdrawApplyDTO;
import com.example.demo03.entity.WindowBankCard;
import com.example.demo03.entity.WindowWithdrawRecord;
import com.example.demo03.mapper.WindowBankCardMapper;
import com.example.demo03.mapper.WindowWithdrawRecordMapper;
import com.example.demo03.service.WindowBalanceService;
import com.example.demo03.service.WindowWithdrawService;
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
 * 窗口提现服务实现类
 */
@Slf4j
@Service
public class WindowWithdrawServiceImpl implements WindowWithdrawService {

    @Autowired
    private WindowWithdrawRecordMapper windowWithdrawRecordMapper;

    @Autowired
    private WindowBankCardMapper windowBankCardMapper;

    @Autowired
    private WindowBalanceService windowBalanceService;

    /**
     * 每日最大提现次数
     */
    private static final Integer MAX_WITHDRAWS_PER_DAY = 3;

    /**
     * 最小提现金额
     */
    private static final BigDecimal MIN_WITHDRAW_AMOUNT = new BigDecimal("100");

    @Override
    public Result<Map<String, Object>> getWithdrawInfo(Long windowId) {
        try {
            if (windowId == null) {
                return Result.error("窗口ID不能为空");
            }

            Map<String, Object> info = new HashMap<>();

            // 获取窗口余额
            Result<BigDecimal> balanceResult = windowBalanceService.getWindowBalance(windowId);
            info.put("balance", balanceResult.isSuccess() ? balanceResult.getData() : BigDecimal.ZERO);

            // 获取今日提现金额
            BigDecimal todayAmount = windowWithdrawRecordMapper.sumTodayWithdrawAmount(windowId);
            info.put("todayWithdrawAmount", todayAmount != null ? todayAmount : BigDecimal.ZERO);

            // 获取剩余提现次数
            Integer remainingCount = windowWithdrawRecordMapper.getRemainingWithdrawCount(windowId, MAX_WITHDRAWS_PER_DAY);
            info.put("remainingWithdrawCount", Math.max(0, remainingCount != null ? remainingCount : MAX_WITHDRAWS_PER_DAY));

            // 获取收款账户列表
            List<WindowBankCard> bankCards = windowBankCardMapper.selectWindowBankCards(windowId);
            info.put("bankCards", bankCards);

            // 获取最近的提现记录
            List<WindowWithdrawRecord> recentRecords = windowWithdrawRecordMapper.selectRecentWithdrawRecords(windowId, 5);
            info.put("recentWithdrawRecords", recentRecords);

            return Result.success(info);
        } catch (Exception e) {
            log.error("获取窗口提现信息失败", e);
            return Result.error("获取提现信息失败：" + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<Long> applyWithdraw(WindowWithdrawApplyDTO applyDTO) {
        try {
            // 1. 验证提现金额
            if (applyDTO.getAmount().compareTo(MIN_WITHDRAW_AMOUNT) < 0) {
                return Result.error("提现金额不能小于" + MIN_WITHDRAW_AMOUNT + "元");
            }

            // 2. 检查当日提现次数
            Integer todayCount = windowWithdrawRecordMapper.countTodayWithdraws(applyDTO.getWindowId());
            if (todayCount != null && todayCount >= MAX_WITHDRAWS_PER_DAY) {
                return Result.error("今日提现次数已达上限（" + MAX_WITHDRAWS_PER_DAY + "次）");
            }

            // 3. 验证银行卡是否存在且属于该窗口
            WindowBankCard bankCard = windowBankCardMapper.selectById(applyDTO.getBankCardId());
            if (bankCard == null || !bankCard.getWindowId().equals(applyDTO.getWindowId())) {
                return Result.error("收款账户不存在或不属于该窗口");
            }

            // 4. 检查窗口余额是否充足
            Result<BigDecimal> balanceResult = windowBalanceService.getWindowBalance(applyDTO.getWindowId());
            if (!balanceResult.isSuccess()) {
                return Result.error("获取窗口余额失败");
            }
            if (balanceResult.getData().compareTo(applyDTO.getAmount()) < 0) {
                return Result.error("窗口余额不足");
            }

            // 5. 创建提现记录
            WindowWithdrawRecord record = new WindowWithdrawRecord();
            record.setWindowId(applyDTO.getWindowId());
            record.setAmount(applyDTO.getAmount());
            record.setBankCardId(applyDTO.getBankCardId());
            record.setBankInfo(bankCard.getLabel());
            record.setStatus("pending");
            record.setRemark(applyDTO.getRemark());
            record.setCreateTime(LocalDateTime.now());
            record.setUpdateTime(LocalDateTime.now());

            int result = windowWithdrawRecordMapper.insert(record);
            if (result > 0) {
                // 6. 冻结窗口余额
                Result<Boolean> freezeResult = windowBalanceService.freezeBalance(applyDTO.getWindowId(), applyDTO.getAmount());
                if (!freezeResult.isSuccess()) {
                    throw new RuntimeException("冻结余额失败：" + freezeResult.getMessage());
                }

                return Result.success(record.getId(), "提现申请提交成功");
            } else {
                return Result.error("提现申请提交失败");
            }

        } catch (Exception e) {
            log.error("申请提现失败", e);
            return Result.error("申请提现失败：" + e.getMessage());
        }
    }

    @Override
    public Result<Page<WindowWithdrawRecord>> getWithdrawRecords(Long windowId, String status, 
                                                               LocalDateTime startDate, LocalDateTime endDate, 
                                                               int pageNum, int pageSize) {
        try {
            if (windowId == null) {
                return Result.error("窗口ID不能为空");
            }

            Page<WindowWithdrawRecord> page = new Page<>(pageNum, pageSize);
            Page<WindowWithdrawRecord> result = windowWithdrawRecordMapper.selectWindowWithdrawRecords(
                    page, windowId, status, startDate, endDate);

            return Result.success(result);
        } catch (Exception e) {
            log.error("查询提现记录失败", e);
            return Result.error("查询提现记录失败：" + e.getMessage());
        }
    }

    @Override
    public Result<List<WindowWithdrawRecord>> getRecentWithdrawRecords(Long windowId, Integer limit) {
        try {
            if (windowId == null) {
                return Result.error("窗口ID不能为空");
            }

            List<WindowWithdrawRecord> records = windowWithdrawRecordMapper.selectRecentWithdrawRecords(
                    windowId, limit != null ? limit : 10);
            return Result.success(records);
        } catch (Exception e) {
            log.error("获取最近提现记录失败", e);
            return Result.error("获取最近提现记录失败：" + e.getMessage());
        }
    }

    @Override
    public Result<Integer> getRemainingWithdrawCount(Long windowId) {
        try {
            if (windowId == null) {
                return Result.error("窗口ID不能为空");
            }

            Integer remaining = windowWithdrawRecordMapper.getRemainingWithdrawCount(windowId, MAX_WITHDRAWS_PER_DAY);
            return Result.success(Math.max(0, remaining != null ? remaining : MAX_WITHDRAWS_PER_DAY));
        } catch (Exception e) {
            log.error("获取剩余提现次数失败", e);
            return Result.error("获取剩余提现次数失败：" + e.getMessage());
        }
    }

    @Override
    public Result<BigDecimal> getTodayWithdrawAmount(Long windowId) {
        try {
            if (windowId == null) {
                return Result.error("窗口ID不能为空");
            }

            BigDecimal amount = windowWithdrawRecordMapper.sumTodayWithdrawAmount(windowId);
            return Result.success(amount != null ? amount : BigDecimal.ZERO);
        } catch (Exception e) {
            log.error("获取今日提现金额失败", e);
            return Result.error("获取今日提现金额失败：" + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<Boolean> cancelWithdraw(Long windowId, Long withdrawId) {
        try {
            if (windowId == null || withdrawId == null) {
                return Result.error("参数不能为空");
            }

            // 查询提现记录
            LambdaQueryWrapper<WindowWithdrawRecord> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(WindowWithdrawRecord::getId, withdrawId)
                       .eq(WindowWithdrawRecord::getWindowId, windowId)
                       .eq(WindowWithdrawRecord::getStatus, "pending");

            WindowWithdrawRecord record = windowWithdrawRecordMapper.selectOne(queryWrapper);
            if (record == null) {
                return Result.error("提现记录不存在或状态不允许取消");
            }

            // 更新状态为已取消
            record.setStatus("cancelled");
            record.setUpdateTime(LocalDateTime.now());
            
            int result = windowWithdrawRecordMapper.updateById(record);
            if (result > 0) {
                // 解冻余额
                Result<Boolean> unfreezeResult = windowBalanceService.unfreezeBalance(windowId, record.getAmount());
                if (!unfreezeResult.isSuccess()) {
                    throw new RuntimeException("解冻余额失败：" + unfreezeResult.getMessage());
                }

                return Result.success(true, "提现申请已取消");
            } else {
                return Result.error("取消提现失败");
            }

        } catch (Exception e) {
            log.error("取消提现失败", e);
            return Result.error("取消提现失败：" + e.getMessage());
        }
    }
} 