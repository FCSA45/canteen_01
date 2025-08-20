package com.example.demo01.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.demo01.pojo.SensitiveWords;
import com.example.demo01.service.SensitiveWordsService;
import com.result.Result;
import com.example.demo01.util.UserContext;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.io.InputStream;
import java.util.ArrayList;

/**
 * 敏感词管理控制器
 * 
 * @author AI Assistant
 * @since 2024-12-19
 */
@Slf4j
@RestController
@RequestMapping("/api/admin/sensitive-words")
@Tag(name = "敏感词管理", description = "敏感词管理相关接口")
public class SensitiveWordsController {

    @Autowired
    private SensitiveWordsService sensitiveWordsService;

    // ==================== 基础CRUD操作 ====================

    @GetMapping("/list")
    @Operation(summary = "分页查询敏感词列表", description = "分页查询敏感词列表")
    public Result<IPage<SensitiveWords>> getSensitiveWordsPage(
            @Parameter(description = "当前页码", example = "1") @RequestParam(defaultValue = "1") Integer current,
            @Parameter(description = "每页大小", example = "10") @RequestParam(defaultValue = "10") Integer size,
            @Parameter(description = "查询参数") @RequestParam Map<String, Object> params) {
        
        try {
            log.info("分页查询敏感词列表，current: {}, size: {}, params: {}", current, size, params);
            IPage<SensitiveWords> result = sensitiveWordsService.getSensitiveWordsPage(current, size, params);
            return Result.success(result, "查询成功");
        } catch (Exception e) {
            log.error("分页查询敏感词列表失败", e);
            return Result.error("查询失败：" + e.getMessage());
        }
    }

    @GetMapping("/{wordId}")
    @Operation(summary = "查询敏感词详情", description = "根据ID查询敏感词详细信息")
    public Result<SensitiveWords> getSensitiveWordById(
            @Parameter(description = "敏感词ID") @PathVariable @NotNull Long wordId) {
        
        try {
            log.info("查询敏感词详情，wordId: {}", wordId);
            SensitiveWords result = sensitiveWordsService.getSensitiveWordById(wordId);
            if (result == null) {
                return Result.error("敏感词不存在");
            }
            return Result.success(result, "查询成功");
        } catch (Exception e) {
            log.error("查询敏感词详情失败", e);
            return Result.error("查询失败：" + e.getMessage());
        }
    }

    @PostMapping
    @Operation(summary = "创建敏感词", description = "创建新的敏感词")
    public Result<Void> createSensitiveWord(
            @Parameter(description = "敏感词对象") @RequestBody @Valid SensitiveWords sensitiveWord,
            @Parameter(description = "创建人ID") @RequestParam(required = false) Long createdBy) {
        
        try {
            // 优先使用传入的createdBy，如果没有则从当前登录用户获取
            Long currentUserId = createdBy != null ? createdBy : UserContext.getCurrentUserId();
            String currentUserName = UserContext.getCurrentUserName();
            
            log.info("创建敏感词，word: {}, createdBy: {}({})", 
                    sensitiveWord.getWord(), currentUserId, currentUserName);
            
            Boolean result = sensitiveWordsService.createSensitiveWord(sensitiveWord, currentUserId);
            if (result) {
                return Result.success(null, "创建成功");
            } else {
                return Result.error("创建失败");
            }
        } catch (Exception e) {
            log.error("创建敏感词失败", e);
            return Result.error("创建失败：" + e.getMessage());
        }
    }

    @PutMapping("/{wordId}")
    @Operation(summary = "更新敏感词", description = "更新指定敏感词信息")
    public Result<Void> updateSensitiveWord(
            @Parameter(description = "敏感词ID") @PathVariable @NotNull Long wordId,
            @Parameter(description = "敏感词对象") @RequestBody @Valid SensitiveWords sensitiveWord) {
        
        try {
            log.info("更新敏感词，wordId: {}", wordId);
            Boolean result = sensitiveWordsService.updateSensitiveWord(wordId, sensitiveWord);
            if (result) {
                return Result.success(null, "更新成功");
            } else {
                return Result.error("更新失败");
            }
        } catch (Exception e) {
            log.error("更新敏感词失败", e);
            return Result.error("更新失败：" + e.getMessage());
        }
    }

