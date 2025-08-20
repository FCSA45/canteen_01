package com.example.demo02.service.impl;


import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.demo02.mapper.CommunityUserProfileMapper;
import com.example.demo02.service.CommunityUserProfileService;
import com.entity.community.CommunityUserProfile;
import com.result.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.ArrayList;

/**
 * 社区用户身份服务实现类
 */
@Slf4j
@Service
public class CommunityUserProfileServiceImpl implements CommunityUserProfileService {

    @Autowired
    private CommunityUserProfileMapper communityUserProfileMapper;

    @Override
    public Result<List<Object>> getAvailableIdentities() {
        try {
            List<Object> identities = new ArrayList<>();
            
            // 添加真实身份选项
            Map<String, Object> realIdentity = new HashMap<>();
            realIdentity.put("id", "real");
            realIdentity.put("value", "real");
            realIdentity.put("label", "真实身份");
            realIdentity.put("description", "使用真实姓名发帖");
            realIdentity.put("type", "real");
            identities.add(realIdentity);
            
            // 添加社区身份选项
            Map<String, Object> communityIdentity = new HashMap<>();
            communityIdentity.put("id", "community");
            communityIdentity.put("value", "community");
            communityIdentity.put("label", "社区身份");
            communityIdentity.put("description", "使用社区昵称发帖");
            communityIdentity.put("type", "community");
            identities.add(communityIdentity);
            
            return Result.success(identities);
        } catch (Exception e) {
            log.error("获取可用身份类型失败", e);
            return Result.error("获取身份类型失败");
        }
    }

    @Override
    public Result<List<CommunityUserProfile>> getUserProfiles(Long userId) {
        try {
            List<CommunityUserProfile> profiles = communityUserProfileMapper.selectActiveProfilesByUserId(userId);
            return Result.success(profiles);
        } catch (Exception e) {
            log.error("获取用户社区身份失败", e);
            return Result.error("获取用户社区身份失败");
        }
    }

    @Override
    public Result<CommunityUserProfile> getDefaultProfile(Long userId) {
        try {
            CommunityUserProfile profile = communityUserProfileMapper.selectDefaultProfileByUserId(userId);
            return Result.success(profile);
        } catch (Exception e) {
            log.error("获取默认社区身份失败", e);
            return Result.error("获取默认社区身份失败");
        }
    }

    @Override
    @Transactional
    public Result<CommunityUserProfile> createProfile(Long userId, CommunityUserProfile profile) {
        try {
            // 验证昵称是否已存在
            if (communityUserProfileMapper.existsByNickname(userId, profile.getCommunityNickname(), null)) {
                return Result.error("昵称已存在");
            }

            // 设置基本信息
            profile.setUserId(userId);
            profile.setCreatedAt(LocalDateTime.now());
            profile.setUpdatedAt(LocalDateTime.now());

            // 如果是第一个身份，设置为默认身份
            List<CommunityUserProfile> existingProfiles = communityUserProfileMapper.selectActiveProfilesByUserId(userId);
            if (existingProfiles.isEmpty()) {
                profile.setIsDefault(true);
            }

            // 如果设置为默认身份，先清除其他默认身份
            if (Boolean.TRUE.equals(profile.getIsDefault())) {
                communityUserProfileMapper.clearDefaultStatus(userId);
            }

            communityUserProfileMapper.insert(profile);
            return Result.success(profile);
        } catch (Exception e) {
            log.error("创建社区身份失败", e);
            return Result.error("创建社区身份失败");
        }
    }

    @Override
    @Transactional
    public Result<CommunityUserProfile> updateProfile(Long userId, Long profileId, CommunityUserProfile profile) {
        try {
            // 验证身份是否属于当前用户
            CommunityUserProfile existingProfile = communityUserProfileMapper.selectByUserIdAndProfileId(userId, profileId);
            if (existingProfile == null) {
                return Result.error("身份不存在或无权限");
            }

            // 验证昵称是否已存在（排除当前身份）
            if (communityUserProfileMapper.existsByNickname(userId, profile.getCommunityNickname(), profileId)) {
                return Result.error("昵称已存在");
            }

            // 更新基本信息
            existingProfile.setCommunityNickname(profile.getCommunityNickname());
            existingProfile.setCommunityAvatar(profile.getCommunityAvatar());
            existingProfile.setBio(profile.getBio());
            existingProfile.setPersonalityTags(profile.getPersonalityTags());
            existingProfile.setBackgroundColor(profile.getBackgroundColor());
            existingProfile.setUpdatedAt(LocalDateTime.now());

            // 如果设置为默认身份，先清除其他默认身份
            if (Boolean.TRUE.equals(profile.getIsDefault())) {
                communityUserProfileMapper.clearDefaultStatus(userId);
                existingProfile.setIsDefault(true);
            }

            communityUserProfileMapper.updateById(existingProfile);
            return Result.success(existingProfile);
        } catch (Exception e) {
            log.error("更新社区身份失败", e);
            return Result.error("更新社区身份失败");
        }
    }

