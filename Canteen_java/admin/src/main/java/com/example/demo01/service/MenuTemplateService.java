package com.example.demo01.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.entity.menu.MenuTemplates;
import com.result.Result;

import java.util.Map;

/**
 * 菜单模板服务接口
 */
public interface MenuTemplateService extends IService<MenuTemplates> {

    /**
     * 获取所有菜单模板
     * @return 模板列表
     */
    Result<?> getMenuTemplates();

    /**
     * 根据ID获取菜单模板
     * @param id 模板ID
     * @return 模板详情
     */
    Result<?> getMenuTemplate(Long id);

    /**
     * 创建菜单模板
     * @param data 模板数据
     * @return 创建结果
     */
    Result<?> createMenuTemplate(Map<String, Object> data);

    /**
     * 更新菜单模板
     * @param id 模板ID
     * @param data 模板数据
     * @return 更新结果
     */
    Result<?> updateMenuTemplate(Long id, Map<String, Object> data);

    /**
     * 删除菜单模板
     * @param id 模板ID
     * @return 删除结果
     */
    Result<?> deleteMenuTemplate(Long id);

    /**
     * 根据餐次类型获取模板
     * @param mealType 餐次类型
     * @return 模板列表
     */
    Result<?> getTemplatesByMealType(String mealType);
} 