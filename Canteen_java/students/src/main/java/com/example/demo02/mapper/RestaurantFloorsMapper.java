package com.example.demo02.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.entity.canteen.RestaurantFloors;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 学生端楼层Mapper接口
 */
@Mapper
public interface RestaurantFloorsMapper extends BaseMapper<RestaurantFloors> {

    /**
     * 根据餐厅ID获取楼层列表
     * @param restaurantId 餐厅ID
     * @return 楼层列表
     */
    @Select("SELECT * FROM restaurant_floors WHERE restaurant_id = #{restaurantId} AND deleted_at IS NULL ORDER BY level ASC, sort ASC")
    List<RestaurantFloors> selectByRestaurantId(@Param("restaurantId") Long restaurantId);

    /**
     * 获取活跃楼层列表
     * @param restaurantId 餐厅ID
     * @return 活跃楼层列表
     */
    @Select("SELECT * FROM restaurant_floors WHERE restaurant_id = #{restaurantId} AND status = 'open' AND deleted_at IS NULL ORDER BY level ASC, sort ASC")
    List<RestaurantFloors> selectActiveByRestaurantId(@Param("restaurantId") Long restaurantId);

    /**
     * 统计楼层的窗口数量
     * @param floorId 楼层ID
     * @return 窗口数量
     */
    @Select("SELECT COUNT(*) FROM windows WHERE floor_id = #{floorId} AND deleted_at IS NULL")
    Long countWindowsByFloorId(@Param("floorId") Long floorId);
} 