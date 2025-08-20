package com.example.demo01.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.demo01.mapper.CurrentMenuMapper;
import com.example.demo01.mapper.MenuSwitchRecordMapper;
import com.example.demo01.service.CurrentMenuService;
import com.entity.menu.CurrentMenu;
import com.entity.menu.MenuSwitchRecord;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 当前菜单服务实现类
 */
@Slf4j
@Service
public class CurrentMenuServiceImpl extends ServiceImpl<CurrentMenuMapper, CurrentMenu> implements CurrentMenuService {

    @Autowired
    private MenuSwitchRecordMapper menuSwitchRecordMapper;

    @Override
    public List<CurrentMenu> getCurrentMenuList(Long restaurantId, Long windowId, String mealType, LocalDate menuDate) {
        try {
            return baseMapper.selectCurrentMenuWithDishes(restaurantId, windowId, mealType, menuDate);
        } catch (Exception e) {
            log.error("查询当前菜单列表失败", e);
            return new ArrayList<>();
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean switchFromBackupMenu(Long restaurantId, Long windowId, String mealType, 
                                       LocalDate menuDate, Long operatorId, String operatorName,
                                       String switchReason) {
        try {
            // TODO: 这里应该通过Service层获取备用菜单配置，暂时返回false
            log.warn("switchFromBackupMenu功能需要BackupMenuConfigService完全实现后才能使用");
            return false;
        } catch (Exception e) {
            log.error("备用菜单切换失败", e);
            return false;
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean clearCurrentMenu(Long restaurantId, Long windowId, String mealType, LocalDate menuDate) {
        try {
            int deleteCount = baseMapper.clearCurrentMenu(restaurantId, windowId, mealType, menuDate);
            log.info("清空当前菜单成功: 删除{}条记录", deleteCount);
            return true;
        } catch (Exception e) {
            log.error("清空当前菜单失败", e);
            return false;
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean batchAddToCurrentMenu(List<CurrentMenu> currentMenus, Long operatorId, String operatorName) {
        if (currentMenus == null || currentMenus.isEmpty()) {
            return false;
        }

        try {
            // 设置创建和更新信息
            for (CurrentMenu menu : currentMenus) {
                menu.setCreatedBy(operatorId);
                menu.setUpdatedBy(operatorId);
                if (menu.getIsAvailable() == null) {
                    menu.setIsAvailable(true);
                }
                if (menu.getSourceType() == null) {
                    menu.setSourceType("manual");
                }
            }

            int insertCount = baseMapper.batchInsert(currentMenus);
            
            // 记录操作日志
            MenuSwitchRecord record = new MenuSwitchRecord();
            record.setRestaurantId(currentMenus.get(0).getRestaurantId());
            record.setWindowId(currentMenus.get(0).getWindowId());
            record.setMealType(currentMenus.get(0).getMealType());
            record.setSwitchDate(currentMenus.get(0).getMenuDate());
            record.setSwitchTime(LocalDateTime.now());
            record.setSwitchType("manual");
            record.setDishesCount(insertCount);
            record.setSwitchReason("批量添加菜品到当前菜单");
            record.setOperatorId(operatorId);
            record.setOperatorName(operatorName);
            record.setStatus("success");
            menuSwitchRecordMapper.insert(record);

            log.info("批量添加菜品到当前菜单成功: 添加{}条菜品", insertCount);
            return true;
            
        } catch (Exception e) {
            log.error("批量添加菜品到当前菜单失败", e);
            return false;
        }
    }

    @Override
    public boolean updateMenuAvailability(List<Long> menuIds, Boolean isAvailable, Long updatedBy) {
        if (menuIds == null || menuIds.isEmpty()) {
            return false;
        }

        try {
            int updateCount = baseMapper.updateMenuStatus(menuIds, isAvailable, updatedBy);
            log.info("更新菜单状态成功: 更新{}条记录为{}", updateCount, isAvailable ? "可用" : "不可用");
            return updateCount > 0;
        } catch (Exception e) {
            log.error("更新菜单状态失败", e);
            return false;
        }
    }

    @Override
    public Map<String, Object> getMenuStatistics(Long restaurantId, Long windowId, LocalDate menuDate) {
        Map<String, Object> statistics = new HashMap<>();
        
        try {
            // 查询当日菜单统计
            LambdaQueryWrapper<CurrentMenu> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(CurrentMenu::getRestaurantId, restaurantId);
            if (windowId != null) {
                queryWrapper.eq(CurrentMenu::getWindowId, windowId);
            }
            queryWrapper.eq(CurrentMenu::getMenuDate, menuDate);
            
            List<CurrentMenu> allMenus = this.list(queryWrapper);
            
            long totalCount = allMenus.size();
            long availableCount = allMenus.stream().filter(menu -> Boolean.TRUE.equals(menu.getIsAvailable())).count();
            long unavailableCount = totalCount - availableCount;
            long recommendedCount = allMenus.stream().filter(menu -> Boolean.TRUE.equals(menu.getIsRecommended())).count();
            
            statistics.put("totalCount", totalCount);
            statistics.put("availableCount", availableCount);
            statistics.put("unavailableCount", unavailableCount);
            statistics.put("recommendedCount", recommendedCount);
            
            // 按餐次统计
            Map<String, Long> mealTypeCount = new HashMap<>();
            allMenus.stream().collect(java.util.stream.Collectors.groupingBy(
                CurrentMenu::getMealType, java.util.stream.Collectors.counting()
            )).forEach(mealTypeCount::put);
            statistics.put("mealTypeCount", mealTypeCount);
            
        } catch (Exception e) {
            log.error("获取菜单统计信息失败", e);
        }
        
        return statistics;
    }
}
