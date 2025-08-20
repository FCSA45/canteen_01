package com.example.demo03.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.demo03.entity.DishCategory;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;
import java.util.Map;

/**
 * 菜品分类数据访问层接口
 */
@Mapper
public interface DishCategoryMapper extends BaseMapper<DishCategory> {
    
    /**
     * 根据状态查询分类列表
     * @param status 状态
     * @return 分类列表
     */
    @Select("SELECT * FROM dish_categories WHERE status = #{status} AND deleted_at IS NULL ORDER BY sort ASC, id ASC")
    List<DishCategory> findByStatus(@Param("status") String status);
    
    /**
     * 更新分类状态
     * @param categoryId 分类ID
     * @param status 状态
     * @return 影响行数
     */
    @Update("UPDATE dish_categories SET status = #{status}, updated_at = NOW() WHERE id = #{categoryId}")
    int updateStatus(@Param("categoryId") Long categoryId, @Param("status") String status);
    
    /**
     * 更新分类图片
     * @param categoryId 分类ID
     * @param imageUrl 图片URL
     * @return 影响行数
     */
    @Update("UPDATE dish_categories SET image = #{imageUrl}, updated_at = NOW() WHERE id = #{categoryId}")
    int updateImage(@Param("categoryId") Long categoryId, @Param("imageUrl") String imageUrl);
    
    /**
     * 检查分类名称是否重复
     * @param name 分类名称
     * @param excludeId 排除的分类ID
     * @return 数量
     */
    @Select("SELECT COUNT(*) FROM dish_categories WHERE name = #{name} AND deleted_at IS NULL" +
            " AND (#{excludeId} IS NULL OR id != #{excludeId})")
    int countByName(@Param("name") String name, @Param("excludeId") Long excludeId);
    
    /**
     * 根据餐厅ID查询分类列表
     * @param restaurantId 餐厅ID
     * @return 分类列表
     */
    @Select("SELECT * FROM dish_categories WHERE restaurant_id = #{restaurantId} AND deleted_at IS NULL ORDER BY sort ASC")
    List<DishCategory> findByRestaurantId(@Param("restaurantId") Long restaurantId);
    
    /**
     * 根据父级ID查询子分类列表
     * @param parentId 父级ID
     * @return 子分类列表
     */
    @Select("SELECT * FROM dish_categories WHERE parent_id = #{parentId} AND deleted_at IS NULL ORDER BY sort ASC")
    List<DishCategory> findByParentId(@Param("parentId") Long parentId);
    
    /**
     * 查询顶级分类列表
     * @param restaurantId 餐厅ID
     * @return 顶级分类列表
     */
    @Select("SELECT * FROM dish_categories WHERE restaurant_id = #{restaurantId} AND parent_id IS NULL AND deleted_at IS NULL ORDER BY sort ASC")
    List<DishCategory> findTopLevel(@Param("restaurantId") Long restaurantId);
    
    // ============= XML文件中定义的方法 =============
    
    /**
     * 查询所有分类（包含菜品数量）
     * @return 分类列表
     */
    List<Map<String, Object>> selectCategoryList();
    
    /**
     * 查询分类详情（包含菜品信息）
     * @param categoryId 分类ID
     * @return 分类详情
     */
    Map<String, Object> selectCategoryDetail(@Param("categoryId") Long categoryId);
    
    /**
     * 查询活跃分类（有可售菜品的分类）
     * @return 活跃分类列表
     */
    List<Map<String, Object>> selectActiveCategories();
    
    /**
     * 查询分类销售统计
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @param restaurantId 餐厅ID
     * @return 销售统计
     */
    List<Map<String, Object>> selectCategorySalesStats(@Param("startDate") String startDate,
                                                       @Param("endDate") String endDate,
                                                       @Param("restaurantId") Long restaurantId);
    
    /**
     * 更新分类信息
     * @param id 分类ID
     * @param name 名称
     * @param description 描述
     * @param image 图片
     * @param sort 排序
     * @param isAvailable 是否可用
     * @return 影响行数
     */
    int updateCategory(@Param("id") Long id,
                       @Param("name") String name,
                       @Param("description") String description,
                       @Param("image") String image,
                       @Param("sort") Integer sort,
                       @Param("isAvailable") Boolean isAvailable);
    
    /**
     * 批量更新分类状态
     * @param categoryIds 分类ID列表
     * @param isAvailable 是否可用
     * @return 影响行数
     */
    int batchUpdateCategoryStatus(@Param("categoryIds") List<Long> categoryIds, 
                                  @Param("isAvailable") Boolean isAvailable);
    
    /**
     * 查询窗口分类（有可售菜品的分类）
     * @param windowId 窗口ID
     * @return 分类列表
     */
    List<Map<String, Object>> selectCategoriesByWindow(@Param("windowId") Long windowId);
} 