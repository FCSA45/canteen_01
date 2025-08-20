package com.example.demo02.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.demo02.entity.UserBalance;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 用户余额Mapper
 */
@Mapper
public interface UserBalanceMapper extends BaseMapper<UserBalance> {
    
    /**
     * 根据用户ID获取余额信息
     */
    UserBalance selectByUserId(@Param("userId") Long userId);
    
    /**
     * 更新用户余额
     */
    int updateBalance(@Param("userId") Long userId, 
                      @Param("amount") BigDecimal amount, 
                      @Param("type") String type);
    
    /**
     * 冻结用户余额
     */
    int freezeBalance(@Param("userId") Long userId, 
                      @Param("amount") BigDecimal amount);
    
    /**
     * 解冻用户余额
     */
    int unfreezeBalance(@Param("userId") Long userId, 
                        @Param("amount") BigDecimal amount);
    
    /**
     * 创建用户余额账户
     */
    int createUserBalance(@Param("userId") Long userId);

    /**
     * 获取用户余额信息
     * @param userId 用户ID
     * @return 余额信息
     */
    Map<String, Object> getUserBalanceInfo(@Param("userId") Long userId);
    
    /**
     * 分页查询用户余额日志
     * @param userId 用户ID
     * @param offset 偏移量
     * @param size 每页大小
     * @param type 类型筛选
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 余额日志列表
     */
    List<Map<String, Object>> getUserBalanceLogsPage(@Param("userId") Long userId, 
                                                     @Param("offset") Integer offset, 
                                                     @Param("size") Integer size,
                                                     @Param("type") String type,
                                                     @Param("startDate") String startDate,
                                                     @Param("endDate") String endDate);
    
    /**
     * 统计用户余额日志数量
     * @param userId 用户ID
     * @param type 类型筛选
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 日志数量
     */
    Integer countUserBalanceLogs(@Param("userId") Long userId, 
                                @Param("type") String type,
                                @Param("startDate") String startDate,
                                @Param("endDate") String endDate);
    
    /**
     * 获取用户消费统计
     * @param userId 用户ID
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 消费统计数据
     */
    Map<String, Object> getUserConsumptionStats(@Param("userId") Long userId,
                                               @Param("startDate") String startDate,
                                               @Param("endDate") String endDate);
} 