package com.example.demo01.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.entity.menu.CurrentMenuConfig;
import com.example.demo01.mapper.CurrentMenuConfigMapper;
import com.example.demo01.service.CurrentMenuConfigService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 当前菜单配置服务实现类
 */
@Slf4j
@Service
public class CurrentMenuConfigServiceImpl extends ServiceImpl<CurrentMenuConfigMapper, CurrentMenuConfig> 
        implements CurrentMenuConfigService {

    @Autowired
    private CurrentMenuConfigMapper currentMenuConfigMapper;

    @Override
    public List<CurrentMenuConfig> getActiveMenuByConditions(Long restaurantId, Long windowId, String mealType, LocalDate configDate) {
        return currentMenuConfigMapper.selectActiveMenuByConditions(restaurantId, windowId, mealType, configDate);
    }

    @Override
    public List<CurrentMenuConfig> getByRestaurantAndDate(Long restaurantId, LocalDate configDate) {
        return currentMenuConfigMapper.selectByRestaurantAndDate(restaurantId, configDate);
    }

    @Override
    public List<CurrentMenuConfig> getRecommendedDishes(Long restaurantId, LocalDate configDate) {
        return currentMenuConfigMapper.selectRecommendedDishes(restaurantId, configDate);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean addDishesToCurrentMenu(Long restaurantId, Long windowId, String mealType, 
                                         LocalDate configDate, List<Long> dishIds, Long operatorId) {
        try {
            List<CurrentMenuConfig> configs = new ArrayList<>();
            int displayOrder = getMaxDisplayOrder(restaurantId, windowId, mealType, configDate) + 1;
            
            for (Long dishId : dishIds) {
                // 检查是否已存在
                if (isDishExistInCurrentMenu(restaurantId, windowId, dishId, mealType, configDate)) {
                    log.warn("菜品 {} 已存在于当前菜单配置中", dishId);
                    continue;
                }
                
                CurrentMenuConfig config = new CurrentMenuConfig();
                config.setRestaurantId(restaurantId);
                config.setWindowId(windowId);
                config.setDishId(dishId);
                config.setMealType(mealType);
                config.setConfigDate(configDate);
                config.setDisplayOrder(displayOrder++);
                config.setIsAvailable(true);
                config.setSoldCount(0);
                config.setIsRecommended(false);
                config.setCreatedBy(operatorId);
                config.setCreatedAt(LocalDateTime.now());
                
                configs.add(config);
            }
            
            if (!configs.isEmpty()) {
                return saveBatch(configs);
            }
            return true;
        } catch (Exception e) {
            log.error("添加菜品到当前菜单失败", e);
            return false;
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean batchAddToCurrentMenu(List<CurrentMenuConfig> configs, Long operatorId) {
        try {
            for (CurrentMenuConfig config : configs) {
                config.setCreatedBy(operatorId);
                config.setCreatedAt(LocalDateTime.now());
                if (config.getSoldCount() == null) {
                    config.setSoldCount(0);
                }
                if (config.getIsAvailable() == null) {
                    config.setIsAvailable(true);
                }
                if (config.getIsRecommended() == null) {
                    config.setIsRecommended(false);
                }
            }
            return saveBatch(configs);
        } catch (Exception e) {
            log.error("批量添加菜品到当前菜单失败", e);
            return false;
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean removeDishesFromCurrentMenu(Long restaurantId, Long windowId, String mealType, 
                                              LocalDate configDate, List<Long> dishIds, Long operatorId) {
        try {
            QueryWrapper<CurrentMenuConfig> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("restaurant_id", restaurantId)
                       .eq("window_id", windowId)
                       .eq("meal_type", mealType)
                       .eq("config_date", configDate)
                       .in("dish_id", dishIds);
            
            return remove(queryWrapper);
        } catch (Exception e) {
            log.error("从当前菜单移除菜品失败", e);
            return false;
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateDishConfig(CurrentMenuConfig config, Long operatorId) {
        try {
            config.setUpdatedBy(operatorId);
            config.setUpdatedAt(LocalDateTime.now());
            return updateById(config);
        } catch (Exception e) {
            log.error("更新菜品配置失败", e);
            return false;
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean batchUpdateSoldCount(List<CurrentMenuConfig> configs) {
        try {
            if (configs.isEmpty()) {
                return true;
            }
            currentMenuConfigMapper.batchUpdateSoldCount(configs);
            return true;
        } catch (Exception e) {
            log.error("批量更新销售数量失败", e);
            return false;
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean copyMenuToDate(Long restaurantId, Long windowId, String mealType, 
                                 LocalDate fromDate, LocalDate toDate, Long operatorId) {
        try {
            // 查询源菜单配置
            List<CurrentMenuConfig> sourceConfigs = getActiveMenuByConditions(restaurantId, windowId, mealType, fromDate);
            if (sourceConfigs.isEmpty()) {
                log.warn("源日期 {} 没有菜单配置", fromDate);
                return false;
            }
            
            // 创建新的配置
            List<CurrentMenuConfig> newConfigs = sourceConfigs.stream().map(config -> {
                CurrentMenuConfig newConfig = new CurrentMenuConfig();
                newConfig.setRestaurantId(config.getRestaurantId());
                newConfig.setWindowId(config.getWindowId());
                newConfig.setDishId(config.getDishId());
                newConfig.setMealType(config.getMealType());
                newConfig.setConfigDate(toDate);
                newConfig.setDisplayOrder(config.getDisplayOrder());
                newConfig.setIsAvailable(config.getIsAvailable());
                newConfig.setSpecialPrice(config.getSpecialPrice());
                newConfig.setDailyLimit(config.getDailyLimit());
                newConfig.setSoldCount(0); // 重置销售数量
                newConfig.setStartTime(config.getStartTime());
                newConfig.setEndTime(config.getEndTime());
                newConfig.setIsRecommended(config.getIsRecommended());
                newConfig.setTags(config.getTags());
                newConfig.setNotes(config.getNotes());
                newConfig.setCreatedBy(operatorId);
                newConfig.setCreatedAt(LocalDateTime.now());
                return newConfig;
            }).collect(Collectors.toList());
            
            return saveBatch(newConfigs);
        } catch (Exception e) {
            log.error("复制菜单配置失败", e);
            return false;
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean toggleDishStatus(Long configId, boolean isActive, Long operatorId) {
        try {
            CurrentMenuConfig config = getById(configId);
            if (config == null) {
                return false;
            }
            
            config.setIsAvailable(isActive);
            config.setUpdatedBy(operatorId);
            config.setUpdatedAt(LocalDateTime.now());
            
            return updateById(config);
        } catch (Exception e) {
            log.error("切换菜品状态失败", e);
            return false;
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean setRecommendedDishes(Long restaurantId, LocalDate configDate, List<Long> dishIds, Long operatorId) {
        try {
            // 先清除所有推荐状态
            QueryWrapper<CurrentMenuConfig> clearWrapper = new QueryWrapper<>();
            clearWrapper.eq("restaurant_id", restaurantId)
                       .eq("config_date", configDate)
                       .eq("is_recommended", true);
            
            List<CurrentMenuConfig> currentRecommended = list(clearWrapper);
            for (CurrentMenuConfig config : currentRecommended) {
                config.setIsRecommended(false);
                config.setUpdatedBy(operatorId);
                config.setUpdatedAt(LocalDateTime.now());
            }
            updateBatchById(currentRecommended);
            
            // 设置新的推荐菜品
            if (dishIds != null && !dishIds.isEmpty()) {
                QueryWrapper<CurrentMenuConfig> setWrapper = new QueryWrapper<>();
                setWrapper.eq("restaurant_id", restaurantId)
                         .eq("config_date", configDate)
                         .in("dish_id", dishIds);
                
                List<CurrentMenuConfig> toRecommend = list(setWrapper);
                for (CurrentMenuConfig config : toRecommend) {
                    config.setIsRecommended(true);
                    config.setUpdatedBy(operatorId);
                    config.setUpdatedAt(LocalDateTime.now());
                }
                return updateBatchById(toRecommend);
            }
            
            return true;
        } catch (Exception e) {
            log.error("设置推荐菜品失败", e);
            return false;
        }
    }

    @Override
    public List<Map<String, Object>> getConfigStats(Long restaurantId, LocalDate startDate, LocalDate endDate) {
        return currentMenuConfigMapper.selectConfigStats(restaurantId, startDate, endDate);
    }

    @Override
    public boolean isDishExistInCurrentMenu(Long restaurantId, Long windowId, Long dishId, String mealType, LocalDate configDate) {
        int count = currentMenuConfigMapper.countExistingConfig(restaurantId, windowId, dishId, mealType, configDate);
        return count > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean clearMenuConfig(Long restaurantId, Long windowId, String mealType, LocalDate configDate, Long operatorId) {
        try {
            QueryWrapper<CurrentMenuConfig> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("restaurant_id", restaurantId)
                       .eq("window_id", windowId)
                       .eq("meal_type", mealType)
                       .eq("config_date", configDate);
            
            return remove(queryWrapper);
        } catch (Exception e) {
            log.error("清空菜单配置失败", e);
            return false;
        }
    }

    @Override
    public Map<String, Object> getStudentHomeDishes(Long restaurantId, LocalDate date) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            // 获取今日菜单
            List<CurrentMenuConfig> todayMenu = getByRestaurantAndDate(restaurantId, date);
            
            // 按餐次分组
            Map<String, List<CurrentMenuConfig>> menuByMealType = todayMenu.stream()
                .collect(Collectors.groupingBy(CurrentMenuConfig::getMealType));
            
            // 获取推荐菜品
            List<CurrentMenuConfig> recommendedDishes = getRecommendedDishes(restaurantId, date);
            
            result.put("todayMenu", menuByMealType);
            result.put("recommendedDishes", recommendedDishes);
            result.put("totalDishes", todayMenu.size());
            result.put("availableMealTypes", menuByMealType.keySet());
            
            return result;
        } catch (Exception e) {
            log.error("获取学生端首页菜品数据失败", e);
            return new HashMap<>();
        }
    }

    /**
     * 获取最大显示顺序
     */
    private int getMaxDisplayOrder(Long restaurantId, Long windowId, String mealType, LocalDate configDate) {
        QueryWrapper<CurrentMenuConfig> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("restaurant_id", restaurantId)
                   .eq("window_id", windowId)
                   .eq("meal_type", mealType)
                   .eq("config_date", configDate)
                   .orderByDesc("display_order")
                   .last("LIMIT 1");
        
        CurrentMenuConfig maxConfig = getOne(queryWrapper);
        return maxConfig != null && maxConfig.getDisplayOrder() != null ? maxConfig.getDisplayOrder() : 0;
    }
}
