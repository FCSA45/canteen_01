package com.example.demo02.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.demo02.entity.UserCoupon;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.math.BigDecimal;
import java.util.List;

/**
 * 用户优惠券数据访问层
 */
@Mapper
public interface UserCouponMapper extends BaseMapper<UserCoupon> {

    /**
     * 查询用户可用优惠券
     * @param userId 用户ID
     * @param minAmount 最低消费金额
     * @return 可用优惠券列表
     */
    @Select("SELECT * FROM user_coupons WHERE user_id = #{userId} AND status = 'unused' " +
            "AND expires_at > NOW() AND min_amount <= #{minAmount} ORDER BY discount_value DESC")
    List<UserCoupon> selectAvailableCoupons(@Param("userId") Long userId, @Param("minAmount") BigDecimal minAmount);

    /**
     * 查询用户所有优惠券
     * @param userId 用户ID
     * @return 优惠券列表
     */
    @Select("SELECT * FROM user_coupons WHERE user_id = #{userId} ORDER BY created_at DESC")
    List<UserCoupon> selectUserCoupons(@Param("userId") Long userId);

    /**
     * 使用优惠券
     * @param id 优惠券ID
     * @param orderId 订单ID
     * @return 影响行数
     */
    @Update("UPDATE user_coupons SET status = 'used', used_order_id = #{orderId}, used_at = NOW(), updated_at = NOW() WHERE id = #{id}")
    int useCoupon(@Param("id") Long id, @Param("orderId") Long orderId);

    /**
     * 统计用户可用优惠券数量
     * @param userId 用户ID
     * @return 可用优惠券数量
     */
    @Select("SELECT COUNT(*) FROM user_coupons WHERE user_id = #{userId} AND status = 'unused' AND expires_at > NOW()")
    Integer countAvailableCoupons(@Param("userId") Long userId);
} 