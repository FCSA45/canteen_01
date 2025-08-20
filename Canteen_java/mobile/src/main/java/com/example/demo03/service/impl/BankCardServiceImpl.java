package com.example.demo03.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.demo03.dto.BankCardDTO;
import com.example.demo03.entity.UserBankCard;
import com.example.demo03.mapper.UserBankCardMapper;
import com.example.demo03.service.IBankCardService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * 银行卡服务实现类
 */
@Service
public class BankCardServiceImpl extends ServiceImpl<UserBankCardMapper, UserBankCard> implements IBankCardService {

    /**
     * 银行卡号脱敏处理正则
     */
    private static final Pattern CARD_NUMBER_PATTERN = Pattern.compile("(\\d{4})\\d+(\\d{4})");

    @Override
    public List<BankCardDTO> listUserBankCards(Long userId) {
        List<UserBankCard> bankCards = baseMapper.listByUserId(userId);
        List<BankCardDTO> result = new ArrayList<>();
        
        for (UserBankCard bankCard : bankCards) {
            BankCardDTO dto = new BankCardDTO();
            BeanUtils.copyProperties(bankCard, dto);
            result.add(dto);
        }
        
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long addBankCard(Long userId, BankCardDTO bankCardDTO) {
        // 1. 检查该用户的银行卡数量是否达到上限(5张)
        LambdaQueryWrapper<UserBankCard> countWrapper = new LambdaQueryWrapper<>();
        countWrapper.eq(UserBankCard::getUserId, userId)
                .eq(UserBankCard::getStatus, true);
        
        long count = count(countWrapper);
        if (count >= 5) {
            throw new RuntimeException("最多只能添加5张银行卡");
        }
        
        // 2. 处理银行卡号脱敏
        String cardNumber = bankCardDTO.getCardNumber();
        String cardNumberMask = maskCardNumber(cardNumber);
        
        // 3. 判断是否需要设置为默认卡
        Boolean isDefault = bankCardDTO.getIsDefault();
        if (isDefault == null) {
            isDefault = count == 0; // 如果是第一张卡，则设置为默认卡
        }
        
        // 4. 如果设置为默认卡，则取消其他默认卡
        if (isDefault) {
            baseMapper.cancelDefault(userId);
        }
        
        // 5. 创建银行卡记录
        UserBankCard bankCard = new UserBankCard();
        BeanUtils.copyProperties(bankCardDTO, bankCard);
        
        bankCard.setUserId(userId);
        bankCard.setCardNumber(cardNumber); // 实际开发中应该加密存储
        bankCard.setCardNumberMask(cardNumberMask);
        bankCard.setIsDefault(isDefault);
        bankCard.setStatus(true);
        bankCard.setCreatedAt(LocalDateTime.now());
        bankCard.setUpdatedAt(LocalDateTime.now());
        
        save(bankCard);
        
        return bankCard.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean setDefaultBankCard(Long userId, Long bankCardId) {
        // 1. 检查银行卡是否存在且属于当前用户
        UserBankCard bankCard = getById(bankCardId);
        if (bankCard == null || !bankCard.getUserId().equals(userId)) {
            throw new RuntimeException("银行卡不存在或不属于当前用户");
        }
        
        // 2. 取消其他默认卡
        baseMapper.cancelDefault(userId);
        
        // 3. 设置当前卡为默认卡
        bankCard.setIsDefault(true);
        bankCard.setUpdatedAt(LocalDateTime.now());
        
        return updateById(bankCard);
    }

    @Override
    public boolean deleteBankCard(Long userId, Long bankCardId) {
        // 1. 检查银行卡是否存在且属于当前用户
        LambdaQueryWrapper<UserBankCard> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserBankCard::getId, bankCardId)
               .eq(UserBankCard::getUserId, userId);
        
        UserBankCard bankCard = getOne(wrapper);
        if (bankCard == null) {
            throw new RuntimeException("银行卡不存在或不属于当前用户");
        }
        
        // 2. 如果是默认卡，不允许删除
        if (bankCard.getIsDefault()) {
            throw new RuntimeException("默认银行卡不能删除，请先更换默认卡");
        }
        
        return removeById(bankCardId);
    }

    @Override
    public BankCardDTO getBankCardDetail(Long userId, Long bankCardId) {
        // 1. 检查银行卡是否存在且属于当前用户
        LambdaQueryWrapper<UserBankCard> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserBankCard::getId, bankCardId)
               .eq(UserBankCard::getUserId, userId);
        
        UserBankCard bankCard = getOne(wrapper);
        if (bankCard == null) {
            throw new RuntimeException("银行卡不存在或不属于当前用户");
        }
        
        // 2. 转换为DTO
        BankCardDTO dto = new BankCardDTO();
        BeanUtils.copyProperties(bankCard, dto);
        
        return dto;
    }
    
    /**
     * 银行卡号脱敏处理
     * 
     * @param cardNumber 原始卡号
     * @return 脱敏后的卡号
     */
    private String maskCardNumber(String cardNumber) {
        if (cardNumber == null || cardNumber.isEmpty()) {
            return "";
        }
        
        if (cardNumber.length() <= 8) {
            return cardNumber;
        }
        
        return cardNumber.substring(0, 4) + " **** **** " + cardNumber.substring(cardNumber.length() - 4);
    }
} 