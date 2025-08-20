package com.example.demo01.controller.restaurantController;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.demo01.service.RestaurantFloorsService;
import com.entity.canteen.RestaurantFloors;
import com.result.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;

/**
 * 餐厅楼层管理控制器
 * 
 * @author Admin
 * @since 2024-12-19
 */
@RestController
@RequestMapping("/admin/restaurants")
public class RestaurantFloorsController {

    @Autowired
    private RestaurantFloorsService restaurantFloorsService;

    /**
     * 获取指定餐厅的楼层列表
     */
    @GetMapping("/{restaurantId}/floors")
    public Result<List<RestaurantFloors>> getFloors(@PathVariable Long restaurantId) {
        try {
            QueryWrapper<RestaurantFloors> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("restaurant_id", restaurantId)
                       .orderByAsc("level", "sort", "id");
            
            List<RestaurantFloors> floors = restaurantFloorsService.list(queryWrapper);
            return Result.success(floors);
        } catch (Exception e) {
            return Result.error("获取楼层列表失败: " + e.getMessage());
        }
    }

    /**
     * 获取楼层详情
     */
    @GetMapping("/{restaurantId}/floors/{floorId}")
    public Result<RestaurantFloors> getFloor(@PathVariable Long restaurantId, @PathVariable Long floorId) {
        try {
            RestaurantFloors floor = restaurantFloorsService.getById(floorId);
            if (floor == null || !floor.getRestaurantId().equals(restaurantId)) {
                return Result.error("楼层不存在");
            }
            return Result.success(floor);
        } catch (Exception e) {
            return Result.error("获取楼层详情失败: " + e.getMessage());
        }
    }

    /**
     * 创建楼层
     */
    @PostMapping("/{restaurantId}/floors")
    public Result<RestaurantFloors> createFloor(@PathVariable Long restaurantId, @RequestBody RestaurantFloors floor) {
        try {
            // 检查楼层级别是否已存在
            if (floor.getLevel() != null && restaurantFloorsService.isLevelExists(restaurantId, floor.getLevel())) {
                return Result.error("该餐厅已存在" + floor.getLevel() + "楼，请选择其他楼层级别");
            }
            
            floor.setRestaurantId(restaurantId);
            floor.setCreatedAt(new Date());
            floor.setUpdatedAt(new Date());
            
            boolean success = restaurantFloorsService.save(floor);
            if (success) {
                return Result.success(floor);
            } else {
                return Result.error("创建楼层失败");
            }
        } catch (Exception e) {
            return Result.error("创建楼层失败: " + e.getMessage());
        }
    }

    /**
     * 更新楼层信息
     */
    @PutMapping("/{restaurantId}/floors/{floorId}")
    public Result<RestaurantFloors> updateFloor(@PathVariable("restaurantId") Long restaurantId, 
                                               @PathVariable("floorId") Long floorId, 
                                               @RequestBody RestaurantFloors floor) {
        try {
            RestaurantFloors existingFloor = restaurantFloorsService.getById(floorId);
            if (existingFloor == null || !existingFloor.getRestaurantId().equals(restaurantId)) {
                return Result.error("楼层不存在");
            }

            floor.setId(floorId);
            floor.setRestaurantId(restaurantId);
            floor.setUpdatedAt(new Date());
            floor.setCreatedAt(existingFloor.getCreatedAt()); // 保持原创建时间

            boolean success = restaurantFloorsService.updateById(floor);
            if (success) {
                return Result.success(floor);
            } else {
                return Result.error("更新楼层失败");
            }
        } catch (Exception e) {
            return Result.error("更新楼层失败: " + e.getMessage());
        }
    }

    /**
     * 删除楼层
     */
    @DeleteMapping("/{restaurantId}/floors/{floorId}")
    public Result<String> deleteFloor(@PathVariable Long restaurantId, @PathVariable Long floorId) {
        try {
            RestaurantFloors floor = restaurantFloorsService.getById(floorId);
            if (floor == null || !floor.getRestaurantId().equals(restaurantId)) {
                return Result.error("楼层不存在");
            }

            boolean success = restaurantFloorsService.removeById(floorId);
            if (success) {
                return Result.success("删除成功");
            } else {
                return Result.error("删除失败");
            }
        } catch (Exception e) {
            return Result.error("删除楼层失败: " + e.getMessage());
        }
    }

    /**
     * 更新楼层状态
     */
    @PatchMapping("/{restaurantId}/floors/{floorId}/status")
    public Result<String> updateFloorStatus(@PathVariable Long restaurantId, 
                                           @PathVariable Long floorId, 
                                           @RequestBody RestaurantFloors statusUpdate) {
        try {
            RestaurantFloors floor = restaurantFloorsService.getById(floorId);
            if (floor == null || !floor.getRestaurantId().equals(restaurantId)) {
                return Result.error("楼层不存在");
            }

            floor.setStatus(statusUpdate.getStatus());
            floor.setUpdatedAt(new Date());

            boolean success = restaurantFloorsService.updateById(floor);
            if (success) {
                return Result.success("状态更新成功");
            } else {
                return Result.error("状态更新失败");
            }
        } catch (Exception e) {
            return Result.error("状态更新失败: " + e.getMessage());
        }
    }

    /**
     * 获取楼层状态统计
     */
    @GetMapping("/{restaurantId}/floors/statistics")
    public Result<?> getFloorStatistics(@PathVariable Long restaurantId) {
        try {
            return Result.success(restaurantFloorsService.getFloorStatusStatistics(restaurantId));
        } catch (Exception e) {
            return Result.error("获取楼层统计失败: " + e.getMessage());
        }
    }

    /**
     * 获取楼层容量统计
     */
    @GetMapping("/{restaurantId}/floors/capacity")
    public Result<?> getFloorCapacity(@PathVariable Long restaurantId) {
        try {
            return Result.success(restaurantFloorsService.getCapacityStatistics(restaurantId));
        } catch (Exception e) {
            return Result.error("获取容量统计失败: " + e.getMessage());
        }
    }

    /**
     * 获取楼层详情（包含窗口信息）
     */
    @GetMapping("/{restaurantId}/floors/{floorId}/details")
    public Result<?> getFloorDetails(@PathVariable Long restaurantId, @PathVariable Long floorId) {
        try {
            return Result.success(restaurantFloorsService.getFloorDetails(floorId));
        } catch (Exception e) {
            return Result.error("获取楼层详情失败: " + e.getMessage());
        }
    }

    /**
     * 获取餐厅已使用的楼层级别列表
     */
    @GetMapping("/{restaurantId}/floors/used-levels")
    public Result<List<Integer>> getUsedLevels(@PathVariable Long restaurantId) {
        try {
            List<Integer> usedLevels = restaurantFloorsService.getUsedLevels(restaurantId);
            return Result.success(usedLevels);
        } catch (Exception e) {
            return Result.error("获取已用楼层级别失败: " + e.getMessage());
        }
    }
} 