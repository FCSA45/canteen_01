package com.example.demo02.service;

import com.example.demo02.Vo.WindowListVO;

import java.util.List;
import java.util.Map;

/**
 * 窗口业务服务接口
 */
public interface WindowService {

    /**
     * 根据餐厅ID获取窗口列表
     * @param restaurantId 餐厅ID
     * @return 窗口列表
     */
    List<WindowListVO> getWindowsByRestaurant(Long restaurantId);

    /**
     * 根据楼层ID获取窗口列表
     * @param floorId 楼层ID
     * @return 窗口列表
     */
    List<WindowListVO> getWindowsByFloor(Long floorId);

    /**
     * 根据餐厅ID和楼层编号获取窗口列表
     * @param restaurantId 餐厅ID
     * @param floorNumber 楼层编号
     * @return 窗口列表
     */
    List<WindowListVO> getWindowsByRestaurantAndFloor(Long restaurantId, Integer floorNumber);

    /**
     * 根据窗口ID获取窗口详情
     * @param windowId 窗口ID
     * @return 窗口详情
     */
    WindowListVO getWindowDetail(Long windowId);

    /**
     * 搜索窗口
     * @param keyword 搜索关键字
     * @return 搜索结果
     */
    List<WindowListVO> searchWindows(String keyword);

    /**
     * 根据状态获取窗口列表
     * @param status 窗口状态
     * @return 窗口列表
     */
    List<WindowListVO> getWindowsByStatus(String status);

    /**
     * 根据窗口类型获取窗口列表
     * @param type 窗口类型
     * @param restaurantId 餐厅ID（可选）
     * @return 窗口列表
     */
    List<WindowListVO> getWindowsByType(String type, Long restaurantId);

    /**
     * 获取有菜品的窗口列表
     * @param restaurantId 餐厅ID（可选）
     * @return 窗口列表
     */
    List<WindowListVO> getWindowsWithDishes(Long restaurantId);

    /**
     * 根据等待时间筛选窗口
     * @param maxWaitTime 最大等待时间
     * @return 窗口列表
     */
    List<WindowListVO> getWindowsByWaitTime(Integer maxWaitTime);

    /**
     * 根据评分筛选窗口
     * @param minRating 最低评分
     * @return 窗口列表
     */
    List<WindowListVO> getWindowsByRating(Double minRating);

    /**
     * 获取窗口性能统计
     * @param windowId 窗口ID
     * @return 性能统计
     */
    Map<String, Object> getWindowPerformance(Long windowId);

    /**
     * 获取窗口排队信息
     * @param windowId 窗口ID
     * @return 排队信息
     */
    Map<String, Object> getWindowQueueInfo(Long windowId);

    /**
     * 获取窗口营业状态
     * @param windowId 窗口ID
     * @return 营业状态
     */
    Boolean isWindowOpen(Long windowId);

    /**
     * 获取窗口评价
     * @param windowId 窗口ID
     * @param page 页码
     * @param size 每页大小
     * @return 评价列表
     */
    Map<String, Object> getWindowReviews(Long windowId, Integer page, Integer size);

    /**
     * 获取热门窗口
     * @param limit 限制数量
     * @return 热门窗口列表
     */
    List<WindowListVO> getPopularWindows(Integer limit);

    /**
     * 获取附近窗口
     * @param latitude 纬度
     * @param longitude 经度
     * @param radius 搜索半径
     * @return 附近窗口列表
     */
    List<WindowListVO> getNearbyWindows(Double latitude, Double longitude, Integer radius);

    /**
     * 获取推荐窗口
     * @param userId 用户ID
     * @param limit 限制数量
     * @return 推荐窗口列表
     */
    List<WindowListVO> getRecommendedWindows(Long userId, Integer limit);

    /**
     * 获取窗口今日菜品
     * @param windowId 窗口ID
     * @return 今日菜品列表
     */
    List<Object> getWindowTodayDishes(Long windowId);

    /**
     * 获取窗口历史菜品
     * @param windowId 窗口ID
     * @param days 天数
     * @return 历史菜品列表
     */
    List<Object> getWindowHistoryDishes(Long windowId, Integer days);

    /**
     * 统计餐厅窗口数量
     * @param restaurantId 餐厅ID
     * @return 窗口数量
     */
    Long countWindowsByRestaurant(Long restaurantId);
} 