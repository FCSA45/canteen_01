package com.example.demo02.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.entity.dish.Dishes;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.math.BigDecimal;
import java.util.List;

/**
 * 菜品Mapper接口
 */
@Mapper
public interface DishMapper extends BaseMapper<Dishes> {

    /**
     * 查询所有可用的菜品（排除已删除的）
     * @return 菜品列表
     */
    @Select("SELECT * FROM dishes WHERE deleted_at IS NULL AND status = 'available' ORDER BY sort ASC, created_at DESC")
    List<Dishes> selectAvailableDishes();

    /**
     * 根据窗口ID查询菜品
     * @param windowId 窗口ID
     * @return 菜品列表
     */
    @Select("SELECT * FROM dishes WHERE main_window_id = #{windowId} AND deleted_at IS NULL AND status = 'available' ORDER BY sort ASC")
    List<Dishes> selectDishesByWindowId(@Param("windowId") Long windowId);

    /**
     * 根据分类ID查询菜品
     * @param categoryId 分类ID
     * @return 菜品列表
     */
    @Select("SELECT * FROM dishes WHERE category_id = #{categoryId} AND deleted_at IS NULL AND status = 'available' ORDER BY sort ASC")
    List<Dishes> selectDishesByCategoryId(@Param("categoryId") Long categoryId);

    /**
     * 根据餐厅ID查询菜品
     * @param restaurantId 餐厅ID
     * @return 菜品列表
     */
    @Select("SELECT * FROM dishes WHERE restaurant_id = #{restaurantId} AND deleted_at IS NULL AND status = 'available' ORDER BY sort ASC")
    List<Dishes> selectDishesByRestaurantId(@Param("restaurantId") Long restaurantId);

    /**
     * 根据菜品名称模糊查询
     * @param name 菜品名称关键字
     * @return 菜品列表
     */
    @Select("SELECT * FROM dishes WHERE name LIKE CONCAT('%', #{name}, '%') AND deleted_at IS NULL AND status = 'available' ORDER BY sort ASC")
    List<Dishes> selectDishesByNameLike(@Param("name") String name);

    /**
     * 查询推荐菜品
     * @param limit 限制数量
     * @return 推荐菜品列表
     */
    @Select("SELECT * FROM dishes WHERE is_recommended = 1 AND deleted_at IS NULL AND status = 'available' ORDER BY sales_count DESC LIMIT #{limit}")
    List<Dishes> selectRecommendedDishes(@Param("limit") Integer limit);

    /**
     * 查询热销菜品
     * @param limit 限制数量
     * @return 热销菜品列表
     */
    @Select("SELECT * FROM dishes WHERE is_hot = 1 AND deleted_at IS NULL AND status = 'available' ORDER BY sales_count DESC LIMIT #{limit}")
    List<Dishes> selectHotDishes(@Param("limit") Integer limit);

    /**
     * 查询新品菜品
     * @param limit 限制数量
     * @return 新品菜品列表
     */
    @Select("SELECT * FROM dishes WHERE is_new = 1 AND deleted_at IS NULL AND status = 'available' ORDER BY created_at DESC LIMIT #{limit}")
    List<Dishes> selectNewDishes(@Param("limit") Integer limit);

    /**
     * 根据价格范围查询菜品
     * @param minPrice 最低价格
     * @param maxPrice 最高价格
     * @return 菜品列表
     */
    @Select("SELECT * FROM dishes WHERE price >= #{minPrice} AND price <= #{maxPrice} AND deleted_at IS NULL AND status = 'available' ORDER BY price ASC")
    List<Dishes> selectDishesByPriceRange(@Param("minPrice") BigDecimal minPrice, @Param("maxPrice") BigDecimal maxPrice);

    /**
     * 根据评分范围查询菜品
     * @param minRating 最低评分
     * @param maxRating 最高评分
     * @return 菜品列表
     */
    @Select("SELECT * FROM dishes WHERE rating >= #{minRating} AND rating <= #{maxRating} AND deleted_at IS NULL AND status = 'available' ORDER BY rating DESC")
    List<Dishes> selectDishesByRatingRange(@Param("minRating") Double minRating, @Param("maxRating") Double maxRating);

