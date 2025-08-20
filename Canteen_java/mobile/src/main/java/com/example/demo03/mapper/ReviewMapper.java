package com.example.demo03.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.demo03.entity.Review;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 评价数据访问层接口
 * 专为Mobile端（窗口商家）提供评价管理功能
 * 
 * @author AI Assistant
 * @since 2024-12-19
 */
@Mapper
public interface ReviewMapper extends BaseMapper<Review> {

    /**
     * 分页查询窗口评价列表（窗口商家端）
     * @param page 分页参数
     * @param windowId 窗口ID
     * @param params 查询条件
     * @return 评价分页列表
     */
    IPage<Map<String, Object>> selectWindowReviewPage(Page<Map<String, Object>> page,
                                                       @Param("windowId") Long windowId,
                                                       @Param("params") Map<String, Object> params);

    /**
     * 根据餐厅ID分页查询评价（商家管理端）
     * @param page 分页参数
     * @param restaurantId 餐厅ID
     * @param params 查询条件
     * @return 评价分页列表
     */
    IPage<Map<String, Object>> selectRestaurantReviewPage(Page<Map<String, Object>> page,
                                                           @Param("restaurantId") Long restaurantId,
                                                           @Param("params") Map<String, Object> params);

    /**
     * 获取评价详情（包含用户信息和菜品信息）
     * @param reviewId 评价ID
     * @return 评价详情
     */
    Map<String, Object> selectReviewDetailById(@Param("reviewId") Long reviewId);

    /**
     * 获取窗口评价统计信息
     * @param windowId 窗口ID
     * @param dateStart 开始日期
     * @param dateEnd 结束日期
     * @return 统计信息
     */
    Map<String, Object> selectWindowReviewStats(@Param("windowId") Long windowId,
                                                 @Param("dateStart") String dateStart,
                                                 @Param("dateEnd") String dateEnd);

    /**
     * 获取餐厅评价统计信息
     * @param restaurantId 餐厅ID
     * @param dateStart 开始日期
     * @param dateEnd 结束日期
     * @return 统计信息
     */
    Map<String, Object> selectRestaurantReviewStats(@Param("restaurantId") Long restaurantId,
                                                     @Param("dateStart") String dateStart,
                                                     @Param("dateEnd") String dateEnd);

    /**
     * 获取评分分布统计
     * @param windowId 窗口ID（可选）
     * @param restaurantId 餐厅ID（可选）
     * @param dateStart 开始日期
     * @param dateEnd 结束日期
     * @return 评分分布
     */
    List<Map<String, Object>> selectRatingDistribution(@Param("windowId") Long windowId,
                                                        @Param("restaurantId") Long restaurantId,
                                                        @Param("dateStart") String dateStart,
                                                        @Param("dateEnd") String dateEnd);

    /**
     * 获取窗口评分分布统计
     * @param windowId 窗口ID
     * @param dateStart 开始日期
     * @param dateEnd 结束日期
     * @return 评分分布
     */
    List<Map<String, Object>> selectWindowRatingDistribution(@Param("windowId") Long windowId,
                                                              @Param("dateStart") String dateStart,
                                                              @Param("dateEnd") String dateEnd);

    /**
     * 获取餐厅评分分布统计
     * @param restaurantId 餐厅ID
     * @param dateStart 开始日期
     * @param dateEnd 结束日期
     * @return 评分分布
     */
    List<Map<String, Object>> selectRestaurantRatingDistribution(@Param("restaurantId") Long restaurantId,
                                                                  @Param("dateStart") String dateStart,
                                                                  @Param("dateEnd") String dateEnd);

    /**
     * 获取热门评价标签
     * @param windowId 窗口ID（可选）
     * @param restaurantId 餐厅ID（可选）
     * @param limit 限制数量
     * @return 热门标签列表
     */
    List<Map<String, Object>> selectPopularTags(@Param("windowId") Long windowId,
                                                 @Param("restaurantId") Long restaurantId,
                                                 @Param("limit") Integer limit);

    /**
     * 搜索评价（支持关键词搜索）
     * @param page 分页参数
     * @param keyword 搜索关键词
     * @param windowId 窗口ID（可选）
     * @param restaurantId 餐厅ID（可选）
     * @param params 其他查询条件
     * @return 搜索结果
     */
    IPage<Map<String, Object>> searchWindowReviews(Page<Map<String, Object>> page,
                                                    @Param("keyword") String keyword,
                                                    @Param("windowId") Long windowId,
                                                    @Param("restaurantId") Long restaurantId,
                                                    @Param("params") Map<String, Object> params);

