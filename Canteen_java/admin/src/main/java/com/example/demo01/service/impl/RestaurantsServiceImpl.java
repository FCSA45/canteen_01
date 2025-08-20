package com.example.demo01.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.demo01.dto.RestaurantCreateDto;
import com.example.demo01.dto.RestaurantUpdateDto;
import com.example.demo01.mapper.RestaurantFloorsMapper;
import com.example.demo01.mapper.RestaurantsMapper;
import com.example.demo01.mapper.WindowStaffUsersMapper;
import com.example.demo01.mapper.WindowsMapper;
import com.example.demo01.service.RestaurantsService;
import com.example.demo01.pojo.vo.RestaurantVO;
import com.entity.canteen.RestaurantFloors;
import com.entity.canteen.Restaurants;
import com.entity.canteen.Windows;
import com.entity.user.WindowStaffUsers;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.sql.Time;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 餐厅服务实现类
 * 
 * @author Admin
 * @since 2024-12-19
 */
@Slf4j
@Service
public class RestaurantsServiceImpl extends ServiceImpl<RestaurantsMapper, Restaurants> implements RestaurantsService {

    @Autowired
    private WindowsMapper windowsMapper;
    
    @Autowired
    private RestaurantFloorsMapper restaurantFloorsMapper;
    
    @Autowired
    private WindowStaffUsersMapper windowStaffUsersMapper;

    /**
     * 获取餐厅列表（支持筛选）
     */
    @Override
    public List<Restaurants> getRestaurantList(String keyword, String status, Long canteenId) {
        QueryWrapper<Restaurants> queryWrapper = new QueryWrapper<>();
        
        // 软删除过滤
        queryWrapper.isNull("deleted_at");
        
        // 关键词搜索
        if (StringUtils.hasText(keyword)) {
            queryWrapper.and(wrapper -> wrapper
                .like("name", keyword)
                .or()
                .like("description", keyword)
                .or()
                .like("manager_name", keyword)
                .or()
                .like("location", keyword)
            );
        }
        
        // 状态筛选
        if (StringUtils.hasText(status)) {
            queryWrapper.eq("status", status);
        }
        
        // 注意：已移除canteenId筛选，因为餐厅现在是顶级实体
        
        // 排序
        queryWrapper.orderByAsc("sort").orderByDesc("created_at");
        
        return this.list(queryWrapper);
    }
    
    /**
     * 获取餐厅列表（带统计信息）
     */
    @Override
    public List<RestaurantVO> getRestaurantListWithStats(String keyword, String status, Long canteenId) {
        // 获取基础餐厅列表
        List<Restaurants> restaurants = getRestaurantList(keyword, status, canteenId);
        
        if (restaurants.isEmpty()) {
            return new ArrayList<>();
        }
        
        // 收集所有餐厅ID
        List<Long> restaurantIds = restaurants.stream()
                .map(Restaurants::getId)
                .collect(Collectors.toList());
        
        // 查询窗口数量
        Map<Long, Integer> windowCountMap = getWindowCountByRestaurantIds(restaurantIds);
        
        // 查询楼层数量
        Map<Long, Integer> floorCountMap = getFloorCountByRestaurantIds(restaurantIds);
        
        // 查询员工数量
        Map<Long, Integer> staffCountMap = getStaffCountByRestaurantIds(restaurantIds);
        
        // 转换为VO并填充统计数据
        return restaurants.stream().map(restaurant -> {
            RestaurantVO vo = RestaurantVO.fromEntity(restaurant);
            
            // 设置窗口数量
            vo.setWindows(windowCountMap.getOrDefault(restaurant.getId(), 0));
            
            // 设置楼层/区域数量
            vo.setAreas(floorCountMap.getOrDefault(restaurant.getId(), 0));
            
            // 设置员工数量
            vo.setStaffCount(staffCountMap.getOrDefault(restaurant.getId(), 0));
            
            return vo;
        }).collect(Collectors.toList());
    }
    
    /**
     * 获取餐厅的窗口数量
     */
    private Map<Long, Integer> getWindowCountByRestaurantIds(List<Long> restaurantIds) {
        Map<Long, Integer> result = new HashMap<>();
        
        QueryWrapper<Windows> queryWrapper = new QueryWrapper<>();
        queryWrapper.in("restaurant_id", restaurantIds)
                .isNull("deleted_at");
                
        // 查询所有窗口
        List<Windows> windows = windowsMapper.selectList(queryWrapper);
        
        // 按餐厅ID分组计数
        for (Windows window : windows) {
            Long restaurantId = window.getRestaurantId();
            result.put(restaurantId, result.getOrDefault(restaurantId, 0) + 1);
        }
        
        return result;
    }
    
