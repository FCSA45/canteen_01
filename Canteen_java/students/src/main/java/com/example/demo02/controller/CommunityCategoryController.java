package com.example.demo02.controller;

import com.example.demo02.service.CommunityCategoryService;
import com.entity.community.CommunityCategory;
import com.result.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Community Category Controller
 */
@Slf4j
@RestController
@RequestMapping("/api/community/categories")
@Tag(name = "Community Category Management", description = "Community category related APIs")
public class CommunityCategoryController {

    @Autowired
    private CommunityCategoryService communityCategoryService;

    @GetMapping
    @Operation(summary = "Get all categories")
    public Result<List<CommunityCategory>> getAllCategories() {
        return communityCategoryService.getAllCategories();
    }

    @GetMapping("/hot")
    @Operation(summary = "Get hot categories")
    public Result<List<CommunityCategory>> getHotCategories(
            @Parameter(description = "Limit count") @RequestParam(defaultValue = "10") Integer limit) {
        return communityCategoryService.getHotCategories(limit);
    }

    @GetMapping("/{categoryId}/stats")
    @Operation(summary = "Get category statistics")
    public Result<Object> getCategoryStats(
            @Parameter(description = "Category ID") @PathVariable Long categoryId) {
        return communityCategoryService.getCategoryStats(categoryId);
    }

    @GetMapping("/{categoryId}")
    @Operation(summary = "Get category by ID")
    public Result<CommunityCategory> getCategoryById(
            @Parameter(description = "Category ID") @PathVariable Long categoryId) {
        return communityCategoryService.getCategoryById(categoryId);
    }
}