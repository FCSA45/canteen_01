package com.example.demo01.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.demo01.pojo.Suggestions;
import com.example.demo01.service.SuggestionsService;
import com.example.demo01.utils.ApiResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;
import java.util.List;
import java.util.Map;

/**
 * 建议管理控制器
 * 
 * @author AI Assistant
 * @since 2024-12-19
 */
@Slf4j
@RestController
@RequestMapping("/api/admin/suggestions")
@Tag(name = "建议管理", description = "建议管理相关接口")
public class SuggestionsController {

    @Autowired
    private SuggestionsService suggestionsService;
    private  String age;

    // ==================== 基础CRUD操作 ====================

    @GetMapping("/list")
    @Operation(summary = "分页查询建议列表", description = "分页查询建议列表")
    public ApiResult<IPage<Suggestions>> getSuggestionsPage(
            @Parameter(description = "当前页码", example = "1") @RequestParam(defaultValue = "1") Integer current,
            @Parameter(description = "每页大小", example = "10") @RequestParam(defaultValue = "10") Integer size,
            @Parameter(description = "查询参数") @RequestParam Map<String, Object> params) {
        
        try {
            log.info("分页查询建议列表，current: {}, size: {}, params: {}", current, size, params);
            IPage<Suggestions> result = suggestionsService.getSuggestionsPage(current, size, params);
            return ApiResult.success(result, "查询成功");
        } catch (Exception e) {
            log.error("查询建议列表失败", e);
            return ApiResult.error("查询失败：" + e.getMessage());
        }
    }

    @GetMapping("/{suggestionId}")
    @Operation(summary = "查询建议详情", description = "根据ID查询建议详细信息")
    public ApiResult<Suggestions> getSuggestionById(
            @Parameter(description = "建议ID") @PathVariable @NotNull Long suggestionId) {
        
        try {
            log.info("查询建议详情，suggestionId: {}", suggestionId);
            Suggestions result = suggestionsService.getSuggestionById(suggestionId);
            if (result == null) {
                return ApiResult.error("建议不存在");
            }
            return ApiResult.success(result, "查询成功");
        } catch (Exception e) {
            log.error("查询建议详情失败", e);
            return ApiResult.error("查询失败：" + e.getMessage());
        }
    }

    @PostMapping
    @Operation(summary = "创建建议", description = "创建新的建议")
    public ApiResult<Void> createSuggestion(
            @Parameter(description = "建议对象") @RequestBody @Valid Suggestions suggestion) {
        
        try {
            log.info("创建建议，title: {}, userId: {}", suggestion.getTitle(), suggestion.getUserId());
            Boolean result = suggestionsService.createSuggestion(suggestion);
            if (result) {
                return ApiResult.success(null, "创建成功");
            } else {
                return ApiResult.error("创建失败");
            }
        } catch (Exception e) {
            log.error("创建建议失败", e);
            return ApiResult.error("创建失败：" + e.getMessage());
        }
    }

    @PutMapping("/{suggestionId}")
    @Operation(summary = "更新建议", description = "更新指定建议信息")
    public ApiResult<Void> updateSuggestion(
            @Parameter(description = "建议ID") @PathVariable @NotNull Long suggestionId,
            @Parameter(description = "建议对象") @RequestBody @Valid Suggestions suggestion) {
        
        try {
            log.info("更新建议，suggestionId: {}", suggestionId);
            Boolean result = suggestionsService.updateSuggestion(suggestionId, suggestion);
            if (result) {
                return ApiResult.success(null, "更新成功");
            } else {
                return ApiResult.error("更新失败");
            }
        } catch (Exception e) {
            log.error("更新建议失败", e);
            return ApiResult.error("更新失败：" + e.getMessage());
        }
    }

    @DeleteMapping("/{suggestionId}")
    @Operation(summary = "删除建议", description = "删除指定建议")
    public ApiResult<Void> deleteSuggestion(
            @Parameter(description = "建议ID") @PathVariable @NotNull Long suggestionId) {
        
        try {
            log.info("删除建议，suggestionId: {}", suggestionId);
            Boolean result = suggestionsService.deleteSuggestion(suggestionId);
            if (result) {
                return ApiResult.success(null, "删除成功");
            } else {
                return ApiResult.error("删除失败");
            }
        } catch (Exception e) {
            log.error("删除建议失败", e);
            return ApiResult.error("删除失败：" + e.getMessage());
        }
    }