    @Override
    @Transactional
    public Result<Void> deleteProfile(Long userId, Long profileId) {
        try {
            // 验证身份是否属于当前用户
            CommunityUserProfile profile = communityUserProfileMapper.selectByUserIdAndProfileId(userId, profileId);
            if (profile == null) {
                return Result.error("身份不存在或无权限");
            }

            // 不能删除默认身份，除非只有一个身份
            List<CommunityUserProfile> profiles = communityUserProfileMapper.selectActiveProfilesByUserId(userId);
            if (Boolean.TRUE.equals(profile.getIsDefault()) && profiles.size() > 1) {
                return Result.error("请先设置其他身份为默认身份");
            }

            // 删除身份
            communityUserProfileMapper.deleteById(profileId);
            return Result.success();
        } catch (Exception e) {
            log.error("删除社区身份失败", e);
            return Result.error("删除社区身份失败");
        }
    }

    @Override
    @Transactional
    public Result<Void> setDefaultProfile(Long userId, Long profileId) {
        try {
            // 验证身份是否属于当前用户
            CommunityUserProfile profile = communityUserProfileMapper.selectByUserIdAndProfileId(userId, profileId);
            if (profile == null) {
                return Result.error("身份不存在或无权限");
            }

            // 清除其他默认身份
            communityUserProfileMapper.clearDefaultStatus(userId);

            // 设置当前身份为默认
            communityUserProfileMapper.setDefaultProfile(profileId, userId);

            return Result.success();
        } catch (Exception e) {
            log.error("设置默认身份失败", e);
            return Result.error("设置默认身份失败");
        }
    }

    @Override
    public Result<CommunityUserProfile> getProfileDetail(Long userId, Long profileId) {
        try {
            CommunityUserProfile profile = communityUserProfileMapper.selectByUserIdAndProfileId(userId, profileId);
            if (profile == null) {
                return Result.error("身份不存在或无权限");
            }
            return Result.success(profile);
        } catch (Exception e) {
            log.error("获取身份详情失败", e);
            return Result.error("获取身份详情失败");
        }
    }

    @Override
    public Result<Boolean> validateNickname(Long userId, String nickname, Long excludeProfileId) {
        try {
            boolean exists = communityUserProfileMapper.existsByNickname(userId, nickname, excludeProfileId);
            return Result.success(!exists);
        } catch (Exception e) {
            log.error("验证昵称失败", e);
            return Result.error("验证昵称失败");
        }
    }

    @Override
    public Result<String> uploadAvatar(Long userId, Long profileId, MultipartFile file) {
        try {
            // 验证身份是否属于当前用户
            CommunityUserProfile profile = communityUserProfileMapper.selectByUserIdAndProfileId(userId, profileId);
            if (profile == null) {
                return Result.error("身份不存在或无权限");
            }

            // TODO: 实现文件上传逻辑
            // 这里应该调用文件上传服务
            String avatarUrl = "http://example.com/avatar.jpg"; // 临时示例

            // 更新头像
            profile.setCommunityAvatar(avatarUrl);
            profile.setUpdatedAt(LocalDateTime.now());
            communityUserProfileMapper.updateById(profile);

            return Result.success(avatarUrl);
        } catch (Exception e) {
            log.error("上传头像失败", e);
            return Result.error("上传头像失败");
        }
    }

    @Override
    public Result<Object> getProfileStats(Long userId) {
        try {
            List<CommunityUserProfile> profiles = communityUserProfileMapper.selectActiveProfilesByUserId(userId);

            Map<String, Object> stats = new HashMap<>();
            stats.put("totalProfiles", profiles.size());
            stats.put("profiles", profiles);

            return Result.success(stats);
        } catch (Exception e) {
            log.error("获取身份统计失败", e);
            return Result.error("获取身份统计失败");
        }
    }

    @Override
    @Transactional
    public Result<Void> setProfileActive(Long userId, Long profileId, Boolean isActive) {
        try {
            // 验证身份是否属于当前用户
            CommunityUserProfile profile = communityUserProfileMapper.selectByUserIdAndProfileId(userId, profileId);
            if (profile == null) {
                return Result.error("身份不存在或无权限");
            }

            // 更新激活状态
            communityUserProfileMapper.updateActiveStatus(profileId, userId, isActive);

            return Result.success();
        } catch (Exception e) {
            log.error("设置身份激活状态失败", e);
            return Result.error("设置身份激活状态失败");
        }
    }

    @Override
    public Result<CommunityUserProfile> getPublicProfile(Long profileId) {
        try {
            CommunityUserProfile profile = communityUserProfileMapper.selectById(profileId);
            if (profile == null || !Boolean.TRUE.equals(profile.getIsActive())) {
                return Result.error("身份不存在");
            }
            return Result.success(profile);
        } catch (Exception e) {
            log.error("获取公开身份信息失败", e);
            return Result.error("获取公开身份信息失败");
        }
    }

