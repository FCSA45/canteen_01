package com.example.demo02.controller;

import com.example.demo02.constant.ImagePathConstants;
import com.minio.service.FileStorageService;
import com.minio.vo.FileUploadResult;
import com.result.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * 文件上传控制器
 * 处理评价图片和建议图片上传功能，使用common模块的Minio服务
 * 
 * @author AI Assistant
 * @since 2024-12-19
 */
@Slf4j
@RestController
@RequestMapping("/upload")
@Tag(name = "文件上传", description = "文件上传相关接口")
public class FileUploadController {

    @Autowired
    private FileStorageService fileStorageService;

    // 允许的图片格式
    private static final Set<String> ALLOWED_EXTENSIONS = Set.of("jpg", "jpeg", "png", "gif", "webp");
    
    // 最大文件大小 5MB
    private static final long MAX_FILE_SIZE = 5 * 1024 * 1024;
    
    // 评价图片存储路径
    private static final String REVIEW_IMAGES_FOLDER = "reviews/images";

    // ==================== 建议图片上传功能 ====================

    /**
     * 上传单个建议图片
     */
    @PostMapping("/suggestion-image")
    @Operation(summary = "上传建议图片", description = "上传单个建议图片")
    public Result<Map<String, Object>> uploadSuggestionImage(
            @Parameter(description = "图片文件") @RequestParam("file") MultipartFile file) {
        
        try {
            // 文件基本验证
            if (file.isEmpty()) {
                return Result.error("文件不能为空");
            }

            // 文件大小验证
            if (file.getSize() > MAX_FILE_SIZE) {
                return Result.error("文件大小不能超过5MB");
            }

            // 文件格式验证
            String originalFilename = file.getOriginalFilename();
            if (originalFilename == null || originalFilename.trim().isEmpty()) {
                return Result.error("文件名不能为空");
            }

            String extension = getFileExtension(originalFilename).toLowerCase();
            if (!ALLOWED_EXTENSIONS.contains(extension)) {
                return Result.error("只支持图片格式：" + String.join(", ", ALLOWED_EXTENSIONS));
            }

            // 生成唯一文件名（建议图片专用）
            String fileName = generateSuggestionFileName(extension);

            // 使用建议图片存储路径
            String storageFolder = ImagePathConstants.SUGGESTION_IMAGES;

            // 使用common模块的文件存储服务上传
            FileUploadResult uploadResult = fileStorageService.uploadFile(file, storageFolder, fileName);

            // 构建返回结果
            Map<String, Object> result = new HashMap<>();
            result.put("fileName", uploadResult.getFileName());
            result.put("originalName", uploadResult.getOriginalName());
            result.put("url", uploadResult.getFileUrl());
            result.put("size", uploadResult.getFileSize());
            result.put("contentType", uploadResult.getContentType());
            result.put("objectName", uploadResult.getObjectName());
            result.put("uploadTime", LocalDateTime.now());

            log.info("建议图片上传成功：{}, 存储路径：{}", fileName, uploadResult.getObjectName());
            return Result.success(result, "建议图片上传成功");

        } catch (Exception e) {
            log.error("上传建议图片失败", e);
            return Result.error("建议图片上传失败：" + e.getMessage());
        }
    }

    /**
     * 批量上传建议图片
     */
    @PostMapping("/suggestion-images")
    @Operation(summary = "批量上传建议图片", description = "批量上传建议图片，最多3张")
    public Result<List<Map<String, Object>>> uploadSuggestionImages(
            @Parameter(description = "图片文件列表") @RequestParam("files") MultipartFile[] files) {
        
        try {
            if (files == null || files.length == 0) {
                return Result.error("请选择要上传的文件");
            }

            if (files.length > 3) {
                return Result.error("建议图片最多只能上传3张");
            }

            List<Map<String, Object>> results = new ArrayList<>();
            List<String> errors = new ArrayList<>();

            for (int i = 0; i < files.length; i++) {
                MultipartFile file = files[i];
                try {
                    // 复用单个文件上传逻辑
                    Result<Map<String, Object>> uploadResult = uploadSuggestionImage(file);
                    if (uploadResult.getCode() == 200) {
                        results.add(uploadResult.getData());
                    } else {
                        errors.add("文件" + (i + 1) + "：" + uploadResult.getMessage());
                    }
                } catch (Exception e) {
                    errors.add("文件" + (i + 1) + "：" + e.getMessage());
                    log.error("批量上传建议图片第{}个文件失败", i + 1, e);
                }
            }

            if (!errors.isEmpty()) {
                return Result.error("部分建议图片上传失败：" + String.join("; ", errors));
            }

            log.info("批量上传建议图片成功，共{}张", results.size());
            return Result.success(results, "建议图片批量上传成功");

        } catch (Exception e) {
            log.error("批量上传建议图片失败", e);
            return Result.error("建议图片批量上传失败：" + e.getMessage());
        }
    }

