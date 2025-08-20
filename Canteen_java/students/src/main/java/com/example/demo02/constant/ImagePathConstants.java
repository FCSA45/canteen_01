package com.example.demo02.constant;

/**
 * 学生端图片上传路径常量
 * 与admin和mobile模块保持路径命名一致性
 */
public class ImagePathConstants {
    
    /**
     * 基础路径前缀 - 学生端使用student作为基础路径
     */
    public static final String BASE_PATH = "student";
    
    /**
     * 建议反馈图片路径
     */
    public static final String SUGGESTION_IMAGES = BASE_PATH + "/suggestions/images";
    
    /**
     * 用户头像路径
     */
    public static final String AVATAR_IMAGES = BASE_PATH + "/avatars";
    
    /**
     * 评价图片路径
     */
    public static final String REVIEW_IMAGES = BASE_PATH + "/reviews/images";
    
    /**
     * 通用图片路径
     */
    public static final String COMMON_IMAGES = BASE_PATH + "/common";

    /**
     * 社区帖子图片路径
     */
    public static final String COMMUNITY_POST_IMAGES = BASE_PATH + "/community/posts/images";
    
    /**
     * 临时图片路径
     */
    public static final String TEMP_IMAGES = BASE_PATH + "/temp";
    
    /**
     * 根据业务类型获取对应的图片路径
     */
    public static String getImagePath(String type) {
        switch (type.toLowerCase()) {
            case "suggestion":
                return SUGGESTION_IMAGES;
            case "avatar":
                return AVATAR_IMAGES;
            case "review":
                return REVIEW_IMAGES;
            case "temp":
                return TEMP_IMAGES;
            default:
                return COMMON_IMAGES;
        }
    }
} 