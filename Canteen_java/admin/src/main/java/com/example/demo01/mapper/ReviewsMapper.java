package com.example.demo01.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.entity.system.Reviews;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
* @author 35112
* @description 针对表【reviews(评价表)】的数据库操作Mapper
* @createDate 2025-05-30 00:26:51
* @Entity mybatis.pojo.Reviews
*/
@Mapper
public interface ReviewsMapper extends BaseMapper<Reviews> {

    // ==================== 管理员评价查询功能 ====================

    /**
     * 分页查询所有评价（管理员视角）
     * @param page 分页参数
     * @param params 查询参数
     * @return 分页结果
     */
    IPage<Map<String, Object>> selectAllReviewsPage(Page<Map<String, Object>> page, @Param("params") Map<String, Object> params);

    /**
     * 计算符合条件的评价总数（用于修复分页问题）
     * @param params 查询参数
     * @return 总数
     */
    Long countAllReviews(@Param("params") Map<String, Object> params);

    /**
     * 根据ID查询评价详情（包含用户、餐厅、窗口等信息）
     * @param reviewId 评价ID
     * @return 评价详情
     */
    Map<String, Object> selectReviewDetailById(@Param("reviewId") Long reviewId);

    /**
     * 根据餐厅ID分页查询评价
     * @param page 分页参数
     * @param restaurantId 餐厅ID
     * @param params 查询参数
     * @return 分页结果
     */
    IPage<Map<String, Object>> selectRestaurantReviewsPage(Page<Map<String, Object>> page, 
                                                           @Param("restaurantId") Long restaurantId, 
                                                           @Param("params") Map<String, Object> params);

    /**
     * 根据窗口ID分页查询评价
     * @param page 分页参数
     * @param windowId 窗口ID
     * @param params 查询参数
     * @return 分页结果
     */
    IPage<Map<String, Object>> selectWindowReviewsPage(Page<Map<String, Object>> page, 
                                                       @Param("windowId") Long windowId, 
                                                       @Param("params") Map<String, Object> params);

    /**
     * 查询待审核评价列表
     * @param page 分页参数
     * @param params 查询参数
     * @return 分页结果
     */
    IPage<Map<String, Object>> selectPendingReviewsPage(Page<Map<String, Object>> page, @Param("params") Map<String, Object> params);

    /**
     * 查询举报评价列表
     * @param page 分页参数
     * @param params 查询参数
     * @return 分页结果
     */
    IPage<Map<String, Object>> selectReportedReviewsPage(Page<Map<String, Object>> page, @Param("params") Map<String, Object> params);

    // ==================== 评价状态管理 ====================

    /**
     * 更新评价状态
     * @param reviewId 评价ID
     * @param status 新状态
     * @param updateTime 更新时间
     * @return 影响行数
     */
    Integer updateReviewStatus(@Param("reviewId") Long reviewId, 
                              @Param("status") String status, 
                              @Param("updateTime") LocalDateTime updateTime);

    /**
     * 批量更新评价状态
     * @param reviewIds 评价ID列表
     * @param status 新状态
     * @param updateTime 更新时间
     * @return 影响行数
     */
    Integer batchUpdateReviewStatus(@Param("reviewIds") List<Long> reviewIds, 
                                   @Param("status") String status, 
                                   @Param("updateTime") LocalDateTime updateTime);

    /**
     * 隐藏评价
     * @param reviewId 评价ID
     * @param updateTime 更新时间
     * @return 影响行数
     */
    Integer hideReview(@Param("reviewId") Long reviewId, @Param("updateTime") LocalDateTime updateTime);

    /**
     * 恢复评价
     * @param reviewId 评价ID
     * @param updateTime 更新时间
     * @return 影响行数
     */
    Integer restoreReview(@Param("reviewId") Long reviewId, @Param("updateTime") LocalDateTime updateTime);

    /**
     * 删除评价
     * @param reviewId 评价ID
     * @param updateTime 更新时间
     * @return 影响行数
     */
    Integer deleteReview(@Param("reviewId") Long reviewId, @Param("updateTime") LocalDateTime updateTime);

    /**
     * 置顶评价
     * @param reviewId 评价ID
     * @param isPinned 是否置顶
     * @param updateTime 更新时间
     * @return 影响行数
     */
    Integer pinReview(@Param("reviewId") Long reviewId, 
                     @Param("isPinned") Boolean isPinned, 
                     @Param("updateTime") LocalDateTime updateTime);

    // ==================== 统计分析功能 ====================

    /**
     * 查询平台评价统计
     * @param params 查询参数
     * @return 统计数据
     */
    Map<String, Object> selectPlatformReviewStats(@Param("params") Map<String, Object> params);

    /**
     * 查询餐厅评价排名
     * @param params 查询参数
     * @return 排名数据
     */
    List<Map<String, Object>> selectRestaurantRanking(@Param("params") Map<String, Object> params);

    /**
     * 查询评价质量分析
     * @param params 查询参数
     * @return 质量分析数据
     */
    Map<String, Object> selectQualityAnalysis(@Param("params") Map<String, Object> params);

    /**
     * 查询评价趋势数据
     * @param params 查询参数
     * @return 趋势数据
     */
    List<Map<String, Object>> selectReviewTrends(@Param("params") Map<String, Object> params);

    /**
     * 查询评分分布统计
     * @param params 查询参数
     * @return 评分分布
     */
    List<Map<String, Object>> selectRatingDistribution(@Param("params") Map<String, Object> params);

