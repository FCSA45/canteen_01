package com.example.demo02.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.entity.community.CommunityPost;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 社区帖子Mapper接口
 */
@Mapper
public interface CommunityPostMapper extends BaseMapper<CommunityPost> {

    /**
     * 分页查询帖子列表
     * @param page 分页对象
     * @param params 查询参数
     * @return 帖子列表
     */
    IPage<CommunityPost> selectPostsPage(Page<CommunityPost> page, @Param("params") Map<String, Object> params);

    /**
     * 获取热门帖子
     * @param page 分页对象
     * @return 热门帖子列表
     */
    IPage<CommunityPost> selectHotPosts(Page<CommunityPost> page);

    /**
     * 获取置顶帖子
     * @param page 分页对象
     * @return 置顶帖子列表
     */
    IPage<CommunityPost> selectTopPosts(Page<CommunityPost> page);

    /**
     * 获取精华帖子
     * @param page 分页对象
     * @return 精华帖子列表
     */
    IPage<CommunityPost> selectEssencePosts(Page<CommunityPost> page);

    /**
     * 搜索帖子
     * @param page 分页对象
     * @param keyword 关键词
     * @return 搜索结果
     */
    IPage<CommunityPost> searchPosts(Page<CommunityPost> page, @Param("keyword") String keyword);

    /**
     * 获取用户的帖子
     * @param page 分页对象
     * @param userId 用户ID
     * @return 用户帖子列表
     */
    IPage<CommunityPost> selectUserPosts(Page<CommunityPost> page, @Param("userId") Long userId);

    /**
     * 增加帖子浏览量
     * @param postId 帖子ID
     * @return 更新数量
     */
    int incrementViewCount(@Param("postId") Long postId);

    /**
     * 更新帖子统计信息
     * @param postId 帖子ID
     * @param likeCount 点赞数
     * @param commentCount 评论数
     * @param collectCount 收藏数
     * @return 更新数量
     */
    int updatePostStats(@Param("postId") Long postId,
                        @Param("likeCount") Integer likeCount,
                        @Param("commentCount") Integer commentCount,
                        @Param("collectCount") Integer collectCount);

    /**
     * 单独更新点赞数
     */
    int updateLikeCount(@Param("postId") Long postId, @Param("likeCount") Integer likeCount);

    /**
     * 单独更新收藏数
     */
    int updateCollectCount(@Param("postId") Long postId, @Param("collectCount") Integer collectCount);

    /**
     * 获取帖子详情（包含作者信息）
     * @param postId 帖子ID
     * @return 帖子详情
     */
    CommunityPost selectPostWithAuthor(@Param("postId") Long postId);

    /**
     * 根据分类ID获取帖子
     * @param page 分页对象
     * @param categoryId 分类ID
     * @return 帖子列表
     */
    IPage<CommunityPost> selectPostsByCategory(Page<CommunityPost> page, @Param("categoryId") Long categoryId);

    /**
     * 获取用户收藏的帖子
     * @param page 分页对象
     * @param userId 用户ID
     * @return 收藏的帖子列表
     */
    IPage<CommunityPost> selectUserCollectedPosts(Page<CommunityPost> page, @Param("userId") Long userId);

    /**
     * 获取用户点赞的帖子
     * @param page 分页对象
     * @param userId 用户ID
     * @return 点赞的帖子列表
     */
    IPage<CommunityPost> selectUserLikedPosts(Page<CommunityPost> page, @Param("userId") Long userId);
}
