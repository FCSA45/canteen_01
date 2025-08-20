package com.example.demo01.controller.MenusController;

import com.example.demo01.dto.MenuDTO;
import com.example.demo01.service.MenusService;
import com.result.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 菜单管理控制器
 */
@RestController
@RequestMapping("/admin/menus")
public class MenusController {

    @Autowired
    private MenusService menusService;

    /**
     * 获取菜单列表
     * @param params 查询参数
     * @return 菜单列表
     */
    @GetMapping
    public Result<?> getList(@RequestParam(required = false) Map<String, Object> params) {
        return menusService.getByDate((String) params.get("date"));
    }

    /**
     * 创建/保存菜单
     * @param data 菜单数据
     * @return 保存结果
     */
    @PostMapping
    public Result<?> saveMenu(@RequestBody Map<String, Object> data) {
        Long windowId = ((Number) data.get("windowId")).longValue();
        return menusService.updateWindowMenu(windowId, data);
    }

    /**
     * 创建新菜单版本
     * @param data 菜单数据
     * @return 创建结果
     */
    @PostMapping("/create")
    public Result<?> createNewMenu(@RequestBody Map<String, Object> data) {
        return menusService.createMenu(data);
    }

    /**
     * 根据日期获取菜单
     * @param date 日期 yyyy-MM-dd
     * @return 菜单数据
     */
    @GetMapping("/getByDate")
    public Result<List<MenuDTO>> getByDate(@RequestParam String date) {
        return menusService.getByDate(date);
    }

    /**
     * 获取可用于菜单的菜品列表
     * @return 菜品列表
     */
    @GetMapping("/getDishes")
    public Result<?> getDishes() {
        return menusService.getDishes();
    }

    /**
     * 获取可用的窗口列表
     * @return 窗口列表
     */
    @GetMapping("/getWindows")
    public Result<?> getWindows(@RequestParam(required = false) Map<String, Object> params) {
        return menusService.getWindows(params);
    }

    /**
     * 获取指定窗口的菜品列表
     * @param windowId 窗口ID
     * @param params 查询参数
     * @return 窗口菜品列表
     */
    @GetMapping("/windows/{windowId}/dishes")
    public Result<?> getWindowDishes(@PathVariable Long windowId, @RequestParam(required = false) Map<String, Object> params) {
        return menusService.getWindowDishes(windowId, params);
    }

    /**
     * 获取所有餐厅列表
     * @return 餐厅列表
     */
    @GetMapping("/getCanteens")
    public Result<?> getCanteens() {
        return menusService.getCanteens();
    }

    /**
     * 获取餐厅详情
     * @param id 餐厅ID
     * @return 餐厅详情
     */
    @GetMapping("/getCanteenDetail")
    public Result<?> getCanteenDetail(@RequestParam Long id) {
        return menusService.getCanteenDetail(id);
    }

    /**
     * 获取窗口详情
     * @param id 窗口ID
     * @return 窗口详情
     */
    @GetMapping("/getWindowDetail")
    public Result<?> getWindowDetail(@RequestParam Long id) {
        return menusService.getWindowDetail(id);
    }

    /**
     * 获取菜单历史记录 - 用于新建菜单对话框选择复制源
     * @param params 查询参数
     * @return 历史菜单列表
     */
    @GetMapping("/history")
    public Result<?> getMenuHistory(@RequestParam(required = false) Map<String, Object> params) {
        return menusService.getMenuHistory(params);
    }

    /**
     * 更新窗口菜单
     * @param windowId 窗口ID
     * @param menuData 菜单数据
     * @return 更新结果
     */
    @PostMapping("/updateWindowMenu/{windowId}")
    public Result<?> updateWindowMenu(@PathVariable Long windowId, @RequestBody Map<String, Object> menuData) {
        return menusService.updateWindowMenu(windowId, menuData);
    }

    /**
     * 发布菜单
     * @param date 日期
     * @return 发布结果
     */
    @PutMapping("/publishMenu")
    public Result<?> publishMenu(@RequestParam String date) {
        return menusService.publishMenu(date);
    }

    /**
     * 取消发布菜单
     * @param date 日期
     * @return 取消发布结果
     */
    @PutMapping("/unpublishMenu")
    public Result<?> unpublishMenu(@RequestParam String date) {
        return menusService.unpublishMenu(date);
    }

