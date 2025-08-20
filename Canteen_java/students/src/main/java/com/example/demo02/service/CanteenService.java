package com.example.demo02.service;

import com.example.demo02.dto.CanteenDTO;
import com.example.demo02.Vo.CanteenListVO;
import com.example.demo02.Vo.CanteenDetailVO;

import java.util.List;

/**
 * 食堂业务服务接口
 */
public interface CanteenService {

    /**
     * 获取所有可用食堂列表
     * @return 食堂列表视图对象
     */
    List<CanteenListVO> getAllCanteens();

    /**
     * 获取营业中的食堂列表
     * @return 营业中的食堂列表
     */
    List<CanteenListVO> getOpenCanteens();

    /**
     * 根据食堂ID获取食堂详情
     * @param canteenId 食堂ID
     * @return 食堂详情视图对象
     */
    CanteenDetailVO getCanteenDetail(Long canteenId);

    /**
     * 根据状态获取食堂列表
     * @param status 食堂状态
     * @return 食堂列表
     */
    List<CanteenListVO> getCanteensByStatus(String status);

    /**
     * 搜索食堂
     * @param keyword 搜索关键字
     * @return 搜索结果
     */
    List<CanteenListVO> searchCanteens(String keyword);

    /**
     * 获取高评分食堂
     * @return 高评分食堂列表
     */
    List<CanteenListVO> getHighRatedCanteens();

    /**
     * 获取附近的食堂
     * @param latitude 纬度
     * @param longitude 经度
     * @param radius 半径（米）
     * @return 附近的食堂列表
     */
    List<CanteenListVO> getNearbyCanteens(Double latitude, Double longitude, Integer radius);

    /**
     * 获取食堂的拥挤程度
     * @param canteenId 食堂ID
     * @return 拥挤程度信息
     */
    String getCanteenCrowdLevel(Long canteenId);

    /**
     * 检查食堂是否营业
     * @param canteenId 食堂ID
     * @return 是否营业
     */
    Boolean isCanteenOpen(Long canteenId);

    /**
     * 获取食堂状态信息
     * @param canteenId 食堂ID
     * @return 状态信息
     */
    String getCanteenStatus(Long canteenId);

    /**
     * 获取食堂楼层信息
     * @param canteenId 食堂ID
     * @return 楼层信息列表
     */
    List<CanteenDetailVO.FloorVO> getCanteenFloors(Long canteenId);

    /**
     * 获取食堂统计信息
     * @param canteenId 食堂ID
     * @return 统计信息
     */
    CanteenDetailVO getCanteenStats(Long canteenId);

    /**
     * 获取热门食堂
     * @param limit 限制数量
     * @return 热门食堂列表
     */
    List<CanteenListVO> getPopularCanteens(Integer limit);

    /**
     * 获取食堂的实时客流信息
     * @param canteenId 食堂ID
     * @return 客流信息
     */
    Object getCanteenTraffic(Long canteenId);

    /**
     * 获取食堂的营业时间
     * @param canteenId 食堂ID
     * @return 营业时间信息
     */
    Object getCanteenBusinessHours(Long canteenId);

    /**
     * 根据评分范围获取食堂
     * @param minRating 最低评分
     * @param maxRating 最高评分
     * @return 食堂列表
     */
    List<CanteenListVO> getCanteensByRatingRange(Double minRating, Double maxRating);

    /**
     * 获取用户收藏的食堂
     * @param userId 用户ID
     * @return 收藏的食堂列表
     */
    List<CanteenListVO> getUserFavoriteCanteens(Long userId);

    /**
     * 收藏/取消收藏食堂
     * @param userId 用户ID
     * @param canteenId 食堂ID
     * @param isFavorite 是否收藏
     * @return 操作结果
     */
    Boolean toggleCanteenFavorite(Long userId, Long canteenId, Boolean isFavorite);
} 