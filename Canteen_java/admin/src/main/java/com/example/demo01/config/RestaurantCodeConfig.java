package com.example.demo01.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * 餐厅代码配置
 * 
 * @author Admin
 * @since 2024-12-19
 */
@Component
@ConfigurationProperties(prefix = "restaurant.code")
public class RestaurantCodeConfig {

    /**
     * 餐厅代码映射表
     * key: 餐厅ID, value: 餐厅代码前缀
     */
    private Map<String, String> mapping = new HashMap<>();

    /**
     * 默认餐厅代码前缀（当餐厅ID不在映射表中时使用）
     */
    private String defaultPrefix = "CT";

    /**
     * 工号长度（不包含前缀和年份）
     */
    private int codeLength = 3;

    /**
     * 是否包含年份
     */
    private boolean includeYear = true;

    public RestaurantCodeConfig() {
        initDefaultMapping();
    }

    /**
     * 初始化默认的餐厅代码映射
     */
    private void initDefaultMapping() {
        // 默认餐厅代码映射
        mapping.put("1", "CT01");  // 中央食堂1号餐厅
        mapping.put("2", "CT02");  // 中央食堂2号餐厅  
        mapping.put("3", "WY01");  // 雅园餐厅1号
        mapping.put("4", "WY02");  // 雅园餐厅2号
        mapping.put("5", "DX01");  // 大学生餐厅1号
        mapping.put("6", "DX02");  // 大学生餐厅2号
        mapping.put("7", "JT01");  // 教工餐厅1号
        mapping.put("8", "MS01");  // 清真餐厅1号
        mapping.put("9", "XT01");  // 西餐厅1号
        mapping.put("10", "KF01"); // 咖啡厅1号
    }

    /**
     * 根据餐厅ID获取代码前缀
     * 
     * @param restaurantId 餐厅ID
     * @return 代码前缀
     */
    public String getCodePrefix(Long restaurantId) {
        if (restaurantId == null) {
            return defaultPrefix;
        }
        
        String prefix = mapping.get(restaurantId.toString());
        if (prefix == null || prefix.trim().isEmpty()) {
            // 如果没有配置，根据餐厅ID生成默认前缀
            prefix = generateDefaultPrefix(restaurantId);
        }
        
        return prefix;
    }

    /**
     * 生成默认前缀（当配置中没有指定时）
     * 
     * @param restaurantId 餐厅ID
     * @return 生成的默认前缀
     */
    private String generateDefaultPrefix(Long restaurantId) {
        // 格式：CT + 两位数字的餐厅ID（不足两位前面补0）
        return String.format("%s%02d", defaultPrefix, restaurantId);
    }

    /**
     * 添加或更新餐厅代码映射
     * 
     * @param restaurantId 餐厅ID
     * @param codePrefix 代码前缀
     */
    public void addMapping(String restaurantId, String codePrefix) {
        if (restaurantId != null && codePrefix != null && !codePrefix.trim().isEmpty()) {
            mapping.put(restaurantId, codePrefix.trim().toUpperCase());
        }
    }

    /**
     * 移除餐厅代码映射
     * 
     * @param restaurantId 餐厅ID
     */
    public void removeMapping(String restaurantId) {
        mapping.remove(restaurantId);
    }

    /**
     * 验证代码前缀格式
     * 
     * @param codePrefix 代码前缀
     * @return 是否有效
     */
    public boolean isValidCodePrefix(String codePrefix) {
        if (codePrefix == null || codePrefix.trim().isEmpty()) {
            return false;
        }
        
        // 代码前缀应该是2-6位字母数字组合
        return codePrefix.matches("^[A-Z0-9]{2,6}$");
    }

    // Getters and Setters
    public Map<String, String> getMapping() {
        return mapping;
    }

    public void setMapping(Map<String, String> mapping) {
        this.mapping = mapping != null ? mapping : new HashMap<>();
    }

    public String getDefaultPrefix() {
        return defaultPrefix;
    }

    public void setDefaultPrefix(String defaultPrefix) {
        this.defaultPrefix = defaultPrefix != null ? defaultPrefix : "CT";
    }

    public int getCodeLength() {
        return codeLength;
    }

    public void setCodeLength(int codeLength) {
        this.codeLength = Math.max(codeLength, 3); // 最少3位
    }

    public boolean isIncludeYear() {
        return includeYear;
    }

    public void setIncludeYear(boolean includeYear) {
        this.includeYear = includeYear;
    }
}