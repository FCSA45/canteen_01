package com.example.demo02.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.entity.community.CommunityComment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 社区评论Mapper接口
 */
@Mapper
public interface CommunityCommentMapper extends BaseMapper<CommunityComment> {

    /**
     * 获取帖子的评论列表
     * @param page 分页对象
     * @param postId 帖子ID
     * @return 评论列表
     */
    IPage<CommunityComment> selectCommentsByPostId(Page<CommunityComment> page, @Param("postId") Long postId);

    /**
     * 获取评论的树形结构
     * @param postId 帖子ID
     * @return 评论树
     */
    List<CommunityComment> selectCommentTree(@Param("postId") Long postId);

    /**
     * 获取子评论
     * @param page 分页对象
     * @param parentId 父评论ID
     * @return 子评论列表
     */
    IPage<CommunityComment> selectChildComments(Page<CommunityComment> page, @Param("parentId") Long parentId);

    /**
     * 获取用户的回复
     * @param page 分页对象
     * @param userId 用户ID
     * @return 用户回复列表
     */
    IPage<CommunityComment> selectUserReplies(Page<CommunityComment> page, @Param("userId") Long userId);

    /**
     * 更新评论统计信息
     * @param commentId 评论ID
     * @param likeCount 点赞数
     * @param replyCount 回复数
     * @return 更新数量
     */
    int updateCommentStats(@Param("commentId") Long commentId,
                           @Param("likeCount") Integer likeCount,
                           @Param("replyCount") Integer replyCount);

    /**
     * 获取评论详情（包含作者信息）
     * @param commentId 评论ID
     * @return 评论详情
     */
    CommunityComment selectCommentWithAuthor(@Param("commentId") Long commentId);
}