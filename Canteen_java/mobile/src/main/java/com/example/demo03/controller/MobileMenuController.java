package com.example.demo03.controller;

import com.example.demo03.service.MenusService;
import com.example.demo03.service.WindowService;
import com.result.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 移动端菜单管理控制器
 * 为窗口阿姨端提供菜单管理功能
 *
 * @author System
 * @since 2025-01-21
 */
@Slf4j
@RestController
@RequestMapping("/api/mobile/menu")
@Tag(name = "移动端菜单管理", description = "窗口端菜单管理接口")
@CrossOrigin(origins = "*")
public class MobileMenuController {

    @Autowired
    private MenusService menusService;

    @Autowired
    private WindowService windowService;

    /**
     * 获取窗口信息
     * @param windowId 窗口ID
     * @return 窗口信息
     */
    @GetMapping("/window/{windowId}/info")
    @Operation(summary = "获取窗口信息", description = "获取指定窗口的详细信息")
    public Result<Map<String, Object>> getWindowInfo(
            @Parameter(description = "窗口ID")
            @PathVariable("windowId") Long windowId) {
        try {
            // 确保windowId不为null
            if (windowId == null) {
                log.error("获取窗口信息失败：窗口ID不能为空");
                return Result.error("窗口ID不能为空，请确保您已被分配到窗口");
            }
            
            log.info("获取窗口信息，窗口ID: {}", windowId);
            Map<String, Object> windowInfo = windowService.getWindowInfo(windowId);
            if (windowInfo != null) {
                return Result.success(windowInfo, "获取窗口信息成功");
            } else {
                return Result.error("窗口不存在");
            }
        } catch (Exception e) {
            log.error("获取窗口信息失败", e);
            return Result.error("获取窗口信息失败：" + e.getMessage());
        }
    }

    /**
     * 获取窗口的所有菜单版本
     * @param windowId 窗口ID
     * @param date 日期（可选）
     * @param mealType 餐时类型（可选）
     * @return 菜单列表
     */
    @GetMapping("/menus")
    @Operation(summary = "获取窗口菜单列表", description = "获取指定窗口的所有菜单版本")
    public Result<List<Map<String, Object>>> getWindowMenus(
            @Parameter(description = "窗口ID") 
            @RequestParam(value = "windowId", required = true) Long windowId,
            @Parameter(description = "日期，格式：yyyy-MM-dd") 
            @RequestParam(value = "date", required = false) String date,
            @Parameter(description = "餐时类型：breakfast, lunch, dinner, snack") 
            @RequestParam(value = "mealType", required = false) String mealType) {
        
        try {
            // 确保windowId不为null
            if (windowId == null) {
                log.error("获取菜单列表失败：窗口ID不能为空");
                return Result.error("窗口ID不能为空，请确保您已被分配到窗口");
            }
            
            log.info("获取窗口菜单列表，窗口ID: {}, 日期: {}, 餐次: {}", windowId, date, mealType);
            List<Map<String, Object>> menus = menusService.getWindowMenus(windowId, date, mealType);
            return Result.success(menus, "获取菜单列表成功");
        } catch (Exception e) {
            log.error("获取菜单列表失败", e);
            return Result.error("获取菜单列表失败：" + e.getMessage());
        }
    }

    /**
     * 创建新菜单
     * @param menuData 菜单数据
     * @return 创建结果
     */
    @PostMapping("/menus")
    @Operation(summary = "创建新菜单", description = "创建一个新的菜单")
    public Result<Map<String, Object>> createMenu(@RequestBody Map<String, Object> menuData) {
        try {
            Map<String, Object> result = menusService.createMenu(menuData);
            return Result.success(result, "菜单创建成功");
        } catch (Exception e) {
            log.error("创建菜单失败", e);
            return Result.error("创建菜单失败：" + e.getMessage());
        }
    }

