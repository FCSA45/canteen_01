package com.example.demo01.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 物料操作记录实体类
 */
@Data
@TableName("material_records")
public class MaterialRecords {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long materialId;
    
    private Long restaurantId;  // 餐厅ID
    
    private String type;  // 类型：in, out, transfer, loss, adjust，替代原来的operationType
    
    private Double quantity;  // 数量，替代原来的amount
    
    private Double unitPrice;  // 单价
    
    private Double totalAmount;  // 总金额
    
    private String reason;  // 操作原因
    
    private String relatedType;  // 关联类型：purchase, production, waste
    
    private Long relatedId;  // 关联ID
    
    private Double stockBefore;
    
    private Double stockAfter;
    
    private Long operatorId;
    
    private String remark;
    
    private LocalDateTime createdAt;
} 