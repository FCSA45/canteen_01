package com.example.demo03.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.demo03.entity.ReviewReply;

import java.util.List;
import java.util.Map;

/**
 * 评价回复服务接口
 * 
 * @author AI Assistant
 * @since 2024-12-19
 */
public interface ReviewReplyService extends IService<ReviewReply> {

    /**
     * 获取评价的回复列表
     * @param reviewId 评价ID
     * @return 回复列表
     */
    List<ReviewReply> getReviewReplies(Long reviewId);

    /**
     * 获取评价的回复列表（带用户信息）
     * @param reviewId 评价ID
     * @return 回复列表（包含用户信息）
     */
    List<Map<String, Object>> getReviewRepliesWithUserInfo(Long reviewId);

    /**
     * 商家回复评价
     * @param reviewId 评价ID
     * @param userId 用户ID
     * @param userType 用户类型
     * @param content 回复内容
     * @return 是否成功
     */
    boolean merchantReplyToReview(Long reviewId, Long userId, String userType, String content);

    /**
     * 用户回复商家
     * @param reviewId 评价ID
     * @param parentId 父回复ID
     * @param userId 用户ID
     * @param userType 用户类型
     * @param content 回复内容
     * @return 是否成功
     */
    boolean userReplyToMerchant(Long reviewId, Long parentId, Long userId, String userType, String content);

    /**
     * 获取窗口的回复统计
     * @param windowId 窗口ID
     * @param dateStart 开始日期
     * @param dateEnd 结束日期
     * @return 回复统计数据
     */
    Map<String, Object> getWindowReplyStats(Long windowId, String dateStart, String dateEnd);

    /**
     * 获取餐厅的回复统计
     * @param restaurantId 餐厅ID
     * @param dateStart 开始日期
     * @param dateEnd 结束日期
     * @return 回复统计数据
     */
    Map<String, Object> getRestaurantReplyStats(Long restaurantId, String dateStart, String dateEnd);

    /**
     * 删除回复（软删除）
     * @param replyId 回复ID
     * @param userId 操作用户ID
     * @param userType 操作用户类型
     * @return 是否成功
     */
    boolean deleteReply(Long replyId, Long userId, String userType);

    /**
     * 检查回复权限
     * @param reviewId 评价ID
     * @param userId 用户ID
     * @param userType 用户类型
     * @return 是否有权限
     */
    boolean checkReplyPermission(Long reviewId, Long userId, String userType);
} 