package com.example.demo02.controller;

import com.result.Result;
import com.example.demo02.service.FloorService;
import com.example.demo02.Vo.FloorListVO;
import com.example.demo02.Vo.FloorDetailVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 学生端楼层控制器
 * 处理楼层信息相关请求
 */
@Tag(name = "楼层管理", description = "学生端楼层信息相关接口")
@RestController
@RequestMapping("/api")
@CrossOrigin
public class FloorController {

    @Autowired
    private FloorService floorService;

    /**
     * 获取指定餐厅的楼层列表
     * 对应前端API: /api/restaurants/{restaurantId}/floors
     */
    @Operation(summary = "获取餐厅楼层列表", description = "根据餐厅ID获取楼层列表")
    @GetMapping("/restaurants/{restaurantId}/floors")
    public Result<List<FloorListVO>> getRestaurantFloors(
            @Parameter(description = "餐厅ID") @PathVariable Long restaurantId) {
        
        try {
            List<FloorListVO> floors = floorService.getFloorsByRestaurantId(restaurantId);
            return Result.success(floors);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("获取楼层列表失败：" + e.getMessage());
        }
    }

    /**
     * 获取楼层详情
     */
    @Operation(summary = "获取楼层详情", description = "根据楼层ID获取详细信息")
    @GetMapping("/floors/{floorId}")
    public Result<FloorDetailVO> getFloorDetail(
            @Parameter(description = "楼层ID") @PathVariable Long floorId) {
        
        try {
            FloorDetailVO floor = floorService.getFloorDetail(floorId);
            if (floor == null) {
                return Result.error("楼层不存在");
            }
            return Result.success(floor);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("获取楼层详情失败：" + e.getMessage());
        }
    }

    /**
     * 获取指定餐厅的活跃楼层列表
     */
    @Operation(summary = "获取活跃楼层列表", description = "获取指定餐厅营业中的楼层列表")
    @GetMapping("/restaurants/{restaurantId}/floors/active")
    public Result<List<FloorListVO>> getActiveFloors(
            @Parameter(description = "餐厅ID") @PathVariable Long restaurantId) {
        
        try {
            List<FloorListVO> floors = floorService.getActiveFloors(restaurantId);
            return Result.success(floors);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("获取活跃楼层列表失败：" + e.getMessage());
        }
    }

    /**
     * 检查楼层营业状态
     */
    @Operation(summary = "检查楼层营业状态", description = "检查指定楼层是否营业")
    @GetMapping("/floors/{floorId}/is-open")
    public Result<Boolean> isFloorOpen(
            @Parameter(description = "楼层ID") @PathVariable Long floorId) {
        
        try {
            Boolean isOpen = floorService.isFloorOpen(floorId);
            return Result.success(isOpen);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("检查楼层营业状态失败：" + e.getMessage());
        }
    }

    /**
     * 获取楼层窗口数量
     */
    @Operation(summary = "获取楼层窗口数量", description = "获取指定楼层的窗口总数")
    @GetMapping("/floors/{floorId}/window-count")
    public Result<Integer> getWindowCount(
            @Parameter(description = "楼层ID") @PathVariable Long floorId) {
        
        try {
            Integer count = floorService.getWindowCountByFloor(floorId);
            return Result.success(count);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("获取窗口数量失败：" + e.getMessage());
        }
    }

    /**
     * 获取楼层营业窗口数量
     */
    @Operation(summary = "获取楼层营业窗口数量", description = "获取指定楼层营业中的窗口数量")
    @GetMapping("/floors/{floorId}/open-window-count")
    public Result<Integer> getOpenWindowCount(
            @Parameter(description = "楼层ID") @PathVariable Long floorId) {
        
        try {
            Integer count = floorService.getOpenWindowCountByFloor(floorId);
            return Result.success(count);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("获取营业窗口数量失败：" + e.getMessage());
        }
    }
} 