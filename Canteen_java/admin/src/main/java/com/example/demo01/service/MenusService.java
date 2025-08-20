package com.example.demo01.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.entity.menu.Menus;
import com.example.demo01.dto.MenuDTO;
import com.result.Result;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 菜单服务接口
 */
public interface MenusService extends IService<Menus> {

    /**
     * 根据日期获取菜单
     * @param date 日期
     * @return 菜单数据
     */
    Result<List<MenuDTO>> getByDate(String date);
    
    /**
     * 获取可用于菜单的菜品列表
     * @return 菜品列表
     */
    Result<?> getDishes();
    
    /**
     * 获取所有窗口列表
     * @param params 查询参数
     * @return 窗口列表
     */
    Result<?> getWindows(Map<String, Object> params);

    /**
     * 获取指定窗口的菜品列表
     * @param windowId 窗口ID
     * @param params 查询参数
     * @return 窗口菜品列表
     */
    Result<?> getWindowDishes(Long windowId, Map<String, Object> params);
    
    /**
     * 获取所有餐厅列表
     * @return 餐厅列表
     */
    Result<?> getCanteens();

    /**
     * 获取餐厅详情
     * @param id 餐厅ID
     * @return 餐厅详情
     */
    Result<?> getCanteenDetail(Long id);

    /**
     * 获取窗口详情
     * @param id 窗口ID
     * @return 窗口详情
     */
    Result<?> getWindowDetail(Long id);
    
    /**
     * 更新窗口菜单
     * @param windowId 窗口ID
     * @param menuData 菜单数据
     * @return 更新结果
     */
    Result<?> updateWindowMenu(Long windowId, Map<String, Object> menuData);
    
    /**
     * 发布菜单
     * @param date 日期
     * @return 发布结果
     */
    Result<?> publishMenu(String date);
    
    /**
     * 取消发布菜单
     * @param date 日期
     * @return 取消发布结果
     */
    Result<?> unpublishMenu(String date);
    
    /**
     * 复制菜单
     * @param sourceDate 源日期
     * @param targetDate 目标日期
     * @return 复制结果
     */
    Result<?> copyMenu(String sourceDate, String targetDate);
    
    /**
     * 复制窗口菜单
     * @param sourceWindowId 源窗口ID
     * @param targetWindowIds 目标窗口ID列表
     * @param data 复制选项数据
     * @return 复制结果
     */
    Result<?> copyWindowMenu(Long sourceWindowId, List<Long> targetWindowIds, Map<String, Object> data);
    
    /**
     * 更新菜品库存
     * @param dishId 菜品ID
     * @param stock 库存
     * @return 更新结果
     */
    Result<?> updateStock(Long dishId, Integer stock);
    
    /**
     * 获取高峰时段数据
     * @return 高峰时段数据
     */
    Result<?> getPeakHours();

    /**
     * 更新高峰时段设置
     * @param data 高峰时段数据
     * @return 更新结果
     */
    Result<?> updatePeakHours(Map<String, Object> data);
    
    /**
     * 导出菜单
     * @param date 日期
     * @param params 查询参数
     * @return 菜单数据
     */
    Result<?> exportMenu(String date, Map<String, Object> params);

    /**
     * 获取菜单模板
     * @return 模板列表
     */
    Result<?> getTemplates();

    /**
     * 保存菜单模板
     * @param data 模板数据
     * @return 保存结果
     */
    Result<?> saveTemplate(Map<String, Object> data);

    /**
     * 批量发布菜单
     * @param data 批量发布数据
     * @return 发布结果
     */
    Result<?> batchPublish(Map<String, Object> data);

    /**
     * 批量取消发布菜单
     * @param data 批量取消发布数据
     * @return 取消发布结果
     */
    Result<?> batchUnpublish(Map<String, Object> data);

    /**
     * 添加菜品到窗口
     * @param data 菜品数据，包含windowId和dish信息
     * @return 添加结果
     */
    Result<?> addDishToWindow(Map<String, Object> data);

