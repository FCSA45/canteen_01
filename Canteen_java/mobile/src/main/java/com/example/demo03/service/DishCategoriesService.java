package com.example.demo03.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.entity.dish.DishCategories;

import java.util.List;
import java.util.Map;

/**
 * 菜品分类服务接口
 * 
 * @author AI Assistant
 * @since 2024-12-20
 */
public interface DishCategoriesService extends IService<DishCategories> {

    /**
     * 获取指定窗口的分类列表
     * @param windowId 窗口ID（可为空，为空时返回所有分类）
     * @return 分类列表
     */
    List<Map<String, Object>> getCategoriesByWindow(Long windowId);

    /**
     * 创建新分类
     * @param categoryData 分类数据
     * @return 创建结果
     */
    Map<String, Object> createCategory(Map<String, Object> categoryData);

    /**
     * 更新分类信息
     * @param categoryData 分类数据（包含ID）
     * @return 更新结果
     */
    Map<String, Object> updateCategory(Map<String, Object> categoryData);

    /**
     * 删除分类（逻辑删除）
     * @param categoryId 分类ID
     * @return 删除结果
     */
    Map<String, Object> deleteCategory(Long categoryId);
} 