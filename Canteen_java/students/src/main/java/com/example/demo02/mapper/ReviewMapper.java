package com.example.demo02.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.demo02.entity.Review;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 评价数据访问层
 */
@Mapper
public interface ReviewMapper extends BaseMapper<Review> {

    /**
     * 查询用户评价列表
     * @param userId 用户ID
     * @param limit 限制条数
     * @return 评价列表
     */
    List<Review> selectUserReviews(@Param("userId") Long userId, @Param("limit") Integer limit);

    /**
     * 分页查询用户评价列表
     * @param userId 用户ID
     * @param offset 偏移量
     * @param limit 限制条数
     * @param type 评价类型
     * @return 评价列表
     */
    List<Review> selectUserReviewsPage(@Param("userId") Long userId, @Param("offset") Integer offset, 
                                       @Param("limit") Integer limit, @Param("type") String type);

    /**
     * 统计用户评价数量
     * @param userId 用户ID
     * @param type 评价类型
     * @return 评价数量
     */
    Integer countUserReviews(@Param("userId") Long userId, @Param("type") String type);

    /**
     * 查询餐厅评价列表
     * @param restaurantId 餐厅ID
     * @param limit 限制条数
     * @return 评价列表
     */
    List<Review> selectRestaurantReviews(@Param("restaurantId") Long restaurantId, @Param("limit") Integer limit);

    /**
     * 分页查询餐厅评价列表
     * @param restaurantId 餐厅ID
     * @param offset 偏移量
     * @param limit 限制条数
     * @param minRating 最低评分
     * @return 评价列表
     */
    List<Review> selectRestaurantReviewsPage(@Param("restaurantId") Long restaurantId, @Param("offset") Integer offset, 
                                            @Param("limit") Integer limit, @Param("minRating") BigDecimal minRating);

    /**
     * 计算餐厅平均评分
     * @param restaurantId 餐厅ID
     * @return 平均评分
     */
    BigDecimal calculateRestaurantAverageRating(@Param("restaurantId") Long restaurantId);

    /**
     * 统计餐厅评价数量
     * @param restaurantId 餐厅ID
     * @return 评价数量
     */
    Integer countRestaurantReviews(@Param("restaurantId") Long restaurantId);

    /**
     * 查询菜品评价列表
     * @param dishId 菜品ID
     * @param limit 限制条数
     * @return 评价列表
     */
    List<Review> selectDishReviews(@Param("dishId") Long dishId, @Param("limit") Integer limit);

    /**
     * 分页查询菜品评价列表
     * @param dishId 菜品ID
     * @param offset 偏移量
     * @param limit 限制条数
     * @param minRating 最低评分
     * @return 评价列表
     */
    List<Review> selectDishReviewsPage(@Param("dishId") Long dishId, @Param("offset") Integer offset, 
                                       @Param("limit") Integer limit, @Param("minRating") BigDecimal minRating);

    /**
     * 计算菜品平均评分
     * @param dishId 菜品ID
     * @return 平均评分
     */
    BigDecimal calculateDishAverageRating(@Param("dishId") Long dishId);

    /**
     * 统计菜品评价数量
     * @param dishId 菜品ID
     * @return 评价数量
     */
    Integer countDishReviews(@Param("dishId") Long dishId);

    /**
     * 查询窗口评价列表
     * @param windowId 窗口ID
     * @param limit 限制条数
     * @return 评价列表
     */
    List<Review> selectWindowReviews(@Param("windowId") Long windowId, @Param("limit") Integer limit);

    /**
     * 分页查询窗口评价列表
     * @param windowId 窗口ID
     * @param offset 偏移量
     * @param limit 限制条数
     * @param minRating 最低评分
     * @return 评价列表
     */
    List<Review> selectWindowReviewsPage(@Param("windowId") Long windowId, @Param("offset") Integer offset, 
                                        @Param("limit") Integer limit, @Param("minRating") BigDecimal minRating);

    /**
     * 计算窗口平均评分
     * @param windowId 窗口ID
     * @return 平均评分
     */
    BigDecimal calculateWindowAverageRating(@Param("windowId") Long windowId);

    /**
     * 统计窗口评价数量
     * @param windowId 窗口ID
     * @return 评价数量
     */
    Integer countWindowReviews(@Param("windowId") Long windowId);

    /**
     * 统计窗口评价数量（支持最低评分筛选）
     * @param windowId 窗口ID
     * @param minRating 最低评分
     * @return 评价数量
     */
    Integer countWindowReviews(@Param("windowId") Long windowId, @Param("minRating") BigDecimal minRating);

    /**
     * 查询订单评价列表
     * @param orderId 订单ID
     * @return 评价列表
     */
    List<Review> selectOrderReviews(@Param("orderId") Long orderId);