    /**
     * 获取餐厅的楼层数量
     */
    private Map<Long, Integer> getFloorCountByRestaurantIds(List<Long> restaurantIds) {
        Map<Long, Integer> result = new HashMap<>();
        
        QueryWrapper<RestaurantFloors> queryWrapper = new QueryWrapper<>();
        queryWrapper.in("restaurant_id", restaurantIds);
                
        // 查询所有楼层
        List<RestaurantFloors> floors = restaurantFloorsMapper.selectList(queryWrapper);
        
        // 按餐厅ID分组计数
        for (RestaurantFloors floor : floors) {
            Long restaurantId = floor.getRestaurantId();
            result.put(restaurantId, result.getOrDefault(restaurantId, 0) + 1);
        }
        
        return result;
    }
    
    /**
     * 获取餐厅的员工数量
     */
    private Map<Long, Integer> getStaffCountByRestaurantIds(List<Long> restaurantIds) {
        Map<Long, Integer> result = new HashMap<>();
        
        // 首先获取所有窗口
        QueryWrapper<Windows> windowsQuery = new QueryWrapper<>();
        windowsQuery.in("restaurant_id", restaurantIds)
                .isNull("deleted_at");
        List<Windows> windows = windowsMapper.selectList(windowsQuery);
        
        if (windows.isEmpty()) {
            return result;
        }
        
        // 收集所有窗口ID
        List<Long> windowIds = windows.stream()
                .map(Windows::getId)
                .collect(Collectors.toList());
        
        // 查询窗口员工数量
        QueryWrapper<WindowStaffUsers> staffQuery = new QueryWrapper<>();
        staffQuery.in("window_id", windowIds)
                .eq("status", 1);  // 只统计状态正常的员工
                
        List<WindowStaffUsers> staffList = windowStaffUsersMapper.selectList(staffQuery);
        
        // 创建窗口ID到餐厅ID的映射
        Map<Long, Long> windowToRestaurantMap = new HashMap<>();
        for (Windows window : windows) {
            windowToRestaurantMap.put(window.getId(), window.getRestaurantId());
        }
        
        // 按餐厅ID分组计数
        for (WindowStaffUsers staff : staffList) {
            Long windowId = staff.getWindowId();
            Long restaurantId = windowToRestaurantMap.get(windowId);
            if (restaurantId != null) {
                result.put(restaurantId, result.getOrDefault(restaurantId, 0) + 1);
            }
        }
        
        return result;
    }

    /**
     * 创建餐厅
     */
    @Override
    public Restaurants createRestaurant(RestaurantCreateDto createDto) {
        Restaurants restaurant = new Restaurants();
        BeanUtils.copyProperties(createDto, restaurant);
        
        // 处理时间字段转换
        if (StringUtils.hasText(createDto.getOpenTime())) {
            try {
                restaurant.setOpenTime(Time.valueOf(createDto.getOpenTime() + ":00"));
            } catch (Exception e) {
                // 时间格式错误时忽略
            }
        }
        
        if (StringUtils.hasText(createDto.getCloseTime())) {
            try {
                restaurant.setCloseTime(Time.valueOf(createDto.getCloseTime() + ":00"));
            } catch (Exception e) {
                // 时间格式错误时忽略
            }
        }
        
        // 设置默认楼层数
        if (restaurant.getFloors() == null) {
            restaurant.setFloors(1);
        }
        
        restaurant.setCreatedAt(LocalDateTime.now());
        restaurant.setUpdatedAt(LocalDateTime.now());
        
        boolean success = this.save(restaurant);
        if (success) {
            return restaurant;
        } else {
            throw new RuntimeException("创建餐厅失败");
        }
    }

    /**
     * 更新餐厅信息
     */
    @Override
    public Restaurants updateRestaurant(Long id, RestaurantUpdateDto updateDto) {
        Restaurants restaurant = this.getById(id);
        if (restaurant == null) {
            throw new RuntimeException("餐厅不存在");
        }
        
        // 检查软删除
        if (restaurant.getDeletedAt() != null) {
            throw new RuntimeException("餐厅已被删除");
        }
        
        BeanUtils.copyProperties(updateDto, restaurant, "id", "createdAt");
        
        // 处理时间字段转换
        if (StringUtils.hasText(updateDto.getOpenTime())) {
            try {
                restaurant.setOpenTime(Time.valueOf(updateDto.getOpenTime() + ":00"));
            } catch (Exception e) {
                // 时间格式错误时忽略
            }
        }
        
        if (StringUtils.hasText(updateDto.getCloseTime())) {
            try {
                restaurant.setCloseTime(Time.valueOf(updateDto.getCloseTime() + ":00"));
            } catch (Exception e) {
                // 时间格式错误时忽略
            }
        }
        
        restaurant.setUpdatedAt(LocalDateTime.now());
        
        boolean success = this.updateById(restaurant);
        if (success) {
            return restaurant;
        } else {
            throw new RuntimeException("更新餐厅失败");
        }
    }

