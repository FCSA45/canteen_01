package com.example.demo03.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.demo03.dto.WithdrawApplyDTO;
import com.example.demo03.dto.WithdrawDetailDTO;
import com.example.demo03.dto.WithdrawPageQueryDTO;
import com.example.demo03.entity.UserBankCard;
import com.example.demo03.entity.UserBalance;
import com.example.demo03.entity.WithdrawRecord;
import com.example.demo03.mapper.UserBankCardMapper;
import com.example.demo03.mapper.UserBalanceMapper;
import com.example.demo03.mapper.WithdrawRecordMapper;
import com.example.demo03.service.IWithdrawService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.DigestUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 提现服务实现类
 */
@Service
public class WithdrawServiceImpl extends ServiceImpl<WithdrawRecordMapper, WithdrawRecord> implements IWithdrawService {

    @Autowired
    private UserBalanceMapper userBalanceMapper;
    
    @Autowired
    private UserBankCardMapper userBankCardMapper;

    /**
     * 提现手续费率（0.01表示1%）
     */
    private static final BigDecimal FEE_RATE = new BigDecimal("0.01");
    
    /**
     * 最小提现金额
     */
    private static final BigDecimal MIN_WITHDRAW_AMOUNT = new BigDecimal("10");
    
    /**
     * 状态描述映射
     */
    private static final Map<String, String> STATUS_MAP = new HashMap<>();
    
    static {
        STATUS_MAP.put("pending", "待处理");
        STATUS_MAP.put("processing", "处理中");
        STATUS_MAP.put("completed", "已完成");
        STATUS_MAP.put("rejected", "已拒绝");
        STATUS_MAP.put("cancelled", "已取消");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long applyWithdraw(Long userId, WithdrawApplyDTO dto) {
        // 1. 校验提现金额
        BigDecimal amount = dto.getAmount();
        if (amount.compareTo(MIN_WITHDRAW_AMOUNT) < 0) {
            throw new RuntimeException("提现金额不能低于" + MIN_WITHDRAW_AMOUNT + "元");
        }

        // 2. 查询用户余额
        UserBalance userBalance = userBalanceMapper.getByUserId(userId);
        if (userBalance == null) {
            throw new RuntimeException("用户余额信息不存在");
        }
        
        // 3. 校验账户状态
        if (!"normal".equals(userBalance.getStatus())) {
            throw new RuntimeException("账户状态异常，无法提现");
        }
        
        // 4. 校验支付密码
        String encryptedPassword = DigestUtils.md5DigestAsHex(dto.getPaymentPassword().getBytes());
        if (!encryptedPassword.equals(userBalance.getPaymentPassword())) {
            throw new RuntimeException("支付密码错误");
        }

        // 5. 校验余额是否充足
        if (userBalance.getBalance().compareTo(amount) < 0) {
            throw new RuntimeException("账户余额不足");
        }

        // 6. 查询银行卡信息
        UserBankCard bankCard = userBankCardMapper.selectById(dto.getBankCardId());
        if (bankCard == null || !bankCard.getUserId().equals(userId)) {
            throw new RuntimeException("银行卡信息不存在或不属于当前用户");
        }

        // 7. 计算手续费和实际到账金额
        BigDecimal fee = amount.multiply(FEE_RATE).setScale(2, RoundingMode.HALF_UP);
        BigDecimal actualAmount = amount.subtract(fee);

        // 8. 冻结用户余额
        int result = userBalanceMapper.freezeBalance(userId, amount);
        if (result <= 0) {
            throw new RuntimeException("余额冻结失败");
        }

        // 9. 创建提现记录
        WithdrawRecord withdrawRecord = new WithdrawRecord();
        withdrawRecord.setUserId(userId);
        withdrawRecord.setWithdrawNo(generateWithdrawNo());
        withdrawRecord.setAmount(amount);
        withdrawRecord.setFee(fee);
        withdrawRecord.setActualAmount(actualAmount);
        withdrawRecord.setBankCardId(bankCard.getId());
        withdrawRecord.setBankName(bankCard.getBankName());
        withdrawRecord.setBankAccount(bankCard.getCardNumberMask());
        withdrawRecord.setAccountName(bankCard.getCardHolder());
        withdrawRecord.setStatus("pending");
        withdrawRecord.setRemark(dto.getRemark());
        withdrawRecord.setCreatedAt(LocalDateTime.now());
        withdrawRecord.setUpdatedAt(LocalDateTime.now());
        
        save(withdrawRecord);
        
        return withdrawRecord.getId();
    }

    @Override
    public IPage<WithdrawRecord> pageWithdrawRecords(Long userId, WithdrawPageQueryDTO queryDTO) {
        Page<WithdrawRecord> page = new Page<>(queryDTO.getPage(), queryDTO.getPageSize());
        return baseMapper.pageWithdrawRecords(page, userId, queryDTO);
    }

    @Override
    public WithdrawDetailDTO getWithdrawDetail(Long userId, Long withdrawId) {
        // 1. 查询提现记录
        LambdaQueryWrapper<WithdrawRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WithdrawRecord::getId, withdrawId)
               .eq(WithdrawRecord::getUserId, userId);
        
        WithdrawRecord record = getOne(wrapper);
        if (record == null) {
            throw new RuntimeException("提现记录不存在");
        }
        
        // 2. 转换为DTO
        WithdrawDetailDTO detailDTO = new WithdrawDetailDTO();
        BeanUtils.copyProperties(record, detailDTO);
        
        // 3. 设置状态描述
        detailDTO.setStatusDesc(STATUS_MAP.getOrDefault(record.getStatus(), record.getStatus()));
        
        return detailDTO;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean cancelWithdraw(Long userId, Long withdrawId) {
        // 1. 查询提现记录
        LambdaQueryWrapper<WithdrawRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WithdrawRecord::getId, withdrawId)
               .eq(WithdrawRecord::getUserId, userId)
               .eq(WithdrawRecord::getStatus, "pending");
        
        WithdrawRecord record = getOne(wrapper);
        if (record == null) {
            throw new RuntimeException("提现记录不存在或状态不允许取消");
        }
        
        // 2. 解冻余额
        int result = userBalanceMapper.unfreezeBalance(userId, record.getAmount());
        if (result <= 0) {
            throw new RuntimeException("余额解冻失败");
        }
        
        // 3. 更新提现记录状态
        record.setStatus("cancelled");
        record.setUpdatedAt(LocalDateTime.now());
        
        return updateById(record);
    }
    
    /**
     * 生成提现单号
     */
    private String generateWithdrawNo() {
        return "W" + System.currentTimeMillis() + UUID.randomUUID().toString().substring(0, 8);
    }
} 