    @DeleteMapping("/{wordId}")
    @Operation(summary = "删除敏感词", description = "删除指定敏感词")
    public Result<Void> deleteSensitiveWord(
            @Parameter(description = "敏感词ID") @PathVariable @NotNull Long wordId) {
        
        try {
            log.info("删除敏感词，wordId: {}", wordId);
            Boolean result = sensitiveWordsService.deleteSensitiveWord(wordId);
            if (result) {
                return Result.success(null, "删除成功");
            } else {
                return Result.error("删除失败");
            }
        } catch (Exception e) {
            log.error("删除敏感词失败", e);
            return Result.error("删除失败：" + e.getMessage());
        }
    }

    @DeleteMapping("/batch")
    @Operation(summary = "批量删除敏感词", description = "批量删除多个敏感词")
    public Result<Void> batchDeleteSensitiveWords(
            @Parameter(description = "敏感词ID列表") @RequestParam @NotNull List<Long> wordIds) {
        
        try {
            log.info("批量删除敏感词，wordIds: {}", wordIds);
            Boolean result = sensitiveWordsService.batchDeleteSensitiveWords(wordIds);
            if (result) {
                return Result.success(null, "批量删除成功");
            } else {
                return Result.error("批量删除失败");
            }
        } catch (Exception e) {
            log.error("批量删除敏感词失败", e);
            return Result.error("批量删除失败：" + e.getMessage());
        }
    }

    // ==================== 状态管理 ====================

    @PutMapping("/{wordId}/status")
    @Operation(summary = "更新敏感词状态", description = "更新指定敏感词的状态")
    public Result<Void> updateWordStatus(
            @Parameter(description = "敏感词ID") @PathVariable @NotNull Long wordId,
            @Parameter(description = "状态（1-启用，0-禁用）") @RequestParam @NotNull Integer status) {
        
        try {
            log.info("更新敏感词状态，wordId: {}, status: {}", wordId, status);
            Boolean result = sensitiveWordsService.updateWordStatus(wordId, status);
            if (result) {
                return Result.success(null, "状态更新成功");
            } else {
                return Result.error("状态更新失败");
            }
        } catch (Exception e) {
            log.error("更新敏感词状态失败", e);
            return Result.error("状态更新失败：" + e.getMessage());
        }
    }

    @PutMapping("/batch-status")
    @Operation(summary = "批量更新敏感词状态", description = "批量更新多个敏感词的状态")
    public Result<Void> batchUpdateWordStatus(
            @Parameter(description = "敏感词ID列表") @RequestParam @NotNull List<Long> wordIds,
            @Parameter(description = "状态") @RequestParam @NotNull Integer status) {
        
        try {
            log.info("批量更新敏感词状态，wordIds: {}, status: {}", wordIds, status);
            Boolean result = sensitiveWordsService.batchUpdateWordStatus(wordIds, status);
            if (result) {
                return Result.success(null, "批量状态更新成功");
            } else {
                return Result.error("批量状态更新失败");
            }
        } catch (Exception e) {
            log.error("批量更新敏感词状态失败", e);
            return Result.error("批量状态更新失败：" + e.getMessage());
        }
    }

    // ==================== 敏感词检测与过滤 ====================

    @PostMapping("/detect")
    @Operation(summary = "检测敏感词", description = "检测文本中的敏感词")
    public Result<List<String>> detectSensitiveWords(
            @Parameter(description = "文本内容") @RequestParam @NotBlank String content) {
        
        try {
            log.info("检测敏感词，content length: {}", content.length());
            List<String> result = sensitiveWordsService.detectSensitiveWords(content);
            return Result.success(result, "检测完成");
        } catch (Exception e) {
            log.error("检测敏感词失败", e);
            return Result.error("检测失败：" + e.getMessage());
        }
    }

    @PostMapping("/filter")
    @Operation(summary = "过滤敏感词", description = "过滤文本中的敏感词")
    public Result<String> filterSensitiveWords(
            @Parameter(description = "文本内容") @RequestParam @NotBlank String content) {
        
        try {
            log.info("过滤敏感词，content length: {}", content.length());
            String result = sensitiveWordsService.filterSensitiveWords(content);
            return Result.success(result, "过滤完成");
        } catch (Exception e) {
            log.error("过滤敏感词失败", e);
            return Result.error("过滤失败：" + e.getMessage());
        }
    }