    @DeleteMapping("/batch")
    @Operation(summary = "批量删除建议", description = "批量删除多个建议")
    public ApiResult<Void> batchDeleteSuggestions(
            @Parameter(description = "建议ID列表") @RequestParam @NotNull List<Long> suggestionIds) {
        
        try {
            log.info("批量删除建议，suggestionIds: {}", suggestionIds);
            Boolean result = suggestionsService.batchDeleteSuggestions(suggestionIds);
            if (result) {
                return ApiResult.success(null, "批量删除成功");
            } else {
                return ApiResult.error("批量删除失败");
            }
        } catch (Exception e) {
            log.error("批量删除建议失败", e);
            return ApiResult.error("批量删除失败：" + e.getMessage());
        }
    }

    // ==================== 状态管理 ====================

    @PutMapping("/{suggestionId}/status")
    @Operation(summary = "更新建议状态", description = "更新指定建议的状态")
    public ApiResult<Void> updateSuggestionStatus(
            @Parameter(description = "建议ID") @PathVariable @NotNull Long suggestionId,
            @Parameter(description = "状态和备注") @RequestBody Map<String, Object> requestData) {
        
        try {
            String status = (String) requestData.get("status");
            String remark = (String) requestData.getOrDefault("remark", "");
            // TODO: 从当前登录用户获取管理员ID，这里暂时使用默认值
            Long adminId = 1L; 
            
            log.info("更新建议状态，suggestionId: {}, status: {}, adminId: {}", suggestionId, status, adminId);
            Boolean result = suggestionsService.updateSuggestionStatus(suggestionId, status, remark, adminId);
            if (result) {
                return ApiResult.success(null, "状态更新成功");
            } else {
                return ApiResult.error("状态更新失败");
            }
        } catch (Exception e) {
            log.error("更新建议状态失败", e);
            return ApiResult.error("状态更新失败：" + e.getMessage());
        }
    }

    @PutMapping("/batch-status")
    @Operation(summary = "批量更新建议状态", description = "批量更新多个建议的状态")
    public ApiResult<Void> batchUpdateSuggestionStatus(
            @Parameter(description = "建议ID列表") @RequestParam @NotNull List<Long> suggestionIds,
            @Parameter(description = "状态") @RequestParam @NotBlank String status,
            @Parameter(description = "管理员ID") @RequestParam @NotNull Long adminId) {
        
        try {
            log.info("批量更新建议状态，suggestionIds: {}, status: {}, adminId: {}", suggestionIds, status, adminId);
            Boolean result = suggestionsService.batchUpdateSuggestionStatus(suggestionIds, status, adminId);
            if (result) {
                return ApiResult.success(null, "批量状态更新成功");
            } else {
                return ApiResult.error("批量状态更新失败");
            }
        } catch (Exception e) {
            log.error("批量更新建议状态失败", e);
            return ApiResult.error("批量状态更新失败：" + e.getMessage());
        }
    }

    @PostMapping("/{suggestionId}/process")
    @Operation(summary = "开始处理建议", description = "将建议状态改为处理中")
    public ApiResult<Void> startProcessingSuggestion(
            @Parameter(description = "建议ID") @PathVariable @NotNull Long suggestionId,
            @Parameter(description = "管理员ID") @RequestParam @NotNull Long adminId) {
        
        try {
            log.info("开始处理建议，suggestionId: {}, adminId: {}", suggestionId, adminId);
            Boolean result = suggestionsService.startProcessingSuggestion(suggestionId, adminId);
            if (result) {
                return ApiResult.success(null, "开始处理成功");
            } else {
                return ApiResult.error("开始处理失败");
            }
        } catch (Exception e) {
            log.error("开始处理建议失败", e);
            return ApiResult.error("开始处理失败：" + e.getMessage());
        }
    }

    @PostMapping("/{suggestionId}/resolve")
    @Operation(summary = "解决建议", description = "将建议标记为已解决")
    public ApiResult<Void> resolveSuggestion(
            @Parameter(description = "建议ID") @PathVariable @NotNull Long suggestionId,
            @Parameter(description = "管理员ID") @RequestParam @NotNull Long adminId,
            @Parameter(description = "回复内容") @RequestParam @NotBlank String reply) {
        
        try {
            log.info("解决建议，suggestionId: {}, adminId: {}", suggestionId, adminId);
            Boolean result = suggestionsService.resolveSuggestion(suggestionId, reply, adminId);
            if (result) {
                return ApiResult.success(null, "建议已解决");
            } else {
                return ApiResult.error("解决失败");
            }
        } catch (Exception e) {
            log.error("解决建议失败", e);
            return ApiResult.error("解决失败：" + e.getMessage());
        }
    }