    /**
     * 复制菜单
     * @param sourceDate 源日期
     * @param targetDate 目标日期
     * @return 复制结果
     */
    @PostMapping("/copyMenu")
    public Result<?> copyMenu(@RequestParam String sourceDate, @RequestParam String targetDate) {
        return menusService.copyMenu(sourceDate, targetDate);
    }

    /**
     * 复制窗口菜单 - 新增接口
     * @param data 包含sourceWindowId、targetWindowIds等的数据
     * @return 复制结果
     */
    @PostMapping("/copyWindowMenu")
    public Result<?> copyWindowMenu(@RequestBody Map<String, Object> data) {
        Long sourceWindowId = ((Number) data.get("sourceWindowId")).longValue();
        @SuppressWarnings("unchecked")
        List<Long> targetWindowIds = (List<Long>) data.get("targetWindowIds");
        return menusService.copyWindowMenu(sourceWindowId, targetWindowIds, data);
    }

    /**
     * 更新菜品库存
     * @param dishId 菜品ID
     * @param stock 库存
     * @return 更新结果
     */
    @PutMapping("/updateStock")
    public Result<?> updateStock(@RequestParam Long dishId, @RequestParam Integer stock) {
        return menusService.updateStock(dishId, stock);
    }

    /**
     * 获取高峰时段数据
     * @return 高峰时段数据
     */
    @GetMapping("/getPeakHours")
    public Result<?> getPeakHours() {
        return menusService.getPeakHours();
    }

    /**
     * 更新高峰时段设置
     * @param data 高峰时段数据
     * @return 更新结果
     */
    @PutMapping("/updatePeakHours")
    public Result<?> updatePeakHours(@RequestBody Map<String, Object> data) {
        return menusService.updatePeakHours(data);
    }

    /**
     * 导出菜单
     * @param date 日期
     * @param params 查询参数
     * @return 菜单数据
     */
    @GetMapping("/exportMenu")
    public Result<?> exportMenu(@RequestParam String date, @RequestParam(required = false) Map<String, Object> params) {
        return menusService.exportMenu(date, params);
    }

    /**
     * 获取菜单模板
     * @return 模板列表
     */
    @GetMapping("/templates")
    public Result<?> getTemplates() {
        return menusService.getTemplates();
    }

    /**
     * 保存菜单模板
     * @param data 模板数据
     * @return 保存结果
     */
    @PostMapping("/templates")
    public Result<?> saveTemplate(@RequestBody Map<String, Object> data) {
        return menusService.saveTemplate(data);
    }

    /**
     * 批量发布菜单
     * @param data 批量发布数据
     * @return 发布结果
     */
    @PostMapping("/batch-publish")
    public Result<?> batchPublish(@RequestBody Map<String, Object> data) {
        return menusService.batchPublish(data);
    }

    /**
     * 批量取消发布菜单
     * @param data 批量取消发布数据
     * @return 取消发布结果
     */
    @PostMapping("/batch-unpublish")
    public Result<?> batchUnpublish(@RequestBody Map<String, Object> data) {
        return menusService.batchUnpublish(data);
    }

    /**
     * 添加菜品到窗口
     * @param data 菜品数据，包含windowId和dish信息
     * @return 添加结果
     */
    @PostMapping("/addDish")
    public Result<?> addDish(@RequestBody Map<String, Object> data) {
        return menusService.addDishToWindow(data);
    }

    /**
     * 更新菜品信息
     * @param dishId 菜品ID
     * @param data 菜品数据
     * @return 更新结果
     */
    @PutMapping("/updateDish/{dishId}")
    public Result<?> updateDish(@PathVariable Long dishId, @RequestBody Map<String, Object> data) {
        return menusService.updateDish(dishId, data);
    }

    /**
     * 更新菜品状态
     * @param dishId 菜品ID
     * @param data 状态数据
     * @return 更新结果
     */
    @PutMapping("/updateDishStatus/{dishId}")
    public Result<?> updateDishStatus(@PathVariable Long dishId, @RequestBody Map<String, Object> data) {
        return menusService.updateDishStatus(dishId, data);
    }

    /**
     * 从窗口移除菜品
     * @param dishId 菜品ID
     * @return 移除结果
     */
    @DeleteMapping("/removeDish/{dishId}")
    public Result<?> removeDish(@PathVariable Long dishId) {
        return menusService.removeDishFromWindow(dishId);
    }

