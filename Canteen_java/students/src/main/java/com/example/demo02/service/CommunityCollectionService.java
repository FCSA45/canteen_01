package com.example.demo02.service;

import com.result.Result;

/**
 * 社区收藏服务接口
 */
public interface CommunityCollectionService {

    /**
     * 切换帖子收藏状态
     * @param userId 用户ID
     * @param postId 帖子ID
     * @return 操作结果
     */
    Result<Object> togglePostCollection(Long userId, Long postId);

    /**
     * 获取用户收藏的帖子
     * @param userId 用户ID
     * @param current 当前页
     * @param size 页大小
     * @return 收藏的帖子列表
     */
    Result<Object> getUserCollectedPosts(Long userId, Integer current, Integer size);

    /**
     * 检查用户是否已收藏
     * @param userId 用户ID
     * @param postId 帖子ID
     * @return 是否已收藏
     */
    Result<Boolean> checkUserCollection(Long userId, Long postId);

    /**
     * 获取帖子的收藏数
     * @param postId 帖子ID
     * @return 收藏数
     */
    Result<Integer> getCollectionCount(Long postId);

    /**
     * 获取用户收藏夹列表
     * @param userId 用户ID
     * @return 收藏夹列表
     */
    Result<Object> getUserFolders(Long userId);
}