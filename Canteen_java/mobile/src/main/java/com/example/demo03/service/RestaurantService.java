package com.example.demo03.service;

import com.entity.canteen.Restaurants;


import java.util.List;
import java.util.Map;

/**
 * 餐厅服务接口
 */
public interface RestaurantService {
    
    /**
     * 查询所有餐厅列表（包含楼层信息）
     * @return 餐厅列表
     */
    List<Map<String, Object>> getRestaurantList();
    
    /**
     * 根据餐厅ID查询餐厅详情（包含窗口信息）
     * @param restaurantId 餐厅ID
     * @return 餐厅详情
     */
    Map<String, Object> getRestaurantDetail(Long restaurantId);
    
    /**
     * 查询餐厅的窗口列表
     * @param restaurantId 餐厅ID
     * @return 窗口列表
     */
    List<Map<String, Object>> getRestaurantWindows(Long restaurantId);
    
    /**
     * 查询餐厅统计信息
     * @param restaurantId 餐厅ID
     * @return 统计信息
     */
    Map<String, Object> getRestaurantStats(Long restaurantId);
    
    /**
     * 根据楼层查询餐厅列表
     * @param floor 楼层
     * @return 餐厅列表
     */
    List<Map<String, Object>> getRestaurantsByFloor(Integer floor);
    
    /**
     * 查询活跃餐厅列表（有营业窗口的餐厅）
     * @return 活跃餐厅列表
     */
    List<Map<String, Object>> getActiveRestaurants();
    
    /**
     * 查询餐厅营业时间
     * @param restaurantId 餐厅ID
     * @return 营业时间信息
     */
    Map<String, Object> getRestaurantHours(Long restaurantId);
    
    /**
     * 更新餐厅信息
     * @param restaurant 餐厅信息
     * @return 是否成功
     */
    boolean updateRestaurant(Restaurants restaurant);
    
    /**
     * 批量查询餐厅基本信息
     * @param restaurantIds 餐厅ID列表
     * @return 餐厅信息列表
     */
    List<Map<String, Object>> getRestaurantsByIds(List<Long> restaurantIds);
    
    /**
     * 根据ID查询餐厅
     * @param id 餐厅ID
     * @return 餐厅信息
     */
    Restaurants getById(Long id);
} 