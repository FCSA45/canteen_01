package com.example.demo01.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.demo01.mapper.BackupMenuConfigMapper;
import com.example.demo01.mapper.MenuSwitchRecordMapper;
import com.example.demo01.service.CurrentMenuConfigService;
import com.entity.menu.BackupMenuConfig;
import com.entity.menu.CurrentMenuConfig;
import com.entity.menu.MenuSwitchRecord;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 备用菜单配置服务实现类
 */
@Slf4j
@Service
public class BackupMenuConfigServiceImpl extends ServiceImpl<BackupMenuConfigMapper, BackupMenuConfig> {

    @Autowired
    private CurrentMenuConfigService currentMenuConfigService;
    
    @Autowired
    private MenuSwitchRecordMapper menuSwitchRecordMapper;

    public List<BackupMenuConfig> getActiveBackupMenu(Long restaurantId, Long windowId, String mealType, LocalDate currentDate) {
        try {
            return baseMapper.selectActiveBackupMenu(restaurantId, windowId, mealType, currentDate);
        } catch (Exception e) {
            log.error("查询活跃备用菜单配置失败", e);
            return new ArrayList<>();
        }
    }

    public List<BackupMenuConfig> getByBackupName(Long restaurantId, String backupName) {
        LambdaQueryWrapper<BackupMenuConfig> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(BackupMenuConfig::getRestaurantId, restaurantId)
                   .eq(BackupMenuConfig::getBackupName, backupName)
                   .eq(BackupMenuConfig::getIsActive, true)
                   .orderByAsc(BackupMenuConfig::getPriorityLevel)
                   .orderByAsc(BackupMenuConfig::getDisplayOrder);
        
        return this.list(queryWrapper);
    }

    public List<String> getBackupMenuNames(Long restaurantId) {
        LambdaQueryWrapper<BackupMenuConfig> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(BackupMenuConfig::getRestaurantId, restaurantId)
                   .eq(BackupMenuConfig::getIsActive, true)
                   .isNotNull(BackupMenuConfig::getBackupName)
                   .ne(BackupMenuConfig::getBackupName, "")
                   .select(BackupMenuConfig::getBackupName);
                   
        List<BackupMenuConfig> configs = this.list(queryWrapper);
        return configs.stream()
                     .map(BackupMenuConfig::getBackupName)
                     .distinct()
                     .collect(Collectors.toList());
    }

    public List<BackupMenuConfig> getBackupMenuWithDishes(Long restaurantId, Long windowId, String mealType, String backupName) {
        try {
            return baseMapper.selectBackupMenuWithDishes(restaurantId, windowId, mealType, backupName);
        } catch (Exception e) {
            log.error("查询备用菜单配置详情失败", e);
            return new ArrayList<>();
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public boolean applyBackupMenuToCurrent(Long restaurantId, Long windowId, String mealType, 
                                          LocalDate menuDate, String backupName, 
                                          Long operatorId, String operatorName) {
        MenuSwitchRecord switchRecord = new MenuSwitchRecord();
        switchRecord.setRestaurantId(restaurantId);
        switchRecord.setWindowId(windowId);
        switchRecord.setMealType(mealType);
        switchRecord.setSwitchDate(menuDate);
        switchRecord.setSwitchTime(LocalDateTime.now());
        switchRecord.setSwitchType("backup_to_current");
        switchRecord.setSwitchReason("应用备用菜单：" + backupName);
        switchRecord.setOperatorId(operatorId);
        switchRecord.setOperatorName(operatorName);
        switchRecord.setStatus("processing");
        
        try {
            // 1. 查询指定的备用菜单配置
            List<BackupMenuConfig> backupMenus = getBackupMenuWithDishes(restaurantId, windowId, mealType, backupName);
            if (backupMenus.isEmpty()) {
                log.warn("未找到指定的备用菜单配置: backupName={}", backupName);
                switchRecord.setStatus("failed");
                switchRecord.setErrorMessage("未找到指定的备用菜单配置");
                return false;
            }

            switchRecord.setDishesCount(backupMenus.size());

            // 2. 清空当前日期的菜单配置
            currentMenuConfigService.clearMenuConfig(restaurantId, windowId, mealType, menuDate, operatorId);

            // 3. 转换备用菜单为当前菜单配置
            List<CurrentMenuConfig> currentConfigs = new ArrayList<>();
            int displayOrder = 1;
            
            for (BackupMenuConfig backup : backupMenus) {
                CurrentMenuConfig config = new CurrentMenuConfig();
                config.setRestaurantId(backup.getRestaurantId());
                config.setWindowId(backup.getWindowId());
                config.setDishId(backup.getDishId());
                config.setMealType(backup.getMealType());
                config.setConfigDate(menuDate);
                config.setDisplayOrder(displayOrder++);
                // 映射字段名
                config.setSpecialPrice(backup.getSpecialPrice());
                config.setDailyLimit(backup.getDailyLimit());
                config.setTags(backup.getTags());
                config.setCreatedBy(operatorId);
                config.setCreatedAt(LocalDateTime.now());
                
                currentConfigs.add(config);
            }

            // 4. 批量添加到当前菜单配置
            boolean success = currentMenuConfigService.saveBatch(currentConfigs);
            
            if (success) {
                switchRecord.setStatus("success");
                log.info("应用备用菜单到当前菜单成功: backupName={}, 菜品数量={}", backupName, currentConfigs.size());
            } else {
                switchRecord.setStatus("failed");
                switchRecord.setErrorMessage("批量添加菜单配置失败");
                log.error("应用备用菜单到当前菜单失败: backupName={}", backupName);
            }
            
            return success;

        } catch (Exception e) {
            switchRecord.setStatus("failed");
            switchRecord.setErrorMessage(e.getMessage());
            log.error("应用备用菜单到当前菜单失败: backupName={}", backupName, e);
            return false;
        } finally {
            // 记录切换操作
            try {
                menuSwitchRecordMapper.insert(switchRecord);
            } catch (Exception e) {
                log.error("保存菜单切换记录失败", e);
            }
        }
    }
}
