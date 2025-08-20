package com.example.demo01.controller;

import com.example.demo01.service.MenuDishesService;
import com.result.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 菜单菜品关联管理 Controller
 */
@Slf4j
@RestController
@RequestMapping("/admin/menu-dishes")
public class MenuDishesController {

    @Autowired
    private MenuDishesService menuDishesService;

    /**
     * 获取菜单的所有菜品
     * @param menuId 菜单ID
     * @return 菜品列表
     */
    @GetMapping("/menu/{menuId}")
    public Result<List<Map<String, Object>>> getMenuDishes(@PathVariable Long menuId) {
        return menuDishesService.getMenuDishes(menuId);
    }

    /**
     * 添加菜品到菜单
     * @param menuId 菜单ID
     * @param data 菜品数据
     * @return 添加结果
     */
    @PostMapping("/menu/{menuId}/dish")
    public Result<?> addDishToMenu(@PathVariable Long menuId, @RequestBody Map<String, Object> data) {
        try {
            Long dishId = Long.valueOf(data.get("dishId").toString());
            BigDecimal menuPrice = data.get("menuPrice") != null ? 
                new BigDecimal(data.get("menuPrice").toString()) : null;
            Integer sortOrder = data.get("sortOrder") != null ? 
                (Integer) data.get("sortOrder") : null;
            
            return menuDishesService.addDishToMenu(menuId, dishId, menuPrice, sortOrder);
        } catch (Exception e) {
            log.error("添加菜品到菜单失败", e);
            return Result.error("参数格式错误: " + e.getMessage());
        }
    }

    /**
     * 从菜单移除菜品
     * @param menuId 菜单ID
     * @param dishId 菜品ID
     * @return 移除结果
     */
    @DeleteMapping("/menu/{menuId}/dish/{dishId}")
    public Result<?> removeDishFromMenu(@PathVariable Long menuId, @PathVariable Long dishId) {
        return menuDishesService.removeDishFromMenu(menuId, dishId);
    }

    /**
     * 批量添加菜品到菜单
     * @param menuId 菜单ID
     * @param data 菜品数据列表
     * @return 添加结果
     */
    @PostMapping("/menu/{menuId}/dishes/batch")
    public Result<?> batchAddDishesToMenu(@PathVariable Long menuId, @RequestBody Map<String, Object> data) {
        try {
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> dishData = (List<Map<String, Object>>) data.get("dishes");
            return menuDishesService.batchAddDishesToMenu(menuId, dishData);
        } catch (Exception e) {
            log.error("批量添加菜品到菜单失败", e);
            return Result.error("参数格式错误: " + e.getMessage());
        }
    }

    /**
     * 更新菜单菜品信息
     * @param menuId 菜单ID
     * @param dishId 菜品ID
     * @param data 更新数据
     * @return 更新结果
     */
    @PutMapping("/menu/{menuId}/dish/{dishId}")
    public Result<?> updateMenuDish(@PathVariable Long menuId, 
                                   @PathVariable Long dishId, 
                                   @RequestBody Map<String, Object> data) {
        return menuDishesService.updateMenuDish(menuId, dishId, data);
    }

    /**
     * 获取窗口菜单菜品
     * @param windowId 窗口ID
     * @param date 日期
     * @param mealType 餐次类型
     * @return 菜品列表
     */
    @GetMapping("/window/{windowId}")
    public Result<List<Map<String, Object>>> getWindowMenuDishes(
            @PathVariable Long windowId,
            @RequestParam String date,
            @RequestParam String mealType) {
        return menuDishesService.getWindowMenuDishes(windowId, date, mealType);
    }

    /**
     * 清空菜单的所有菜品
     * @param menuId 菜单ID
     * @return 清空结果
     */
    @DeleteMapping("/menu/{menuId}/dishes")
    public Result<?> clearMenuDishes(@PathVariable Long menuId) {
        return menuDishesService.clearMenuDishes(menuId);
    }

    /**
     * 复制菜单菜品
     * @param data 复制数据
     * @return 复制结果
     */
    @PostMapping("/copy")
    public Result<?> copyMenuDishes(@RequestBody Map<String, Object> data) {
        try {
            Long sourceMenuId = Long.valueOf(data.get("sourceMenuId").toString());
            Long targetMenuId = Long.valueOf(data.get("targetMenuId").toString());
            return menuDishesService.copyMenuDishes(sourceMenuId, targetMenuId);
        } catch (Exception e) {
            log.error("复制菜单菜品失败", e);
            return Result.error("参数格式错误: " + e.getMessage());
        }
    }

    /**
     * 更新菜品排序
     * @param menuId 菜单ID
     * @param data 排序数据
     * @return 更新结果
     */
    @PutMapping("/menu/{menuId}/sort")
    public Result<?> updateDishesSort(@PathVariable Long menuId, @RequestBody Map<String, Object> data) {
        try {
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> dishSortData = (List<Map<String, Object>>) data.get("dishSort");
            return menuDishesService.updateDishesSort(menuId, dishSortData);
        } catch (Exception e) {
            log.error("更新菜品排序失败", e);
            return Result.error("参数格式错误: " + e.getMessage());
        }
    }

    /**
     * 获取菜单统计信息
     * @param menuId 菜单ID
     * @return 统计信息
     */
    @GetMapping("/menu/{menuId}/statistics")
    public Result<Map<String, Object>> getMenuStatistics(@PathVariable Long menuId) {
        return menuDishesService.getMenuStatistics(menuId);
    }

    /**
     * 从JSON数据迁移到关联表
     * @param menuId 菜单ID
     * @param data 包含JSON数据的请求体
     * @return 迁移结果
     */
    @PostMapping("/menu/{menuId}/migrate")
    public Result<?> migrateFromJson(@PathVariable Long menuId, @RequestBody Map<String, Object> data) {
        try {
            String dishesJson = (String) data.get("dishesJson");
            return menuDishesService.migrateFromJson(menuId, dishesJson);
        } catch (Exception e) {
            log.error("从JSON迁移菜品失败", e);
            return Result.error("参数格式错误: " + e.getMessage());
        }
    }
}
