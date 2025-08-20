package com.example.demo01.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Data
@Schema(description = "库存物料数据传输对象")
public class InventoryDTO {

    @Schema(description = "物料ID")
    private Long id;

    @NotBlank(message = "物料名称不能为空")
    @Schema(description = "物料名称", required = true)
    private String name;

    @Schema(description = "物料编码")
    private String code;

    @NotBlank(message = "物料分类不能为空")
    @Schema(description = "物料分类", required = true)
    private String category;

    @NotNull(message = "当前库存不能为空")
    @Min(value = 0, message = "当前库存不能小于0")
    @Schema(description = "当前库存", required = true)
    private Double currentStock;

    @NotBlank(message = "单位不能为空")
    @Schema(description = "单位", required = true)
    private String unit;

    @NotNull(message = "最小库存不能为空")
    @Min(value = 0, message = "最小库存不能小于0")
    @Schema(description = "最小库存", required = true)
    private Double minStock;

    @Schema(description = "最大库存")
    @Min(value = 0, message = "最大库存不能小于0")
    private Double maxStock;

    @Schema(description = "单价")
    @Min(value = 0, message = "单价不能小于0")
    private Double unitPrice;

    @Schema(description = "供应商")
    private String supplier;

    @Schema(description = "供应商联系方式")
    private String supplierContact;

    @Schema(description = "保质期(天)")
    private Integer shelfLife;

    @Schema(description = "储存条件")
    private String storageConditions;

    @Schema(description = "状态：active, inactive, discontinued")
    private String status = "active";

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
    
    // 前端兼容字段
    @Schema(description = "物料类型（等同于category）")
    private String type;
    
    @Schema(description = "库存数量（等同于currentStock）")
    private Double stock;
    
    @Schema(description = "预警阈值（等同于minStock）")
    private Double threshold;
    
    /**
     * 额外字段，用于存储与前端兼容的字段
     * 这些字段不会被序列化到JSON中作为单独字段，
     * 而是会被用于序列化时动态添加到对象中
     */
    @Schema(hidden = true)
    private Map<String, Object> additionalFields = new HashMap<>();
} 