package com.example.demo02.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 购物车商品实体类
 * @TableName cart_items
 */
@TableName(value = "cart_items")
@Data
public class CartItem {
    
    /**
     * 购物车商品ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 购物车ID
     */
    private Long cartId;
    
    /**
     * 菜品ID
     */
    private Long dishId;
    
    /**
     * 窗口ID
     */
    private Long windowId;
    
    /**
     * 数量
     */
    private Integer quantity;
    
    /**
     * 单价
     */
    private BigDecimal price;
    
    /**
     * 总价
     */
    private BigDecimal totalPrice;
    
    /**
     * 规格信息
     */
    private String specifications;
    
    /**
     * 备注
     */
    private String remark;
    
    /**
     * 创建时间
     */
    private Date createdAt;
    
    /**
     * 更新时间
     */
    private Date updatedAt;
} 