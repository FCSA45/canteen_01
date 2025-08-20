package com.example.demo02.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.demo02.entity.Order;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 订单数据访问层
 */
@Mapper
public interface OrderMapper extends BaseMapper<Order> {
    
    /**
     * 根据用户ID和状态查询订单
     */
    @Select("<script>" +
            "SELECT * FROM orders " +
            "WHERE user_id = #{userId} AND user_type = 'student' " +
            "AND deleted_at IS NULL " +
            "<if test='status != null and status != \"\"'>" +
            "AND status = #{status} " +
            "</if>" +
            "ORDER BY created_at DESC " +
            "LIMIT #{offset}, #{size}" +
            "</script>")
    List<Order> selectByUserIdAndStatus(@Param("userId") Long userId, 
                                        @Param("status") String status,
                                        @Param("offset") Integer offset, 
                                        @Param("size") Integer size);
    
    /**
     * 根据用户ID统计订单数量
     */
    @Select("<script>" +
            "SELECT COUNT(*) FROM orders " +
            "WHERE user_id = #{userId} AND user_type = 'student' " +
            "AND deleted_at IS NULL " +
            "<if test='status != null and status != \"\"'>" +
            "AND status = #{status} " +
            "</if>" +
            "</script>")
    Integer countByUserIdAndStatus(@Param("userId") Long userId, @Param("status") String status);
    
    /**
     * 根据订单ID和用户ID查询订单
     */
    @Select("SELECT * FROM orders WHERE id = #{orderId} AND user_id = #{userId} AND user_type = 'student' AND deleted_at IS NULL")
    Order selectByIdAndUserId(@Param("orderId") Long orderId, @Param("userId") Long userId);
    
    /**
     * 查询已支付但未接单的订单（用于恢复支付超时任务）
     */
    @Select("SELECT * FROM orders " +
            "WHERE status = 'paid' AND payment_status = 'paid' " +
            "AND user_type = 'student' AND deleted_at IS NULL " +
            "AND paid_at IS NOT NULL " +
            "ORDER BY paid_at ASC")
    List<Order> selectPaidButNotAcceptedOrders();
    
    /**
     * 查询制作完成但未确认的订单（用于恢复取餐超时任务）
     */
    @Select("SELECT * FROM orders " +
            "WHERE status = 'ready' " +
            "AND user_type = 'student' AND deleted_at IS NULL " +
            "AND ready_at IS NOT NULL " +
            "ORDER BY ready_at ASC")
    List<Order> selectReadyButNotCompletedOrders();
    
    /**
     * 获取学生偏好餐厅列表（基于订单历史）
     * 统计指定天数内该学生的订单，按餐厅使用频率降序返回
     */
    @Select("SELECT DISTINCT w.restaurant_id " +
            "FROM orders o " +
            "INNER JOIN windows w ON o.window_id = w.id " +
            "WHERE o.user_id = #{studentId} " +
            "AND o.user_type = 'student' " +
            "AND o.deleted_at IS NULL " +
            "AND o.status IN ('paid', 'accepted', 'preparing', 'ready', 'completed') " +
            "AND o.created_at >= DATE_SUB(NOW(), INTERVAL #{days} DAY) " +
            "GROUP BY w.restaurant_id " +
            "ORDER BY COUNT(*) DESC " +
            "LIMIT 5")
    List<Long> selectStudentPreferredRestaurants(@Param("studentId") Long studentId, @Param("days") Integer days);
} 