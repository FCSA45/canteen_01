package com.example.demo02.mapper;

import com.example.demo02.dto.WindowDTO;
import com.example.demo02.Vo.WindowListVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 窗口数据访问层接口
 */
@Mapper
public interface WindowMapper {

    /**
     * 获取所有窗口
     */
    List<WindowDTO> getAllWindows();

    /**
     * 根据餐厅ID获取窗口列表
     */
    List<WindowDTO> getWindowsByRestaurant(@Param("restaurantId") Long restaurantId);

    /**
     * 根据楼层ID获取窗口列表
     */
    List<WindowDTO> getWindowsByFloor(@Param("floorId") Long floorId);

    /**
     * 根据餐厅ID和楼层编号获取窗口列表
     */
    List<WindowDTO> getWindowsByRestaurantAndFloor(@Param("restaurantId") Long restaurantId, @Param("floorNumber") Integer floorNumber);

    /**
     * 根据窗口ID获取窗口详情
     */
    WindowDTO getWindowById(@Param("windowId") Long windowId);

    /**
     * 根据状态获取窗口列表
     */
    List<WindowDTO> getWindowsByStatus(@Param("status") String status);

    /**
     * 根据窗口类型获取窗口列表
     */
    List<WindowDTO> getWindowsByType(@Param("type") String type, @Param("restaurantId") Long restaurantId);

    /**
     * 搜索窗口
     */
    List<WindowDTO> searchWindows(@Param("keyword") String keyword);

    /**
     * 获取有菜品的窗口列表
     */
    List<WindowDTO> getWindowsWithDishes(@Param("restaurantId") Long restaurantId);

    /**
     * 根据等待时间筛选窗口
     */
    List<WindowDTO> getWindowsByWaitTime(@Param("maxWaitTime") Integer maxWaitTime);

    /**
     * 根据评分筛选窗口
     */
    List<WindowDTO> getWindowsByRating(@Param("minRating") Double minRating);

    /**
     * 获取窗口性能统计
     */
    Map<String, Object> getWindowPerformance(@Param("windowId") Long windowId);

    /**
     * 获取窗口排队信息
     */
    Map<String, Object> getWindowQueueInfo(@Param("windowId") Long windowId);

    /**
     * 获取窗口营业状态
     */
    Boolean isWindowOpen(@Param("windowId") Long windowId);

    /**
     * 获取窗口评价
     */
    Map<String, Object> getWindowReviews(@Param("windowId") Long windowId, @Param("page") Integer page, @Param("size") Integer size);

    /**
     * 获取窗口评价列表（分页）
     */
    List<Map<String, Object>> getWindowReviewsList(@Param("windowId") Long windowId, @Param("size") Integer size, @Param("offset") Integer offset);

    /**
     * 统计窗口评价总数
     */
    Integer countWindowReviews(@Param("windowId") Long windowId);

    /**
     * 获取热门窗口
     */
    List<WindowDTO> getPopularWindows(@Param("limit") Integer limit);

    /**
     * 获取附近窗口
     */
    List<WindowDTO> getNearbyWindows(@Param("latitude") Double latitude, @Param("longitude") Double longitude, @Param("radius") Integer radius);

    /**
     * 获取推荐窗口
     */
    List<WindowDTO> getRecommendedWindows(@Param("userId") Long userId, @Param("limit") Integer limit);

    /**
     * 获取窗口今日菜品
     */
    List<Object> getWindowTodayDishes(@Param("windowId") Long windowId);

    /**
     * 获取窗口历史菜品
     */
    List<Object> getWindowHistoryDishes(@Param("windowId") Long windowId, @Param("days") Integer days);

    /**
     * 统计餐厅窗口数量
     */
    Long countWindowsByRestaurant(@Param("restaurantId") Long restaurantId);

    /**
     * 获取餐厅名称
     */
    Map<String, Object> getRestaurantName(@Param("restaurantId") Long restaurantId);
} 