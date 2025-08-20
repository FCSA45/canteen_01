package com.example.demo02.controller;

import com.example.demo02.service.CommunityUserProfileService;
import com.example.demo02.utils.UserAuthUtil;
import com.entity.community.CommunityUserProfile;
import com.result.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.bind.annotation.RequestMethod;

import java.util.List;

/**
 * Community User Profile Controller
 */
@Slf4j
@RestController
@RequestMapping("/api/community/profile")
@Tag(name = "Community User Profile Management", description = "Community user profile related APIs")
public class CommunityUserProfileController {

    @Autowired
    private CommunityUserProfileService communityUserProfileService;

    /**
     * 解析用户ID：优先使用请求参数，否则从JWT中获取当前登录用户ID
     */
    private Long resolveUserId(Long userId) {
        return userId != null ? userId : UserAuthUtil.getCurrentUserId();
    }

    @GetMapping("/identities")
    @Operation(summary = "Get all available community identity types")
    public Result<List<Object>> getAvailableIdentities() {
        return communityUserProfileService.getAvailableIdentities();
    }

    @GetMapping("/options")
    @Operation(summary = "Get community identity options for posting")
    public Result<List<Object>> getCommunityIdentityOptions() {
        return communityUserProfileService.getAvailableIdentities();
    }

    @GetMapping("/list")
    @Operation(summary = "Get all user community profiles")
    public Result<List<CommunityUserProfile>> getUserProfiles(
            @Parameter(description = "User ID") @RequestParam(required = false) Long userId) {
        Long uid = resolveUserId(userId);
        return communityUserProfileService.getUserProfiles(uid);
    }

    @GetMapping("/default")
    @Operation(summary = "Get user default community profile")
    public Result<CommunityUserProfile> getDefaultProfile(
            @Parameter(description = "User ID") @RequestParam(required = false) Long userId) {
        Long uid = resolveUserId(userId);
        return communityUserProfileService.getDefaultProfile(uid);
    }

    @PostMapping("/create")
    @Operation(summary = "Create new community profile")
    public Result<CommunityUserProfile> createProfile(
            @Parameter(description = "User ID") @RequestParam(required = false) Long userId,
            @RequestBody CommunityUserProfile profile) {
        Long uid = resolveUserId(userId);
        return communityUserProfileService.createProfile(uid, profile);
    }

    @PutMapping("/update/{profileId}")
    @Operation(summary = "Update community profile")
    public Result<CommunityUserProfile> updateProfile(
            @Parameter(description = "User ID") @RequestParam(required = false) Long userId,
            @Parameter(description = "Profile ID") @PathVariable Long profileId,
            @RequestBody CommunityUserProfile profile) {
        Long uid = resolveUserId(userId);
        return communityUserProfileService.updateProfile(uid, profileId, profile);
    }

    @DeleteMapping("/delete/{profileId}")
    @Operation(summary = "Delete community profile")
    public Result<Void> deleteProfile(
            @Parameter(description = "User ID") @RequestParam(required = false) Long userId,
            @Parameter(description = "Profile ID") @PathVariable Long profileId) {
        Long uid = resolveUserId(userId);
        return communityUserProfileService.deleteProfile(uid, profileId);
    }

    @RequestMapping(value = "/setDefault/{profileId}", method = {RequestMethod.PUT, RequestMethod.POST})
    @Operation(summary = "Set default profile")
    public Result<Void> setDefaultProfile(
            @Parameter(description = "User ID") @RequestParam(required = false) Long userId,
            @Parameter(description = "Profile ID") @PathVariable Long profileId) {
        Long uid = resolveUserId(userId);
        return communityUserProfileService.setDefaultProfile(uid, profileId);
    }

    @GetMapping("/detail/{profileId}")
    @Operation(summary = "Get profile detail")
    public Result<CommunityUserProfile> getProfileDetail(
            @Parameter(description = "User ID") @RequestParam(required = false) Long userId,
            @Parameter(description = "Profile ID") @PathVariable Long profileId) {
        Long uid = resolveUserId(userId);
        return communityUserProfileService.getProfileDetail(uid, profileId);
    }

    @GetMapping("/checkNickname")
    @Operation(summary = "Validate nickname availability")
    public Result<Boolean> validateNickname(
            @Parameter(description = "User ID") @RequestParam(required = false) Long userId,
            @Parameter(description = "Nickname") @RequestParam String nickname,
            @Parameter(description = "Exclude profile ID") @RequestParam(required = false) Long excludeProfileId) {
        Long uid = resolveUserId(userId);
        return communityUserProfileService.validateNickname(uid, nickname, excludeProfileId);
    }

    @PostMapping("/uploadAvatar/{profileId}")
    @Operation(summary = "Upload profile avatar")
    public Result<String> uploadAvatar(
            @Parameter(description = "User ID") @RequestParam(required = false) Long userId,
            @Parameter(description = "Profile ID") @PathVariable Long profileId,
            @Parameter(description = "Avatar file") @RequestParam("file") MultipartFile file) {
        Long uid = resolveUserId(userId);
        return communityUserProfileService.uploadAvatar(uid, profileId, file);
    }

