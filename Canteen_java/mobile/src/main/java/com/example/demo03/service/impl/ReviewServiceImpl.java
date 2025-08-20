package com.example.demo03.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.demo03.entity.Review;
import com.example.demo03.entity.ReviewReply;
import com.example.demo03.mapper.ReviewMapper;
import com.example.demo03.service.ReviewService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.regex.Pattern;

/**
 * 评价业务服务实现类
 * 专为Mobile端（窗口商家）提供评价管理功能
 * 
 * @author AI Assistant
 * @since 2024-12-19
 */
@Slf4j
@Service
public class ReviewServiceImpl implements ReviewService {

    @Autowired
    private ReviewMapper reviewMapper;

    @Autowired
    private ObjectMapper objectMapper;

    // 敏感词列表（简化版本，实际应该从数据库或配置文件加载）
    private static final List<String> SENSITIVE_WORDS = Arrays.asList(
        "垃圾", "恶心", "难吃", "黑心", "无良", "骗人", "黑店", "坑人"
    );

    // ==================== 核心查询功能 ====================

    @Override
    public IPage<Map<String, Object>> selectWindowReviewPage(Page<Map<String, Object>> page, Long windowId, Map<String, Object> params) {
        log.info("分页查询窗口评价，windowId: {}, params: {}", windowId, params);
        try {
            return reviewMapper.selectWindowReviewPage(page, windowId, params);
        } catch (Exception e) {
            log.error("分页查询窗口评价失败", e);
            throw new RuntimeException("查询窗口评价失败");
        }
    }

    @Override
    public Map<String, Object> selectReviewDetailById(Long reviewId) {
        log.info("获取评价详情，reviewId: {}", reviewId);
        try {
            Map<String, Object> reviewDetail = reviewMapper.selectReviewDetailById(reviewId);
            if (reviewDetail != null) {
                processReviewData(reviewDetail);
            }
            return reviewDetail;
        } catch (Exception e) {
            log.error("获取评价详情失败", e);
            throw new RuntimeException("获取评价详情失败");
        }
    }

    // ==================== 统计功能 ====================

    @Override
    public Map<String, Object> getWindowReviewStats(Long windowId, String dateStart, String dateEnd) {
        log.info("获取窗口评价统计，windowId: {}, dateStart: {}, dateEnd: {}", windowId, dateStart, dateEnd);
        try {
            return reviewMapper.selectWindowReviewStats(windowId, dateStart, dateEnd);
        } catch (Exception e) {
            log.error("获取窗口评价统计失败", e);
            throw new RuntimeException("获取窗口评价统计失败");
        }
    }

    @Override
    public Map<String, Object> getWindowRatingDistribution(Long windowId, String dateStart, String dateEnd) {
        log.info("获取窗口评分分布，windowId: {}, dateStart: {}, dateEnd: {}", windowId, dateStart, dateEnd);
        try {
            List<Map<String, Object>> distributionList = reviewMapper.selectWindowRatingDistribution(windowId, dateStart, dateEnd);
            
            // 初始化结果
            Map<String, Object> result = new HashMap<>();
            int[] counts = new int[6]; // 索引0不用，1-5对应1-5星
            int total = 0;
            
            // 统计各星级数量
            for (Map<String, Object> item : distributionList) {
                Object ratingObj = item.get("rating");
                Object countObj = item.get("count");
                
                if (ratingObj != null && countObj != null) {
                    int rating = ((Number) ratingObj).intValue();
                    int count = ((Number) countObj).intValue();
                    
                    if (rating >= 1 && rating <= 5) {
                        counts[rating] = count;
                        total += count;
                    }
                }
            }
            
            // 计算百分比并构建结果
            for (int i = 1; i <= 5; i++) {
                result.put("rating" + i, counts[i]);
                if (total > 0) {
                    result.put("rating" + i + "Percent", Math.round((counts[i] * 100.0 / total) * 10) / 10.0);
                } else {
                    result.put("rating" + i + "Percent", 0.0);
                }
            }
            
            result.put("totalCount", total);
            result.put("windowId", windowId);
            result.put("dateStart", dateStart);
            result.put("dateEnd", dateEnd);
            
            return result;
        } catch (Exception e) {
            log.error("获取窗口评分分布失败", e);
            throw new RuntimeException("获取窗口评分分布失败");
        }
    }

