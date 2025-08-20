package com.minio.service.impl;

import com.minio.config.MinioConfig;
import com.minio.service.FileStorageService;
import com.minio.vo.FileUploadResult;
import io.minio.*;
import io.minio.http.Method;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * Minio文件存储服务实现类
 */
@Service
public class MinioFileStorageServiceImpl implements FileStorageService {
    
    private static final Logger logger = LoggerFactory.getLogger(MinioFileStorageServiceImpl.class);
    
    @Autowired
    private MinioClient minioClient;
    
    @Autowired
    private MinioConfig minioConfig;
    
    @Override
    public FileUploadResult uploadFile(MultipartFile file, String folder) {
        String originalFilename = file.getOriginalFilename();
        String extension = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        String fileName = UUID.randomUUID().toString() + extension;
        return uploadFile(file, folder, fileName);
    }
    
    @Override
    public FileUploadResult uploadFile(MultipartFile file, String folder, String fileName) {
        try {
            ensureBucketExists();
            String objectName = folder + "/" + fileName;
            
            minioClient.putObject(
                PutObjectArgs.builder()
                    .bucket(minioConfig.getBucketName())
                    .object(objectName)
                    .stream(file.getInputStream(), file.getSize(), -1)
                    .contentType(file.getContentType())
                    .build()
            );
            
            String fileUrl = getFileUrl(objectName);
            logger.info("文件上传成功: {}", objectName);
            
            return new FileUploadResult(
                fileName,
                file.getOriginalFilename(),
                fileUrl,
                file.getSize(),
                file.getContentType(),
                minioConfig.getBucketName(),
                objectName
            );
            
        } catch (Exception e) {
            logger.error("文件上传失败: {}", e.getMessage(), e);
            throw new RuntimeException("文件上传失败: " + e.getMessage());
        }
    }
    
    @Override
    public FileUploadResult uploadFile(InputStream inputStream, String contentType, long fileSize, String folder, String fileName) {
        try {
            ensureBucketExists();
            String objectName = folder + "/" + fileName;
            
            minioClient.putObject(
                PutObjectArgs.builder()
                    .bucket(minioConfig.getBucketName())
                    .object(objectName)
                    .stream(inputStream, fileSize, -1)
                    .contentType(contentType)
                    .build()
            );
            
            String fileUrl = getFileUrl(objectName);
            logger.info("文件流上传成功: {}", objectName);
            
            return new FileUploadResult(
                fileName,
                fileName,
                fileUrl,
                fileSize,
                contentType,
                minioConfig.getBucketName(),
                objectName
            );
            
        } catch (Exception e) {
            logger.error("文件流上传失败: {}", e.getMessage(), e);
            throw new RuntimeException("文件流上传失败: " + e.getMessage());
        }
    }
    
    @Override
    public boolean deleteFile(String objectName) {
        try {
            minioClient.removeObject(
                RemoveObjectArgs.builder()
                    .bucket(minioConfig.getBucketName())
                    .object(objectName)
                    .build()
            );
            logger.info("文件删除成功: {}", objectName);
            return true;
        } catch (Exception e) {
            logger.error("文件删除失败: {}", e.getMessage(), e);
            return false;
        }
    }
    
    @Override
    public String getFileUrl(String objectName) {
        return minioConfig.getEndpoint() + "/" + minioConfig.getBucketName() + "/" + objectName;
    }
    
    @Override
    public String getPreSignedUrl(String objectName, int expiry) {
        try {
            return minioClient.getPresignedObjectUrl(
                GetPresignedObjectUrlArgs.builder()
                    .method(Method.GET)
                    .bucket(minioConfig.getBucketName())
                    .object(objectName)
                    .expiry(expiry, TimeUnit.SECONDS)
                    .build()
            );
        } catch (Exception e) {
            logger.error("生成预签名URL失败: {}", e.getMessage(), e);
            throw new RuntimeException("生成预签名URL失败: " + e.getMessage());
        }
    }
    