    /**
     * 删除建议图片
     */
    @DeleteMapping("/suggestion-image")
    @Operation(summary = "删除建议图片", description = "删除建议图片")
    public Result<Boolean> deleteSuggestionImage(
            @Parameter(description = "文件对象名称") @RequestParam("objectName") String objectName) {
        
        try {
            // 使用common模块的文件存储服务删除
            boolean deleted = fileStorageService.deleteFile(objectName);

            if (deleted) {
                log.info("删除建议图片成功：{}", objectName);
                return Result.success(true, "建议图片删除成功");
            } else {
                log.warn("删除建议图片失败，文件可能不存在：{}", objectName);
                return Result.error("建议图片删除失败，文件可能不存在");
            }

        } catch (Exception e) {
            log.error("删除建议图片失败：{}", objectName, e);
            return Result.error("建议图片删除失败：" + e.getMessage());
        }
    }

    // ==================== 原有的评价图片上传功能 ====================

    /**
     * 上传单个评价图片
     */
    @PostMapping("/review-image")
    @Operation(summary = "上传评价图片", description = "上传单个评价图片")
    public Result<Map<String, Object>> uploadReviewImage(
            @Parameter(description = "图片文件") @RequestParam("file") MultipartFile file) {
        
        try {
            // 文件基本验证
            if (file.isEmpty()) {
                return Result.error("文件不能为空");
            }

            // 文件大小验证
            if (file.getSize() > MAX_FILE_SIZE) {
                return Result.error("文件大小不能超过5MB");
            }

            // 文件格式验证
            String originalFilename = file.getOriginalFilename();
            if (originalFilename == null || originalFilename.trim().isEmpty()) {
                return Result.error("文件名不能为空");
            }

            String extension = getFileExtension(originalFilename).toLowerCase();
            if (!ALLOWED_EXTENSIONS.contains(extension)) {
                return Result.error("只支持图片格式：" + String.join(", ", ALLOWED_EXTENSIONS));
            }

            // 生成唯一文件名
            String fileName = generateUniqueFileName(extension);

            // 使用common模块的文件存储服务上传
            FileUploadResult uploadResult = fileStorageService.uploadFile(file, REVIEW_IMAGES_FOLDER, fileName);

            // 构建返回结果
            Map<String, Object> result = new HashMap<>();
            result.put("fileName", uploadResult.getFileName());
            result.put("originalName", uploadResult.getOriginalName());
            result.put("url", uploadResult.getFileUrl());
            result.put("size", uploadResult.getFileSize());
            result.put("contentType", uploadResult.getContentType());
            result.put("objectName", uploadResult.getObjectName());
            result.put("uploadTime", LocalDateTime.now());

            log.info("评价图片上传成功：{}, 存储路径：{}", fileName, uploadResult.getObjectName());
            return Result.success(result, "图片上传成功");

        } catch (Exception e) {
            log.error("上传评价图片失败", e);
            return Result.error("图片上传失败：" + e.getMessage());
        }
    }

    /**
     * 批量上传评价图片
     */
    @PostMapping("/review-images")
    @Operation(summary = "批量上传评价图片", description = "批量上传评价图片，最多5张")
    public Result<List<Map<String, Object>>> uploadReviewImages(
            @Parameter(description = "图片文件列表") @RequestParam("files") MultipartFile[] files) {
        
        try {
            if (files == null || files.length == 0) {
                return Result.error("请选择要上传的文件");
            }

            if (files.length > 5) {
                return Result.error("最多只能上传5张图片");
            }

            List<Map<String, Object>> results = new ArrayList<>();
            List<String> errors = new ArrayList<>();

            for (int i = 0; i < files.length; i++) {
                MultipartFile file = files[i];
                try {
                    // 复用单个文件上传逻辑
                    Result<Map<String, Object>> uploadResult = uploadReviewImage(file);
                    if (uploadResult.getCode() == 200) {
                        results.add(uploadResult.getData());
                    } else {
                        errors.add("文件" + (i + 1) + "：" + uploadResult.getMessage());
                    }
                } catch (Exception e) {
                    errors.add("文件" + (i + 1) + "：" + e.getMessage());
                    log.error("批量上传第{}个文件失败", i + 1, e);
                }
            }

            if (!errors.isEmpty()) {
                return Result.error("部分文件上传失败：" + String.join("; ", errors));
            }

            log.info("批量上传评价图片成功，共{}张", results.size());
            return Result.success(results, "图片批量上传成功");

        } catch (Exception e) {
            log.error("批量上传评价图片失败", e);
            return Result.error("批量上传失败：" + e.getMessage());
        }
    }

    /**
     * 删除评价图片
     */
    @DeleteMapping("/review-image")
    @Operation(summary = "删除评价图片", description = "删除评价图片")
    public Result<Boolean> deleteReviewImage(
            @Parameter(description = "文件对象名称") @RequestParam("objectName") String objectName) {
        
        try {
            // 使用common模块的文件存储服务删除
            boolean deleted = fileStorageService.deleteFile(objectName);

            if (deleted) {
                log.info("删除评价图片成功：{}", objectName);
                return Result.success(true, "图片删除成功");
            } else {
                log.warn("删除评价图片失败，文件可能不存在：{}", objectName);
                return Result.error("图片删除失败，文件可能不存在");
            }

        } catch (Exception e) {
            log.error("删除评价图片失败：{}", objectName, e);
            return Result.error("图片删除失败：" + e.getMessage());
        }
    }

