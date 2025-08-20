package com.example.demo01.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 库存物料实体类
 */
@Data
@TableName("materials")
public class Materials {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long restaurantId;  // 餐厅ID
    
    private String name;
    
    private String code;
    
    private String category;  // 材料分类，替代原来的type
    
    private String unit;
    
    private Double currentStock;  // 当前库存，替代原来的stock
    
    private Double minStock;  // 最小库存，替代原来的threshold
    
    private Double maxStock;  // 最大库存
    
    private Double unitPrice;  // 单价
    
    private String supplier;  // 供应商
    
    private String supplierContact;  // 供应商联系方式
    
    private Integer shelfLife;  // 保质期(天)
    
    private String storageConditions;  // 储存条件
    
    private String status;  // 状态：active, inactive, discontinued
    
    private LocalDateTime createdAt;
    
    private LocalDateTime updatedAt;
} 