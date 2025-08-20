package com.example.demo01.test;

import com.example.demo01.service.impl.BackupMenuConfigServiceImpl;
import com.example.demo01.service.CurrentMenuConfigService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.transaction.annotation.Transactional;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.time.LocalDate;

/**
 * 备用菜单上架功能测试
 */
@Slf4j
@RunWith(SpringRunner.class)
@SpringBootTest
public class BackupMenuApplyTest {

    @Autowired
    private BackupMenuConfigServiceImpl backupMenuConfigService;
    
    @Autowired
    private CurrentMenuConfigService currentMenuConfigService;

    /**
     * 测试备用菜单应用到当前菜单功能
     */
    @Test
    @Transactional // 测试完成后自动回滚，不影响数据库
    public void testApplyBackupMenuToCurrent() {
        try {
            // 测试参数
            Long restaurantId = 1L;
            Long windowId = 1L;
            String mealType = "lunch";
            LocalDate menuDate = LocalDate.now().plusDays(1); // 明天的菜单
            String backupName = "backup_lunch_menu_1";
            Long operatorId = 1L;
            String operatorName = "测试管理员";
            
            log.info("开始测试备用菜单应用功能...");
            log.info("参数: restaurantId={}, windowId={}, mealType={}, menuDate={}, backupName={}", 
                    restaurantId, windowId, mealType, menuDate, backupName);
            
            // 1. 检查备用菜单是否存在
            var backupMenus = backupMenuConfigService.getByBackupName(restaurantId, backupName);
            log.info("找到备用菜单配置数量: {}", backupMenus.size());
            
            if (backupMenus.isEmpty()) {
                log.warn("未找到指定的备用菜单，请先创建备用菜单配置");
                return;
            }
            
            // 2. 应用备用菜单到当前菜单
            boolean success = backupMenuConfigService.applyBackupMenuToCurrent(
                    restaurantId, windowId, mealType, menuDate, backupName, operatorId, operatorName);
            
            if (success) {
                log.info("✅ 备用菜单应用成功！");
                
                // 3. 验证结果 - 检查当前菜单配置
                var currentConfigs = currentMenuConfigService.getByRestaurantAndDate(restaurantId, menuDate);
                log.info("应用后的当前菜单配置数量: {}", currentConfigs.size());
                
                // 4. 打印应用的菜品详情
                currentConfigs.forEach(config -> {
                    log.info("菜品ID: {}, 窗口ID: {}, 餐次: {}, 显示顺序: {}, 特殊价格: {}, 每日限量: {}", 
                            config.getDishId(), config.getWindowId(), config.getMealType(), 
                            config.getDisplayOrder(), config.getSpecialPrice(), config.getDailyLimit());
                });
                
            } else {
                log.error("❌ 备用菜单应用失败！");
            }
            
        } catch (Exception e) {
            log.error("测试过程中发生异常", e);
        }
    }

    /**
     * 测试查询备用菜单名称列表
     */
    @Test
    public void testGetBackupMenuNames() {
        try {
            Long restaurantId = 1L;
            var backupNames = backupMenuConfigService.getBackupMenuNames(restaurantId);
            
            log.info("餐厅 {} 的备用菜单名称列表:", restaurantId);
            backupNames.forEach(name -> log.info("- {}", name));
            
            if (backupNames.isEmpty()) {
                log.warn("该餐厅还没有创建任何备用菜单配置");
            }
            
        } catch (Exception e) {
            log.error("查询备用菜单名称列表失败", e);
        }
    }

    /**
     * 测试查询指定备用菜单的详细配置
     */
    @Test
    public void testGetBackupMenuWithDishes() {
        try {
            Long restaurantId = 1L;
            Long windowId = 1L;
            String mealType = "lunch";
            String backupName = "backup_lunch_menu_1";
            
            var configs = backupMenuConfigService.getBackupMenuWithDishes(
                    restaurantId, windowId, mealType, backupName);
            
            log.info("备用菜单 '{}' 的详细配置:", backupName);
            configs.forEach(config -> {
                log.info("菜品ID: {}, 显示顺序: {}, 特殊价格: {}, 每日限量: {}, 标签: {}", 
                        config.getDishId(), config.getDisplayOrder(), config.getSpecialPrice(), 
                        config.getDailyLimit(), config.getTags());
            });
            
            if (configs.isEmpty()) {
                log.warn("指定的备用菜单配置不存在或没有菜品");
            }
            
        } catch (Exception e) {
            log.error("查询备用菜单详细配置失败", e);
        }
    }
}
