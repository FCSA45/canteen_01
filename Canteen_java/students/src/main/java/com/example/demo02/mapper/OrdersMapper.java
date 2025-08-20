package com.example.demo02.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.entity.order.Orders;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 订单数据访问层
 */
@Mapper
public interface OrdersMapper extends BaseMapper<Orders> {
    
    /**
     * 根据用户ID和状态查询订单
     */
    @Select("<script>" +
            "SELECT * FROM orders " +
            "WHERE user_id = #{userId} AND user_type = 'campus' " +
            "AND deleted_at IS NULL " +
            "<if test='status != null and status != \"\"'>" +
            "AND status = #{status} " +
            "</if>" +
            "ORDER BY created_at DESC " +
            "LIMIT #{offset}, #{size}" +
            "</script>")
    List<Orders> selectByUserIdAndStatus(@Param("userId") Long userId, 
                                        @Param("status") String status,
                                        @Param("offset") Integer offset, 
                                        @Param("size") Integer size);
    
    /**
     * 根据用户ID统计订单数量
     */
    @Select("<script>" +
            "SELECT COUNT(*) FROM orders " +
            "WHERE user_id = #{userId} AND user_type = 'campus' " +
            "AND deleted_at IS NULL " +
            "<if test='status != null and status != \"\"'>" +
            "AND status = #{status} " +
            "</if>" +
            "</script>")
    Integer countByUserIdAndStatus(@Param("userId") Long userId, @Param("status") String status);
    
    /**
     * 根据订单ID和用户ID查询订单
     */
    @Select("SELECT * FROM orders WHERE id = #{orderId} AND user_id = #{userId} AND user_type = 'campus' AND deleted_at IS NULL")
    Orders selectByIdAndUserId(@Param("orderId") Long orderId, @Param("userId") Long userId);
} 