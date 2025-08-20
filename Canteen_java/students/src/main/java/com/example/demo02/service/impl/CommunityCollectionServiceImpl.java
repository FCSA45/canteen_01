package com.example.demo02.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.demo02.mapper.CommunityCollectionMapper;
import com.example.demo02.service.CommunityCollectionService;
import com.entity.community.CommunityCollection;
import com.result.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 社区收藏服务实现类
 */
@Slf4j
@Service
public class CommunityCollectionServiceImpl implements CommunityCollectionService {

    @Autowired
    private CommunityCollectionMapper communityCollectionMapper;

    @Autowired
    private com.example.demo02.mapper.CommunityPostMapper communityPostMapper;

    @Override
    @Transactional
    public Result<Object> togglePostCollection(Long userId, Long postId) {
        try {
            // 检查是否已收藏
            CommunityCollection existingCollection = communityCollectionMapper.selectUserCollection(userId, postId);

            Map<String, Object> result = new HashMap<>();

            if (existingCollection != null) {
                // 已有记录：切换状态
                existingCollection.setStatus(Boolean.FALSE.equals(existingCollection.getStatus()));
                existingCollection.setUpdatedAt(LocalDateTime.now());
                communityCollectionMapper.updateById(existingCollection);
                boolean collected = Boolean.TRUE.equals(existingCollection.getStatus());
                result.put("action", collected ? "collect" : "uncollect");
                result.put("collected", collected);
            } else {
                // 首次收藏
                CommunityCollection collection = new CommunityCollection();
                collection.setUserId(userId);
                collection.setPostId(postId);
                collection.setStatus(true);
                collection.setCreatedAt(LocalDateTime.now());
                collection.setUpdatedAt(LocalDateTime.now());

                communityCollectionMapper.insert(collection);
                result.put("action", "collect");
                result.put("collected", true);
            }

            // 获取最新的收藏数
            Integer collectionCount = communityCollectionMapper.countCollections(postId);
            result.put("collectionCount", collectionCount);

            // 回写帖子表的收藏统计，供列表直接展示
            try {
                communityPostMapper.updateCollectCount(postId, collectionCount);
            } catch (Exception ignore) {}

            return Result.success(result);
        } catch (Exception e) {
            log.error("切换收藏状态失败", e);
            return Result.error("操作失败");
        }
    }

    @Override
    public Result<Object> getUserCollectedPosts(Long userId, Integer current, Integer size) {
        try {
            Page<Object> page = new Page<>(current, size);
            IPage<Object> result = communityCollectionMapper.selectUserCollectedPosts(page, userId);
            return Result.success(result);
        } catch (Exception e) {
            log.error("获取用户收藏帖子失败", e);
            return Result.error("获取用户收藏帖子失败");
        }
    }

    @Override
    public Result<Boolean> checkUserCollection(Long userId, Long postId) {
        try {
            CommunityCollection collection = communityCollectionMapper.selectUserCollection(userId, postId);
            boolean collected = collection != null && Boolean.TRUE.equals(collection.getStatus());
            return Result.success(collected);
        } catch (Exception e) {
            log.error("检查用户收藏状态失败", e);
            return Result.error("检查用户收藏状态失败");
        }
    }

    @Override
    public Result<Integer> getCollectionCount(Long postId) {
        try {
            Integer count = communityCollectionMapper.countCollections(postId);
            return Result.success(count != null ? count : 0);
        } catch (Exception e) {
            log.error("获取收藏数失败", e);
            return Result.error("获取收藏数失败");
        }
    }

    @Override
    public Result<Object> getUserFolders(Long userId) {
        try {
            Object folders = communityCollectionMapper.selectUserFolders(userId);
            return Result.success(folders);
        } catch (Exception e) {
            log.error("获取用户收藏夹失败", e);
            return Result.error("获取用户收藏夹失败");
        }
    }
}