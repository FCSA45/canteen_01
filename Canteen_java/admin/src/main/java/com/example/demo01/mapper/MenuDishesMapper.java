package com.example.demo01.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.demo01.entity.MenuDishes;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

/**
 * 菜单菜品关联表 Mapper接口
 */
@Mapper
public interface MenuDishesMapper extends BaseMapper<MenuDishes> {

    /**
     * 获取菜单的完整菜品信息
     * @param menuId 菜单ID
     * @return 菜品信息列表
     */
    @Select("SELECT " +
            "md.id as menu_dish_id, " +
            "md.dish_id, " +
            "md.menu_price, " +
            "md.sort_order, " +
            "md.dish_status, " +
            "md.notes, " +
            "d.name as dish_name, " +
            "d.price as original_price, " +
            "COALESCE(md.menu_price, d.price) as effective_price, " +
            "d.image as dish_image, " +
            "d.description as dish_description, " +
            "d.category_id, " +
            "dc.name as category_name " +
            "FROM menu_dishes md " +
            "LEFT JOIN dishes d ON md.dish_id = d.id " +
            "LEFT JOIN dish_categories dc ON d.category_id = dc.id " +
            "WHERE md.menu_id = #{menuId} " +
            "ORDER BY md.sort_order, md.id")
    List<Map<String, Object>> getMenuDishesWithDetails(@Param("menuId") Long menuId);

    /**
     * 批量插入菜单菜品关联
     * @param menuDishes 菜单菜品列表
     * @return 插入条数
     */
    int batchInsert(@Param("list") List<MenuDishes> menuDishes);

    /**
     * 删除菜单的所有菜品
     * @param menuId 菜单ID
     * @return 删除条数
     */
    int deleteByMenuId(@Param("menuId") Long menuId);

    /**
     * 获取窗口在指定日期的所有菜单菜品
     * @param windowId 窗口ID
     * @param date 日期
     * @param mealType 餐次类型
     * @return 菜单菜品信息
     */
    @Select("SELECT " +
            "m.id as menu_id, " +
            "m.name as menu_name, " +
            "m.is_active, " +
            "m.status as menu_status, " +
            "md.dish_id, " +
            "d.name as dish_name, " +
            "COALESCE(md.menu_price, d.price) as effective_price, " +
            "d.image as dish_image, " +
            "d.description as dish_description, " +
            "dc.name as category_name " +
            "FROM menus m " +
            "LEFT JOIN menu_dishes md ON m.id = md.menu_id " +
            "LEFT JOIN dishes d ON md.dish_id = d.id " +
            "LEFT JOIN dish_categories dc ON d.category_id = dc.id " +
            "WHERE m.window_id = #{windowId} " +
            "AND m.date = #{date} " +
            "AND m.meal_type = #{mealType} " +
            "ORDER BY m.is_active DESC, md.sort_order")
    List<Map<String, Object>> getWindowMenuDishes(@Param("windowId") Long windowId, 
                                                  @Param("date") String date, 
                                                  @Param("mealType") String mealType);
}
