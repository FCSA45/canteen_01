package com.example.demo02.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.demo02.entity.CartItem;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 购物车商品数据访问层
 */
@Mapper
public interface CartItemMapper extends BaseMapper<CartItem> {

    /**
     * 根据购物车ID查找所有商品
     */
    @Select("SELECT * FROM cart_items WHERE cart_id = #{cartId}")
    List<CartItem> findByCartId(@Param("cartId") Long cartId);

    /**
     * 根据购物车ID和菜品ID查找商品
     */
    @Select("SELECT * FROM cart_items WHERE cart_id = #{cartId} AND dish_id = #{dishId}")
    CartItem findByCartIdAndDishId(@Param("cartId") Long cartId, @Param("dishId") Long dishId);

    /**
     * 根据用户ID查找所有购物车商品（跨餐厅）
     */
    @Select("SELECT ci.* FROM cart_items ci INNER JOIN carts c ON ci.cart_id = c.id WHERE c.user_id = #{userId}")
    List<CartItem> findByUserId(@Param("userId") Long userId);
} 