package com.example.demo01.dto.dashboard;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;
import java.util.List;

/**
 * Dashboard趋势数据请求DTO
 * 
 * @author System
 * @since 2025-06-08
 */
@Data
@Schema(description = "Dashboard趋势数据请求参数")
public class DashboardTrendsDTO {

    @Schema(description = "时间范围", example = "week", allowableValues = {"today", "week", "month"})
    private String timeRange = "week";

    @Schema(description = "开始日期，可选", example = "2025-06-01")
    private LocalDate startDate;

    @Schema(description = "结束日期，可选", example = "2025-06-08")
    private LocalDate endDate;

    @Schema(description = "指标类型", example = "[\"revenue\", \"orders\"]")
    private List<String> metrics;

    @Schema(description = "餐厅ID筛选，可选", example = "1")
    private Long restaurantId;

    @Schema(description = "数据粒度", example = "hour", allowableValues = {"hour", "day"})
    private String granularity;
} 