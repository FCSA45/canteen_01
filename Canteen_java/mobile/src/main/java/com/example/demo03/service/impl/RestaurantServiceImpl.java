package com.example.demo03.service.impl;


import com.entity.canteen.Restaurants;
import com.example.demo03.mapper.RestaurantMapper;
import com.example.demo03.service.RestaurantService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

/**
 * 餐厅服务实现类
 */
@Service
@Transactional
public class RestaurantServiceImpl implements RestaurantService {
    
    @Autowired
    private RestaurantMapper restaurantMapper;
    
    @Override
    public List<Map<String, Object>> getRestaurantList() {
        try {
            return restaurantMapper.selectRestaurantList();
        } catch (Exception e) {
            throw new RuntimeException("获取餐厅列表失败：" + e.getMessage(), e);
        }
    }
    
    @Override
    public Map<String, Object> getRestaurantDetail(Long restaurantId) {
        if (restaurantId == null) {
            throw new IllegalArgumentException("餐厅ID不能为空");
        }
        
        try {
            Map<String, Object> detail = restaurantMapper.selectRestaurantDetail(restaurantId);
            if (detail == null) {
                throw new RuntimeException("餐厅不存在");
            }
            return detail;
        } catch (Exception e) {
            throw new RuntimeException("获取餐厅详情失败：" + e.getMessage(), e);
        }
    }
    
    @Override
    public List<Map<String, Object>> getRestaurantWindows(Long restaurantId) {
        if (restaurantId == null) {
            throw new IllegalArgumentException("餐厅ID不能为空");
        }
        
        try {
            return restaurantMapper.selectRestaurantWindows(restaurantId);
        } catch (Exception e) {
            throw new RuntimeException("获取餐厅窗口列表失败：" + e.getMessage(), e);
        }
    }
    
    @Override
    public Map<String, Object> getRestaurantStats(Long restaurantId) {
        if (restaurantId == null) {
            throw new IllegalArgumentException("餐厅ID不能为空");
        }
        
        try {
            return restaurantMapper.selectRestaurantStats(restaurantId);
        } catch (Exception e) {
            throw new RuntimeException("获取餐厅统计信息失败：" + e.getMessage(), e);
        }
    }
    
    @Override
    public List<Map<String, Object>> getRestaurantsByFloor(Integer floor) {
        if (floor == null) {
            throw new IllegalArgumentException("楼层不能为空");
        }
        
        try {
            return restaurantMapper.selectRestaurantsByFloor(floor);
        } catch (Exception e) {
            throw new RuntimeException("获取楼层餐厅列表失败：" + e.getMessage(), e);
        }
    }
    
    @Override
    public List<Map<String, Object>> getActiveRestaurants() {
        try {
            return restaurantMapper.selectActiveRestaurants();
        } catch (Exception e) {
            throw new RuntimeException("获取活跃餐厅列表失败：" + e.getMessage(), e);
        }
    }
    
    @Override
    public Map<String, Object> getRestaurantHours(Long restaurantId) {
        if (restaurantId == null) {
            throw new IllegalArgumentException("餐厅ID不能为空");
        }
        
        try {
            return restaurantMapper.selectRestaurantHours(restaurantId);
        } catch (Exception e) {
            throw new RuntimeException("获取餐厅营业时间失败：" + e.getMessage(), e);
        }
    }
    
    @Override
    public boolean updateRestaurant(Restaurants restaurant) {
        if (restaurant == null || restaurant.getId() == null) {
            throw new IllegalArgumentException("餐厅信息或ID不能为空");
        }
        
        try {
            int rows = restaurantMapper.updateRestaurant(restaurant);
            return rows > 0;
        } catch (Exception e) {
            throw new RuntimeException("更新餐厅信息失败：" + e.getMessage(), e);
        }
    }
    
    @Override
    public List<Map<String, Object>> getRestaurantsByIds(List<Long> restaurantIds) {
        if (restaurantIds == null || restaurantIds.isEmpty()) {
            throw new IllegalArgumentException("餐厅ID列表不能为空");
        }
        
        try {
            return restaurantMapper.selectRestaurantsByIds(restaurantIds);
        } catch (Exception e) {
            throw new RuntimeException("批量获取餐厅信息失败：" + e.getMessage(), e);
        }
    }
    
    @Override
    public Restaurants getById(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("餐厅ID不能为空");
        }
        
        try {
            Restaurants restaurant = restaurantMapper.selectById(id);
            if (restaurant == null) {
                throw new RuntimeException("餐厅不存在");
            }
            return restaurant;
        } catch (Exception e) {
            throw new RuntimeException("获取餐厅信息失败：" + e.getMessage(), e);
        }
    }
} 