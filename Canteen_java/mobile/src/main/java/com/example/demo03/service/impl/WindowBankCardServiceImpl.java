package com.example.demo03.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.demo03.entity.WindowBankCard;
import com.example.demo03.mapper.WindowBankCardMapper;
import com.example.demo03.service.WindowBankCardService;
import com.result.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 窗口银行卡服务实现类
 */
@Slf4j
@Service
public class WindowBankCardServiceImpl implements WindowBankCardService {

    @Autowired
    private WindowBankCardMapper windowBankCardMapper;

    @Override
    public Result<List<WindowBankCard>> getWindowBankCards(Long windowId) {
        try {
            if (windowId == null) {
                return Result.error("窗口ID不能为空");
            }

            List<WindowBankCard> bankCards = windowBankCardMapper.selectWindowBankCards(windowId);
            return Result.success(bankCards);
        } catch (Exception e) {
            log.error("获取窗口银行卡列表失败", e);
            return Result.error("获取银行卡列表失败：" + e.getMessage());
        }
    }

    @Override
    public Result<WindowBankCard> getDefaultBankCard(Long windowId) {
        try {
            if (windowId == null) {
                return Result.error("窗口ID不能为空");
            }

            WindowBankCard defaultCard = windowBankCardMapper.selectDefaultBankCard(windowId);
            return Result.success(defaultCard);
        } catch (Exception e) {
            log.error("获取默认银行卡失败", e);
            return Result.error("获取默认银行卡失败：" + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<WindowBankCard> addBankCard(WindowBankCard bankCard) {
        try {
            // 验证必要字段
            if (bankCard.getWindowId() == null) {
                return Result.error("窗口ID不能为空");
            }
            if (bankCard.getAccountNumber() == null || bankCard.getAccountNumber().trim().isEmpty()) {
                return Result.error("账号不能为空");
            }

            // 检查账号是否已存在
            LambdaQueryWrapper<WindowBankCard> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(WindowBankCard::getWindowId, bankCard.getWindowId())
                       .eq(WindowBankCard::getAccountNumber, bankCard.getAccountNumber())
                       .eq(WindowBankCard::getStatus, 1);
            
            WindowBankCard existingCard = windowBankCardMapper.selectOne(queryWrapper);
            if (existingCard != null) {
                return Result.error("该账号已存在");
            }

            // 设置默认值
            bankCard.setCreateTime(LocalDateTime.now());
            bankCard.setUpdateTime(LocalDateTime.now());
            bankCard.setStatus(1);
            
            // 如果是第一张卡，设为默认
            List<WindowBankCard> existingCards = windowBankCardMapper.selectWindowBankCards(bankCard.getWindowId());
            if (existingCards.isEmpty()) {
                bankCard.setIsDefault(true);
            } else {
                bankCard.setIsDefault(false);
            }

            // 生成显示标签
            if (bankCard.getLabel() == null || bankCard.getLabel().trim().isEmpty()) {
                bankCard.setLabel(generateCardLabel(bankCard));
            }

            int result = windowBankCardMapper.insert(bankCard);
            if (result > 0) {
                return Result.success(bankCard, "添加银行卡成功");
            } else {
                return Result.error("添加银行卡失败");
            }

        } catch (Exception e) {
            log.error("添加银行卡失败", e);
            return Result.error("添加银行卡失败：" + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<WindowBankCard> addAlipayAccount(Long windowId, String alipayAccount, String realName) {
        try {
            WindowBankCard bankCard = new WindowBankCard();
            bankCard.setWindowId(windowId);
            bankCard.setAccountType("alipay");
            bankCard.setBankName("支付宝");
            bankCard.setBankCode("ALIPAY");
            bankCard.setAccountNumber(alipayAccount);
            bankCard.setHolderName(realName);
            bankCard.setIcon("alipay.png");
            bankCard.setLabel("支付宝-" + realName);

            return addBankCard(bankCard);
        } catch (Exception e) {
            log.error("添加支付宝账户失败", e);
            return Result.error("添加支付宝账户失败：" + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<WindowBankCard> addWechatAccount(Long windowId, String wechatOpenId, String realName) {
        try {
            WindowBankCard bankCard = new WindowBankCard();
            bankCard.setWindowId(windowId);
            bankCard.setAccountType("wechat");
            bankCard.setBankName("微信支付");
            bankCard.setBankCode("WECHAT");
            bankCard.setAccountNumber(wechatOpenId);
            bankCard.setHolderName(realName);
            bankCard.setIcon("wechat.png");
            bankCard.setLabel("微信-" + realName);

            return addBankCard(bankCard);
        } catch (Exception e) {
            log.error("添加微信账户失败", e);
            return Result.error("添加微信账户失败：" + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<Boolean> setDefaultBankCard(Long windowId, Long cardId) {
        try {
            if (windowId == null || cardId == null) {
                return Result.error("参数不能为空");
            }

            // 验证银行卡是否存在且属于该窗口
            WindowBankCard bankCard = windowBankCardMapper.selectById(cardId);
            if (bankCard == null || !bankCard.getWindowId().equals(windowId)) {
                return Result.error("银行卡不存在或不属于该窗口");
            }

            // 设置为默认
            int result = windowBankCardMapper.setDefaultBankCard(windowId, cardId);
            if (result > 0) {
                return Result.success(true, "设置默认银行卡成功");
            } else {
                return Result.error("设置默认银行卡失败");
            }

        } catch (Exception e) {
            log.error("设置默认银行卡失败", e);
            return Result.error("设置默认银行卡失败：" + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<Boolean> deleteBankCard(Long windowId, Long cardId) {
        try {
            if (windowId == null || cardId == null) {
                return Result.error("参数不能为空");
            }

            // 验证银行卡是否存在且属于该窗口
            WindowBankCard bankCard = windowBankCardMapper.selectById(cardId);
            if (bankCard == null || !bankCard.getWindowId().equals(windowId)) {
                return Result.error("银行卡不存在或不属于该窗口");
            }

            // 软删除：设置状态为禁用
            bankCard.setStatus(0);
            bankCard.setUpdateTime(LocalDateTime.now());
            
            int result = windowBankCardMapper.updateById(bankCard);
            if (result > 0) {
                // 如果删除的是默认卡，需要设置其他卡为默认
                if (bankCard.getIsDefault()) {
                    List<WindowBankCard> remainingCards = windowBankCardMapper.selectWindowBankCards(windowId);
                    if (!remainingCards.isEmpty()) {
                        WindowBankCard newDefault = remainingCards.get(0);
                        windowBankCardMapper.setDefaultBankCard(windowId, newDefault.getId());
                    }
                }

                return Result.success(true, "删除银行卡成功");
            } else {
                return Result.error("删除银行卡失败");
            }

        } catch (Exception e) {
            log.error("删除银行卡失败", e);
            return Result.error("删除银行卡失败：" + e.getMessage());
        }
    }

    /**
     * 生成银行卡显示标签
     */
    private String generateCardLabel(WindowBankCard bankCard) {
        if ("bank".equals(bankCard.getAccountType())) {
            String bankName = bankCard.getBankName() != null ? bankCard.getBankName() : "银行";
            String accountNumber = bankCard.getAccountNumber();
            String lastFour = accountNumber.length() > 4 ? 
                accountNumber.substring(accountNumber.length() - 4) : accountNumber;
            return bankName + "-" + lastFour;
        } else if ("alipay".equals(bankCard.getAccountType())) {
            return "支付宝-" + (bankCard.getHolderName() != null ? bankCard.getHolderName() : "账户");
        } else if ("wechat".equals(bankCard.getAccountType())) {
            return "微信-" + (bankCard.getHolderName() != null ? bankCard.getHolderName() : "账户");
        } else {
            return "未知账户类型";
        }
    }
} 