    /**
     * 更新餐厅状态
     */
    @Override
    public void updateRestaurantStatus(Long id, String status) {
        Restaurants restaurant = this.getById(id);
        if (restaurant == null) {
            throw new RuntimeException("餐厅不存在");
        }
        
        // 检查软删除
        if (restaurant.getDeletedAt() != null) {
            throw new RuntimeException("餐厅已被删除");
        }
        
        restaurant.setStatus(status);
        restaurant.setUpdatedAt(LocalDateTime.now());
        
        boolean success = this.updateById(restaurant);
        if (!success) {
            throw new RuntimeException("更新状态失败");
        }
    }

    /**
     * 删除餐厅（软删除）
     */
    @Override
    public boolean deleteRestaurant(Long id) {
        Restaurants restaurant = this.getById(id);
        if (restaurant == null) {
            throw new RuntimeException("餐厅不存在");
        }
        
        // 检查是否已经被删除
        if (restaurant.getDeletedAt() != null) {
            throw new RuntimeException("餐厅已被删除");
        }
        
        restaurant.setDeletedAt(LocalDateTime.now());
        restaurant.setUpdatedAt(LocalDateTime.now());
        
        return this.updateById(restaurant);
    }

    /**
     * 获取餐厅统计信息
     */
    @Override
    public Map<String, Object> getRestaurantStatistics() {
        Map<String, Object> statistics = new HashMap<>();
        
        QueryWrapper<Restaurants> queryWrapper = new QueryWrapper<>();
        queryWrapper.isNull("deleted_at");
        
        // 总数统计
        long totalCount = this.count(queryWrapper);
        statistics.put("totalCount", totalCount);
        
        // 按状态统计
        QueryWrapper<Restaurants> openQuery = new QueryWrapper<>();
        openQuery.isNull("deleted_at").eq("status", "open");
        long openCount = this.count(openQuery);
        statistics.put("openCount", openCount);
        
        QueryWrapper<Restaurants> closedQuery = new QueryWrapper<>();
        closedQuery.isNull("deleted_at").eq("status", "closed");
        long closedCount = this.count(closedQuery);
        statistics.put("closedCount", closedCount);
        
        QueryWrapper<Restaurants> renovationQuery = new QueryWrapper<>();
        renovationQuery.isNull("deleted_at").eq("status", "renovation");
        long renovationCount = this.count(renovationQuery);
        statistics.put("renovationCount", renovationCount);
        
        // 获取窗口总数
        QueryWrapper<Windows> windowsQuery = new QueryWrapper<>();
        windowsQuery.isNull("deleted_at");
        long windowsCount = windowsMapper.selectCount(windowsQuery);
        statistics.put("windowsCount", windowsCount);
        
        // 获取楼层总数
        QueryWrapper<RestaurantFloors> floorsQuery = new QueryWrapper<>();
        // 楼层表中没有deleted_at字段，所以不使用该条件
        long floorsCount = restaurantFloorsMapper.selectCount(floorsQuery);
        statistics.put("floorsCount", floorsCount);
        
        // 获取员工总数
        QueryWrapper<WindowStaffUsers> staffQuery = new QueryWrapper<>();
        staffQuery.eq("status", 1);  // 只统计状态正常的员工
        long staffCount = windowStaffUsersMapper.selectCount(staffQuery);
        statistics.put("staffCount", staffCount);
        
        return statistics;
    }

    /**
     * 获取活跃状态的餐厅列表
     */
    @Override
    public List<Restaurants> getActiveRestaurants() {
        QueryWrapper<Restaurants> queryWrapper = new QueryWrapper<>();
        
        // 软删除过滤
        queryWrapper.isNull("deleted_at");
        
        // 只获取活跃状态的餐厅（open状态）
        queryWrapper.eq("status", "open");
        
        // 按排序字段和创建时间排序
        queryWrapper.orderByAsc("sort").orderByDesc("created_at");
        
        return this.list(queryWrapper);
    }
} 