    @GetMapping("/stats")
    @Operation(summary = "Get profile statistics")
    public Result<Object> getProfileStats(
            @Parameter(description = "User ID") @RequestParam(required = false) Long userId) {
        Long uid = resolveUserId(userId);
        return communityUserProfileService.getProfileStats(uid);
    }

    @RequestMapping(value = "/setActive/{profileId}", method = {RequestMethod.PUT, RequestMethod.POST})
    @Operation(summary = "Set profile active status")
    public Result<Void> setProfileActive(
            @Parameter(description = "User ID") @RequestParam(required = false) Long userId,
            @Parameter(description = "Profile ID") @PathVariable Long profileId,
            @Parameter(description = "Is active") @RequestParam(name = "isActive", required = false) Boolean isActive,
            @Parameter(description = "Active (alias)") @RequestParam(name = "active", required = false) Boolean activeAlias) {
        Long uid = resolveUserId(userId);
        Boolean flag = activeAlias != null ? activeAlias : isActive;
        return communityUserProfileService.setProfileActive(uid, profileId, flag);
    }

    @GetMapping("/public/{profileId}")
    @Operation(summary = "Get public profile information")
    public Result<CommunityUserProfile> getPublicProfile(
            @Parameter(description = "Profile ID") @PathVariable Long profileId) {
        return communityUserProfileService.getPublicProfile(profileId);
    }

    @PostMapping("/public/batch")
    @Operation(summary = "Batch get public profile information")
    public Result<List<CommunityUserProfile>> getBatchPublicProfiles(
            @Parameter(description = "Profile ID list") @RequestBody List<Long> profileIds) {
        return communityUserProfileService.getBatchPublicProfiles(profileIds);
    }

    // 兼容API: GET /api/community/profile/{profileId}
    @GetMapping("/{profileId}")
    @Operation(summary = "Get profile by id (public)")
    public Result<CommunityUserProfile> getProfileByIdCompat(
            @Parameter(description = "Profile ID") @PathVariable Long profileId) {
        return communityUserProfileService.getPublicProfile(profileId);
    }

    // 兼容API: POST /api/community/profile/batch
    @PostMapping("/batch")
    @Operation(summary = "Batch get profiles by ids (public)")
    public Result<List<CommunityUserProfile>> getProfilesByIdsCompat(
            @Parameter(description = "Profile ID list") @RequestBody List<Long> profileIds) {
        return communityUserProfileService.getBatchPublicProfiles(profileIds);
    }

    @PostMapping("/createDefault")
    @Operation(summary = "Create default profile")
    public Result<CommunityUserProfile> createDefaultProfile(
            @Parameter(description = "User ID") @RequestParam(required = false) Long userId,
            @Parameter(description = "Username (optional)") @RequestParam(required = false) String username) {
        Long uid = resolveUserId(userId);
        return communityUserProfileService.createDefaultProfile(uid);
    }

    @GetMapping("/search")
    @Operation(summary = "Search profiles")
    public Result<Object> searchProfiles(
            @Parameter(description = "Keyword") @RequestParam String keyword,
            @Parameter(description = "Current page") @RequestParam(defaultValue = "1") Integer current,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "10") Integer size) {
        return communityUserProfileService.searchProfiles(keyword, current, size);
    }

    @GetMapping("/hot")
    @Operation(summary = "Get hot profiles")
    public Result<Object> getHotProfiles(
            @Parameter(description = "Current page") @RequestParam(required = false, defaultValue = "1") Integer current,
            @Parameter(description = "Page size") @RequestParam(required = false, defaultValue = "10") Integer size,
            @Parameter(description = "Limit (alias of size)") @RequestParam(required = false) Integer limit) {
        int pageSize = (limit != null) ? limit : size;
        return communityUserProfileService.getHotProfiles(current, pageSize);
    }

    @GetMapping("/recommended")
    @Operation(summary = "Get recommended profiles")
    public Result<Object> getRecommendedProfiles(
            @Parameter(description = "User ID") @RequestParam(required = false) Long userId,
            @Parameter(description = "Current page") @RequestParam(required = false, defaultValue = "1") Integer current,
            @Parameter(description = "Page size") @RequestParam(required = false, defaultValue = "10") Integer size,
            @Parameter(description = "Limit (alias of size)") @RequestParam(required = false) Integer limit) {
        Long uid = resolveUserId(userId);
        int pageSize = (limit != null) ? limit : size;
        return communityUserProfileService.getRecommendedProfiles(uid, current, pageSize);
    }

    @GetMapping("/latest")
    @Operation(summary = "Get latest profiles")
    public Result<Object> getLatestProfiles(
            @Parameter(description = "Current page") @RequestParam(required = false, defaultValue = "1") Integer current,
            @Parameter(description = "Page size") @RequestParam(required = false, defaultValue = "10") Integer size,
            @Parameter(description = "Limit (alias of size)") @RequestParam(required = false) Integer limit) {
        int pageSize = (limit != null) ? limit : size;
        return communityUserProfileService.getLatestProfiles(current, pageSize);
    }

    @GetMapping("/detail/{profileId}/stats")
    @Operation(summary = "Get profile detailed statistics")
    public Result<Object> getProfileDetailStats(
            @Parameter(description = "Profile ID") @PathVariable Long profileId) {
        return communityUserProfileService.getProfileDetailStats(profileId);
    }
}