    /**
     * 查询热门标签统计
     * @param params 查询参数
     * @return 热门标签
     */
    List<Map<String, Object>> selectPopularTags(@Param("params") Map<String, Object> params);

    // ==================== 评价回复管理 ====================

    /**
     * 查询评价的回复列表
     * @param reviewId 评价ID
     * @return 回复列表
     */
    List<Map<String, Object>> selectReviewReplies(@Param("reviewId") Long reviewId);

    /**
     * 添加评价回复
     * @param reviewId 评价ID
     * @param userId 回复用户ID
     * @param userType 用户类型
     * @param content 回复内容
     * @param parentId 父回复ID
     * @return 影响行数
     */
    Integer insertReviewReply(@Param("reviewId") Long reviewId,
                             @Param("userId") Long userId,
                             @Param("userType") String userType,
                             @Param("content") String content,
                             @Param("parentId") Long parentId);

    /**
     * 更新评价回复数
     * @param reviewId 评价ID
     * @param increment 增量
     * @return 影响行数
     */
    Integer updateReplyCount(@Param("reviewId") Long reviewId, @Param("increment") Integer increment);

    // ==================== 数据验证和检查 ====================

    /**
     * 检查评价是否存在
     * @param reviewId 评价ID
     * @return 是否存在
     */
    Boolean checkReviewExists(@Param("reviewId") Long reviewId);

    /**
     * 检查评价是否属于指定餐厅
     * @param reviewId 评价ID
     * @param restaurantId 餐厅ID
     * @return 是否属于该餐厅
     */
    Boolean checkReviewBelongsToRestaurant(@Param("reviewId") Long reviewId, @Param("restaurantId") Long restaurantId);

    /**
     * 检查评价是否属于指定窗口
     * @param reviewId 评价ID
     * @param windowId 窗口ID
     * @return 是否属于该窗口
     */
    Boolean checkReviewBelongsToWindow(@Param("reviewId") Long reviewId, @Param("windowId") Long windowId);

    // ==================== 搜索功能 ====================

    /**
     * 根据关键词搜索评价
     * @param keyword 关键词
     * @param limit 限制数量
     * @return 评价列表
     */
    List<Map<String, Object>> searchReviewsByKeyword(@Param("keyword") String keyword, @Param("limit") Integer limit);

    /**
     * 高级搜索评价
     * @param params 搜索参数
     * @param limit 限制数量
     * @return 评价列表
     */
    List<Map<String, Object>> advancedSearchReviews(@Param("params") Map<String, Object> params, @Param("limit") Integer limit);

    /**
     * 查询用于导出的评价数据
     * @param params 查询参数
     * @return 评价列表
     */
    List<Map<String, Object>> selectExportReviews(@Param("params") Map<String, Object> params);

    // ==================== 基础数据查询 ====================

    /**
     * 查询有评价的餐厅列表
     * @return 餐厅列表
     */
    List<Map<String, Object>> selectDistinctRestaurants();

    /**
     * 查询指定餐厅下有评价的窗口列表
     * @param restaurantId 餐厅ID
     * @return 窗口列表
     */
    List<Map<String, Object>> selectDistinctWindows(@Param("restaurantId") Long restaurantId);

    // ==================== 统计查询方法 ====================

    /**
     * 获取评价基础统计信息
     * @param params 查询参数
     * @return 基础统计数据
     */
    Map<String, Object> getBasicStatistics(@Param("restaurantId") Long restaurantId, 
                                          @Param("startDate") String startDate, 
                                          @Param("endDate") String endDate);

    /**
     * 获取评分分布统计
     * @param params 查询参数  
     * @return 评分分布数据
     */
    Map<String, Object> getRatingDistribution(@Param("restaurantId") Long restaurantId,
                                             @Param("startDate") String startDate,
                                             @Param("endDate") String endDate);

    /**
     * 按评价类型统计
     * @param params 查询参数
     * @return 类型统计数据
     */
    List<Map<String, Object>> getTypeStatistics(@Param("restaurantId") Long restaurantId,
                                               @Param("startDate") String startDate,
                                               @Param("endDate") String endDate);

    /**
     * 按餐厅统计评价
     * @param params 查询参数
     * @return 餐厅统计数据
     */
    List<Map<String, Object>> getRestaurantStatistics(@Param("startDate") String startDate,
                                                     @Param("endDate") String endDate);

    /**
     * 获取每日评价趋势（最近7天）
     * @param restaurantId 餐厅ID
     * @return 趋势数据
     */
    List<Map<String, Object>> getDailyTrends(@Param("restaurantId") Long restaurantId);

    /**
     * 获取分项评分统计
     * @param params 查询参数
     * @return 分项评分统计
     */
    Map<String, Object> getDetailedRatingStats(@Param("restaurantId") Long restaurantId,
                                              @Param("startDate") String startDate,
                                              @Param("endDate") String endDate);

    /**
     * 获取热门评价列表
     * @param restaurantId 餐厅ID
     * @return 热门评价列表
     */
    List<Map<String, Object>> getPopularReviews(@Param("restaurantId") Long restaurantId);

    /**
     * 获取等待处理的评价数量
     * @param restaurantId 餐厅ID
     * @return 待处理数量
     */
    Integer getPendingReviewsCount(@Param("restaurantId") Long restaurantId);

}




