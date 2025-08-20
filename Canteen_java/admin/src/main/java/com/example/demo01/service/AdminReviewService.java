package com.example.demo01.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.entity.system.Reviews;

import java.util.List;
import java.util.Map;

/**
 * 管理员评价业务服务接口
 * 
 * @author AI Assistant
 * @since 2024-12-19
 */
public interface AdminReviewService extends IService<Reviews> {

    // ==================== 评价查询功能 ====================

    /**
     * 分页查询所有评价（管理员视角）
     * @param current 当前页
     * @param size 每页大小
     * @param params 查询参数
     * @return 分页结果
     */
    IPage<Map<String, Object>> getAllReviewsPage(Integer current, Integer size, Map<String, Object> params);

    /**
     * 根据ID查询评价详情
     * @param reviewId 评价ID
     * @return 评价详情
     */
    Map<String, Object> getReviewDetail(Long reviewId);

    /**
     * 根据餐厅ID分页查询评价
     * @param current 当前页
     * @param size 每页大小
     * @param restaurantId 餐厅ID
     * @param params 查询参数
     * @return 分页结果
     */
    IPage<Map<String, Object>> getRestaurantReviewsPage(Integer current, Integer size, Long restaurantId, Map<String, Object> params);

    /**
     * 根据窗口ID分页查询评价
     * @param current 当前页
     * @param size 每页大小
     * @param windowId 窗口ID
     * @param params 查询参数
     * @return 分页结果
     */
    IPage<Map<String, Object>> getWindowReviewsPage(Integer current, Integer size, Long windowId, Map<String, Object> params);

    /**
     * 查询待审核评价列表
     * @param current 当前页
     * @param size 每页大小
     * @param params 查询参数
     * @return 分页结果
     */
    IPage<Map<String, Object>> getPendingReviewsPage(Integer current, Integer size, Map<String, Object> params);

    /**
     * 查询举报评价列表
     * @param current 当前页
     * @param size 每页大小
     * @param params 查询参数
     * @return 分页结果
     */
    IPage<Map<String, Object>> getReportedReviewsPage(Integer current, Integer size, Map<String, Object> params);

    // ==================== 评价审核功能 ====================

    /**
     * 审核通过评价
     * @param reviewId 评价ID
     * @param adminId 管理员ID
     * @param comment 审核备注
     * @return 是否成功
     */
    Boolean approveReview(Long reviewId, Long adminId, String comment);

    /**
     * 审核拒绝评价
     * @param reviewId 评价ID
     * @param adminId 管理员ID
     * @param reason 拒绝原因
     * @return 是否成功
     */
    Boolean rejectReview(Long reviewId, Long adminId, String reason);

    /**
     * 批量审核评价
     * @param reviewIds 评价ID列表
     * @param action 操作类型（approve, reject）
     * @param adminId 管理员ID
     * @param reason 原因
     * @return 是否成功
     */
    Boolean batchApproveReviews(List<Long> reviewIds, String action, Long adminId, String reason);

    // ==================== 评价状态管理 ====================

    /**
     * 更新评价状态
     * @param reviewId 评价ID
     * @param status 新状态
     * @return 是否成功
     */
    Boolean updateReviewStatus(Long reviewId, String status);

    /**
     * 批量更新评价状态
     * @param reviewIds 评价ID列表
     * @param status 新状态
     * @return 是否成功
     */
    Boolean batchUpdateReviewStatus(List<Long> reviewIds, String status);

    /**
     * 隐藏评价
     * @param reviewId 评价ID
     * @param adminId 管理员ID
     * @param reason 隐藏原因
     * @return 是否成功
     */
    Boolean hideReview(Long reviewId, Long adminId, String reason);

    /**
     * 恢复评价
     * @param reviewId 评价ID
     * @param adminId 管理员ID
     * @return 是否成功
     */
    Boolean restoreReview(Long reviewId, Long adminId);

    /**
     * 删除评价
     * @param reviewId 评价ID
     * @param adminId 管理员ID
     * @param reason 删除原因
     * @return 是否成功
     */
    Boolean deleteReview(Long reviewId, Long adminId, String reason);

    /**
     * 置顶评价
     * @param reviewId 评价ID
     * @param adminId 管理员ID
     * @return 是否成功
     */
    Boolean pinReview(Long reviewId, Long adminId);

    /**
     * 取消置顶评价
     * @param reviewId 评价ID
     * @param adminId 管理员ID
     * @return 是否成功
     */
    Boolean unpinReview(Long reviewId, Long adminId);

    // ==================== 评价回复功能 ====================

    /**
     * 管理员回复评价
     * @param reviewId 评价ID
     * @param adminId 管理员ID
     * @param content 回复内容
     * @return 是否成功
     */
    Boolean replyToReview(Long reviewId, Long adminId, String content);

    /**
     * 获取评价回复列表
     * @param reviewId 评价ID
     * @return 回复列表
     */
    List<Map<String, Object>> getReviewReplies(Long reviewId);

    /**
     * 删除评价回复
     * @param replyId 回复ID
     * @param adminId 管理员ID
     * @return 是否成功
     */
    Boolean deleteReviewReply(Long replyId, Long adminId);

    // ==================== 搜索功能 ====================

    /**
     * 根据关键词搜索评价
     * @param keyword 关键词
     * @param limit 限制数量
     * @return 评价列表
     */
    List<Map<String, Object>> searchReviewsByKeyword(String keyword, Integer limit);

    // ==================== 数据验证 ====================

    /**
     * 检查评价是否存在
     * @param reviewId 评价ID
     * @return 是否存在
     */
    Boolean checkReviewExists(Long reviewId);

    /**
     * 检查评价是否属于指定餐厅
     * @param reviewId 评价ID
     * @param restaurantId 餐厅ID
     * @return 是否属于该餐厅
     */
    Boolean checkReviewBelongsToRestaurant(Long reviewId, Long restaurantId);

    /**
     * 检查评价是否属于指定窗口
     * @param reviewId 评价ID
     * @param windowId 窗口ID
     * @return 是否属于该窗口
     */
    Boolean checkReviewBelongsToWindow(Long reviewId, Long windowId);

    // ==================== 数据导出功能 ====================

    /**
     * 导出评价数据
     * @param params 查询参数
     * @param format 导出格式（excel, csv）
     * @return 导出结果
     */
    Map<String, Object> exportReviews(Map<String, Object> params, String format);

    /**
     * 生成评价报告
     * @param params 查询参数
     * @return 报告数据
     */
    Map<String, Object> generateReviewReport(Map<String, Object> params);

    // ==================== 基础数据获取 ====================

    /**
     * 获取餐厅列表（用于筛选）
     * @return 餐厅列表
     */
    List<Map<String, Object>> getRestaurantList();

    /**
     * 获取窗口列表（用于筛选）
     * @param restaurantId 餐厅ID
     * @return 窗口列表
     */
    List<Map<String, Object>> getWindowList(Long restaurantId);

    /**
     * 获取回复历史
     * @param reviewId 评价ID
     * @return 回复历史
     */
    List<Map<String, Object>> getReplyHistory(Long reviewId);
} 