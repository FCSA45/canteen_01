package com.example.demo01.dto.dashboard;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Dashboard窗口排行请求DTO
 * 
 * @author System
 * @since 2025-06-08
 */
@Data
@Schema(description = "Dashboard窗口排行请求参数")
public class DashboardTopWindowsDTO {

    @Schema(description = "时间范围", example = "today", allowableValues = {"today", "week", "month"})
    private String timeRange = "today";

    @Schema(description = "排序依据", example = "revenue", allowableValues = {"revenue", "orders", "customers"})
    private String rankBy = "revenue";

    @Schema(description = "餐厅ID筛选，可选", example = "1")
    private Long restaurantId;

    @Schema(description = "返回数量，可选，默认10", example = "10")
    private Integer limit = 10;
} 