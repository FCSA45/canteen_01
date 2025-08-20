package com.example.demo01.service;

import com.entity.menu.CurrentMenuConfig;
import com.baomidou.mybatisplus.extension.service.IService;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * 当前菜单配置服务接口
 */
public interface CurrentMenuConfigService extends IService<CurrentMenuConfig> {

    /**
     * 根据餐厅ID、窗口ID、餐次类型和日期查询当前菜单配置
     */
    List<CurrentMenuConfig> getActiveMenuByConditions(Long restaurantId, Long windowId, String mealType, LocalDate configDate);

    /**
     * 根据餐厅ID和日期查询所有当前菜单配置
     */
    List<CurrentMenuConfig> getByRestaurantAndDate(Long restaurantId, LocalDate configDate);

    /**
     * 查询推荐菜品
     */
    List<CurrentMenuConfig> getRecommendedDishes(Long restaurantId, LocalDate configDate);

    /**
     * 添加菜品到当前菜单
     */
    boolean addDishesToCurrentMenu(Long restaurantId, Long windowId, String mealType, 
                                  LocalDate configDate, List<Long> dishIds, Long operatorId);

    /**
     * 批量添加菜品到当前菜单（带详细配置）
     */
    boolean batchAddToCurrentMenu(List<CurrentMenuConfig> configs, Long operatorId);

    /**
     * 从当前菜单移除菜品
     */
    boolean removeDishesFromCurrentMenu(Long restaurantId, Long windowId, String mealType, 
                                       LocalDate configDate, List<Long> dishIds, Long operatorId);

    /**
     * 更新菜品配置
     */
    boolean updateDishConfig(CurrentMenuConfig config, Long operatorId);

    /**
     * 批量更新销售数量
     */
    boolean batchUpdateSoldCount(List<CurrentMenuConfig> configs);

    /**
     * 复制菜单配置到指定日期
     */
    boolean copyMenuToDate(Long restaurantId, Long windowId, String mealType, 
                          LocalDate fromDate, LocalDate toDate, Long operatorId);

    /**
     * 激活/停用菜品
     */
    boolean toggleDishStatus(Long configId, boolean isActive, Long operatorId);

    /**
     * 设置推荐菜品
     */
    boolean setRecommendedDishes(Long restaurantId, LocalDate configDate, List<Long> dishIds, Long operatorId);

    /**
     * 获取菜单配置统计信息
     */
    List<Map<String, Object>> getConfigStats(Long restaurantId, LocalDate startDate, LocalDate endDate);

    /**
     * 检查菜品是否已存在于当前菜单配置中
     */
    boolean isDishExistInCurrentMenu(Long restaurantId, Long windowId, Long dishId, String mealType, LocalDate configDate);

    /**
     * 清空指定条件的菜单配置
     */
    boolean clearMenuConfig(Long restaurantId, Long windowId, String mealType, LocalDate configDate, Long operatorId);

    /**
     * 获取学生端首页菜品数据
     */
    Map<String, Object> getStudentHomeDishes(Long restaurantId, LocalDate date);
}
