package com.example.demo03.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import com.entity.canteen.Restaurants;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

/**
 * 餐厅数据访问层
 */
@Mapper
public interface RestaurantMapper extends BaseMapper<Restaurants> {
    
    /**
     * 查询所有餐厅列表（包含楼层信息）
     * @return 餐厅列表
     */
    List<Map<String, Object>> selectRestaurantList();
    
    /**
     * 根据餐厅ID查询餐厅详情（包含窗口信息）
     * @param restaurantId 餐厅ID
     * @return 餐厅详情
     */
    Map<String, Object> selectRestaurantDetail(@Param("restaurantId") Long restaurantId);
    
    /**
     * 查询餐厅的窗口列表
     * @param restaurantId 餐厅ID
     * @return 窗口列表
     */
    List<Map<String, Object>> selectRestaurantWindows(@Param("restaurantId") Long restaurantId);
    
    /**
     * 查询餐厅统计信息
     * @param restaurantId 餐厅ID
     * @return 统计信息
     */
    Map<String, Object> selectRestaurantStats(@Param("restaurantId") Long restaurantId);
    
    /**
     * 根据楼层查询餐厅列表
     * @param floor 楼层
     * @return 餐厅列表
     */
    List<Map<String, Object>> selectRestaurantsByFloor(@Param("floor") Integer floor);
    
    /**
     * 查询活跃餐厅列表（有营业窗口的餐厅）
     * @return 活跃餐厅列表
     */
    List<Map<String, Object>> selectActiveRestaurants();
    
    /**
     * 查询餐厅营业时间
     * @param restaurantId 餐厅ID
     * @return 营业时间信息
     */
    @Select("SELECT operating_hours, break_time FROM restaurants WHERE id = #{restaurantId}")
    Map<String, Object> selectRestaurantHours(@Param("restaurantId") Long restaurantId);
    
    /**
     * 更新餐厅信息
     * @param restaurant 餐厅信息
     * @return 影响行数
     */
    int updateRestaurant(Restaurants restaurant);
    
    /**
     * 批量查询餐厅基本信息
     * @param restaurantIds 餐厅ID列表
     * @return 餐厅信息列表
     */
    List<Map<String, Object>> selectRestaurantsByIds(@Param("restaurantIds") List<Long> restaurantIds);
} 