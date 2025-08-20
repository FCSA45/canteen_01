package com.example.demo01.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 统计数据传输对象
 * 
 * @author AI Assistant
 * @since 2024-12-19
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StatisticsDTO {

    // ==================== 基础统计信息 ====================

    /**
     * 统计时间范围
     */
    private String timeRange;

    /**
     * 开始时间
     */
    private LocalDateTime startTime;

    /**
     * 结束时间
     */
    private LocalDateTime endTime;

    /**
     * 总数
     */
    private Long totalCount;

    /**
     * 今日新增数量
     */
    private Long todayAddedCount;

    /**
     * 昨日新增数量
     */
    private Long yesterdayAddedCount;

    /**
     * 本周新增数量
     */
    private Long weekAddedCount;

    /**
     * 本月新增数量
     */
    private Long monthAddedCount;

    /**
     * 增长率（百分比）
     */
    private BigDecimal growthRate;

    // ==================== 评价相关统计 ====================

    /**
     * 平均评分
     */
    private BigDecimal averageRating;

    /**
     * 好评数量
     */
    private Long positiveCount;

    /**
     * 中评数量
     */
    private Long neutralCount;

    /**
     * 差评数量
     */
    private Long negativeCount;

    /**
     * 好评率
     */
    private BigDecimal positiveRate;

    /**
     * 评分分布
     */
    private Map<Integer, Long> ratingDistribution;

    /**
     * 待审核评价数量
     */
    private Long pendingReviewCount;

    /**
     * 已通过评价数量
     */
    private Long approvedReviewCount;

    /**
     * 已拒绝评价数量
     */
    private Long rejectedReviewCount;

    /**
     * 已隐藏评价数量
     */
    private Long hiddenReviewCount;

    /**
     * 热门标签
     */
    private List<TagStatistic> popularTags;

    // ==================== 敏感词相关统计 ====================

    /**
     * 启用的敏感词数量
     */
    private Long enabledSensitiveWordCount;

    /**
     * 禁用的敏感词数量
     */
    private Long disabledSensitiveWordCount;

    /**
     * 按类型分组的敏感词统计
     */
    private Map<String, Long> sensitiveWordByType;

    /**
     * 按严重程度分组的敏感词统计
     */
    private Map<String, Long> sensitiveWordBySeverity;

    /**
     * 检测到的敏感词次数
     */
    private Long detectedSensitiveWordCount;

    // ==================== 建议相关统计 ====================

    /**
     * 待处理建议数量
     */
    private Long pendingSuggestionCount;

    /**
     * 处理中建议数量
     */
    private Long processingSuggestionCount;

    /**
     * 已解决建议数量
     */
    private Long resolvedSuggestionCount;

    /**
     * 已拒绝建议数量
     */
    private Long rejectedSuggestionCount;

    /**
     * 按类型分组的建议统计
     */
    private Map<String, Long> suggestionByType;

    /**
     * 按优先级分组的建议统计
     */
    private Map<String, Long> suggestionByPriority;

    /**
     * 平均处理时间（小时）
     */
    private BigDecimal averageProcessTime;

    /**
     * 解决率
     */
    private BigDecimal resolutionRate;

    // ==================== 趋势数据 ====================

    /**
     * 时间序列数据
     */
    private List<TimeSeriesData> timeSeriesData;

    /**
     * 排行榜数据
     */
    private List<RankingData> rankingData;

    // ==================== 内部类定义 ====================

    /**
     * 标签统计
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class TagStatistic {
        private String tag;
        private Long count;
        private BigDecimal percentage;
    }

    /**
     * 时间序列数据点
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class TimeSeriesData {
        private String date;
        private String label;
        private Long value;
        private BigDecimal percentage;
        private Map<String, Object> extra;
    }

    /**
     * 排行榜数据
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class RankingData {
        private Integer rank;
        private String name;
        private Long value;
        private BigDecimal score;
        private String category;
        private Map<String, Object> details;
    }

    // ==================== 工具方法 ====================

    /**
     * 计算增长率
     */
    public BigDecimal calculateGrowthRate(Long currentValue, Long previousValue) {
        if (previousValue == null || previousValue == 0) {
            return currentValue != null && currentValue > 0 ? new BigDecimal("100") : BigDecimal.ZERO;
        }
        if (currentValue == null) {
            return new BigDecimal("-100");
        }
        
        BigDecimal current = new BigDecimal(currentValue);
        BigDecimal previous = new BigDecimal(previousValue);
        
        return current.subtract(previous)
                     .divide(previous, 4, java.math.RoundingMode.HALF_UP)
                     .multiply(new BigDecimal("100"));
    }

    /**
     * 计算好评率
     */
    public BigDecimal calculatePositiveRate(Long positiveCount, Long totalCount) {
        if (totalCount == null || totalCount == 0) {
            return BigDecimal.ZERO;
        }
        if (positiveCount == null) {
            return BigDecimal.ZERO;
        }
        
        BigDecimal positive = new BigDecimal(positiveCount);
        BigDecimal total = new BigDecimal(totalCount);
        
        return positive.divide(total, 4, java.math.RoundingMode.HALF_UP)
                      .multiply(new BigDecimal("100"));
    }

    /**
     * 计算解决率
     */
    public BigDecimal calculateResolutionRate(Long resolvedCount, Long totalCount) {
        if (totalCount == null || totalCount == 0) {
            return BigDecimal.ZERO;
        }
        if (resolvedCount == null) {
            return BigDecimal.ZERO;
        }
        
        BigDecimal resolved = new BigDecimal(resolvedCount);
        BigDecimal total = new BigDecimal(totalCount);
        
        return resolved.divide(total, 4, java.math.RoundingMode.HALF_UP)
                      .multiply(new BigDecimal("100"));
    }

    /**
     * 获取状态分布
     */
    public Map<String, Long> getStatusDistribution() {
        Map<String, Long> distribution = new java.util.HashMap<>();
        
        if (pendingReviewCount != null) {
            distribution.put("pending", pendingReviewCount);
        }
        if (approvedReviewCount != null) {
            distribution.put("approved", approvedReviewCount);
        }
        if (rejectedReviewCount != null) {
            distribution.put("rejected", rejectedReviewCount);
        }
        if (hiddenReviewCount != null) {
            distribution.put("hidden", hiddenReviewCount);
        }
        
        return distribution;
    }

    /**
     * 获取情感分布
     */
    public Map<String, Long> getSentimentDistribution() {
        Map<String, Long> distribution = new java.util.HashMap<>();
        
        if (positiveCount != null) {
            distribution.put("positive", positiveCount);
        }
        if (neutralCount != null) {
            distribution.put("neutral", neutralCount);
        }
        if (negativeCount != null) {
            distribution.put("negative", negativeCount);
        }
        
        return distribution;
    }

    /**
     * 检查是否有数据
     */
    public boolean hasData() {
        return totalCount != null && totalCount > 0;
    }

    /**
     * 检查是否为增长趋势
     */
    public boolean isGrowthTrend() {
        return growthRate != null && growthRate.compareTo(BigDecimal.ZERO) > 0;
    }

    /**
     * 获取增长趋势描述
     */
    public String getGrowthTrendDescription() {
        if (growthRate == null) {
            return "无数据";
        }
        
        if (growthRate.compareTo(BigDecimal.ZERO) > 0) {
            return "增长 " + growthRate + "%";
        } else if (growthRate.compareTo(BigDecimal.ZERO) < 0) {
            return "下降 " + growthRate.abs() + "%";
        } else {
            return "无变化";
        }
    }

    @Override
    public String toString() {
        return "StatisticsDTO{" +
                "timeRange='" + timeRange + '\'' +
                ", totalCount=" + totalCount +
                ", todayAddedCount=" + todayAddedCount +
                ", growthRate=" + growthRate +
                ", averageRating=" + averageRating +
                ", positiveRate=" + positiveRate +
                '}';
    }
} 