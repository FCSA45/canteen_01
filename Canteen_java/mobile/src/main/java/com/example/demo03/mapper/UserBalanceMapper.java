package com.example.demo03.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.demo03.entity.UserBalance;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;

/**
 * 用户余额Mapper接口
 */
@Mapper
public interface UserBalanceMapper extends BaseMapper<UserBalance> {

    /**
     * 查询用户余额信息
     *
     * @param userId 用户ID
     * @return 余额信息
     */
    UserBalance getByUserId(@Param("userId") Long userId);
    
    /**
     * 冻结用户余额
     *
     * @param userId 用户ID
     * @param amount 冻结金额
     * @return 影响行数
     */
    int freezeBalance(@Param("userId") Long userId, @Param("amount") BigDecimal amount);
    
    /**
     * 解冻用户余额
     *
     * @param userId 用户ID
     * @param amount 解冻金额
     * @return 影响行数
     */
    int unfreezeBalance(@Param("userId") Long userId, @Param("amount") BigDecimal amount);
    
    /**
     * 从冻结余额中扣减金额
     *
     * @param userId 用户ID
     * @param amount 扣减金额
     * @return 影响行数
     */
    int deductFromFrozen(@Param("userId") Long userId, @Param("amount") BigDecimal amount);
} 