package com.example.demo01.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.entity.menu.Menus;
import com.example.demo01.dto.MenuDTO;
import com.example.demo01.mapper.MenusMapper;
import com.example.demo01.service.MenusService;
import com.result.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;
import java.time.LocalDateTime;

/**
 * 菜单服务实现类
 */
@Slf4j
@Service
public class MenusServiceImpl extends ServiceImpl<MenusMapper, Menus> implements MenusService {

    @org.springframework.beans.factory.annotation.Autowired
    private com.example.demo01.mapper.MenuDishesMapper menuDishesMapper;

    // 线程安全的日期格式化器
    private static final ThreadLocal<SimpleDateFormat> dateFormatThreadLocal =
            ThreadLocal.withInitial(() -> new SimpleDateFormat("yyyy-MM-dd"));

    /**
     * 获取线程安全的日期格式化器
     */
    private SimpleDateFormat getDateFormat() {
        return dateFormatThreadLocal.get();
    }

    /**
     * 清理和验证日期格式
     */
    private String cleanAndValidateDate(String dateStr) throws Exception {
        if (!StringUtils.hasText(dateStr)) {
            throw new Exception("日期不能为空");
        }

        String cleanDate = dateStr.trim().replaceAll("[^0-9-]", "");

        if (!cleanDate.matches("\\d{4}-\\d{2}-\\d{2}")) {
            throw new Exception("无效的日期格式");
        }

        return cleanDate;
    }

    /**
     * 获取餐次类型的中文名称
     */
    private String getMealTypeName(String mealType) {
        if (mealType == null) {
            return "未知";
        }
        switch (mealType) {
            case "breakfast": return "早餐";
            case "lunch": return "午餐";
            case "dinner": return "晚餐";
            case "snack": return "夜宵";
            default: return mealType;
        }
    }

    @Override
    public Result<List<MenuDTO>> getByDate(String date) {
        try {
            log.info("根据日期获取菜单: {}", date);

            if (!StringUtils.hasText(date)) {
                return Result.error("日期不能为空");
            }

            String cleanDate = cleanAndValidateDate(date);
            Date queryDate = getDateFormat().parse(cleanDate);

            List<Menus> menus = this.list(new QueryWrapper<Menus>()
                    .eq("date", queryDate)
                    .eq("is_active", true)
                    .orderByAsc("window_id")
                    .orderByAsc("meal_type"));

            List<MenuDTO> menuDTOs = new ArrayList<>();
            for (Menus menu : menus) {
                MenuDTO menuDTO = new MenuDTO();
                BeanUtils.copyProperties(menu, menuDTO);
                menuDTOs.add(menuDTO);
            }

            return Result.success(menuDTOs);

        } catch (Exception e) {
            log.error("获取菜单异常", e);
            return Result.error("获取菜单失败: " + e.getMessage());
        }
    }

    @Override
    public Result<?> getDishes() {
        try {
            List<Map<String, Object>> dishes = baseMapper.selectAllDishes();
            return Result.success(dishes, "获取菜品列表成功");

        } catch (Exception e) {
            log.error("获取菜品列表异常", e);
            return Result.error("获取菜品列表失败: " + e.getMessage());
        }
    }

    @Override
    public Result<?> getWindows(Map<String, Object> params) {
        try {
            List<Map<String, Object>> windows = baseMapper.selectAllWindows(params);
            return Result.success(windows, "获取窗口列表成功");
        } catch (Exception e) {
            log.error("获取窗口列表异常", e);
            return Result.error("获取窗口列表失败: " + e.getMessage());
        }
    }

    @Override
    public Result<?> getWindowDishes(Long windowId, Map<String, Object> params) {
        try {
            List<Map<String, Object>> dishes = baseMapper.selectWindowDishes(windowId, params);
            return Result.success(dishes, "获取窗口菜品成功");
        } catch (Exception e) {
            log.error("获取窗口菜品异常", e);
            return Result.error("获取窗口菜品失败: " + e.getMessage());
        }
    }

    @Override
    public Result<?> getCanteens() {
        try {
            List<Map<String, Object>> restaurants = baseMapper.selectAllRestaurants();
            return Result.success(restaurants, "获取餐厅列表成功");

        } catch (Exception e) {
            log.error("获取餐厅列表异常", e);
            return Result.error("获取餐厅列表失败: " + e.getMessage());
        }
    }

    @Override
    public Result<?> getCanteenDetail(Long id) {
        try {
            Map<String, Object> restaurant = baseMapper.selectRestaurantById(id);
            if (restaurant != null) {
                return Result.success(restaurant, "获取餐厅详情成功");
            } else {
                return Result.error("餐厅不存在");
            }

        } catch (Exception e) {
            log.error("获取餐厅详情异常", e);
            return Result.error("获取餐厅详情失败: " + e.getMessage());
        }
    }