    @PostMapping("/check")
    @Operation(summary = "检查是否包含敏感词", description = "检查文本是否包含敏感词")
    public Result<Boolean> containsSensitiveWords(
            @Parameter(description = "文本内容") @RequestParam @NotBlank String content) {
        
        try {
            log.info("检查敏感词，content length: {}", content.length());
            Boolean result = sensitiveWordsService.containsSensitiveWords(content);
            return Result.success(result, "检查完成");
        } catch (Exception e) {
            log.error("检查敏感词失败", e);
            return Result.error("检查失败：" + e.getMessage());
        }
    }

    @PostMapping("/filter-result")
    @Operation(summary = "获取完整过滤结果", description = "获取敏感词过滤的完整结果")
    public Result<Map<String, Object>> getFilterResult(
            @Parameter(description = "文本内容") @RequestParam @NotBlank String content) {
        
        try {
            log.info("获取过滤结果，content length: {}", content.length());
            Map<String, Object> result = sensitiveWordsService.getFilterResult(content);
            return Result.success(result, "处理完成");
        } catch (Exception e) {
            log.error("获取过滤结果失败", e);
            return Result.error("处理失败：" + e.getMessage());
        }
    }

    // ==================== 批量导入功能 ====================

    @PostMapping("/batch-import")
    @Operation(summary = "批量导入敏感词", description = "批量导入敏感词列表")
    public Result<Map<String, Object>> batchImportSensitiveWords(
            @Parameter(description = "敏感词列表") @RequestBody @Valid List<SensitiveWords> sensitiveWords,
            @Parameter(description = "创建人ID") @RequestParam(required = false) Long createdBy) {
        
        try {
            // 优先使用传入的createdBy，如果没有则从当前登录用户获取
            Long currentUserId = createdBy != null ? createdBy : UserContext.getCurrentUserId();
            String currentUserName = UserContext.getCurrentUserName();
            
            log.info("批量导入敏感词，数量: {}, createdBy: {}({})", 
                    sensitiveWords.size(), currentUserId, currentUserName);
            
            Map<String, Object> result = sensitiveWordsService.batchImportSensitiveWords(sensitiveWords, currentUserId);
            return Result.success(result, "导入完成");
        } catch (Exception e) {
            log.error("批量导入敏感词失败", e);
            return Result.error("导入失败：" + e.getMessage());
        }
    }

    @PostMapping("/import-from-text")
    @Operation(summary = "从文本导入敏感词", description = "从文本内容导入敏感词")
    public Result<Map<String, Object>> importFromText(
            @Parameter(description = "文本内容（每行一个敏感词）") @RequestParam @NotBlank String content,
            @Parameter(description = "类型") @RequestParam(defaultValue = "general") String type,
            @Parameter(description = "严重程度") @RequestParam(defaultValue = "1") Integer severity,
            @Parameter(description = "处理方式") @RequestParam(defaultValue = "replace") String action,
            @Parameter(description = "创建人ID") @RequestParam(required = false) Long createdBy) {
        
        try {
            // 优先使用传入的createdBy，如果没有则从当前登录用户获取
            Long currentUserId = createdBy != null ? createdBy : UserContext.getCurrentUserId();
            String currentUserName = UserContext.getCurrentUserName();
            
            log.info("从文本导入敏感词，type: {}, severity: {}, createdBy: {}({})", 
                    type, severity, currentUserId, currentUserName);
            
            Map<String, Object> result = sensitiveWordsService.importFromText(content, type, severity, action, currentUserId);
            return Result.success(result, "导入完成");
        } catch (Exception e) {
            log.error("从文本导入敏感词失败", e);
            return Result.error("导入失败：" + e.getMessage());
        }
    }

