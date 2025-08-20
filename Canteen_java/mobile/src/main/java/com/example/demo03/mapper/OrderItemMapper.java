package com.example.demo03.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.demo03.entity.OrderItem;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

/**
 * 订单项数据访问层接口
 */
@Mapper
public interface OrderItemMapper extends BaseMapper<OrderItem> {
    
    /**
     * 根据订单ID查询订单项
     */
    @Select("SELECT * FROM order_items WHERE order_id = #{orderId} ORDER BY id ASC")
    List<OrderItem> findByOrderId(@Param("orderId") Long orderId);
    
    /**
     * 根据订单ID查询订单项详情（包含菜品信息）
     */
    List<Map<String, Object>> selectOrderItemsWithDishInfo(@Param("orderId") Long orderId);
    
    /**
     * 根据菜品ID查询相关订单项
     */
    @Select("SELECT * FROM order_items WHERE dish_id = #{dishId} ORDER BY created_at DESC LIMIT #{limit}")
    List<OrderItem> findByDishId(@Param("dishId") Long dishId, @Param("limit") Integer limit);
    
    /**
     * 批量插入订单项
     */
    int insertBatch(@Param("orderItems") List<OrderItem> orderItems);
    
    /**
     * 获取菜品销量统计
     */
    List<Map<String, Object>> getDishSalesStats(@Param("startDate") String startDate,
                                               @Param("endDate") String endDate,
                                               @Param("restaurantId") Long restaurantId,
                                               @Param("limit") Integer limit);
} 