    // ==================== 通用功能 ====================

    /**
     * 获取图片预签名URL（用于临时访问）
     */
    @GetMapping("/presigned-url")
    @Operation(summary = "获取图片预签名URL", description = "获取图片临时访问URL")
    public Result<String> getPresignedUrl(
            @Parameter(description = "文件对象名称") @RequestParam("objectName") String objectName,
            @Parameter(description = "有效期（分钟）") @RequestParam(defaultValue = "60") Integer expireMinutes) {
        
        try {
            // 转换为秒
            int expireSeconds = expireMinutes * 60;
            
            // 使用common模块的文件存储服务获取预签名URL
            String presignedUrl = fileStorageService.getPreSignedUrl(objectName, expireSeconds);

            return Result.success(presignedUrl, "获取预签名URL成功");

        } catch (Exception e) {
            log.error("获取预签名URL失败：{}", objectName, e);
            return Result.error("获取预签名URL失败：" + e.getMessage());
        }
    }

    /**
     * 获取图片访问URL
     */
    @GetMapping("/file-url")
    @Operation(summary = "获取图片访问URL", description = "获取图片直接访问URL")
    public Result<String> getFileUrl(
            @Parameter(description = "文件对象名称") @RequestParam("objectName") String objectName) {
        
        try {
            // 使用common模块的文件存储服务获取文件URL
            String fileUrl = fileStorageService.getFileUrl(objectName);

            return Result.success(fileUrl, "获取文件URL成功");

        } catch (Exception e) {
            log.error("获取文件URL失败：{}", objectName, e);
            return Result.error("获取文件URL失败：" + e.getMessage());
        }
    }

    /**
     * 检查文件是否存在
     */
    @GetMapping("/file-exists")
    @Operation(summary = "检查文件是否存在", description = "检查指定文件是否存在")
    public Result<Boolean> checkFileExists(
            @Parameter(description = "文件对象名称") @RequestParam("objectName") String objectName) {
        
        try {
            // 使用common模块的文件存储服务检查文件存在性
            boolean exists = fileStorageService.isFileExist(objectName);

            return Result.success(exists, exists ? "文件存在" : "文件不存在");

        } catch (Exception e) {
            log.error("检查文件存在性失败：{}", objectName, e);
            return Result.error("检查文件存在性失败：" + e.getMessage());
        }
    }

    /**
     * 获取支持的文件格式
     */
    @GetMapping("/supported-formats")
    @Operation(summary = "获取支持的文件格式", description = "获取支持的文件格式列表")
    public Result<Map<String, Object>> getSupportedFormats() {
        Map<String, Object> info = new HashMap<>();
        info.put("allowedExtensions", ALLOWED_EXTENSIONS);
        info.put("maxFileSize", MAX_FILE_SIZE);
        info.put("maxFileSizeMB", MAX_FILE_SIZE / (1024 * 1024));
        info.put("reviewMaxBatchCount", 5);
        info.put("suggestionMaxBatchCount", 3);
        info.put("reviewStorageFolder", REVIEW_IMAGES_FOLDER);
        info.put("suggestionStorageFolder", ImagePathConstants.SUGGESTION_IMAGES);
        
        return Result.success(info, "获取支持格式成功");
    }

    // ==================== 私有辅助方法 ====================

    /**
     * 生成建议图片唯一文件名
     */
    private String generateSuggestionFileName(String extension) {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String uuid = UUID.randomUUID().toString().replace("-", "").substring(0, 8);
        return "suggestion_" + timestamp + "_" + uuid + "." + extension;
    }

    /**
     * 生成评价图片唯一文件名
     */
    private String generateUniqueFileName(String extension) {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String uuid = UUID.randomUUID().toString().replace("-", "").substring(0, 8);
        return "review_" + timestamp + "_" + uuid + "." + extension;
    }

    /**
     * 获取文件扩展名
     */
    private String getFileExtension(String fileName) {
        if (fileName == null || fileName.lastIndexOf(".") == -1) {
            return "";
        }
        return fileName.substring(fileName.lastIndexOf(".") + 1);
    }

    /**
     * 健康检查接口
     */
    @GetMapping("/health")
    @Operation(summary = "健康检查", description = "检查文件上传服务状态")
    public Result<Map<String, Object>> health() {
        try {
            Map<String, Object> status = new HashMap<>();
            status.put("serviceStatus", "正常");
            status.put("reviewStorageFolder", REVIEW_IMAGES_FOLDER);
            status.put("suggestionStorageFolder", ImagePathConstants.SUGGESTION_IMAGES);
            status.put("maxFileSize", MAX_FILE_SIZE);
            status.put("allowedExtensions", ALLOWED_EXTENSIONS);
            status.put("timestamp", LocalDateTime.now());

            return Result.success(status, "服务正常");

        } catch (Exception e) {
            log.error("健康检查失败", e);
            return Result.error("服务异常：" + e.getMessage());
        }
    }
} 