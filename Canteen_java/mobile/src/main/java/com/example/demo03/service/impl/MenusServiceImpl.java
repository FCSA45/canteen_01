package com.example.demo03.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.entity.dish.Dishes;
import com.entity.menu.Menus;

import com.example.demo03.mapper.DishesMapper;
import com.example.demo03.mapper.MenusMapper;

import com.example.demo03.service.MenusService;

import com.example.demo03.util.UserUtil;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 菜单服务实现类
 */
@Slf4j
@Service
public class MenusServiceImpl extends ServiceImpl<MenusMapper, Menus> implements MenusService {

    @Autowired
    private DishesMapper dishesMapper;



    @Autowired
    private ObjectMapper objectMapper;

    /**
     * LocalDate转Date
     */
    private Date localDateToDate(LocalDate localDate) {
        if (localDate == null) return null;
        return Date.from(localDate.atStartOfDay(ZoneId.systemDefault()).toInstant());
    }

    /**
     * LocalDateTime转Date
     */
    private Date localDateTimeToDate(LocalDateTime localDateTime) {
        if (localDateTime == null) return null;
        return Date.from(localDateTime.atZone(ZoneId.systemDefault()).toInstant());
    }

    /**
     * Date转LocalDate
     */
    private LocalDate dateToLocalDate(Date date) {
        if (date == null) return null;
        return date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }

    /**
     * Date转LocalDateTime
     */
    private LocalDateTime dateToLocalDateTime(Date date) {
        if (date == null) return null;
        return date.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();
    }

