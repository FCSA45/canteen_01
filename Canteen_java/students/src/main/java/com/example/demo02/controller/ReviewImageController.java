package com.example.demo02.controller;


import com.result.Result;
import com.utils.JwtUtil;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;

/**
 * 评价图片上传控制器
 */
@RestController
@RequestMapping("/api/reviews")
@Tag(name = "评价图片管理")
@Slf4j
public class ReviewImageController {

    // 注意：需要实现MinioFileUploadService服务
    // @Autowired
    // private MinioFileUploadService minioFileUploadService;

    @PostMapping("/upload-images")
    @Operation(summary = "上传评价图片")
    public Result<List<String>> uploadReviewImages(
            @RequestParam("images") MultipartFile[] files,
            HttpServletRequest request) {
        try {
            // JWT认证
            String token = extractToken(request);
            if (token == null) {
                return Result.error("未登录，请先登录");
            }
            
            Long userId = JwtUtil.getUserId(token);
            if (userId == null) {
                return Result.error("认证失败，请重新登录");
            }
            
            if (files == null || files.length == 0) {
                return Result.error("请选择要上传的图片");
            }
            
            if (files.length > 9) {
                return Result.error("最多只能上传9张图片");
            }
            
            List<String> imageUrls = new ArrayList<>();
            
            for (MultipartFile file : files) {
                // 验证文件类型
                String contentType = file.getContentType();
                if (contentType == null || !contentType.startsWith("image/")) {
                    return Result.error("只能上传图片文件");
                }
                
                // 验证文件大小（5MB）
                if (file.getSize() > 5 * 1024 * 1024) {
                    return Result.error("图片大小不能超过5MB");
                }
                
                // TODO: 上传到MinIO (需要实现MinioFileUploadService)
                // String imageUrl = minioFileUploadService.uploadReviewImage(file, userId);
                String imageUrl = "temporary-url-" + file.getOriginalFilename(); // 临时返回
                imageUrls.add(imageUrl);
            }
            
            return Result.success(imageUrls);
            
        } catch (Exception e) {
            log.error("上传评价图片失败", e);
            return Result.error("上传图片失败：" + e.getMessage());
        }
    }

    /**
     * 提取JWT Token
     */
    private String extractToken(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            return authHeader.substring(7);
        }
        return null;
    }
} 