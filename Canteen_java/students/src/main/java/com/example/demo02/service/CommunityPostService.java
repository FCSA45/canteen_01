package com.example.demo02.service;

import com.result.Result;
import com.entity.community.CommunityPost;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 社区帖子服务接口
 */
public interface CommunityPostService {

    /**
     * 分页获取帖子列表
     * @param current 当前页
     * @param size 页大小
     * @param categoryId 分类ID
     * @param orderBy 排序方式
     * @param keyword 关键词
     * @return 帖子列表
     */
    Result<Object> getPostList(Integer current, Integer size, Long categoryId, String orderBy, String keyword, Long userId);

    /**
     * 获取帖子详情
     * @param postId 帖子ID
     * @param userId 用户ID
     * @return 帖子详情
     */
    Result<CommunityPost> getPostDetail(Long postId, Long userId);

    /**
     * 创建帖子
     * @param userId 用户ID
     * @param post 帖子信息
     * @return 创建结果
     */
    Result<CommunityPost> createPost(Long userId, CommunityPost post);

    /**
     * 更新帖子
     * @param userId 用户ID
     * @param postId 帖子ID
     * @param post 帖子信息
     * @return 更新结果
     */
    Result<CommunityPost> updatePost(Long userId, Long postId, CommunityPost post);

    /**
     * 删除帖子
     * @param userId 用户ID
     * @param postId 帖子ID
     * @return 删除结果
     */
    Result<Void> deletePost(Long userId, Long postId);

    /**
     * 获取热门帖子
     * @param current 当前页
     * @param size 页大小
     * @return 热门帖子列表
     */
    Result<Object> getHotPosts(Integer current, Integer size);

    /**
     * 获取置顶帖子
     * @param current 当前页
     * @param size 页大小
     * @return 置顶帖子列表
     */
    Result<Object> getTopPosts(Integer current, Integer size);

    /**
     * 获取精华帖子
     * @param current 当前页
     * @param size 页大小
     * @return 精华帖子列表
     */
    Result<Object> getEssencePosts(Integer current, Integer size);

    /**
     * 搜索帖子
     * @param keyword 关键词
     * @param current 当前页
     * @param size 页大小
     * @return 搜索结果
     */
    Result<Object> searchPosts(String keyword, Integer current, Integer size, String orderBy, Long userId);

    /**
     * 获取用户的帖子
     * @param userId 用户ID
     * @param current 当前页
     * @param size 页大小
     * @return 用户帖子列表
     */
    Result<Object> getUserPosts(Long userId, Integer current, Integer size);

    /**
     * 增加帖子浏览量
     * @param postId 帖子ID
     * @return 增加结果
     */
    Result<Void> incrementPostView(Long postId);

    /**
     * 上传帖子图片
     * @param files 图片文件
     * @return 上传结果
     */
    Result<List<String>> uploadImages(MultipartFile[] files);

    /**
     * 获取用户收藏的帖子
     * @param userId 用户ID
     * @param current 当前页
     * @param size 页大小
     * @return 收藏的帖子列表
     */
    Result<Object> getUserCollectedPosts(Long userId, Integer current, Integer size);

    /**
     * 获取用户点赞的帖子
     * @param userId 用户ID
     * @param current 当前页
     * @param size 页大小
     * @return 点赞的帖子列表
     */
    Result<Object> getUserLikedPosts(Long userId, Integer current, Integer size);

    /**
     * 根据分类获取帖子
     * @param categoryId 分类ID
     * @param current 当前页
     * @param size 页大小
     * @return 帖子列表
     */
    Result<Object> getPostsByCategory(Long categoryId, Integer current, Integer size);
}