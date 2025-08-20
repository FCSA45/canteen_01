package com.example.demo02.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.demo02.Vo.CartItemVO;
import com.example.demo02.Vo.CartVO;
import com.example.demo02.dto.AddToCartRequest;
import com.example.demo02.dto.WindowDTO;
import com.example.demo02.entity.Cart;
import com.example.demo02.entity.CartItem;
import com.example.demo02.entity.Restaurant;
import com.example.demo02.mapper.CartItemMapper;
import com.example.demo02.mapper.CartMapper;
import com.example.demo02.mapper.DishMapper;
import com.example.demo02.mapper.RestaurantMapper;
import com.example.demo02.mapper.WindowMapper;
import com.example.demo02.service.CartService;
import com.entity.dish.Dishes;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 购物车服务实现类
 */
@Service
public class CartServiceImpl implements CartService {

    @Autowired
    private CartMapper cartMapper;

    @Autowired
    private CartItemMapper cartItemMapper;

    @Autowired
    private DishMapper dishMapper;

    @Autowired
    private RestaurantMapper restaurantMapper;

    @Autowired
    private WindowMapper windowMapper;

    @Override
    @Transactional
    public void addToCart(Long userId, AddToCartRequest request) {
        // 查找或创建购物车
        Cart cart = cartMapper.findByUserIdAndRestaurantId(userId, request.getRestaurantId());
        if (cart == null) {
            cart = new Cart();
            cart.setUserId(userId);
            cart.setUserType("campus");
            cart.setRestaurantId(request.getRestaurantId());
            cartMapper.insert(cart);
        }

        // 查找是否已存在相同菜品
        CartItem existingItem = cartItemMapper.findByCartIdAndDishId(cart.getId(), request.getDishId());
        if (existingItem != null) {
            // 更新数量和总价
            existingItem.setQuantity(existingItem.getQuantity() + request.getQuantity());
            existingItem.setTotalPrice(existingItem.getPrice().multiply(BigDecimal.valueOf(existingItem.getQuantity())));
            cartItemMapper.updateById(existingItem);
        } else {
            // 创建新的购物车商品
            CartItem cartItem = new CartItem();
            cartItem.setCartId(cart.getId());
            cartItem.setDishId(request.getDishId());
            cartItem.setWindowId(request.getWindowId());
            cartItem.setQuantity(request.getQuantity());
            cartItem.setPrice(request.getPrice());
            cartItem.setTotalPrice(request.getPrice().multiply(BigDecimal.valueOf(request.getQuantity())));
            cartItem.setSpecifications(request.getSpecifications());
            cartItem.setRemark(request.getRemark());
            cartItemMapper.insert(cartItem);
        }
    }

    @Override
    public List<CartVO> getUserCarts(Long userId) {
        List<Cart> carts = cartMapper.findByUserId(userId);
        return carts.stream().map(this::convertToCartVO).collect(Collectors.toList());
    }

    @Override
    public CartVO getCartByRestaurant(Long userId, Long restaurantId) {
        Cart cart = cartMapper.findByUserIdAndRestaurantId(userId, restaurantId);
        if (cart == null) {
            return null;
        }
        return convertToCartVO(cart);
    }

    @Override
    @Transactional
    public void updateCartItemQuantity(Long userId, Long cartItemId, Integer quantity) {
        CartItem cartItem = cartItemMapper.selectById(cartItemId);
        if (cartItem != null) {
            // 验证购物车是否属于当前用户
            Cart cart = cartMapper.selectById(cartItem.getCartId());
            if (cart != null && cart.getUserId().equals(userId)) {
                if (quantity <= 0) {
                    cartItemMapper.deleteById(cartItemId);
                } else {
                    cartItem.setQuantity(quantity);
                    cartItem.setTotalPrice(cartItem.getPrice().multiply(BigDecimal.valueOf(quantity)));
                    cartItemMapper.updateById(cartItem);
                }
            }
        }
    }

    @Override
    @Transactional
    public void removeCartItem(Long userId, Long cartItemId) {
        CartItem cartItem = cartItemMapper.selectById(cartItemId);
        if (cartItem != null) {
            // 验证购物车是否属于当前用户
            Cart cart = cartMapper.selectById(cartItem.getCartId());
            if (cart != null && cart.getUserId().equals(userId)) {
                cartItemMapper.deleteById(cartItemId);
            }
        }
    }

    @Override
    @Transactional
    public void clearCart(Long userId, Long restaurantId) {
        Cart cart = cartMapper.findByUserIdAndRestaurantId(userId, restaurantId);
        if (cart != null) {
            QueryWrapper<CartItem> wrapper = new QueryWrapper<>();
            wrapper.eq("cart_id", cart.getId());
            cartItemMapper.delete(wrapper);
        }
    }

    @Override
    @Transactional
    public void clearAllCarts(Long userId) {
        List<Cart> carts = cartMapper.findByUserId(userId);
        for (Cart cart : carts) {
            QueryWrapper<CartItem> wrapper = new QueryWrapper<>();
            wrapper.eq("cart_id", cart.getId());
            cartItemMapper.delete(wrapper);
        }
    }

    /**
     * 转换为CartVO
     */
    private CartVO convertToCartVO(Cart cart) {
        CartVO cartVO = new CartVO();
        BeanUtils.copyProperties(cart, cartVO);

        // 获取餐厅信息
        Restaurant restaurant = restaurantMapper.selectById(cart.getRestaurantId());
        if (restaurant != null) {
            cartVO.setRestaurantName(restaurant.getName());
        }

        // 获取购物车商品列表
        List<CartItem> cartItems = cartItemMapper.findByCartId(cart.getId());
        List<CartItemVO> itemVOs = new ArrayList<>();
        BigDecimal totalAmount = BigDecimal.ZERO;
        int totalQuantity = 0;

        for (CartItem item : cartItems) {
            CartItemVO itemVO = new CartItemVO();
            BeanUtils.copyProperties(item, itemVO);

            // 获取菜品信息
            Dishes dish = dishMapper.selectById(item.getDishId());
            if (dish != null) {
                itemVO.setDishName(dish.getName());
                itemVO.setDishImage(dish.getImage());
            }

            // 获取窗口信息
            WindowDTO window = windowMapper.getWindowById(item.getWindowId());
            if (window != null) {
                itemVO.setWindowName(window.getName());
            }

            itemVOs.add(itemVO);
            totalAmount = totalAmount.add(item.getTotalPrice());
            totalQuantity += item.getQuantity();
        }

        cartVO.setItems(itemVOs);
        cartVO.setTotalAmount(totalAmount);
        cartVO.setTotalQuantity(totalQuantity);

        return cartVO;
    }
}