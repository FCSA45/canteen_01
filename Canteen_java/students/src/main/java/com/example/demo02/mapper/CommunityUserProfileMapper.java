package com.example.demo02.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.entity.community.CommunityUserProfile;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 社区用户身份Mapper接口
 */
@Mapper
public interface CommunityUserProfileMapper extends BaseMapper<CommunityUserProfile> {

    /**
     * 根据用户ID获取所有活跃的社区身份
     * @param userId 用户ID
     * @return 社区身份列表
     */
    List<CommunityUserProfile> selectActiveProfilesByUserId(@Param("userId") Long userId);

    /**
     * 根据用户ID获取默认社区身份
     * @param userId 用户ID
     * @return 默认社区身份
     */
    CommunityUserProfile selectDefaultProfileByUserId(@Param("userId") Long userId);

    /**
     * 检查昵称是否已存在（排除指定用户）
     * @param userId 用户ID
     * @param nickname 昵称
     * @param excludeProfileId 排除的身份ID
     * @return 是否存在
     */
    boolean existsByNickname(@Param("userId") Long userId, @Param("nickname") String nickname, @Param("excludeProfileId") Long excludeProfileId);

    /**
     * 取消用户的所有默认身份
     * @param userId 用户ID
     * @return 更新数量
     */
    int clearDefaultStatus(@Param("userId") Long userId);

    /**
     * 设置指定身份为默认身份
     * @param profileId 身份ID
     * @param userId 用户ID
     * @return 更新数量
     */
    int setDefaultProfile(@Param("profileId") Long profileId, @Param("userId") Long userId);

    /**
     * 根据用户ID和身份ID获取身份信息
     * @param userId 用户ID
     * @param profileId 身份ID
     * @return 身份信息
     */
    CommunityUserProfile selectByUserIdAndProfileId(@Param("userId") Long userId, @Param("profileId") Long profileId);

    /**
     * 更新身份统计信息
     * @param profileId 身份ID
     * @param postCount 帖子数量
     * @param commentCount 评论数量
     * @param likeReceivedCount 收到点赞数量
     * @return 更新数量
     */
    int updateProfileStats(@Param("profileId") Long profileId,
                           @Param("postCount") Integer postCount,
                           @Param("commentCount") Integer commentCount,
                           @Param("likeReceivedCount") Integer likeReceivedCount);

    /**
     * 获取用户身份的统计信息
     * @param profileId 身份ID
     * @return 统计信息
     */
    CommunityUserProfile selectProfileStats(@Param("profileId") Long profileId);

    /**
     * 激活或停用身份
     * @param profileId 身份ID
     * @param userId 用户ID
     * @param isActive 是否激活
     * @return 更新数量
     */
    int updateActiveStatus(@Param("profileId") Long profileId, @Param("userId") Long userId, @Param("isActive") Boolean isActive);
}