    @Override
    public List<Map<String, Object>> getWindowMenus(Long windowId, String date, String mealType) {
        try {
            log.info("获取窗口菜单列表，窗口ID: {}, 日期: {}, 餐次: {}", windowId, date, mealType);
            
            LambdaQueryWrapper<Menus> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(Menus::getWindowId, windowId);
            
            if (date != null && !date.isEmpty()) {
                queryWrapper.eq(Menus::getDate, localDateToDate(LocalDate.parse(date)));
            }
            
            if (mealType != null && !mealType.isEmpty()) {
                queryWrapper.eq(Menus::getMealType, mealType);
            }
            
            queryWrapper.orderByDesc(Menus::getCreatedAt);
            
            List<Menus> menusList = this.list(queryWrapper);
            
            log.info("获取到 {} 个菜单", menusList.size());
            return menusList.stream().map(this::convertMenuToMap).collect(Collectors.toList());
        } catch (Exception e) {
            log.error("获取窗口菜单失败", e);
            throw new RuntimeException("获取窗口菜单失败：" + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> createMenu(Map<String, Object> menuData) {
        try {
            log.info("创建菜单，数据: {}", menuData);
            
            Menus menu = new Menus();
            
            menu.setRestaurantId(((Number) menuData.get("restaurantId")).longValue());
            menu.setWindowId(((Number) menuData.get("windowId")).longValue());
            menu.setName((String) menuData.get("name"));
            menu.setTemplateName((String) menuData.get("templateName"));
            menu.setVersion((String) menuData.getOrDefault("version", "v1.0"));
            menu.setDate(localDateToDate(LocalDate.parse((String) menuData.get("date"))));
            menu.setMealType((String) menuData.get("mealType"));
            
            // 处理菜品列表
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> dishList = (List<Map<String, Object>>) menuData.getOrDefault("dishes", new ArrayList<>());
            String dishesJson = objectMapper.writeValueAsString(dishList);
            menu.setDishes(dishesJson);
            
            // 计算统计信息
            menu.setTotalDishes(dishList.size());
            BigDecimal avgPrice = calculateAveragePrice(dishList);
            menu.setAvgPrice(avgPrice);
            
            menu.setStatus("draft");
            menu.setIsActive(false);
            menu.setDisplayOrder(0);
            
            // 使用真正的登录用户ID
            menu.setCreatedBy(UserUtil.getCurrentUserId());
            
            LocalDateTime now = LocalDateTime.now();
            menu.setCreatedAt(now);
            menu.setUpdatedAt(now);
            
            boolean success = this.save(menu);
            
            if (success) {
                Map<String, Object> result = convertMenuToMap(menu);
                result.put("message", "菜单创建成功");
                log.info("菜单创建成功，ID: {}, 创建者: {}", menu.getId(), menu.getCreatedBy());
                return result;
            } else {
                throw new RuntimeException("菜单保存失败");
            }
        } catch (Exception e) {
            log.error("创建菜单失败", e);
            throw new RuntimeException("创建菜单失败：" + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> updateMenu(Long menuId, Map<String, Object> menuData) {
        try {
            log.info("更新菜单，ID: {}, 数据: {}", menuId, menuData);
            
            Menus menu = this.getById(menuId);
            if (menu == null) {
                throw new RuntimeException("菜单不存在");
            }
            
            // 更新基本信息
            if (menuData.containsKey("name")) {
                menu.setName((String) menuData.get("name"));
            }
            if (menuData.containsKey("templateName")) {
                menu.setTemplateName((String) menuData.get("templateName"));
            }
            if (menuData.containsKey("version")) {
                menu.setVersion((String) menuData.get("version"));
            }
            if (menuData.containsKey("date")) {
                menu.setDate(localDateToDate(LocalDate.parse((String) menuData.get("date"))));
            }
            if (menuData.containsKey("mealType")) {
                menu.setMealType((String) menuData.get("mealType"));
            }
            
            // 更新菜品列表
            if (menuData.containsKey("dishes")) {
                @SuppressWarnings("unchecked")
                List<Map<String, Object>> dishList = (List<Map<String, Object>>) menuData.get("dishes");
                String dishesJson = objectMapper.writeValueAsString(dishList);
                menu.setDishes(dishesJson);
                
                // 重新计算统计信息
                menu.setTotalDishes(dishList.size());
                BigDecimal avgPrice = calculateAveragePrice(dishList);
                menu.setAvgPrice(avgPrice);
            }
            
            menu.setUpdatedAt(LocalDateTime.now());
            
            boolean success = this.updateById(menu);
            
            if (success) {
                Map<String, Object> result = convertMenuToMap(menu);
                result.put("message", "菜单更新成功");
                log.info("菜单更新成功，ID: {}", menuId);
                return result;
            } else {
                throw new RuntimeException("菜单更新失败");
            }
        } catch (Exception e) {
            log.error("更新菜单失败", e);
            throw new RuntimeException("更新菜单失败：" + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> deleteMenu(Long menuId) {
        try {
            log.info("删除菜单，ID: {}", menuId);
            
            Menus menu = this.getById(menuId);
            if (menu == null) {
                throw new RuntimeException("菜单不存在");
            }
            
            if (menu.getIsActive() != null && menu.getIsActive()) {
                throw new RuntimeException("无法删除已发布的菜单");
            }
            
            boolean success = this.removeById(menuId);
            
            Map<String, Object> result = new HashMap<>();
            if (success) {
                result.put("success", true);
                result.put("message", "菜单删除成功");
                log.info("菜单删除成功，ID: {}", menuId);
            } else {
                result.put("success", false);
                result.put("message", "菜单删除失败");
            }
            
            return result;
        } catch (Exception e) {
            log.error("删除菜单失败", e);
            throw new RuntimeException("删除菜单失败：" + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> publishMenu(Long menuId) {
        try {
            Menus menu = this.getById(menuId);
            if (menu == null) {
                throw new RuntimeException("菜单不存在");
            }
            
            // 先将同窗口、同日期、同餐次的其他菜单设为非活跃
            LambdaUpdateWrapper<Menus> updateWrapper = new LambdaUpdateWrapper<>();
            updateWrapper.eq(Menus::getWindowId, menu.getWindowId())
                        .eq(Menus::getDate, menu.getDate())
                        .eq(Menus::getMealType, menu.getMealType())
                        .ne(Menus::getId, menuId)
                        .set(Menus::getIsActive, false);
            this.update(updateWrapper);
            
            // 发布当前菜单
            menu.setStatus("published");
            menu.setIsActive(true);
            menu.setPublishedAt(LocalDateTime.now());
            menu.setUpdatedAt(LocalDateTime.now());
            
            boolean success = this.updateById(menu);
            
            Map<String, Object> result = new HashMap<>();
            if (success) {
                result.put("success", true);
                result.put("message", "菜单发布成功");
                result.put("menu", convertMenuToMap(menu));
            } else {
                result.put("success", false);
                result.put("message", "菜单发布失败");
            }
            
            return result;
        } catch (Exception e) {
            log.error("发布菜单失败", e);
            throw new RuntimeException("发布菜单失败：" + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> unpublishMenu(Long menuId) {
        try {
            Menus menu = this.getById(menuId);
            if (menu == null) {
                throw new RuntimeException("菜单不存在");
            }
            
            menu.setStatus("draft");
            menu.setIsActive(false);
            menu.setUpdatedAt(LocalDateTime.now());
            
            boolean success = this.updateById(menu);
            
            Map<String, Object> result = new HashMap<>();
            if (success) {
                result.put("success", true);
                result.put("message", "菜单已撤销发布");
                result.put("menu", convertMenuToMap(menu));
            } else {
                result.put("success", false);
                result.put("message", "撤销发布失败");
            }
            
            return result;
        } catch (Exception e) {
            log.error("撤销菜单发布失败", e);
            throw new RuntimeException("撤销菜单发布失败：" + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> duplicateMenu(Long menuId, Map<String, Object> newMenuData) {
        try {
            log.info("复制菜单，源ID: {}, 新菜单数据: {}", menuId, newMenuData);
            
            Menus sourceMenu = this.getById(menuId);
            if (sourceMenu == null) {
                throw new RuntimeException("源菜单不存在");
            }
            
            Menus newMenu = new Menus();
            
            // 复制基础信息
            newMenu.setRestaurantId(sourceMenu.getRestaurantId());
            newMenu.setWindowId(sourceMenu.getWindowId());
            newMenu.setDishes(sourceMenu.getDishes());
            newMenu.setTotalDishes(sourceMenu.getTotalDishes());
            newMenu.setAvgPrice(sourceMenu.getAvgPrice());
            newMenu.setMealType(sourceMenu.getMealType());
            
            // 设置新的信息
            newMenu.setName((String) newMenuData.get("name"));
            newMenu.setDate(localDateToDate(LocalDate.parse((String) newMenuData.get("date"))));
            newMenu.setVersion((String) newMenuData.getOrDefault("version", "v1.0"));
            newMenu.setTemplateName((String) newMenuData.get("templateName"));
            
            newMenu.setStatus("draft");
            newMenu.setIsActive(false);
            newMenu.setDisplayOrder(0);
            
            // 使用真正的登录用户ID
            newMenu.setCreatedBy(UserUtil.getCurrentUserId());
            
            LocalDateTime now = LocalDateTime.now();
            newMenu.setCreatedAt(now);
            newMenu.setUpdatedAt(now);
            
            boolean success = this.save(newMenu);
            
            if (success) {
                Map<String, Object> result = convertMenuToMap(newMenu);
                result.put("message", "菜单复制成功");
                log.info("菜单复制成功，新ID: {}, 创建者: {}", newMenu.getId(), newMenu.getCreatedBy());
                return result;
            } else {
                throw new RuntimeException("菜单复制失败");
            }
        } catch (Exception e) {
            log.error("复制菜单失败", e);
            throw new RuntimeException("复制菜单失败：" + e.getMessage());
        }
    }

    @Override
    public Map<String, Object> getMenuDetail(Long menuId) {
        try {
            Menus menu = this.getById(menuId);
            if (menu == null) {
                throw new RuntimeException("菜单不存在");
            }
            
            return convertMenuToMap(menu);
        } catch (Exception e) {
            log.error("获取菜单详情失败", e);
            throw new RuntimeException("获取菜单详情失败：" + e.getMessage());
        }
    }

    @Override
    public Map<String, Object> getActiveMenu(Long windowId, String date, String mealType) {
        try {
            LambdaQueryWrapper<Menus> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(Menus::getWindowId, windowId)
                        .eq(Menus::getDate, localDateToDate(LocalDate.parse(date)))
                        .eq(Menus::getMealType, mealType)
                        .eq(Menus::getIsActive, true)
                        .eq(Menus::getStatus, "published");
            
            Menus activeMenu = this.getOne(queryWrapper);
            
            if (activeMenu != null) {
                return convertMenuToMap(activeMenu);
            } else {
                Map<String, Object> result = new HashMap<>();
                result.put("message", "暂无活跃菜单");
                return result;
            }
        } catch (Exception e) {
            log.error("获取活跃菜单失败", e);
            throw new RuntimeException("获取活跃菜单失败：" + e.getMessage());
        }
    }

    @Override
    public List<Map<String, Object>> getAvailableDishes(Long windowId) {
        try {
            LambdaQueryWrapper<Dishes> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(Dishes::getMainWindowId, windowId)
                        .eq(Dishes::getStatus, "available")
                        .isNull(Dishes::getDeletedAt)
                        .orderByAsc(Dishes::getSort)
                        .orderByDesc(Dishes::getSalesCount);
            
            List<Dishes> dishes = dishesMapper.selectList(queryWrapper);
            
            return dishes.stream().map(this::convertDishToMap).collect(Collectors.toList());
        } catch (Exception e) {
            log.error("获取可用菜品失败", e);
            throw new RuntimeException("获取可用菜品失败：" + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> updateMenuDishes(Long menuId, List<Map<String, Object>> dishes) {
        try {
            Menus menu = this.getById(menuId);
            if (menu == null) {
                throw new RuntimeException("菜单不存在");
            }
            
            String dishesJson = objectMapper.writeValueAsString(dishes);
            menu.setDishes(dishesJson);
            
            // 重新计算统计信息
            menu.setTotalDishes(dishes.size());
            BigDecimal avgPrice = calculateAveragePrice(dishes);
            menu.setAvgPrice(avgPrice);
            
            menu.setUpdatedAt(LocalDateTime.now());
            
            boolean success = this.updateById(menu);
            
            Map<String, Object> result = new HashMap<>();
            if (success) {
                result.put("success", true);
                result.put("message", "菜单菜品更新成功");
                result.put("menu", convertMenuToMap(menu));
            } else {
                result.put("success", false);
                result.put("message", "菜单菜品更新失败");
            }
            
            return result;
        } catch (Exception e) {
            log.error("更新菜单菜品失败", e);
            throw new RuntimeException("更新菜单菜品失败：" + e.getMessage());
        }
    }

    @Override
    public Map<String, Object> getMenuStatistics(Long menuId) {
        try {
            Menus menu = this.getById(menuId);
            if (menu == null) {
                throw new RuntimeException("菜单不存在");
            }
            
            Map<String, Object> statistics = new HashMap<>();
            statistics.put("total_dishes", menu.getTotalDishes());
            statistics.put("avg_price", menu.getAvgPrice());
            statistics.put("status", menu.getStatus());
            statistics.put("is_active", menu.getIsActive());
            statistics.put("created_at", menu.getCreatedAt());
            statistics.put("updated_at", menu.getUpdatedAt());
            
            // TODO: 从订单表统计真实销售数据
            statistics.put("total_orders", 0);
            statistics.put("total_revenue", 0);
            
            return statistics;
        } catch (Exception e) {
            log.error("获取菜单统计失败", e);
            throw new RuntimeException("获取菜单统计失败：" + e.getMessage());
        }
    }

    // 批量更新菜单菜品属性
    public Map<String, Object> batchUpdateMenuDishProperties(Long menuId, Map<String, Object> request) {
        try {
            Menus menu = this.getById(menuId);
            if (menu == null) {
                throw new RuntimeException("菜单不存在");
            }

            @SuppressWarnings("unchecked")
            List<Map<String, Object>> dishUpdates = (List<Map<String, Object>>) request.get("dishes");
            
            if (dishUpdates == null || dishUpdates.isEmpty()) {
                throw new RuntimeException("更新数据不能为空");
            }

            // 获取当前菜单的菜品列表
            String currentDishesJson = menu.getDishes();
            List<Map<String, Object>> currentDishes;
            if (currentDishesJson != null && !currentDishesJson.isEmpty()) {
                currentDishes = objectMapper.readValue(currentDishesJson, 
                    new TypeReference<List<Map<String, Object>>>() {});
            } else {
                currentDishes = new ArrayList<>();
            }

            // 更新菜品属性
            for (Map<String, Object> update : dishUpdates) {
                Long dishId = Long.valueOf(update.get("id").toString());
                
                // 查找对应的菜品并更新
                for (Map<String, Object> dish : currentDishes) {
                    if (dishId.equals(Long.valueOf(dish.get("id").toString()))) {
                        if (update.containsKey("price")) {
                            dish.put("price", update.get("price"));
                        }
                        if (update.containsKey("stock")) {
                            dish.put("stock", update.get("stock"));
                        }
                        if (update.containsKey("is_available")) {
                            dish.put("is_available", update.get("is_available"));
                        }
                        if (update.containsKey("sort")) {
                            dish.put("sort", update.get("sort"));
                        }
                        break;
                    }
                }
            }

            // 更新菜单
            String updatedDishesJson = objectMapper.writeValueAsString(currentDishes);
            menu.setDishes(updatedDishesJson);
            
            // 重新计算统计信息
            menu.setTotalDishes(currentDishes.size());
            BigDecimal avgPrice = calculateAveragePrice(currentDishes);
            menu.setAvgPrice(avgPrice);
            
            menu.setUpdatedAt(LocalDateTime.now());
            
            boolean success = this.updateById(menu);
            
            Map<String, Object> result = new HashMap<>();
            if (success) {
                result.put("success", true);
                result.put("message", "批量更新成功");
                result.put("updated_count", dishUpdates.size());
            } else {
                result.put("success", false);
                result.put("message", "批量更新失败");
            }
            
            return result;
        } catch (Exception e) {
            log.error("批量更新菜单菜品属性失败", e);
            throw new RuntimeException("批量更新菜单菜品属性失败：" + e.getMessage());
        }
    }

    // 获取菜单模板列表
    public List<Map<String, Object>> getMenuTemplates(Long windowId, String mealType) {
        try {
            LambdaQueryWrapper<Menus> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.isNotNull(Menus::getTemplateName)
                       .ne(Menus::getTemplateName, "");
            
            if (windowId != null) {
                queryWrapper.eq(Menus::getWindowId, windowId);
            }
            if (mealType != null && !mealType.isEmpty()) {
                queryWrapper.eq(Menus::getMealType, mealType);
            }
            
            queryWrapper.orderByDesc(Menus::getCreatedAt);
            
            List<Menus> templates = this.list(queryWrapper);
            
            return templates.stream().map(template -> {
                Map<String, Object> templateMap = new HashMap<>();
                templateMap.put("id", template.getId());
                templateMap.put("name", template.getTemplateName());
                templateMap.put("meal_type", template.getMealType());
                templateMap.put("total_dishes", template.getTotalDishes());
                templateMap.put("avg_price", template.getAvgPrice());
                templateMap.put("created_at", template.getCreatedAt());
                return templateMap;
            }).collect(Collectors.toList());
        } catch (Exception e) {
            log.error("获取菜单模板失败", e);
            throw new RuntimeException("获取菜单模板失败：" + e.getMessage());
        }
    }

    // 基于模板创建菜单
    public Map<String, Object> createMenuFromTemplate(Long templateId, Map<String, Object> menuData) {
        try {
            Menus template = this.getById(templateId);
            if (template == null) {
                throw new RuntimeException("模板不存在");
            }

            Menus newMenu = new Menus();
            newMenu.setRestaurantId(template.getRestaurantId());
            newMenu.setWindowId(Long.valueOf(menuData.get("windowId").toString()));
            newMenu.setName((String) menuData.get("name"));
            newMenu.setTemplateName(template.getTemplateName());
            newMenu.setVersion((String) menuData.getOrDefault("version", "v1.0"));
            newMenu.setDate(localDateToDate(LocalDate.parse((String) menuData.get("date"))));
            newMenu.setMealType((String) menuData.get("mealType"));
            
            // 复制菜品列表
            newMenu.setDishes(template.getDishes());
            newMenu.setTotalDishes(template.getTotalDishes());
            newMenu.setAvgPrice(template.getAvgPrice());
            
            newMenu.setStatus("draft");
            newMenu.setIsActive(false);
            newMenu.setDisplayOrder(0);
            newMenu.setCreatedBy(UserUtil.getCurrentUserId());
            
            LocalDateTime now = LocalDateTime.now();
            newMenu.setCreatedAt(now);
            newMenu.setUpdatedAt(now);
            
            boolean success = this.save(newMenu);
            if (success) {
                Map<String, Object> result = convertMenuToMap(newMenu);
                result.put("message", "基于模板创建菜单成功");
                return result;
            } else {
                throw new RuntimeException("创建菜单失败");
            }
        } catch (Exception e) {
            log.error("基于模板创建菜单失败", e);
            throw new RuntimeException("基于模板创建菜单失败：" + e.getMessage());
        }
    }

    // 保存菜单为模板
    public Map<String, Object> saveMenuAsTemplate(Long menuId, Map<String, Object> templateData) {
        try {
            Menus menu = this.getById(menuId);
            if (menu == null) {
                throw new RuntimeException("菜单不存在");
            }

            String templateName = (String) templateData.get("name");
            if (templateName == null || templateName.trim().isEmpty()) {
                throw new RuntimeException("模板名称不能为空");
            }

            // 检查模板名称是否已存在
            LambdaQueryWrapper<Menus> checkWrapper = new LambdaQueryWrapper<>();
            checkWrapper.eq(Menus::getTemplateName, templateName)
                       .eq(Menus::getWindowId, menu.getWindowId())
                       .eq(Menus::getMealType, menu.getMealType());
            long count = this.count(checkWrapper);
            if (count > 0) {
                throw new RuntimeException("模板名称已存在");
            }

            // 更新菜单的模板名称
            menu.setTemplateName(templateName);
            menu.setUpdatedAt(LocalDateTime.now());
            
            boolean success = this.updateById(menu);
            
            Map<String, Object> result = new HashMap<>();
            if (success) {
                result.put("success", true);
                result.put("message", "保存模板成功");
                result.put("template_id", menuId);
                result.put("template_name", templateName);
            } else {
                result.put("success", false);
                result.put("message", "保存模板失败");
            }
            
            return result;
        } catch (Exception e) {
            log.error("保存菜单模板失败", e);
            throw new RuntimeException("保存菜单模板失败：" + e.getMessage());
        }
    }

    // 快速上架菜单（替换当前活跃菜单）
    public Map<String, Object> quickPublishMenu(Long menuId) {
        try {
            Menus menu = this.getById(menuId);
            if (menu == null) {
                throw new RuntimeException("菜单不存在");
            }

            // 先下架同一窗口同一餐时的其他活跃菜单
            LambdaUpdateWrapper<Menus> updateWrapper = new LambdaUpdateWrapper<>();
            updateWrapper.eq(Menus::getWindowId, menu.getWindowId())
                        .eq(Menus::getDate, menu.getDate())
                        .eq(Menus::getMealType, menu.getMealType())
                        .eq(Menus::getIsActive, true)
                        .set(Menus::getIsActive, false)
                        .set(Menus::getUpdatedAt, LocalDateTime.now());
            this.update(updateWrapper);

            // 上架当前菜单
            menu.setIsActive(true);
            menu.setStatus("published");
            menu.setUpdatedAt(LocalDateTime.now());
            
            boolean success = this.updateById(menu);
            
            Map<String, Object> result = new HashMap<>();
            if (success) {
                result.put("success", true);
                result.put("message", "菜单快速上架成功");
                result.put("menu", convertMenuToMap(menu));
            } else {
                result.put("success", false);
                result.put("message", "菜单快速上架失败");
            }
            
            return result;
        } catch (Exception e) {
            log.error("菜单快速上架失败", e);
            throw new RuntimeException("菜单快速上架失败：" + e.getMessage());
        }
    }

    /**
     * 将菜单实体转换为Map
     */
    private Map<String, Object> convertMenuToMap(Menus menu) {
        Map<String, Object> result = new HashMap<>();
        result.put("id", menu.getId());
        result.put("restaurantId", menu.getRestaurantId());
        result.put("windowId", menu.getWindowId());
        result.put("name", menu.getName());
        result.put("templateName", menu.getTemplateName());
        result.put("version", menu.getVersion());
        result.put("date", dateToLocalDate(menu.getDate()).toString());
        result.put("mealType", menu.getMealType());
        result.put("totalDishes", menu.getTotalDishes());
        result.put("avgPrice", menu.getAvgPrice());
        result.put("status", menu.getStatus());
        result.put("isActive", menu.getIsActive());
        result.put("displayOrder", menu.getDisplayOrder());
        result.put("publishedAt", menu.getPublishedAt());
        result.put("createdAt", menu.getCreatedAt());
        result.put("updatedAt", menu.getUpdatedAt());
        
        // 解析菜品列表
        try {
            TypeReference<List<Map<String, Object>>> typeRef = new TypeReference<List<Map<String, Object>>>() {};
            List<Map<String, Object>> dishList = objectMapper.readValue(menu.getDishes(), typeRef);
            result.put("dishes", dishList);
        } catch (JsonProcessingException e) {
            log.warn("解析菜单菜品列表失败", e);
            result.put("dishes", new ArrayList<>());
        }
        
        return result;
    }

    /**
     * 将菜品实体转换为Map
     */
    private Map<String, Object> convertDishToMap(Dishes dish) {
        Map<String, Object> result = new HashMap<>();
        result.put("id", dish.getId());
        result.put("name", dish.getName());
        result.put("code", dish.getCode());
        result.put("description", dish.getDescription());
        result.put("price", dish.getPrice());
        result.put("originalPrice", dish.getOriginalPrice());
        result.put("costPrice", dish.getCostPrice());
        result.put("image", dish.getImage());
        result.put("categoryId", dish.getCategoryId());
        result.put("windowId", dish.getMainWindowId());
        result.put("restaurantId", dish.getRestaurantId());
        result.put("unit", dish.getUnit());
        result.put("rating", dish.getRating());
        result.put("ratingCount", dish.getRatingCount());
        result.put("salesCount", dish.getSalesCount());
        result.put("stock", dish.getStock());
        result.put("dailyStock", dish.getDailyStock());
        result.put("warningStock", dish.getWarningStock());
        result.put("status", dish.getStatus());
        result.put("isRecommended", dish.getIsRecommended());
        result.put("isNew", dish.getIsNew());
        result.put("isHot", dish.getIsHot());
        result.put("isSpicy", dish.getIsSpicy());
        result.put("spicyLevel", dish.getSpicyLevel());
        result.put("sort", dish.getSort());
        
        return result;
    }

    /**
     * 计算菜品列表的平均价格
     */
    private BigDecimal calculateAveragePrice(List<Map<String, Object>> dishes) {
        if (dishes == null || dishes.isEmpty()) {
            return BigDecimal.ZERO;
        }
        
        BigDecimal totalPrice = dishes.stream()
            .map(dish -> {
                Object price = dish.get("price");
                if (price instanceof Number) {
                    return new BigDecimal(price.toString());
                }
                return BigDecimal.ZERO;
            })
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        return totalPrice.divide(new BigDecimal(dishes.size()), 2, RoundingMode.HALF_UP);
    }

    /**
     * 获取价格区间
     */
    private String getPriceRange(Number price) {
        if (price == null) {
            return "未知";
        }
        
        double p = price.doubleValue();
        if (p < 10) {
            return "10元以下";
        } else if (p < 20) {
            return "10-20元";
        } else if (p < 30) {
            return "20-30元";
        } else {
            return "30元以上";
        }
    }
} 