    @PostMapping("/{suggestionId}/reject")
    @Operation(summary = "拒绝建议", description = "拒绝建议并说明原因")
    public ApiResult<Void> rejectSuggestion(
            @Parameter(description = "建议ID") @PathVariable @NotNull Long suggestionId,
            @Parameter(description = "管理员ID") @RequestParam @NotNull Long adminId,
            @Parameter(description = "拒绝原因") @RequestParam @NotBlank String reason) {
        
        try {
            log.info("拒绝建议，suggestionId: {}, adminId: {}", suggestionId, adminId);
            Boolean result = suggestionsService.rejectSuggestion(suggestionId, reason, adminId);
            if (result) {
                return ApiResult.success(null, "建议已拒绝");
            } else {
                return ApiResult.error("拒绝失败");
            }
        } catch (Exception e) {
            log.error("拒绝建议失败", e);
            return ApiResult.error("拒绝失败：" + e.getMessage());
        }
    }

    // ==================== 优先级管理 ====================

    @PutMapping("/{suggestionId}/priority")
    @Operation(summary = "设置建议优先级", description = "设置建议的优先级")
    public ApiResult<Void> setSuggestionPriority(
            @Parameter(description = "建议ID") @PathVariable @NotNull Long suggestionId,
            @Parameter(description = "优先级（1-低，2-中，3-高，4-紧急）") @RequestParam @NotNull Integer priority,
            @Parameter(description = "管理员ID") @RequestParam @NotNull Long adminId) {
        
        try {
            log.info("设置建议优先级，suggestionId: {}, priority: {}, adminId: {}", suggestionId, priority, adminId);
            Boolean result = suggestionsService.setSuggestionPriority(suggestionId, priority, adminId);
            if (result) {
                return ApiResult.success(null, "优先级设置成功");
            } else {
                return ApiResult.error("优先级设置失败");
            }
        } catch (Exception e) {
            log.error("设置建议优先级失败", e);
            return ApiResult.error("优先级设置失败：" + e.getMessage());
        }
    }

    @PutMapping("/batch-priority")
    @Operation(summary = "批量设置建议优先级", description = "批量设置多个建议的优先级")
    public ApiResult<Void> batchSetSuggestionPriority(
            @Parameter(description = "建议ID列表") @RequestParam @NotNull List<Long> suggestionIds,
            @Parameter(description = "优先级") @RequestParam @NotNull Integer priority,
            @Parameter(description = "管理员ID") @RequestParam @NotNull Long adminId) {
        
        try {
            log.info("批量设置建议优先级，suggestionIds: {}, priority: {}, adminId: {}", suggestionIds, priority, adminId);
            Boolean result = suggestionsService.batchSetSuggestionPriority(suggestionIds, priority, adminId);
            if (result) {
                return ApiResult.success(null, "批量优先级设置成功");
            } else {
                return ApiResult.error("批量优先级设置失败");
            }
        } catch (Exception e) {
            log.error("批量设置建议优先级失败", e);
            return ApiResult.error("批量优先级设置失败：" + e.getMessage());
        }
    }

    // ==================== 查询与搜索 ====================

    @GetMapping("/pending")
    @Operation(summary = "查询待处理建议", description = "分页查询待处理建议列表")
    public ApiResult<IPage<Suggestions>> getPendingSuggestions(
            @Parameter(description = "当前页码") @RequestParam(defaultValue = "1") Integer current,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") Integer size,
            @Parameter(description = "查询参数") @RequestParam Map<String, Object> params) {
        
        try {
            log.info("查询待处理建议，current: {}, size: {}", current, size);
            IPage<Suggestions> result = suggestionsService.getPendingSuggestionsPage(current, size, params);
            return ApiResult.success(result, "查询成功");
        } catch (Exception e) {
            log.error("查询待处理建议失败", e);
            return ApiResult.error("查询失败：" + e.getMessage());
        }
    }

