package com.example.demo03.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.entity.menu.Menus;


import java.util.List;
import java.util.Map;

/**
 * 菜单服务接口
 */
public interface MenusService extends IService<Menus> {

    /**
     * 获取窗口的所有菜单版本
     * @param windowId 窗口ID
     * @param date 日期（可选）
     * @param mealType 餐时类型（可选）
     * @return 菜单列表
     */
    List<Map<String, Object>> getWindowMenus(Long windowId, String date, String mealType);

    /**
     * 创建新菜单
     * @param menuData 菜单数据
     * @return 创建结果
     */
    Map<String, Object> createMenu(Map<String, Object> menuData);

    /**
     * 更新菜单
     * @param menuId 菜单ID
     * @param menuData 菜单数据
     * @return 更新结果
     */
    Map<String, Object> updateMenu(Long menuId, Map<String, Object> menuData);

    /**
     * 删除菜单
     * @param menuId 菜单ID
     * @return 删除结果
     */
    Map<String, Object> deleteMenu(Long menuId);

    /**
     * 发布菜单
     * @param menuId 菜单ID
     * @return 发布结果
     */
    Map<String, Object> publishMenu(Long menuId);

    /**
     * 撤销菜单发布
     * @param menuId 菜单ID
     * @return 撤销结果
     */
    Map<String, Object> unpublishMenu(Long menuId);

    /**
     * 复制菜单
     * @param menuId 源菜单ID
     * @param newMenuData 新菜单数据
     * @return 复制结果
     */
    Map<String, Object> duplicateMenu(Long menuId, Map<String, Object> newMenuData);

    /**
     * 获取菜单详情
     * @param menuId 菜单ID
     * @return 菜单详情
     */
    Map<String, Object> getMenuDetail(Long menuId);

    /**
     * 获取活跃菜单
     * @param windowId 窗口ID
     * @param date 日期
     * @param mealType 餐时类型
     * @return 活跃菜单
     */
    Map<String, Object> getActiveMenu(Long windowId, String date, String mealType);

    /**
     * 获取可用菜品列表（用于菜单编辑）
     * @param windowId 窗口ID
     * @return 菜品列表
     */
    List<Map<String, Object>> getAvailableDishes(Long windowId);

    /**
     * 更新菜单中的菜品
     * @param menuId 菜单ID
     * @param dishes 菜品列表
     * @return 更新结果
     */
    Map<String, Object> updateMenuDishes(Long menuId, List<Map<String, Object>> dishes);

    /**
     * 获取菜单统计信息
     * @param menuId 菜单ID
     * @return 统计信息
     */
    Map<String, Object> getMenuStatistics(Long menuId);

    /**
     * 获取菜单模板
     * @param windowId 窗口ID
     * @param templateType 模板类型
     * @return 模板列表
     */
    List<Map<String, Object>> getMenuTemplates(Long windowId, String templateType);

    /**
     * 从模板创建菜单
     * @param templateId 模板ID
     * @param menuData 菜单数据
     * @return 创建结果
     */
    Map<String, Object> createMenuFromTemplate(Long templateId, Map<String, Object> menuData);

    /**
     * 保存菜单为模板
     * @param menuId 菜单ID
     * @param templateData 模板数据
     * @return 保存结果
     */
    Map<String, Object> saveMenuAsTemplate(Long menuId, Map<String, Object> templateData);

    /**
     * 快速发布菜单
     * @param windowId 窗口ID
     * @return 发布结果
     */
    Map<String, Object> quickPublishMenu(Long windowId);

    /**
     * 批量更新菜单菜品属性
     * @param menuId 菜单ID
     * @param dishProperties 菜品属性
     * @return 更新结果
     */
    Map<String, Object> batchUpdateMenuDishProperties(Long menuId, Map<String, Object> dishProperties);
} 