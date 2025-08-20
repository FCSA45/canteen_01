package com.example.demo02.controller;

import com.example.demo02.Vo.CartVO;
import com.example.demo02.dto.AddToCartRequest;
import com.example.demo02.service.CartService;
import com.result.Result;
import com.result.ResultCodeEnum;
import com.utils.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.util.List;

/**
 * 购物车控制器
 */
@RestController
@RequestMapping("/api/cart")
public class CartController {

    @Autowired
    private CartService cartService;

    /**
     * 添加商品到购物车
     */
    @PostMapping("/add")
    public Result<String> addToCart(@Valid @RequestBody AddToCartRequest request, HttpServletRequest httpRequest) {
        try {
            String token = extractToken(httpRequest);
            if (token == null) {
                return Result.error(ResultCodeEnum.UNAUTHORIZED.getCode(), "用户未登录");
            }
            
            Long userId = JwtUtil.getUserId(token);
            if (userId == null) {
                return Result.error(ResultCodeEnum.UNAUTHORIZED.getCode(), "无效的用户认证");
            }
            
            cartService.addToCart(userId, request);
            return Result.success("添加到购物车成功");
        } catch (Exception e) {
            return Result.error("添加到购物车失败：" + e.getMessage());
        }
    }

    /**
     * 获取用户所有购物车
     */
    @GetMapping("/list")
    public Result<List<CartVO>> getUserCarts(HttpServletRequest httpRequest) {
        try {
            String token = extractToken(httpRequest);
            if (token == null) {
                return Result.error(ResultCodeEnum.UNAUTHORIZED.getCode(), "用户未登录");
            }
            
            Long userId = JwtUtil.getUserId(token);
            if (userId == null) {
                return Result.error(ResultCodeEnum.UNAUTHORIZED.getCode(), "无效的用户认证");
            }
            
            List<CartVO> carts = cartService.getUserCarts(userId);
            return Result.success(carts);
        } catch (Exception e) {
            return Result.error("获取购物车失败：" + e.getMessage());
        }
    }

    /**
     * 获取指定餐厅的购物车
     */
    @GetMapping("/restaurant/{restaurantId}")
    public Result<CartVO> getCartByRestaurant(@PathVariable Long restaurantId, HttpServletRequest httpRequest) {
        try {
            String token = extractToken(httpRequest);
            if (token == null) {
                return Result.error(ResultCodeEnum.UNAUTHORIZED.getCode(), "用户未登录");
            }
            
            Long userId = JwtUtil.getUserId(token);
            if (userId == null) {
                return Result.error(ResultCodeEnum.UNAUTHORIZED.getCode(), "无效的用户认证");
            }
            
            CartVO cart = cartService.getCartByRestaurant(userId, restaurantId);
            return Result.success(cart);
        } catch (Exception e) {
            return Result.error("获取购物车失败：" + e.getMessage());
        }
    }

    /**
     * 更新购物车商品数量
     */
    @PutMapping("/item/{cartItemId}/quantity")
    public Result<String> updateCartItemQuantity(@PathVariable Long cartItemId, @RequestParam Integer quantity, HttpServletRequest httpRequest) {
        try {
            String token = extractToken(httpRequest);
            if (token == null) {
                return Result.error(ResultCodeEnum.UNAUTHORIZED.getCode(), "用户未登录");
            }
            
            Long userId = JwtUtil.getUserId(token);
            if (userId == null) {
                return Result.error(ResultCodeEnum.UNAUTHORIZED.getCode(), "无效的用户认证");
            }
            
            cartService.updateCartItemQuantity(userId, cartItemId, quantity);
            return Result.success("更新数量成功");
        } catch (Exception e) {
            return Result.error("更新数量失败：" + e.getMessage());
        }
    }

    /**
     * 删除购物车商品
     */
    @DeleteMapping("/item/{cartItemId}")
    public Result<String> removeCartItem(@PathVariable Long cartItemId, HttpServletRequest httpRequest) {
        try {
            String token = extractToken(httpRequest);
            if (token == null) {
                return Result.error(ResultCodeEnum.UNAUTHORIZED.getCode(), "用户未登录");
            }
            
            Long userId = JwtUtil.getUserId(token);
            if (userId == null) {
                return Result.error(ResultCodeEnum.UNAUTHORIZED.getCode(), "无效的用户认证");
            }
            
            cartService.removeCartItem(userId, cartItemId);
            return Result.success("删除商品成功");
        } catch (Exception e) {
            return Result.error("删除商品失败：" + e.getMessage());
        }
    }

    /**
     * 清空指定餐厅的购物车
     */
    @DeleteMapping("/restaurant/{restaurantId}")
    public Result<String> clearCart(@PathVariable Long restaurantId, HttpServletRequest httpRequest) {
        try {
            String token = extractToken(httpRequest);
            if (token == null) {
                return Result.error(ResultCodeEnum.UNAUTHORIZED.getCode(), "用户未登录");
            }
            
            Long userId = JwtUtil.getUserId(token);
            if (userId == null) {
                return Result.error(ResultCodeEnum.UNAUTHORIZED.getCode(), "无效的用户认证");
            }
            
            cartService.clearCart(userId, restaurantId);
            return Result.success("清空购物车成功");
        } catch (Exception e) {
            return Result.error("清空购物车失败：" + e.getMessage());
        }
    }

    /**
     * 清空用户所有购物车
     */
    @DeleteMapping("/clear-all")
    public Result<String> clearAllCarts(HttpServletRequest httpRequest) {
        try {
            String token = extractToken(httpRequest);
            if (token == null) {
                return Result.error(ResultCodeEnum.UNAUTHORIZED.getCode(), "用户未登录");
            }
            
            Long userId = JwtUtil.getUserId(token);
            if (userId == null) {
                return Result.error(ResultCodeEnum.UNAUTHORIZED.getCode(), "无效的用户认证");
            }
            
            cartService.clearAllCarts(userId);
            return Result.success("清空所有购物车成功");
        } catch (Exception e) {
            return Result.error("清空所有购物车失败：" + e.getMessage());
        }
    }

    /**
     * 从请求中提取token
     */
    private String extractToken(HttpServletRequest request) {
        String token = request.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            return token.substring(7);
        }
        return null;
    }
} 