    @GetMapping("/processing")
    @Operation(summary = "查询处理中建议", description = "分页查询处理中建议列表")
    public ApiResult<IPage<Suggestions>> getProcessingSuggestions(
            @Parameter(description = "当前页码") @RequestParam(defaultValue = "1") Integer current,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") Integer size,
            @Parameter(description = "查询参数") @RequestParam Map<String, Object> params) {
        
        try {
            log.info("查询处理中建议，current: {}, size: {}", current, size);
            IPage<Suggestions> result = suggestionsService.getProcessingSuggestionsPage(current, size, params);
            return ApiResult.success(result, "查询成功");
        } catch (Exception e) {
            log.error("查询处理中建议失败", e);
            return ApiResult.error("查询失败：" + e.getMessage());
        }
    }

    @GetMapping("/resolved")
    @Operation(summary = "查询已解决建议", description = "分页查询已解决建议列表")
    public ApiResult<IPage<Suggestions>> getResolvedSuggestions(
            @Parameter(description = "当前页码") @RequestParam(defaultValue = "1") Integer current,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") Integer size,
            @Parameter(description = "查询参数") @RequestParam Map<String, Object> params) {
        
        try {
            log.info("查询已解决建议，current: {}, size: {}", current, size);
            IPage<Suggestions> result = suggestionsService.getResolvedSuggestionsPage(current, size, params);
            return ApiResult.success(result, "查询成功");
        } catch (Exception e) {
            log.error("查询已解决建议失败", e);
            return ApiResult.error("查询失败：" + e.getMessage());
        }
    }

    @GetMapping("/by-type")
    @Operation(summary = "根据类型查询建议", description = "根据类型查询建议列表")
    public ApiResult<List<Suggestions>> getSuggestionsByType(
            @Parameter(description = "类型") @RequestParam @NotBlank String type,
            @Parameter(description = "状态") @RequestParam(required = false) String status,
            @Parameter(description = "限制数量") @RequestParam(defaultValue = "20") Integer limit) {
        
        try {
            log.info("根据类型查询建议，type: {}, status: {}, limit: {}", type, status, limit);
            List<Suggestions> result = suggestionsService.getSuggestionsByType(type, limit);
            return ApiResult.success(result, "查询成功");
        } catch (Exception e) {
            log.error("根据类型查询建议失败", e);
            return ApiResult.error("查询失败：" + e.getMessage());
        }
    }

    @GetMapping("/by-restaurant")
    @Operation(summary = "根据餐厅查询建议", description = "根据餐厅ID查询建议列表")
    public ApiResult<IPage<Suggestions>> getSuggestionsByRestaurant(
            @Parameter(description = "餐厅ID") @RequestParam @NotNull Long restaurantId,
            @Parameter(description = "当前页码") @RequestParam(defaultValue = "1") Integer current,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") Integer size,
            @Parameter(description = "查询参数") @RequestParam Map<String, Object> params) {
        
        try {
            log.info("根据餐厅查询建议，restaurantId: {}, current: {}, size: {}", restaurantId, current, size);
            IPage<Suggestions> result = suggestionsService.getSuggestionsByRestaurantPage(restaurantId, current, size, params);
            return ApiResult.success(result, "查询成功");
        } catch (Exception e) {
            log.error("根据餐厅查询建议失败", e);
            return ApiResult.error("查询失败：" + e.getMessage());
        }
    }

    @GetMapping("/by-priority")
    @Operation(summary = "根据优先级查询建议", description = "根据优先级查询建议列表")
    public ApiResult<List<Suggestions>> getSuggestionsByPriority(
            @Parameter(description = "优先级") @RequestParam @NotNull Integer priority,
            @Parameter(description = "状态") @RequestParam(required = false) String status,
            @Parameter(description = "限制数量") @RequestParam(defaultValue = "20") Integer limit) {
        
        try {
            log.info("根据优先级查询建议，priority: {}, status: {}, limit: {}", priority, status, limit);
            List<Suggestions> result = suggestionsService.getSuggestionsByPriority(priority, limit);
            return ApiResult.success(result, "查询成功");
        } catch (Exception e) {
            log.error("根据优先级查询建议失败", e);
            return ApiResult.error("查询失败：" + e.getMessage());
        }
    }

