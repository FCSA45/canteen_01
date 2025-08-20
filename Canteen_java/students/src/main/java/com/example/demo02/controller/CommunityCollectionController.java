package com.example.demo02.controller;

import com.example.demo02.service.CommunityCollectionService;
import com.example.demo02.utils.UserAuthUtil;
import com.result.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 社区收藏控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/community")
@Tag(name = "社区收藏管理", description = "社区收藏相关API")
public class CommunityCollectionController {

    @Autowired
    private CommunityCollectionService communityCollectionService;

    @PostMapping("/posts/{postId}/collect")
    @Operation(summary = "切换帖子收藏状态")
    public Result<Object> togglePostCollection(
            @Parameter(description = "用户ID") @RequestParam(required = false) Long userId,
            @Parameter(description = "帖子ID") @PathVariable Long postId) {
        userId = resolveUserId(userId);
        return communityCollectionService.togglePostCollection(userId, postId);
    }

    @GetMapping("/collections/posts")
    @Operation(summary = "获取用户收藏的帖子")
    public Result<Object> getUserCollectedPosts(
            @Parameter(description = "用户ID") @RequestParam(required = false) Long userId,
            @Parameter(description = "当前页") @RequestParam(defaultValue = "1") Integer current,
            @Parameter(description = "页大小") @RequestParam(defaultValue = "10") Integer size) {
        userId = resolveUserId(userId);
        return communityCollectionService.getUserCollectedPosts(userId, current, size);
    }

    @GetMapping("/collections/check")
    @Operation(summary = "检查用户是否已收藏")
    public Result<Boolean> checkUserCollection(
            @Parameter(description = "用户ID") @RequestParam(required = false) Long userId,
            @Parameter(description = "帖子ID") @RequestParam Long postId) {
        userId = resolveUserId(userId);
        return communityCollectionService.checkUserCollection(userId, postId);
    }

    @GetMapping("/collections/count")
    @Operation(summary = "获取帖子的收藏数")
    public Result<Integer> getCollectionCount(
            @Parameter(description = "帖子ID") @RequestParam Long postId) {
        return communityCollectionService.getCollectionCount(postId);
    }

    @GetMapping("/collections/folders")
    @Operation(summary = "获取用户收藏夹列表")
    public Result<Object> getUserFolders(
            @Parameter(description = "用户ID") @RequestParam(required = false) Long userId) {
        userId = resolveUserId(userId);
        return communityCollectionService.getUserFolders(userId);
    }

    /**
     * 统一解析用户ID：优先使用请求参数，否则从JWT中解析当前登录用户
     */
    private Long resolveUserId(Long userId) {
        return userId != null ? userId : UserAuthUtil.getCurrentUserId();
    }
}