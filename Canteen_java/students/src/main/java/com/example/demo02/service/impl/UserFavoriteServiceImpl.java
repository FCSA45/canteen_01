package com.example.demo02.service.impl;

import com.example.demo02.mapper.UserFavoritesMapper;
import com.example.demo02.service.UserFavoriteService;
import com.result.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * User Favorite Service Implementation
 */
@Slf4j
@Service
public class UserFavoriteServiceImpl implements UserFavoriteService {

    @Autowired
    private UserFavoritesMapper userFavoritesMapper;

    @Override
    public Result<Map<String, Object>> getUserFavorites(Long userId, Integer page, Integer size, String type) {
        try {
            log.info("Getting user favorites, userId: {}, page: {}, size: {}, type: {}", userId, page, size, type);
            
            if (page == null || page <= 0) page = 1;
            if (size == null || size <= 0) size = 10;
            
            int offset = (page - 1) * size;
            
            // Query favorites list
            List<Map<String, Object>> favorites = userFavoritesMapper.getUserFavoritesPage(
                userId, type, offset, size);
            
            // Query total count
            Integer total = userFavoritesMapper.countUserFavorites(userId, type);
            
            // Calculate pagination info
            int totalPages = (total + size - 1) / size;
            
            Map<String, Object> result = new HashMap<>();
            result.put("records", favorites);
            result.put("total", total);
            result.put("pages", totalPages);
            result.put("current", page);
            result.put("size", size);
            result.put("hasNext", page < totalPages);
            result.put("hasPrevious", page > 1);
            
            log.info("Get user favorites success, userId: {}, total: {}", userId, total);
            
            return Result.success(result);
        } catch (Exception e) {
            log.error("Get user favorites failed, userId: {}", userId, e);
            return Result.error("Get favorites list failed: " + e.getMessage());
        }
    }

    @Override
    public Result<String> addFavorite(Long userId, String targetType, Long targetId) {
        try {
            log.info("Adding favorite, userId: {}, type: {}, targetId: {}", userId, targetType, targetId);
            
            // Parameter validation
            if (userId == null || targetId == null || targetType == null || targetType.trim().isEmpty()) {
                return Result.error("Parameters cannot be empty");
            }
            
            // Validate target type
            if (!isValidTargetType(targetType)) {
                return Result.error("Unsupported favorite type: " + targetType);
            }
            
            // Check if already favorited
            Integer existCount = userFavoritesMapper.checkFavoriteExists(userId, targetType, targetId);
            if (existCount > 0) {
                return Result.error("Already favorited");
            }
            
            // Add favorite
            int result = userFavoritesMapper.addFavorite(userId, targetType, targetId);
            
            if (result > 0) {
                log.info("Add favorite success, userId: {}, type: {}, targetId: {}", userId, targetType, targetId);
                return Result.success("Favorite added successfully");
            } else {
                return Result.error("Add favorite failed");
            }
            
        } catch (Exception e) {
            log.error("Add favorite failed, userId: {}, type: {}, targetId: {}", userId, targetType, targetId, e);
            return Result.error("Add favorite failed: " + e.getMessage());
        }
    }

    @Override
    public Result<String> removeFavorite(Long userId, String targetType, Long targetId) {
        try {
            log.info("Removing favorite, userId: {}, type: {}, targetId: {}", userId, targetType, targetId);
            
            // Parameter validation
            if (userId == null || targetId == null || targetType == null || targetType.trim().isEmpty()) {
                return Result.error("Parameters cannot be empty");
            }
            
            // Validate target type
            if (!isValidTargetType(targetType)) {
                return Result.error("Unsupported favorite type: " + targetType);
            }
            
            // Check if favorited
            Integer existCount = userFavoritesMapper.checkFavoriteExists(userId, targetType, targetId);
            if (existCount == 0) {
                return Result.error("Not favorited yet");
            }
            
            // Remove favorite
            int result = userFavoritesMapper.removeFavorite(userId, targetType, targetId);
            
            if (result > 0) {
                log.info("Remove favorite success, userId: {}, type: {}, targetId: {}", userId, targetType, targetId);
                return Result.success("Favorite removed successfully");
            } else {
                return Result.error("Remove favorite failed");
            }
            
        } catch (Exception e) {
            log.error("Remove favorite failed, userId: {}, type: {}, targetId: {}", userId, targetType, targetId, e);
            return Result.error("Remove favorite failed: " + e.getMessage());
        }
    }

    @Override
    public Result<Boolean> isFavorited(Long userId, String targetType, Long targetId) {
        try {
            log.info("Checking favorite status, userId: {}, type: {}, targetId: {}", userId, targetType, targetId);
            
            // Parameter validation
            if (userId == null || targetId == null || targetType == null || targetType.trim().isEmpty()) {
                return Result.error("Parameters cannot be empty");
            }
            
            // Validate target type
            if (!isValidTargetType(targetType)) {
                return Result.error("Unsupported favorite type: " + targetType);
            }
            
            // Check favorite status
            Integer existCount = userFavoritesMapper.checkFavoriteExists(userId, targetType, targetId);
            boolean isFavorited = existCount > 0;
            
            log.info("Check favorite status completed, userId: {}, type: {}, targetId: {}, isFavorited: {}", 
                    userId, targetType, targetId, isFavorited);
            
            return Result.success(isFavorited);
            
        } catch (Exception e) {
            log.error("Check favorite status failed, userId: {}, type: {}, targetId: {}", userId, targetType, targetId, e);
            return Result.error("Check favorite status failed: " + e.getMessage());
        }
    }

    @Override
    public Result<Map<String, Object>> getUserFavoriteStats(Long userId) {
        try {
            log.info("Getting user favorite stats, userId: {}", userId);
            
            if (userId == null) {
                return Result.error("User ID cannot be empty");
            }
            
            // Get favorite statistics
            Map<String, Object> stats = userFavoritesMapper.getUserFavoriteStats(userId);
            
            if (stats == null) {
                stats = new HashMap<>();
                stats.put("totalFavorites", 0);
                stats.put("dishCount", 0);
                stats.put("restaurantCount", 0);
                stats.put("windowCount", 0);
                stats.put("lastFavoriteDate", null);
            }
            
            // Add extra statistics info
            stats.put("userId", userId);
            
            log.info("Get user favorite stats success, userId: {}, totalFavorites: {}", userId, stats.get("totalFavorites"));
            
            return Result.success(stats);
            
        } catch (Exception e) {
            log.error("Get user favorite stats failed, userId: {}", userId, e);
            return Result.error("Get favorite stats failed: " + e.getMessage());
        }
    }

    /**
     * Validate if target type is valid
     * @param targetType favorite type
     * @return whether valid
     */
    private boolean isValidTargetType(String targetType) {
        return "dish".equals(targetType) || 
               "restaurant".equals(targetType) || 
               "window".equals(targetType);
    }
} 