    @Override
    public boolean isFileExist(String objectName) {
        try {
            minioClient.statObject(
                StatObjectArgs.builder()
                    .bucket(minioConfig.getBucketName())
                    .object(objectName)
                    .build()
            );
            return true;
        } catch (Exception e) {
            return false;
        }
    }
    
    @Override
    public InputStream getFileStream(String objectName) {
        try {
            return minioClient.getObject(
                GetObjectArgs.builder()
                    .bucket(minioConfig.getBucketName())
                    .object(objectName)
                    .build()
            );
        } catch (Exception e) {
            logger.error("获取文件流失败: {}", e.getMessage(), e);
            throw new RuntimeException("获取文件流失败: " + e.getMessage());
        }
    }
    
    /**
     * 确保存储桶存在，如果不存在则创建
     */
    private void ensureBucketExists() {
        try {
            boolean bucketExists = minioClient.bucketExists(
                BucketExistsArgs.builder()
                    .bucket(minioConfig.getBucketName())
                    .build()
            );
            
            if (!bucketExists) {
                minioClient.makeBucket(
                    MakeBucketArgs.builder()
                        .bucket(minioConfig.getBucketName())
                        .build()
                );
                setBucketPolicy();
                logger.info("存储桶创建成功: {}", minioConfig.getBucketName());
            } else {
                // 即使bucket存在，也检查并确保策略正确
                ensureBucketPolicyCorrect();
            }
        } catch (Exception e) {
            logger.error("检查/创建存储桶失败: {}", e.getMessage(), e);
            throw new RuntimeException("检查/创建存储桶失败: " + e.getMessage());
        }
    }
    
    /**
     * 确保存储桶策略正确
     */
    private void ensureBucketPolicyCorrect() {
        try {
            String currentPolicy = minioClient.getBucketPolicy(
                GetBucketPolicyArgs.builder()
                    .bucket(minioConfig.getBucketName())
                    .build()
            );
            
            if (currentPolicy == null || currentPolicy.isEmpty() || !currentPolicy.contains("s3:GetObject")) {
                logger.warn("存储桶策略不正确或不存在，正在重新设置...");
                setBucketPolicy();
            } else {
                logger.info("存储桶策略验证通过");
            }
        } catch (Exception e) {
            logger.warn("策略检查失败，尝试重新设置: {}", e.getMessage());
            setBucketPolicy();
        }
    }
    
    /**
     * 设置存储桶策略为公开读
     */
    private void setBucketPolicy() {
        try {
            String policy = "{\n" +
                    "  \"Version\": \"2012-10-17\",\n" +
                    "  \"Statement\": [\n" +
                    "    {\n" +
                    "      \"Effect\": \"Allow\",\n" +
                    "      \"Principal\": \"*\",\n" +
                    "      \"Action\": \"s3:GetObject\",\n" +
                    "      \"Resource\": \"arn:aws:s3:::" + minioConfig.getBucketName() + "/*\"\n" +
                    "    }\n" +
                    "  ]\n" +
                    "}";
            
            minioClient.setBucketPolicy(
                SetBucketPolicyArgs.builder()
                    .bucket(minioConfig.getBucketName())
                    .config(policy)
                    .build()
            );
            
            logger.info("存储桶策略设置成功");
            
            // 验证策略是否生效 - 重试3次
            for (int i = 0; i < 3; i++) {
                try {
                    Thread.sleep(1000); // 等待1秒让策略生效
                    String currentPolicy = minioClient.getBucketPolicy(
                        GetBucketPolicyArgs.builder()
                            .bucket(minioConfig.getBucketName())
                            .build()
                    );
                    if (currentPolicy != null && !currentPolicy.isEmpty()) {
                        logger.info("存储桶策略验证成功");
                        return;
                    }
                } catch (Exception verifyException) {
                    logger.warn("策略验证失败，第{}次重试", i + 1);
                }
            }
            
        } catch (Exception e) {
            logger.error("设置存储桶策略失败: {}", e.getMessage(), e);
            // 策略设置失败，但不影响文件上传，只是可能影响公开访问
        }
    }
} 