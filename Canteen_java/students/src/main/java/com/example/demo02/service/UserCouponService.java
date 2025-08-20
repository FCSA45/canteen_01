package com.example.demo02.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.demo02.entity.UserCoupon;
import com.result.Result;

import java.math.BigDecimal;
import java.util.List;

/**
 * 用户优惠券服务接口
 */
public interface UserCouponService {
    
    /**
     * 分页查询用户优惠券
     */
    Result<IPage<UserCoupon>> getUserCoupons(Long userId, String status, Integer page, Integer size);
    
    /**
     * 获取用户可用的优惠券
     */
    Result<List<UserCoupon>> getAvailableCoupons(Long userId, Long restaurantId, Long windowId, BigDecimal orderAmount);
    
    /**
     * 使用优惠券
     */
    Result<String> useCoupon(Long userId, Long couponId, Long orderId);
    
    /**
     * 领取优惠券
     */
    Result<String> receiveCoupon(Long userId, String couponCode);
    
    /**
     * 计算优惠券折扣金额
     */
    Result<BigDecimal> calculateDiscount(Long couponId, BigDecimal orderAmount);
    
    /**
     * 验证优惠券是否可用
     */
    Result<Boolean> validateCoupon(Long couponId, Long restaurantId, Long windowId, BigDecimal orderAmount);
    
    /**
     * 系统发放优惠券
     */
    Result<String> issueCoupon(Long userId, Long couponTypeId, String sourceType, String remark);
} 