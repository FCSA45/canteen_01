package com.minio.service;

import com.minio.vo.FileUploadResult;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;

/**
 * 文件存储服务接口
 */
public interface FileStorageService {
    
    /**
     * 上传文件
     * @param file 文件
     * @param folder 文件夹路径（如：avatars, images等）
     * @return 上传结果
     */
    FileUploadResult uploadFile(MultipartFile file, String folder);
    
    /**
     * 上传文件（指定文件名）
     * @param file 文件
     * @param folder 文件夹路径
     * @param fileName 指定的文件名
     * @return 上传结果
     */
    FileUploadResult uploadFile(MultipartFile file, String folder, String fileName);
    
    /**
     * 上传文件流
     * @param inputStream 文件流
     * @param contentType 文件类型
     * @param fileSize 文件大小
     * @param folder 文件夹路径
     * @param fileName 文件名
     * @return 上传结果
     */
    FileUploadResult uploadFile(InputStream inputStream, String contentType, long fileSize, String folder, String fileName);
    
    /**
     * 删除文件
     * @param objectName 对象名称（文件路径）
     * @return 是否删除成功
     */
    boolean deleteFile(String objectName);
    
    /**
     * 获取文件访问URL
     * @param objectName 对象名称（文件路径）
     * @return 文件访问URL
     */
    String getFileUrl(String objectName);
    
    /**
     * 获取文件临时访问URL（带过期时间）
     * @param objectName 对象名称（文件路径）
     * @param expiry 过期时间（秒）
     * @return 临时访问URL
     */
    String getPreSignedUrl(String objectName, int expiry);
    
    /**
     * 检查文件是否存在
     * @param objectName 对象名称（文件路径）
     * @return 文件是否存在
     */
    boolean isFileExist(String objectName);
    
    /**
     * 获取文件输入流
     * @param objectName 对象名称（文件路径）
     * @return 文件输入流
     */
    InputStream getFileStream(String objectName);
} 