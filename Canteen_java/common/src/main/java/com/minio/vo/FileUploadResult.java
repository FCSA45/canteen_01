package com.minio.vo;

/**
 * 文件上传结果VO
 */
public class FileUploadResult {
    
    /**
     * 上传是否成功
     */
    private boolean success;
    
    /**
     * 错误消息
     */
    private String message;
    
    /**
     * 文件名
     */
    private String fileName;
    
    /**
     * 文件原始名称
     */
    private String originalName;
    
    /**
     * 文件访问URL
     */
    private String fileUrl;
    
    /**
     * 文件大小（字节）
     */
    private Long fileSize;
    
    /**
     * 文件类型
     */
    private String contentType;
    
    /**
     * 存储桶名称
     */
    private String bucketName;
    
    /**
     * 文件在存储桶中的路径
     */
    private String objectName;
    
    public FileUploadResult() {}
    
    public FileUploadResult(String fileName, String originalName, String fileUrl, 
                           Long fileSize, String contentType, String bucketName, String objectName) {
        this.success = true;
        this.fileName = fileName;
        this.originalName = originalName;
        this.fileUrl = fileUrl;
        this.fileSize = fileSize;
        this.contentType = contentType;
        this.bucketName = bucketName;
        this.objectName = objectName;
    }
    
    /**
     * 创建成功结果
     */
    public static FileUploadResult success(String fileName, String originalName, String fileUrl, 
                                         Long fileSize, String contentType, String bucketName, String objectName) {
        return new FileUploadResult(fileName, originalName, fileUrl, fileSize, contentType, bucketName, objectName);
    }
    
    /**
     * 创建失败结果
     */
    public static FileUploadResult error(String message) {
        FileUploadResult result = new FileUploadResult();
        result.success = false;
        result.message = message;
        return result;
    }
    
    public boolean isSuccess() {
        return success;
    }
    
    public void setSuccess(boolean success) {
        this.success = success;
    }
    
    public String getMessage() {
        return message;
    }
    
    public void setMessage(String message) {
        this.message = message;
    }
    
    /**
     * 获取文件URL（兼容getUrl()方法调用）
     */
    public String getUrl() {
        return fileUrl;
    }
    
    public String getFileName() {
        return fileName;
    }
    
    public void setFileName(String fileName) {
        this.fileName = fileName;
    }
    
    public String getOriginalName() {
        return originalName;
    }
    
    public void setOriginalName(String originalName) {
        this.originalName = originalName;
    }
    
    public String getFileUrl() {
        return fileUrl;
    }
    
    public void setFileUrl(String fileUrl) {
        this.fileUrl = fileUrl;
    }
    
    public Long getFileSize() {
        return fileSize;
    }
    
    public void setFileSize(Long fileSize) {
        this.fileSize = fileSize;
    }
    
    public String getContentType() {
        return contentType;
    }
    
    public void setContentType(String contentType) {
        this.contentType = contentType;
    }
    
    public String getBucketName() {
        return bucketName;
    }
    
    public void setBucketName(String bucketName) {
        this.bucketName = bucketName;
    }
    
    public String getObjectName() {
        return objectName;
    }
    
    public void setObjectName(String objectName) {
        this.objectName = objectName;
    }
    
    @Override
    public String toString() {
        return "FileUploadResult{" +
                "success=" + success +
                ", message='" + message + '\'' +
                ", fileName='" + fileName + '\'' +
                ", originalName='" + originalName + '\'' +
                ", fileUrl='" + fileUrl + '\'' +
                ", fileSize=" + fileSize +
                ", contentType='" + contentType + '\'' +
                ", bucketName='" + bucketName + '\'' +
                ", objectName='" + objectName + '\'' +
                '}';
    }
} 