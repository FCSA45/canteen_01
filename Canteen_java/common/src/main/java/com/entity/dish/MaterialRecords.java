package com.entity.dish;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 库存记录表
 * @TableName material_records
 */
@TableName(value ="material_records")
@Data
public class MaterialRecords {
    /**
     * 
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 物料ID
     */
    private Long materialId;

    /**
     * 食堂ID
     */
    private Long canteenId;

    /**
     * 类型：in, out, transfer, loss, adjust
     */
    private String type;

    /**
     * 数量
     */
    private BigDecimal quantity;

    /**
     * 单价
     */
    private BigDecimal unitPrice;

    /**
     * 总金额
     */
    private BigDecimal totalAmount;

    /**
     * 操作原因
     */
    private String reason;

    /**
     * 关联类型：purchase, production, waste
     */
    private String relatedType;

    /**
     * 关联ID
     */
    private Long relatedId;

    /**
     * 操作前库存
     */
    private BigDecimal stockBefore;

    /**
     * 操作后库存
     */
    private BigDecimal stockAfter;

    /**
     * 操作员ID
     */
    private Long operatorId;

    /**
     * 操作员类型：admin, window_staff
     */
    private String operatorType;

    /**
     * 备注
     */
    private String remark;

    /**
     * 
     */
    private Date createdAt;
} 