    /**
     * 查询有库存的菜品
     * @return 菜品列表
     */
    @Select("SELECT * FROM dishes WHERE stock > 0 AND deleted_at IS NULL AND status = 'available' ORDER BY sort ASC")
    List<Dishes> selectDishesInStock();

    /**
     * 查询库存不足的菜品（库存小于等于预警值）
     * @return 菜品列表
     */
    @Select("SELECT * FROM dishes WHERE stock <= warning_stock AND deleted_at IS NULL ORDER BY stock ASC")
    List<Dishes> selectLowStockDishes();

    /**
     * 根据辣度查询菜品
     * @param spicyLevel 辣度等级
     * @return 菜品列表
     */
    @Select("SELECT * FROM dishes WHERE spicy_level = #{spicyLevel} AND deleted_at IS NULL AND status = 'available' ORDER BY sort ASC")
    List<Dishes> selectDishesBySpicyLevel(@Param("spicyLevel") Integer spicyLevel);

    /**
     * 查询指定窗口的菜品数量
     * @param windowId 窗口ID
     * @return 菜品数量
     */
    @Select("SELECT COUNT(*) FROM dishes WHERE main_window_id = #{windowId} AND deleted_at IS NULL AND status = 'available'")
    Long countDishesByWindowId(@Param("windowId") Long windowId);

    /**
     * 查询指定分类的菜品数量
     * @param categoryId 分类ID
     * @return 菜品数量
     */
    @Select("SELECT COUNT(*) FROM dishes WHERE category_id = #{categoryId} AND deleted_at IS NULL AND status = 'available'")
    Long countDishesByCategoryId(@Param("categoryId") Long categoryId);

    /**
     * 查询菜品详细信息（包含分类、窗口、餐厅信息）
     * 此方法将在XML中实现复杂的联表查询
     * @param dishId 菜品ID
     * @return 菜品详细信息
     */
    Dishes selectDishDetailById(@Param("dishId") Long dishId);

    /**
     * 搜索菜品（多字段模糊查询）
     * 此方法将在XML中实现，支持名称、描述、标签等多字段搜索
     * @param keyword 搜索关键字
     * @param categoryId 分类ID（可选）
     * @param windowId 窗口ID（可选）
     * @return 菜品列表
     */
    List<Dishes> searchDishes(@Param("keyword") String keyword, 
                             @Param("categoryId") Long categoryId,
                             @Param("windowId") Long windowId);

    /**
     * 获取个性化推荐菜品
     * 此方法将在XML中实现，基于用户偏好和历史数据推荐
     * @param userId 用户ID
     * @param limit 限制数量
     * @return 推荐菜品列表
     */
    List<Dishes> selectPersonalizedDishes(@Param("userId") Long userId, @Param("limit") Integer limit);

    /**
     * 根据食堂ID查询菜品
     * 通过餐厅关联查询指定食堂的所有菜品
     * @param canteenId 食堂ID
     * @return 菜品列表
     */
    List<Dishes> selectDishesByCanteenId(@Param("canteenId") Long canteenId);

    /**
     * 查询相似菜品
     * 基于分类、价格、标签等因素查询相似菜品
     * @param dishId 菜品ID
     * @param limit 限制数量
     * @return 相似菜品列表
     */
    List<Dishes> selectSimilarDishes(@Param("dishId") Long dishId, @Param("limit") Integer limit);
    
    /**
     * 添加菜品到收藏
     * @param userId 用户ID
     * @param dishId 菜品ID
     */
    void addDishToFavorites(@Param("userId") Long userId, @Param("dishId") Long dishId);
    
    /**
     * 从收藏中移除菜品
     * @param userId 用户ID
     * @param dishId 菜品ID
     */
    void removeDishFromFavorites(@Param("userId") Long userId, @Param("dishId") Long dishId);
} 