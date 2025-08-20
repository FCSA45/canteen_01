package com.example.demo02.service;

import com.result.Result;

import java.util.List;

/**
 * 社区点赞服务接口
 */
public interface CommunityLikeService {

    /**
     * 切换帖子点赞状态
     * @param userId 用户ID
     * @param postId 帖子ID
     * @return 操作结果
     */
    Result<Object> togglePostLike(Long userId, Long postId);

    /**
     * 切换评论点赞状态
     * @param userId 用户ID
     * @param commentId 评论ID
     * @return 操作结果
     */
    Result<Object> toggleCommentLike(Long userId, Long commentId);

    /**
     * 获取用户点赞的帖子
     * @param userId 用户ID
     * @param current 当前页
     * @param size 页大小
     * @return 点赞的帖子列表
     */
    Result<Object> getUserLikedPosts(Long userId, Integer current, Integer size);

    /**
     * 批量获取点赞状态
     * @param userId 用户ID
     * @param targetType 目标类型
     * @param targetIds 目标ID列表
     * @return 点赞状态列表
     */
    Result<Object> getBatchLikeStatus(Long userId, String targetType, List<Long> targetIds);

    /**
     * 检查用户是否已点赞
     * @param userId 用户ID
     * @param targetType 目标类型
     * @param targetId 目标ID
     * @return 是否已点赞
     */
    Result<Boolean> checkUserLike(Long userId, String targetType, Long targetId);

    /**
     * 获取目标的点赞数
     * @param targetType 目标类型
     * @param targetId 目标ID
     * @return 点赞数
     */
    Result<Integer> getLikeCount(String targetType, Long targetId);
}
