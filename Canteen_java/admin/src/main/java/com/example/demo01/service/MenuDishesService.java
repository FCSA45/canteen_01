package com.example.demo01.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.demo01.entity.MenuDishes;
import com.result.Result;

import java.util.List;
import java.util.Map;

/**
 * 菜单菜品关联表 Service接口
 */
public interface MenuDishesService extends IService<MenuDishes> {

    /**
     * 获取菜单的所有菜品信息
     * @param menuId 菜单ID
     * @return 菜品信息列表
     */
    Result<List<Map<String, Object>>> getMenuDishes(Long menuId);

    /**
     * 添加菜品到菜单
     * @param menuId 菜单ID
     * @param dishId 菜品ID
     * @param menuPrice 菜单价格（可选，覆盖原价格）
     * @param sortOrder 排序（可选）
     * @return 添加结果
     */
    Result<?> addDishToMenu(Long menuId, Long dishId, java.math.BigDecimal menuPrice, Integer sortOrder);

    /**
     * 从菜单移除菜品
     * @param menuId 菜单ID
     * @param dishId 菜品ID
     * @return 移除结果
     */
    Result<?> removeDishFromMenu(Long menuId, Long dishId);

    /**
     * 批量添加菜品到菜单
     * @param menuId 菜单ID
     * @param dishData 菜品数据列表
     * @return 添加结果
     */
    Result<?> batchAddDishesToMenu(Long menuId, List<Map<String, Object>> dishData);

    /**
     * 更新菜单菜品信息
     * @param menuId 菜单ID
     * @param dishId 菜品ID
     * @param updateData 更新数据
     * @return 更新结果
     */
    Result<?> updateMenuDish(Long menuId, Long dishId, Map<String, Object> updateData);

    /**
     * 获取窗口在指定日期的菜单菜品
     * @param windowId 窗口ID
     * @param date 日期
     * @param mealType 餐次类型
     * @return 菜单菜品信息
     */
    Result<List<Map<String, Object>>> getWindowMenuDishes(Long windowId, String date, String mealType);

    /**
     * 清空菜单的所有菜品
     * @param menuId 菜单ID
     * @return 清空结果
     */
    Result<?> clearMenuDishes(Long menuId);

    /**
     * 复制菜单菜品到另一个菜单
     * @param sourceMenuId 源菜单ID
     * @param targetMenuId 目标菜单ID
     * @return 复制结果
     */
    Result<?> copyMenuDishes(Long sourceMenuId, Long targetMenuId);

    /**
     * 更新菜单菜品排序
     * @param menuId 菜单ID
     * @param dishSortData 菜品排序数据
     * @return 更新结果
     */
    Result<?> updateDishesSort(Long menuId, List<Map<String, Object>> dishSortData);

    /**
     * 获取菜单统计信息
     * @param menuId 菜单ID
     * @return 统计信息（菜品数量、平均价格等）
     */
    Result<Map<String, Object>> getMenuStatistics(Long menuId);

    /**
     * 从JSON数据迁移到关联表
     * @param menuId 菜单ID
     * @param dishesJson JSON格式的菜品数据
     * @return 迁移结果
     */
    Result<?> migrateFromJson(Long menuId, String dishesJson);
}