    /**
     * 更新菜单
     * @param menuId 菜单ID
     * @param menuData 菜单数据
     * @return 更新结果
     */
    @PutMapping("/menus/{menuId}")
    @Operation(summary = "更新菜单", description = "更新指定菜单的信息")
    public Result<Map<String, Object>> updateMenu(
            @Parameter(description = "菜单ID") 
            @PathVariable("menuId") Long menuId,
            @RequestBody Map<String, Object> menuData) {
        
        try {
            Map<String, Object> result = menusService.updateMenu(menuId, menuData);
            return Result.success(result, "菜单更新成功");
        } catch (Exception e) {
            log.error("更新菜单失败", e);
            return Result.error("更新菜单失败：" + e.getMessage());
        }
    }

    /**
     * 删除菜单
     * @param menuId 菜单ID
     * @return 删除结果
     */
    @DeleteMapping("/menus/{menuId}")
    @Operation(summary = "删除菜单", description = "删除指定的菜单")
    public Result<Map<String, Object>> deleteMenu(
            @Parameter(description = "菜单ID") 
            @PathVariable("menuId") Long menuId) {
        
        try {
            Map<String, Object> result = menusService.deleteMenu(menuId);
            return Result.success(result, "菜单删除成功");
        } catch (Exception e) {
            log.error("删除菜单失败", e);
            return Result.error("删除菜单失败：" + e.getMessage());
        }
    }

    /**
     * 发布菜单
     * @param menuId 菜单ID
     * @return 发布结果
     */
    @PostMapping("/menus/{menuId}/publish")
    @Operation(summary = "发布菜单", description = "将指定菜单设为活跃状态")
    public Result<Map<String, Object>> publishMenu(
            @Parameter(description = "菜单ID") 
            @PathVariable("menuId") Long menuId) {
        
        try {
            Map<String, Object> result = menusService.publishMenu(menuId);
            return Result.success(result, "菜单发布成功");
        } catch (Exception e) {
            log.error("发布菜单失败", e);
            return Result.error("发布菜单失败：" + e.getMessage());
        }
    }

    /**
     * 撤销菜单发布
     * @param menuId 菜单ID
     * @return 撤销结果
     */
    @PostMapping("/menus/{menuId}/unpublish")
    @Operation(summary = "撤销菜单发布", description = "撤销指定菜单的发布状态")
    public Result<Map<String, Object>> unpublishMenu(
            @Parameter(description = "菜单ID") 
            @PathVariable("menuId") Long menuId) {
        
        try {
            Map<String, Object> result = menusService.unpublishMenu(menuId);
            return Result.success(result, "菜单发布已撤销");
        } catch (Exception e) {
            log.error("撤销菜单发布失败", e);
            return Result.error("撤销菜单发布失败：" + e.getMessage());
        }
    }

    /**
     * 复制菜单
     * @param menuId 源菜单ID
     * @param newMenuData 新菜单数据
     * @return 复制结果
     */
    @PostMapping("/menus/{menuId}/duplicate")
    @Operation(summary = "复制菜单", description = "基于现有菜单创建新的菜单副本")
    public Result<Map<String, Object>> duplicateMenu(
            @Parameter(description = "源菜单ID") 
            @PathVariable("menuId") Long menuId,
            @RequestBody Map<String, Object> newMenuData) {
        
        try {
            Map<String, Object> result = menusService.duplicateMenu(menuId, newMenuData);
            return Result.success(result, "菜单复制成功");
        } catch (Exception e) {
            log.error("复制菜单失败", e);
            return Result.error("复制菜单失败：" + e.getMessage());
        }
    }

    /**
     * 获取菜单详情
     * @param menuId 菜单ID
     * @return 菜单详情
     */
    @GetMapping("/menus/{menuId}")
    @Operation(summary = "获取菜单详情", description = "获取指定菜单的详细信息")
    public Result<Map<String, Object>> getMenuDetail(
            @Parameter(description = "菜单ID") 
            @PathVariable("menuId") Long menuId) {
        
        try {
            Map<String, Object> menu = menusService.getMenuDetail(menuId);
            return Result.success(menu, "获取菜单详情成功");
        } catch (Exception e) {
            log.error("获取菜单详情失败", e);
            return Result.error("获取菜单详情失败：" + e.getMessage());
        }
    }

