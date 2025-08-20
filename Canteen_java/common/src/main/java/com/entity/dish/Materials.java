package com.entity.dish;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 物料管理表
 * @TableName materials
 */
@TableName(value ="materials")
@Data
public class Materials {
    /**
     * 
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 物料名称
     */
    private String name;

    /**
     * 物料编码
     */
    private String code;

    /**
     * 物料分类
     */
    private String category;

    /**
     * 计量单位
     */
    private String unit;

    /**
     * 当前库存
     */
    private BigDecimal currentStock;

    /**
     * 最小库存
     */
    private BigDecimal minStock;

    /**
     * 最大库存
     */
    private BigDecimal maxStock;

    /**
     * 单价
     */
    private BigDecimal unitPrice;

    /**
     * 供应商
     */
    private String supplier;

    /**
     * 供应商联系方式
     */
    private String supplierContact;

    /**
     * 保质期(天)
     */
    private Integer shelfLife;

    /**
     * 储存条件
     */
    private String storageConditions;

    /**
     * 状态：active, inactive, discontinued
     */
    private String status;

    /**
     * 
     */
    private Date createdAt;

    /**
     * 
     */
    private Date updatedAt;
} 