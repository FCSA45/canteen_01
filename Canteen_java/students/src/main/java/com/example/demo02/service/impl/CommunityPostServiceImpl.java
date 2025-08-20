package com.example.demo02.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.demo02.mapper.CommunityPostMapper;
import com.example.demo02.mapper.CommunityCategoryMapper;
import com.entity.community.CommunityPost;
import com.entity.community.CommunityCategory;
import com.example.demo02.service.CommunityPostService;
import com.result.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 社区帖子服务实现类
 */
@Slf4j
@Service
public class CommunityPostServiceImpl implements CommunityPostService {

    @Autowired
    private CommunityPostMapper communityPostMapper;

    @Autowired
    private CommunityCategoryMapper communityCategoryMapper;

    @Autowired
    private com.example.demo02.mapper.CommunityLikeMapper communityLikeMapper;

    @Autowired
    private com.example.demo02.mapper.CommunityCollectionMapper communityCollectionMapper;

    @Autowired
    private com.minio.service.FileStorageService fileStorageService;

    @Override
    public Result<Object> getPostList(Integer current, Integer size, Long categoryId, String orderBy, String keyword, Long userId) {
        try {
            Page<CommunityPost> page = new Page<>(current, size);

            Map<String, Object> params = new HashMap<>();
            if (categoryId != null && categoryId > 0) {
                params.put("categoryId", categoryId);
            }
            if (orderBy != null && !orderBy.isEmpty()) {
                params.put("orderBy", orderBy);
            }
            if (keyword != null && !keyword.isEmpty()) {
                params.put("keyword", keyword);
            }

            IPage<CommunityPost> result = communityPostMapper.selectPostsPage(page, params);

            // 个性化：批量标记 isLiked / isCollected（仅登录用户）
            if (userId != null && result != null && result.getRecords() != null && !result.getRecords().isEmpty()) {
                List<Long> postIds = result.getRecords().stream().map(CommunityPost::getId).toList();
                try {
                    var likes = communityLikeMapper.selectBatchLikeStatus(userId, "post", postIds);
                    java.util.Set<Long> likedIds = new java.util.HashSet<>();
                    if (likes != null) {
                        for (var l : likes) {
                            if (Boolean.TRUE.equals(l.getStatus())) likedIds.add(l.getTargetId());
                        }
                    }
                    for (var p : result.getRecords()) { p.setIsLiked(likedIds.contains(p.getId())); }
                } catch (Exception e1) { log.debug("批量查询点赞状态失败: {}", e1.getMessage()); }
                try {
                    // 批量收藏状态
                    var colls = communityCollectionMapper.selectBatchCollectionStatus(userId, postIds);
                    java.util.Set<Long> collectedIds = new java.util.HashSet<>();
                    if (colls != null) {
                        for (var c : colls) {
                            // 兼容：要求status为true，否则忽略
                            try {
                                Boolean st = c.getStatus();
                                if (st != null && st) collectedIds.add(c.getPostId());
                            } catch (Exception ignore) {}
                        }
                    }
                    for (var p : result.getRecords()) { p.setIsCollected(collectedIds.contains(p.getId())); }
                } catch (Exception e2) { log.debug("批量查询收藏状态失败: {}", e2.getMessage()); }
            }

            return Result.success(result);
        } catch (Exception e) {
            log.error("获取帖子列表失败", e);
            return Result.error("获取帖子列表失败");
        }
    }

    @Override
    public Result<CommunityPost> getPostDetail(Long postId, Long userId) {
        try {
            CommunityPost post = communityPostMapper.selectPostWithAuthor(postId);
            if (post == null) {
                return Result.error("帖子不存在");
            }

            // 增加浏览量
            communityPostMapper.incrementViewCount(postId);

            // 填充个性化状态（已登录时）
            if (userId != null) {
                try {
                    // 点赞状态
                    var like = communityLikeMapper.selectUserLike(userId, "post", postId);
                    post.setIsLiked(like != null && Boolean.TRUE.equals(like.getStatus()));
                } catch (Exception e1) {
                    log.debug("查询帖子点赞状态失败: {}", e1.getMessage());
                }
                try {
                    // 收藏状态
                    var coll = communityCollectionMapper.selectUserCollection(userId, postId);
                    // 兼容旧表设计：没有status字段时返回对象即视为已收藏；有status时需为true
                    boolean collected = coll != null;
                    try {
                        java.lang.reflect.Method m = coll != null ? coll.getClass().getMethod("getStatus") : null;
                        if (m != null) {
                            Object v = m.invoke(coll);
                            if (v instanceof Boolean) collected = (Boolean) v;
                        }
                    } catch (Exception ignore) {}
                    post.setIsCollected(collected);
                } catch (Exception e2) {
                    log.debug("查询帖子收藏状态失败: {}", e2.getMessage());
                }
            }

            return Result.success(post);
        } catch (Exception e) {
            log.error("获取帖子详情失败", e);
            return Result.error("获取帖子详情失败");
        }
    }

