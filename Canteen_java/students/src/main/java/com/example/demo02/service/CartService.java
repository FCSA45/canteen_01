package com.example.demo02.service;

import com.example.demo02.Vo.CartVO;
import com.example.demo02.dto.AddToCartRequest;

import java.util.List;

/**
 * 购物车服务接口
 */
public interface CartService {

    /**
     * 添加商品到购物车
     */
    void addToCart(Long userId, AddToCartRequest request);

    /**
     * 获取用户购物车列表
     */
    List<CartVO> getUserCarts(Long userId);

    /**
     * 获取指定餐厅的购物车
     */
    CartVO getCartByRestaurant(Long userId, Long restaurantId);

    /**
     * 更新购物车商品数量
     */
    void updateCartItemQuantity(Long userId, Long cartItemId, Integer quantity);

    /**
     * 删除购物车商品
     */
    void removeCartItem(Long userId, Long cartItemId);

    /**
     * 清空指定餐厅的购物车
     */
    void clearCart(Long userId, Long restaurantId);

    /**
     * 清空用户所有购物车
     */
    void clearAllCarts(Long userId);
} 