    /**
     * 获取未回复的评价列表
     * @param page 分页参数
     * @param windowId 窗口ID
     * @param restaurantId 餐厅ID（可选）
     * @return 未回复评价列表
     */
    IPage<Map<String, Object>> selectUnrepliedReviews(Page<Map<String, Object>> page,
                                                       @Param("windowId") Long windowId,
                                                       @Param("restaurantId") Long restaurantId);

    /**
     * 获取最新评价列表
     * @param windowId 窗口ID
     * @param restaurantId 餐厅ID（可选）
     * @param limit 限制数量
     * @return 最新评价
     */
    List<Map<String, Object>> selectLatestReviews(@Param("windowId") Long windowId,
                                                   @Param("restaurantId") Long restaurantId,
                                                   @Param("limit") Integer limit);

    /**
     * 获取差评列表（评分低于指定值）
     * @param page 分页参数
     * @param windowId 窗口ID
     * @param restaurantId 餐厅ID（可选）
     * @param ratingThreshold 评分阈值
     * @return 差评列表
     */
    IPage<Map<String, Object>> selectNegativeReviews(Page<Map<String, Object>> page,
                                                      @Param("windowId") Long windowId,
                                                      @Param("restaurantId") Long restaurantId,
                                                      @Param("ratingThreshold") BigDecimal ratingThreshold);

    /**
     * 计算平均评分
     * @param windowId 窗口ID（可选）
     * @param restaurantId 餐厅ID（可选）
     * @param dishId 菜品ID（可选）
     * @param dateStart 开始日期
     * @param dateEnd 结束日期
     * @return 平均评分
     */
    BigDecimal calculateAverageRating(@Param("windowId") Long windowId,
                                      @Param("restaurantId") Long restaurantId,
                                      @Param("dishId") Long dishId,
                                      @Param("dateStart") String dateStart,
                                      @Param("dateEnd") String dateEnd);

    /**
     * 获取评价趋势数据
     * @param windowId 窗口ID
     * @param restaurantId 餐厅ID（可选）
     * @param dateStart 开始日期
     * @param dateEnd 结束日期
     * @return 趋势数据
     */
    List<Map<String, Object>> selectReviewTrends(@Param("windowId") Long windowId,
                                                  @Param("restaurantId") Long restaurantId,
                                                  @Param("dateStart") String dateStart,
                                                  @Param("dateEnd") String dateEnd);

    /**
     * 批量更新评价状态
     * @param reviewIds 评价ID列表
     * @param status 新状态
     * @param updateTime 更新时间
     * @return 更新数量
     */
    Integer batchUpdateReviewStatus(@Param("reviewIds") List<Long> reviewIds,
                                    @Param("status") String status,
                                    @Param("updateTime") LocalDateTime updateTime);

    /**
     * 更新评价回复数
     * @param reviewId 评价ID
     * @param increment 增量（可为负数）
     * @return 更新结果
     */
    Integer updateReviewReplyCount(@Param("reviewId") Long reviewId, @Param("increment") Integer increment);

    /**
     * 获取菜品相关的评价
     * @param dishId 菜品ID
     * @param windowId 窗口ID（可选）
     * @param limit 限制数量
     * @return 菜品评价列表
     */
    List<Map<String, Object>> selectReviewsByDish(@Param("dishId") Long dishId,
                                                   @Param("windowId") Long windowId,
                                                   @Param("limit") Integer limit);

    /**
     * 获取订单相关的评价
     * @param orderId 订单ID
     * @return 订单评价列表
     */
    List<Map<String, Object>> selectReviewsByOrder(@Param("orderId") Long orderId);

    /**
     * 检查评价是否属于指定窗口
     * @param reviewId 评价ID
     * @param windowId 窗口ID
     * @return 是否属于该窗口
     */
    Boolean checkReviewBelongsToWindow(@Param("reviewId") Long reviewId, @Param("windowId") Long windowId);

    /**
     * 检查评价是否属于指定餐厅
     * @param reviewId 评价ID
     * @param restaurantId 餐厅ID
     * @return 是否属于该餐厅
     */
    Boolean checkReviewBelongsToRestaurant(@Param("reviewId") Long reviewId, @Param("restaurantId") Long restaurantId);

    /**
     * 隐藏评价
     * @param reviewId 评价ID
     * @return 影响行数
     */
    int hideReview(@Param("reviewId") Long reviewId);

    /**
     * 增加回复数量
     * @param reviewId 评价ID
     * @return 影响行数
     */
    int incrementReplyCount(@Param("reviewId") Long reviewId);

    /**
     * 减少回复数量
     * @param reviewId 评价ID
     * @return 影响行数
     */
    int decrementReplyCount(@Param("reviewId") Long reviewId);
} 