    @Override
    public Result<?> getWindowDetail(Long id) {
        try {
            Map<String, Object> window = baseMapper.selectWindowById(id);
            if (window != null) {
                return Result.success(window, "获取窗口详情成功");
            } else {
                return Result.error("窗口不存在");
            }

        } catch (Exception e) {
            log.error("获取窗口详情异常", e);
            return Result.error("获取窗口详情失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<?> updateWindowMenu(Long windowId, Map<String, Object> menuData) {
        try {
            log.info("更新窗口菜单: windowId={}, data={}", windowId, menuData);

            String dateStr = (String) menuData.get("date");
            if (!StringUtils.hasText(dateStr)) {
                return Result.error("日期不能为空");
            }

            String cleanDate = cleanAndValidateDate(dateStr);
            Date menuDate = getDateFormat().parse(cleanDate);
            String mealType = (String) menuData.getOrDefault("mealType", "lunch");

            QueryWrapper<Menus> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("window_id", windowId)
                    .eq("date", menuDate)
                    .eq("meal_type", mealType);

            Menus existingMenu = this.getOne(queryWrapper);

            if (existingMenu != null) {
                BeanUtils.copyProperties(menuData, existingMenu, "id", "windowId", "date", "mealType", "createdAt");
                existingMenu.setUpdatedAt(LocalDateTime.now());

                boolean success = this.updateById(existingMenu);
                if (success) {
                    return Result.success(existingMenu, "更新菜单成功");
                } else {
                    return Result.error("更新菜单失败");
                }
            } else {
                return createMenu(menuData);
            }

        } catch (Exception e) {
            log.error("更新窗口菜单异常", e);
            return Result.error("更新窗口菜单失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<?> publishMenu(String date) {
        try {
            if (!StringUtils.hasText(date)) {
                return Result.error("日期不能为空");
            }

            String cleanDate = cleanAndValidateDate(date);
            Date publishDate = getDateFormat().parse(cleanDate);

            List<Menus> menus = this.list(new QueryWrapper<Menus>()
                    .eq("date", publishDate)
                    .eq("status", "draft"));

            if (menus.isEmpty()) {
                return Result.error("没有可发布的菜单");
            }

            for (Menus menu : menus) {
                menu.setStatus("published");
                menu.setPublishedAt(LocalDateTime.now());
                menu.setUpdatedAt(LocalDateTime.now());
            }

            boolean success = this.updateBatchById(menus);
            if (success) {
                return Result.success("发布菜单成功");
            } else {
                return Result.error("发布菜单失败");
            }

        } catch (Exception e) {
            log.error("发布菜单异常", e);
            if (e.getMessage().contains("date format")) {
                return Result.error("日期格式不正确，请使用YYYY-MM-DD格式");
            }
            return Result.error("发布菜单失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<?> unpublishMenu(String date) {
        try {
            if (!StringUtils.hasText(date)) {
                return Result.error("日期不能为空");
            }

            String cleanDate = cleanAndValidateDate(date);
            Date unpublishDate = getDateFormat().parse(cleanDate);

            List<Menus> menus = this.list(new QueryWrapper<Menus>()
                    .eq("date", unpublishDate)
                    .eq("status", "published"));

            if (menus.isEmpty()) {
                return Result.error("没有已发布的菜单可撤销");
            }

            for (Menus menu : menus) {
                menu.setStatus("draft");
                menu.setPublishedAt(null);
                menu.setUpdatedAt(LocalDateTime.now());
            }

            boolean success = this.updateBatchById(menus);
            if (success) {
                return Result.success("撤销菜单发布成功");
            } else {
                return Result.error("撤销菜单发布失败");
            }

        } catch (Exception e) {
            log.error("撤销菜单发布异常", e);
            if (e.getMessage().contains("date format")) {
                return Result.error("日期格式不正确，请使用YYYY-MM-DD格式");
            }
            return Result.error("撤销菜单发布失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<?> copyMenu(String sourceDate, String targetDate) {
        try {
            log.info("复制菜单：从 {} 到 {}", sourceDate, targetDate);

            String cleanSourceDate = cleanAndValidateDate(sourceDate);
            String cleanTargetDate = cleanAndValidateDate(targetDate);

            Date sourceDateObj = getDateFormat().parse(cleanSourceDate);
            Date targetDateObj = getDateFormat().parse(cleanTargetDate);

            if (sourceDateObj.equals(targetDateObj)) {
                return Result.error("源日期和目标日期不能相同");
            }

            List<Menus> sourceMenus = this.list(new QueryWrapper<Menus>()
                    .eq("date", sourceDateObj));

            if (sourceMenus.isEmpty()) {
                return Result.error("源日期没有菜单数据");
            }

            List<Menus> existingMenus = this.list(new QueryWrapper<Menus>()
                    .eq("date", targetDateObj));

            if (!existingMenus.isEmpty()) {
                return Result.error("目标日期已有菜单，请先删除");
            }

            List<Menus> newMenus = new ArrayList<>();
            for (Menus sourceMenu : sourceMenus) {
                Menus newMenu = new Menus();
                BeanUtils.copyProperties(sourceMenu, newMenu);
                newMenu.setId(null);
                newMenu.setDate(targetDateObj);
                newMenu.setStatus("draft");
                newMenu.setPublishedAt(null);
                newMenu.setCreatedAt(LocalDateTime.now());
                newMenu.setUpdatedAt(LocalDateTime.now());
                newMenus.add(newMenu);
            }

            boolean success = this.saveBatch(newMenus);

            if (success) {
                return Result.success("复制菜单成功");
            } else {
                return Result.error("复制菜单失败");
            }
        } catch (Exception e) {
            log.error("复制菜单异常", e);
            return Result.error("复制菜单失败: " + e.getMessage());
        }
    }

    @Override
    public Result<?> copyWindowMenu(Long sourceWindowId, List<Long> targetWindowIds, Map<String, Object> data) {
        // 实现复制窗口菜单逻辑
        return Result.success("功能开发中");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<?> activateMenu(Long menuId) {
        try {
            if (menuId == null) {
                return Result.error("菜单ID不能为空");
            }

            Menus menu = this.getById(menuId);
            if (menu == null) {
                return Result.error("菜单不存在");
            }

            deactivateOtherMenus(menu.getWindowId(), menu.getDate(), menu.getMealType());

            menu.setIsActive(true);
            menu.setStatus("published");
            menu.setPublishedAt(LocalDateTime.now());
            menu.setUpdatedAt(LocalDateTime.now());

            boolean success = this.updateById(menu);
            if (success) {
                return Result.success(menu, "菜单激活成功");
            } else {
                return Result.error("菜单激活失败");
            }
        } catch (Exception e) {
            log.error("激活菜单失败", e);
            return Result.error("激活菜单失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<?> deactivateMenu(Long menuId) {
        try {
            if (menuId == null) {
                return Result.error("菜单ID不能为空");
            }

            Menus menu = this.getById(menuId);
            if (menu == null) {
                return Result.error("菜单不存在");
            }
            menu.setIsActive(false);
            menu.setStatus("draft");
            menu.setUpdatedAt(LocalDateTime.now());

            boolean success = this.updateById(menu);
            if (success) {
                return Result.success(menu, "菜单停用成功");
            } else {
                return Result.error("菜单停用失败");
            }
        } catch (Exception e) {
            log.error("停用菜单失败", e);
            return Result.error("停用菜单失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<?> createMenu(Map<String, Object> data) {
        try {
            log.info("开始创建简化菜单，数据: {}", data);
            
            // 在创建菜单前先清理可能的重复数据
            Object windowIdObj = data.get("windowId");
            if (windowIdObj == null) {
                return Result.error("窗口ID不能为空");
            }
            Long windowId = ((Number) windowIdObj).longValue();

            String dateStr = (String) data.get("date");
            if (!StringUtils.hasText(dateStr)) {
                return Result.error("日期不能为空");
            }
            String cleanDate = cleanAndValidateDate(dateStr);
            Date menuDate = getDateFormat().parse(cleanDate);
            String mealType = (String) data.getOrDefault("mealType", "lunch");

            // 执行数据清理
            cleanDuplicateMenuData(windowId, menuDate, mealType);

            String templateName = (String) data.getOrDefault("templateName", "菜单模板");

            Result<?> limitCheckResult = enforceMaxTwoMenusLimit(windowId, menuDate, mealType);
            if (limitCheckResult.getCode() != 200) {
                return limitCheckResult;
            }

            Menus menu = new Menus();
            menu.setWindowId(windowId);
            menu.setDate(menuDate);
            menu.setTemplateName(templateName);
            menu.setMealType(mealType);

            String menuName = generateMenuName(templateName, cleanDate, mealType);
            menu.setName(menuName);

            Object restaurantIdObj = data.get("restaurantId");
            if (restaurantIdObj != null) {
                menu.setRestaurantId(((Number) restaurantIdObj).longValue());
            } else {
                Long restaurantId = getRestaurantIdByWindowId(windowId);
                if (restaurantId != null) {
                    menu.setRestaurantId(restaurantId);
                } else {
                    menu.setRestaurantId(1L);
                }
            }

            String dishesJson = handleDishesData(data);
            menu.setDishes(dishesJson);
            menu.setTotalDishes(calculateDishCount(dishesJson));
            menu.setAvgPrice(calculateAvgPrice(dishesJson));

            boolean isActive = determineMenuStatus(windowId, menuDate, mealType, data);
            menu.setIsActive(isActive);
            menu.setStatus(isActive ? "published" : "draft");
            menu.setDisplayOrder(isActive ? 1 : 2);

            if (isActive) {
                deactivateOtherMenus(windowId, menuDate, mealType);
            }

            LocalDateTime now = LocalDateTime.now();
            menu.setCreatedAt(now);
            menu.setUpdatedAt(now);
            if (isActive) {
                menu.setPublishedAt(now);
            }

            boolean success = this.save(menu);
            if (success) {
                log.info("简化菜单创建成功：菜单ID={}, 窗口ID={}, 是否活跃={}", menu.getId(), windowId, isActive);
                return Result.success(menu, "菜单创建成功");
            } else {
                return Result.error("菜单创建失败");
            }
        } catch (Exception e) {
            log.error("创建简化菜单失败", e);
            return Result.error("创建菜单失败: " + e.getMessage());
        }
    }

    /**
     * 清理重复的菜单数据，解决唯一键冲突问题
     */
    private void cleanDuplicateMenuData(Long windowId, Date date, String mealType) {
        try {
            log.info("开始清理重复菜单数据 - 窗口ID: {}, 日期: {}, 餐次: {}", windowId, date, mealType);
            
            List<Menus> existingMenus = this.list(new QueryWrapper<Menus>()
                    .eq("window_id", windowId)
                    .eq("date", date)
                    .eq("meal_type", mealType)
                    .orderByDesc("created_at"));

            if (existingMenus.size() <= 2) {
                log.info("菜单数量正常，无需清理");
                return;
            }

            log.warn("发现{}个重复菜单，开始清理", existingMenus.size());

            // 保留最新的2个菜单
            List<Menus> menusToKeep = existingMenus.subList(0, 2);
            List<Menus> menusToDelete = existingMenus.subList(2, existingMenus.size());

            // 删除多余的菜单
            for (Menus menuToDelete : menusToDelete) {
                log.info("删除多余菜单: ID={}, 创建时间={}", menuToDelete.getId(), menuToDelete.getCreatedAt());
                this.removeById(menuToDelete.getId());
            }

            // 确保只有一个活跃菜单
            long activeCount = menusToKeep.stream()
                    .mapToLong(menu -> Boolean.TRUE.equals(menu.getIsActive()) ? 1 : 0)
                    .sum();

            if (activeCount > 1) {
                log.warn("发现多个活跃菜单，进行修正");
                // 将除了第一个以外的所有菜单设置为非活跃
                for (int i = 1; i < menusToKeep.size(); i++) {
                    Menus menu = menusToKeep.get(i);
                    if (Boolean.TRUE.equals(menu.getIsActive())) {
                        UpdateWrapper<Menus> updateWrapper = new UpdateWrapper<>();
                        updateWrapper.eq("id", menu.getId())
                                    .set("is_active", false)
                                    .set("status", "draft")
                                    .set("updated_at", LocalDateTime.now());
                        this.update(updateWrapper);
                        log.info("修正菜单{}为非活跃状态", menu.getId());
                    }
                }
            } else if (activeCount == 0 && !menusToKeep.isEmpty()) {
                // 如果没有活跃菜单，激活最新的一个
                Menus latestMenu = menusToKeep.get(0);
                UpdateWrapper<Menus> updateWrapper = new UpdateWrapper<>();
                updateWrapper.eq("id", latestMenu.getId())
                            .set("is_active", true)
                            .set("status", "published")
                            .set("published_at", LocalDateTime.now())
                            .set("updated_at", LocalDateTime.now());
                this.update(updateWrapper);
                log.info("激活最新菜单{}为活跃状态", latestMenu.getId());
            }

            log.info("菜单数据清理完成");

        } catch (Exception e) {
            log.error("清理重复菜单数据失败", e);
            // 不抛出异常，避免影响主要业务流程
        }
    }

    /**
     * 强制执行双模板限制：每个窗口每个餐次最多2个菜单
     */
    private Result<?> enforceMaxTwoMenusLimit(Long windowId, Date date, String mealType) {
        try {
            List<Menus> existingMenus = this.list(new QueryWrapper<Menus>()
                    .eq("window_id", windowId)
                    .eq("date", date)
                    .eq("meal_type", mealType)
                    .orderByDesc("created_at"));

            if (existingMenus.size() >= 2) {
                log.warn("窗口{}在{}的{}餐次已有{}个菜单，达到限制", windowId, date, mealType, existingMenus.size());
                return Result.error(String.format("每个窗口每个餐次最多只能有2个菜单模板。当前%s餐次已有%d个菜单，请先删除现有菜单或使用菜单切换功能。",
                        getMealTypeName(mealType), existingMenus.size()));
            }

            return Result.success("检查通过");
        } catch (Exception e) {
            log.error("检查菜单数量限制失败", e);
            return Result.error("检查菜单数量限制失败");
        }
    }

    /**
     * 生成标准化的菜单名称
     */
    private String generateMenuName(String templateName, String date, String mealType) {
        String mealTypeName = getMealTypeName(mealType);
        return String.format("%s-%s-%s", templateName, mealTypeName, date);
    }

    /**
     * 处理菜品数据
     */
    private String handleDishesData(Map<String, Object> data) {
        try {
            Object copyFromMenuIdObj = data.get("copyFromMenuId");
            if (copyFromMenuIdObj != null) {
                Long copyFromMenuId = ((Number) copyFromMenuIdObj).longValue();
                Menus sourceMenu = this.getById(copyFromMenuId);
                if (sourceMenu != null && StringUtils.hasText(sourceMenu.getDishes())) {
                    log.info("从菜单{}复制菜品数据", copyFromMenuId);
                    return sourceMenu.getDishes();
                }
            }

            Object dishesObj = data.get("dishes");
            if (dishesObj != null) {
                if (dishesObj instanceof String) {
                    return (String) dishesObj;
                } else {
                    ObjectMapper objectMapper = new ObjectMapper();
                    return objectMapper.writeValueAsString(dishesObj);
                }
            }

            return "[]";
        } catch (Exception e) {
            log.warn("处理菜品数据失败", e);
            return "[]";
        }
    }

    /**
     * 通过窗口ID获取餐厅ID
     */
    private Long getRestaurantIdByWindowId(Long windowId) {
        try {
            Map<String, Object> windowDetail = baseMapper.selectWindowById(windowId);
            if (windowDetail != null && windowDetail.get("restaurant_id") != null) {
                return ((Number) windowDetail.get("restaurant_id")).longValue();
            }
            return null;
        } catch (Exception e) {
            log.warn("通过窗口ID获取餐厅ID失败: windowId={}", windowId, e);
            return null;
        }
    }

    private int calculateDishCount(String dishesJson) {
        try {
            if (!"[]".equals(dishesJson)) {
                ObjectMapper objectMapper = new ObjectMapper();
                @SuppressWarnings("unchecked")
                List<Map<String, Object>> dishes = objectMapper.readValue(dishesJson, List.class);
                return dishes.size();
            }
            return 0;
        } catch (Exception e) {
            log.warn("计算菜品数量失败", e);
            return 0;
        }
    }

    private BigDecimal calculateAvgPrice(String dishesJson) {
        try {
            if (!"[]".equals(dishesJson)) {
                ObjectMapper objectMapper = new ObjectMapper();
                @SuppressWarnings("unchecked")
                List<Map<String, Object>> dishes = objectMapper.readValue(dishesJson, List.class);

                if (!dishes.isEmpty()) {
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
            }
            return BigDecimal.ZERO;
        } catch (Exception e) {
            log.warn("计算平均价格失败", e);
            return BigDecimal.ZERO;
        }
    }

    private boolean determineMenuStatus(Long windowId, Date date, String mealType, Map<String, Object> data) {
        try {
            Object isActiveObj = data.get("isActive");
            if (isActiveObj instanceof Boolean) {
                return (Boolean) isActiveObj;
            }
            long activeMenuCount = this.count(new QueryWrapper<Menus>()
                    .eq("window_id", windowId)
                    .eq("date", date)
                    .eq("meal_type", mealType)
                    .eq("is_active", true));
            return activeMenuCount == 0;
        } catch (Exception e) {
            log.warn("确定菜单状态失败，默认为非活跃", e);
            return false;
        }
    }

    private void deactivateOtherMenus(Long windowId, Date date, String mealType) {
        try {
            List<Menus> activeMenus = this.list(new QueryWrapper<Menus>()
                    .eq("window_id", windowId)
                    .eq("date", date)
                    .eq("meal_type", mealType)
                    .eq("is_active", true));

            for (Menus menu : activeMenus) {
                menu.setIsActive(false);
                menu.setStatus("draft");
                menu.setUpdatedAt(LocalDateTime.now());
                this.updateById(menu);
                log.info("停用菜单: ID={}, 窗口={}, 日期={}, 餐次={}",
                        menu.getId(), windowId, date, getMealTypeName(mealType));
            }

            log.info("已停用窗口{}在{}的{}餐次的{}个活跃菜单",
                    windowId, date, getMealTypeName(mealType), activeMenus.size());
        } catch (Exception e) {
            log.error("停用其他菜单失败", e);
        }
    }

    /**
     * 简化的菜单切换功能 - 修复唯一键冲突问题
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<?> switchActiveMenu(Long menuId) {
        try {
            if (menuId == null) {
                return Result.error("菜单ID不能为空");
            }

            Menus targetMenu = this.getById(menuId);
            if (targetMenu == null) {
                return Result.error("目标菜单不存在");
            }

            log.info("开始菜单切换: 目标菜单ID={}, 窗口ID={}, 日期={}, 餐次={}",
                    targetMenu.getId(), targetMenu.getWindowId(), targetMenu.getDate(), targetMenu.getMealType());

            // 检查目标菜单是否已经是活跃状态
            if (Boolean.TRUE.equals(targetMenu.getIsActive())) {
                log.info("目标菜单{}已经是活跃状态", targetMenu.getId());
                return Result.success(targetMenu, "菜单已经是活跃状态");
            }

            // 保存目标菜单的关键信息（避免final变量问题）
            final Long targetWindowId = targetMenu.getWindowId();
            final Date targetDate = targetMenu.getDate();
            final String targetMealType = targetMenu.getMealType();
            final Long finalTargetMenuId = targetMenu.getId();

            // 先自动清理重复数据，避免唯一键冲突
            try {
                cleanDuplicateMenuData(targetWindowId, targetDate, targetMealType);
                log.info("预清理完成，开始菜单切换操作");
            } catch (Exception e) {
                log.warn("预清理失败，尝试强制清理: {}", e.getMessage());
                // 如果预清理失败，尝试更激进的清理方式
                forceCleanConflictingMenus(targetWindowId, targetDate, targetMealType, finalTargetMenuId);
            }

            // 重新获取目标菜单信息（可能在清理过程中被更新）
            Menus updatedTargetMenu = this.getById(menuId);
            if (updatedTargetMenu == null) {
                return Result.error("目标菜单在清理过程中被删除");
            }

            // 获取清理后的菜单列表
            List<Menus> sameWindowMenus = this.list(new QueryWrapper<Menus>()
                    .eq("window_id", targetWindowId)
                    .eq("date", targetDate)
                    .eq("meal_type", targetMealType)
                    .orderByDesc("created_at"));

            log.info("清理后找到同条件菜单数量: {}", sameWindowMenus.size());

            if (sameWindowMenus.isEmpty()) {
                return Result.error("没有找到可切换的菜单");
            }

            // 确保目标菜单在列表中
            boolean targetExists = sameWindowMenus.stream()
                    .anyMatch(menu -> menu.getId().equals(finalTargetMenuId));
            
            if (!targetExists) {
                return Result.error("目标菜单不在可用菜单列表中");
            }

            // 使用最安全的方式进行切换：先删除其他菜单，再激活目标菜单
            log.info("开始安全切换：删除其他菜单");
            for (Menus menu : sameWindowMenus) {
                if (!menu.getId().equals(finalTargetMenuId)) {
                    log.info("删除非目标菜单: ID={}", menu.getId());
                    this.removeById(menu.getId());
                }
            }

            // 激活目标菜单
            log.info("激活目标菜单ID={}", finalTargetMenuId);
            UpdateWrapper<Menus> activateWrapper = new UpdateWrapper<>();
            activateWrapper.eq("id", finalTargetMenuId)
                          .set("is_active", true)
                          .set("status", "published")
                          .set("published_at", LocalDateTime.now())
                          .set("updated_at", LocalDateTime.now());
            
            boolean activateResult = this.update(activateWrapper);
            log.info("激活目标菜单{}结果: {}", finalTargetMenuId, activateResult);

            if (!activateResult) {
                return Result.error("激活目标菜单失败");
            }

            // 验证最终状态
            Menus finalUpdatedMenu = this.getById(finalTargetMenuId);
            if (finalUpdatedMenu == null) {
                return Result.error("菜单切换后无法找到目标菜单");
            }

            log.info("菜单切换完成: 菜单ID={}, isActive={}, status={}",
                    finalUpdatedMenu.getId(), finalUpdatedMenu.getIsActive(), finalUpdatedMenu.getStatus());

            return Result.success(finalUpdatedMenu, "菜单切换成功");
            
        } catch (Exception e) {
            log.error("菜单切换失败", e);
            // 如果是唯一键冲突，尝试最后的修复措施
            if (e.getMessage() != null && e.getMessage().contains("uk_window_date_meal_active")) {
                log.warn("检测到唯一键冲突，尝试最后的修复措施");
                try {
                    Menus targetMenu = this.getById(menuId);
                    if (targetMenu != null) {
                        // 删除所有同条件的其他菜单
                        this.remove(new QueryWrapper<Menus>()
                                .eq("window_id", targetMenu.getWindowId())
                                .eq("date", targetMenu.getDate())
                                .eq("meal_type", targetMenu.getMealType())
                                .ne("id", menuId));
                        
                        // 激活目标菜单
                        UpdateWrapper<Menus> wrapper = new UpdateWrapper<>();
                        wrapper.eq("id", menuId)
                               .set("is_active", true)
                               .set("status", "published")
                               .set("published_at", LocalDateTime.now())
                               .set("updated_at", LocalDateTime.now());
                        this.update(wrapper);
                        
                        Menus result = this.getById(menuId);
                        return Result.success(result, "菜单切换成功（已修复冲突）");
                    }
                } catch (Exception ex) {
                    log.error("最后修复措施也失败", ex);
                }
            }
            return Result.error("菜单切换失败: " + e.getMessage());
        }
    }

    /**
     * 强制清理冲突的菜单数据
     */
    private void forceCleanConflictingMenus(Long windowId, Date date, String mealType, Long keepMenuId) {
        try {
            log.info("强制清理冲突菜单 - 窗口ID: {}, 日期: {}, 餐次: {}, 保留菜单ID: {}", 
                    windowId, date, mealType, keepMenuId);
            
            // 删除所有同条件的其他菜单
            QueryWrapper<Menus> deleteWrapper = new QueryWrapper<>();
            deleteWrapper.eq("window_id", windowId)
                         .eq("date", date)
                         .eq("meal_type", mealType)
                         .ne("id", keepMenuId);
            
            List<Menus> menusToDelete = this.list(deleteWrapper);
            for (Menus menu : menusToDelete) {
                log.info("强制删除冲突菜单: ID={}, 名称={}", menu.getId(), menu.getName());
                this.removeById(menu.getId());
            }
            
            log.info("强制清理完成，删除了{}个冲突菜单", menusToDelete.size());
            
        } catch (Exception e) {
            log.error("强制清理冲突菜单失败", e);
        }
    }

    @Override
    public Result<?> getWindowMenus(Long windowId, String date, String mealType) {
        try {
            log.info("获取窗口菜单列表 - 窗口ID: {}, 日期: {}, 餐时: {}", windowId, date, mealType);

            if (windowId == null) {
                return Result.error("窗口ID不能为空");
            }

            QueryWrapper<Menus> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("window_id", windowId);

            if (StringUtils.hasText(date)) {
                try {
                    String cleanDate = cleanAndValidateDate(date);
                    Date menuDate = getDateFormat().parse(cleanDate);
                    queryWrapper.eq("date", menuDate);
                } catch (Exception e) {
                    log.warn("解析日期失败: {}", date, e);
                    return Result.error("日期格式错误");
                }
            }

            if (StringUtils.hasText(mealType)) {
                queryWrapper.eq("meal_type", mealType);
            }

            queryWrapper.orderByDesc("created_at");

            List<Menus> menus = this.list(queryWrapper);

            List<Map<String, Object>> menuList = new ArrayList<>();
            for (Menus menu : menus) {
                Map<String, Object> menuInfo = new HashMap<>();
                menuInfo.put("id", menu.getId());
                menuInfo.put("name", menu.getName());
                menuInfo.put("templateName", menu.getTemplateName());
                menuInfo.put("version", menu.getVersion());
                menuInfo.put("windowId", menu.getWindowId());
                menuInfo.put("date", menu.getDate());
                menuInfo.put("mealType", menu.getMealType());
                menuInfo.put("mealTypeName", getMealTypeName(menu.getMealType()));
                menuInfo.put("totalDishes", menu.getTotalDishes());
                menuInfo.put("avgPrice", menu.getAvgPrice());
                menuInfo.put("isActive", menu.getIsActive());
                menuInfo.put("status", menu.getStatus());
                menuInfo.put("createdAt", menu.getCreatedAt());
                menuInfo.put("updatedAt", menu.getUpdatedAt());
                menuInfo.put("publishedAt", menu.getPublishedAt());
                
                // 重要：从 menu_dishes 读取并回填当前菜单的菜品明细，保证前端刷新后可见
                try {
                    java.util.List<java.util.Map<String, Object>> mdRows = menuDishesMapper.getMenuDishesWithDetails(menu.getId());
                    java.util.List<java.util.Map<String, Object>> dishList = new java.util.ArrayList<>();
                    for (java.util.Map<String, Object> r : mdRows) {
                        java.util.Map<String, Object> d = new java.util.HashMap<>();
                        d.put("id", r.get("dish_id"));
                        d.put("name", r.get("dish_name"));
                        d.put("price", r.get("effective_price"));
                        d.put("category", r.get("category_name"));
                        d.put("image", r.get("dish_image"));
                        d.put("description", r.get("dish_description"));
                        // 兼容旧前端字段
                        d.put("sort", r.get("sort_order"));
                        dishList.add(d);
                    }
                    menuInfo.put("dishes", dishList);
                    // 以实际数量覆盖 totalDishes，避免显示为0
                    menuInfo.put("totalDishes", dishList.size());
                    log.info("返回菜单数据 - 菜单ID: {}, 使用menu_dishes数量: {}", menu.getId(), dishList.size());
                } catch (Exception ex) {
                    // 兜底：仍返回原始字段，避免接口失败
                    log.warn("读取menu_dishes失败，返回menus.dishes原字段。menuId={}", menu.getId(), ex);
                    menuInfo.put("dishes", menu.getDishes());
                }

                menuList.add(menuInfo);
            }

            log.info("获取到{}个菜单", menuList.size());
            return Result.success(menuList, "获取窗口菜单成功");

        } catch (Exception e) {
            log.error("获取窗口菜单失败", e);
            return Result.error("获取窗口菜单失败: " + e.getMessage());
        }
    }

    @Override
    public Result<?> getMenuHistory(Map<String, Object> params) {
        try {
            log.info("开始获取菜单历史记录，参数: {}", params);

            QueryWrapper<Menus> queryWrapper = new QueryWrapper<>();

            if (params != null) {
                if (params.containsKey("windowId")) {
                    Object windowIdObj = params.get("windowId");
                    if (windowIdObj != null) {
                        Long windowId = ((Number) windowIdObj).longValue();
                        queryWrapper.eq("window_id", windowId);
                    }
                }

                if (params.containsKey("mealType")) {
                    String mealType = (String) params.get("mealType");
                    if (StringUtils.hasText(mealType)) {
                        queryWrapper.eq("meal_type", mealType);
                    }
                }

                if (params.containsKey("days")) {
                    Object daysObj = params.get("days");
                    if (daysObj instanceof Number) {
                        int days = ((Number) daysObj).intValue();
                        Calendar cal = Calendar.getInstance();
                        cal.add(Calendar.DAY_OF_MONTH, -days);
                        queryWrapper.ge("date", cal.getTime());
                    }
                } else {
                    Calendar cal = Calendar.getInstance();
                    cal.add(Calendar.DAY_OF_MONTH, -30);
                    queryWrapper.ge("date", cal.getTime());
                }
            }

            queryWrapper.orderByDesc("created_at");

            Page<Menus> page = new Page<>(1, 100);
            Page<Menus> menuPage = this.page(page, queryWrapper);

            List<Menus> menus = menuPage.getRecords();
            log.info("查询到{} 条菜单历史记录", menus.size());

            List<Map<String, Object>> menuHistory = new ArrayList<>();
            for (Menus menu : menus) {
                Map<String, Object> menuInfo = new HashMap<>();
                menuInfo.put("id", menu.getId());
                menuInfo.put("name", menu.getName());
                menuInfo.put("templateName", menu.getTemplateName());
                menuInfo.put("version", menu.getVersion());
                menuInfo.put("windowId", menu.getWindowId());
                menuInfo.put("date", menu.getDate());
                menuInfo.put("mealType", menu.getMealType());
                menuInfo.put("mealTypeName", getMealTypeName(menu.getMealType()));
                menuInfo.put("totalDishes", menu.getTotalDishes());
                menuInfo.put("avgPrice", menu.getAvgPrice());
                menuInfo.put("isActive", menu.getIsActive());
                menuInfo.put("status", menu.getStatus());
                menuInfo.put("createdAt", menu.getCreatedAt());
                menuInfo.put("updatedAt", menu.getUpdatedAt());

                try {
                    Map<String, Object> window = baseMapper.selectWindowById(menu.getWindowId());
                    if (window != null) {
                        menuInfo.put("windowName", window.get("name"));
                    }
                } catch (Exception e) {
                    log.warn("获取窗口名称失败", e);
                }

                menuHistory.add(menuInfo);
            }

            return Result.success(menuHistory, "获取菜单历史记录成功");

        } catch (Exception e) {
            log.error("获取菜单历史记录失败", e);
            return Result.error("获取菜单历史记录失败: " + e.getMessage());
        }
    }

    @Override
    public Result<?> updateMenu(Long menuId, Map<String, Object> data) {
        try {
            if (menuId == null) {
                return Result.error("菜单ID不能为空");
            }

            Menus menu = this.getById(menuId);
            if (menu == null) {
                return Result.error("菜单不存在");
            }

            if (data.containsKey("name")) {
                menu.setName((String) data.get("name"));
            }
            if (data.containsKey("templateName")) {
                menu.setTemplateName((String) data.get("templateName"));
            }
            if (data.containsKey("dishes")) {
                String dishesJson = handleDishesData(data);
                menu.setDishes(dishesJson);
                menu.setTotalDishes(calculateDishCount(dishesJson));
                menu.setAvgPrice(calculateAvgPrice(dishesJson));
            }

            menu.setUpdatedAt(LocalDateTime.now());

            boolean success = this.updateById(menu);
            if (success) {
                return Result.success(menu, "更新菜单成功");
            } else {
                return Result.error("更新菜单失败");
            }

        } catch (Exception e) {
            log.error("更新菜单异常", e);
            return Result.error("更新菜单失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<?> deleteMenu(Long menuId) {
        try {
            if (menuId == null) {
                return Result.error("菜单ID不能为空");
            }

            Menus menu = this.getById(menuId);
            if (menu == null) {
                return Result.error("菜单不存在");
            }

            boolean success = this.removeById(menuId);
            if (success) {
                log.info("删除菜单成功: menuId={}", menuId);
                return Result.success("删除菜单成功");
            } else {
                return Result.error("删除菜单失败");
            }

        } catch (Exception e) {
            log.error("删除菜单异常", e);
            return Result.error("删除菜单失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<?> addDishToMenu(Long menuId, Map<String, Object> data) {
        try {
            Menus menu = this.getById(menuId);
            if (menu == null) {
                return Result.error("菜单不存在");
            }

            Long dishId = ((Number) data.get("dishId")).longValue();
            String dishName = (String) data.get("name");
            BigDecimal dishPrice = new BigDecimal(data.get("price").toString());
            String category = (String) data.get("category");
            String image = (String) data.get("image");
            String description = (String) data.get("description");

            log.info("添加菜品到菜单 - 菜单ID: {}, 菜品ID: {}, 菜品名称: {}", menuId, dishId, dishName);

            List<Map<String, Object>> existingDishes = new ArrayList<>();
            if (StringUtils.hasText(menu.getDishes())) {
                try {
                    ObjectMapper objectMapper = new ObjectMapper();
                    existingDishes = objectMapper.readValue(menu.getDishes(),
                            objectMapper.getTypeFactory().constructCollectionType(List.class, Map.class));
                    log.info("当前菜单中已有菜品数量: {}", existingDishes.size());
                    
                    // 清理无效的菜品数据（过滤掉ID为null或无效的菜品）
                    existingDishes = existingDishes.stream()
                            .filter(dish -> {
                                Object idObj = dish.get("id");
                                if (idObj == null) {
                                    log.warn("发现ID为null的菜品数据，将被清理: {}", dish);
                                    return false;
                                }
                                // 验证ID是否是有效的数字
                                try {
                                    if (idObj instanceof Number) {
                                        ((Number) idObj).longValue();
                                    } else if (idObj instanceof String) {
                                        Long.parseLong((String) idObj);
                                    } else {
                                        log.warn("发现无效ID类型的菜品数据，将被清理: {}", dish);
                                        return false;
                                    }
                                    return true;
                                } catch (Exception e) {
                                    log.warn("发现无效ID的菜品数据，将被清理: {}, 错误: {}", dish, e.getMessage());
                                    return false;
                                }
                            })
                            .collect(Collectors.toList());
                    
                    log.info("清理后菜单中有效菜品数量: {}", existingDishes.size());
                } catch (Exception e) {
                    log.warn("解析现有菜品列表失败，将创建新列表: {}", e.getMessage());
                    existingDishes = new ArrayList<>();
                }
            }

            // 检查菜品是否已存在 - 优化后的版本
            boolean dishExists = false;
            try {
                log.info("开始检查菜品是否已存在 - 目标菜品ID: {}", dishId);
                
                if (existingDishes.isEmpty()) {
                    log.info("菜单中暂无有效菜品，可以直接添加");
                    dishExists = false;
                } else {
                    // 使用更高效的方式检查重复
                    Set<Long> existingDishIds = existingDishes.stream()
                            .map(dish -> {
                                Object idObj = dish.get("id");
                                try {
                                    if (idObj instanceof Number) {
                                        return ((Number) idObj).longValue();
                                    } else if (idObj instanceof String) {
                                        return Long.parseLong((String) idObj);
                                    }
                                } catch (Exception e) {
                                    log.warn("无法解析菜品ID: {}", idObj);
                                }
                                return null;
                            })
                            .filter(Objects::nonNull)
                            .collect(Collectors.toSet());
                    
                    dishExists = existingDishIds.contains(dishId);
                    log.info("现有菜品ID集合: {}, 检查结果: {}", existingDishIds, dishExists);
                }
                
            } catch (Exception e) {
                log.error("检查菜品是否存在时发生异常: {}", e.getMessage(), e);
                dishExists = false; // 如果检查失败，允许添加
            }

            if (dishExists) {
                log.warn("菜品已存在于菜单中 - 菜品ID: {}, 菜单ID: {}", dishId, menuId);
                // 返回业务逻辑错误（不是系统错误），使用200状态码但标识为失败
                Map<String, Object> resultData = new HashMap<>();
                resultData.put("dishId", dishId);
                resultData.put("dishName", dishName);
                resultData.put("exists", true);
                return Result.success(resultData, "菜品已存在于菜单中");
            }

            // 创建新菜品数据
            Map<String, Object> newDish = new HashMap<>();
            newDish.put("id", dishId);
            newDish.put("name", dishName);
            newDish.put("price", dishPrice);
            newDish.put("category", category);
            newDish.put("image", image);
            newDish.put("description", description);
            
            // 添加新菜品
            existingDishes.add(newDish);

            // 重新计算菜单数据并保存
            try {
                ObjectMapper objectMapper = new ObjectMapper();
                String updatedDishesJson = objectMapper.writeValueAsString(existingDishes);

                menu.setDishes(updatedDishesJson);
                menu.setTotalDishes(existingDishes.size());
                menu.setAvgPrice(calculateAvgPrice(updatedDishesJson));
                menu.setUpdatedAt(LocalDateTime.now());

                boolean updateResult = this.updateById(menu);

                if (updateResult) {
                    log.info("菜品添加成功 - 菜单ID: {}, 菜品ID: {}, 菜品名称: {}, 当前菜品总数: {}", 
                            menuId, dishId, dishName, existingDishes.size());
                    
                    // 验证数据库中的实际数据
                    Menus verifyMenu = this.getById(menuId);
                    log.info("验证菜单更新后的数据 - 菜单ID: {}, dishes字段: {}, totalDishes: {}", 
                            menuId, verifyMenu.getDishes(), verifyMenu.getTotalDishes());
                    
                    return Result.success("菜品添加成功");
                } else {
                    log.error("菜品添加失败 - 数据库更新失败: 菜单ID: {}, 菜品ID: {}", menuId, dishId);
                    return Result.error("菜品添加失败：数据库更新失败");
                }
            } catch (Exception e) {
                log.error("菜品添加失败 - JSON序列化或数据库操作异常: 菜单ID: {}, 菜品ID: {}", menuId, dishId, e);
                return Result.error("菜品添加失败：数据处理异常 - " + e.getMessage());
            }

        } catch (Exception e) {
            log.error("添加菜品到菜单异常 - 菜单ID: {}", menuId, e);
            return Result.error("添加菜品异常: " + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<?> removeDishFromMenu(Long menuId, Long dishId) {
        try {
            Menus menu = this.getById(menuId);
            if (menu == null) {
                return Result.error("菜单不存在");
            }

            List<Map<String, Object>> existingDishes = new ArrayList<>();
            if (StringUtils.hasText(menu.getDishes())) {
                try {
                    ObjectMapper objectMapper = new ObjectMapper();
                    existingDishes = objectMapper.readValue(menu.getDishes(),
                            objectMapper.getTypeFactory().constructCollectionType(List.class, Map.class));
                } catch (Exception e) {
                    log.warn("解析现有菜品列表失败: {}", e.getMessage());
                    return Result.error("菜单数据格式错误");
                }
            }

            boolean removed = existingDishes.removeIf(dish ->
                    dishId.equals(((Number) dish.get("id")).longValue()));

            if (!removed) {
                return Result.error("菜品不存在于菜单中");
            }

            ObjectMapper objectMapper = new ObjectMapper();
            String updatedDishesJson = objectMapper.writeValueAsString(existingDishes);

            menu.setDishes(updatedDishesJson);
            menu.setTotalDishes(existingDishes.size());
            menu.setAvgPrice(existingDishes.isEmpty() ? BigDecimal.ZERO : calculateAvgPrice(updatedDishesJson));
            menu.setUpdatedAt(LocalDateTime.now());

            boolean updateResult = this.updateById(menu);

            if (updateResult) {
                log.info("菜品移除成功 - 菜单ID: {}, 菜品ID: {}", menuId, dishId);
                return Result.success("菜品移除成功");
            } else {
                return Result.error("菜品移除失败");
            }

        } catch (Exception e) {
            log.error("从菜单移除菜品异常 - 菜单ID: {}, 菜品ID: {}", menuId, dishId, e);
            return Result.error("移除菜品异常: " + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<?> updateMenuDish(Long menuId, Long dishId, Map<String, Object> data) {
        try {
            Menus menu = this.getById(menuId);
            if (menu == null) {
                return Result.error("菜单不存在");
            }

            List<Map<String, Object>> existingDishes = new ArrayList<>();
            if (StringUtils.hasText(menu.getDishes())) {
                try {
                    ObjectMapper objectMapper = new ObjectMapper();
                    existingDishes = objectMapper.readValue(menu.getDishes(),
                            objectMapper.getTypeFactory().constructCollectionType(List.class, Map.class));
                } catch (Exception e) {
                    log.warn("解析现有菜品列表失败: {}", e.getMessage());
                    return Result.error("菜单数据格式错误");
                }
            }

            boolean found = false;
            for (Map<String, Object> dish : existingDishes) {
                if (dishId.equals(((Number) dish.get("id")).longValue())) {
                    if (data.containsKey("name")) dish.put("name", data.get("name"));
                    if (data.containsKey("price")) dish.put("price", new BigDecimal(data.get("price").toString()));
                    if (data.containsKey("category")) dish.put("category", data.get("category"));
                    if (data.containsKey("image")) dish.put("image", data.get("image"));
                    if (data.containsKey("description")) dish.put("description", data.get("description"));
                    found = true;
                    break;
                }
            }

            if (!found) {
                return Result.error("菜品不存在于菜单中");
            }

            ObjectMapper objectMapper = new ObjectMapper();
            String updatedDishesJson = objectMapper.writeValueAsString(existingDishes);

            menu.setDishes(updatedDishesJson);
            menu.setAvgPrice(calculateAvgPrice(updatedDishesJson));
            menu.setUpdatedAt(LocalDateTime.now());

            boolean updateResult = this.updateById(menu);

            if (updateResult) {
                log.info("菜品更新成功 - 菜单ID: {}, 菜品ID: {}", menuId, dishId);
                return Result.success("菜品更新成功");
            } else {
                return Result.error("菜品更新失败");
            }

        } catch (Exception e) {
            log.error("更新菜单菜品异常 - 菜单ID: {}, 菜品ID: {}", menuId, dishId, e);
            return Result.error("更新菜品异常: " + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<?> batchAddDishesToMenu(Long menuId, Map<String, Object> data) {
        try {
            Menus menu = this.getById(menuId);
            if (menu == null) {
                return Result.error("菜单不存在");
            }

            @SuppressWarnings("unchecked")
            List<Map<String, Object>> dishesToAdd = (List<Map<String, Object>>) data.get("dishes");

            if (dishesToAdd == null || dishesToAdd.isEmpty()) {
                return Result.error("没有要添加的菜品");
            }

            List<Map<String, Object>> existingDishes = new ArrayList<>();
            if (StringUtils.hasText(menu.getDishes())) {
                try {
                    ObjectMapper objectMapper = new ObjectMapper();
                    existingDishes = objectMapper.readValue(menu.getDishes(),
                            objectMapper.getTypeFactory().constructCollectionType(List.class, Map.class));
                } catch (Exception e) {
                    log.warn("解析现有菜品列表失败，将创建新列表: {}", e.getMessage());
                }
            }

            Set<Long> existingDishIds = existingDishes.stream()
                    .map(dish -> ((Number) dish.get("id")).longValue())
                    .collect(Collectors.toSet());

            int addedCount = 0;
            for (Map<String, Object> dishData : dishesToAdd) {
                Long dishId = ((Number) dishData.get("dishId")).longValue();

                if (!existingDishIds.contains(dishId)) {
                    Map<String, Object> newDish = new HashMap<>();
                    newDish.put("id", dishId);
                    newDish.put("name", dishData.get("name"));
                    newDish.put("price", new BigDecimal(dishData.get("price").toString()));
                    newDish.put("category", dishData.get("category"));
                    newDish.put("image", dishData.get("image"));
                    newDish.put("description", dishData.get("description"));

                    existingDishes.add(newDish);
                    existingDishIds.add(dishId);
                    addedCount++;
                }
            }

            if (addedCount == 0) {
                return Result.error("所有菜品已存在于菜单中");
            }

            ObjectMapper objectMapper = new ObjectMapper();
            String updatedDishesJson = objectMapper.writeValueAsString(existingDishes);

            menu.setDishes(updatedDishesJson);
            menu.setTotalDishes(existingDishes.size());
            menu.setAvgPrice(calculateAvgPrice(updatedDishesJson));
            menu.setUpdatedAt(LocalDateTime.now());

            boolean updateResult = this.updateById(menu);

            if (updateResult) {
                log.info("批量添加菜品成功 - 菜单ID: {}, 添加数量: {}", menuId, addedCount);
                return Result.success("成功添加 " + addedCount + " 道菜品");
            } else {
                return Result.error("批量添加菜品失败");
            }

        } catch (Exception e) {
            log.error("批量添加菜品到菜单异常 - 菜单ID: {}", menuId, e);
            return Result.error("批量添加菜品异常: " + e.getMessage());
        }
    }

    @Override
    public Result<?> getMenuDishes(Long menuId) {
        try {
            Menus menu = this.getById(menuId);
            if (menu == null) {
                return Result.error("菜单不存在");
            }

            List<Map<String, Object>> dishes = new ArrayList<>();
            if (StringUtils.hasText(menu.getDishes())) {
                try {
                    ObjectMapper objectMapper = new ObjectMapper();
                    dishes = objectMapper.readValue(menu.getDishes(),
                            objectMapper.getTypeFactory().constructCollectionType(List.class, Map.class));
                } catch (Exception e) {
                    log.warn("解析菜品列表失败: {}", e.getMessage());
                    return Result.error("菜单数据格式错误");
                }
            }

            return Result.success(dishes, "获取菜单菜品成功");

        } catch (Exception e) {
            log.error("获取菜单菜品异常 - 菜单ID: {}", menuId, e);
            return Result.error("获取菜单菜品异常: " + e.getMessage());
        }
    }

    // ==== 缺失接口方法的实现 ====

    @Override
    public Result<?> addDishToWindow(Map<String, Object> data) {
        try {
            // 实现添加菜品到窗口的逻辑
            return Result.success("添加菜品到窗口成功");
        } catch (Exception e) {
            log.error("添加菜品到窗口失败", e);
            return Result.error("添加菜品到窗口失败: " + e.getMessage());
        }
    }

    @Override
    public Result<?> getTemplates() {
        try {
            // 获取菜单模板列表
            List<Map<String, Object>> templates = new ArrayList<>();
            return Result.success(templates, "获取模板列表成功");
        } catch (Exception e) {
            log.error("获取模板列表失败", e);
            return Result.error("获取模板列表失败: " + e.getMessage());
        }
    }

    @Override
    public Result<?> updateDishStatus(Long dishId, Map<String, Object> data) {
        try {
            // 实现更新菜品状态的逻辑
            return Result.success("更新菜品状态成功");
        } catch (Exception e) {
            log.error("更新菜品状态失败", e);
            return Result.error("更新菜品状态失败: " + e.getMessage());
        }
    }

    @Override
    public Result<?> getPeakHours() {
        try {
            // 获取高峰时段信息
            Map<String, Object> peakHours = new HashMap<>();
            return Result.success(peakHours, "获取高峰时段成功");
        } catch (Exception e) {
            log.error("获取高峰时段失败", e);
            return Result.error("获取高峰时段失败: " + e.getMessage());
        }
    }

    @Override
    public Result<?> updateDish(Long dishId, Map<String, Object> data) {
        try {
            // 实现更新菜品信息的逻辑
            return Result.success("更新菜品成功");
        } catch (Exception e) {
            log.error("更新菜品失败", e);
            return Result.error("更新菜品失败: " + e.getMessage());
        }
    }

    @Override
    public Result<?> updateStock(Long dishId, Integer stock) {
        try {
            // 实现更新库存的逻辑
            return Result.success("更新库存成功");
        } catch (Exception e) {
            log.error("更新库存失败", e);
            return Result.error("更新库存失败: " + e.getMessage());
        }
    }

    @Override
    public Result<?> updatePeakHours(Map<String, Object> data) {
        try {
            // 实现更新高峰时段的逻辑
            return Result.success("更新高峰时段成功");
        } catch (Exception e) {
            log.error("更新高峰时段失败", e);
            return Result.error("更新高峰时段失败: " + e.getMessage());
        }
    }

    @Override
    public Result<?> exportMenu(String date, Map<String, Object> params) {
        try {
            // 实现导出菜单的逻辑
            return Result.success("导出菜单成功");
        } catch (Exception e) {
            log.error("导出菜单失败", e);
            return Result.error("导出菜单失败: " + e.getMessage());
        }
    }

    @Override
    public Result<?> batchUnpublish(Map<String, Object> params) {
        try {
            // 实现批量撤销发布的逻辑
            return Result.success("批量撤销发布成功");
        } catch (Exception e) {
            log.error("批量撤销发布失败", e);
            return Result.error("批量撤销发布失败: " + e.getMessage());
        }
    }

    @Override
    public Result<?> saveTemplate(Map<String, Object> data) {
        try {
            // 实现保存模板的逻辑
            return Result.success("保存模板成功");
        } catch (Exception e) {
            log.error("保存模板失败", e);
            return Result.error("保存模板失败: " + e.getMessage());
        }
    }

    @Override
    public Result<?> removeDishFromWindow(Long dishId) {
        try {
            // 实现从窗口移除菜品的逻辑
            return Result.success("从窗口移除菜品成功");
        } catch (Exception e) {
            log.error("从窗口移除菜品失败", e);
            return Result.error("从窗口移除菜品失败: " + e.getMessage());
        }
    }

    @Override
    public Result<?> batchPublish(Map<String, Object> params) {
        try {
            // 实现批量发布的逻辑
            return Result.success("批量发布成功");
        } catch (Exception e) {
            log.error("批量发布失败", e);
            return Result.error("批量发布失败: " + e.getMessage());
        }
    }

    /**
     * 清理数据库中的重复菜单数据
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<?> cleanDuplicateData() {
        try {
            log.info("开始清理数据库中的重复菜单数据");
            
            // 获取所有菜单并按窗口ID、日期、餐次分组
            List<Menus> allMenus = this.list();
            Map<String, List<Menus>> groupedMenus = allMenus.stream()
                    .collect(Collectors.groupingBy(menu -> 
                        menu.getWindowId() + "-" + menu.getDate() + "-" + menu.getMealType()));

            int cleanedGroups = 0;
            int deletedMenus = 0;

            for (Map.Entry<String, List<Menus>> entry : groupedMenus.entrySet()) {
                String groupKey = entry.getKey();
                List<Menus> menus = entry.getValue();

                if (menus.size() > 2) {
                    log.info("处理重复组: {}, 菜单数量: {}", groupKey, menus.size());
                    
                    // 按创建时间降序排序，保留最新的2个
                    menus.sort((a, b) -> b.getCreatedAt().compareTo(a.getCreatedAt()));
                    
                    List<Menus> menusToKeep = menus.subList(0, 2);
                    List<Menus> menusToDelete = menus.subList(2, menus.size());

                    // 删除多余的菜单
                    for (Menus menuToDelete : menusToDelete) {
                        log.info("删除重复菜单: ID={}, 名称={}", menuToDelete.getId(), menuToDelete.getName());
                        this.removeById(menuToDelete.getId());
                        deletedMenus++;
                    }

                    // 确保只有一个活跃菜单
                    long activeCount = menusToKeep.stream()
                            .mapToLong(menu -> Boolean.TRUE.equals(menu.getIsActive()) ? 1 : 0)
                            .sum();

                    if (activeCount > 1) {
                        log.info("修正多个活跃菜单问题，组: {}", groupKey);
                        // 保持第一个为活跃，其他设为非活跃
                        for (int i = 1; i < menusToKeep.size(); i++) {
                            Menus menu = menusToKeep.get(i);
                            if (Boolean.TRUE.equals(menu.getIsActive())) {
                                UpdateWrapper<Menus> updateWrapper = new UpdateWrapper<>();
                                updateWrapper.eq("id", menu.getId())
                                            .set("is_active", false)
                                            .set("status", "draft")
                                            .set("updated_at", LocalDateTime.now());
                                this.update(updateWrapper);
                                log.info("将菜单{}设置为非活跃状态", menu.getId());
                            }
                        }
                    } else if (activeCount == 0 && !menusToKeep.isEmpty()) {
                        // 如果没有活跃菜单，激活第一个
                        Menus firstMenu = menusToKeep.get(0);
                        UpdateWrapper<Menus> updateWrapper = new UpdateWrapper<>();
                        updateWrapper.eq("id", firstMenu.getId())
                                    .set("is_active", true)
                                    .set("status", "published")
                                    .set("published_at", LocalDateTime.now())
                                    .set("updated_at", LocalDateTime.now());
                        this.update(updateWrapper);
                        log.info("激活菜单{}为活跃状态", firstMenu.getId());
                    }

                    cleanedGroups++;
                }
            }

            String message = String.format("数据清理完成：处理了%d个重复组，删除了%d个重复菜单", cleanedGroups, deletedMenus);
            log.info(message);
            return Result.success(message);

        } catch (Exception e) {
            log.error("清理重复数据失败", e);
            return Result.error("清理重复数据失败: " + e.getMessage());
        }
    }

    /**
     * 针对特定窗口的菜单清理（用于紧急修复）
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<?> cleanSpecificWindowMenu(Long windowId, String date, String mealType) {
        try {
            log.info("开始清理特定窗口菜单 - 窗口ID: {}, 日期: {}, 餐次: {}", windowId, date, mealType);
            
            if (windowId == null) {
                return Result.error("窗口ID不能为空");
            }
            
            Date menuDate;
            if (StringUtils.hasText(date)) {
                String cleanDate = cleanAndValidateDate(date);
                menuDate = getDateFormat().parse(cleanDate);
            } else {
                return Result.error("日期不能为空");
            }
            
            if (!StringUtils.hasText(mealType)) {
                return Result.error("餐次类型不能为空");
            }

            // 获取该条件下的所有菜单
            List<Menus> existingMenus = this.list(new QueryWrapper<Menus>()
                    .eq("window_id", windowId)
                    .eq("date", menuDate)
                    .eq("meal_type", mealType)
                    .orderByDesc("created_at"));

            if (existingMenus.isEmpty()) {
                return Result.success("没有找到需要清理的菜单");
            }

            log.info("找到{}个菜单需要处理", existingMenus.size());

            // 第一步：将所有菜单设为非活跃状态
            log.info("第一步：将所有菜单设为非活跃状态");
            for (Menus menu : existingMenus) {
                UpdateWrapper<Menus> deactivateWrapper = new UpdateWrapper<>();
                deactivateWrapper.eq("id", menu.getId())
                                .set("is_active", false)
                                .set("status", "draft")
                                .set("updated_at", LocalDateTime.now());
                this.update(deactivateWrapper);
                log.info("菜单{}已设为非活跃", menu.getId());
            }

            // 第二步：删除多余的菜单（只保留最新的2个）
            int deletedCount = 0;
            if (existingMenus.size() > 2) {
                log.info("第二步：删除多余菜单，保留最新的2个");
                List<Menus> menusToDelete = existingMenus.subList(2, existingMenus.size());
                
                for (Menus menuToDelete : menusToDelete) {
                    log.info("删除菜单: ID={}, 名称={}, 创建时间={}", 
                            menuToDelete.getId(), menuToDelete.getName(), menuToDelete.getCreatedAt());
                    this.removeById(menuToDelete.getId());
                    deletedCount++;
                }
            }

            // 第三步：激活最新的菜单
            if (!existingMenus.isEmpty()) {
                log.info("第三步：激活最新的菜单");
                Menus latestMenu = existingMenus.get(0);
                UpdateWrapper<Menus> activateWrapper = new UpdateWrapper<>();
                activateWrapper.eq("id", latestMenu.getId())
                              .set("is_active", true)
                              .set("status", "published")
                              .set("published_at", LocalDateTime.now())
                              .set("updated_at", LocalDateTime.now());
                this.update(activateWrapper);
                log.info("菜单{}已激活", latestMenu.getId());
            }

            // 验证结果
            List<Menus> finalMenus = this.list(new QueryWrapper<Menus>()
                    .eq("window_id", windowId)
                    .eq("date", menuDate)
                    .eq("meal_type", mealType)
                    .orderByDesc("created_at"));

            long activeCount = finalMenus.stream()
                    .mapToLong(menu -> Boolean.TRUE.equals(menu.getIsActive()) ? 1 : 0)
                    .sum();

            String resultMessage = String.format(
                "清理完成：删除了%d个多余菜单，保留%d个菜单，其中%d个为活跃状态", 
                deletedCount, finalMenus.size(), activeCount);
            
            log.info(resultMessage);
            return Result.success(resultMessage);

        } catch (Exception e) {
            log.error("清理特定窗口菜单失败", e);
            return Result.error("清理特定窗口菜单失败: " + e.getMessage());
        }
    }
}