    /**
     * 获取窗口的所有菜单版本
     * @param windowId 窗口ID
     * @param date 日期
     * @param mealType 餐时类型
     * @return 菜单版本列表
     */
    @GetMapping("/window/{windowId}")
    public Result<?> getWindowMenus(@PathVariable Long windowId, 
                                    @RequestParam(required = false) String date,
                                    @RequestParam(required = false) String meal_type) {
        return menusService.getWindowMenus(windowId, date, meal_type);
    }

    /**
     * 更新菜单
     * @param menuId 菜单ID
     * @param data 菜单数据
     * @return 更新结果
     */
    @PutMapping("/{menuId}")
    public Result<?> updateMenu(@PathVariable Long menuId, @RequestBody Map<String, Object> data) {
        return menusService.updateMenu(menuId, data);
    }

    /**
     * 删除菜单
     * @param menuId 菜单ID
     * @return 删除结果
     */
    @DeleteMapping("/{menuId}")
    public Result<?> deleteMenu(@PathVariable Long menuId) {
        return menusService.deleteMenu(menuId);
    }

    /**
     * 激活菜单（上架）
     * @param menuId 菜单ID
     * @return 激活结果
     */
    @PutMapping("/{menuId}/activate")
    public Result<?> activateMenu(@PathVariable Long menuId) {
        return menusService.activateMenu(menuId);
    }

    /**
     * 停用菜单（下架）
     * @param menuId 菜单ID
     * @return 停用结果
     */
    @PutMapping("/{menuId}/deactivate")
    public Result<?> deactivateMenu(@PathVariable Long menuId) {
        return menusService.deactivateMenu(menuId);
    }

    /**
     * 简化的菜单切换接口 - 替换复杂的版本激活机制
     * 在当前菜单和备用菜单之间切换
     * @param menuId 要激活的菜单ID
     * @return 切换结果
     */
    @PutMapping("/{menuId}/switch-active")
    public Result<?> switchActiveMenu(@PathVariable Long menuId) {
        return menusService.switchActiveMenu(menuId);
    }

    /**
     * 添加菜品到指定菜单
     * @param menuId 菜单ID
     * @param data 菜品数据
     * @return 添加结果
     */
    @PostMapping("/{menuId}/dishes")
    public Result<?> addDishToMenu(@PathVariable Long menuId, @RequestBody Map<String, Object> data) {
        return menusService.addDishToMenu(menuId, data);
    }

    /**
     * 从菜单移除菜品
     * @param menuId 菜单ID
     * @param dishId 菜品ID
     * @return 移除结果
     */
    @DeleteMapping("/{menuId}/dishes/{dishId}")
    public Result<?> removeDishFromMenu(@PathVariable Long menuId, @PathVariable Long dishId) {
        return menusService.removeDishFromMenu(menuId, dishId);
    }

    /**
     * 更新菜单中的菜品信息
     * @param menuId 菜单ID
     * @param dishId 菜品ID
     * @param data 菜品数据
     * @return 更新结果
     */
    @PutMapping("/{menuId}/dishes/{dishId}")
    public Result<?> updateMenuDish(@PathVariable Long menuId, @PathVariable Long dishId, @RequestBody Map<String, Object> data) {
        return menusService.updateMenuDish(menuId, dishId, data);
    }

    /**
     * 批量添加菜品到菜单
     * @param menuId 菜单ID
     * @param data 包含菜品列表的数据
     * @return 添加结果
     */
    @PostMapping("/{menuId}/dishes/batch")
    public Result<?> batchAddDishesToMenu(@PathVariable Long menuId, @RequestBody Map<String, Object> data) {
        return menusService.batchAddDishesToMenu(menuId, data);
    }

    /**
     * 获取菜单的菜品列表
     * @param menuId 菜单ID
     * @return 菜品列表
     */
    @GetMapping("/{menuId}/dishes")
    public Result<?> getMenuDishes(@PathVariable Long menuId) {
        return menusService.getMenuDishes(menuId);
    }

    /**
     * 清理数据库中的重复菜单数据
     * @return 清理结果
     */
    @PostMapping("/clean-duplicate")
    public Result<?> cleanDuplicateData() {
        return menusService.cleanDuplicateData();
    }

    /**
     * 清理特定窗口的重复菜单数据（紧急修复）
     * @param windowId 窗口ID
     * @param date 日期
     * @param mealType 餐次类型
     * @return 清理结果
     */
    @PostMapping("/clean-specific")
    public Result<?> cleanSpecificWindowMenu(
            @RequestParam Long windowId,
            @RequestParam String date,
            @RequestParam String mealType) {
        return menusService.cleanSpecificWindowMenu(windowId, date, mealType);
    }
} 