    /**
     * 获取活跃菜单
     * @param windowId 窗口ID
     * @param date 日期
     * @param mealType 餐时类型
     * @return 活跃菜单
     */
    @GetMapping("/menus/active")
    @Operation(summary = "获取活跃菜单", description = "获取指定条件下的活跃菜单")
    public Result<Map<String, Object>> getActiveMenu(
            @Parameter(description = "窗口ID") 
            @RequestParam("windowId") Long windowId,
            @Parameter(description = "日期，格式：yyyy-MM-dd") 
            @RequestParam("date") String date,
            @Parameter(description = "餐时类型") 
            @RequestParam("mealType") String mealType) {
        
        try {
            // 确保windowId不为null
            if (windowId == null) {
                log.error("获取活跃菜单失败：窗口ID不能为空");
                return Result.error("窗口ID不能为空，请确保您已被分配到窗口");
            }
            
            log.info("获取活跃菜单，窗口ID: {}, 日期: {}, 餐次: {}", windowId, date, mealType);
            Map<String, Object> menu = menusService.getActiveMenu(windowId, date, mealType);
            return Result.success(menu, "获取活跃菜单成功");
        } catch (Exception e) {
            log.error("获取活跃菜单失败", e);
            return Result.error("获取活跃菜单失败：" + e.getMessage());
        }
    }

    /**
     * 获取可用菜品列表（用于菜单编辑）
     * @param windowId 窗口ID
     * @return 菜品列表
     */
    @GetMapping("/menus/available-dishes")
    @Operation(summary = "获取可用菜品", description = "获取可用于菜单编辑的菜品列表")
    public Result<List<Map<String, Object>>> getAvailableDishes(
            @Parameter(description = "窗口ID") 
            @RequestParam("windowId") Long windowId) {
        
        try {
            // 确保windowId不为null
            if (windowId == null) {
                log.error("获取可用菜品失败：窗口ID不能为空");
                return Result.error("窗口ID不能为空，请确保您已被分配到窗口");
            }
            
            log.info("获取可用菜品，窗口ID: {}", windowId);
            List<Map<String, Object>> dishes = menusService.getAvailableDishes(windowId);
            return Result.success(dishes, "获取可用菜品成功");
        } catch (Exception e) {
            log.error("获取可用菜品失败", e);
            return Result.error("获取可用菜品失败：" + e.getMessage());
        }
    }

    /**
     * 更新菜单中的菜品
     * @param menuId 菜单ID
     * @param request 菜品列表
     * @return 更新结果
     */
    @PutMapping("/menus/{menuId}/dishes")
    @Operation(summary = "更新菜单菜品", description = "更新指定菜单中的菜品列表")
    public Result<Map<String, Object>> updateMenuDishes(
            @Parameter(description = "菜单ID") 
            @PathVariable("menuId") Long menuId,
            @RequestBody Map<String, Object> request) {
        
        try {
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> dishes = (List<Map<String, Object>>) request.get("dishes");
            Map<String, Object> result = menusService.updateMenuDishes(menuId, dishes);
            return Result.success(result, "菜单菜品更新成功");
        } catch (Exception e) {
            log.error("更新菜单菜品失败", e);
            return Result.error("更新菜单菜品失败：" + e.getMessage());
        }
    }

    /**
     * 获取菜单统计信息
     * @param menuId 菜单ID
     * @return 统计信息
     */
    @GetMapping("/menus/{menuId}/statistics")
    @Operation(summary = "获取菜单统计", description = "获取指定菜单的统计信息")
    public Result<Map<String, Object>> getMenuStatistics(
            @Parameter(description = "菜单ID") 
            @PathVariable("menuId") Long menuId) {
        
        try {
            Map<String, Object> statistics = menusService.getMenuStatistics(menuId);
            return Result.success(statistics, "获取菜单统计成功");
        } catch (Exception e) {
            log.error("获取菜单统计失败", e);
            return Result.error("获取菜单统计失败：" + e.getMessage());
        }
    }

