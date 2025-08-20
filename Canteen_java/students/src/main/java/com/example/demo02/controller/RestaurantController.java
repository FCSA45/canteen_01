package com.example.demo02.controller;

import com.result.Result;
import com.example.demo02.service.RestaurantService;
import com.example.demo02.Vo.RestaurantListVO;
import com.example.demo02.Vo.RestaurantDetailVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 餐厅控制器
 * 处理学生端餐厅相关请求
 */
@Tag(name = "餐厅管理", description = "学生端餐厅信息相关接口")
@RestController
@RequestMapping("/api/restaurants")
@CrossOrigin
public class RestaurantController {

    @Autowired
    private RestaurantService restaurantService;

    /**
     * 获取餐厅列表
     */
    @Operation(summary = "获取餐厅列表", description = "获取所有餐厅或根据条件筛选餐厅")
    @GetMapping
    public Result<List<RestaurantListVO>> getRestaurants(
            @Parameter(description = "餐厅状态") @RequestParam(required = false) String status,
            @Parameter(description = "搜索关键字") @RequestParam(required = false) String keyword,
            @Parameter(description = "最低评分") @RequestParam(required = false) Double minRating,
            @Parameter(description = "最高评分") @RequestParam(required = false) Double maxRating,
            @Parameter(description = "纬度") @RequestParam(required = false) Double latitude,
            @Parameter(description = "经度") @RequestParam(required = false) Double longitude,
            @Parameter(description = "搜索半径(米)") @RequestParam(required = false) Integer radius,
            @Parameter(description = "是否只显示营业中") @RequestParam(required = false, defaultValue = "false") Boolean onlyOpen) {
        
        try {
            List<RestaurantListVO> restaurants;
            
            if (keyword != null && !keyword.trim().isEmpty()) {
                // 关键字搜索
                restaurants = restaurantService.searchRestaurants(keyword.trim());
            } else if (latitude != null && longitude != null) {
                // 地理位置搜索
                restaurants = restaurantService.getNearbyRestaurants(latitude, longitude, radius != null ? radius : 1000);
            } else if (minRating != null || maxRating != null) {
                // 评分范围搜索
                restaurants = restaurantService.getRestaurantsByRatingRange(
                    minRating != null ? minRating : 0.0,
                    maxRating != null ? maxRating : 5.0
                );
            } else if (status != null && !status.trim().isEmpty()) {
                // 状态筛选
                restaurants = restaurantService.getRestaurantsByStatus(status.trim());
            } else if (onlyOpen) {
                // 只显示营业中
                restaurants = restaurantService.getOpenRestaurants();
            } else {
                // 获取所有餐厅
                restaurants = restaurantService.getAllRestaurants();
            }
            
            return Result.success(restaurants);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("获取餐厅列表失败：" + e.getMessage());
        }
    }

    /**
     * 获取餐厅详情
     */
    @Operation(summary = "获取餐厅详情", description = "根据餐厅ID获取详细信息")
    @GetMapping("/{id}")
    public Result<RestaurantDetailVO> getRestaurantDetail(
            @Parameter(description = "餐厅ID") @PathVariable Long id) {
        
        try {
            RestaurantDetailVO restaurant = restaurantService.getRestaurantDetail(id);
            if (restaurant == null) {
                return Result.error("餐厅不存在");
            }
            return Result.success(restaurant);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("获取餐厅详情失败：" + e.getMessage());
        }
    }

    /**
     * 获取高评分餐厅
     */
    @Operation(summary = "获取高评分餐厅", description = "获取评分较高的餐厅列表")
    @GetMapping("/high-rated")
    public Result<List<RestaurantListVO>> getHighRatedRestaurants() {
        
        try {
            List<RestaurantListVO> restaurants = restaurantService.getHighRatedRestaurants();
            return Result.success(restaurants);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("获取高评分餐厅失败：" + e.getMessage());
        }
    }

