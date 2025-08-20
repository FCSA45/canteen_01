package com.example.demo01.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.entity.dish.Dishes;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
* @author 35112
* @description 针对表【dishes(菜品表)】的数据库操作Mapper
* @createDate 2025-05-30 00:26:51
* @Entity mybatis.pojo.Dishes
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
}




