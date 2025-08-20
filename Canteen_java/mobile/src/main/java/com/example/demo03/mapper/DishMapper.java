package com.example.demo03.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.demo03.entity.Dish;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 菜品数据访问层接口
 */
@Mapper
public interface DishMapper extends BaseMapper<Dish> {
    
    /**
     * 根据窗口ID查询菜品列表
     * @param windowId 窗口ID
     * @return 菜品列表
     */
    @Select("SELECT * FROM dishes WHERE main_window_id = #{windowId} AND deleted_at IS NULL ORDER BY sort ASC, sales_count DESC")
    List<Dish> findByWindowId(@Param("windowId") Long windowId);
    
    /**
     * 根据餐厅ID查询菜品列表
     * @param restaurantId 餐厅ID
     * @return 菜品列表
     */
    @Select("SELECT * FROM dishes WHERE restaurant_id = #{restaurantId} AND deleted_at IS NULL ORDER BY sort ASC, sales_count DESC")
    List<Dish> findByRestaurantId(@Param("restaurantId") Long restaurantId);
    
    /**
     * 根据分类ID查询菜品列表
     * @param categoryId 分类ID
     * @return 菜品列表
     */
    @Select("SELECT * FROM dishes WHERE category_id = #{categoryId} AND deleted_at IS NULL ORDER BY sort ASC, sales_count DESC")
    List<Dish> findByCategoryId(@Param("categoryId") Long categoryId);
    
    /**
     * 更新菜品库存
     * @param dishId 菜品ID
     * @param stock 库存数量
     * @return 影响行数
     */
    @Update("UPDATE dishes SET stock = #{stock}, updated_at = NOW() WHERE id = #{dishId}")
    int updateStock(@Param("dishId") Long dishId, @Param("stock") Integer stock);
    
    /**
     * 更新菜品状态
     * @param dishId 菜品ID
     * @param status 状态
     * @return 影响行数
     */
    @Update("UPDATE dishes SET status = #{status}, updated_at = NOW() WHERE id = #{dishId}")
    int updateStatus(@Param("dishId") Long dishId, @Param("status") String status);
    
    /**
     * 更新菜品图片
     * @param dishId 菜品ID
     * @param imageUrl 图片URL
     * @return 影响行数
     */
    @Update("UPDATE dishes SET image = #{imageUrl}, updated_at = NOW() WHERE id = #{dishId}")
    int updateImage(@Param("dishId") Long dishId, @Param("imageUrl") String imageUrl);
    
    /**
     * 根据菜品名称和窗口ID检查重复
     * @param name 菜品名称
     * @param windowId 窗口ID
     * @param excludeId 排除的菜品ID
     * @return 数量
     */
    @Select("SELECT COUNT(*) FROM dishes WHERE name = #{name} AND main_window_id = #{windowId} AND deleted_at IS NULL" +
            " AND (#{excludeId} IS NULL OR id != #{excludeId})")
    int countByNameAndWindowId(@Param("name") String name, @Param("windowId") Long windowId, 
                              @Param("excludeId") Long excludeId);
    
    /**
     * 获取菜品统计数据
     * @param params 查询参数
     * @return 统计数据
     */
    List<Map<String, Object>> getStatistics(@Param("params") Map<String, Object> params);
    
    /**
     * 批量更新菜品状态
     * @param dishIds 菜品ID列表
     * @param status 状态
     * @return 影响行数
     */
    int batchUpdateStatus(@Param("dishIds") List<Long> dishIds, @Param("status") String status);
    
    // ============= XML文件中定义的方法 =============
    
    /**
     * 菜品详情查询（包含分类信息）
     * @param dishId 菜品ID
     * @return 菜品详情
     */
    Map<String, Object> selectDishDetail(@Param("dishId") Long dishId);
    
    /**
     * 根据分类查询菜品列表
     * @param categoryId 分类ID
     * @return 菜品列表
     */
    List<Map<String, Object>> selectDishesByCategory(@Param("categoryId") Long categoryId);
    
    /**
     * 查询热门菜品
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @param restaurantId 餐厅ID
     * @param limit 限制数量
     * @return 热门菜品列表
     */
    List<Map<String, Object>> selectHotDishes(@Param("startDate") String startDate,
                                               @Param("endDate") String endDate,
                                               @Param("restaurantId") Long restaurantId,
                                               @Param("limit") Integer limit);
    
    /**
     * 搜索菜品
     * @param keyword 关键词
     * @param categoryId 分类ID
     * @param minPrice 最小价格
     * @param maxPrice 最大价格
     * @return 菜品列表
     */
    List<Map<String, Object>> searchDishes(@Param("keyword") String keyword,
                                           @Param("categoryId") Long categoryId,
                                           @Param("minPrice") BigDecimal minPrice,
                                           @Param("maxPrice") BigDecimal maxPrice);
    
    /**
     * 查询窗口可售菜品
     * @param windowId 窗口ID
     * @return 菜品列表
     */
    List<Map<String, Object>> selectDishesByWindow(@Param("windowId") Long windowId);
    
    /**
     * 统计菜品销售数据
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @param windowId 窗口ID
     * @param restaurantId 餐厅ID
     * @param dishIds 菜品ID列表
     * @return 销售统计
     */
    List<Map<String, Object>> selectDishSalesStats(@Param("startDate") String startDate,
                                                   @Param("endDate") String endDate,
                                                   @Param("windowId") Long windowId,
                                                   @Param("restaurantId") Long restaurantId,
                                                   @Param("dishIds") List<Long> dishIds);
    
    /**
     * 批量更新菜品状态
     * @param dishIds 菜品ID列表
     * @param isAvailable 是否可用
     * @return 影响行数
     */
    int batchUpdateDishStatus(@Param("dishIds") List<Long> dishIds, @Param("isAvailable") Boolean isAvailable);
    
    /**
     * 更新菜品信息
     * @param id 菜品ID
     * @param name 名称
     * @param description 描述
     * @param price 价格
     * @param image 图片
     * @param categoryId 分类ID
     * @param isAvailable 是否可用
     * @param sort 排序
     * @return 影响行数
     */
    int updateDish(@Param("id") Long id,
                   @Param("name") String name,
                   @Param("description") String description,
                   @Param("price") BigDecimal price,
                   @Param("image") String image,
                   @Param("categoryId") Long categoryId,
                   @Param("isAvailable") Boolean isAvailable,
                   @Param("sort") Integer sort);
} 