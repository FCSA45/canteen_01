package com.example.demo01.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.entity.menu.CurrentMenu;

import java.time.LocalDate;
import java.util.List;

/**
 * 当前菜单服务接口
 */
public interface CurrentMenuService extends IService<CurrentMenu> {

    /**
     * 根据条件查询当前菜单列表
     */
    List<CurrentMenu> getCurrentMenuList(Long restaurantId, Long windowId, String mealType, LocalDate menuDate);

    /**
     * 从备用菜单切换到当前菜单
     */
    boolean switchFromBackupMenu(Long restaurantId, Long windowId, String mealType, 
                                LocalDate menuDate, Long operatorId, String operatorName,
                                String switchReason);

    /**
     * 清空当前菜单
     */
    boolean clearCurrentMenu(Long restaurantId, Long windowId, String mealType, LocalDate menuDate);

    /**
     * 批量上架菜品到当前菜单
     */
    boolean batchAddToCurrentMenu(List<CurrentMenu> currentMenus, Long operatorId, String operatorName);

    /**
     * 更新菜单可用状态
     */
    boolean updateMenuAvailability(List<Long> menuIds, Boolean isAvailable, Long updatedBy);

    /**
     * 获取菜单统计信息
     */
    java.util.Map<String, Object> getMenuStatistics(Long restaurantId, Long windowId, LocalDate menuDate);
}
