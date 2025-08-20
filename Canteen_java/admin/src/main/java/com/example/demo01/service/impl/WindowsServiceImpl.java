package com.example.demo01.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.entity.canteen.Windows;
import com.example.demo01.service.WindowsService;
import com.example.demo01.mapper.WindowsMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
* @author 35112
* @description 针对表【windows(窗口表)】的数据库操作Service实现
* @createDate 2025-05-30 00:26:51
*/
@Service
public class WindowsServiceImpl extends ServiceImpl<WindowsMapper, Windows>
    implements WindowsService{

    @Override
    public List<Windows> getWindowsByRestaurantId(Long restaurantId) {
        if (restaurantId == null) {
            return new ArrayList<>();
        }
        
        QueryWrapper<Windows> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("restaurant_id", restaurantId)
                   .isNull("deleted_at")
                   .orderByAsc("sort", "id");
        
        return this.list(queryWrapper);
    }

    @Override
    public List<Windows> getWindowsByFloorId(Long floorId) {
        if (floorId == null) {
            return new ArrayList<>();
        }
        
        QueryWrapper<Windows> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("floor_id", floorId)
                   .isNull("deleted_at")
                   .orderByAsc("sort", "id");
        
        return this.list(queryWrapper);
    }

    @Override
    public Map<String, Long> getWindowStatusStatistics(Long restaurantId) {
        if (restaurantId == null) {
            return new HashMap<>();
        }
        
        QueryWrapper<Windows> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("restaurant_id", restaurantId)
                   .isNull("deleted_at");
        
        List<Windows> windows = this.list(queryWrapper);
        
        Map<String, Long> statistics = new HashMap<>();
        statistics.put("total", (long) windows.size());
        statistics.put("open", windows.stream().filter(w -> "open".equals(w.getStatus())).count());
        statistics.put("closed", windows.stream().filter(w -> "closed".equals(w.getStatus())).count());
        statistics.put("maintenance", windows.stream().filter(w -> "maintenance".equals(w.getStatus())).count());
        
        return statistics;
    }

    @Override
    @Transactional
    public boolean batchUpdateStatus(List<Long> windowIds, String status) {
        if (windowIds == null || windowIds.isEmpty() || status == null) {
            return false;
        }
        
        UpdateWrapper<Windows> updateWrapper = new UpdateWrapper<>();
        updateWrapper.in("id", windowIds)
                    .set("status", status)
                    .set("updated_at", new Date());
        
        return this.update(updateWrapper);
    }

    @Override
    public Map<String, Object> getCapacityStatistics(Long restaurantId) {
        if (restaurantId == null) {
            return new HashMap<>();
        }
        
        QueryWrapper<Windows> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("restaurant_id", restaurantId)
                   .isNull("deleted_at");
        
        List<Windows> windows = this.list(queryWrapper);
        
        Map<String, Object> statistics = new HashMap<>();
        
        // 总容量
        Integer totalCapacity = windows.stream()
                .filter(w -> w.getCapacity() != null)
                .mapToInt(Windows::getCapacity)
                .sum();
        
        // 平均容量
        OptionalDouble avgCapacity = windows.stream()
                .filter(w -> w.getCapacity() != null && w.getCapacity() > 0)
                .mapToInt(Windows::getCapacity)
                .average();
        
        // 活跃窗口容量
        Integer activeCapacity = windows.stream()
                .filter(w -> "open".equals(w.getStatus()) && w.getCapacity() != null)
                .mapToInt(Windows::getCapacity)
                .sum();
        
        statistics.put("totalCapacity", totalCapacity);
        statistics.put("avgCapacity", avgCapacity.isPresent() ? Math.round(avgCapacity.getAsDouble() * 100.0) / 100.0 : 0);
        statistics.put("activeCapacity", activeCapacity);
        statistics.put("windowCount", windows.size());
        statistics.put("activeWindowCount", windows.stream().filter(w -> "open".equals(w.getStatus())).count());
        
        return statistics;
    }

    @Override
    @Transactional
    public boolean updateQueueInfo(Long windowId, Integer queueCount, Integer avgWaitTime) {
        if (windowId == null) {
            return false;
        }
        
        UpdateWrapper<Windows> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("id", windowId)
                    .set("queue_count", queueCount)
                    .set("avg_wait_time", avgWaitTime)
                    .set("updated_at", new Date());
        
        return this.update(updateWrapper);
    }

    @Override
    public List<Windows> getActiveWindows(Long restaurantId) {
        if (restaurantId == null) {
            return new ArrayList<>();
        }
        
        QueryWrapper<Windows> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("restaurant_id", restaurantId)
                   .eq("status", "open")
                   .isNull("deleted_at")
                   .orderByAsc("sort", "id");
        
        return this.list(queryWrapper);
    }

    @Override
    public List<Windows> getAllWindows(Map<String, Object> params) {
        QueryWrapper<Windows> queryWrapper = new QueryWrapper<>();
        queryWrapper.isNull("deleted_at");
        
        // 添加查询条件
        if (params != null) {
            // 按餐厅ID筛选
            if (params.containsKey("restaurant_id") && params.get("restaurant_id") != null) {
                queryWrapper.eq("restaurant_id", params.get("restaurant_id"));
            }
            
            // 按楼层ID筛选
            if (params.containsKey("floor_id") && params.get("floor_id") != null) {
                queryWrapper.eq("floor_id", params.get("floor_id"));
            }
            
            // 按状态筛选
            if (params.containsKey("status") && params.get("status") != null) {
                queryWrapper.eq("status", params.get("status"));
            }
            
            // 按窗口类型筛选
            if (params.containsKey("window_type") && params.get("window_type") != null) {
                queryWrapper.eq("window_type", params.get("window_type"));
            }
            
            // 按关键词搜索（窗口名称）
            if (params.containsKey("keyword") && params.get("keyword") != null) {
                String keyword = params.get("keyword").toString();
                queryWrapper.like("name", keyword);
            }
        }
        
        // 默认排序：按排序字段和ID升序
        queryWrapper.orderByAsc("sort", "id");
        
        return this.list(queryWrapper);
    }

    @Override
    public Map<String, Object> getStatistics() {
        Map<String, Object> statistics = new HashMap<>();
        
        // 获取所有窗口（未删除的）
        QueryWrapper<Windows> queryWrapper = new QueryWrapper<>();
        queryWrapper.isNull("deleted_at");
        List<Windows> allWindows = this.list(queryWrapper);
        
        // 基础统计
        statistics.put("totalWindows", allWindows.size());
        
        // 按状态统计
        Map<String, Long> statusStats = allWindows.stream()
                .collect(Collectors.groupingBy(
                    w -> w.getStatus() != null ? w.getStatus() : "unknown",
                    Collectors.counting()
                ));
        statistics.put("statusStatistics", statusStats);
        
        // 按餐厅统计
        Map<String, Long> restaurantStats = allWindows.stream()
                .filter(w -> w.getRestaurantId() != null)
                .collect(Collectors.groupingBy(
                    w -> "restaurant_" + w.getRestaurantId(),
                    Collectors.counting()
                ));
        statistics.put("restaurantStatistics", restaurantStats);
        
        // 按楼层统计  
        Map<String, Long> floorStats = allWindows.stream()
                .filter(w -> w.getFloorId() != null)
                .collect(Collectors.groupingBy(
                    w -> "floor_" + w.getFloorId(),
                    Collectors.counting()
                ));
        statistics.put("floorStatistics", floorStats);
        
        // 容量统计
        Integer totalCapacity = allWindows.stream()
                .filter(w -> w.getCapacity() != null)
                .mapToInt(Windows::getCapacity)
                .sum();
        statistics.put("totalCapacity", totalCapacity);
        
        OptionalDouble avgCapacity = allWindows.stream()
                .filter(w -> w.getCapacity() != null && w.getCapacity() > 0)
                .mapToInt(Windows::getCapacity)
                .average();
        statistics.put("avgCapacity", avgCapacity.isPresent() ? Math.round(avgCapacity.getAsDouble() * 100.0) / 100.0 : 0);
        
        // 活跃窗口统计
        long activeCount = allWindows.stream()
                .filter(w -> "open".equals(w.getStatus()))
                .count();
        statistics.put("activeWindows", activeCount);
        
        // 排队信息统计
        Integer totalQueueCount = allWindows.stream()
                .filter(w -> w.getQueueCount() != null)
                .mapToInt(Windows::getQueueCount)
                .sum();
        statistics.put("totalQueueCount", totalQueueCount);
        
        OptionalDouble avgWaitTime = allWindows.stream()
                .filter(w -> w.getAvgWaitTime() != null && w.getAvgWaitTime() > 0)
                .mapToInt(Windows::getAvgWaitTime)
                .average();
        statistics.put("avgWaitTime", avgWaitTime.isPresent() ? Math.round(avgWaitTime.getAsDouble() * 100.0) / 100.0 : 0);
        
        return statistics;
    }

} 