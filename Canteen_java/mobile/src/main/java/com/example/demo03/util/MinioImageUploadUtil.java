package com.example.demo03.util;

import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

/**
 * MinIO图片上传工具类
 * 从admin模块移植，确保功能一致
 */
@Component
public class MinioImageUploadUtil {
    
    /**
     * 允许的图片格式
     */
    private static final List<String> ALLOWED_IMAGE_TYPES = Arrays.asList(
        "jpg", "jpeg", "png", "gif", "webp", "bmp"
    );
    
    /**
     * 允许的图片MIME类型
     */
    private static final List<String> ALLOWED_MIME_TYPES = Arrays.asList(
        "image/jpeg", "image/png", "image/gif", "image/webp", "image/bmp"
    );
    
    /**
     * 默认最大文件大小：10MB
     */
    private static final long DEFAULT_MAX_FILE_SIZE = 10 * 1024 * 1024;
    
    /**
     * 验证图片文件
     */
    public void validateImageFile(MultipartFile file) {
        validateImageFile(file, DEFAULT_MAX_FILE_SIZE);
    }
    
    /**
     * 验证图片文件
     */
    public void validateImageFile(MultipartFile file, long maxFileSize) {
        // 检查文件是否为空
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("上传文件不能为空");
        }
        
        // 检查文件大小
        if (file.getSize() > maxFileSize) {
            throw new IllegalArgumentException("文件大小不能超过 " + (maxFileSize / 1024 / 1024) + "MB");
        }
        
        // 检查文件扩展名
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null) {
            throw new IllegalArgumentException("文件名不能为空");
        }
        
        String extension = getFileExtension(originalFilename).toLowerCase();
        if (!ALLOWED_IMAGE_TYPES.contains(extension)) {
            throw new IllegalArgumentException("不支持的图片格式，只支持：" + ALLOWED_IMAGE_TYPES);
        }
        
        // 检查MIME类型
        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_MIME_TYPES.contains(contentType.toLowerCase())) {
            throw new IllegalArgumentException("不支持的文件类型，只支持图片文件");
        }
    }
    
    /**
     * 生成唯一文件名
     */
    public String generateUniqueFileName(String originalFilename) {
        String extension = getFileExtension(originalFilename);
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        String uuid = UUID.randomUUID().toString().replace("-", "").substring(0, 8);
        return String.format("%s_%s.%s", timestamp, uuid, extension);
    }
    
    /**
     * 生成唯一文件名（带前缀）
     */
    public String generateUniqueFileName(String originalFilename, String prefix) {
        String extension = getFileExtension(originalFilename);
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        String uuid = UUID.randomUUID().toString().replace("-", "").substring(0, 8);
        return String.format("%s_%s_%s.%s", prefix, timestamp, uuid, extension);
    }
    
    /**
     * 获取文件扩展名
     */
    public String getFileExtension(String filename) {
        if (filename == null || !filename.contains(".")) {
            return "";
        }
        return filename.substring(filename.lastIndexOf(".") + 1);
    }
    
    /**
     * 从文件URL中提取object name
     */
    public String extractObjectNameFromUrl(String fileUrl) {
        try {
            // 示例URL: http://localhost:9000/bucket-name/admin/windows/images/20241219_143022_abc123.jpg
            // 需要提取: admin/windows/images/20241219_143022_abc123.jpg
            
            // 查找bucket名称后的路径
            int bucketIndex = fileUrl.indexOf('/', fileUrl.indexOf("://") + 3);
            if (bucketIndex == -1) return null;
            
            int pathIndex = fileUrl.indexOf('/', bucketIndex + 1);
            if (pathIndex == -1) return null;
            
            return fileUrl.substring(pathIndex + 1);
        } catch (Exception e) {
            return null;
        }
    }
    
    /**
     * 检查是否为有效的图片URL
     */
    public boolean isValidImageUrl(String url) {
        if (url == null || url.trim().isEmpty()) {
            return false;
        }
        
        String lowerUrl = url.toLowerCase();
        return ALLOWED_IMAGE_TYPES.stream().anyMatch(ext -> lowerUrl.endsWith("." + ext));
    }
} 