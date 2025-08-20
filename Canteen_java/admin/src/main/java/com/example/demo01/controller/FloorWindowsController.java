package com.example.demo01.controller;

import com.example.demo01.service.WindowsService;
import com.example.demo01.service.RestaurantFloorsService;
import com.entity.canteen.Windows;
import com.entity.canteen.RestaurantFloors;
import com.result.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 楼层窗口管理控制器
 */
@RestController
@RequestMapping("/admin/floors")
public class FloorWindowsController {

    @Autowired
    private WindowsService windowsService;
    
    @Autowired
    private RestaurantFloorsService restaurantFloorsService;

    /**
     * 获取所有楼层列表
     * @return 楼层列表
     */
    @GetMapping("")
    public Result<List<RestaurantFloors>> getAllFloors() {
        try {
            List<RestaurantFloors> floors = restaurantFloorsService.list();
            return Result.success(floors, "获取楼层列表成功");
        } catch (Exception e) {
            return Result.error("获取楼层列表失败: " + e.getMessage());
        }
    }

    /**
     * 获取指定楼层的窗口列表
     * @param floorId 楼层ID
     * @return 窗口列表
     */
    @GetMapping("/{floorId}/windows")
    public Result<List<Windows>> getWindowsByFloor(@PathVariable("floorId") Long floorId) {
        try {
            List<Windows> windows = windowsService.getWindowsByFloorId(floorId);
            return Result.success(windows, "获取楼层窗口列表成功");
        } catch (Exception e) {
            return Result.error("获取楼层窗口列表失败: " + e.getMessage());
        }
    }

    /**
     * 获取楼层窗口统计信息
     * @param floorId 楼层ID
     * @return 统计信息
     */
    @GetMapping("/{floorId}/windows/statistics")
    public Result<?> getFloorWindowStatistics(@PathVariable("floorId") Long floorId) {
        try {
            List<Windows> windows = windowsService.getWindowsByFloorId(floorId);
            
            // 统计窗口状态
            long totalCount = windows.size();
            long openCount = windows.stream().filter(w -> "open".equals(w.getStatus())).count();
            long closedCount = windows.stream().filter(w -> "closed".equals(w.getStatus())).count();
            long maintenanceCount = windows.stream().filter(w -> "maintenance".equals(w.getStatus())).count();
            
            // 统计窗口容量
            int totalCapacity = windows.stream()
                    .filter(w -> w.getCapacity() != null)
                    .mapToInt(Windows::getCapacity)
                    .sum();
            
            int activeCapacity = windows.stream()
                    .filter(w -> "open".equals(w.getStatus()) && w.getCapacity() != null)
                    .mapToInt(Windows::getCapacity)
                    .sum();
            
            // 统计排队情况
            int totalQueue = windows.stream()
                    .filter(w -> w.getQueueCount() != null)
                    .mapToInt(Windows::getQueueCount)
                    .sum();
            
            // 构建返回数据
            java.util.Map<String, Object> statistics = new java.util.HashMap<>();
            statistics.put("windowCount", totalCount);
            statistics.put("openCount", openCount);
            statistics.put("closedCount", closedCount);
            statistics.put("maintenanceCount", maintenanceCount);
            statistics.put("totalCapacity", totalCapacity);
            statistics.put("activeCapacity", activeCapacity);
            statistics.put("totalQueue", totalQueue);
            
            return Result.success(statistics, "获取楼层窗口统计成功");
        } catch (Exception e) {
            return Result.error("获取楼层窗口统计失败: " + e.getMessage());
        }
    }
} 