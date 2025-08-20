package com.example.demo01.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.demo01.entity.MenuDishes;
import com.example.demo01.mapper.MenuDishesMapper;
import com.example.demo01.service.MenuDishesService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.result.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 菜单菜品关联表 Service实现类
 */
@Slf4j
@Service
public class MenuDishesServiceImpl extends ServiceImpl<MenuDishesMapper, MenuDishes> implements MenuDishesService {

    @Override
    public Result<List<Map<String, Object>>> getMenuDishes(Long menuId) {
        try {
            if (menuId == null) {
                return Result.error("菜单ID不能为空");
            }

            List<Map<String, Object>> dishes = baseMapper.getMenuDishesWithDetails(menuId);
            return Result.success(dishes, "获取菜单菜品成功");

        } catch (Exception e) {
            log.error("获取菜单菜品失败: menuId={}", menuId, e);
            return Result.error("获取菜单菜品失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<?> addDishToMenu(Long menuId, Long dishId, BigDecimal menuPrice, Integer sortOrder) {
        try {
            if (menuId == null || dishId == null) {
                return Result.error("菜单ID和菜品ID不能为空");
            }

            // 检查是否已存在
            QueryWrapper<MenuDishes> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("menu_id", menuId).eq("dish_id", dishId);
            MenuDishes existing = this.getOne(queryWrapper);
            
            if (existing != null) {
                return Result.error("菜品已存在于菜单中");
            }

            // 如果没有指定排序，使用最大排序+1
            if (sortOrder == null) {
                QueryWrapper<MenuDishes> maxSortQuery = new QueryWrapper<>();
                maxSortQuery.eq("menu_id", menuId).orderByDesc("sort_order").last("LIMIT 1");
                MenuDishes maxSortDish = this.getOne(maxSortQuery);
                sortOrder = maxSortDish != null ? maxSortDish.getSortOrder() + 1 : 1;
            }

            // 创建菜单菜品关联
            MenuDishes menuDish = new MenuDishes()
                    .setMenuId(menuId)
                    .setDishId(dishId)
                    .setMenuPrice(menuPrice)
                    .setSortOrder(sortOrder)
                    .setDishStatus("available")
                    .setCreatedAt(LocalDateTime.now())
                    .setUpdatedAt(LocalDateTime.now());

            boolean success = this.save(menuDish);
            if (success) {
                log.info("添加菜品到菜单成功: menuId={}, dishId={}", menuId, dishId);
                return Result.success("添加菜品成功");
            } else {
                return Result.error("添加菜品失败");
            }

        } catch (Exception e) {
            log.error("添加菜品到菜单失败: menuId={}, dishId={}", menuId, dishId, e);
            return Result.error("添加菜品失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<?> removeDishFromMenu(Long menuId, Long dishId) {
        try {
            if (menuId == null || dishId == null) {
                return Result.error("菜单ID和菜品ID不能为空");
            }

            QueryWrapper<MenuDishes> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("menu_id", menuId).eq("dish_id", dishId);
            
            boolean success = this.remove(queryWrapper);
            if (success) {
                log.info("从菜单移除菜品成功: menuId={}, dishId={}", menuId, dishId);
                return Result.success("移除菜品成功");
            } else {
                return Result.error("菜品不存在于菜单中");
            }

        } catch (Exception e) {
            log.error("从菜单移除菜品失败: menuId={}, dishId={}", menuId, dishId, e);
            return Result.error("移除菜品失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<?> batchAddDishesToMenu(Long menuId, List<Map<String, Object>> dishData) {
        try {
            if (menuId == null || dishData == null || dishData.isEmpty()) {
                return Result.error("参数不能为空");
            }

            List<MenuDishes> menuDishesList = new ArrayList<>();
            int sortOrder = 1;

            for (Map<String, Object> dish : dishData) {
                Long dishId = Long.valueOf(dish.get("dishId").toString());
                BigDecimal menuPrice = dish.get("menuPrice") != null ? 
                    new BigDecimal(dish.get("menuPrice").toString()) : null;
                String notes = (String) dish.get("notes");

                MenuDishes menuDish = new MenuDishes()
                        .setMenuId(menuId)
                        .setDishId(dishId)
                        .setMenuPrice(menuPrice)
                        .setSortOrder(sortOrder++)
                        .setDishStatus("available")
                        .setNotes(notes)
                        .setCreatedAt(LocalDateTime.now())
                        .setUpdatedAt(LocalDateTime.now());

                menuDishesList.add(menuDish);
            }

            // 先清空现有菜品
            baseMapper.deleteByMenuId(menuId);

            // 批量插入新菜品
            int insertCount = baseMapper.batchInsert(menuDishesList);
            
            log.info("批量添加菜品到菜单成功: menuId={}, 添加数量={}", menuId, insertCount);
            return Result.success("批量添加菜品成功，共添加" + insertCount + "个菜品");

        } catch (Exception e) {
            log.error("批量添加菜品到菜单失败: menuId={}", menuId, e);
            return Result.error("批量添加菜品失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<?> updateMenuDish(Long menuId, Long dishId, Map<String, Object> updateData) {
        try {
            if (menuId == null || dishId == null || updateData == null) {
                return Result.error("参数不能为空");
            }

            QueryWrapper<MenuDishes> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("menu_id", menuId).eq("dish_id", dishId);
            MenuDishes menuDish = this.getOne(queryWrapper);

            if (menuDish == null) {
                return Result.error("菜单中不存在该菜品");
            }

            // 更新字段
            if (updateData.containsKey("menuPrice")) {
                Object priceObj = updateData.get("menuPrice");
                menuDish.setMenuPrice(priceObj != null ? new BigDecimal(priceObj.toString()) : null);
            }
            if (updateData.containsKey("sortOrder")) {
                menuDish.setSortOrder((Integer) updateData.get("sortOrder"));
            }
            if (updateData.containsKey("dishStatus")) {
                menuDish.setDishStatus((String) updateData.get("dishStatus"));
            }
            if (updateData.containsKey("notes")) {
                menuDish.setNotes((String) updateData.get("notes"));
            }

            menuDish.setUpdatedAt(LocalDateTime.now());

            boolean success = this.updateById(menuDish);
            if (success) {
                log.info("更新菜单菜品成功: menuId={}, dishId={}", menuId, dishId);
                return Result.success("更新菜品信息成功");
            } else {
                return Result.error("更新菜品信息失败");
            }

        } catch (Exception e) {
            log.error("更新菜单菜品失败: menuId={}, dishId={}", menuId, dishId, e);
            return Result.error("更新菜品信息失败: " + e.getMessage());
        }
    }

    @Override
    public Result<List<Map<String, Object>>> getWindowMenuDishes(Long windowId, String date, String mealType) {
        try {
            if (windowId == null || date == null || mealType == null) {
                return Result.error("参数不能为空");
            }

            List<Map<String, Object>> dishes = baseMapper.getWindowMenuDishes(windowId, date, mealType);
            return Result.success(dishes, "获取窗口菜单菜品成功");

        } catch (Exception e) {
            log.error("获取窗口菜单菜品失败: windowId={}, date={}, mealType={}", windowId, date, mealType, e);
            return Result.error("获取窗口菜单菜品失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<?> clearMenuDishes(Long menuId) {
        try {
            if (menuId == null) {
                return Result.error("菜单ID不能为空");
            }

            int deleteCount = baseMapper.deleteByMenuId(menuId);
            log.info("清空菜单菜品成功: menuId={}, 删除数量={}", menuId, deleteCount);
            return Result.success("清空菜单菜品成功，共删除" + deleteCount + "个菜品");

        } catch (Exception e) {
            log.error("清空菜单菜品失败: menuId={}", menuId, e);
            return Result.error("清空菜单菜品失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<?> copyMenuDishes(Long sourceMenuId, Long targetMenuId) {
        try {
            if (sourceMenuId == null || targetMenuId == null) {
                return Result.error("源菜单ID和目标菜单ID不能为空");
            }

            // 获取源菜单的菜品
            QueryWrapper<MenuDishes> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("menu_id", sourceMenuId).orderByAsc("sort_order");
            List<MenuDishes> sourceDishes = this.list(queryWrapper);

            if (sourceDishes.isEmpty()) {
                return Result.error("源菜单没有菜品");
            }

            // 先清空目标菜单
            baseMapper.deleteByMenuId(targetMenuId);

            // 复制菜品到目标菜单
            List<MenuDishes> targetDishes = new ArrayList<>();
            for (MenuDishes sourceDish : sourceDishes) {
                MenuDishes targetDish = new MenuDishes()
                        .setMenuId(targetMenuId)
                        .setDishId(sourceDish.getDishId())
                        .setMenuPrice(sourceDish.getMenuPrice())
                        .setSortOrder(sourceDish.getSortOrder())
                        .setDishStatus(sourceDish.getDishStatus())
                        .setNotes(sourceDish.getNotes())
                        .setCreatedAt(LocalDateTime.now())
                        .setUpdatedAt(LocalDateTime.now());
                
                targetDishes.add(targetDish);
            }

            int insertCount = baseMapper.batchInsert(targetDishes);
            log.info("复制菜单菜品成功: sourceMenuId={}, targetMenuId={}, 复制数量={}", 
                    sourceMenuId, targetMenuId, insertCount);
            
            return Result.success("复制菜单菜品成功，共复制" + insertCount + "个菜品");

        } catch (Exception e) {
            log.error("复制菜单菜品失败: sourceMenuId={}, targetMenuId={}", sourceMenuId, targetMenuId, e);
            return Result.error("复制菜单菜品失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<?> updateDishesSort(Long menuId, List<Map<String, Object>> dishSortData) {
        try {
            if (menuId == null || dishSortData == null || dishSortData.isEmpty()) {
                return Result.error("参数不能为空");
            }

            for (Map<String, Object> sortData : dishSortData) {
                Long dishId = Long.valueOf(sortData.get("dishId").toString());
                Integer sortOrder = (Integer) sortData.get("sortOrder");

                QueryWrapper<MenuDishes> queryWrapper = new QueryWrapper<>();
                queryWrapper.eq("menu_id", menuId).eq("dish_id", dishId);
                
                MenuDishes menuDish = this.getOne(queryWrapper);
                if (menuDish != null) {
                    menuDish.setSortOrder(sortOrder).setUpdatedAt(LocalDateTime.now());
                    this.updateById(menuDish);
                }
            }

            log.info("更新菜单菜品排序成功: menuId={}", menuId);
            return Result.success("更新菜品排序成功");

        } catch (Exception e) {
            log.error("更新菜单菜品排序失败: menuId={}", menuId, e);
            return Result.error("更新菜品排序失败: " + e.getMessage());
        }
    }

    @Override
    public Result<Map<String, Object>> getMenuStatistics(Long menuId) {
        try {
            if (menuId == null) {
                return Result.error("菜单ID不能为空");
            }

            // 获取统计信息
            QueryWrapper<MenuDishes> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("menu_id", menuId).eq("dish_status", "available");
            
            List<MenuDishes> menuDishes = this.list(queryWrapper);
            
            Map<String, Object> statistics = new HashMap<>();
            statistics.put("totalDishes", menuDishes.size());
            
            if (!menuDishes.isEmpty()) {
                // 这里需要关联查询获取价格信息，简化处理
                List<Map<String, Object>> dishDetails = baseMapper.getMenuDishesWithDetails(menuId);
                
                double totalPrice = 0;
                double minPrice = Double.MAX_VALUE;
                double maxPrice = Double.MIN_VALUE;
                
                for (Map<String, Object> dish : dishDetails) {
                    BigDecimal price = (BigDecimal) dish.get("effective_price");
                    if (price != null) {
                        double priceValue = price.doubleValue();
                        totalPrice += priceValue;
                        minPrice = Math.min(minPrice, priceValue);
                        maxPrice = Math.max(maxPrice, priceValue);
                    }
                }
                
                statistics.put("avgPrice", dishDetails.size() > 0 ? totalPrice / dishDetails.size() : 0);
                statistics.put("minPrice", minPrice == Double.MAX_VALUE ? 0 : minPrice);
                statistics.put("maxPrice", maxPrice == Double.MIN_VALUE ? 0 : maxPrice);
            } else {
                statistics.put("avgPrice", 0);
                statistics.put("minPrice", 0);
                statistics.put("maxPrice", 0);
            }

            return Result.success(statistics, "获取菜单统计信息成功");

        } catch (Exception e) {
            log.error("获取菜单统计信息失败: menuId={}", menuId, e);
            return Result.error("获取菜单统计信息失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<?> migrateFromJson(Long menuId, String dishesJson) {
        try {
            if (menuId == null || dishesJson == null || dishesJson.trim().isEmpty()) {
                return Result.error("参数不能为空");
            }

            // 解析JSON数据
            ObjectMapper objectMapper = new ObjectMapper();
            TypeReference<List<Map<String, Object>>> typeRef = new TypeReference<List<Map<String, Object>>>() {};
            List<Map<String, Object>> dishesData = objectMapper.readValue(dishesJson, typeRef);

            if (dishesData.isEmpty()) {
                return Result.success("JSON数据为空，无需迁移");
            }

            // 先清空现有数据
            baseMapper.deleteByMenuId(menuId);

            // 转换并插入数据
            List<MenuDishes> menuDishesList = new ArrayList<>();
            int sortOrder = 1;

            for (Map<String, Object> dish : dishesData) {
                Long dishId = Long.valueOf(dish.get("id").toString());
                BigDecimal menuPrice = dish.get("price") != null ? 
                    new BigDecimal(dish.get("price").toString()) : null;

                MenuDishes menuDish = new MenuDishes()
                        .setMenuId(menuId)
                        .setDishId(dishId)
                        .setMenuPrice(menuPrice)
                        .setSortOrder(sortOrder++)
                        .setDishStatus("available")
                        .setCreatedAt(LocalDateTime.now())
                        .setUpdatedAt(LocalDateTime.now());

                menuDishesList.add(menuDish);
            }

            int insertCount = baseMapper.batchInsert(menuDishesList);
            log.info("从JSON迁移菜单菜品成功: menuId={}, 迁移数量={}", menuId, insertCount);
            
            return Result.success("从JSON迁移菜品成功，共迁移" + insertCount + "个菜品");

        } catch (Exception e) {
            log.error("从JSON迁移菜单菜品失败: menuId={}", menuId, e);
            return Result.error("从JSON迁移菜品失败: " + e.getMessage());
        }
    }
}
