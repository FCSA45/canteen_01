package com.example.demo03.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.demo03.entity.WindowBalance;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;

/**
 * 窗口余额Mapper接口
 */
@Mapper
public interface WindowBalanceMapper extends BaseMapper<WindowBalance> {

    /**
     * 根据窗口ID获取余额信息
     * @param windowId 窗口ID
     * @return 余额信息
     */
    WindowBalance selectByWindowId(@Param("windowId") Long windowId);

    /**
     * 增加余额
     * @param windowId 窗口ID
     * @param amount 金额
     * @return 影响行数
     */
    int addBalance(@Param("windowId") Long windowId, @Param("amount") BigDecimal amount);

    /**
     * 减少余额
     * @param windowId 窗口ID
     * @param amount 金额
     * @return 影响行数
     */
    int deductBalance(@Param("windowId") Long windowId, @Param("amount") BigDecimal amount);

    /**
     * 冻结余额
     * @param windowId 窗口ID
     * @param amount 金额
     * @return 影响行数
     */
    int freezeBalance(@Param("windowId") Long windowId, @Param("amount") BigDecimal amount);

    /**
     * 解冻余额
     * @param windowId 窗口ID
     * @param amount 金额
     * @return 影响行数
     */
    int unfreezeBalance(@Param("windowId") Long windowId, @Param("amount") BigDecimal amount);

    /**
     * 更新今日收入
     * @param windowId 窗口ID
     * @param amount 金额
     * @return 影响行数
     */
    int updateTodayIncome(@Param("windowId") Long windowId, @Param("amount") BigDecimal amount);

    /**
     * 增加累计收入
     * @param windowId 窗口ID
     * @param amount 金额
     * @return 影响行数
     */
    int addTotalIncome(@Param("windowId") Long windowId, @Param("amount") BigDecimal amount);

    /**
     * 增加累计提现
     * @param windowId 窗口ID
     * @param amount 金额
     * @return 影响行数
     */
    int addTotalWithdraw(@Param("windowId") Long windowId, @Param("amount") BigDecimal amount);
} 