    /**
     * 获取菜单模板列表
     * @param windowId 窗口ID（可选）
     * @param mealType 餐时类型（可选）
     * @return 模板列表
     */
    @GetMapping("/templates")
    @Operation(summary = "获取菜单模板", description = "获取可用的菜单模板列表")
    public Result<List<Map<String, Object>>> getMenuTemplates(
            @Parameter(description = "窗口ID") 
            @RequestParam(value = "windowId", required = false) Long windowId,
            @Parameter(description = "餐时类型") 
            @RequestParam(value = "mealType", required = false) String mealType) {
        
        try {
            log.info("获取菜单模板，窗口ID: {}, 餐次: {}", windowId, mealType);
            List<Map<String, Object>> templates = menusService.getMenuTemplates(windowId, mealType);
            return Result.success(templates, "获取菜单模板成功");
        } catch (Exception e) {
            log.error("获取菜单模板失败", e);
            return Result.error("获取菜单模板失败：" + e.getMessage());
        }
    }

    /**
     * 基于模板创建菜单
     * @param templateId 模板ID
     * @param menuData 菜单数据
     * @return 创建结果
     */
    @PostMapping("/templates/{templateId}/create-menu")
    @Operation(summary = "基于模板创建菜单", description = "使用指定模板创建新菜单")
    public Result<Map<String, Object>> createMenuFromTemplate(
            @Parameter(description = "模板ID") 
            @PathVariable("templateId") Long templateId,
            @RequestBody Map<String, Object> menuData) {
        
        try {
            Map<String, Object> result = menusService.createMenuFromTemplate(templateId, menuData);
            return Result.success(result, "基于模板创建菜单成功");
        } catch (Exception e) {
            log.error("基于模板创建菜单失败", e);
            return Result.error("基于模板创建菜单失败：" + e.getMessage());
        }
    }

    /**
     * 保存菜单为模板
     * @param menuId 菜单ID
     * @param templateData 模板数据
     * @return 保存结果
     */
    @PostMapping("/menus/{menuId}/save-as-template")
    @Operation(summary = "保存为模板", description = "将指定菜单保存为模板")
    public Result<Map<String, Object>> saveMenuAsTemplate(
            @Parameter(description = "菜单ID") 
            @PathVariable("menuId") Long menuId,
            @RequestBody Map<String, Object> templateData) {
        
        try {
            Map<String, Object> result = menusService.saveMenuAsTemplate(menuId, templateData);
            return Result.success(result, "保存菜单模板成功");
        } catch (Exception e) {
            log.error("保存菜单模板失败", e);
            return Result.error("保存菜单模板失败：" + e.getMessage());
        }
    }

    /**
     * 一键快速上架菜单（替换当前活跃菜单）
     * @param menuId 菜单ID
     * @return 上架结果
     */
    @PostMapping("/menus/{menuId}/quick-publish")
    @Operation(summary = "快速上架菜单", description = "一键将指定菜单设为活跃状态，自动替换当前活跃菜单")
    public Result<Map<String, Object>> quickPublishMenu(
            @Parameter(description = "菜单ID") 
            @PathVariable("menuId") Long menuId) {
        
        try {
            Map<String, Object> result = menusService.quickPublishMenu(menuId);
            return Result.success(result, "菜单快速上架成功");
        } catch (Exception e) {
            log.error("菜单快速上架失败", e);
            return Result.error("菜单快速上架失败：" + e.getMessage());
        }
    }

    /**
     * 批量更新菜单中菜品的属性
     * @param menuId 菜单ID
     * @param request 批量更新请求
     * @return 更新结果
     */
    @PutMapping("/menus/{menuId}/dishes/batch-update")
    @Operation(summary = "批量更新菜单菜品属性", description = "批量更新菜单中菜品的价格、库存等属性")
    public Result<Map<String, Object>> batchUpdateMenuDishProperties(
            @Parameter(description = "菜单ID") 
            @PathVariable("menuId") Long menuId,
            @RequestBody Map<String, Object> request) {
        
        try {
            Map<String, Object> result = menusService.batchUpdateMenuDishProperties(menuId, request);
            return Result.success(result, "批量更新菜品属性成功");
        } catch (Exception e) {
            log.error("批量更新菜品属性失败", e);
            return Result.error("批量更新菜品属性失败：" + e.getMessage());
        }
    }
} 