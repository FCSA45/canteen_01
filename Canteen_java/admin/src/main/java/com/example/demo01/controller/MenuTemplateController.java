package com.example.demo01.controller;

import com.example.demo01.service.MenuTemplateService;
import com.result.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 菜单模板管理控制器
 */
@RestController
@RequestMapping("/admin/menu-templates")
public class MenuTemplateController {

    @Autowired
    private MenuTemplateService menuTemplateService;

    /**
     * 获取菜单模板列表
     * @return 模板列表
     */
    @GetMapping
    public Result<?> getMenuTemplates() {
        return menuTemplateService.getMenuTemplates();
    }

    /**
     * 根据ID获取菜单模板
     * @param id 模板ID
     * @return 模板详情
     */
    @GetMapping("/{id}")
    public Result<?> getMenuTemplate(@PathVariable Long id) {
        return menuTemplateService.getMenuTemplate(id);
    }

    /**
     * 创建菜单模板
     * @param data 模板数据
     * @return 创建结果
     */
    @PostMapping
    public Result<?> createMenuTemplate(@RequestBody Map<String, Object> data) {
        return menuTemplateService.createMenuTemplate(data);
    }

    /**
     * 更新菜单模板
     * @param id 模板ID
     * @param data 模板数据
     * @return 更新结果
     */
    @PutMapping("/{id}")
    public Result<?> updateMenuTemplate(@PathVariable Long id, @RequestBody Map<String, Object> data) {
        return menuTemplateService.updateMenuTemplate(id, data);
    }

    /**
     * 删除菜单模板
     * @param id 模板ID
     * @return 删除结果
     */
    @DeleteMapping("/{id}")
    public Result<?> deleteMenuTemplate(@PathVariable Long id) {
        return menuTemplateService.deleteMenuTemplate(id);
    }

    /**
     * 根据餐次类型获取模板
     * @param mealType 餐次类型
     * @return 模板列表
     */
    @GetMapping("/by-meal-type/{mealType}")
    public Result<?> getTemplatesByMealType(@PathVariable String mealType) {
        return menuTemplateService.getTemplatesByMealType(mealType);
    }
} 