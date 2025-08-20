package com.example.demo02.service;

import com.result.Result;
import java.util.Map;

/**
 * 用户收藏服务接口
 */
public interface UserFavoriteService {
    
    /**
     * 获取用户收藏列表（分页）
     * @param userId 用户ID
     * @param page 页码
     * @param size 每页大小
     * @param type 收藏类型（dish/restaurant/window）
     * @return 分页的收藏列表
     */
    Result<Map<String, Object>> getUserFavorites(Long userId, Integer page, Integer size, String type);
    
    /**
     * 添加收藏
     * @param userId 用户ID
     * @param targetType 收藏类型
     * @param targetId 收藏目标ID
     * @return 添加结果
     */
    Result<String> addFavorite(Long userId, String targetType, Long targetId);
    
    /**
     * 取消收藏
     * @param userId 用户ID
     * @param targetType 收藏类型
     * @param targetId 收藏目标ID
     * @return 取消结果
     */
    Result<String> removeFavorite(Long userId, String targetType, Long targetId);
    
    /**
     * 检查是否已收藏
     * @param userId 用户ID
     * @param targetType 收藏类型
     * @param targetId 收藏目标ID
     * @return 是否已收藏
     */
    Result<Boolean> isFavorited(Long userId, String targetType, Long targetId);
    
    /**
     * 获取用户收藏统计
     * @param userId 用户ID
     * @return 收藏统计信息
     */
    Result<Map<String, Object>> getUserFavoriteStats(Long userId);
} 