package com.example.demo02.controller;

import com.result.Result;
import com.utils.JwtUtil;
import com.dto.suggestion.SuggestionSubmitDTO;
import com.dto.suggestion.SuggestionQueryDTO;
import com.entity.suggestion.Suggestion;
import com.example.demo02.service.SuggestionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;

/**
 * 学生端建议反馈控制器
 */
@RestController
@RequestMapping("/api/suggestions")
@Tag(name = "学生建议反馈", description = "学生建议反馈相关接口")
@CrossOrigin
@Slf4j
@Validated
public class SuggestionController {

    @Autowired
    private SuggestionService suggestionService;

    /**
     * 提交建议
     */
    @PostMapping("/submit")
    @Operation(summary = "提交建议", description = "学生提交建议反馈")
    public Result<Suggestion> submitSuggestion(
            @Valid @RequestBody SuggestionSubmitDTO submitDTO,
            HttpServletRequest request) {
        try {
            log.info("=== 开始处理建议提交请求 ===");
            log.info("请求头Authorization: {}", request.getHeader("Authorization"));
            log.info("请求体内容: type={}, title={}, restaurantId={}, contactInfo={}, images size={}, tags size={}", 
                    submitDTO.getType(), submitDTO.getTitle(), submitDTO.getRestaurantId(), 
                    submitDTO.getContactInfo(), 
                    submitDTO.getImages() != null ? submitDTO.getImages().size() : 0,
                    submitDTO.getTags() != null ? submitDTO.getTags().size() : 0);
            
            // 获取用户ID
            log.info("开始解析用户ID from token...");
            Long userId = getUserIdFromToken(request);
            log.info("Token解析结果: userId = {}", userId);
            
            if (userId == null) {
                log.warn("Token解析失败，返回401错误");
                return Result.error(401, "未登录或token无效");
            }
            
            log.info("用户提交建议，用户ID: {}, 类型: {}, 标题: {}", userId, submitDTO.getType(), submitDTO.getTitle());
            log.info("调用Service层提交建议...");
            
            Result<Suggestion> result = suggestionService.submitSuggestion(userId, submitDTO);
            log.info("Service层处理完成，返回结果: success={}, message={}", result.isSuccess(), result.getMessage());
            
            return result;
            
        } catch (Exception e) {
            log.error("=== 建议提交处理异常 ===", e);
            log.error("异常类型: {}", e.getClass().getName());
            log.error("异常消息: {}", e.getMessage());
            log.error("完整堆栈信息:", e);
            return Result.error("提交建议失败：" + e.getMessage());
        }
    }

    /**
     * 上传建议图片
     */
    @PostMapping("/upload-image")
    @Operation(summary = "上传建议图片", description = "上传建议相关的图片")
    public Result<String> uploadImage(
            @RequestParam("file") MultipartFile file,
            HttpServletRequest request) {
        try {
            log.info("=== 开始处理图片上传请求 ===");
            log.info("上传文件信息: name={}, size={}, contentType={}", 
                    file.getOriginalFilename(), file.getSize(), file.getContentType());
            log.info("请求头Authorization: {}", request.getHeader("Authorization"));
            
            // 获取用户ID
            log.info("开始解析用户ID from token...");
            Long userId = getUserIdFromToken(request);
            log.info("Token解析结果: userId = {}", userId);
            
            if (userId == null) {
                log.warn("Token解析失败，返回401错误");
                return Result.error(401, "未登录或token无效");
            }
            
            log.info("调用Service层上传图片...");
            Result<String> result = suggestionService.uploadImage(file, userId);
            log.info("Service层处理完成，返回结果: success={}, message={}", result.isSuccess(), result.getMessage());
            
            return result;
            
        } catch (Exception e) {
            log.error("=== 图片上传处理异常 ===", e);
            log.error("异常类型: {}", e.getClass().getName());
            log.error("异常消息: {}", e.getMessage());
            log.error("完整堆栈信息:", e);
            return Result.error("上传图片失败：" + e.getMessage());
        }
    }

