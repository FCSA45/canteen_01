package com.example.demo03.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.demo03.entity.Review;
import com.example.demo03.entity.ReviewReply;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 评价业务服务接口
 * 专为Mobile端（窗口商家）提供评价管理功能
 * 
 * @author AI Assistant
 * @since 2024-12-19
 */
public interface ReviewService {

    // ==================== 核心查询功能 ====================

    /**
     * 分页查询窗口评价列表
     * @param page 分页参数
     * @param windowId 窗口ID
     * @param params 查询条件
     * @return 评价分页列表
     */
    IPage<Map<String, Object>> selectWindowReviewPage(Page<Map<String, Object>> page, Long windowId, Map<String, Object> params);

    /**
     * 获取评价详情
     * @param reviewId 评价ID
     * @return 评价详情
     */
    Map<String, Object> selectReviewDetailById(Long reviewId);

    // ==================== 统计功能 ====================

    /**
     * 获取窗口评价统计信息
     * @param windowId 窗口ID
     * @param dateStart 开始日期
     * @param dateEnd 结束日期
     * @return 统计信息
     */
    Map<String, Object> getWindowReviewStats(Long windowId, String dateStart, String dateEnd);

    /**
     * 获取窗口评分分布统计
     * @param windowId 窗口ID
     * @param dateStart 开始日期
     * @param dateEnd 结束日期
     * @return 评分分布
     */
    Map<String, Object> getWindowRatingDistribution(Long windowId, String dateStart, String dateEnd);

    /**
     * 获取餐厅评分分布统计
     * @param restaurantId 餐厅ID
     * @param dateStart 开始日期
     * @param dateEnd 结束日期
     * @return 评分分布
     */
    Map<String, Object> getRestaurantRatingDistribution(Long restaurantId, String dateStart, String dateEnd);

    /**
     * 获取热门评价标签
     * @param windowId 窗口ID（可选）
     * @param restaurantId 餐厅ID（可选）
     * @param limit 限制数量
     * @return 热门标签列表
     */
    List<Map<String, Object>> selectPopularTags(Long windowId, Long restaurantId, Integer limit);

    // ==================== 回复功能 ====================

    /**
     * 隐藏评价
     * @param reviewId 评价ID
     * @param userId 操作用户ID
     * @param userType 操作用户类型
     * @return 隐藏结果
     */
    boolean hideReview(Long reviewId, Long userId, String userType);

    /**
     * 增加回复数量
     * @param reviewId 评价ID
     * @return 是否成功
     */
    boolean incrementReplyCount(Long reviewId);

    // ==================== 兼容性方法 ====================

    /**
     * 获取评价趋势数据（为Controller兼容性保留）
     * @param windowId 窗口ID
     * @param restaurantId 餐厅ID（可选）
     * @param dateStart 开始日期
     * @param dateEnd 结束日期
     * @return 趋势数据
     */
    List<Map<String, Object>> getReviewTrends(Long windowId, Long restaurantId, String dateStart, String dateEnd);
} 