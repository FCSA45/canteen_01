package com.example.demo02.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.demo02.mapper.CommunityCommentMapper;
import com.example.demo02.service.CommunityCommentService;
import com.entity.community.CommunityComment;
import com.result.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 社区评论服务实现类
 */
@Slf4j
@Service
public class CommunityCommentServiceImpl implements CommunityCommentService {

    @Autowired
    private CommunityCommentMapper communityCommentMapper;

    @Override
    public Result<Object> getCommentList(Long postId, Integer current, Integer size) {
        try {
            Page<CommunityComment> page = new Page<>(current, size);
            IPage<CommunityComment> result = communityCommentMapper.selectCommentsByPostId(page, postId);
            return Result.success(result);
        } catch (Exception e) {
            log.error("获取评论列表失败", e);
            return Result.error("获取评论列表失败");
        }
    }

    @Override
    public Result<Object> getCommentTree(Long postId) {
        try {
            List<CommunityComment> comments = communityCommentMapper.selectCommentTree(postId);
            return Result.success(comments);
        } catch (Exception e) {
            log.error("获取评论树失败", e);
            return Result.error("获取评论树失败");
        }
    }

    @Override
    @Transactional
    public Result<CommunityComment> createComment(Long userId, CommunityComment comment) {
        try {
            // 设置基本信息
            comment.setUserId(userId);
            comment.setCreatedAt(LocalDateTime.now());
            comment.setUpdatedAt(LocalDateTime.now());
            comment.setStatus("published");
            comment.setAuditStatus("approved");

            // 初始化统计数据
            comment.setLikeCount(0);
            comment.setReplyCount(0);

            communityCommentMapper.insert(comment);
            return Result.success(comment);
        } catch (Exception e) {
            log.error("创建评论失败", e);
            return Result.error("创建评论失败");
        }
    }

    @Override
    @Transactional
    public Result<Void> deleteComment(Long userId, Long commentId) {
        try {
            // 验证评论是否属于当前用户
            CommunityComment comment = communityCommentMapper.selectById(commentId);
            if (comment == null) {
                return Result.error("评论不存在");
            }
            if (!comment.getUserId().equals(userId)) {
                return Result.error("无权限删除此评论");
            }

            communityCommentMapper.deleteById(commentId);
            return Result.success();
        } catch (Exception e) {
            log.error("删除评论失败", e);
            return Result.error("删除评论失败");
        }
    }

    @Override
    public Result<Object> getChildComments(Long parentId, Integer current, Integer size) {
        try {
            Page<CommunityComment> page = new Page<>(current, size);
            IPage<CommunityComment> result = communityCommentMapper.selectChildComments(page, parentId);
            return Result.success(result);
        } catch (Exception e) {
            log.error("获取子评论失败", e);
            return Result.error("获取子评论失败");
        }
    }

    @Override
    public Result<Object> getUserReplies(Long userId, Integer current, Integer size) {
        try {
            Page<CommunityComment> page = new Page<>(current, size);
            IPage<CommunityComment> result = communityCommentMapper.selectUserReplies(page, userId);
            return Result.success(result);
        } catch (Exception e) {
            log.error("获取用户回复失败", e);
            return Result.error("获取用户回复失败");
        }
    }

    @Override
    public Result<CommunityComment> getCommentDetail(Long commentId) {
        try {
            CommunityComment comment = communityCommentMapper.selectCommentWithAuthor(commentId);
            if (comment == null) {
                return Result.error("评论不存在");
            }
            return Result.success(comment);
        } catch (Exception e) {
            log.error("获取评论详情失败", e);
            return Result.error("获取评论详情失败");
        }
    }
}