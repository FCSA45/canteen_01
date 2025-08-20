package com.example.demo01.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.entity.canteen.Restaurants;
import com.example.demo01.dto.RestaurantCreateDto;
import com.example.demo01.dto.RestaurantUpdateDto;
import com.example.demo01.pojo.vo.RestaurantVO;

import java.util.List;
import java.util.Map;

/**
* @author 35112
* @description 针对表【restaurants(餐厅表)】的数据库操作Service
* @createDate 2025-05-30 00:26:51
*/
public interface RestaurantsService extends IService<Restaurants> {

    /**
     * 获取餐厅列表（支持筛选）
     */
    List<Restaurants> getRestaurantList(String keyword, String status, Long canteenId);

    /**
     * 获取餐厅列表（带统计数据）
     */
    List<RestaurantVO> getRestaurantListWithStats(String keyword, String status, Long canteenId);

    /**
     * 创建餐厅
     */
    Restaurants createRestaurant(RestaurantCreateDto createDto);

    /**
     * 更新餐厅信息
     */
    Restaurants updateRestaurant(Long id, RestaurantUpdateDto updateDto);

    /**
     * 更新餐厅状态
     */
    void updateRestaurantStatus(Long id, String status);

    /**
     * 删除餐厅（软删除）
     */
    boolean deleteRestaurant(Long id);

    /**
     * 获取餐厅统计信息
     */
    Map<String, Object> getRestaurantStatistics();

    /**
     * 获取活跃状态的餐厅列表
     */
    List<Restaurants> getActiveRestaurants();
}
