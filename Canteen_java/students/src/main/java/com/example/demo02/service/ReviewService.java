package com.example.demo02.service;

import com.example.demo02.dto.ReviewDTO;
import com.example.demo02.entity.Review;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 评价服务接口
 */
public interface ReviewService {

    /**
     * 提交评价
     * @param reviewDTO 评价数据
     * @return 评价ID
     */
    Long submitReview(ReviewDTO reviewDTO);

    /**
     * 获取用户评价列表
     * @param userId 用户ID
     * @param limit 限制条数
     * @return 评价列表
     */
    List<Review> getUserReviews(Long userId, Integer limit);

    /**
     * 分页获取用户评价列表
     * @param userId 用户ID
     * @param page 页码
     * @param size 每页大小
     * @param type 评价类型
     * @return 分页结果
     */
    Map<String, Object> getUserReviewsPage(Long userId, Integer page, Integer size, String type);

    /**
     * 获取用户评价列表（支持时间筛选）
     * @param userId 用户ID
     * @param page 页码
     * @param size 每页大小
     * @param type 评价类型
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 分页结果
     */
    Map<String, Object> getUserReviewsWithTimeFilter(Long userId, Integer page, Integer size, String type, String startDate, String endDate);

    /**
     * 获取餐厅评价列表
     * @param restaurantId 餐厅ID
     * @param limit 限制条数
     * @return 评价列表
     */
    List<Review> getRestaurantReviews(Long restaurantId, Integer limit);

    /**
     * 分页获取餐厅评价列表
     * @param restaurantId 餐厅ID
     * @param page 页码
     * @param size 每页大小
     * @param minRating 最低评分
     * @return 分页结果
     */
    Map<String, Object> getRestaurantReviewsPage(Long restaurantId, Integer page, Integer size, BigDecimal minRating);

    /**
     * 获取菜品评价列表
     * @param dishId 菜品ID
     * @param limit 限制条数
     * @return 评价列表
     */
    List<Review> getDishReviews(Long dishId, Integer limit);

    /**
     * 分页获取菜品评价列表
     * @param dishId 菜品ID
     * @param page 页码
     * @param size 每页大小
     * @param minRating 最低评分
     * @return 分页结果
     */
    Map<String, Object> getDishReviewsPage(Long dishId, Integer page, Integer size, BigDecimal minRating);

    /**
     * 获取窗口评价列表
     * @param windowId 窗口ID
     * @param limit 限制条数
     * @return 评价列表
     */
    List<Review> getWindowReviews(Long windowId, Integer limit);

    /**
     * 分页获取窗口评价列表
     * @param windowId 窗口ID
     * @param page 页码
     * @param size 每页大小
     * @param minRating 最低评分
     * @return 分页结果
     */
    Map<String, Object> getWindowReviewsPage(Long windowId, Integer page, Integer size, BigDecimal minRating);

    /**
     * 获取订单评价列表
     * @param orderId 订单ID
     * @return 评价列表
     */
    List<Review> getOrderReviews(Long orderId);

    /**
     * 计算餐厅平均评分
     * @param restaurantId 餐厅ID
     * @return 平均评分
     */
    BigDecimal getRestaurantAverageRating(Long restaurantId);

    /**
     * 计算菜品平均评分
     * @param dishId 菜品ID
     * @return 平均评分
     */
    BigDecimal getDishAverageRating(Long dishId);

    /**
     * 计算窗口平均评分
     * @param windowId 窗口ID
     * @return 平均评分
     */
    BigDecimal getWindowAverageRating(Long windowId);

    /**
     * 获取餐厅评价统计
     * @param restaurantId 餐厅ID
     * @return 评价统计
     */
    ReviewStatistics getRestaurantReviewStatistics(Long restaurantId);

    /**
     * 获取菜品评价统计
     * @param dishId 菜品ID
     * @return 评价统计
     */
    ReviewStatistics getDishReviewStatistics(Long dishId);

