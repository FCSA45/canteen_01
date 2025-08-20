package com.example.demo02.service;

import com.result.Result;
import com.entity.community.CommunityUserProfile;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 社区用户身份服务接口
 */
public interface CommunityUserProfileService {

    /**
     * 获取所有可用的社区身份类型
     * @return 身份类型列表
     */
    Result<List<Object>> getAvailableIdentities();

    /**
     * 获取用户的所有社区身份
     * @param userId 用户ID
     * @return 身份列表
     */
    Result<List<CommunityUserProfile>> getUserProfiles(Long userId);

    /**
     * 获取用户的默认社区身份
     * @param userId 用户ID
     * @return 默认身份
     */
    Result<CommunityUserProfile> getDefaultProfile(Long userId);

    /**
     * 创建新的社区身份
     * @param userId 用户ID
     * @param profile 身份信息
     * @return 创建结果
     */
    Result<CommunityUserProfile> createProfile(Long userId, CommunityUserProfile profile);

    /**
     * 更新社区身份
     * @param userId 用户ID
     * @param profileId 身份ID
     * @param profile 身份信息
     * @return 更新结果
     */
    Result<CommunityUserProfile> updateProfile(Long userId, Long profileId, CommunityUserProfile profile);

    /**
     * 删除社区身份
     * @param userId 用户ID
     * @param profileId 身份ID
     * @return 删除结果
     */
    Result<Void> deleteProfile(Long userId, Long profileId);

    /**
     * 设置默认身份
     * @param userId 用户ID
     * @param profileId 身份ID
     * @return 设置结果
     */
    Result<Void> setDefaultProfile(Long userId, Long profileId);

    /**
     * 获取身份详情
     * @param userId 用户ID
     * @param profileId 身份ID
     * @return 身份详情
     */
    Result<CommunityUserProfile> getProfileDetail(Long userId, Long profileId);

    /**
     * 验证昵称是否可用
     * @param userId 用户ID
     * @param nickname 昵称
     * @param excludeProfileId 排除的身份ID
     * @return 验证结果
     */
    Result<Boolean> validateNickname(Long userId, String nickname, Long excludeProfileId);

    /**
     * 上传身份头像
     * @param userId 用户ID
     * @param profileId 身份ID
     * @param file 头像文件
     * @return 上传结果
     */
    Result<String> uploadAvatar(Long userId, Long profileId, MultipartFile file);

    /**
     * 获取身份统计信息
     * @param userId 用户ID
     * @return 统计信息
     */
    Result<Object> getProfileStats(Long userId);

    /**
     * 设置身份激活状态
     * @param userId 用户ID
     * @param profileId 身份ID
     * @param isActive 是否激活
     * @return 设置结果
     */
    Result<Void> setProfileActive(Long userId, Long profileId, Boolean isActive);

    /**
     * 获取公开的身份信息
     * @param profileId 身份ID
     * @return 公开身份信息
     */
    Result<CommunityUserProfile> getPublicProfile(Long profileId);

    /**
     * 批量获取公开身份信息
     * @param profileIds 身份ID列表
     * @return 公开身份信息列表
     */
    Result<List<CommunityUserProfile>> getBatchPublicProfiles(List<Long> profileIds);

    /**
     * 创建默认身份
     * @param userId 用户ID
     * @return 创建结果
     */
    Result<CommunityUserProfile> createDefaultProfile(Long userId);

    /**
     * 搜索身份
     * @param keyword 关键词
     * @param current 当前页
     * @param size 页大小
     * @return 搜索结果
     */
    Result<Object> searchProfiles(String keyword, Integer current, Integer size);

    /**
     * 获取热门身份
     * @param current 当前页
     * @param size 页大小
     * @return 热门身份列表
     */
    Result<Object> getHotProfiles(Integer current, Integer size);

    /**
     * 获取推荐身份
     * @param userId 用户ID
     * @param current 当前页
     * @param size 页大小
     * @return 推荐身份列表
     */
    Result<Object> getRecommendedProfiles(Long userId, Integer current, Integer size);

    /**
     * 获取最新身份
     * @param current 当前页
     * @param size 页大小
     * @return 最新身份列表
     */
    Result<Object> getLatestProfiles(Integer current, Integer size);

    /**
     * 获取身份详细统计
     * @param profileId 身份ID
     * @return 详细统计信息
     */
    Result<Object> getProfileDetailStats(Long profileId);
}
