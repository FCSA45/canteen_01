package com.example.demo02.controller;

import com.entity.community.CommunityPost;
import com.example.demo02.service.CommunityPostService;
import com.example.demo02.service.CommunityCommentService;
import com.result.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpServletRequest;
import com.example.demo02.utils.UserAuthUtil;
import java.util.List;

/**
 * Community Post Controller
 */
@Slf4j
@RestController
@RequestMapping("/api/community/posts")
@Tag(name = "Community Post Management", description = "Community post related APIs")
public class CommunityPostController {

    @Autowired
    private CommunityPostService communityPostService;

    @Autowired
    private CommunityCommentService communityCommentService;

    @GetMapping
    @Operation(summary = "Get post list")
    public Result<Object> getPostList(
            @Parameter(description = "Current page") @RequestParam(defaultValue = "1") Integer current,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "10") Integer size,
            @Parameter(description = "Category ID") @RequestParam(required = false) Long categoryId,
            @Parameter(description = "Order by") @RequestParam(defaultValue = "latest") String orderBy,
            @Parameter(description = "Keyword") @RequestParam(required = false) String keyword,
            HttpServletRequest request) {
        Long userId = null;
        try { userId = com.example.demo02.utils.UserAuthUtil.getCurrentUserIdSafely(); } catch (Exception ignore) {}
        return communityPostService.getPostList(current, size, categoryId, orderBy, keyword, userId);
    }

    @GetMapping("/{postId}")
    @Operation(summary = "Get post detail")
    public Result<CommunityPost> getPostDetail(
            @Parameter(description = "Post ID") @PathVariable Long postId,
            @Parameter(description = "User ID") @RequestParam(required = false) Long userId,
            HttpServletRequest request) {
        // 如果没有提供userId，尝试从JWT中解析当前登录用户
        if (userId == null) {
            try {
                userId = UserAuthUtil.getCurrentUserIdSafely();
            } catch (Exception ignore) {
                // 保持为null，即未登录场景
            }
        }
        return communityPostService.getPostDetail(postId, userId);
    }

    @PostMapping
    @Operation(summary = "Create post")
    public Result<CommunityPost> createPost(
            @Parameter(description = "User ID (optional)") @RequestParam(required = false) Long userId,
            @RequestBody CommunityPost post,
            HttpServletRequest request) {
        if (userId == null) {
            try {
                String authHeader = request.getHeader("Authorization");
                if (authHeader != null && authHeader.startsWith("Bearer ")) {
                    String token = authHeader.substring(7);
                    // 复用common模块JwtUtil，获取userId
                    Long uid = com.utils.JwtUtil.getUserId(token);
                    if (uid != null) {
                        userId = uid;
                    }
                }
            } catch (Exception e) {
                log.warn("解析用户ID失败: {}", e.getMessage());
            }
        }
        if (userId == null) {
            return Result.error("未获取到用户信息");
        }
        return communityPostService.createPost(userId, post);
    }

    @PutMapping("/{postId}")
    @Operation(summary = "Update post")
    public Result<CommunityPost> updatePost(
            @Parameter(description = "User ID") @RequestParam Long userId,
            @Parameter(description = "Post ID") @PathVariable Long postId,
            @RequestBody CommunityPost post) {
        return communityPostService.updatePost(userId, postId, post);
    }

    @DeleteMapping("/{postId}")
    @Operation(summary = "Delete post")
    public Result<Void> deletePost(
            @Parameter(description = "User ID") @RequestParam Long userId,
            @Parameter(description = "Post ID") @PathVariable Long postId) {
        return communityPostService.deletePost(userId, postId);
    }

    @GetMapping("/hot")
    @Operation(summary = "Get hot posts")
    public Result<Object> getHotPosts(
            @Parameter(description = "Current page") @RequestParam(defaultValue = "1") Integer current,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "10") Integer size) {
        return communityPostService.getHotPosts(current, size);
    }

    @GetMapping("/top")
    @Operation(summary = "Get top posts")
    public Result<Object> getTopPosts(
            @Parameter(description = "Current page") @RequestParam(defaultValue = "1") Integer current,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "10") Integer size) {
        return communityPostService.getTopPosts(current, size);
    }

    @GetMapping("/essence")
    @Operation(summary = "Get essence posts")
    public Result<Object> getEssencePosts(
            @Parameter(description = "Current page") @RequestParam(defaultValue = "1") Integer current,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "10") Integer size) {
        return communityPostService.getEssencePosts(current, size);
    }

    @GetMapping("/search")
    @Operation(summary = "Search posts")
    public Result<Object> searchPosts(
            @Parameter(description = "Keyword") @RequestParam String keyword,
            @Parameter(description = "Current page") @RequestParam(defaultValue = "1") Integer current,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "10") Integer size,
            @Parameter(description = "Order by: relevance/latest/hot") @RequestParam(required = false) String orderBy,
            HttpServletRequest request) {
        Long userId = null;
        try { userId = com.example.demo02.utils.UserAuthUtil.getCurrentUserIdSafely(); } catch (Exception ignore) {}
        return communityPostService.searchPosts(keyword, current, size, orderBy, userId);
    }

    @GetMapping("/user")
    @Operation(summary = "Get user posts")
    public Result<Object> getUserPosts(
            @Parameter(description = "User ID") @RequestParam Long userId,
            @Parameter(description = "Current page") @RequestParam(defaultValue = "1") Integer current,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "10") Integer size) {
        return communityPostService.getUserPosts(userId, current, size);
    }

    @PostMapping("/{postId}/view")
    @Operation(summary = "Increment post view count")
    public Result<Void> incrementPostView(
            @Parameter(description = "Post ID") @PathVariable Long postId) {
        return communityPostService.incrementPostView(postId);
    }

    @PostMapping("/upload/images")
    @Operation(summary = "Upload post images")
    public Result<List<String>> uploadImages(
            @Parameter(description = "Image files") @RequestParam("files") MultipartFile[] files) {
        return communityPostService.uploadImages(files);
    }

    @GetMapping("/user/collected")
    @Operation(summary = "Get user collected posts")
    public Result<Object> getUserCollectedPosts(
            @Parameter(description = "User ID") @RequestParam Long userId,
            @Parameter(description = "Current page") @RequestParam(defaultValue = "1") Integer current,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "10") Integer size) {
        return communityPostService.getUserCollectedPosts(userId, current, size);
    }

    @GetMapping("/category/{categoryId}")
    @Operation(summary = "Get posts by category")
    public Result<Object> getPostsByCategory(
            @Parameter(description = "Category ID") @PathVariable Long categoryId,
            @Parameter(description = "Current page") @RequestParam(defaultValue = "1") Integer current,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "10") Integer size) {
        return communityPostService.getPostsByCategory(categoryId, current, size);
    }

    // ==================== 评论相关接口 ====================

    @GetMapping("/{postId}/comments")
    @Operation(summary = "Get comment list by post")
    public Result<Object> getCommentList(
            @Parameter(description = "Post ID") @PathVariable Long postId,
            @Parameter(description = "Current page") @RequestParam(defaultValue = "1") Integer current,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "10") Integer size) {
        return communityCommentService.getCommentList(postId, current, size);
    }

    @GetMapping("/{postId}/comments/tree")
    @Operation(summary = "Get comment tree by post")
    public Result<Object> getCommentTree(
            @Parameter(description = "Post ID") @PathVariable Long postId) {
        return communityCommentService.getCommentTree(postId);
    }
}