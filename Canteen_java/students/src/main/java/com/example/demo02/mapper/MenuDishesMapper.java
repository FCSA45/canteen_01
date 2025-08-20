package com.example.demo02.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

/**
 * 学生端读取 admin 维护的 menu_dishes 关联，按活动菜单顺序返回菜品
 */
@Mapper
public interface MenuDishesMapper {

    /**
     * 读取指定窗口的当前激活且已发布菜单的菜品，返回已拼装字段（包含菜单价）
     */
        @Select("SELECT md.dish_id, d.category_id, d.name AS dish_name, d.description, d.image, d.original_price, " +
            "COALESCE(md.menu_price, d.price) AS effective_price, d.price AS base_price, d.rating, d.sales_count, d.stock, d.unit, " +
            "d.restaurant_id, d.main_window_id, m.window_id AS menu_window_id, d.spicy_level, md.sort_order " +
            "FROM menus m " +
            "JOIN menu_dishes md ON md.menu_id = m.id " +
            "JOIN dishes d ON d.id = md.dish_id " +
            "WHERE m.window_id = #{windowId} AND m.is_active = 1 " +
            "AND (m.status IS NULL OR m.status IN ('published','active','open')) " +
            "ORDER BY md.sort_order ASC, md.id ASC")
    List<Map<String, Object>> selectActiveMenuDishesByWindow(@Param("windowId") Long windowId);

    /**
     * 读取指定餐厅下所有窗口的当前激活且已发布菜单的菜品，聚合返回
     */
        @Select("SELECT md.dish_id, d.category_id, d.name AS dish_name, d.description, d.image, d.original_price, " +
            "COALESCE(md.menu_price, d.price) AS effective_price, d.price AS base_price, d.rating, d.sales_count, d.stock, d.unit, " +
            "d.restaurant_id, d.main_window_id, m.window_id AS menu_window_id, d.spicy_level, md.sort_order, md.id AS menu_dish_id, m.id AS menu_id " +
            "FROM menus m " +
            "JOIN windows w ON w.id = m.window_id " +
            "JOIN menu_dishes md ON md.menu_id = m.id " +
            "JOIN dishes d ON d.id = md.dish_id " +
            "WHERE w.restaurant_id = #{restaurantId} AND m.is_active = 1 " +
            "AND (m.status IS NULL OR m.status IN ('published','active','open')) " +
            "ORDER BY m.window_id ASC, md.sort_order ASC, md.id ASC")
    List<Map<String, Object>> selectActiveMenuDishesByRestaurant(@Param("restaurantId") Long restaurantId);
}