    @Override
    public Map<String, Object> getRestaurantRatingDistribution(Long restaurantId, String dateStart, String dateEnd) {
        log.info("获取餐厅评分分布，restaurantId: {}, dateStart: {}, dateEnd: {}", restaurantId, dateStart, dateEnd);
        try {
            List<Map<String, Object>> distributionList = reviewMapper.selectRestaurantRatingDistribution(restaurantId, dateStart, dateEnd);
            // 将List转换为汇总的Map结构
            Map<String, Object> result = new HashMap<>();
            result.put("distributions", distributionList);
            result.put("restaurantId", restaurantId);
            result.put("dateStart", dateStart);
            result.put("dateEnd", dateEnd);
            return result;
        } catch (Exception e) {
            log.error("获取餐厅评分分布失败", e);
            throw new RuntimeException("获取餐厅评分分布失败");
        }
    }

    @Override
    public List<Map<String, Object>> selectPopularTags(Long windowId, Long restaurantId, Integer limit) {
        log.info("获取热门标签，windowId: {}, restaurantId: {}, limit: {}", windowId, restaurantId, limit);
        try {
            return reviewMapper.selectPopularTags(windowId, restaurantId, limit);
        } catch (Exception e) {
            log.error("获取热门标签失败", e);
            throw new RuntimeException("获取热门标签失败");
        }
    }

    // ==================== 回复功能 ====================

    @Override
    @Transactional
    public boolean hideReview(Long reviewId, Long userId, String userType) {
        log.info("隐藏评价，reviewId: {}, userId: {}, userType: {}", reviewId, userId, userType);
        try {
            return reviewMapper.hideReview(reviewId) > 0;
        } catch (Exception e) {
            log.error("隐藏评价失败", e);
            throw new RuntimeException("隐藏评价失败");
        }
    }

    @Override
    @Transactional
    public boolean incrementReplyCount(Long reviewId) {
        log.info("增加回复数量，reviewId: {}", reviewId);
        try {
            return reviewMapper.incrementReplyCount(reviewId) > 0;
        } catch (Exception e) {
            log.error("增加回复数量失败", e);
            return false;
        }
    }

    // ==================== 兼容性方法 ====================

    @Override
    public List<Map<String, Object>> getReviewTrends(Long windowId, Long restaurantId, String dateStart, String dateEnd) {
        log.info("获取评价趋势，windowId: {}, restaurantId: {}, dateStart: {}, dateEnd: {}", windowId, restaurantId, dateStart, dateEnd);
        try {
            return reviewMapper.selectReviewTrends(windowId, restaurantId, dateStart, dateEnd);
        } catch (Exception e) {
            log.error("获取评价趋势失败", e);
            // 返回空列表而不是抛异常，保证兼容性
            return new ArrayList<>();
        }
    }

    // ==================== 工具方法 ====================

    /**
     * 处理评价数据，转换JSON字段等
     */
    private void processReviewData(Map<String, Object> reviewData) {
        if (reviewData == null) {
            return;
        }
        
        try {
            // 处理图片列表
            Object images = reviewData.get("images");
            if (images instanceof String && StringUtils.hasText(images.toString())) {
                // 简单的JSON数组解析，如果解析失败就保持原样
                String imageStr = images.toString();
                if (imageStr.startsWith("[") && imageStr.endsWith("]")) {
                    reviewData.put("imageList", imageStr);
                }
            }
            
            // 处理标签列表
            Object tags = reviewData.get("tags");
            if (tags instanceof String && StringUtils.hasText(tags.toString())) {
                String tagStr = tags.toString();
                if (tagStr.startsWith("[") && tagStr.endsWith("]")) {
                    reviewData.put("tagList", tagStr);
                }
            }
            
            // 处理回复状态
            Object replyCount = reviewData.get("reply_count");
            if (replyCount != null) {
                int count = Integer.parseInt(replyCount.toString());
                reviewData.put("hasReply", count > 0);
            }
            
        } catch (Exception e) {
            log.warn("处理评价数据时出错，reviewId: {}", reviewData.get("id"), e);
        }
    }
} 