    @PostMapping("/import-from-excel")
    @Operation(summary = "从Excel导入敏感词", description = "从Excel文件导入敏感词")
    public Result<Map<String, Object>> importFromExcel(
            @Parameter(description = "Excel文件") @RequestParam("file") MultipartFile file,
            @Parameter(description = "创建人ID") @RequestParam(required = false) Long createdBy) {
        
        try {
            // 优先使用传入的createdBy，如果没有则从当前登录用户获取
            Long currentUserId = createdBy != null ? createdBy : UserContext.getCurrentUserId();
            String currentUserName = UserContext.getCurrentUserName();
            
            log.info("从Excel导入敏感词，文件名: {}, createdBy: {}({})", 
                    file.getOriginalFilename(), currentUserId, currentUserName);
            
            // 检查文件类型
            String filename = file.getOriginalFilename();
            if (filename == null || (!filename.endsWith(".xlsx") && !filename.endsWith(".xls"))) {
                return Result.error("文件格式不正确，请上传Excel文件");
            }
            
            // 检查文件大小
            if (file.getSize() > 10 * 1024 * 1024) { // 10MB限制
                return Result.error("文件大小不能超过10MB");
            }
            
            // 解析Excel文件内容
            List<SensitiveWords> sensitiveWordsList = parseExcelFile(file);
            
            if (sensitiveWordsList.isEmpty()) {
                return Result.error("Excel文件中没有有效的敏感词数据");
            }
            
            // 批量导入敏感词
            Map<String, Object> result = sensitiveWordsService.batchImportSensitiveWords(sensitiveWordsList, currentUserId);
            
            return Result.success(result, "Excel导入完成");
        } catch (Exception e) {
            log.error("从Excel导入敏感词失败", e);
            return Result.error("导入失败：" + e.getMessage());
        }
    }

    /**
     * 解析Excel文件
     * @param file Excel文件
     * @return 敏感词列表
     */
    private List<SensitiveWords> parseExcelFile(MultipartFile file) throws Exception {
        List<SensitiveWords> sensitiveWordsList = new ArrayList<>();
        
        try (InputStream inputStream = file.getInputStream()) {
            // 这里实现简单的CSV格式解析，实际项目中可以使用Apache POI解析Excel
            // 预期Excel格式: word, type, severity, action, replacement
            
            Scanner scanner = new Scanner(inputStream, "UTF-8");
            boolean isFirstLine = true;
            
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine().trim();
                
                // 跳过空行和标题行
                if (line.isEmpty() || (isFirstLine && line.contains("word"))) {
                    isFirstLine = false;
                    continue;
                }
                
                // 按逗号分割
                String[] parts = line.split(",");
                if (parts.length >= 1) {
                    String word = parts[0].trim();
                    String type = parts.length > 1 ? parts[1].trim() : "general";
                    Integer severity = parts.length > 2 ? parseInteger(parts[2].trim(), 1) : 1;
                    String action = parts.length > 3 ? parts[3].trim() : "replace";
                    String replacement = parts.length > 4 ? parts[4].trim() : "***";
                    
                    if (!word.isEmpty()) {
                        SensitiveWords sensitiveWord = SensitiveWords.builder()
                                .word(word)
                                .type(type)
                                .severity(severity)
                                .action(action)
                                .replacement(replacement)
                                .status(1)
                                .build();
                        
                        sensitiveWordsList.add(sensitiveWord);
                    }
                }
            }
        }
        
