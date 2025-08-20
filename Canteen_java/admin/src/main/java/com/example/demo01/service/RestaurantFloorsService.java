package com.example.demo01.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.entity.canteen.RestaurantFloors;

import java.util.List;
import java.util.Map;

/**
* @author 35112
* @description 针对表【restaurant_floors(楼层表)】的数据库操作Service
* @createDate 2025-05-30 00:26:51
*/
public interface RestaurantFloorsService extends IService<RestaurantFloors> {

    /**
     * 根据餐厅ID获取楼层列表
     * @param restaurantId 餐厅ID
     * @return 楼层列表
     */
    List<RestaurantFloors> getFloorsByRestaurantId(Long restaurantId);

    /**
     * 获取楼层状态统计
     * @param restaurantId 餐厅ID
     * @return 状态统计Map
     */
    Map<String, Long> getFloorStatusStatistics(Long restaurantId);

    /**
     * 获取楼层容量统计
     * @param restaurantId 餐厅ID
     * @return 容量统计信息
     */
    Map<String, Object> getCapacityStatistics(Long restaurantId);

    /**
     * 获取楼层下的窗口数量
     * @param floorId 楼层ID
     * @return 窗口数量
     */
    Long getWindowCountByFloor(Long floorId);

    /**
     * 批量更新楼层状态
     * @param floorIds 楼层ID列表
     * @param status 目标状态
     * @return 是否成功
     */
    boolean batchUpdateStatus(List<Long> floorIds, String status);

    /**
     * 获取活跃楼层列表（状态为open的楼层）
     * @param restaurantId 餐厅ID
     * @return 活跃楼层列表
     */
    List<RestaurantFloors> getActiveFloors(Long restaurantId);

    /**
     * 获取楼层详细信息（包含窗口统计）
     * @param floorId 楼层ID
     * @return 楼层详细信息
     */
    Map<String, Object> getFloorDetails(Long floorId);

    /**
     * 获取餐厅已使用的楼层级别列表
     * @param restaurantId 餐厅ID
     * @return 已使用的level列表
     */
    List<Integer> getUsedLevels(Long restaurantId);

    /**
     * 检查餐厅指定楼层级别是否已存在
     * @param restaurantId 餐厅ID
     * @param level 楼层级别
     * @return true-已存在，false-不存在
     */
    boolean isLevelExists(Long restaurantId, Integer level);

}
