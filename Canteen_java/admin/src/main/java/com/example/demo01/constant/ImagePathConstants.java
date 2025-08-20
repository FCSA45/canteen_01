package com.example.demo01.constant;

/**
 * 图片上传路径常量
 * 所有路径都以admin开头，然后细分不同的业务模块
 */
public class ImagePathConstants {
    
    /**
     * 基础路径前缀
     */
    public static final String BASE_PATH = "admin";
    
    /**
     * 餐厅相关图片路径
     */
    public static final String RESTAURANT_IMAGES = BASE_PATH + "/restaurants/images";
    
    /**
     * 食堂相关图片路径
     */
    public static final String CANTEEN_IMAGES = BASE_PATH + "/canteens/images";
    
    /**
     * 菜品相关图片路径
     */
    public static final String DISH_IMAGES = BASE_PATH + "/dishes/images";
    
    /**
     * 窗口相关图片路径
     */
    public static final String WINDOW_IMAGES = BASE_PATH + "/windows/images";
    
    /**
     * 用户头像路径
     */
    public static final String AVATAR_IMAGES = BASE_PATH + "/avatars";
    
    /**
     * 通用图片路径
     */
    public static final String COMMON_IMAGES = BASE_PATH + "/common";
    
    /**
     * 活动/促销图片路径
     */
    public static final String PROMOTION_IMAGES = BASE_PATH + "/promotions";
    
    /**
     * 系统配置图片路径
     */
    public static final String SYSTEM_IMAGES = BASE_PATH + "/system";
    
    /**
     * 临时图片路径
     */
    public static final String TEMP_IMAGES = BASE_PATH + "/temp";
    
    /**
     * 根据业务类型获取对应的图片路径
     */
    public static String getImagePath(String type) {
        switch (type.toLowerCase()) {
            case "restaurant":
                return RESTAURANT_IMAGES;
            case "canteen":
                return CANTEEN_IMAGES;
            case "dish":
                return DISH_IMAGES;
            case "window":
                return WINDOW_IMAGES;
            case "avatar":
                return AVATAR_IMAGES;
            case "promotion":
                return PROMOTION_IMAGES;
            case "system":
                return SYSTEM_IMAGES;
            case "temp":
                return TEMP_IMAGES;
            default:
                return COMMON_IMAGES;
        }
    }
} 