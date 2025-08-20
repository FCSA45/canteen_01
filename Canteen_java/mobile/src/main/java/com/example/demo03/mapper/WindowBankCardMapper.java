package com.example.demo03.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.demo03.entity.WindowBankCard;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 窗口银行卡Mapper接口
 */
@Mapper
public interface WindowBankCardMapper extends BaseMapper<WindowBankCard> {

    /**
     * 获取窗口的银行卡/支付账户列表
     * @param windowId 窗口ID
     * @return 银行卡/支付账户列表
     */
    List<WindowBankCard> selectWindowBankCards(@Param("windowId") Long windowId);
    
    /**
     * 获取窗口的默认银行卡/支付账户
     * @param windowId 窗口ID
     * @return 默认银行卡/支付账户
     */
    WindowBankCard selectDefaultBankCard(@Param("windowId") Long windowId);
    
    /**
     * 设置银行卡为默认
     * @param windowId 窗口ID
     * @param cardId 银行卡ID
     * @return 影响行数
     */
    int setDefaultBankCard(@Param("windowId") Long windowId, @Param("cardId") Long cardId);
    
    /**
     * 重置窗口的所有默认银行卡状态
     * @param windowId 窗口ID
     * @return 影响行数
     */
    int resetDefaultStatus(@Param("windowId") Long windowId);
} 