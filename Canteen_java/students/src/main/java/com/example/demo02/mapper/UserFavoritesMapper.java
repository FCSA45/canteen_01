package com.example.demo02.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.entity.user.UserFavorites;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 用户收藏Mapper接口
 * @Entity com.entity.user.UserFavorites
 */
@Mapper
public interface UserFavoritesMapper extends BaseMapper<UserFavorites> {

    /**
     * 分页查询用户收藏列表
     * @param userId 用户ID
     * @param targetType 收藏类型
     * @param offset 偏移量
     * @param size 每页大小
     * @return 收藏列表
     */
    List<Map<String, Object>> getUserFavoritesPage(@Param("userId") Long userId, 
                                                   @Param("targetType") String targetType,
                                                   @Param("offset") Integer offset, 
                                                   @Param("size") Integer size);

    /**
     * 统计用户收藏数量
     * @param userId 用户ID
     * @param targetType 收藏类型
     * @return 收藏数量
     */
    Integer countUserFavorites(@Param("userId") Long userId, @Param("targetType") String targetType);

    /**
     * 检查是否已收藏
     * @param userId 用户ID
     * @param targetType 收藏类型
     * @param targetId 目标ID
     * @return 收藏记录数量
     */
    Integer checkFavoriteExists(@Param("userId") Long userId, 
                               @Param("targetType") String targetType, 
                               @Param("targetId") Long targetId);

    /**
     * 添加收藏（防重复）
     * @param userId 用户ID
     * @param targetType 收藏类型
     * @param targetId 目标ID
     * @return 影响行数
     */
    Integer addFavorite(@Param("userId") Long userId, 
                       @Param("targetType") String targetType, 
                       @Param("targetId") Long targetId);

    /**
     * 取消收藏
     * @param userId 用户ID
     * @param targetType 收藏类型
     * @param targetId 目标ID
     * @return 影响行数
     */
    Integer removeFavorite(@Param("userId") Long userId, 
                          @Param("targetType") String targetType, 
                          @Param("targetId") Long targetId);

    /**
     * 获取用户收藏统计
     * @param userId 用户ID
     * @return 收藏统计信息
     */
    Map<String, Object> getUserFavoriteStats(@Param("userId") Long userId);
} 