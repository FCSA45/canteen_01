package com.example.demo02.controller;

import com.result.Result;
import com.example.demo02.mapper.MenusMapper;
import com.example.demo02.service.WindowService;
import com.example.demo02.service.DishService;
import com.example.demo02.Vo.WindowListVO;
import com.example.demo02.Vo.DishListVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 窗口控制器
 * 处理学生端窗口相关请求
 */
@Tag(name = "窗口管理", description = "学生端窗口信息相关接口")
@RestController
@RequestMapping("/api/windows")
@CrossOrigin
public class WindowController {

    @Autowired
    private WindowService windowService;

    @Autowired
    private DishService dishService;

    @Autowired
    private MenusMapper menusMapper;

    /**
     * 获取窗口列表
     */
    @Operation(summary = "获取窗口列表", description = "获取窗口列表，支持多种筛选条件")
    @GetMapping
    public Result<List<WindowListVO>> getWindows(
            @Parameter(description = "餐厅ID") @RequestParam(required = false) Long restaurantId,
            @Parameter(description = "楼层") @RequestParam(required = false) Integer floor,
            @Parameter(description = "楼层ID") @RequestParam(required = false) Long floorId,
            @Parameter(description = "状态") @RequestParam(required = false) String status,
            @Parameter(description = "类型") @RequestParam(required = false) String type) {
        try {
            System.out.println("WindowController.getWindows - 请求参数: restaurantId=" + restaurantId + ", floor=" + floor + ", floorId=" + floorId + ", status=" + status + ", type=" + type);
            
            List<WindowListVO> windows;
            
            if (floorId != null) {
                // 按楼层ID筛选
                windows = windowService.getWindowsByFloor(floorId);
            } else if (restaurantId != null && floor != null) {
                // 按餐厅和楼层筛选
                windows = windowService.getWindowsByRestaurantAndFloor(restaurantId, floor);
            } else if (restaurantId != null) {
                // 按餐厅筛选
                System.out.println("调用windowService.getWindowsByRestaurant, restaurantId=" + restaurantId);
                windows = windowService.getWindowsByRestaurant(restaurantId);
            } else if (status != null) {
                // 按状态筛选
                windows = windowService.getWindowsByStatus(status);
            } else if (type != null) {
                // 按类型筛选
                windows = windowService.getWindowsByType(type, restaurantId);
            } else {
                // 获取所有窗口（使用热门窗口作为默认）
                windows = windowService.getPopularWindows(100);
            }
            
            System.out.println("WindowController.getWindows - 返回窗口数量: " + windows.size());
            if (!windows.isEmpty()) {
                WindowListVO firstWindow = windows.get(0);
                System.out.println("WindowController.getWindows - 第一个窗口数据: id=" + firstWindow.getId() + 
                    ", name=" + firstWindow.getName() + 
                    ", restaurantId=" + firstWindow.getRestaurantId() + 
                    ", floorNumber=" + firstWindow.getFloorNumber() +
                    ", imageUrl=" + firstWindow.getImageUrl());
            }
            
            return Result.success(windows);
        } catch (Exception e) {
            System.err.println("WindowController.getWindows - 异常: " + e.getMessage());
            e.printStackTrace();
            return Result.error("获取窗口列表失败：" + e.getMessage());
        }
    }

    /**
     * 获取窗口详情
     */
    @Operation(summary = "获取窗口详情", description = "根据窗口ID获取详细信息")
    @GetMapping("/{id}")
    public Result<WindowListVO> getWindowDetail(
            @Parameter(description = "窗口ID") @PathVariable Long id) {
        try {
            WindowListVO windowDetail = windowService.getWindowDetail(id);
            if (windowDetail != null) {
                return Result.success(windowDetail);
            } else {
                return Result.error("窗口不存在");
            }
        } catch (Exception e) {
            return Result.error("获取窗口详情失败：" + e.getMessage());
        }
    }

    /**
     * 获取窗口菜品列表
     */
    @Operation(summary = "获取窗口菜品列表", description = "获取指定窗口的菜品列表")
    @GetMapping("/{windowId}/dishes")
    public Result<List<DishListVO>> getWindowDishes(
            @Parameter(description = "窗口ID") @PathVariable Long windowId) {
        try {
            List<DishListVO> dishes = dishService.getDishesByWindow(windowId);
            return Result.success(dishes);
        } catch (Exception e) {
            return Result.error("获取窗口菜品失败：" + e.getMessage());
        }
    }

