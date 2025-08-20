package com.example.demo02.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.entity.dish.DishCategories;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 菜品分类Mapper接口
 */
@Mapper
public interface DishCategoryMapper extends BaseMapper<DishCategories> {

    /**
     * 查询所有可用的分类（排除已删除的）
     * @return 分类列表
     */
    @Select("SELECT * FROM dish_categories WHERE deleted_at IS NULL AND status = 'active' ORDER BY sort ASC, created_at DESC")
    List<DishCategories> selectAvailableCategories();

    /**
     * 根据父分类ID查询子分类
     * @param parentId 父分类ID
     * @return 子分类列表
     */
    @Select("SELECT * FROM dish_categories WHERE parent_id = #{parentId} AND deleted_at IS NULL AND status = 'active' ORDER BY sort ASC")
    List<DishCategories> selectCategoriesByParentId(@Param("parentId") Long parentId);

    /**
     * 查询顶级分类（父分类ID为NULL或0）
     * @return 顶级分类列表
     */
    @Select("SELECT * FROM dish_categories WHERE (parent_id IS NULL OR parent_id = 0) AND deleted_at IS NULL AND status = 'active' ORDER BY sort ASC")
    List<DishCategories> selectTopLevelCategories();

    /**
     * 根据分类名称模糊查询
     * @param name 分类名称关键字
     * @return 分类列表
     */
    @Select("SELECT * FROM dish_categories WHERE name LIKE CONCAT('%', #{name}, '%') AND deleted_at IS NULL AND status = 'active' ORDER BY sort ASC")
    List<DishCategories> selectCategoriesByNameLike(@Param("name") String name);

    /**
     * 根据分类层级查询
     * @param level 分类层级
     * @return 分类列表
     */
    @Select("SELECT * FROM dish_categories WHERE level = #{level} AND deleted_at IS NULL AND status = 'active' ORDER BY sort ASC")
    List<DishCategories> selectCategoriesByLevel(@Param("level") Integer level);

    /**
     * 查询有菜品的分类（包含菜品数量统计）
     * 此方法将在XML中实现复杂的联表查询
     * @return 分类列表及菜品数量
     */
    List<DishCategories> selectCategoriesWithDishCount();

    /**
     * 查询指定分类的所有子分类（递归查询）
     * 此方法将在XML中实现递归查询
     * @param parentId 父分类ID
     * @return 子分类列表
     */
    List<DishCategories> selectAllSubCategories(@Param("parentId") Long parentId);

    /**
     * 查询分类树结构
     * 此方法将在XML中实现，返回完整的分类树
     * @return 分类树
     */
    List<DishCategories> selectCategoryTree();

    /**
     * 查询分类详细信息（包含菜品数量等统计信息）
     * @param categoryId 分类ID
     * @return 分类详细信息
     */
    DishCategories selectCategoryDetailById(@Param("categoryId") Long categoryId);

    /**
     * 统计指定分类下的菜品数量
     * @param categoryId 分类ID
     * @return 菜品数量
     */
    @Select("SELECT COUNT(*) FROM dishes WHERE category_id = #{categoryId} AND deleted_at IS NULL AND status = 'available'")
    Long countDishesByCategoryId(@Param("categoryId") Long categoryId);

    /**
     * 统计指定分类及其所有子分类下的菜品数量
     * 此方法将在XML中实现递归统计
     * @param categoryId 分类ID
     * @return 菜品总数量
     */
    Long countDishesInCategoryTree(@Param("categoryId") Long categoryId);

    /**
     * 查询热门分类（根据分类下菜品销量排序）
     * 此方法将在XML中实现
     * @param limit 限制数量
     * @return 热门分类列表
     */
    List<DishCategories> selectPopularCategories(@Param("limit") Integer limit);

    /**
     * 根据分类编码查询分类
     * @param code 分类编码
     * @return 分类信息
     */
    @Select("SELECT * FROM dish_categories WHERE code = #{code} AND deleted_at IS NULL")
    DishCategories selectCategoryByCode(@Param("code") String code);

    /**
     * 查询分类及其父分类链
     * 此方法将在XML中实现，返回从指定分类到根分类的完整路径
     * @param categoryId 分类ID
     * @return 分类路径
     */
    List<DishCategories> selectCategoryPath(@Param("categoryId") Long categoryId);
} 