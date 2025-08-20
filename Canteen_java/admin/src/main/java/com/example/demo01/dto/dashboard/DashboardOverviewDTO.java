package com.example.demo01.dto.dashboard;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;

/**
 * Dashboard总览数据请求DTO
 * 
 * @author System
 * @since 2025-06-08
 */
@Data
@Schema(description = "Dashboard总览数据请求参数")
public class DashboardOverviewDTO {

    @Schema(description = "时间范围：today, week, month", example = "today")
    private String timeRange = "today";

    @Schema(description = "查询日期，可选，默认今天", example = "2025-06-08")
    private LocalDate date;

    @Schema(description = "餐厅ID筛选，可选", example = "1")
    private Long restaurantId;

    @Schema(description = "是否对比昨日数据，可选，默认true", example = "true")
    private Boolean compareYesterday = true;
} 