    /**
     * 更新菜品信息
     * @param dishId 菜品ID
     * @param data 菜品数据
     * @return 更新结果
     */
    Result<?> updateDish(Long dishId, Map<String, Object> data);

    /**
     * 更新菜品状态
     * @param dishId 菜品ID
     * @param data 状态数据
     * @return 更新结果
     */
    Result<?> updateDishStatus(Long dishId, Map<String, Object> data);

    /**
     * 从窗口移除菜品
     * @param dishId 菜品ID
     * @return 移除结果
     */
    Result<?> removeDishFromWindow(Long dishId);

    /**
     * 获取窗口的所有菜单版本
     * @param windowId 窗口ID
     * @param date 日期
     * @param mealType 餐时类型
     * @return 菜单版本列表
     */
    Result<?> getWindowMenus(Long windowId, String date, String mealType);

    /**
     * 更新菜单
     * @param menuId 菜单ID
     * @param data 菜单数据
     * @return 更新结果
     */
    Result<?> updateMenu(Long menuId, Map<String, Object> data);

    /**
     * 删除菜单
     * @param menuId 菜单ID
     * @return 删除结果
     */
    Result<?> deleteMenu(Long menuId);

    /**
     * 激活菜单（上架）
     * @param menuId 菜单ID
     * @return 激活结果
     */
    Result<?> activateMenu(Long menuId);

    /**
     * 停用菜单（下架）
     * @param menuId 菜单ID
     * @return 停用结果
     */
    Result<?> deactivateMenu(Long menuId);

    /**
     * 获取菜单历史记录
     * @param params 查询参数
     * @return 历史菜单列表
     */
    Result<?> getMenuHistory(Map<String, Object> params);

    /**
     * 简化的菜单创建功能 - 替换复杂的版本管理
     * 每个窗口每个餐次最多只能有2个菜单：一个活跃（上架），一个备用（准备上架）
     * @param data 菜单创建数据
     * @return 创建结果
     */
    Result<?> createMenu(Map<String, Object> data);

    /**
     * 简化的菜单切换功能 - 替换复杂的版本激活机制
     * 在当前菜单和备用菜单之间切换
     * @param menuId 要激活的菜单ID
     * @return 切换结果
     */
    Result<?> switchActiveMenu(Long menuId);

    /**
     * 添加菜品到指定菜单
     * @param menuId 菜单ID
     * @param data 菜品数据
     * @return 添加结果
     */
    Result<?> addDishToMenu(Long menuId, Map<String, Object> data);

    /**
     * 从菜单移除菜品
     * @param menuId 菜单ID
     * @param dishId 菜品ID
     * @return 移除结果
     */
    Result<?> removeDishFromMenu(Long menuId, Long dishId);

    /**
     * 更新菜单中的菜品信息
     * @param menuId 菜单ID
     * @param dishId 菜品ID
     * @param data 菜品数据
     * @return 更新结果
     */
    Result<?> updateMenuDish(Long menuId, Long dishId, Map<String, Object> data);

    /**
     * 批量添加菜品到菜单
     * @param menuId 菜单ID
     * @param data 包含菜品列表的数据
     * @return 添加结果
     */
    Result<?> batchAddDishesToMenu(Long menuId, Map<String, Object> data);

    /**
     * 获取菜单的菜品列表
     * @param menuId 菜单ID
     * @return 菜品列表
     */
    Result<?> getMenuDishes(Long menuId);

    /**
     * 清理数据库中的重复菜单数据
     * @return 清理结果
     */
    Result<?> cleanDuplicateData();

    /**
     * 清理特定窗口的重复菜单数据
     * @param windowId 窗口ID
     * @param date 日期
     * @param mealType 餐次类型
     * @return 清理结果
     */
    Result<?> cleanSpecificWindowMenu(Long windowId, String date, String mealType);
} 