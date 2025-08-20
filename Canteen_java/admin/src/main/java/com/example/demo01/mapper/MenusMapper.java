package com.example.demo01.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.entity.menu.Menus;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
* @description 针对表【menus(菜单管理表)】的数据库操作Mapper
*/
@Mapper
public interface MenusMapper extends BaseMapper<Menus> {

    /**
     * 根据日期查询菜单
     * @param date 日期
     * @return 菜单列表
     */
    List<Menus> selectByDate(@Param("date") Date date);
    
    /**
     * 根据窗口ID查询菜单
     * @param windowId 窗口ID
     * @return 菜单列表
     */
    List<Menus> selectByWindow(@Param("windowId") Long windowId);
    
    /**
     * 根据食堂ID查询菜单
     * @param canteenId 食堂ID
     * @return 菜单列表
     */
    List<Menus> selectByCanteen(@Param("canteenId") Long canteenId);
    
    /**
     * 根据日期和餐次查询菜单
     * @param date 日期
     * @param mealType 餐次
     * @return 菜单列表
     */
    List<Menus> selectByDateAndMealType(@Param("date") Date date, @Param("mealType") String mealType);
    
    /**
     * 更新菜单状态
     * @param id 菜单ID
     * @param status 状态
     * @return 影响行数
     */
    int updateStatus(@Param("id") Long id, @Param("status") String status);
    
    /**
     * 根据窗口ID和日期查询菜单
     * @param windowId 窗口ID
     * @param date 日期
     * @return 菜单列表
     */
    List<Menus> selectByWindowAndDate(@Param("windowId") Long windowId, @Param("date") Date date);
    
    /**
     * 批量插入菜单
     * @param menusList 菜单列表
     * @return 影响行数
     */
    int batchInsert(@Param("list") List<Menus> menusList);
    
    /**
     * 复制窗口菜单
     * @param sourceWindowId 源窗口ID
     * @param targetWindowId 目标窗口ID
     * @param date 日期
     * @param mealType 餐次
     * @return 影响行数
     */
    int copyWindowMenu(@Param("sourceWindowId") Long sourceWindowId, 
                      @Param("targetWindowId") Long targetWindowId,
                      @Param("date") Date date,
                      @Param("mealType") String mealType);
    
    /**
     * 删除窗口菜单
     * @param windowId 窗口ID
     * @param date 日期
     * @return 影响行数
     */
    int deleteByWindowAndDate(@Param("windowId") Long windowId, @Param("date") Date date);
    
    /**
     * 获取所有窗口列表
     * @param params 查询参数
     * @return 窗口列表
     */
    List<Map<String, Object>> selectAllWindows(@Param("params") Map<String, Object> params);
    
    /**
     * 获取所有餐厅列表
     * @return 餐厅列表
     */
    List<Map<String, Object>> selectAllRestaurants();
    
    /**
     * 根据ID获取餐厅详情
     * @param id 餐厅ID
     * @return 餐厅详情
     */
    Map<String, Object> selectRestaurantById(@Param("id") Long id);
    
    /**
     * 根据ID获取窗口详情
     * @param id 窗口ID
     * @return 窗口详情
     */
    Map<String, Object> selectWindowById(@Param("id") Long id);
    
    /**
     * 获取所有菜品列表
     * @return 菜品列表
     */
    List<Map<String, Object>> selectAllDishes();
    
    /**
     * 获取窗口菜品列表
     * @param windowId 窗口ID
     * @param params 查询参数
     * @return 菜品列表
     */
    List<Map<String, Object>> selectWindowDishes(@Param("windowId") Long windowId, @Param("params") Map<String, Object> params);
    
    /**
     * 查询系统配置
     * @param category 配置分类
     * @return 配置列表
     */
    List<Map<String, Object>> selectSystemConfigs(@Param("category") String category);
    
    /**
     * 查询订单高峰时段统计
     * @return 高峰时段统计数据
     */
    List<Map<String, Object>> selectOrderPeakHours();

    /**
     * 查询窗口的双模板菜单（最多2个菜单）
     * 按照is_active DESC, display_order ASC, created_at DESC排序
     * @param windowId 窗口ID
     * @param date 日期
     * @param mealType 餐次类型
     * @return 菜单列表，最多2个
     */
    List<Menus> selectDualTemplateMenus(@Param("windowId") Long windowId, 
                                       @Param("date") Date date, 
                                       @Param("mealType") String mealType);

    /**
     * 清理超过2个菜单的窗口，保留最新的2个
     * @param windowId 窗口ID
     * @param date 日期
     * @param mealType 餐次类型
     * @return 影响行数
     */
    int cleanupExcessMenus(@Param("windowId") Long windowId, 
                          @Param("date") Date date, 
                          @Param("mealType") String mealType);
} 