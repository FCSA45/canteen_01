package com.example.demo01.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.entity.canteen.Windows;

import java.util.List;
import java.util.Map;

/**
* @author 35112
* @description 针对表【windows(窗口表)】的数据库操作Service
* @createDate 2025-05-30 00:26:52
*/
public interface WindowsService extends IService<Windows> {

    /**
     * 根据餐厅ID获取窗口列表
     * @param restaurantId 餐厅ID
     * @return 窗口列表
     */
    List<Windows> getWindowsByRestaurantId(Long restaurantId);

    /**
     * 根据楼层ID获取窗口列表
     * @param floorId 楼层ID
     * @return 窗口列表
     */
    List<Windows> getWindowsByFloorId(Long floorId);

    /**
     * 获取窗口状态统计
     * @param restaurantId 餐厅ID
     * @return 状态统计Map
     */
    Map<String, Long> getWindowStatusStatistics(Long restaurantId);

    /**
     * 批量更新窗口状态
     * @param windowIds 窗口ID列表
     * @param status 目标状态
     * @return 是否成功
     */
    boolean batchUpdateStatus(List<Long> windowIds, String status);

    /**
     * 获取餐厅窗口容量统计
     * @param restaurantId 餐厅ID
     * @return 容量信息
     */
    Map<String, Object> getCapacityStatistics(Long restaurantId);

    /**
     * 更新窗口排队信息
     * @param windowId 窗口ID
     * @param queueCount 排队人数
     * @param avgWaitTime 平均等待时间
     * @return 是否成功
     */
    boolean updateQueueInfo(Long windowId, Integer queueCount, Integer avgWaitTime);

    /**
     * 获取活跃窗口列表（状态为open的窗口）
     * @param restaurantId 餐厅ID
     * @return 活跃窗口列表
     */
    List<Windows> getActiveWindows(Long restaurantId);

    /**
     * 获取所有窗口列表
     * @param params 查询参数
     * @return 窗口列表
     */
    List<Windows> getAllWindows(Map<String, Object> params);

    /**
     * 获取窗口统计信息
     * @return 统计信息
     */
    Map<String, Object> getStatistics();

}
