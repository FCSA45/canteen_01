package com.example.demo03.controller;

import com.example.demo03.service.RestaurantService;
import com.result.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 移动端餐厅管理控制器
 */
@RestController
@RequestMapping("/api/mobile/restaurants")
@CrossOrigin(origins = "*")
public class MobileRestaurantController {
    
    @Autowired
    private RestaurantService restaurantService;
    
    /**
     * 获取餐厅列表
     * @return 餐厅列表
     */
    @GetMapping
    public Result<List<Map<String, Object>>> getRestaurantList() {
        try {
            List<Map<String, Object>> restaurants = restaurantService.getRestaurantList();
            return Result.success(restaurants, "获取餐厅列表成功");
        } catch (Exception e) {
            return Result.error("获取餐厅列表失败：" + e.getMessage());
        }
    }
    
    /**
     * 根据ID获取餐厅详情
     * @param id 餐厅ID
     * @return 餐厅详情
     */
    @GetMapping("/{id}")
    public Result<Map<String, Object>> getRestaurantDetail(@PathVariable("id") Long id) {
        try {
            Map<String, Object> restaurant = restaurantService.getRestaurantDetail(id);
            return Result.success(restaurant, "获取餐厅详情成功");
        } catch (Exception e) {
            return Result.error("获取餐厅详情失败：" + e.getMessage());
        }
    }
    
    /**
     * 获取餐厅的窗口列表
     * @param id 餐厅ID
     * @return 窗口列表
     */
    @GetMapping("/{id}/windows")
    public Result<List<Map<String, Object>>> getRestaurantWindows(@PathVariable("id") Long id) {
        try {
            List<Map<String, Object>> windows = restaurantService.getRestaurantWindows(id);
            return Result.success(windows, "获取餐厅窗口列表成功");
        } catch (Exception e) {
            return Result.error("获取餐厅窗口列表失败：" + e.getMessage());
        }
    }
    
    /**
     * 获取餐厅统计信息
     * @param id 餐厅ID
     * @return 统计信息
     */
    @GetMapping("/{id}/stats")
    public Result<Map<String, Object>> getRestaurantStats(@PathVariable("id") Long id) {
        try {
            Map<String, Object> stats = restaurantService.getRestaurantStats(id);
            return Result.success(stats, "获取餐厅统计信息成功");
        } catch (Exception e) {
            return Result.error("获取餐厅统计信息失败：" + e.getMessage());
        }
    }
    
    /**
     * 根据楼层获取餐厅列表
     * @param floor 楼层
     * @return 餐厅列表
     */
    @GetMapping("/floor/{floor}")
    public Result<List<Map<String, Object>>> getRestaurantsByFloor(@PathVariable("floor") Integer floor) {
        try {
            List<Map<String, Object>> restaurants = restaurantService.getRestaurantsByFloor(floor);
            return Result.success(restaurants, "获取楼层餐厅列表成功");
        } catch (Exception e) {
            return Result.error("获取楼层餐厅列表失败：" + e.getMessage());
        }
    }
    
    /**
     * 获取活跃餐厅列表
     * @return 活跃餐厅列表
     */
    @GetMapping("/active")
    public Result<List<Map<String, Object>>> getActiveRestaurants() {
        try {
            List<Map<String, Object>> restaurants = restaurantService.getActiveRestaurants();
            return Result.success(restaurants, "获取活跃餐厅列表成功");
        } catch (Exception e) {
            return Result.error("获取活跃餐厅列表失败：" + e.getMessage());
        }
    }
    
    /**
     * 获取餐厅营业时间
     * @param id 餐厅ID
     * @return 营业时间信息
     */
    @GetMapping("/{id}/hours")
    public Result<Map<String, Object>> getRestaurantHours(@PathVariable("id") Long id) {
        try {
            Map<String, Object> hours = restaurantService.getRestaurantHours(id);
            return Result.success(hours, "获取餐厅营业时间成功");
        } catch (Exception e) {
            return Result.error("获取餐厅营业时间失败：" + e.getMessage());
        }
    }
} 