    @Override
    @Transactional
    public Result<CommunityPost> createPost(Long userId, CommunityPost post) {
        try {
            // 确保分类有效：若为空或不存在，则使用/创建默认分类
            Long cid = post.getCategoryId();
            if (cid == null || (cid != null && communityCategoryMapper.selectById(cid) == null)) {
                cid = ensureDefaultCategory();
                post.setCategoryId(cid);
            }
            // 设置基本信息
            post.setUserId(userId);
            post.setCreatedTime(LocalDateTime.now());
            post.setUpdatedTime(LocalDateTime.now());
            post.setStatus("published");
            post.setAuditStatus("approved");

            // 初始化统计数据
            post.setViewCount(0);
            post.setLikeCount(0);
            post.setCommentCount(0);
            post.setShareCount(0);
            post.setCollectCount(0);

            communityPostMapper.insert(post);
            return Result.success(post);
        } catch (Exception e) {
            log.error("创建帖子失败", e);
            return Result.error("创建帖子失败");
        }
    }

    /**
     * 若数据库无分类或传入分类不存在，创建并返回一个默认分类ID
     */
    private Long ensureDefaultCategory() {
        try {
            // 优先取已有启用分类
            List<CommunityCategory> actives = communityCategoryMapper.selectActiveCategories();
            if (actives != null && !actives.isEmpty()) {
                return actives.get(0).getId();
            }
            // 创建一个默认分类“综合”
            CommunityCategory def = new CommunityCategory();
            def.setName("综合");
            def.setDescription("默认分类");
            def.setIcon("📝");
            def.setColor("#409EFF");
            def.setParentId(0L);
            def.setSort(0);
            def.setPostCount(0);
            def.setStatus(true);
            def.setCreatedAt(LocalDateTime.now());
            def.setUpdatedAt(LocalDateTime.now());
            communityCategoryMapper.insert(def);
            return def.getId();
        } catch (Exception ex) {
            log.warn("创建默认分类失败，使用兜底ID=1: {}", ex.getMessage());
            return 1L; // 兜底，避免空指针
        }
    }

    @Override
    @Transactional
    public Result<CommunityPost> updatePost(Long userId, Long postId, CommunityPost post) {
        try {
            // 验证帖子是否属于当前用户
            CommunityPost existingPost = communityPostMapper.selectById(postId);
            if (existingPost == null) {
                return Result.error("帖子不存在");
            }
            if (!existingPost.getUserId().equals(userId)) {
                return Result.error("无权限编辑此帖子");
            }

            // 更新基本信息
            existingPost.setTitle(post.getTitle());
            existingPost.setContent(post.getContent());
            existingPost.setCategoryId(post.getCategoryId());
            existingPost.setImages(post.getImages());
            existingPost.setTags(post.getTags());
            existingPost.setUpdatedTime(LocalDateTime.now());

            communityPostMapper.updateById(existingPost);
            return Result.success(existingPost);
        } catch (Exception e) {
            log.error("更新帖子失败", e);
            return Result.error("更新帖子失败");
        }
    }

    @Override
    @Transactional
    public Result<Void> deletePost(Long userId, Long postId) {
        try {
            // 验证帖子是否属于当前用户
            CommunityPost existingPost = communityPostMapper.selectById(postId);
            if (existingPost == null) {
                return Result.error("帖子不存在");
            }
            if (!existingPost.getUserId().equals(userId)) {
                return Result.error("无权限删除此帖子");
            }

            communityPostMapper.deleteById(postId);
            return Result.success();
        } catch (Exception e) {
            log.error("删除帖子失败", e);
            return Result.error("删除帖子失败");
        }
    }

    @Override
    public Result<Object> getHotPosts(Integer current, Integer size) {
        try {
            Page<CommunityPost> page = new Page<>(current, size);
            IPage<CommunityPost> result = communityPostMapper.selectHotPosts(page);
            return Result.success(result);
        } catch (Exception e) {
            log.error("获取热门帖子失败", e);
            return Result.error("获取热门帖子失败");
        }
    }

    @Override
    public Result<Object> getTopPosts(Integer current, Integer size) {
        try {
            Page<CommunityPost> page = new Page<>(current, size);
            IPage<CommunityPost> result = communityPostMapper.selectTopPosts(page);
            return Result.success(result);
        } catch (Exception e) {
            log.error("获取置顶帖子失败", e);
            return Result.error("获取置顶帖子失败");
        }
    }

    @Override
    public Result<Object> getEssencePosts(Integer current, Integer size) {
        try {
            Page<CommunityPost> page = new Page<>(current, size);
            IPage<CommunityPost> result = communityPostMapper.selectEssencePosts(page);
            return Result.success(result);
        } catch (Exception e) {
            log.error("获取精华帖子失败", e);
            return Result.error("获取精华帖子失败");
        }
    }

