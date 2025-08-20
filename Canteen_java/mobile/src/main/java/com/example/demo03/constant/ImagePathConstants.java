package com.example.demo03.constant;

/**
 * 图片上传路径常量
 * 移动端图片路径，确保与admin模块路径一致
 */
public class ImagePathConstants {
    
    /**
     * 基础路径前缀 - 使用admin作为基础路径以保持一致性
     */
    public static final String BASE_PATH = "admin";
    
    /**
     * 窗口相关图片路径 - 与admin模块保持一致
     */
    public static final String WINDOW_IMAGES = BASE_PATH + "/windows/images";
    
    /**
     * 菜品相关图片路径 - 与admin模块保持一致
     */
    public static final String DISH_IMAGES = BASE_PATH + "/dishes/images";
    
    /**
     * 用户头像路径
     */
    public static final String AVATAR_IMAGES = BASE_PATH + "/avatars";
    
    /**
     * 通用图片路径
     */
    public static final String COMMON_IMAGES = BASE_PATH + "/common";
    
    /**
     * 临时图片路径
     */
    public static final String TEMP_IMAGES = BASE_PATH + "/temp";
    
    /**
     * 根据业务类型获取对应的图片路径
     */
    public static String getImagePath(String type) {
        switch (type.toLowerCase()) {
            case "window":
                return WINDOW_IMAGES;
            case "dish":
                return DISH_IMAGES;
            case "avatar":
                return AVATAR_IMAGES;
            case "temp":
                return TEMP_IMAGES;
            default:
                return COMMON_IMAGES;
        }
    }
} 