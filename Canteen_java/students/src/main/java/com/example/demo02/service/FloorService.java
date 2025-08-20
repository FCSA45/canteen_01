package com.example.demo02.service;

import com.example.demo02.Vo.FloorListVO;
import com.example.demo02.Vo.FloorDetailVO;

import java.util.List;

/**
 * 学生端楼层服务接口
 * 提供楼层查询相关功能
 */
public interface FloorService {

    /**
     * 根据餐厅ID获取楼层列表
     * @param restaurantId 餐厅ID
     * @return 楼层列表
     */
    List<FloorListVO> getFloorsByRestaurantId(Long restaurantId);

    /**
     * 获取楼层详情（包含窗口信息）
     * @param floorId 楼层ID
     * @return 楼层详情
     */
    FloorDetailVO getFloorDetail(Long floorId);

    /**
     * 获取活跃楼层列表（状态为open的楼层）
     * @param restaurantId 餐厅ID
     * @return 活跃楼层列表
     */
    List<FloorListVO> getActiveFloors(Long restaurantId);

    /**
     * 检查楼层是否营业中
     * @param floorId 楼层ID
     * @return true-营业中，false-已关闭
     */
    Boolean isFloorOpen(Long floorId);

    /**
     * 获取楼层的窗口数量
     * @param floorId 楼层ID
     * @return 窗口数量
     */
    Integer getWindowCountByFloor(Long floorId);

    /**
     * 获取楼层的营业窗口数量
     * @param floorId 楼层ID
     * @return 营业窗口数量
     */
    Integer getOpenWindowCountByFloor(Long floorId);
} 