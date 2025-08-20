package com.example.demo01.controller;

import com.result.Result;
import com.example.demo01.service.impl.BackupMenuConfigServiceImpl;
import com.entity.menu.BackupMenuConfig;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * 备用菜单配置控制器
 */
@Slf4j
@RestController
@RequestMapping("/admin/backup-menu")
@Tag(name = "备用菜单配置管理", description = "备用菜单配置相关接口")
public class BackupMenuConfigController {

    @Autowired
    private BackupMenuConfigServiceImpl backupMenuConfigService;

    /**
     * 查询备用菜单名称列表
     */
    @GetMapping("/names")
    @Operation(summary = "查询备用菜单名称列表")
    public Result<List<String>> getBackupMenuNames(@RequestParam Long restaurantId) {
        try {
            List<String> names = backupMenuConfigService.getBackupMenuNames(restaurantId);
            return Result.success(names);
        } catch (Exception e) {
            log.error("查询备用菜单名称列表失败", e);
            return Result.error("查询失败：" + e.getMessage());
        }
    }

    /**
     * 根据名称查询备用菜单配置
     */
    @GetMapping("/by-name")
    @Operation(summary = "根据名称查询备用菜单配置")
    public Result<List<BackupMenuConfig>> getByBackupName(@RequestParam Long restaurantId, 
                                                         @RequestParam String backupName) {
        try {
            List<BackupMenuConfig> configs = backupMenuConfigService.getByBackupName(restaurantId, backupName);
            return Result.success(configs);
        } catch (Exception e) {
            log.error("根据名称查询备用菜单配置失败", e);
            return Result.error("查询失败：" + e.getMessage());
        }
    }

    /**
     * 查询备用菜单详情（包含菜品信息）
     */
    @GetMapping("/details")
    @Operation(summary = "查询备用菜单详情")
    public Result<List<BackupMenuConfig>> getBackupMenuWithDishes(@RequestParam Long restaurantId,
                                                                 @RequestParam(required = false) Long windowId,
                                                                 @RequestParam(required = false) String mealType,
                                                                 @RequestParam String backupName) {
        try {
            List<BackupMenuConfig> configs = backupMenuConfigService.getBackupMenuWithDishes(
                    restaurantId, windowId, mealType, backupName);
            return Result.success(configs);
        } catch (Exception e) {
            log.error("查询备用菜单详情失败", e);
            return Result.error("查询失败：" + e.getMessage());
        }
    }

    /**
     * 应用备用菜单到当前菜单（上架菜单）
     */
    @PostMapping("/apply-to-current")
    @Operation(summary = "应用备用菜单到当前菜单")
    public Result<Boolean> applyBackupMenuToCurrent(@RequestParam Long restaurantId,
                                                   @RequestParam(required = false) Long windowId,
                                                   @RequestParam String mealType,
                                                   @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate menuDate,
                                                   @RequestParam String backupName) {
        try {
            // 从请求中获取操作员信息
            Long operatorId = 1L; // 这里应该从JWT或session中获取
            String operatorName = "管理员"; // 这里应该从JWT或session中获取
            
            boolean success = backupMenuConfigService.applyBackupMenuToCurrent(
                    restaurantId, windowId, mealType, menuDate, backupName, operatorId, operatorName);
            
            if (success) {
                return Result.success(true, "备用菜单已成功上架到当前菜单");
            } else {
                return Result.error("上架失败，请检查备用菜单配置");
            }
        } catch (Exception e) {
            log.error("应用备用菜单到当前菜单失败", e);
            return Result.error("上架失败：" + e.getMessage());
        }
    }

    /**
     * 查询活跃的备用菜单配置
     */
    @GetMapping("/active")
    @Operation(summary = "查询活跃的备用菜单配置")
    public Result<List<BackupMenuConfig>> getActiveBackupMenu(@RequestParam Long restaurantId,
                                                             @RequestParam(required = false) Long windowId,
                                                             @RequestParam(required = false) String mealType,
                                                             @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate currentDate) {
        try {
            if (currentDate == null) {
                currentDate = LocalDate.now();
            }
            List<BackupMenuConfig> configs = backupMenuConfigService.getActiveBackupMenu(
                    restaurantId, windowId, mealType, currentDate);
            return Result.success(configs);
        } catch (Exception e) {
            log.error("查询活跃备用菜单配置失败", e);
            return Result.error("查询失败：" + e.getMessage());
        }
    }
}