    /**
     * 调试接口：查看学生端识别到的激活菜单
     */
    @Operation(summary = "调试-查看激活菜单", description = "返回当日与最新的激活菜单关键信息，便于联调")
    @GetMapping("/{windowId}/active-menu-debug")
    public Result<java.util.Map<String, Object>> getActiveMenuDebug(
            @Parameter(description = "窗口ID") @PathVariable Long windowId) {
        try {
            java.util.Map<String, Object> out = new java.util.HashMap<>();
            com.entity.menu.Menus today = menusMapper.selectTodayActiveMenuByWindow(windowId);
            com.entity.menu.Menus latest = menusMapper.selectLatestActiveMenuByWindow(windowId);

            if (today != null) {
                out.put("todayMenuId", today.getId());
                out.put("todayDate", today.getDate());
                out.put("todayStatus", today.getStatus());
                out.put("todayIsActive", today.getIsActive());
                out.put("todayDishesSize", today.getDishes() == null ? 0 : today.getDishes().length());
            } else {
                out.put("todayMenuId", null);
            }

            if (latest != null) {
                out.put("latestMenuId", latest.getId());
                out.put("latestDate", latest.getDate());
                out.put("latestStatus", latest.getStatus());
                out.put("latestIsActive", latest.getIsActive());
                out.put("latestDishesSize", latest.getDishes() == null ? 0 : latest.getDishes().length());
            } else {
                out.put("latestMenuId", null);
            }

            return Result.success(out);
        } catch (Exception e) {
            return Result.error("获取激活菜单调试信息失败：" + e.getMessage());
        }
    }

    /**
     * 获取窗口排队信息
     */
    @Operation(summary = "获取窗口排队信息", description = "获取窗口详细排队信息")
    @GetMapping("/{windowId}/queue")
    public Result<Map<String, Object>> getWindowQueue(
            @Parameter(description = "窗口ID") @PathVariable Long windowId) {
        try {
            Map<String, Object> queueInfo = windowService.getWindowQueueInfo(windowId);
            return Result.success(queueInfo);
        } catch (Exception e) {
            return Result.error("获取排队信息失败：" + e.getMessage());
        }
    }

    /**
     * 检查窗口营业状态
     */
    @Operation(summary = "检查窗口营业状态", description = "检查指定窗口是否营业")
    @GetMapping("/{windowId}/is-open")
    public Result<Boolean> isWindowOpen(
            @Parameter(description = "窗口ID") @PathVariable Long windowId) {
        try {
            Boolean isOpen = windowService.isWindowOpen(windowId);
            return Result.success(isOpen);
        } catch (Exception e) {
            return Result.error("检查营业状态失败：" + e.getMessage());
        }
    }

    /**
     * 根据餐厅获取窗口列表
     */
    @Operation(summary = "根据餐厅获取窗口列表", description = "获取指定餐厅的窗口列表")
    @GetMapping("/restaurant/{restaurantId}")
    public Result<List<WindowListVO>> getWindowsByRestaurant(
            @Parameter(description = "餐厅ID") @PathVariable Long restaurantId,
            @Parameter(description = "楼层筛选") @RequestParam(required = false) Integer floor) {
        try {
            List<WindowListVO> windows;
            if (floor != null) {
                windows = windowService.getWindowsByRestaurantAndFloor(restaurantId, floor);
            } else {
                windows = windowService.getWindowsByRestaurant(restaurantId);
            }
            return Result.success(windows);
        } catch (Exception e) {
            return Result.error("获取窗口列表失败：" + e.getMessage());
        }
    }

    /**
     * 根据楼层获取窗口列表
     */
    @Operation(summary = "根据楼层获取窗口列表", description = "获取指定楼层的窗口列表")
    @GetMapping("/floor/{floorId}")
    public Result<List<WindowListVO>> getWindowsByFloor(
            @Parameter(description = "楼层ID") @PathVariable Long floorId) {
        try {
            List<WindowListVO> windows = windowService.getWindowsByFloor(floorId);
            return Result.success(windows);
        } catch (Exception e) {
            return Result.error("获取楼层窗口失败：" + e.getMessage());
        }
    }

    /**
     * 搜索窗口
     */
    @Operation(summary = "搜索窗口", description = "根据关键词搜索窗口")
    @GetMapping("/search")
    public Result<List<WindowListVO>> searchWindows(
            @Parameter(description = "搜索关键词") @RequestParam String keyword) {
        try {
            List<WindowListVO> searchResults = windowService.searchWindows(keyword);
            return Result.success(searchResults);
        } catch (Exception e) {
            return Result.error("搜索窗口失败：" + e.getMessage());
        }
    }

    /**
     * 根据状态获取窗口列表
     */
    @Operation(summary = "根据状态获取窗口列表", description = "获取指定状态的窗口列表")
    @GetMapping("/status/{status}")
    public Result<List<WindowListVO>> getWindowsByStatus(
            @Parameter(description = "窗口状态") @PathVariable String status) {
        try {
            List<WindowListVO> windows = windowService.getWindowsByStatus(status);
            return Result.success(windows);
        } catch (Exception e) {
            return Result.error("获取窗口列表失败：" + e.getMessage());
        }
    }

