package com.example.demo03.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.entity.dish.Dishes;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author System
 * @description 针对表【dishes(菜品表)】的数据库操作Mapper
 * @createDate 2025-06-16
 * @Entity com.entity.dish.Dishes
 */
@Mapper
public interface DishesMapper extends BaseMapper<Dishes> {

    /**
     * 根据窗口ID查询可用的菜品列表
     * 
     * @param windowId 窗口ID
     * @return 菜品列表
     */
    List<Dishes> selectAvailableByWindowId(@Param("windowId") Long windowId);
    
    /**
     * 根据餐厅ID查询可用的菜品列表
     * 
     * @param restaurantId 餐厅ID
     * @return 菜品列表
     */
    List<Dishes> selectAvailableByRestaurantId(@Param("restaurantId") Long restaurantId);
    
    /**
     * 更新菜品库存
     * 
     * @param dishId 菜品ID
     * @param stock 库存
     * @return 影响行数
     */
    int updateStock(@Param("dishId") Long dishId, @Param("stock") Integer stock);
    
    /**
     * 获取热门菜品列表
     * 
     * @param limit 限制数量
     * @return 菜品列表
     */
    List<Dishes> selectHotDishes(@Param("limit") Integer limit);

    /**
     * 根据分类ID查询菜品列表
     * 
     * @param categoryId 分类ID
     * @return 菜品列表
     */
    List<Dishes> selectByCategoryId(@Param("categoryId") Long categoryId);

    /**
     * 批量更新菜品状态
     * 
     * @param dishIds 菜品ID列表
     * @param status 状态
     * @return 影响行数
     */
    int batchUpdateStatus(@Param("dishIds") List<Long> dishIds, @Param("status") String status);

    /**
     * 根据菜品名称模糊查询
     * 
     * @param name 菜品名称
     * @param windowId 窗口ID
     * @return 菜品列表
     */
    List<Dishes> selectByNameLike(@Param("name") String name, @Param("windowId") Long windowId);
} 