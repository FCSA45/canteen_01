package com.example.demo02.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.demo02.entity.Cart;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 购物车数据访问层
 */
@Mapper
public interface CartMapper extends BaseMapper<Cart> {

    /**
     * 根据用户ID和餐厅ID查找购物车
     */
    @Select("SELECT * FROM carts WHERE user_id = #{userId} AND restaurant_id = #{restaurantId}")
    Cart findByUserIdAndRestaurantId(@Param("userId") Long userId, @Param("restaurantId") Long restaurantId);

    /**
     * 根据用户ID查找所有购物车
     */
    @Select("SELECT * FROM carts WHERE user_id = #{userId}")
    java.util.List<Cart> findByUserId(@Param("userId") Long userId);
} 