    @GetMapping("/search")
    @Operation(summary = "搜索建议", description = "根据关键词搜索建议")
    public ApiResult<List<Suggestions>> searchSuggestions(
            @Parameter(description = "关键词") @RequestParam @NotBlank String keyword,
            @Parameter(description = "限制数量") @RequestParam(defaultValue = "20") Integer limit) {
        
        try {
            log.info("搜索建议，keyword: {}, limit: {}", keyword, limit);
            List<Suggestions> result = suggestionsService.searchSuggestions(keyword, limit);
            return ApiResult.success(result, "搜索成功");
        } catch (Exception e) {
            log.error("搜索建议失败", e);
            return ApiResult.error("搜索失败：" + e.getMessage());
        }
    }

    @PostMapping("/advanced-search")
    @Operation(summary = "高级搜索建议", description = "根据多个条件高级搜索建议")
    public ApiResult<IPage<Suggestions>> advancedSearchSuggestions(
            @Parameter(description = "搜索参数") @RequestBody Map<String, Object> searchParams,
            @Parameter(description = "当前页码") @RequestParam(defaultValue = "1") Integer current,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") Integer size) {
        
        try {
            log.info("高级搜索建议，searchParams: {}, current: {}, size: {}", searchParams, current, size);
            IPage<Suggestions> result = suggestionsService.advancedSearchSuggestions(searchParams, current, size);
            return ApiResult.success(result, "搜索成功");
        } catch (Exception e) {
            log.error("高级搜索建议失败", e);
            return ApiResult.error("搜索失败：" + e.getMessage());
        }
    }

    // ==================== 回复管理 ====================

    @PostMapping("/{suggestionId}/reply")
    @Operation(summary = "回复建议", description = "管理员回复建议")
    public ApiResult<Void> replySuggestion(
            @Parameter(description = "建议ID") @PathVariable @NotNull Long suggestionId,
            @Parameter(description = "回复内容和状态") @RequestBody Map<String, Object> requestData) {
        
        try {
            String content = (String) requestData.get("content");
            String status = (String) requestData.getOrDefault("status", "resolved");
            // TODO: 从当前登录用户获取管理员ID，这里暂时使用默认值
            Long adminId = 1L;
            
            log.info("回复建议，suggestionId: {}, adminId: {}, content: {}", suggestionId, adminId, content);
            
            // 先更新状态和回复内容
            Boolean result = suggestionsService.updateSuggestionStatus(suggestionId, status, content, adminId);
            if (result) {
                return ApiResult.success(null, "回复成功");
            } else {
                return ApiResult.error("回复失败");
            }
        } catch (Exception e) {
            log.error("回复建议失败", e);
            return ApiResult.error("回复失败：" + e.getMessage());
        }
    }

    @PutMapping("/{suggestionId}/reply")
    @Operation(summary = "修改建议回复", description = "修改管理员的建议回复")
    public ApiResult<Void> updateSuggestionReply(
            @Parameter(description = "建议ID") @PathVariable @NotNull Long suggestionId,
            @Parameter(description = "管理员ID") @RequestParam @NotNull Long adminId,
            @Parameter(description = "新回复内容") @RequestParam @NotBlank String newReply) {
        
        try {
            log.info("修改建议回复，suggestionId: {}, adminId: {}", suggestionId, adminId);
            Boolean result = suggestionsService.updateSuggestionReply(suggestionId, adminId, newReply);
            if (result) {
                return ApiResult.success(null, "回复修改成功");
            } else {
                return ApiResult.error("回复修改失败");
            }
        } catch (Exception e) {
            log.error("修改建议回复失败", e);
            return ApiResult.error("回复修改失败：" + e.getMessage());
        }
    }

    // ==================== 标签管理 ====================

    @PostMapping("/{suggestionId}/tags")
    @Operation(summary = "为建议添加标签", description = "为建议添加标签")
    public ApiResult<Void> addSuggestionTags(
            @Parameter(description = "建议ID") @PathVariable @NotNull Long suggestionId,
            @Parameter(description = "标签列表") @RequestParam @NotNull List<String> tags,
            @Parameter(description = "管理员ID") @RequestParam @NotNull Long adminId) {
        
        try {
            log.info("为建议添加标签，suggestionId: {}, tags: {}, adminId: {}", suggestionId, tags, adminId);
            Boolean result = suggestionsService.addSuggestionTags(suggestionId, tags, adminId);
            if (result) {
                return ApiResult.success(null, "标签添加成功");
            } else {
                return ApiResult.error("标签添加失败");
            }
        } catch (Exception e) {
            log.error("为建议添加标签失败", e);
            return ApiResult.error("标签添加失败：" + e.getMessage());
        }
    }

