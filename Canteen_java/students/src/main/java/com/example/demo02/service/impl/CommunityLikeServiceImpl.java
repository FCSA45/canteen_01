package com.example.demo02.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.demo02.mapper.CommunityLikeMapper;
import com.example.demo02.service.CommunityLikeService;
import com.entity.community.CommunityLike;
import com.result.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 社区点赞服务实现类
 */
@Slf4j
@Service
public class CommunityLikeServiceImpl implements CommunityLikeService {

    @Autowired
    private CommunityLikeMapper communityLikeMapper;

    @Autowired
    private com.example.demo02.mapper.CommunityPostMapper communityPostMapper;

    @Override
    @Transactional
    public Result<Object> togglePostLike(Long userId, Long postId) {
        try {
            return toggleLike(userId, "post", postId);
        } catch (Exception e) {
            log.error("切换帖子点赞状态失败", e);
            return Result.error("操作失败");
        }
    }

    @Override
    @Transactional
    public Result<Object> toggleCommentLike(Long userId, Long commentId) {
        try {
            return toggleLike(userId, "comment", commentId);
        } catch (Exception e) {
            log.error("切换评论点赞状态失败", e);
            return Result.error("操作失败");
        }
    }

    private Result<Object> toggleLike(Long userId, String targetType, Long targetId) {
        // 检查是否已点赞
        CommunityLike existingLike = communityLikeMapper.selectUserLike(userId, targetType, targetId);

        Map<String, Object> result = new HashMap<>();

        if (existingLike != null) {
            // 已点赞，取消点赞
            if (Boolean.TRUE.equals(existingLike.getStatus())) {
                existingLike.setStatus(false);
                existingLike.setUpdatedTime(LocalDateTime.now());
                communityLikeMapper.updateById(existingLike);
                result.put("action", "unlike");
                result.put("liked", false);
            } else {
                // 重新点赞
                existingLike.setStatus(true);
                existingLike.setUpdatedTime(LocalDateTime.now());
                communityLikeMapper.updateById(existingLike);
                result.put("action", "like");
                result.put("liked", true);
            }
        } else {
            // 首次点赞
            CommunityLike like = new CommunityLike();
            like.setUserId(userId);
            like.setTargetType(targetType);
            like.setTargetId(targetId);
            like.setStatus(true);
            like.setCreatedTime(LocalDateTime.now());
            like.setUpdatedTime(LocalDateTime.now());

            communityLikeMapper.insert(like);
            result.put("action", "like");
            result.put("liked", true);
        }

        // 获取最新的点赞数
        Integer likeCount = communityLikeMapper.countLikes(targetType, targetId);
        result.put("likeCount", likeCount);

        // 若是帖子点赞，同时回写到帖子表，便于列表直接展示
        if ("post".equals(targetType)) {
            try {
                communityPostMapper.updateLikeCount(targetId, likeCount);
            } catch (Exception ignore) {}
        }

        return Result.success(result);
    }

    @Override
    public Result<Object> getUserLikedPosts(Long userId, Integer current, Integer size) {
        try {
            Page<Object> page = new Page<>(current, size);
            IPage<Object> result = communityLikeMapper.selectUserLikedPosts(page, userId);
            return Result.success(result);
        } catch (Exception e) {
            log.error("获取用户点赞帖子失败", e);
            return Result.error("获取用户点赞帖子失败");
        }
    }

    @Override
    public Result<Object> getBatchLikeStatus(Long userId, String targetType, List<Long> targetIds) {
        try {
            List<CommunityLike> likes = communityLikeMapper.selectBatchLikeStatus(userId, targetType, targetIds);

            Map<Long, Boolean> statusMap = new HashMap<>();
            for (Long targetId : targetIds) {
                statusMap.put(targetId, false);
            }

            for (CommunityLike like : likes) {
                if (Boolean.TRUE.equals(like.getStatus())) {
                    statusMap.put(like.getTargetId(), true);
                }
            }

            return Result.success(statusMap);
        } catch (Exception e) {
            log.error("批量获取点赞状态失败", e);
            return Result.error("批量获取点赞状态失败");
        }
    }

    @Override
    public Result<Boolean> checkUserLike(Long userId, String targetType, Long targetId) {
        try {
            CommunityLike like = communityLikeMapper.selectUserLike(userId, targetType, targetId);
            boolean liked = like != null && Boolean.TRUE.equals(like.getStatus());
            return Result.success(liked);
        } catch (Exception e) {
            log.error("检查用户点赞状态失败", e);
            return Result.error("检查用户点赞状态失败");
        }
    }

    @Override
    public Result<Integer> getLikeCount(String targetType, Long targetId) {
        try {
            Integer count = communityLikeMapper.countLikes(targetType, targetId);
            return Result.success(count != null ? count : 0);
        } catch (Exception e) {
            log.error("获取点赞数失败", e);
            return Result.error("获取点赞数失败");
        }
    }
}