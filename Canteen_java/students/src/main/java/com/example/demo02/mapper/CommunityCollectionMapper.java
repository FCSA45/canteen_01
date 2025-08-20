package com.example.demo02.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.entity.community.CommunityCollection;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 社区收藏Mapper接口
 */
@Mapper
public interface CommunityCollectionMapper extends BaseMapper<CommunityCollection> {

    /**
     * 检查用户是否已收藏
     * @param userId 用户ID
     * @param postId 帖子ID
     * @return 收藏记录
     */
    CommunityCollection selectUserCollection(@Param("userId") Long userId, @Param("postId") Long postId);

    /**
     * 获取用户收藏的帖子
     * @param page 分页对象
     * @param userId 用户ID
     * @return 收藏的帖子列表
     */
    IPage<Object> selectUserCollectedPosts(Page<Object> page, @Param("userId") Long userId);

    /**
     * 统计帖子的收藏数
     * @param postId 帖子ID
     * @return 收藏数
     */
    Integer countCollections(@Param("postId") Long postId);

    /**
     * 获取用户收藏夹列表
     * @param userId 用户ID
     * @return 收藏夹列表
     */
    Object selectUserFolders(@Param("userId") Long userId);

    /**
     * 批量检查收藏状态
     * @param userId 用户ID
     * @param postIds 帖子ID列表
     * @return 收藏记录列表（仅status=true）
     */
    java.util.List<CommunityCollection> selectBatchCollectionStatus(@Param("userId") Long userId,
                                                                    @Param("postIds") java.util.List<Long> postIds);
}