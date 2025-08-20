package com.example.demo02.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.entity.system.Payments;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 支付记录数据访问层
 */
@Mapper
public interface PaymentsMapper extends BaseMapper<Payments> {
    
    /**
     * 根据支付单号查询支付记录
     */
    @Select("SELECT * FROM payments WHERE payment_no = #{paymentNo}")
    Payments selectByPaymentNo(@Param("paymentNo") String paymentNo);
    
    /**
     * 根据订单ID查询支付记录
     */
    @Select("SELECT * FROM payments WHERE order_id = #{orderId} ORDER BY created_at DESC LIMIT 1")
    Payments selectByOrderId(@Param("orderId") Long orderId);
    
    /**
     * 根据第三方支付单号查询支付记录
     */
    @Select("SELECT * FROM payments WHERE third_party_no = #{thirdPartyNo}")
    Payments selectByThirdPartyNo(@Param("thirdPartyNo") String thirdPartyNo);
} 