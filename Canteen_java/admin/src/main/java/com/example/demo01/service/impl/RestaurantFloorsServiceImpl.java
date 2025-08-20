package com.example.demo01.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.entity.canteen.RestaurantFloors;
import com.entity.canteen.Windows;
import com.example.demo01.service.RestaurantFloorsService;
import com.example.demo01.service.WindowsService;
import com.example.demo01.mapper.RestaurantFloorsMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

/**
* @author 35112
* @description 针对表【restaurant_floors(楼层表)】的数据库操作Service实现
* @createDate 2025-05-30 00:26:51
*/
@Service
public class RestaurantFloorsServiceImpl extends ServiceImpl<RestaurantFloorsMapper, RestaurantFloors>
    implements RestaurantFloorsService{

    @Autowired
    private WindowsService windowsService;

    @Override
    public List<RestaurantFloors> getFloorsByRestaurantId(Long restaurantId) {
        if (restaurantId == null) {
            return new ArrayList<>();
        }
        
        QueryWrapper<RestaurantFloors> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("restaurant_id", restaurantId)
                   .orderByAsc("level", "sort", "id");
        
        return this.list(queryWrapper);
    }

    @Override
    public Map<String, Long> getFloorStatusStatistics(Long restaurantId) {
        if (restaurantId == null) {
            return new HashMap<>();
        }
        
        QueryWrapper<RestaurantFloors> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("restaurant_id", restaurantId);
        
        List<RestaurantFloors> floors = this.list(queryWrapper);
        
        Map<String, Long> statistics = new HashMap<>();
        statistics.put("total", (long) floors.size());
        statistics.put("open", floors.stream().filter(f -> "open".equals(f.getStatus())).count());
        statistics.put("closed", floors.stream().filter(f -> "closed".equals(f.getStatus())).count());
        statistics.put("maintenance", floors.stream().filter(f -> "maintenance".equals(f.getStatus())).count());
        
        return statistics;
    }

    @Override
    public Map<String, Object> getCapacityStatistics(Long restaurantId) {
        if (restaurantId == null) {
            return new HashMap<>();
        }
        
        QueryWrapper<RestaurantFloors> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("restaurant_id", restaurantId);
        
        List<RestaurantFloors> floors = this.list(queryWrapper);
        
        Map<String, Object> statistics = new HashMap<>();
        
        // 总容量
        Integer totalCapacity = floors.stream()
                .filter(f -> f.getCapacity() != null)
                .mapToInt(RestaurantFloors::getCapacity)
                .sum();
        
        // 平均容量
        OptionalDouble avgCapacity = floors.stream()
                .filter(f -> f.getCapacity() != null && f.getCapacity() > 0)
                .mapToInt(RestaurantFloors::getCapacity)
                .average();
        
        // 活跃楼层容量
        Integer activeCapacity = floors.stream()
                .filter(f -> "open".equals(f.getStatus()) && f.getCapacity() != null)
                .mapToInt(RestaurantFloors::getCapacity)
                .sum();
        
        // 统计各楼层的窗口数量
        Map<String, Long> windowCounts = new HashMap<>();
        for (RestaurantFloors floor : floors) {
            Long windowCount = getWindowCountByFloor(floor.getId());
            windowCounts.put("floor_" + floor.getId(), windowCount);
        }
        
        statistics.put("totalCapacity", totalCapacity);
        statistics.put("avgCapacity", avgCapacity.isPresent() ? Math.round(avgCapacity.getAsDouble() * 100.0) / 100.0 : 0);
        statistics.put("activeCapacity", activeCapacity);
        statistics.put("floorCount", floors.size());
        statistics.put("activeFloorCount", floors.stream().filter(f -> "open".equals(f.getStatus())).count());
        statistics.put("windowCounts", windowCounts);
        
        return statistics;
    }

    @Override
    public Long getWindowCountByFloor(Long floorId) {
        if (floorId == null) {
            return 0L;
        }
        
        List<Windows> windows = windowsService.getWindowsByFloorId(floorId);
        return (long) windows.size();
    }

    @Override
    @Transactional
    public boolean batchUpdateStatus(List<Long> floorIds, String status) {
        if (floorIds == null || floorIds.isEmpty() || status == null) {
            return false;
        }
        
        UpdateWrapper<RestaurantFloors> updateWrapper = new UpdateWrapper<>();
        updateWrapper.in("id", floorIds)
                    .set("status", status)
                    .set("updated_at", new Date());
        
        return this.update(updateWrapper);
    }

    @Override
    public List<RestaurantFloors> getActiveFloors(Long restaurantId) {
        if (restaurantId == null) {
            return new ArrayList<>();
        }
        
        QueryWrapper<RestaurantFloors> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("restaurant_id", restaurantId)
                   .eq("status", "open")
                   .orderByAsc("level", "sort", "id");
        
        return this.list(queryWrapper);
    }

    @Override
    public Map<String, Object> getFloorDetails(Long floorId) {
        if (floorId == null) {
            return new HashMap<>();
        }
        
        RestaurantFloors floor = this.getById(floorId);
        if (floor == null) {
            return new HashMap<>();
        }
        
        Map<String, Object> details = new HashMap<>();
        
        // 基本信息
        details.put("floor", floor);
        
        // 窗口信息
        List<Windows> windows = windowsService.getWindowsByFloorId(floorId);
        details.put("windows", windows);
        details.put("windowCount", windows.size());
        
        // 窗口状态统计
        Map<String, Long> windowStatus = new HashMap<>();
        windowStatus.put("total", (long) windows.size());
        windowStatus.put("open", windows.stream().filter(w -> "open".equals(w.getStatus())).count());
        windowStatus.put("closed", windows.stream().filter(w -> "closed".equals(w.getStatus())).count());
        windowStatus.put("maintenance", windows.stream().filter(w -> "maintenance".equals(w.getStatus())).count());
        details.put("windowStatus", windowStatus);
        
        // 容量统计
        Integer totalCapacity = windows.stream()
                .filter(w -> w.getCapacity() != null)
                .mapToInt(Windows::getCapacity)
                .sum();
        
        Integer activeCapacity = windows.stream()
                .filter(w -> "open".equals(w.getStatus()) && w.getCapacity() != null)
                .mapToInt(Windows::getCapacity)
                .sum();
        
        details.put("totalWindowCapacity", totalCapacity);
        details.put("activeWindowCapacity", activeCapacity);
        
        // 排队统计
        Integer totalQueue = windows.stream()
                .filter(w -> w.getQueueCount() != null)
                .mapToInt(Windows::getQueueCount)
                .sum();
        
        OptionalDouble avgWaitTime = windows.stream()
                .filter(w -> w.getAvgWaitTime() != null && w.getAvgWaitTime() > 0)
                .mapToInt(Windows::getAvgWaitTime)
                .average();
        
        details.put("totalQueueCount", totalQueue);
        details.put("avgWaitTime", avgWaitTime.isPresent() ? Math.round(avgWaitTime.getAsDouble() * 100.0) / 100.0 : 0);
        
        return details;
    }

    @Override
    public List<Integer> getUsedLevels(Long restaurantId) {
        if (restaurantId == null) {
            return new ArrayList<>();
        }
        
        QueryWrapper<RestaurantFloors> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("restaurant_id", restaurantId)
                   .select("level")
                   .orderByAsc("level");
        
        List<RestaurantFloors> floors = this.list(queryWrapper);
        return floors.stream()
                    .map(RestaurantFloors::getLevel)
                    .distinct()
                    .sorted()
                    .collect(java.util.stream.Collectors.toList());
    }

    @Override
    public boolean isLevelExists(Long restaurantId, Integer level) {
        if (restaurantId == null || level == null) {
            return false;
        }
        
        QueryWrapper<RestaurantFloors> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("restaurant_id", restaurantId)
                   .eq("level", level);
        
        return this.count(queryWrapper) > 0;
    }

} 