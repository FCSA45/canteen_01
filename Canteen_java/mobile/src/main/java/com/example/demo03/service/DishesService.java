package com.example.demo03.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.entity.dish.Dishes;

import java.util.List;
import java.util.Map;

/**
 * 菜品服务接口
 * 支持移动端菜品管理的所有功能
 * 
 * @author AI Assistant
 * @since 2024-12-20
 */
public interface DishesService extends IService<Dishes> {

    /**
     * 分页获取菜品列表（支持搜索和筛选）
     * @param params 查询参数（包含分页、搜索、筛选条件）
     * @return 分页结果
     */
    Map<String, Object> getDishesWithPagination(Map<String, Object> params);

    /**
     * 创建新菜品
     * @param dishData 菜品数据
     * @return 创建结果
     */
    Map<String, Object> createDish(Map<String, Object> dishData);

    /**
     * 更新菜品信息
     * @param dishData 菜品数据（包含ID）
     * @return 更新结果
     */
    Map<String, Object> updateDish(Map<String, Object> dishData);

    /**
     * 删除菜品（逻辑删除）
     * @param dishId 菜品ID
     * @return 删除结果
     */
    Map<String, Object> deleteDish(Long dishId);

    /**
     * 获取菜品详情
     * @param dishId 菜品ID
     * @return 菜品详情
     */
    Map<String, Object> getDishDetail(Long dishId);

    /**
     * 更新菜品状态
     * @param dishId 菜品ID
     * @param isAvailable 是否在售
     * @return 更新结果
     */
    Map<String, Object> updateDishStatus(Long dishId, Boolean isAvailable);

    /**
     * 获取菜品统计信息
     * @param dishId 菜品ID
     * @return 统计信息
     */
    Map<String, Object> getDishStatistics(Long dishId);

    /**
     * 批量更新菜品
     * @param dishes 菜品列表
     * @return 更新结果
     */
    Map<String, Object> batchUpdateDishes(List<Map<String, Object>> dishes);

    /**
     * 批量删除菜品
     * @param dishIds 菜品ID列表
     * @return 删除结果
     */
    Map<String, Object> batchDeleteDishes(List<Long> dishIds);

    /**
     * 获取窗口可用菜品列表（用于菜单编辑）
     * @param windowId 窗口ID
     * @return 可用菜品列表
     */
    List<Map<String, Object>> getAvailableDishesForMenu(Long windowId);
} 