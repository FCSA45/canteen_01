package com.example.demo02.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.demo02.entity.CampusUser;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

import java.math.BigDecimal;

/**
 * 用户数据访问层
 */
@Mapper
public interface CampusUserMapper extends BaseMapper<CampusUser> {

    /**
     * 更新用户积分
     * @param userId 用户ID
     * @param points 新积分值
     * @return 影响行数
     */
    @Update("UPDATE campus_users SET points = #{points}, updated_at = NOW() WHERE id = #{userId}")
    int updateUserPoints(@Param("userId") Long userId, @Param("points") Integer points);

    /**
     * 更新用户余额
     * @param userId 用户ID
     * @param balance 新余额
     * @return 影响行数
     */
    @Update("UPDATE campus_users SET balance = #{balance}, updated_at = NOW() WHERE id = #{userId}")
    int updateUserBalance(@Param("userId") Long userId, @Param("balance") BigDecimal balance);

    /**
     * 更新用户等级和经验值
     * @param userId 用户ID
     * @param level 新等级
     * @param exp 新经验值
     * @return 影响行数
     */
    @Update("UPDATE campus_users SET level = #{level}, exp = #{exp}, updated_at = NOW() WHERE id = #{userId}")
    int updateUserLevelAndExp(@Param("userId") Long userId, @Param("level") Integer level, @Param("exp") Integer exp);
} 