    /**
     * 获取热门餐厅
     */
    @Operation(summary = "获取热门餐厅", description = "获取热门餐厅列表")
    @GetMapping("/popular")
    public Result<List<RestaurantListVO>> getPopularRestaurants(
            @Parameter(description = "限制数量") @RequestParam(required = false, defaultValue = "10") Integer limit) {
        
        try {
            List<RestaurantListVO> restaurants = restaurantService.getPopularRestaurants(limit);
            return Result.success(restaurants);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("获取热门餐厅失败：" + e.getMessage());
        }
    }

    /**
     * 获取餐厅拥挤程度
     */
    @Operation(summary = "获取餐厅拥挤程度", description = "获取指定餐厅的实时拥挤程度")
    @GetMapping("/{id}/crowd-level")
    public Result<String> getRestaurantCrowdLevel(
            @Parameter(description = "餐厅ID") @PathVariable Long id) {
        
        try {
            String crowdLevel = restaurantService.getRestaurantCrowdLevel(id);
            return Result.success(crowdLevel);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("获取拥挤程度失败：" + e.getMessage());
        }
    }

    /**
     * 检查餐厅营业状态
     */
    @Operation(summary = "检查餐厅营业状态", description = "检查指定餐厅是否营业")
    @GetMapping("/{id}/is-open")
    public Result<Boolean> isRestaurantOpen(
            @Parameter(description = "餐厅ID") @PathVariable Long id) {
        
        try {
            Boolean isOpen = restaurantService.isRestaurantOpen(id);
            return Result.success(isOpen);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("检查营业状态失败：" + e.getMessage());
        }
    }



    /**
     * 获取餐厅客流信息
     */
    @Operation(summary = "获取餐厅客流信息", description = "获取指定餐厅的实时客流数据")
    @GetMapping("/{id}/traffic")
    public Result<Object> getRestaurantTraffic(
            @Parameter(description = "餐厅ID") @PathVariable Long id) {
        
        try {
            Object traffic = restaurantService.getRestaurantTraffic(id);
            return Result.success(traffic);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("获取客流信息失败：" + e.getMessage());
        }
    }

    /**
     * 获取餐厅营业时间
     */
    @Operation(summary = "获取餐厅营业时间", description = "获取指定餐厅的营业时间信息")
    @GetMapping("/{id}/business-hours")
    public Result<Object> getRestaurantBusinessHours(
            @Parameter(description = "餐厅ID") @PathVariable Long id) {
        
        try {
            Object businessHours = restaurantService.getRestaurantBusinessHours(id);
            return Result.success(businessHours);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("获取营业时间失败：" + e.getMessage());
        }
    }

    /**
     * 获取用户收藏的餐厅
     */
    @Operation(summary = "获取用户收藏的餐厅", description = "获取指定用户收藏的餐厅列表")
    @GetMapping("/favorites")
    public Result<List<RestaurantListVO>> getUserFavoriteRestaurants(
            @Parameter(description = "用户ID") @RequestParam Long userId) {
        
        try {
            List<RestaurantListVO> restaurants = restaurantService.getUserFavoriteRestaurants(userId);
            return Result.success(restaurants);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("获取收藏餐厅失败：" + e.getMessage());
        }
    }

    /**
     * 切换餐厅收藏状态
     */
    @Operation(summary = "切换餐厅收藏状态", description = "添加或移除餐厅收藏")
    @PostMapping("/{id}/toggle-favorite")
    public Result<Boolean> toggleRestaurantFavorite(
            @Parameter(description = "餐厅ID") @PathVariable Long id,
            @Parameter(description = "用户ID") @RequestParam Long userId,
            @Parameter(description = "是否收藏") @RequestParam Boolean isFavorite) {
        
        try {
            Boolean result = restaurantService.toggleRestaurantFavorite(userId, id, isFavorite);
            return Result.success(result);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("操作失败：" + e.getMessage());
        }
    }
}
