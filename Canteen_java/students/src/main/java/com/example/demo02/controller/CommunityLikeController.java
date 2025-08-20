package com.example.demo02.controller;

import com.example.demo02.service.CommunityLikeService;
import com.example.demo02.utils.UserAuthUtil;
import com.result.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Community Like Controller
 */
@Slf4j
@RestController
@RequestMapping("/api/community")
@Tag(name = "Community Like Management", description = "Community like related APIs")
public class CommunityLikeController {

    @Autowired
    private CommunityLikeService communityLikeService;

    @PostMapping("/posts/{postId}/like")
    @Operation(summary = "Toggle post like status")
    public Result<Object> togglePostLike(
            @Parameter(description = "User ID") @RequestParam(required = false) Long userId,
            @Parameter(description = "Post ID") @PathVariable Long postId) {
        userId = resolveUserId(userId);
        return communityLikeService.togglePostLike(userId, postId);
    }

    @PostMapping("/comments/{commentId}/like")
    @Operation(summary = "Toggle comment like status")
    public Result<Object> toggleCommentLike(
            @Parameter(description = "User ID") @RequestParam(required = false) Long userId,
            @Parameter(description = "Comment ID") @PathVariable Long commentId) {
        userId = resolveUserId(userId);
        return communityLikeService.toggleCommentLike(userId, commentId);
    }

    @GetMapping("/posts/user/liked")
    @Operation(summary = "Get user liked posts")
    public Result<Object> getUserLikedPosts(
            @Parameter(description = "User ID") @RequestParam(required = false) Long userId,
            @Parameter(description = "Current page") @RequestParam(defaultValue = "1") Integer current,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "10") Integer size) {
        userId = resolveUserId(userId);
        return communityLikeService.getUserLikedPosts(userId, current, size);
    }

    @PostMapping("/likes/batch")
    @Operation(summary = "Get batch like status")
    public Result<Object> getBatchLikeStatus(
            @Parameter(description = "User ID") @RequestParam(required = false) Long userId,
            @Parameter(description = "Target type") @RequestParam String targetType,
            @Parameter(description = "Target ID list") @RequestBody List<Long> targetIds) {
        userId = resolveUserId(userId);
        return communityLikeService.getBatchLikeStatus(userId, targetType, targetIds);
    }

    @GetMapping("/likes/check")
    @Operation(summary = "Check user like status")
    public Result<Boolean> checkUserLike(
            @Parameter(description = "User ID") @RequestParam(required = false) Long userId,
            @Parameter(description = "Target type") @RequestParam String targetType,
            @Parameter(description = "Target ID") @RequestParam Long targetId) {
        userId = resolveUserId(userId);
        return communityLikeService.checkUserLike(userId, targetType, targetId);
    }

    @GetMapping("/likes/count")
    @Operation(summary = "Get like count")
    public Result<Integer> getLikeCount(
            @Parameter(description = "Target type") @RequestParam String targetType,
            @Parameter(description = "Target ID") @RequestParam Long targetId) {
        return communityLikeService.getLikeCount(targetType, targetId);
    }

    /**
     * 统一解析用户ID：优先使用请求参数，否则从JWT中解析当前登录用户
     */
    private Long resolveUserId(Long userId) {
        return userId != null ? userId : UserAuthUtil.getCurrentUserId();
    }
}