package com.example.demo01.pojo.vo;

import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Dashboard总览数据响应VO
 * 
 * @author System
 * @since 2025-06-08
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Dashboard总览数据响应")
public class DashboardOverviewVO {

    @Schema(description = "查询日期")
    private String date;

    @Schema(description = "最后更新时间")
    private LocalDateTime lastUpdated;

    @Schema(description = "关键指标")
    private Map<String, Object> keyMetrics;

    @Schema(description = "运营状态")
    private Map<String, Object> operationalStatus;

    @Schema(description = "趋势数据")
    private Map<String, Object> trends;

    @Schema(description = "实时数据")
    private Map<String, Object> realtime;

    @Schema(description = "今日亮点")
    private List<TodayHighlight> todayHighlights;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class KeyMetrics {
        @Schema(description = "总营业额")
        private MetricValue totalRevenue;

        @Schema(description = "总订单数")
        private MetricValue totalOrders;

        @Schema(description = "总客户数")
        private MetricValue totalCustomers;

        @Schema(description = "平均订单价值")
        private MetricValue avgOrderValue;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MetricValue {
        @Schema(description = "当前值")
        private BigDecimal value;

        @Schema(description = "货币单位")
        private String currency;

        @Schema(description = "变化百分比")
        private BigDecimal change;

        @Schema(description = "趋势方向")
        private String trend;

        @Schema(description = "昨日值")
        private BigDecimal yesterday;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OperationalStatus {
        @Schema(description = "活跃餐厅数")
        private Integer activeRestaurants;

        @Schema(description = "总餐厅数")
        private Integer totalRestaurants;

        @Schema(description = "活跃窗口数")
        private Integer activeWindows;

        @Schema(description = "总窗口数")
        private Integer totalWindows;

        @Schema(description = "活跃菜品数")
        private Integer activeDishes;

        @Schema(description = "总菜品数")
        private Integer totalDishes;

        @Schema(description = "系统健康状态")
        private String systemHealth;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RealTimeStats {
        @Schema(description = "当前客户数")
        private Integer currentCustomers;

        @Schema(description = "队列长度")
        private Integer queueLength;

        @Schema(description = "服务率")
        private BigDecimal servingRate;

        @Schema(description = "平均等待时间")
        private BigDecimal avgWaitTime;

        @Schema(description = "高峰时段")
        private String peakHour;

        @Schema(description = "最忙窗口")
        private String busiestWindow;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TodayHighlight {
        @Schema(description = "类型")
        private String type;

        @Schema(description = "图标")
        private String icon;

        @Schema(description = "标题")
        private String title;

        @Schema(description = "描述")
        private String description;
    }
} 