    /**
     * 根据窗口类型获取窗口列表
     */
    @Operation(summary = "根据窗口类型获取窗口列表", description = "获取指定类型的窗口列表")
    @GetMapping("/type/{type}")
    public Result<List<WindowListVO>> getWindowsByType(
            @Parameter(description = "窗口类型") @PathVariable String type,
            @Parameter(description = "餐厅ID") @RequestParam(required = false) Long restaurantId) {
        try {
            List<WindowListVO> windows = windowService.getWindowsByType(type, restaurantId);
            return Result.success(windows);
        } catch (Exception e) {
            return Result.error("获取窗口列表失败：" + e.getMessage());
        }
    }

    /**
     * 获取有菜品的窗口列表
     */
    @Operation(summary = "获取有菜品的窗口列表", description = "获取有菜品的窗口列表")
    @GetMapping("/with-dishes")
    public Result<List<WindowListVO>> getWindowsWithDishes(
            @Parameter(description = "餐厅ID") @RequestParam(required = false) Long restaurantId) {
        try {
            List<WindowListVO> windowsWithDishes = windowService.getWindowsWithDishes(restaurantId);
            return Result.success(windowsWithDishes);
        } catch (Exception e) {
            return Result.error("获取窗口列表失败：" + e.getMessage());
        }
    }

    /**
     * 获取热门窗口
     */
    @Operation(summary = "获取热门窗口", description = "获取热门窗口列表")
    @GetMapping("/popular")
    public Result<List<WindowListVO>> getPopularWindows(
            @Parameter(description = "限制数量") @RequestParam(required = false, defaultValue = "10") Integer limit) {
        try {
            List<WindowListVO> popularWindows = windowService.getPopularWindows(limit);
            return Result.success(popularWindows);
        } catch (Exception e) {
            return Result.error("获取热门窗口失败：" + e.getMessage());
        }
    }

    /**
     * 获取窗口性能统计
     */
    @Operation(summary = "获取窗口性能统计", description = "获取窗口的性能统计数据")
    @GetMapping("/{windowId}/performance")
    public Result<Map<String, Object>> getWindowPerformance(
            @Parameter(description = "窗口ID") @PathVariable Long windowId) {
        try {
            Map<String, Object> performance = windowService.getWindowPerformance(windowId);
            return Result.success(performance);
        } catch (Exception e) {
            return Result.error("获取窗口性能统计失败：" + e.getMessage());
        }
    }

    /**
     * 获取窗口评价
     */
    @Operation(summary = "获取窗口评价", description = "获取窗口评价列表")
    @GetMapping("/{windowId}/reviews")
    public Result<Map<String, Object>> getWindowReviews(
            @Parameter(description = "窗口ID") @PathVariable Long windowId,
            @Parameter(description = "页码") @RequestParam(required = false, defaultValue = "1") Integer page,
            @Parameter(description = "每页大小") @RequestParam(required = false, defaultValue = "10") Integer size) {
        try {
            Map<String, Object> reviews = windowService.getWindowReviews(windowId, page, size);
            return Result.success(reviews);
        } catch (Exception e) {
            return Result.error("获取窗口评价失败：" + e.getMessage());
        }
    }

    /**
     * 获取推荐窗口
     */
    @Operation(summary = "获取推荐窗口", description = "获取个性化推荐窗口")
    @GetMapping("/recommended")
    public Result<List<WindowListVO>> getRecommendedWindows(
            @Parameter(description = "用户ID") @RequestParam Long userId,
            @Parameter(description = "限制数量") @RequestParam(required = false, defaultValue = "5") Integer limit) {
        try {
            List<WindowListVO> recommendedWindows = windowService.getRecommendedWindows(userId, limit);
            return Result.success(recommendedWindows);
        } catch (Exception e) {
            return Result.error("获取推荐窗口失败：" + e.getMessage());
        }
    }

    /**
     * 获取附近窗口
     */
    @Operation(summary = "获取附近窗口", description = "获取附近的窗口列表")
    @GetMapping("/nearby")
    public Result<List<WindowListVO>> getNearbyWindows(
            @Parameter(description = "纬度") @RequestParam Double latitude,
            @Parameter(description = "经度") @RequestParam Double longitude,
            @Parameter(description = "搜索半径(米)") @RequestParam(required = false, defaultValue = "1000") Integer radius) {
        try {
            List<WindowListVO> nearbyWindows = windowService.getNearbyWindows(latitude, longitude, radius);
            return Result.success(nearbyWindows);
        } catch (Exception e) {
            return Result.error("获取附近窗口失败：" + e.getMessage());
        }
    }
}