    /**
     * 检查用户是否可以评价订单
     * @param userId 用户ID
     * @param orderId 订单ID
     * @return 是否可以评价
     */
    Integer checkCanReviewOrder(@Param("userId") Long userId, @Param("orderId") Long orderId);

    /**
     * 增加评价点赞数
     * @param reviewId 评价ID
     * @return 更新行数
     */
    Integer incrementLikeCount(@Param("reviewId") Long reviewId);

    /**
     * 减少评价点赞数
     * @param reviewId 评价ID
     * @return 更新行数
     */
    Integer decrementLikeCount(@Param("reviewId") Long reviewId);

    /**
     * 增加评价回复数
     * @param reviewId 评价ID
     * @return 更新行数
     */
    Integer incrementReplyCount(@Param("reviewId") Long reviewId);

    /**
     * 减少评价回复数
     * @param reviewId 评价ID
     * @return 更新行数
     */
    Integer decrementReplyCount(@Param("reviewId") Long reviewId);

    /**
     * 搜索评价
     * @param keyword 关键词
     * @param windowId 窗口ID（可选）
     * @param restaurantId 餐厅ID（可选）
     * @param minRating 最低评分（可选）
     * @param offset 偏移量
     * @param limit 限制条数
     * @return 评价列表
     */
    List<Review> searchReviews(@Param("keyword") String keyword, @Param("windowId") Long windowId, 
                              @Param("restaurantId") Long restaurantId, @Param("minRating") BigDecimal minRating,
                              @Param("offset") Integer offset, @Param("limit") Integer limit);

    /**
     * 统计搜索评价数量
     * @param keyword 关键词
     * @param windowId 窗口ID（可选）
     * @param restaurantId 餐厅ID（可选）
     * @param minRating 最低评分（可选）
     * @return 评价数量
     */
    Integer countSearchReviews(@Param("keyword") String keyword, @Param("windowId") Long windowId, 
                              @Param("restaurantId") Long restaurantId, @Param("minRating") BigDecimal minRating);

    /**
     * 获取最新评价
     * @param windowId 窗口ID（可选）
     * @param restaurantId 餐厅ID（可选）
     * @param limit 限制条数
     * @return 评价列表
     */
    List<Review> selectLatestReviews(@Param("windowId") Long windowId, @Param("restaurantId") Long restaurantId, 
                                    @Param("limit") Integer limit);

    /**
     * 获取评分分布统计
     * @param windowId 窗口ID（可选）
     * @param restaurantId 餐厅ID（可选）
     * @param dishId 菜品ID（可选）
     * @return 评分分布
     */
    Map<String, Object> getRatingDistribution(@Param("windowId") Long windowId, @Param("restaurantId") Long restaurantId, 
                                             @Param("dishId") Long dishId);

    /**
     * 获取热门评价标签
     * @param windowId 窗口ID（可选）
     * @param restaurantId 餐厅ID（可选）
     * @param limit 限制条数
     * @return 标签列表
     */
    List<Map<String, Object>> getPopularTags(@Param("windowId") Long windowId, @Param("restaurantId") Long restaurantId, 
                                            @Param("limit") Integer limit);

    /**
     * 软删除评价
     * @param reviewId 评价ID
     * @param userId 用户ID
     * @return 更新行数
     */
    Integer softDeleteReview(@Param("reviewId") Long reviewId, @Param("userId") Long userId);

    /**
     * 隐藏评价
     * @param reviewId 评价ID
     * @param operatorId 操作员ID
     * @return 更新行数
     */
    Integer hideReview(@Param("reviewId") Long reviewId, @Param("operatorId") Long operatorId);

    /**
     * 更新评价状态
     * @param reviewId 评价ID
     * @param status 新状态
     * @return 更新行数
     */
    Integer updateReviewStatus(@Param("reviewId") Long reviewId, @Param("status") String status);

    /**
     * 分页查询用户评价列表（支持时间筛选）
     * @param userId 用户ID
     * @param offset 偏移量
     * @param limit 限制条数
     * @param type 评价类型
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 评价列表
     */
    List<Review> selectUserReviewsWithTimeFilter(@Param("userId") Long userId, @Param("offset") Integer offset, 
                                                 @Param("limit") Integer limit, @Param("type") String type,
                                                 @Param("startDate") String startDate, @Param("endDate") String endDate);

    /**
     * 统计用户评价数量（支持时间筛选）
     * @param userId 用户ID
     * @param type 评价类型
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 评价数量
     */
    Integer countUserReviewsWithTimeFilter(@Param("userId") Long userId, @Param("type") String type,
                                          @Param("startDate") String startDate, @Param("endDate") String endDate);
} 