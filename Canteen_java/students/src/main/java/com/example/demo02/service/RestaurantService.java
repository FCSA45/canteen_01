package com.example.demo02.service;

import com.example.demo02.dto.RestaurantDTO;
import com.example.demo02.Vo.RestaurantListVO;
import com.example.demo02.Vo.RestaurantDetailVO;

import java.util.List;

/**
 * 餐厅业务服务接口
 */
public interface RestaurantService {

    /**
     * 获取所有餐厅列表
     * @return 餐厅列表
     */
    List<RestaurantListVO> getAllRestaurants();

    /**
     * 获取营业中的餐厅列表
     * @return 营业中的餐厅列表
     */
    List<RestaurantListVO> getOpenRestaurants();

    /**
     * 根据餐厅ID获取餐厅详情
     * @param restaurantId 餐厅ID
     * @return 餐厅详情
     */
    RestaurantDetailVO getRestaurantDetail(Long restaurantId);

    /**
     * 根据状态获取餐厅列表
     * @param status 餐厅状态
     * @return 餐厅列表
     */
    List<RestaurantListVO> getRestaurantsByStatus(String status);

    /**
     * 搜索餐厅
     * @param keyword 搜索关键字
     * @return 搜索结果
     */
    List<RestaurantListVO> searchRestaurants(String keyword);

    /**
     * 获取高评分餐厅
     * @return 高评分餐厅列表
     */
    List<RestaurantListVO> getHighRatedRestaurants();

    /**
     * 根据地理位置获取附近餐厅
     * @param latitude 纬度
     * @param longitude 经度
     * @param radius 半径（米）
     * @return 附近餐厅列表
     */
    List<RestaurantListVO> getNearbyRestaurants(Double latitude, Double longitude, Integer radius);

    /**
     * 获取餐厅拥挤程度
     * @param restaurantId 餐厅ID
     * @return 拥挤程度
     */
    String getRestaurantCrowdLevel(Long restaurantId);

    /**
     * 检查餐厅是否营业
     * @param restaurantId 餐厅ID
     * @return 是否营业
     */
    Boolean isRestaurantOpen(Long restaurantId);

    /**
     * 获取餐厅状态
     * @param restaurantId 餐厅ID
     * @return 餐厅状态
     */
    String getRestaurantStatus(Long restaurantId);

    /**
     * 获取餐厅楼层信息
     * @param restaurantId 餐厅ID
     * @return 楼层信息列表
     */
    List<RestaurantDetailVO.FloorVO> getRestaurantFloors(Long restaurantId);

    /**
     * 获取餐厅统计信息
     * @param restaurantId 餐厅ID
     * @return 餐厅统计信息
     */
    RestaurantDetailVO getRestaurantStats(Long restaurantId);

    /**
     * 获取热门餐厅
     * @param limit 限制数量
     * @return 热门餐厅列表
     */
    List<RestaurantListVO> getPopularRestaurants(Integer limit);

    /**
     * 获取餐厅客流信息
     * @param restaurantId 餐厅ID
     * @return 客流信息
     */
    Object getRestaurantTraffic(Long restaurantId);

    /**
     * 获取餐厅营业时间
     * @param restaurantId 餐厅ID
     * @return 营业时间信息
     */
    Object getRestaurantBusinessHours(Long restaurantId);

    /**
     * 根据评分范围获取餐厅
     * @param minRating 最低评分
     * @param maxRating 最高评分
     * @return 餐厅列表
     */
    List<RestaurantListVO> getRestaurantsByRatingRange(Double minRating, Double maxRating);

    /**
     * 获取用户收藏的餐厅
     * @param userId 用户ID
     * @return 收藏餐厅列表
     */
    List<RestaurantListVO> getUserFavoriteRestaurants(Long userId);

    /**
     * 切换餐厅收藏状态
     * @param userId 用户ID
     * @param restaurantId 餐厅ID
     * @param isFavorite 是否收藏
     * @return 操作结果
     */
    Boolean toggleRestaurantFavorite(Long userId, Long restaurantId, Boolean isFavorite);
} 