    @Override
    public Result<Object> searchPosts(String keyword, Integer current, Integer size, String orderBy, Long userId) {
        try {
            Page<CommunityPost> page = new Page<>(current, size);
            // 复用 selectPostsPage 以支持排序、关键词
            Map<String, Object> params = new HashMap<>();
            params.put("keyword", keyword);
            if (orderBy != null && !orderBy.isEmpty()) {
                params.put("orderBy", orderBy);
            }
            IPage<CommunityPost> result = communityPostMapper.selectPostsPage(page, params);

            // 个性化标记
            if (userId != null && result != null && result.getRecords() != null && !result.getRecords().isEmpty()) {
                List<Long> postIds = result.getRecords().stream().map(CommunityPost::getId).toList();
                try {
                    var likes = communityLikeMapper.selectBatchLikeStatus(userId, "post", postIds);
                    java.util.Set<Long> likedIds = new java.util.HashSet<>();
                    if (likes != null) for (var l : likes) if (Boolean.TRUE.equals(l.getStatus())) likedIds.add(l.getTargetId());
                    for (var p : result.getRecords()) { p.setIsLiked(likedIds.contains(p.getId())); }
                } catch (Exception e1) { log.debug("批量查询点赞状态失败: {}", e1.getMessage()); }
                try {
                    var colls = communityCollectionMapper.selectBatchCollectionStatus(userId, postIds);
                    java.util.Set<Long> collectedIds = new java.util.HashSet<>();
                    if (colls != null) for (var c : colls) { Boolean st = c.getStatus(); if (st != null && st) collectedIds.add(c.getPostId()); }
                    for (var p : result.getRecords()) { p.setIsCollected(collectedIds.contains(p.getId())); }
                } catch (Exception e2) { log.debug("批量查询收藏状态失败: {}", e2.getMessage()); }
            }

            return Result.success(result);
        } catch (Exception e) {
            log.error("搜索帖子失败", e);
            return Result.error("搜索帖子失败");
        }
    }

    @Override
    public Result<Object> getUserPosts(Long userId, Integer current, Integer size) {
        try {
            Page<CommunityPost> page = new Page<>(current, size);
            IPage<CommunityPost> result = communityPostMapper.selectUserPosts(page, userId);
            return Result.success(result);
        } catch (Exception e) {
            log.error("获取用户帖子失败", e);
            return Result.error("获取用户帖子失败");
        }
    }

    @Override
    public Result<Void> incrementPostView(Long postId) {
        try {
            communityPostMapper.incrementViewCount(postId);
            return Result.success();
        } catch (Exception e) {
            log.error("增加浏览量失败", e);
            return Result.error("增加浏览量失败");
        }
    }

    @Override
    public Result<List<String>> uploadImages(MultipartFile[] files) {
        try {
            List<String> imageUrls = new ArrayList<>();

            for (MultipartFile file : files) {
        // 使用统一文件存储服务上传到帖子图片目录
        String originalFilename = file.getOriginalFilename();
        String ext = originalFilename != null && originalFilename.contains(".")
            ? originalFilename.substring(originalFilename.lastIndexOf('.') + 1)
            : "jpg";
        String filename = java.util.UUID.randomUUID().toString().replace("-", "") + "." + ext;
        String folder = com.example.demo02.constant.ImagePathConstants.COMMUNITY_POST_IMAGES;
        com.minio.vo.FileUploadResult upload = fileStorageService.uploadFile(file, folder, filename);
        imageUrls.add(upload.getFileUrl());
            }

            return Result.success(imageUrls);
        } catch (Exception e) {
            log.error("上传图片失败", e);
            return Result.error("上传图片失败");
        }
    }

    @Override
    public Result<Object> getUserCollectedPosts(Long userId, Integer current, Integer size) {
        try {
            Page<CommunityPost> page = new Page<>(current, size);
            IPage<CommunityPost> result = communityPostMapper.selectUserCollectedPosts(page, userId);
            return Result.success(result);
        } catch (Exception e) {
            log.error("获取用户收藏帖子失败", e);
            return Result.error("获取用户收藏帖子失败");
        }
    }

    @Override
    public Result<Object> getUserLikedPosts(Long userId, Integer current, Integer size) {
        try {
            Page<CommunityPost> page = new Page<>(current, size);
            IPage<CommunityPost> result = communityPostMapper.selectUserLikedPosts(page, userId);
            return Result.success(result);
        } catch (Exception e) {
            log.error("获取用户点赞帖子失败", e);
            return Result.error("获取用户点赞帖子失败");
        }
    }

    @Override
    public Result<Object> getPostsByCategory(Long categoryId, Integer current, Integer size) {
        try {
            Page<CommunityPost> page = new Page<>(current, size);
            IPage<CommunityPost> result = communityPostMapper.selectPostsByCategory(page, categoryId);
            return Result.success(result);
        } catch (Exception e) {
            log.error("获取分类帖子失败", e);
            return Result.error("获取分类帖子失败");
        }
    }
}