    /**
     * 获取我的建议列表
     */
    @GetMapping("/my-suggestions")
    @Operation(summary = "获取我的建议", description = "获取当前用户的建议列表")
    public Result<Map<String, Object>> getMySuggestions(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) Long restaurantId,
            @RequestParam(required = false) String startTime,
            @RequestParam(required = false) String endTime,
            HttpServletRequest request) {
        try {
            log.info("=== 开始处理建议列表查询请求 ===");
            log.info("查询参数: page={}, size={}, status={}, type={}, restaurantId={}, startTime={}, endTime={}", 
                    page, size, status, type, restaurantId, startTime, endTime);
            
            // 获取用户ID
            Long userId = getUserIdFromToken(request);
            if (userId == null) {
                log.warn("Token解析失败，返回401错误");
                return Result.error(401, "未登录或token无效");
            }
            log.info("Token解析成功: userId = {}", userId);
            
            SuggestionQueryDTO queryDTO = new SuggestionQueryDTO();
            queryDTO.setUserId(userId);
            queryDTO.setPage(page);
            queryDTO.setSize(size);
            queryDTO.setStatus(status);
            queryDTO.setType(type);
            queryDTO.setRestaurantId(restaurantId);
            queryDTO.setStartTime(startTime);
            queryDTO.setEndTime(endTime);
            
            log.info("构建查询DTO: {}", queryDTO);
            log.info("调用Service层获取建议列表...");
            
            Result<Map<String, Object>> result = suggestionService.getSuggestions(queryDTO);
            log.info("Service层处理完成，返回结果: success={}, message={}", result.isSuccess(), result.getMessage());
            
            return result;
            
        } catch (Exception e) {
            log.error("=== 获取建议列表处理异常 ===", e);
            log.error("异常类型: {}", e.getClass().getName());
            log.error("异常消息: {}", e.getMessage());
            log.error("完整堆栈信息:", e);
            return Result.error("获取建议列表失败：" + e.getMessage());
        }
    }

    /**
     * 获取建议详情
     */
    @GetMapping("/{id}")
    @Operation(summary = "获取建议详情", description = "根据ID获取建议详情")
    public Result<Suggestion> getSuggestionDetail(
            @PathVariable Long id,
            HttpServletRequest request) {
        try {
            // 获取用户ID
            Long userId = getUserIdFromToken(request);
            if (userId == null) {
                return Result.error(401, "未登录或token无效");
            }
            
            return suggestionService.getSuggestionDetail(id, userId);
            
        } catch (Exception e) {
            log.error("获取建议详情失败", e);
            return Result.error("获取建议详情失败：" + e.getMessage());
        }
    }

    /**
     * 获取建议分类列表
     */
    @GetMapping("/categories")
    @Operation(summary = "获取建议分类", description = "获取建议类型分类列表")
    public Result<List<Map<String, Object>>> getSuggestionCategories() {
        try {
            return suggestionService.getSuggestionCategories();
        } catch (Exception e) {
            log.error("获取建议分类失败", e);
            return Result.error("获取建议分类失败：" + e.getMessage());
        }
    }



    /**
     * 删除建议（用户可以删除自己未被处理的建议）
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "删除建议", description = "删除指定的建议（仅限待处理状态）")
    public Result<String> deleteSuggestion(
            @PathVariable Long id,
            HttpServletRequest request) {
        try {
            // 获取用户ID
            Long userId = getUserIdFromToken(request);
            if (userId == null) {
                return Result.error(401, "未登录或token无效");
            }
            
            return suggestionService.deleteSuggestion(id, userId);
            
        } catch (Exception e) {
            log.error("删除建议失败", e);
            return Result.error("删除建议失败：" + e.getMessage());
        }
    }

    /**
     * 从请求中获取用户ID
     */
    private Long getUserIdFromToken(HttpServletRequest request) {
        try {
            log.debug("开始解析Token...");
            String token = request.getHeader("Authorization");
            log.debug("原始Authorization头: {}", token);
            
            if (token == null || !token.startsWith("Bearer ")) {
                log.warn("Token格式错误或为空: {}", token);
                return null;
            }
            
            token = token.substring(7);
            log.debug("提取的token: {}", token);
            log.debug("开始调用JwtUtil.getUserId...");
            
            Long userId = JwtUtil.getUserId(token);
            log.debug("JwtUtil.getUserId返回结果: {}", userId);
            
            return userId;
        } catch (Exception e) {
            log.error("=== Token解析异常 ===", e);
            log.error("异常类型: {}", e.getClass().getName());
            log.error("异常消息: {}", e.getMessage());
            log.error("完整堆栈信息:", e);
            return null;
        }
    }
} 