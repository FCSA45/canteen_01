package com.example.demo02.service;

import com.example.demo02.dto.DishCategoryDTO;

import java.util.List;

/**
 * 菜品分类业务服务接口
 */
public interface DishCategoryService {

    /**
     * 获取所有可用的分类列表
     * @return 分类列表
     */
    List<DishCategoryDTO> getAllCategories();

    /**
     * 获取顶级分类列表
     * @return 顶级分类列表
     */
    List<DishCategoryDTO> getTopLevelCategories();

    /**
     * 根据父分类ID获取子分类列表
     * @param parentId 父分类ID
     * @return 子分类列表
     */
    List<DishCategoryDTO> getCategoriesByParent(Long parentId);

    /**
     * 根据分类ID获取分类详情
     * @param categoryId 分类ID
     * @return 分类详情
     */
    DishCategoryDTO getCategoryDetail(Long categoryId);

    /**
     * 根据分类层级获取分类列表
     * @param level 分类层级
     * @return 分类列表
     */
    List<DishCategoryDTO> getCategoriesByLevel(Integer level);

    /**
     * 搜索分类
     * @param keyword 搜索关键字
     * @return 搜索结果
     */
    List<DishCategoryDTO> searchCategories(String keyword);

    /**
     * 获取有菜品的分类列表（包含菜品数量统计）
     * @return 分类列表及菜品数量
     */
    List<DishCategoryDTO> getCategoriesWithDishCount();

    /**
     * 获取分类树结构
     * @return 完整的分类树
     */
    List<DishCategoryDTO> getCategoryTree();

    /**
     * 获取指定分类的所有子分类（递归）
     * @param parentId 父分类ID
     * @return 所有子分类
     */
    List<DishCategoryDTO> getAllSubCategories(Long parentId);

    /**
     * 根据分类编码获取分类
     * @param code 分类编码
     * @return 分类信息
     */
    DishCategoryDTO getCategoryByCode(String code);

    /**
     * 获取分类及其父分类链路径
     * @param categoryId 分类ID
     * @return 分类路径
     */
    List<DishCategoryDTO> getCategoryPath(Long categoryId);

    /**
     * 获取热门分类
     * @param limit 限制数量
     * @return 热门分类列表
     */
    List<DishCategoryDTO> getPopularCategories(Integer limit);

    /**
     * 统计指定分类下的菜品数量
     * @param categoryId 分类ID
     * @return 菜品数量
     */
    Long countDishesByCategory(Long categoryId);

    /**
     * 统计指定分类及其所有子分类下的菜品数量
     * @param categoryId 分类ID
     * @return 菜品总数量
     */
    Long countDishesInCategoryTree(Long categoryId);

    /**
     * 检查分类是否有子分类
     * @param categoryId 分类ID
     * @return 是否有子分类
     */
    Boolean hasSubCategories(Long categoryId);

    /**
     * 检查分类是否有菜品
     * @param categoryId 分类ID
     * @return 是否有菜品
     */
    Boolean hasDishes(Long categoryId);

    /**
     * 获取分类的层级深度
     * @param categoryId 分类ID
     * @return 层级深度
     */
    Integer getCategoryDepth(Long categoryId);

    /**
     * 根据分类获取其所属的顶级分类
     * @param categoryId 分类ID
     * @return 顶级分类
     */
    DishCategoryDTO getTopLevelCategory(Long categoryId);

    /**
     * 检查分类是否为顶级分类
     * @param categoryId 分类ID
     * @return 是否为顶级分类
     */
    Boolean isTopLevelCategory(Long categoryId);

    /**
     * 获取分类的直接子分类数量
     * @param categoryId 分类ID
     * @return 子分类数量
     */
    Integer getSubCategoryCount(Long categoryId);
} 