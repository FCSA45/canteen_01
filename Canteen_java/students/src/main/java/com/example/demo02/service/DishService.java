package com.example.demo02.service;

import com.example.demo02.dto.DishDTO;
import com.example.demo02.Vo.DishListVO;
import com.example.demo02.Vo.DishDetailVO;

import java.math.BigDecimal;
import java.util.List;

/**
 * 菜品业务服务接口
 */
public interface DishService {

    /**
     * 获取所有可用菜品列表
     * @return 菜品列表视图对象
     */
    List<DishListVO> getAllDishes();

    /**
     * 根据菜品ID获取菜品详情
     * @param dishId 菜品ID
     * @return 菜品详情视图对象
     */
    DishDetailVO getDishDetail(Long dishId);

    /**
     * 根据窗口ID获取菜品列表
     * @param windowId 窗口ID
     * @return 菜品列表
     */
    List<DishListVO> getDishesByWindow(Long windowId);

    /**
     * 根据分类ID获取菜品列表
     * @param categoryId 分类ID
     * @return 菜品列表
     */
    List<DishListVO> getDishesByCategory(Long categoryId);

    /**
     * 根据餐厅ID获取菜品列表
     * @param restaurantId 餐厅ID
     * @return 菜品列表
     */
    List<DishListVO> getDishesByRestaurant(Long restaurantId);

    /**
     * 搜索菜品
     * @param keyword 搜索关键字
     * @param categoryId 分类ID（可选）
     * @param windowId 窗口ID（可选）
     * @return 搜索结果
     */
    List<DishListVO> searchDishes(String keyword, Long categoryId, Long windowId);

    /**
     * 获取推荐菜品
     * @param limit 限制数量
     * @return 推荐菜品列表
     */
    List<DishListVO> getRecommendedDishes(Integer limit);

    /**
     * 获取热销菜品
     * @param limit 限制数量
     * @return 热销菜品列表
     */
    List<DishListVO> getHotDishes(Integer limit);

    /**
     * 获取新品菜品
     * @param limit 限制数量
     * @return 新品菜品列表
     */
    List<DishListVO> getNewDishes(Integer limit);

    /**
     * 获取特价菜品
     * @param limit 限制数量
     * @return 特价菜品列表
     */
    List<DishListVO> getDiscountDishes(Integer limit);

    /**
     * 根据价格范围获取菜品
     * @param minPrice 最低价格
     * @param maxPrice 最高价格
     * @return 菜品列表
     */
    List<DishListVO> getDishesByPriceRange(BigDecimal minPrice, BigDecimal maxPrice);

    /**
     * 根据评分范围获取菜品
     * @param minRating 最低评分
     * @param maxRating 最高评分
     * @return 菜品列表
     */
    List<DishListVO> getDishesByRatingRange(Double minRating, Double maxRating);

    /**
     * 根据辣度获取菜品
     * @param spicyLevel 辣度等级
     * @return 菜品列表
     */
    List<DishListVO> getDishesBySpicyLevel(Integer spicyLevel);

    /**
     * 获取有库存的菜品
     * @return 有库存的菜品列表
     */
    List<DishListVO> getDishesInStock();

    /**
     * 获取个性化推荐菜品
     * @param userId 用户ID
     * @param limit 限制数量
     * @return 个性化推荐菜品列表
     */
    List<DishListVO> getPersonalizedDishes(Long userId, Integer limit);

    /**
     * 获取相似菜品
     * @param dishId 菜品ID
     * @param limit 限制数量
     * @return 相似菜品列表
     */
    List<DishListVO> getSimilarDishes(Long dishId, Integer limit);

    /**
     * 获取菜品营养信息
     * @param dishId 菜品ID
     * @return 营养信息
     */
    DishDetailVO.NutritionInfoVO getDishNutrition(Long dishId);

    /**
     * 获取菜品库存信息
     * @param dishId 菜品ID
     * @return 库存信息
     */
    Integer getDishStock(Long dishId);

    /**
     * 获取菜品销量信息
     * @param dishId 菜品ID
     * @return 销量信息
     */
    Integer getDishSales(Long dishId);

    /**
     * 获取用户收藏的菜品
     * @param userId 用户ID
     * @return 收藏的菜品列表
     */
    List<DishListVO> getUserFavoriteDishes(Long userId);

    /**
     * 收藏/取消收藏菜品
     * @param userId 用户ID
     * @param dishId 菜品ID
     * @param isFavorite 是否收藏
     * @return 操作结果
     */
    Boolean toggleDishFavorite(Long userId, Long dishId, Boolean isFavorite);

    /**
     * 报告菜品问题
     * @param userId 用户ID
     * @param dishId 菜品ID
     * @param issueType 问题类型
     * @param description 问题描述
     * @return 操作结果
     */
    Boolean reportDishIssue(Long userId, Long dishId, String issueType, String description);


} 