package com.example.demo01.controller;

import com.example.demo01.constant.ImagePathConstants;
import com.example.demo01.util.MinioImageUploadUtil;
import com.example.demo01.util.JwtUtil;
import com.example.demo01.service.AdminUsersService;
import com.minio.service.FileStorageService;
import com.minio.vo.FileUploadResult;
import com.result.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import jakarta.servlet.http.HttpServletRequest;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * MinIO图片上传控制器
 */
@RestController
@RequestMapping("/admin/upload")
public class MinioFileUploadController {
    
    @Autowired
    private FileStorageService fileStorageService;
    
    @Autowired
    private MinioImageUploadUtil imageUploadUtil;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @Autowired
    private AdminUsersService adminUsersService;
    
    /**
     * 上传单张图片到指定业务模块
     * @param file 图片文件
     * @param type 业务类型（restaurant, canteen, dish, window, avatar, common等）
     */
    @PostMapping("/image")
    public Result<Map<String, Object>> uploadImage(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "type", defaultValue = "common") String type) {
        try {
            // 验证图片文件
            imageUploadUtil.validateImageFile(file);
            
            // 获取对应的上传路径
            String uploadPath = ImagePathConstants.getImagePath(type);
            
            // 生成唯一文件名
            String fileName = imageUploadUtil.generateUniqueFileName(file.getOriginalFilename());
            
            // 上传到MinIO
            FileUploadResult result = fileStorageService.uploadFile(file, uploadPath, fileName);
            
            // 构建返回数据
            Map<String, Object> data = new HashMap<>();
            data.put("url", result.getFileUrl());
            data.put("fileName", result.getFileName());
            data.put("originalName", result.getOriginalName());
            data.put("fileSize", result.getFileSize());
            data.put("objectName", result.getObjectName());
            
            return Result.success(data, "图片上传成功");
        } catch (Exception e) {
            return Result.error("图片上传失败：" + e.getMessage());
        }
    }
    
    /**
     * 上传多张图片到指定业务模块
     * @param files 图片文件数组
     * @param type 业务类型
     */
    @PostMapping("/images")
    public Result<List<Map<String, Object>>> uploadImages(
            @RequestParam("files") MultipartFile[] files,
            @RequestParam(value = "type", defaultValue = "common") String type) {
        
        List<Map<String, Object>> results = new ArrayList<>();
        List<String> errors = new ArrayList<>();
        
        // 获取对应的上传路径
        String uploadPath = ImagePathConstants.getImagePath(type);
        
        for (MultipartFile file : files) {
            try {
                // 验证图片文件
                imageUploadUtil.validateImageFile(file);
                
                // 生成唯一文件名
                String fileName = imageUploadUtil.generateUniqueFileName(file.getOriginalFilename());
                
                // 上传到MinIO
                FileUploadResult result = fileStorageService.uploadFile(file, uploadPath, fileName);
                
                // 构建返回数据
                Map<String, Object> data = new HashMap<>();
                data.put("url", result.getFileUrl());
                data.put("fileName", result.getFileName());
                data.put("originalName", result.getOriginalName());
                data.put("fileSize", result.getFileSize());
                data.put("objectName", result.getObjectName());
                
                results.add(data);
            } catch (Exception e) {
                errors.add(file.getOriginalFilename() + ": " + e.getMessage());
            }
        }
        
        if (!errors.isEmpty()) {
            return Result.error("部分图片上传失败：" + String.join("; ", errors));
        }
        
        return Result.success(results, "图片上传成功");
    }
    
    /**
     * 专门用于餐厅图片上传
     * @param file 图片文件
     * @param restaurantName 餐厅名称（可选，用于指定文件名）
     */
    @PostMapping("/restaurant/image")
    public Result<Map<String, Object>> uploadRestaurantImage(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "restaurantName", required = false) String restaurantName) {
        try {
            imageUploadUtil.validateImageFile(file);
            
            String fileName;
            String uploadPath = ImagePathConstants.RESTAURANT_IMAGES;
            
            // 如果提供了餐厅名称，使用餐厅名称作为文件名
            if (restaurantName != null && !restaurantName.trim().isEmpty()) {
                // 处理餐厅名称，移除特殊字符，用下划线替换空格
                String safeName = restaurantName.trim()
                        .replaceAll("[\\s　]+", "_") // 替换空格为下划线
                        .replaceAll("[\\\\/:*?\"<>|]", ""); // 移除文件名不允许的字符
                
                // 获取文件扩展名
                String extension = imageUploadUtil.getFileExtension(file.getOriginalFilename());
                
                // 生成带时间戳的文件名，避免重名
                fileName = safeName + "_" + System.currentTimeMillis() + "." + extension;
            } else {
                // 没有提供餐厅名称，使用默认的文件名生成方式
                fileName = imageUploadUtil.generateUniqueFileName(file.getOriginalFilename(), "restaurant");
            }
            
            // 上传到MinIO
            FileUploadResult result = fileStorageService.uploadFile(file, uploadPath, fileName);
            
            Map<String, Object> data = new HashMap<>();
            data.put("url", result.getFileUrl());
            data.put("fileName", result.getFileName());
            data.put("originalName", result.getOriginalName());
            data.put("fileSize", result.getFileSize());
            data.put("objectName", result.getObjectName());
            
            return Result.success(data, "餐厅图片上传成功");
        } catch (Exception e) {
            return Result.error("餐厅图片上传失败：" + e.getMessage());
        }
    }
    
    /**
     * 删除图片
     * @param url 图片URL
     */
    @DeleteMapping("/image")
    public Result<String> deleteImage(@RequestParam("url") String imageUrl) {
        try {
            // 从URL中提取object name
            String objectName = imageUploadUtil.extractObjectNameFromUrl(imageUrl);
            if (objectName == null) {
                return Result.error("无效的图片URL");
            }
            
            boolean success = fileStorageService.deleteFile(objectName);
            if (success) {
                return Result.success("图片删除成功");
            } else {
                return Result.error("图片删除失败：文件不存在或删除失败");
            }
        } catch (Exception e) {
            return Result.error("图片删除失败：" + e.getMessage());
        }
    }
    
    /**
     * 批量删除图片
     * @param urls 图片URL列表
     */
    @DeleteMapping("/images")
    public Result<Map<String, Object>> deleteImages(@RequestBody List<String> urls) {
        List<String> successUrls = new ArrayList<>();
        List<String> failedUrls = new ArrayList<>();
        
        for (String url : urls) {
            try {
                String objectName = imageUploadUtil.extractObjectNameFromUrl(url);
                if (objectName != null && fileStorageService.deleteFile(objectName)) {
                    successUrls.add(url);
                } else {
                    failedUrls.add(url);
                }
            } catch (Exception e) {
                failedUrls.add(url);
            }
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("successCount", successUrls.size());
        result.put("failedCount", failedUrls.size());
        result.put("successUrls", successUrls);
        result.put("failedUrls", failedUrls);
        
        if (failedUrls.isEmpty()) {
            return Result.success(result, "所有图片删除成功");
        } else {
            return Result.success(result, "部分图片删除失败");
        }
    }

    /**
     * 上传用户头像并更新用户信息
     * @param file 头像文件
     * @param request HTTP请求
     */
    @PostMapping("/avatar")
    public Result<Map<String, Object>> uploadAvatar(
            @RequestParam("file") MultipartFile file,
            HttpServletRequest request) {
        try {
            // 获取token并验证用户身份
            String token = request.getHeader("Authorization");
            if (token != null && token.startsWith("Bearer ")) {
                token = token.substring(7);
            }
            
            if (token == null || token.trim().isEmpty()) {
                return Result.error("未提供认证token");
            }

            // 从token中获取用户ID
            Long userId = jwtUtil.getUserIdFromToken(token);
            if (userId == null) {
                return Result.error("无效的认证token");
            }

            // 验证图片文件
            imageUploadUtil.validateImageFile(file);
            
            // 设置头像上传路径
            String uploadPath = ImagePathConstants.getImagePath("avatar");
            
            // 生成唯一文件名，包含用户ID前缀
            String originalName = file.getOriginalFilename();
            String extension = imageUploadUtil.getFileExtension(originalName);
            String fileName = "avatar_" + userId + "_" + System.currentTimeMillis() + "." + extension;
            
            // 上传到MinIO
            FileUploadResult result = fileStorageService.uploadFile(file, uploadPath, fileName);
            
            // 更新用户头像信息
            boolean updateSuccess = adminUsersService.updateAvatar(userId, result.getFileUrl());
            if (!updateSuccess) {
                // 如果更新失败，尝试删除已上传的文件
                fileStorageService.deleteFile(result.getObjectName());
                return Result.error("更新用户头像信息失败");
            }
            
            // 构建返回数据
            Map<String, Object> data = new HashMap<>();
            data.put("url", result.getFileUrl());
            data.put("fileName", result.getFileName());
            data.put("originalName", result.getOriginalName());
            data.put("fileSize", result.getFileSize());
            data.put("objectName", result.getObjectName());
            
            return Result.success(data, "头像上传成功");
        } catch (Exception e) {
            return Result.error("头像上传失败：" + e.getMessage());
        }
    }
} 