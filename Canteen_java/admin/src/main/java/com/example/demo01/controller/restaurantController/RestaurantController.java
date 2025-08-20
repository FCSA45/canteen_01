package com.example.demo01.controller.restaurantController;

import com.example.demo01.dto.RestaurantCreateDto;
import com.example.demo01.dto.RestaurantUpdateDto;
import com.example.demo01.dto.RestaurantStatusUpdateDto;
import com.example.demo01.service.RestaurantsService;
import com.example.demo01.pojo.vo.RestaurantVO;
import com.entity.canteen.Restaurants;
import com.result.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 餐厅管理控制器
 * 
 * @author Admin
 * @since 2024-12-19
 */
@RestController
@RequestMapping("/admin/restaurants")
public class RestaurantController {

    @Autowired
    private RestaurantsService restaurantsService;

    /**
     * 获取餐厅列表
     */
    @GetMapping
    public Result<List<RestaurantVO>> getRestaurants(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String status) {
        try {
            List<RestaurantVO> restaurants = restaurantsService.getRestaurantListWithStats(keyword, status, null);
            return Result.success(restaurants);
        } catch (Exception e) {
            return Result.error("获取餐厅列表失败: " + e.getMessage());
        }
    }

    /**
     * 获取餐厅详情
     */
    @GetMapping("/{id}")
    public Result<Restaurants> getRestaurant(@PathVariable Long id) {
        try {
            Restaurants restaurant = restaurantsService.getById(id);
            if (restaurant == null) {
                return Result.error("餐厅不存在");
            }
            return Result.success(restaurant);
        } catch (Exception e) {
            return Result.error("获取餐厅详情失败: " + e.getMessage());
        }
    }

    /**
     * 创建餐厅
     */
    @PostMapping
    public Result<Restaurants> createRestaurant(@RequestBody RestaurantCreateDto createDto) {
        try {
            Restaurants restaurant = restaurantsService.createRestaurant(createDto);
            return Result.success(restaurant);
        } catch (Exception e) {
            return Result.error("创建餐厅失败: " + e.getMessage());
        }
    }

    /**
     * 更新餐厅信息
     */
    @PutMapping("/{id}")
    public Result<Restaurants> updateRestaurant(@PathVariable Long id, @RequestBody RestaurantUpdateDto updateDto) {
        try {
            Restaurants restaurant = restaurantsService.updateRestaurant(id, updateDto);
            return Result.success(restaurant);
        } catch (Exception e) {
            return Result.error("更新餐厅失败: " + e.getMessage());
        }
    }

    /**
     * 更新餐厅状态
     */
    @PutMapping("/{id}/status")
    public Result<String> updateRestaurantStatus(@PathVariable Long id, @RequestBody RestaurantStatusUpdateDto statusDto) {
        try {
            restaurantsService.updateRestaurantStatus(id, statusDto.getStatus());
            return Result.success("状态更新成功");
        } catch (Exception e) {
            return Result.error("更新状态失败: " + e.getMessage());
        }
    }

    /**
     * 删除餐厅
     */
    @DeleteMapping("/{id}")
    public Result<String> deleteRestaurant(@PathVariable Long id) {
        try {
            boolean success = restaurantsService.deleteRestaurant(id);
            if (success) {
                return Result.success("删除成功");
            } else {
                return Result.error("删除失败");
            }
        } catch (Exception e) {
            return Result.error("删除餐厅失败: " + e.getMessage());
        }
    }

    /**
     * 获取餐厅统计信息
     */
    @GetMapping("/statistics")
    public Result<Map<String, Object>> getRestaurantStatistics() {
        try {
            return Result.success(restaurantsService.getRestaurantStatistics());
        } catch (Exception e) {
            return Result.error("获取统计信息失败: " + e.getMessage());
        }
    }

    /**
     * 导出餐厅数据
     */
    @GetMapping("/export")
    public Result<List<RestaurantVO>> exportRestaurants(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String status) {
        try {
            List<RestaurantVO> restaurants = restaurantsService.getRestaurantListWithStats(keyword, status, null);
            return Result.success(restaurants, "导出餐厅数据成功");
        } catch (Exception e) {
            return Result.error("导出餐厅数据失败: " + e.getMessage());
        }
    }

    /**
     * 获取活跃餐厅列表（用于下拉选择等）
     */
    @GetMapping("/active")
    public Result<List<Restaurants>> getActiveRestaurants() {
        try {
            List<Restaurants> restaurants = restaurantsService.getActiveRestaurants();
            return Result.success(restaurants);
        } catch (Exception e) {
            return Result.error("获取活跃餐厅列表失败: " + e.getMessage());
        }
    }

    /**
     * 批量更新餐厅状态
     */
    @PutMapping("/batch/status")
    public Result<String> batchUpdateStatus(@RequestBody Map<String, Object> data) {
        try {
            @SuppressWarnings("unchecked")
            List<Long> ids = (List<Long>) data.get("ids");
            String status = (String) data.get("status");
            
            if (ids == null || ids.isEmpty()) {
                return Result.error("餐厅ID列表不能为空");
            }
            
            for (Long id : ids) {
                restaurantsService.updateRestaurantStatus(id, status);
            }
            
            return Result.success("批量更新状态成功");
        } catch (Exception e) {
            return Result.error("批量更新状态失败: " + e.getMessage());
        }
    }
} 