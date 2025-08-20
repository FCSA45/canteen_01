package com.example.demo02.service;

import com.result.Result;
import com.entity.community.CommunityComment;

/**
 * 社区评论服务接口
 */
public interface CommunityCommentService {

    /**
     * 获取帖子的评论列表
     * @param postId 帖子ID
     * @param current 当前页
     * @param size 页大小
     * @return 评论列表
     */
    Result<Object> getCommentList(Long postId, Integer current, Integer size);

    /**
     * 获取评论的树形结构
     * @param postId 帖子ID
     * @return 评论树
     */
    Result<Object> getCommentTree(Long postId);

    /**
     * 创建评论
     * @param userId 用户ID
     * @param comment 评论信息
     * @return 创建结果
     */
    Result<CommunityComment> createComment(Long userId, CommunityComment comment);

    /**
     * 删除评论
     * @param userId 用户ID
     * @param commentId 评论ID
     * @return 删除结果
     */
    Result<Void> deleteComment(Long userId, Long commentId);

    /**
     * 获取子评论
     * @param parentId 父评论ID
     * @param current 当前页
     * @param size 页大小
     * @return 子评论列表
     */
    Result<Object> getChildComments(Long parentId, Integer current, Integer size);

    /**
     * 获取用户的回复
     * @param userId 用户ID
     * @param current 当前页
     * @param size 页大小
     * @return 用户回复列表
     */
    Result<Object> getUserReplies(Long userId, Integer current, Integer size);

    /**
     * 获取评论详情
     * @param commentId 评论ID
     * @return 评论详情
     */
    Result<CommunityComment> getCommentDetail(Long commentId);
}