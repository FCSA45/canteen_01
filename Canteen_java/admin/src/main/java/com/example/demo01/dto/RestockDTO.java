package com.example.demo01.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Data
@Schema(description = "库存补货数据传输对象")
public class RestockDTO {

    @NotNull(message = "补货数量不能为空")
    @Min(value = 1, message = "补货数量必须大于0")
    @Schema(description = "补货数量", required = true)
    private Double quantity;

    @Schema(description = "单价")
    @Min(value = 0, message = "单价不能小于0")
    private Double unitPrice;

    @Schema(description = "总金额")
    private Double totalAmount;

    @Schema(description = "操作原因")
    private String reason;

    @Schema(description = "关联类型")
    private String relatedType;

    @Schema(description = "关联ID")
    private Long relatedId;

    @Schema(description = "备注")
    private String remark;

    @NotNull(message = "补货日期不能为空")
    @Schema(description = "补货日期", required = true)
    private LocalDate date;

    @Schema(description = "餐厅ID")
    private Long restaurantId;
} 