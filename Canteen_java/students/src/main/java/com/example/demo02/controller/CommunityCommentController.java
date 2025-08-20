package com.example.demo02.controller;

import com.example.demo02.service.CommunityCommentService;
import com.example.demo02.utils.UserAuthUtil;
import com.entity.community.CommunityComment;
import com.result.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * Community Comment Controller
 */
@Slf4j
@RestController
@RequestMapping("/api/community/comments")
@Tag(name = "Community Comment Management", description = "Community comment related APIs")
public class CommunityCommentController {

    @Autowired
    private CommunityCommentService communityCommentService;

    @GetMapping("/post/{postId}")
    @Operation(summary = "Get comment list by post")
    public Result<Object> getCommentList(
            @Parameter(description = "Post ID") @PathVariable Long postId,
            @Parameter(description = "Current page") @RequestParam(defaultValue = "1") Integer current,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "10") Integer size) {
        return communityCommentService.getCommentList(postId, current, size);
    }

    @GetMapping("/post/{postId}/tree")
    @Operation(summary = "Get comment tree by post")
    public Result<Object> getCommentTree(
            @Parameter(description = "Post ID") @PathVariable Long postId) {
        return communityCommentService.getCommentTree(postId);
    }

    @PostMapping
    @Operation(summary = "Create comment")
    public Result<CommunityComment> createComment(
            @Parameter(description = "User ID") @RequestParam(required = false) Long userId,
            @RequestBody CommunityComment comment) {
    userId = userId != null ? userId : UserAuthUtil.getCurrentUserId();
        return communityCommentService.createComment(userId, comment);
    }

    @PostMapping("/withIdentity")
    @Operation(summary = "Create comment with identity")
    public Result<CommunityComment> createCommentWithIdentity(
            @Parameter(description = "User ID") @RequestParam(required = false) Long userId,
            @RequestBody CommunityComment comment) {
    userId = userId != null ? userId : UserAuthUtil.getCurrentUserId();
        return communityCommentService.createComment(userId, comment);
    }

    @DeleteMapping("/{commentId}")
    @Operation(summary = "Delete comment")
    public Result<Void> deleteComment(
            @Parameter(description = "User ID") @RequestParam(required = false) Long userId,
            @Parameter(description = "Comment ID") @PathVariable Long commentId) {
    userId = userId != null ? userId : UserAuthUtil.getCurrentUserId();
        return communityCommentService.deleteComment(userId, commentId);
    }

    @GetMapping("/{parentId}/children")
    @Operation(summary = "Get child comments")
    public Result<Object> getChildComments(
            @Parameter(description = "Parent comment ID") @PathVariable Long parentId,
            @Parameter(description = "Current page") @RequestParam(defaultValue = "1") Integer current,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "10") Integer size) {
        return communityCommentService.getChildComments(parentId, current, size);
    }

    @GetMapping("/user/replies")
    @Operation(summary = "Get user replies")
    public Result<Object> getUserReplies(
            @Parameter(description = "User ID") @RequestParam Long userId,
            @Parameter(description = "Current page") @RequestParam(defaultValue = "1") Integer current,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "10") Integer size) {
        return communityCommentService.getUserReplies(userId, current, size);
    }

    @GetMapping("/{commentId}")
    @Operation(summary = "Get comment detail")
    public Result<CommunityComment> getCommentDetail(
            @Parameter(description = "Comment ID") @PathVariable Long commentId) {
        return communityCommentService.getCommentDetail(commentId);
    }
}