package com.example.demo02.controller;

import com.result.Result;
import com.example.demo02.service.DishService;
import com.example.demo02.service.DishCategoryService;
import com.example.demo02.Vo.DishListVO;
import com.example.demo02.Vo.DishDetailVO;
import com.example.demo02.dto.DishCategoryDTO;
import com.utils.JwtUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;


import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 菜品控制器
 * 处理学生端菜品相关请求
 */
@Tag(name = "菜品管理", description = "学生端菜品信息相关接口")
@RestController
@RequestMapping("/api/dishes")
@CrossOrigin
public class DishController {

    @Autowired
    private DishService dishService;

    @Autowired
    private DishCategoryService dishCategoryService;



    /**
     * 获取菜品列表
     */
    @Operation(summary = "获取菜品列表", description = "支持分页、分类筛选、价格区间等多维度筛选")
    @GetMapping
    public Result<List<DishListVO>> getDishList(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer page,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "20") Integer limit,
            @Parameter(description = "分类ID") @RequestParam(required = false) Long categoryId,
            @Parameter(description = "窗口ID") @RequestParam(required = false) Long windowId,
            @Parameter(description = "餐厅ID") @RequestParam(required = false) Long restaurantId,
            @Parameter(description = "最低价格") @RequestParam(required = false) BigDecimal minPrice,
            @Parameter(description = "最高价格") @RequestParam(required = false) BigDecimal maxPrice,
            @Parameter(description = "搜索关键词") @RequestParam(required = false) String keyword,
            @Parameter(description = "标签筛选") @RequestParam(required = false) String tags,
            @Parameter(description = "是否只显示有库存") @RequestParam(required = false) Boolean available,
            @Parameter(description = "排序") @RequestParam(defaultValue = "popularity") String sort,
            @Parameter(description = "是否只显示推荐菜品") @RequestParam(required = false) Boolean isRecommended,
            @Parameter(description = "是否只显示特价菜品") @RequestParam(required = false) Boolean isDiscount
    ) {
        try {
            List<DishListVO> dishes;

            // 根据不同条件调用相应的服务方法
            if (keyword != null && !keyword.trim().isEmpty()) {
                dishes = dishService.searchDishes(keyword, categoryId, windowId);
            } else if (windowId != null) {
                dishes = dishService.getDishesByWindow(windowId);
            } else if (categoryId != null) {
                dishes = dishService.getDishesByCategory(categoryId);
            } else if (restaurantId != null) {
                dishes = dishService.getDishesByRestaurant(restaurantId);
            } else if (minPrice != null && maxPrice != null) {
                dishes = dishService.getDishesByPriceRange(minPrice, maxPrice);
            } else if (Boolean.TRUE.equals(isRecommended)) {
                dishes = dishService.getRecommendedDishes(limit);
            } else if (Boolean.TRUE.equals(isDiscount)) {
                dishes = dishService.getDiscountDishes(limit);
            } else if (Boolean.TRUE.equals(available)) {
                dishes = dishService.getDishesInStock();
            } else {
                dishes = dishService.getAllDishes();
            }

            return Result.success(dishes);
        } catch (Exception e) {
            return Result.error("获取菜品列表失败：" + e.getMessage());
        }
    }

    /**
     * 获取菜品详情
     */
    @Operation(summary = "获取菜品详情", description = "根据菜品ID获取详细信息")
    @GetMapping("/{id}")
    public Result<DishDetailVO> getDishDetail(
            @Parameter(description = "菜品ID") @PathVariable Long id
    ) {
        try {
            DishDetailVO dishDetail = dishService.getDishDetail(id);
            if (dishDetail != null) {
                return Result.success(dishDetail);
            } else {
                return Result.error("菜品不存在");
            }
        } catch (Exception e) {
            return Result.error("获取菜品详情失败：" + e.getMessage());
        }
    }

    /**
     * 搜索菜品
     */
    @Operation(summary = "搜索菜品", description = "根据关键词搜索菜品")
    @GetMapping("/search")
    public Result<List<DishListVO>> searchDishes(
            @Parameter(description = "搜索关键词") @RequestParam String q,
            @Parameter(description = "分类筛选") @RequestParam(required = false) Long category,
            @Parameter(description = "最低价格") @RequestParam(required = false) BigDecimal priceMin,
            @Parameter(description = "最高价格") @RequestParam(required = false) BigDecimal priceMax,
            @Parameter(description = "最低评分") @RequestParam(required = false) Double rating,
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer page,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "20") Integer limit
    ) {
        try {
            List<DishListVO> searchResults = dishService.searchDishes(q, category, null);
            // 可以在这里应用价格和评分过滤
            return Result.success(searchResults);
        } catch (Exception e) {
            return Result.error("搜索菜品失败：" + e.getMessage());
        }
    }

    /**
     * 获取菜品分类
     */
    @Operation(summary = "获取菜品分类", description = "获取菜品分类列表")
    @GetMapping("/categories")
    public Result<List<DishCategoryDTO>> getDishCategories(
            @Parameter(description = "窗口ID") @RequestParam(required = false) Long windowId,
            @Parameter(description = "餐厅ID") @RequestParam(required = false) Long restaurantId,
            @Parameter(description = "是否包含每个分类的菜品数量") @RequestParam(defaultValue = "false") Boolean includeCount
    ) {
        try {
            List<DishCategoryDTO> categories;
            if (includeCount) {
                categories = dishCategoryService.getCategoriesWithDishCount();
            } else {
                categories = dishCategoryService.getAllCategories();
            }
            return Result.success(categories);
        } catch (Exception e) {
            return Result.error("获取菜品分类失败：" + e.getMessage());
        }
    }

    /**
     * 根据分类获取菜品
     */
    @Operation(summary = "根据分类获取菜品", description = "获取指定分类下的菜品列表")
    @GetMapping("/categories/{categoryId}")
    public Result<List<DishListVO>> getDishsByCategory(
            @Parameter(description = "分类ID") @PathVariable Long categoryId,
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer page,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "20") Integer limit,
            @Parameter(description = "排序方式") @RequestParam(defaultValue = "popularity") String sort,
            @Parameter(description = "窗口ID") @RequestParam(required = false) Long windowId
    ) {
        try {
            List<DishListVO> dishes = dishService.getDishesByCategory(categoryId);
            return Result.success(dishes);
        } catch (Exception e) {
            return Result.error("获取分类菜品失败：" + e.getMessage());
        }
    }

    /**
     * 获取热门菜品
     */
    @Operation(summary = "获取热门菜品", description = "获取热销菜品列表")
    @GetMapping("/popular")
    public Result<List<DishListVO>> getPopularDishes(
            @Parameter(description = "返回数量") @RequestParam(defaultValue = "10") Integer limit
    ) {
        try {
            List<DishListVO> popularDishes = dishService.getHotDishes(limit);
            return Result.success(popularDishes);
        } catch (Exception e) {
            return Result.error("获取热门菜品失败：" + e.getMessage());
        }
    }

    /**
     * 获取推荐菜品
     */
    @Operation(summary = "获取推荐菜品", description = "获取推荐菜品列表")
    @GetMapping("/recommended")
    public Result<List<DishListVO>> getRecommendedDishes(
            @Parameter(description = "返回数量") @RequestParam(defaultValue = "10") Integer limit
    ) {
        try {
            List<DishListVO> recommendedDishes = dishService.getRecommendedDishes(limit);
            return Result.success(recommendedDishes);
        } catch (Exception e) {
            return Result.error("获取推荐菜品失败：" + e.getMessage());
        }
    }

    /**
     * 获取新品菜品
     */
    @Operation(summary = "获取新品菜品", description = "获取新品菜品列表")
    @GetMapping("/new")
    public Result<List<DishListVO>> getNewDishes(
            @Parameter(description = "返回数量") @RequestParam(defaultValue = "10") Integer limit
    ) {
        try {
            List<DishListVO> newDishes = dishService.getNewDishes(limit);
            return Result.success(newDishes);
        } catch (Exception e) {
            return Result.error("获取新品菜品失败：" + e.getMessage());
        }
    }

    /**
     * 获取特价菜品
     */
    @Operation(summary = "获取特价菜品", description = "获取特价菜品列表")
    @GetMapping("/discount")
    public Result<List<DishListVO>> getDiscountDishes(
            @Parameter(description = "返回数量") @RequestParam(defaultValue = "10") Integer limit
    ) {
        try {
            List<DishListVO> discountDishes = dishService.getDiscountDishes(limit);
            return Result.success(discountDishes);
        } catch (Exception e) {
            return Result.error("获取特价菜品失败：" + e.getMessage());
        }
    }

    /**
     * 获取菜品营养信息
     */
    @Operation(summary = "获取菜品营养信息", description = "获取菜品营养信息")
    @GetMapping("/{id}/nutrition")
    public Result<DishDetailVO.NutritionInfoVO> getDishNutrition(
            @Parameter(description = "菜品ID") @PathVariable Long id
    ) {
        try {
            DishDetailVO.NutritionInfoVO nutrition = dishService.getDishNutrition(id);
            return Result.success(nutrition);
        } catch (Exception e) {
            return Result.error("获取营养信息失败：" + e.getMessage());
        }
    }

    /**
     * 获取菜品库存
     */
    @Operation(summary = "获取菜品库存", description = "获取菜品库存信息")
    @GetMapping("/{id}/stock")
    public Result<Integer> getDishStock(
            @Parameter(description = "菜品ID") @PathVariable Long id
    ) {
        try {
            Integer stock = dishService.getDishStock(id);
            return Result.success(stock);
        } catch (Exception e) {
            return Result.error("获取库存信息失败：" + e.getMessage());
        }
    }

    /**
     * 获取菜品销量
     */
    @Operation(summary = "获取菜品销量", description = "获取菜品销量信息")
    @GetMapping("/{id}/sales")
    public Result<Integer> getDishSales(
            @Parameter(description = "菜品ID") @PathVariable Long id
    ) {
        try {
            Integer sales = dishService.getDishSales(id);
            return Result.success(sales);
        } catch (Exception e) {
            return Result.error("获取销量信息失败：" + e.getMessage());
        }
    }

    /**
     * 收藏菜品
     */
    @Operation(summary = "收藏菜品", description = "将菜品添加到用户收藏列表")
    @PostMapping("/{id}/favorite")
    public Result<Boolean> favoriteDish(
            @Parameter(description = "菜品ID") @PathVariable Long id,
            HttpServletRequest request
    ) {
        try {
            // 从请求头获取token
            String authHeader = request.getHeader("Authorization");
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return Result.error("用户未登录或token无效");
            }
            
            String token = authHeader.substring(7);
            Long userId = JwtUtil.getUserId(token);
            if (userId == null) {
                return Result.error("用户未登录或token无效");
            }
            Boolean result = dishService.toggleDishFavorite(userId, id, true);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error("收藏菜品失败：" + e.getMessage());
        }
    }

    /**
     * 取消收藏菜品
     */
    @Operation(summary = "取消收藏菜品", description = "从用户收藏列表中移除菜品")
    @DeleteMapping("/{id}/favorite")
    public Result<Boolean> unfavoriteDish(
            @Parameter(description = "菜品ID") @PathVariable Long id,
            HttpServletRequest request
    ) {
        try {
            // 从请求头获取token
            String authHeader = request.getHeader("Authorization");
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return Result.error("用户未登录或token无效");
            }
            
            String token = authHeader.substring(7);
            Long userId = JwtUtil.getUserId(token);
            if (userId == null) {
                return Result.error("用户未登录或token无效");
            }
            Boolean result = dishService.toggleDishFavorite(userId, id, false);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error("取消收藏失败：" + e.getMessage());
        }
    }

    /**
     * 获取相似菜品
     */
    @Operation(summary = "获取相似菜品", description = "获取相似菜品推荐")
    @GetMapping("/{id}/similar")
    public Result<List<DishListVO>> getSimilarDishes(
            @Parameter(description = "菜品ID") @PathVariable Long id,
            @Parameter(description = "返回数量") @RequestParam(defaultValue = "5") Integer limit
    ) {
        try {
            List<DishListVO> similarDishes = dishService.getSimilarDishes(id, limit);
            return Result.success(similarDishes);
        } catch (Exception e) {
            return Result.error("获取相似菜品失败：" + e.getMessage());
        }
    }

    /**
     * 报告菜品问题
     */
    @Operation(summary = "报告菜品问题", description = "报告菜品相关问题")
    @PostMapping("/{id}/report")
    public Result<Boolean> reportDishIssue(
            @Parameter(description = "菜品ID") @PathVariable Long id,
            @RequestBody Map<String, Object> data,
            HttpServletRequest request
    ) {
        try {
            // 从请求头获取token
            String authHeader = request.getHeader("Authorization");
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return Result.error("用户未登录或token无效");
            }
            
            String token = authHeader.substring(7);
            Long userId = JwtUtil.getUserId(token);
            if (userId == null) {
                return Result.error("用户未登录或token无效");
            }
            
            // 解析举报数据
            String issueType = (String) data.getOrDefault("type", "其他");
            String description = (String) data.getOrDefault("description", "用户反馈");
            
            Boolean result = dishService.reportDishIssue(userId, id, issueType, description);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error("报告问题失败：" + e.getMessage());
        }
    }

    /**
     * 获取个性化推荐
     */
    @Operation(summary = "获取个性化推荐", description = "基于用户偏好的个性化菜品推荐")
    @GetMapping("/personalized")
    public Result<List<DishListVO>> getPersonalizedDishes(
            @Parameter(description = "返回数量") @RequestParam(defaultValue = "10") Integer limit,
            HttpServletRequest request
    ) {
        try {
            // 从请求头获取token
            String authHeader = request.getHeader("Authorization");
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                // 未登录用户返回热门推荐
                return getPopularDishes(limit);
            }
            
            String token = authHeader.substring(7);
            Long userId = JwtUtil.getUserId(token);
            if (userId == null) {
                // 未登录用户返回热门推荐
                return getPopularDishes(limit);
            }
            List<DishListVO> personalizedDishes = dishService.getPersonalizedDishes(userId, limit);
            return Result.success(personalizedDishes);
        } catch (Exception e) {
            return Result.error("获取个性化推荐失败：" + e.getMessage());
        }
    }
}
