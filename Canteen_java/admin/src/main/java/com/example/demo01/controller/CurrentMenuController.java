package com.example.demo01.controller;

import com.result.Result;
import com.example.demo01.service.CurrentMenuService;
import com.entity.menu.CurrentMenu;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * 当前菜单控制器
 */
@Slf4j
@RestController
@RequestMapping("/admin/current-menu")
@Tag(name = "当前菜单管理", description = "当前菜单相关接口")
public class CurrentMenuController {

    @Autowired
    private CurrentMenuService currentMenuService;

    /**
     * 查询当前菜单列表
     */
    @GetMapping("/list")
    @Operation(summary = "查询当前菜单列表")
    public Result<List<CurrentMenu>> getCurrentMenuList(@RequestParam Long restaurantId,
                                                       @RequestParam(required = false) Long windowId,
                                                       @RequestParam(required = false) String mealType,
                                                       @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate menuDate) {
        try {
            if (menuDate == null) {
                menuDate = LocalDate.now();
            }
            List<CurrentMenu> menus = currentMenuService.getCurrentMenuList(restaurantId, windowId, mealType, menuDate);
            return Result.success(menus);
        } catch (Exception e) {
            log.error("查询当前菜单列表失败", e);
            return Result.error("查询失败：" + e.getMessage());
        }
    }

    /**
     * 清空当前菜单
     */
    @DeleteMapping("/clear")
    @Operation(summary = "清空当前菜单")
    public Result<Boolean> clearCurrentMenu(@RequestParam Long restaurantId,
                                           @RequestParam(required = false) Long windowId,
                                           @RequestParam(required = false) String mealType,
                                           @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate menuDate) {
        try {
            if (menuDate == null) {
                menuDate = LocalDate.now();
            }
            boolean success = currentMenuService.clearCurrentMenu(restaurantId, windowId, mealType, menuDate);
            if (success) {
                return Result.success(true, "当前菜单已清空");
            } else {
                return Result.error("清空失败");
            }
        } catch (Exception e) {
            log.error("清空当前菜单失败", e);
            return Result.error("清空失败：" + e.getMessage());
        }
    }

    /**
     * 批量添加菜品到当前菜单
     */
    @PostMapping("/batch-add")
    @Operation(summary = "批量添加菜品到当前菜单")
    public Result<Boolean> batchAddToCurrentMenu(@RequestBody List<CurrentMenu> currentMenus) {
        try {
            // 从请求中获取操作员信息
            Long operatorId = 1L; // 这里应该从JWT或session中获取
            String operatorName = "管理员"; // 这里应该从JWT或session中获取
            
            boolean success = currentMenuService.batchAddToCurrentMenu(currentMenus, operatorId, operatorName);
            if (success) {
                return Result.success(true, "菜品已成功添加到当前菜单");
            } else {
                return Result.error("添加失败");
            }
        } catch (Exception e) {
            log.error("批量添加菜品到当前菜单失败", e);
            return Result.error("添加失败：" + e.getMessage());
        }
    }

    /**
     * 更新菜品可用状态
     */
    @PutMapping("/availability")
    @Operation(summary = "更新菜品可用状态")
    public Result<Boolean> updateMenuAvailability(@RequestParam List<Long> menuIds,
                                                 @RequestParam Boolean isAvailable) {
        try {
            Long updatedBy = 1L; // 这里应该从JWT或session中获取
            boolean success = currentMenuService.updateMenuAvailability(menuIds, isAvailable, updatedBy);
            if (success) {
                String status = isAvailable ? "上架" : "下架";
                return Result.success(true, "菜品状态已更新为" + status);
            } else {
                return Result.error("更新失败");
            }
        } catch (Exception e) {
            log.error("更新菜品可用状态失败", e);
            return Result.error("更新失败：" + e.getMessage());
        }
    }

    /**
     * 获取菜单统计信息
     */
    @GetMapping("/statistics")
    @Operation(summary = "获取菜单统计信息")
    public Result<Map<String, Object>> getMenuStatistics(@RequestParam Long restaurantId,
                                                         @RequestParam(required = false) Long windowId,
                                                         @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate menuDate) {
        try {
            if (menuDate == null) {
                menuDate = LocalDate.now();
            }
            Map<String, Object> statistics = currentMenuService.getMenuStatistics(restaurantId, windowId, menuDate);
            return Result.success(statistics);
        } catch (Exception e) {
            log.error("获取菜单统计信息失败", e);
            return Result.error("获取统计失败：" + e.getMessage());
        }
    }

    /**
     * 从备用菜单切换到当前菜单
     */
    @PostMapping("/switch-from-backup")
    @Operation(summary = "从备用菜单切换到当前菜单")
    public Result<Boolean> switchFromBackupMenu(@RequestParam Long restaurantId,
                                               @RequestParam(required = false) Long windowId,
                                               @RequestParam String mealType,
                                               @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate menuDate,
                                               @RequestParam(required = false) String switchReason) {
        try {
            Long operatorId = 1L; // 这里应该从JWT或session中获取
            String operatorName = "管理员"; // 这里应该从JWT或session中获取
            if (switchReason == null || switchReason.trim().isEmpty()) {
                switchReason = "手动切换备用菜单";
            }
            
            boolean success = currentMenuService.switchFromBackupMenu(
                    restaurantId, windowId, mealType, menuDate, operatorId, operatorName, switchReason);
            
            if (success) {
                return Result.success(true, "备用菜单已成功切换到当前菜单");
            } else {
                return Result.error("切换失败，未找到合适的备用菜单配置");
            }
        } catch (Exception e) {
            log.error("从备用菜单切换到当前菜单失败", e);
            return Result.error("切换失败：" + e.getMessage());
        }
    }
}
