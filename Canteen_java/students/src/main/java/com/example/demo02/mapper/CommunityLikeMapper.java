package com.example.demo02.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.entity.community.CommunityLike;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 社区点赞Mapper接口
 */
@Mapper
public interface CommunityLikeMapper extends BaseMapper<CommunityLike> {

    /**
     * 检查用户是否已点赞
     * @param userId 用户ID
     * @param targetType 目标类型
     * @param targetId 目标ID
     * @return 点赞记录
     */
    CommunityLike selectUserLike(@Param("userId") Long userId,
                                 @Param("targetType") String targetType,
                                 @Param("targetId") Long targetId);

    /**
     * 获取用户点赞的帖子
     * @param page 分页对象
     * @param userId 用户ID
     * @return 点赞的帖子列表
     */
    IPage<Object> selectUserLikedPosts(Page<Object> page, @Param("userId") Long userId);

    /**
     * 批量检查点赞状态
     * @param userId 用户ID
     * @param targetType 目标类型
     * @param targetIds 目标ID列表
     * @return 点赞状态列表
     */
    List<CommunityLike> selectBatchLikeStatus(@Param("userId") Long userId,
                                              @Param("targetType") String targetType,
                                              @Param("targetIds") List<Long> targetIds);

    /**
     * 统计目标的点赞数
     * @param targetType 目标类型
     * @param targetId 目标ID
     * @return 点赞数
     */
    Integer countLikes(@Param("targetType") String targetType, @Param("targetId") Long targetId);
}