    @DeleteMapping("/{suggestionId}/tags")
    @Operation(summary = "删除建议标签", description = "删除建议的指定标签")
    public ApiResult<Void> removeSuggestionTags(
            @Parameter(description = "建议ID") @PathVariable @NotNull Long suggestionId,
            @Parameter(description = "标签列表") @RequestParam @NotNull List<String> tags,
            @Parameter(description = "管理员ID") @RequestParam @NotNull Long adminId) {
        
        try {
            log.info("删除建议标签，suggestionId: {}, tags: {}, adminId: {}", suggestionId, tags, adminId);
            Boolean result = suggestionsService.removeSuggestionTags(suggestionId, tags, adminId);
            if (result) {
                return ApiResult.success(null, "标签删除成功");
            } else {
                return ApiResult.error("标签删除失败");
            }
        } catch (Exception e) {
            log.error("删除建议标签失败", e);
            return ApiResult.error("标签删除失败：" + e.getMessage());
        }
    }

    @GetMapping("/tags/popular")
    @Operation(summary = "获取热门标签", description = "获取使用频率最高的标签")
    public ApiResult<List<Map<String, Object>>> getPopularTags(
            @Parameter(description = "限制数量") @RequestParam(defaultValue = "20") Integer limit) {
        
        try {
            log.info("获取热门标签，limit: {}", limit);
            List<Map<String, Object>> result = suggestionsService.getPopularTags(limit);
            return ApiResult.success(result, "查询成功");
        } catch (Exception e) {
            log.error("获取热门标签失败", e);
            return ApiResult.error("查询失败：" + e.getMessage());
        }
    }

    // ==================== 数据导出 ====================

    @PostMapping("/export")
    @Operation(summary = "导出建议数据", description = "导出建议数据到文件")
    public ApiResult<Map<String, Object>> exportSuggestions(
            @Parameter(description = "查询参数") @RequestBody Map<String, Object> params,
            @Parameter(description = "导出格式") @RequestParam(defaultValue = "excel") String format) {
        
        try {
            log.info("导出建议数据，params: {}, format: {}", params, format);
            Map<String, Object> result = suggestionsService.exportSuggestions(params, format);
            return ApiResult.success(result, "导出成功");
        } catch (Exception e) {
            log.error("导出建议数据失败", e);
            return ApiResult.error("导出失败：" + e.getMessage());
        }
    }

    @PostMapping("/report")
    @Operation(summary = "生成建议报告", description = "生成建议分析报告")
    public ApiResult<Map<String, Object>> generateSuggestionReport(
            @Parameter(description = "查询参数") @RequestBody Map<String, Object> params) {
        
        try {
            log.info("生成建议报告，params: {}", params);
            Map<String, Object> result = suggestionsService.generateSuggestionReport(params);
            return ApiResult.success(result, "报告生成成功");
        } catch (Exception e) {
            log.error("生成建议报告失败", e);
            return ApiResult.error("报告生成失败：" + e.getMessage());
        }
    }

    // ==================== 通知功能 ====================

    @PostMapping("/{suggestionId}/notify")
    @Operation(summary = "通知用户", description = "向建议提交者发送通知")
    public ApiResult<Void> notifyUser(
            @Parameter(description = "建议ID") @PathVariable @NotNull Long suggestionId,
            @Parameter(description = "通知类型") @RequestParam @NotBlank String notificationType,
            @Parameter(description = "通知内容") @RequestParam @NotBlank String message,
            @Parameter(description = "管理员ID") @RequestParam @NotNull Long adminId) {
        
        try {
            log.info("通知用户，suggestionId: {}, notificationType: {}, adminId: {}", suggestionId, notificationType, adminId);
            Boolean result = suggestionsService.notifyUser(suggestionId, notificationType, message, adminId);
            if (result) {
                return ApiResult.success(null, "通知发送成功");
            } else {
                return ApiResult.error("通知发送失败");
            }
        } catch (Exception e) {
            log.error("通知用户失败", e);
            return ApiResult.error("通知发送失败：" + e.getMessage());
        }
    }
} 