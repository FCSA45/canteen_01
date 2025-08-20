package com.example.demo02.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.demo02.entity.Restaurant;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 餐厅数据访问接口
 */
@Mapper
public interface RestaurantMapper extends BaseMapper<Restaurant> {

    /**
     * 查询所有餐厅
     */
    List<Restaurant> selectAll();

    /**
     * 根据状态查询餐厅
     */
    List<Restaurant> selectByStatus(@Param("status") String status);

    /**
     * 搜索餐厅
     */
    List<Restaurant> searchByKeyword(@Param("keyword") String keyword);

    /**
     * 获取热门餐厅
     */
    List<Restaurant> selectPopular(@Param("limit") Integer limit);

    /**
     * 获取附近餐厅(暂时按排序返回)
     */
    List<Restaurant> selectNearby(@Param("limit") Integer limit);

    /**
     * 获取餐厅评分统计
     */
    Map<String, Object> selectRatingStats(@Param("restaurantId") Long restaurantId);

    /**
     * 获取餐厅统计信息
     */
    Map<String, Object> selectRestaurantStats(@Param("restaurantId") Long restaurantId);

    /**
     * 获取餐厅客流量数据
     */
    List<Map<String, Object>> selectTrafficData(@Param("restaurantId") Long restaurantId);

    /**
     * 检查用户是否收藏了餐厅
     */
    Boolean checkUserFavorite(@Param("userId") Long userId, @Param("restaurantId") Long restaurantId);

    /**
     * 添加用户收藏
     */
    void addUserFavorite(@Param("userId") Long userId, @Param("restaurantId") Long restaurantId);

    /**
     * 取消用户收藏
     */
    void removeUserFavorite(@Param("userId") Long userId, @Param("restaurantId") Long restaurantId);

    /**
     * 获取用户收藏的餐厅
     */
    List<Restaurant> selectUserFavorites(@Param("userId") Long userId);

    /**
     * 获取餐厅楼层信息
     */
    List<Map<String, Object>> selectRestaurantFloors(@Param("restaurantId") Long restaurantId);
} 