    /**
     * 获取窗口评价统计
     * @param windowId 窗口ID
     * @return 评价统计
     */
    ReviewStatistics getWindowReviewStatistics(Long windowId);

    /**
     * 点赞评价
     * @param reviewId 评价ID
     * @param userId 用户ID
     * @return 是否成功
     */
    boolean likeReview(Long reviewId, Long userId);

    /**
     * 取消点赞评价
     * @param reviewId 评价ID
     * @param userId 用户ID
     * @return 是否成功
     */
    boolean unlikeReview(Long reviewId, Long userId);

    /**
     * 检查用户是否可以评价订单
     * @param userId 用户ID
     * @param orderId 订单ID
     * @return 是否可以评价
     */
    boolean canReviewOrder(Long userId, Long orderId);

    /**
     * 获取推荐评价
     * @param restaurantId 餐厅ID
     * @param limit 限制条数
     * @return 评价列表
     */
    List<Review> getRecommendedReviews(Long restaurantId, Integer limit);

    /**
     * 搜索评价
     * @param keyword 关键词
     * @param windowId 窗口ID（可选）
     * @param restaurantId 餐厅ID（可选）
     * @param minRating 最低评分（可选）
     * @param page 页码
     * @param size 每页大小
     * @return 搜索结果
     */
    Map<String, Object> searchReviews(String keyword, Long windowId, Long restaurantId, BigDecimal minRating, Integer page, Integer size);

    /**
     * 获取最新评价
     * @param windowId 窗口ID（可选）
     * @param restaurantId 餐厅ID（可选）
     * @param limit 限制条数
     * @return 评价列表
     */
    List<Review> getLatestReviews(Long windowId, Long restaurantId, Integer limit);

    /**
     * 获取评分分布统计
     * @param windowId 窗口ID（可选）
     * @param restaurantId 餐厅ID（可选）
     * @param dishId 菜品ID（可选）
     * @return 评分分布
     */
    Map<String, Object> getRatingDistribution(Long windowId, Long restaurantId, Long dishId);

    /**
     * 获取热门评价标签
     * @param windowId 窗口ID（可选）
     * @param restaurantId 餐厅ID（可选）
     * @param limit 限制条数
     * @return 标签列表
     */
    List<Map<String, Object>> getPopularTags(Long windowId, Long restaurantId, Integer limit);

    /**
     * 修改评价
     * @param reviewId 评价ID
     * @param userId 用户ID
     * @param reviewDTO 评价数据
     * @return 是否成功
     */
    boolean updateReview(Long reviewId, Long userId, ReviewDTO reviewDTO);

    /**
     * 删除评价
     * @param reviewId 评价ID
     * @param userId 用户ID
     * @return 是否成功
     */
    boolean deleteReview(Long reviewId, Long userId);

    /**
     * 隐藏评价（管理员功能）
     * @param reviewId 评价ID
     * @param operatorId 操作员ID
     * @return 是否成功
     */
    boolean hideReview(Long reviewId, Long operatorId);

    /**
     * 根据ID获取评价
     * @param reviewId 评价ID
     * @return 评价详情
     */
    Review getReviewById(Long reviewId);

    /**
     * 评价统计信息
     */
    @Data
    class ReviewStatistics {
        /**
         * 总评价数
         */
        private Integer totalCount = 0;

        /**
         * 平均评分
         */
        private BigDecimal averageRating = BigDecimal.ZERO;

        /**
         * 五星评价数
         */
        private Integer fiveStarCount = 0;

        /**
         * 四星评价数
         */
        private Integer fourStarCount = 0;

        /**
         * 三星评价数
         */
        private Integer threeStarCount = 0;

        /**
         * 二星评价数
         */
        private Integer twoStarCount = 0;

        /**
         * 一星评价数
         */
        private Integer oneStarCount = 0;
    }
} 