        return sensitiveWordsList;
    }
    
    /**
     * 安全的整数解析
     */
    private Integer parseInteger(String str, Integer defaultValue) {
        try {
            return Integer.parseInt(str);
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    // ==================== 查询与搜索 ====================

    @GetMapping("/by-type")
    @Operation(summary = "根据类型查询敏感词", description = "根据类型查询敏感词列表")
    public Result<List<SensitiveWords>> getSensitiveWordsByType(
            @Parameter(description = "类型") @RequestParam @NotBlank String type,
            @Parameter(description = "状态") @RequestParam(required = false) Integer status) {
        
        try {
            log.info("根据类型查询敏感词，type: {}, status: {}", type, status);
            List<SensitiveWords> result = sensitiveWordsService.getSensitiveWordsByType(type, status);
            return Result.success(result, "查询成功");
        } catch (Exception e) {
            log.error("根据类型查询敏感词失败", e);
            return Result.error("查询失败：" + e.getMessage());
        }
    }

    @GetMapping("/search")
    @Operation(summary = "搜索敏感词", description = "根据关键词搜索敏感词")
    public Result<List<SensitiveWords>> searchSensitiveWords(
            @Parameter(description = "关键词") @RequestParam @NotBlank String keyword,
            @Parameter(description = "限制数量") @RequestParam(defaultValue = "20") Integer limit) {
        
        try {
            log.info("搜索敏感词，keyword: {}, limit: {}", keyword, limit);
            List<SensitiveWords> result = sensitiveWordsService.searchSensitiveWords(keyword, limit);
            return Result.success(result, "搜索成功");
        } catch (Exception e) {
            log.error("搜索敏感词失败", e);
            return Result.error("搜索失败：" + e.getMessage());
        }
    }

    @GetMapping("/similar")
    @Operation(summary = "查找相似敏感词", description = "查找与指定词汇相似的敏感词")
    public Result<List<SensitiveWords>> findSimilarWords(
            @Parameter(description = "词汇") @RequestParam @NotBlank String word,
            @Parameter(description = "限制数量") @RequestParam(defaultValue = "10") Integer limit) {
        
        try {
            log.info("查找相似敏感词，word: {}, limit: {}", word, limit);
            List<SensitiveWords> result = sensitiveWordsService.findSimilarWords(word, limit);
            return Result.success(result, "查询成功");
        } catch (Exception e) {
            log.error("查找相似敏感词失败", e);
            return Result.error("查询失败：" + e.getMessage());
        }
    }

    @GetMapping("/enabled")
    @Operation(summary = "获取启用的敏感词", description = "获取所有启用状态的敏感词")
    public Result<List<SensitiveWords>> getEnabledSensitiveWords() {
        
        try {
            log.info("获取启用的敏感词");
            List<SensitiveWords> result = sensitiveWordsService.getEnabledSensitiveWords();
            return Result.success(result, "查询成功");
        } catch (Exception e) {
            log.error("获取启用的敏感词失败", e);
            return Result.error("查询失败：" + e.getMessage());
        }
    }

    // ==================== 统计分析 ====================

    @GetMapping("/statistics")
    @Operation(summary = "获取敏感词统计信息", description = "获取敏感词统计数据")
    public Result<Map<String, Object>> getSensitiveWordStatistics(
            @Parameter(description = "查询参数") @RequestParam Map<String, Object> params) {
        
        try {
            log.info("获取敏感词统计信息，params: {}", params);
            Map<String, Object> result = sensitiveWordsService.getSensitiveWordStatistics(params);
            return Result.success(result, "查询成功");
        } catch (Exception e) {
            log.error("获取敏感词统计信息失败", e);
            return Result.error("查询失败：" + e.getMessage());
        }
    }

    @GetMapping("/statistics/overview")
    @Operation(summary = "获取敏感词概览统计", description = "获取敏感词概览统计数据")
    public Result<Map<String, Object>> getWordOverviewStats() {
        
        try {
            log.info("获取敏感词概览统计");
            Map<String, Object> result = sensitiveWordsService.getWordOverviewStats();
            return Result.success(result, "查询成功");
        } catch (Exception e) {
            log.error("获取敏感词概览统计失败", e);
            return Result.error("查询失败：" + e.getMessage());
        }
    }

    @GetMapping("/statistics/by-type")
    @Operation(summary = "按类型统计敏感词", description = "按类型统计敏感词数量")
    public Result<Map<String, Long>> getWordCountByType() {
        
        try {
            log.info("按类型统计敏感词");
            Map<String, Long> result = sensitiveWordsService.getWordCountByType();
            return Result.success(result, "查询成功");
        } catch (Exception e) {
            log.error("按类型统计敏感词失败", e);
            return Result.error("查询失败：" + e.getMessage());
        }
    }

    @GetMapping("/statistics/by-severity")
    @Operation(summary = "按严重程度统计敏感词", description = "按严重程度统计敏感词数量")
    public Result<Map<String, Long>> getWordCountBySeverity() {
        
        try {
            log.info("按严重程度统计敏感词");
            Map<String, Long> result = sensitiveWordsService.getWordCountBySeverity();
            return Result.success(result, "查询成功");
        } catch (Exception e) {
            log.error("按严重程度统计敏感词失败", e);
            return Result.error("查询失败：" + e.getMessage());
        }
    }

    @GetMapping("/statistics/today")
    @Operation(summary = "获取今日新增数量", description = "获取今日新增敏感词数量")
    public Result<Long> getTodayAddedCount() {
        
        try {
            log.info("获取今日新增敏感词数量");
            Long result = sensitiveWordsService.getTodayAddedCount();
            return Result.success(result, "查询成功");
        } catch (Exception e) {
            log.error("获取今日新增敏感词数量失败", e);
            return Result.error("查询失败：" + e.getMessage());
        }
    }

    // ==================== 数据验证 ====================

    @GetMapping("/check-exists")
    @Operation(summary = "检查敏感词是否存在", description = "检查指定词汇是否已存在")
    public Result<Boolean> checkWordExists(
            @Parameter(description = "词汇") @RequestParam @NotBlank String word,
            @Parameter(description = "排除的ID") @RequestParam(required = false) Long excludeId) {
        
        try {
            log.info("检查敏感词是否存在，word: {}, excludeId: {}", word, excludeId);
            Boolean result = sensitiveWordsService.checkWordExists(word, excludeId);
            return Result.success(result, "检查完成");
        } catch (Exception e) {
            log.error("检查敏感词是否存在失败", e);
            return Result.error("检查失败：" + e.getMessage());
        }
    }

    @PostMapping("/validate")
    @Operation(summary = "验证敏感词数据", description = "验证敏感词数据的有效性")
    public Result<Map<String, Object>> validateSensitiveWord(
            @Parameter(description = "敏感词对象") @RequestBody SensitiveWords sensitiveWord) {
        
        try {
            log.info("验证敏感词数据，word: {}", sensitiveWord.getWord());
            Map<String, Object> result = sensitiveWordsService.validateSensitiveWord(sensitiveWord);
            return Result.success(result, "验证完成");
        } catch (Exception e) {
            log.error("验证敏感词数据失败", e);
            return Result.error("验证失败：" + e.getMessage());
        }
    }

    @PostMapping("/validate-batch")
    @Operation(summary = "批量验证敏感词数据", description = "批量验证敏感词数据的有效性")
    public Result<Map<String, Object>> validateBatchImport(
            @Parameter(description = "敏感词列表") @RequestBody List<SensitiveWords> sensitiveWords) {
        
        try {
            log.info("批量验证敏感词数据，数量: {}", sensitiveWords.size());
            Map<String, Object> result = sensitiveWordsService.validateBatchImport(sensitiveWords);
            return Result.success(result, "验证完成");
        } catch (Exception e) {
            log.error("批量验证敏感词数据失败", e);
            return Result.error("验证失败：" + e.getMessage());
        }
    }

    // ==================== 缓存管理 ====================

    @PostMapping("/cache/refresh")
    @Operation(summary = "刷新敏感词缓存", description = "刷新敏感词缓存数据")
    public Result<Void> refreshSensitiveWordsCache() {
        
        try {
            log.info("刷新敏感词缓存");
            Boolean result = sensitiveWordsService.refreshSensitiveWordsCache();
            if (result) {
                return Result.success(null, "缓存刷新成功");
            } else {
                return Result.error("缓存刷新失败");
            }
        } catch (Exception e) {
            log.error("刷新敏感词缓存失败", e);
            return Result.error("缓存刷新失败：" + e.getMessage());
        }
    }

    @PostMapping("/cache/warmup")
    @Operation(summary = "预热敏感词缓存", description = "预热敏感词缓存数据")
    public Result<Void> warmUpSensitiveWordsCache() {
        
        try {
            log.info("预热敏感词缓存");
            Boolean result = sensitiveWordsService.warmUpSensitiveWordsCache();
            if (result) {
                return Result.success(null, "缓存预热成功");
            } else {
                return Result.error("缓存预热失败");
            }
        } catch (Exception e) {
            log.error("预热敏感词缓存失败", e);
            return Result.error("缓存预热失败：" + e.getMessage());
        }
    }

    @PostMapping("/cache/clear")
    @Operation(summary = "清除敏感词缓存", description = "清除敏感词缓存数据")
    public Result<Void> clearSensitiveWordsCache() {
        
        try {
            log.info("清除敏感词缓存");
            Boolean result = sensitiveWordsService.clearSensitiveWordsCache();
            if (result) {
                return Result.success(null, "缓存清除成功");
            } else {
                return Result.error("缓存清除失败");
            }
        } catch (Exception e) {
            log.error("清除敏感词缓存失败", e);
            return Result.error("缓存清除失败：" + e.getMessage());
        }
    }
} 