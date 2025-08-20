package com.example.demo02.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.demo02.entity.UserBalanceLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.math.BigDecimal;
import java.util.List;

/**
 * 用户余额记录数据访问层
 */
@Mapper
public interface UserBalanceLogMapper extends BaseMapper<UserBalanceLog> {

    /**
     * 查询用户余额变动记录
     * @param userId 用户ID
     * @param limit 限制条数
     * @return 余额记录列表
     */
    @Select("SELECT * FROM user_balance_logs WHERE user_id = #{userId} ORDER BY created_at DESC LIMIT #{limit}")
    List<UserBalanceLog> selectUserBalanceLogs(@Param("userId") Long userId, @Param("limit") Integer limit);

    /**
     * 统计用户消费总金额
     * @param userId 用户ID
     * @return 消费总金额
     */
    @Select("SELECT COALESCE(SUM(ABS(amount)), 0) FROM user_balance_logs WHERE user_id = #{userId} AND type = 'payment' AND amount < 0")
    BigDecimal sumUserConsumption(@Param("userId") Long userId);

    /**
     * 统计用户充值总金额
     * @param userId 用户ID
     * @return 充值总金额
     */
    @Select("SELECT COALESCE(SUM(amount), 0) FROM user_balance_logs WHERE user_id = #{userId} AND type = 'recharge' AND amount > 0")
    BigDecimal sumUserRecharge(@Param("userId") Long userId);

    /**
     * 分页查询用户余额变动记录
     */
    IPage<UserBalanceLog> selectUserBalanceLog(@Param("page") Page<UserBalanceLog> page,
                                               @Param("userId") Long userId,
                                               @Param("type") String type);
    
    /**
     * 获取用户最近的余额变动记录
     */
    List<UserBalanceLog> selectRecentLogs(@Param("userId") Long userId, 
                                          @Param("limit") Integer limit);
} 