    @Override
    public Result<List<CommunityUserProfile>> getBatchPublicProfiles(List<Long> profileIds) {
        try {
            QueryWrapper<CommunityUserProfile> wrapper = new QueryWrapper<>();
            wrapper.in("id", profileIds);
            wrapper.eq("is_active", true);

            List<CommunityUserProfile> profiles = communityUserProfileMapper.selectList(wrapper);
            return Result.success(profiles);
        } catch (Exception e) {
            log.error("批量获取公开身份信息失败", e);
            return Result.error("批量获取公开身份信息失败");
        }
    }

    @Override
    @Transactional
    public Result<CommunityUserProfile> createDefaultProfile(Long userId) {
        try {
            // 检查是否已有默认身份
            CommunityUserProfile existingDefault = communityUserProfileMapper.selectDefaultProfileByUserId(userId);
            if (existingDefault != null) {
                return Result.success(existingDefault);
            }

            // 创建默认身份
            CommunityUserProfile profile = new CommunityUserProfile();
            profile.setUserId(userId);
            profile.setCommunityNickname("用户" + userId);
            profile.setBio("这个人很懒，什么都没写");
            profile.setBackgroundColor("#409eff");
            profile.setIsDefault(true);
            profile.setIsActive(true);
            profile.setCreatedAt(LocalDateTime.now());
            profile.setUpdatedAt(LocalDateTime.now());

            communityUserProfileMapper.insert(profile);
            return Result.success(profile);
        } catch (Exception e) {
            log.error("创建默认身份失败", e);
            return Result.error("创建默认身份失败");
        }
    }

    @Override
    public Result<Object> searchProfiles(String keyword, Integer current, Integer size) {
        try {
            Page<CommunityUserProfile> page = new Page<>(current, size);
            QueryWrapper<CommunityUserProfile> wrapper = new QueryWrapper<>();
            wrapper.like("community_nickname", keyword);
            wrapper.eq("is_active", true);
            wrapper.orderByDesc("created_at");

            IPage<CommunityUserProfile> result = communityUserProfileMapper.selectPage(page, wrapper);
            return Result.success(result);
        } catch (Exception e) {
            log.error("搜索身份失败", e);
            return Result.error("搜索身份失败");
        }
    }

    @Override
    public Result<Object> getHotProfiles(Integer current, Integer size) {
        try {
            Page<CommunityUserProfile> page = new Page<>(current, size);
            QueryWrapper<CommunityUserProfile> wrapper = new QueryWrapper<>();
            wrapper.eq("is_active", true);
            wrapper.orderByDesc("like_received_count");

            IPage<CommunityUserProfile> result = communityUserProfileMapper.selectPage(page, wrapper);
            return Result.success(result);
        } catch (Exception e) {
            log.error("获取热门身份失败", e);
            return Result.error("获取热门身份失败");
        }
    }

    @Override
    public Result<Object> getRecommendedProfiles(Long userId, Integer current, Integer size) {
        try {
            Page<CommunityUserProfile> page = new Page<>(current, size);
            QueryWrapper<CommunityUserProfile> wrapper = new QueryWrapper<>();
            wrapper.eq("is_active", true);
            wrapper.ne("user_id", userId);
            wrapper.orderByDesc("post_count");

            IPage<CommunityUserProfile> result = communityUserProfileMapper.selectPage(page, wrapper);
            return Result.success(result);
        } catch (Exception e) {
            log.error("获取推荐身份失败", e);
            return Result.error("获取推荐身份失败");
        }
    }

    @Override
    public Result<Object> getLatestProfiles(Integer current, Integer size) {
        try {
            Page<CommunityUserProfile> page = new Page<>(current, size);
            QueryWrapper<CommunityUserProfile> wrapper = new QueryWrapper<>();
            wrapper.eq("is_active", true);
            wrapper.orderByDesc("created_at");

            IPage<CommunityUserProfile> result = communityUserProfileMapper.selectPage(page, wrapper);
            return Result.success(result);
        } catch (Exception e) {
            log.error("获取最新身份失败", e);
            return Result.error("获取最新身份失败");
        }
    }

    @Override
    public Result<Object> getProfileDetailStats(Long profileId) {
        try {
            CommunityUserProfile profile = communityUserProfileMapper.selectProfileStats(profileId);
            if (profile == null) {
                return Result.error("身份不存在");
            }

            Map<String, Object> stats = new HashMap<>();
            stats.put("postCount", profile.getPostCount());
            stats.put("commentCount", profile.getCommentCount());
            stats.put("likeReceivedCount", profile.getLikeReceivedCount());

            return Result.success(stats);
        } catch (Exception e) {
            log.error("获取身份详细统计失败", e);
            return Result.error("获取身份详细统计失败");
        }
    }
}