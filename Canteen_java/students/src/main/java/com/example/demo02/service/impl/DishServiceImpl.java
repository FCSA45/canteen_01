package com.example.demo02.service.impl;
import com.example.demo02.Vo.DishListVO;
import com.example.demo02.Vo.DishDetailVO;
import com.example.demo02.mapper.DishMapper;
import com.example.demo02.mapper.MenusMapper;
import com.example.demo02.mapper.MenuDishesMapper;
import com.example.demo02.service.DishService;
import com.entity.dish.Dishes;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;
import java.util.Map;
import java.util.ArrayList;

/**
 * 菜品业务服务实现类
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class DishServiceImpl implements DishService {

    private final DishMapper dishMapper;
    private final MenusMapper menusMapper;
    private final MenuDishesMapper menuDishesMapper;

    @Override
    public List<DishListVO> getAllDishes() {
        try {
            List<Dishes> dishes = dishMapper.selectAvailableDishes();
            return dishes.stream()
                    .map(this::convertToDishListVO)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("获取所有菜品失败", e);
            throw new RuntimeException("获取菜品列表失败");
        }
    }

    @Override
    public DishDetailVO getDishDetail(Long dishId) {
        try {
            Dishes dish = dishMapper.selectDishDetailById(dishId);
            if (dish == null) {
                throw new RuntimeException("菜品不存在");
            }
            return convertToDishDetailVO(dish);
        } catch (Exception e) {
            log.error("获取菜品详情失败，dishId: {}", dishId, e);
            throw new RuntimeException("获取菜品详情失败");
        }
    }

    @Override
    public List<DishListVO> getDishesByWindow(Long windowId) {
        try {
            // 1) 优先从 menu_dishes 读取当前激活且已发布菜单
            List<Map<String, Object>> mdRows = menuDishesMapper.selectActiveMenuDishesByWindow(windowId);
            if (mdRows != null && !mdRows.isEmpty()) {
                List<DishListVO> list = new ArrayList<>(mdRows.size());
                for (Map<String, Object> r : mdRows) {
                    try {
                        DishListVO vo = new DishListVO();
                        vo.setId(toLong(r.get("dish_id")));
                        // 分类ID用于前端分组
                        Object cid = r.get("category_id");
                        if (cid instanceof Number) {
                            vo.setCategoryId(((Number) cid).longValue());
                        } else if (cid != null) {
                            Long l = toLong(cid);
                            if (l != null) vo.setCategoryId(l);
                        }
                        vo.setName(asStr(r.get("dish_name")));
                        vo.setDescription(asStr(r.get("description")));
                        // 使用 effective_price 覆盖展示价
                        java.math.BigDecimal eff = toDecimal(r.get("effective_price"));
                        java.math.BigDecimal base = toDecimal(r.get("base_price"));
                        vo.setPrice(eff != null ? eff : base);
                        vo.setOriginalPrice(toDecimal(r.get("original_price")));
                        vo.setImage(asStr(r.get("image")));
                        // 其他字段容错
                        Object ratingObj = r.get("rating");
                        if (ratingObj instanceof Number) {
                            vo.setRating(new java.math.BigDecimal(((Number) ratingObj).toString()));
                        }
                        Object salesObj = r.get("sales_count");
                        if (salesObj instanceof Number) {
                            vo.setSalesCount(((Number) salesObj).intValue());
                        }
                        Object stockObj = r.get("stock");
                        if (stockObj instanceof Number) {
                            vo.setStock(((Number) stockObj).intValue());
                            vo.setInStock(((Number) stockObj).intValue() > 0);
                        }
                        vo.setUnit(asStr(r.get("unit")));
                        Object spicyObj = r.get("spicy_level");
                        if (spicyObj instanceof Number) {
                            vo.setSpicyLevel(((Number) spicyObj).intValue());
                        }
                        Object rid = r.get("restaurant_id");
                        if (rid instanceof Number) vo.setRestaurantId(((Number) rid).longValue());
                        // windowId 优先使用菜单的 window_id，其次菜品主窗口ID
                        Object mwid = r.get("menu_window_id");
                        if (mwid instanceof Number) {
                            vo.setWindowId(((Number) mwid).longValue());
                        } else {
                            Object wid = r.get("main_window_id");
                            if (wid instanceof Number) vo.setWindowId(((Number) wid).longValue());
                        }

                        // 优惠信息
                        if (vo.getOriginalPrice() != null && vo.getPrice() != null
                                && vo.getPrice().compareTo(vo.getOriginalPrice()) < 0) {
                            vo.setDiscountInfo("特价优惠");
                        }

                        list.add(vo);
                    } catch (Exception rowEx) {
                        log.warn("构建菜品VO异常，已跳过一行: windowId={} row={}", windowId, r, rowEx);
                    }
                }
                log.info("使用 menu_dishes 返回{}道菜 windowId={}", list.size(), windowId);
                return list;
            }

            // 2) 其次尝试 menus.dishes JSON（兼容历史数据）
            com.entity.menu.Menus activeMenu = menusMapper.selectTodayActiveMenuByWindow(windowId);
            if (activeMenu == null) {
                log.info("未找到当天激活菜单，尝试获取该窗口最新激活菜单 windowId={}", windowId);
                activeMenu = menusMapper.selectLatestActiveMenuByWindow(windowId);
            }
            if (activeMenu != null && activeMenu.getDishes() != null && !activeMenu.getDishes().isEmpty()) {
                try {
                    List<Map<String, Object>> dishItems = parseMenuDishesJson(activeMenu.getDishes());
                    List<DishListVO> result = new ArrayList<>();
                    for (Map<String, Object> item : dishItems) {
                        Object idObj = item.get("id");
                        if (idObj == null) idObj = item.get("dishId");
                        if (idObj == null) continue;
                        Long dishId = toLong(idObj);
                        if (dishId == null) continue;
                        Dishes dish = dishMapper.selectById(dishId);
                        if (dish != null && dish.getStatus() != null && "available".equalsIgnoreCase(dish.getStatus())) {
                            result.add(convertToDishListVO(dish));
                        }
                    }
                    if (!result.isEmpty()) {
                        log.info("使用菜单ID={} (JSON) 返回{}道菜", activeMenu.getId(), result.size());
                        return result;
                    }
                } catch (Exception parseEx) {
                    log.warn("解析菜单JSON失败，回退到窗口菜品查询。windowId:{} menuId:{}", windowId, activeMenu.getId(), parseEx);
                }
            }

            // 3) 回退到原有按窗口ID查询可用菜品
            List<Dishes> dishes = dishMapper.selectDishesByWindowId(windowId);
            return dishes.stream()
                    .map(this::convertToDishListVO)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("获取窗口菜品失败，windowId: {}", windowId, e);
            throw new RuntimeException("获取窗口菜品失败");
        }
    }

    /**
     * 解析menus.dishes字段（JSON字符串）为通用列表
     * 支持两种结构：
     * 1) [{"dishId":123, "sort":1}, ...]
     * 2) [{"id":123}, ...]
     */
    @SuppressWarnings("unchecked")
    private List<Map<String, Object>> parseMenuDishesJson(String json) {
        // 轻量实现：优先用最简单的解析，避免引入依赖；项目如已引入fastjson或jackson，可替换
        try {
            // 使用Jackson（项目大概率已有），否则抛出异常由上层回退
            com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
            return mapper.readValue(json, java.util.List.class);
        } catch (Throwable ignore) {
            throw new RuntimeException("JSON解析失败");
        }
    }

    private Long toLong(Object v) {
        if (v == null) return null;
        if (v instanceof Number) return ((Number) v).longValue();
        try { return Long.parseLong(String.valueOf(v)); } catch (Exception e) { return null; }
    }

    private String asStr(Object v) {
        return v == null ? null : String.valueOf(v);
    }

    private java.math.BigDecimal toDecimal(Object v) {
        if (v == null) return null;
        if (v instanceof java.math.BigDecimal) return (java.math.BigDecimal) v;
        if (v instanceof Number) return new java.math.BigDecimal(((Number) v).toString());
        try { return new java.math.BigDecimal(String.valueOf(v)); } catch (Exception e) { return null; }
    }

    @Override
    public List<DishListVO> getDishesByCategory(Long categoryId) {
        try {
            List<Dishes> dishes = dishMapper.selectDishesByCategoryId(categoryId);
            return dishes.stream()
                    .map(this::convertToDishListVO)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("获取分类菜品失败，categoryId: {}", categoryId, e);
            throw new RuntimeException("获取分类菜品失败");
        }
    }

    @Override
    public List<DishListVO> getDishesByRestaurant(Long restaurantId) {
        try {
            // 1) 优先从 menu_dishes 聚合读取该餐厅（所有窗口）的当前激活且已发布菜单菜品
            List<Map<String, Object>> mdRows = menuDishesMapper.selectActiveMenuDishesByRestaurant(restaurantId);
            if (mdRows != null && !mdRows.isEmpty()) {
                List<DishListVO> list = new ArrayList<>(mdRows.size());
                for (Map<String, Object> r : mdRows) {
                    try {
                        DishListVO vo = new DishListVO();
                        vo.setId(toLong(r.get("dish_id")));
                        // 分类ID用于前端分组
                        Object cid = r.get("category_id");
                        if (cid instanceof Number) {
                            vo.setCategoryId(((Number) cid).longValue());
                        } else if (cid != null) {
                            Long l = toLong(cid);
                            if (l != null) vo.setCategoryId(l);
                        }
                        vo.setName(asStr(r.get("dish_name")));
                        vo.setDescription(asStr(r.get("description")));
                        java.math.BigDecimal eff = toDecimal(r.get("effective_price"));
                        java.math.BigDecimal base = toDecimal(r.get("base_price"));
                        vo.setPrice(eff != null ? eff : base);
                        vo.setOriginalPrice(toDecimal(r.get("original_price")));
                        vo.setImage(asStr(r.get("image")));
                        Object ratingObj = r.get("rating");
                        if (ratingObj instanceof Number) {
                            vo.setRating(new java.math.BigDecimal(((Number) ratingObj).toString()));
                        }
                        Object salesObj = r.get("sales_count");
                        if (salesObj instanceof Number) {
                            vo.setSalesCount(((Number) salesObj).intValue());
                        }
                        Object stockObj = r.get("stock");
                        if (stockObj instanceof Number) {
                            vo.setStock(((Number) stockObj).intValue());
                            vo.setInStock(((Number) stockObj).intValue() > 0);
                        }
                        vo.setUnit(asStr(r.get("unit")));
                        Object spicyObj = r.get("spicy_level");
                        if (spicyObj instanceof Number) {
                            vo.setSpicyLevel(((Number) spicyObj).intValue());
                        }
                        Object rid = r.get("restaurant_id");
                        if (rid instanceof Number) vo.setRestaurantId(((Number) rid).longValue());
                        Object mwid = r.get("menu_window_id");
                        if (mwid instanceof Number) {
                            vo.setWindowId(((Number) mwid).longValue());
                        } else {
                            Object wid = r.get("main_window_id");
                            if (wid instanceof Number) vo.setWindowId(((Number) wid).longValue());
                        }

                        if (vo.getOriginalPrice() != null && vo.getPrice() != null
                                && vo.getPrice().compareTo(vo.getOriginalPrice()) < 0) {
                            vo.setDiscountInfo("特价优惠");
                        }
                        list.add(vo);
                    } catch (Exception rowEx) {
                        log.warn("构建菜品VO异常，已跳过一行: restaurantId={} row={}", restaurantId, r, rowEx);
                    }
                }
                log.info("使用 menu_dishes(餐厅聚合) 返回{}道菜 restaurantId={}", list.size(), restaurantId);
                return list;
            }

            // 2) 回退到原有按餐厅查询可用菜品
            List<Dishes> dishes = dishMapper.selectDishesByRestaurantId(restaurantId);
            return dishes.stream()
                    .map(this::convertToDishListVO)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("获取餐厅菜品失败，restaurantId: {}", restaurantId, e);
            throw new RuntimeException("获取餐厅菜品失败");
        }
    }

    @Override
    public List<DishListVO> searchDishes(String keyword, Long categoryId, Long windowId) {
        try {
            List<Dishes> dishes = dishMapper.searchDishes(keyword, categoryId, windowId);
            return dishes.stream()
                    .map(this::convertToDishListVO)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("搜索菜品失败，keyword: {}, categoryId: {}, windowId: {}", keyword, categoryId, windowId, e);
            throw new RuntimeException("搜索菜品失败");
        }
    }

    @Override
    public List<DishListVO> getRecommendedDishes(Integer limit) {
        try {
            List<Dishes> dishes = dishMapper.selectRecommendedDishes(limit != null ? limit : 10);
            return dishes.stream()
                    .map(this::convertToDishListVO)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("获取推荐菜品失败，limit: {}", limit, e);
            throw new RuntimeException("获取推荐菜品失败");
        }
    }

    @Override
    public List<DishListVO> getHotDishes(Integer limit) {
        try {
            List<Dishes> dishes = dishMapper.selectHotDishes(limit != null ? limit : 10);
            return dishes.stream()
                    .map(this::convertToDishListVO)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("获取热销菜品失败，limit: {}", limit, e);
            throw new RuntimeException("获取热销菜品失败");
        }
    }

    @Override
    public List<DishListVO> getNewDishes(Integer limit) {
        try {
            List<Dishes> dishes = dishMapper.selectNewDishes(limit != null ? limit : 10);
            return dishes.stream()
                    .map(this::convertToDishListVO)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("获取新品菜品失败，limit: {}", limit, e);
            throw new RuntimeException("获取新品菜品失败");
        }
    }

    @Override
    public List<DishListVO> getDiscountDishes(Integer limit) {
        try {
            // 查询有折扣的菜品（原价大于现价）
            List<Dishes> allDishes = dishMapper.selectAvailableDishes();
            List<Dishes> discountDishes = allDishes.stream()
                    .filter(dish -> dish.getOriginalPrice() != null && 
                                   dish.getPrice().compareTo(dish.getOriginalPrice()) < 0)
                    .limit(limit != null ? limit : 10)
                    .collect(Collectors.toList());
            
            return discountDishes.stream()
                    .map(this::convertToDishListVO)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("获取特价菜品失败，limit: {}", limit, e);
            throw new RuntimeException("获取特价菜品失败");
        }
    }

    @Override
    public List<DishListVO> getDishesByPriceRange(BigDecimal minPrice, BigDecimal maxPrice) {
        try {
            List<Dishes> dishes = dishMapper.selectDishesByPriceRange(minPrice, maxPrice);
            return dishes.stream()
                    .map(this::convertToDishListVO)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("根据价格范围获取菜品失败，minPrice: {}, maxPrice: {}", minPrice, maxPrice, e);
            throw new RuntimeException("根据价格范围获取菜品失败");
        }
    }

    @Override
    public List<DishListVO> getDishesByRatingRange(Double minRating, Double maxRating) {
        try {
            List<Dishes> dishes = dishMapper.selectDishesByRatingRange(minRating, maxRating);
            return dishes.stream()
                    .map(this::convertToDishListVO)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("根据评分范围获取菜品失败，minRating: {}, maxRating: {}", minRating, maxRating, e);
            throw new RuntimeException("根据评分范围获取菜品失败");
        }
    }

    @Override
    public List<DishListVO> getDishesBySpicyLevel(Integer spicyLevel) {
        try {
            List<Dishes> dishes = dishMapper.selectDishesBySpicyLevel(spicyLevel);
            return dishes.stream()
                    .map(this::convertToDishListVO)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("根据辣度获取菜品失败，spicyLevel: {}", spicyLevel, e);
            throw new RuntimeException("根据辣度获取菜品失败");
        }
    }

    @Override
    public List<DishListVO> getDishesInStock() {
        try {
            List<Dishes> dishes = dishMapper.selectDishesInStock();
            return dishes.stream()
                    .map(this::convertToDishListVO)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("获取有库存菜品失败", e);
            throw new RuntimeException("获取有库存菜品失败");
        }
    }

    @Override
    public List<DishListVO> getPersonalizedDishes(Long userId, Integer limit) {
        try {
            List<Dishes> dishes = dishMapper.selectPersonalizedDishes(userId, limit != null ? limit : 10);
            return dishes.stream()
                    .map(this::convertToDishListVO)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("获取个性化推荐菜品失败，userId: {}, limit: {}", userId, limit, e);
            throw new RuntimeException("获取个性化推荐菜品失败");
        }
    }

    @Override
    public List<DishListVO> getSimilarDishes(Long dishId, Integer limit) {
        try {
            List<Dishes> dishes = dishMapper.selectSimilarDishes(dishId, limit != null ? limit : 5);
            return dishes.stream()
                    .map(this::convertToDishListVO)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("获取相似菜品失败，dishId: {}, limit: {}", dishId, limit, e);
            throw new RuntimeException("获取相似菜品失败");
        }
    }

    @Override
    public DishDetailVO.NutritionInfoVO getDishNutrition(Long dishId) {
        try {
            Dishes dish = dishMapper.selectById(dishId);
            if (dish == null) {
                throw new RuntimeException("菜品不存在");
            }
            
            // 构建营养信息（模拟数据，实际应该从数据库获取）
            DishDetailVO.NutritionInfoVO nutrition = new DishDetailVO.NutritionInfoVO();
            nutrition.setCalories(dish.getCalories() != null ? dish.getCalories() : 0);
            nutrition.setProtein(BigDecimal.valueOf(10.0)); // 模拟数据
            nutrition.setFat(BigDecimal.valueOf(5.0));
            nutrition.setCarbohydrate(BigDecimal.valueOf(20.0));
            nutrition.setFiber(BigDecimal.valueOf(3.0));
            
            return nutrition;
        } catch (Exception e) {
            log.error("获取菜品营养信息失败，dishId: {}", dishId, e);
            throw new RuntimeException("获取菜品营养信息失败");
        }
    }

    @Override
    public Integer getDishStock(Long dishId) {
        try {
            Dishes dish = dishMapper.selectById(dishId);
            return dish != null ? (dish.getStock() != null ? dish.getStock() : 0) : 0;
        } catch (Exception e) {
            log.error("获取菜品库存失败，dishId: {}", dishId, e);
            throw new RuntimeException("获取菜品库存失败");
        }
    }

    @Override
    public Integer getDishSales(Long dishId) {
        try {
            Dishes dish = dishMapper.selectById(dishId);
            return dish != null ? (dish.getSalesCount() != null ? dish.getSalesCount() : 0) : 0;
        } catch (Exception e) {
            log.error("获取菜品销量失败，dishId: {}", dishId, e);
            throw new RuntimeException("获取菜品销量失败");
        }
    }

    @Override
    public List<DishListVO> getUserFavoriteDishes(Long userId) {
        // 这里需要实现用户收藏菜品的查询，暂时返回空列表
        return List.of();
    }

    @Override
    public Boolean toggleDishFavorite(Long userId, Long dishId, Boolean isFavorite) {
        try {
            log.info("切换菜品收藏状态 - 用户ID: {}, 菜品ID: {}, 收藏: {}", userId, dishId, isFavorite);
            
            if (isFavorite) {
                // 添加收藏
                dishMapper.addDishToFavorites(userId, dishId);
                log.info("添加菜品收藏成功");
            } else {
                // 取消收藏
                dishMapper.removeDishFromFavorites(userId, dishId);
                log.info("取消菜品收藏成功");
            }
            
            return true;
        } catch (Exception e) {
            log.error("切换菜品收藏状态失败，userId: {}, dishId: {}, isFavorite: {}", userId, dishId, isFavorite, e);
            return false;
        }
    }

    @Override
    public Boolean reportDishIssue(Long userId, Long dishId, String issueType, String description) {
        try {
            log.info("用户举报菜品问题 - 用户ID: {}, 菜品ID: {}, 问题类型: {}, 描述: {}", 
                     userId, dishId, issueType, description);
            
            // TODO: 实际实现应该将举报信息保存到数据库
            // 这里简化为日志记录
            
            return true;
        } catch (Exception e) {
            log.error("举报菜品问题失败，userId: {}, dishId: {}", userId, dishId, e);
            return false;
        }
    }

    /**
     * 将Dishes实体转换为DishListVO
     */
    private DishListVO convertToDishListVO(Dishes dish) {
        DishListVO vo = new DishListVO();
        vo.setId(dish.getId());
    // 分类ID（普通查询时从实体带出）
    try { vo.setCategoryId(dish.getCategoryId()); } catch (Exception ignore) {}
        vo.setName(dish.getName());
        vo.setDescription(dish.getDescription());
        vo.setPrice(dish.getPrice());
        vo.setOriginalPrice(dish.getOriginalPrice());
        vo.setImage(dish.getImage());
        vo.setRating(dish.getRating());
        vo.setSalesCount(dish.getSalesCount());
        vo.setStock(dish.getStock());
        vo.setUnit(dish.getUnit());
        vo.setSpicyLevel(dish.getSpicyLevel()); // 修正方法名
        
        // 设置窗口ID和餐厅ID - 购物车功能需要
        vo.setWindowId(dish.getMainWindowId());
        vo.setRestaurantId(dish.getRestaurantId());
        
        // 设置优惠信息字符串
        if (dish.getOriginalPrice() != null && dish.getPrice().compareTo(dish.getOriginalPrice()) < 0) {
            vo.setDiscountInfo("特价优惠");
        } else {
            vo.setDiscountInfo(null);
        }
        
        // 设置是否有库存
        vo.setInStock(dish.getStock() != null && dish.getStock() > 0);
        
        return vo;
    }

    /**
     * 将Dishes实体转换为DishDetailVO
     */
    private DishDetailVO convertToDishDetailVO(Dishes dish) {
        DishDetailVO vo = new DishDetailVO();
        vo.setId(dish.getId());
        vo.setName(dish.getName());
        vo.setDescription(dish.getDescription());
        vo.setPrice(dish.getPrice());
        vo.setOriginalPrice(dish.getOriginalPrice());
        vo.setImage(dish.getImage());
        vo.setRating(dish.getRating());
        vo.setRatingCount(dish.getRatingCount());
        vo.setSalesCount(dish.getSalesCount());
        vo.setStock(dish.getStock());
        vo.setUnit(dish.getUnit());
        vo.setSpicyLevel(dish.getSpicyLevel()); // 修正方法名
        vo.setCalories(dish.getCalories());
        
        // 设置优惠信息，使用字符串字段
        if (dish.getOriginalPrice() != null && dish.getPrice().compareTo(dish.getOriginalPrice()) < 0) {
            vo.setDiscountInfo("特价优惠");
        } else {
            vo.setDiscountInfo(null);
        }
        
        // 设置营养信息
        DishDetailVO.NutritionInfoVO nutrition = new DishDetailVO.NutritionInfoVO();
        nutrition.setCalories(dish.getCalories() != null ? dish.getCalories() : 0);
        nutrition.setProtein(BigDecimal.valueOf(10.0)); // 模拟数据
        nutrition.setFat(BigDecimal.valueOf(5.0));
        nutrition.setCarbohydrate(BigDecimal.valueOf(20.0));
        nutrition.setFiber(BigDecimal.valueOf(3.0));
        vo.setNutrition(nutrition); // 使用nutrition字段
        
        return vo;
    }
}