package com.example.demo03.controller;

import com.example.demo03.entity.PrintTemplate;
import com.example.demo03.service.PrintTemplateService;
import com.result.Result;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 移动端打印模板管理控制器
 */
@RestController
@RequestMapping("/api/mobile/print-templates")
@CrossOrigin(origins = "*")
public class MobilePrintTemplateController {
    
    @Autowired
    private PrintTemplateService printTemplateService;
    
    /**
     * 获取模板列表
     * @param type 模板类型（可选）
     * @param restaurantId 餐厅ID（可选）
     * @param windowId 窗口ID（可选）
     * @param isEnabled 是否启用（可选）
     * @param keyword 关键词（可选）
     * @return 模板列表
     */
    @GetMapping
    public Result<List<Map<String, Object>>> getTemplateList(
            @RequestParam(value = "type", required = false) String type,
            @RequestParam(value = "restaurantId", required = false) Long restaurantId,
            @RequestParam(value = "windowId", required = false) Long windowId,
            @RequestParam(value = "isEnabled", required = false) Boolean isEnabled,
            @RequestParam(value = "keyword", required = false) String keyword) {
        try {
            List<Map<String, Object>> templates = printTemplateService.getTemplateList(type, restaurantId, windowId, isEnabled, keyword);
            return Result.success(templates, "获取模板列表成功");
        } catch (Exception e) {
            return Result.error("获取模板列表失败：" + e.getMessage());
        }
    }
    
    /**
     * 根据ID获取模板详情
     * @param id 模板ID
     * @return 模板详情
     */
    @GetMapping("/{id}")
    public Result<Map<String, Object>> getTemplateDetail(@PathVariable("id") Long id) {
        try {
            Map<String, Object> detail = printTemplateService.getTemplateDetail(id);
            return Result.success(detail, "获取模板详情成功");
        } catch (Exception e) {
            return Result.error("获取模板详情失败：" + e.getMessage());
        }
    }
    
    /**
     * 根据类型获取启用的模板列表
     * @param type 模板类型
     * @return 模板列表
     */
    @GetMapping("/type/{type}")
    public Result<List<PrintTemplate>> getTemplatesByType(@PathVariable("type") String type) {
        try {
            List<PrintTemplate> templates = printTemplateService.getByType(type);
            return Result.success(templates, "获取模板列表成功");
        } catch (Exception e) {
            return Result.error("获取模板列表失败：" + e.getMessage());
        }
    }
    
    /**
     * 根据餐厅ID获取模板列表
     * @param restaurantId 餐厅ID
     * @return 模板列表
     */
    @GetMapping("/restaurant/{restaurantId}")
    public Result<List<PrintTemplate>> getTemplatesByRestaurant(@PathVariable("restaurantId") Long restaurantId) {
        try {
            List<PrintTemplate> templates = printTemplateService.getByRestaurantId(restaurantId);
            return Result.success(templates, "获取餐厅模板列表成功");
        } catch (Exception e) {
            return Result.error("获取餐厅模板列表失败：" + e.getMessage());
        }
    }
    
    /**
     * 根据窗口ID获取模板列表
     * @param windowId 窗口ID
     * @return 模板列表
     */
    @GetMapping("/window/{windowId}")
    public Result<List<PrintTemplate>> getTemplatesByWindow(@PathVariable("windowId") Long windowId) {
        try {
            List<PrintTemplate> templates = printTemplateService.getByWindowId(windowId);
            return Result.success(templates, "获取窗口模板列表成功");
        } catch (Exception e) {
            return Result.error("获取窗口模板列表失败：" + e.getMessage());
        }
    }
    
    /**
     * 获取默认模板
     * @param type 模板类型
     * @return 默认模板
     */
    @GetMapping("/default/{type}")
    public Result<PrintTemplate> getDefaultTemplate(@PathVariable("type") String type) {
        try {
            PrintTemplate template = printTemplateService.getDefaultByType(type);
            if (template == null) {
                return Result.error("未找到默认模板");
            }
            return Result.success(template, "获取默认模板成功");
        } catch (Exception e) {
            return Result.error("获取默认模板失败：" + e.getMessage());
        }
    }
    
    /**
     * 创建模板
     * @param template 模板信息
     * @return 创建结果
     */
    @PostMapping
    public Result<PrintTemplate> createTemplate(@Valid @RequestBody PrintTemplate template) {
        try {
            PrintTemplate createdTemplate = printTemplateService.createTemplate(template);
            return Result.success(createdTemplate, "创建模板成功");
        } catch (Exception e) {
            return Result.error("创建模板失败：" + e.getMessage());
        }
    }
    
    /**
     * 更新模板
     * @param id 模板ID
     * @param template 更新数据
     * @return 更新结果
     */
    @PutMapping("/{id}")
    public Result<PrintTemplate> updateTemplate(
            @PathVariable("id") Long id,
            @Valid @RequestBody PrintTemplate template) {
        try {
            PrintTemplate updatedTemplate = printTemplateService.updateTemplate(id, template);
            return Result.success(updatedTemplate, "更新模板成功");
        } catch (Exception e) {
            return Result.error("更新模板失败：" + e.getMessage());
        }
    }
    
    /**
     * 删除模板
     * @param id 模板ID
     * @return 删除结果
     */
    @DeleteMapping("/{id}")
    public Result<String> deleteTemplate(@PathVariable("id") Long id) {
        try {
            boolean success = printTemplateService.deleteTemplate(id);
            if (success) {
                return Result.success("删除模板成功");
            } else {
                return Result.error("删除模板失败");
            }
        } catch (Exception e) {
            return Result.error("删除模板失败：" + e.getMessage());
        }
    }
    
    /**
     * 设置默认模板
     * @param id 模板ID
     * @param request 请求参数
     * @return 设置结果
     */
    @PutMapping("/{id}/set-default")
    public Result<String> setAsDefault(
            @PathVariable("id") Long id,
            @RequestBody Map<String, Object> request) {
        try {
            String type = (String) request.get("type");
            if (type == null || type.trim().isEmpty()) {
                return Result.error("模板类型不能为空");
            }
            
            boolean success = printTemplateService.setAsDefault(id, type);
            if (success) {
                return Result.success("设置默认模板成功");
            } else {
                return Result.error("设置默认模板失败");
            }
        } catch (Exception e) {
            return Result.error("设置默认模板失败：" + e.getMessage());
        }
    }
    
    /**
     * 更新模板状态
     * @param id 模板ID
     * @param request 请求参数
     * @return 更新结果
     */
    @PutMapping("/{id}/status")
    public Result<String> updateStatus(
            @PathVariable("id") Long id,
            @RequestBody Map<String, Object> request) {
        try {
            Boolean isEnabled = (Boolean) request.get("isEnabled");
            if (isEnabled == null) {
                return Result.error("状态参数不能为空");
            }
            
            boolean success = printTemplateService.updateStatus(id, isEnabled);
            if (success) {
                return Result.success("更新模板状态成功");
            } else {
                return Result.error("更新模板状态失败");
            }
        } catch (Exception e) {
            return Result.error("更新模板状态失败：" + e.getMessage());
        }
    }
    
    /**
     * 复制模板
     * @param id 模板ID
     * @param request 请求参数
     * @return 复制结果
     */
    @PostMapping("/{id}/copy")
    public Result<Map<String, Object>> copyTemplate(
            @PathVariable("id") Long id,
            @RequestBody Map<String, Object> request) {
        try {
            String newName = (String) request.get("newName");
            if (newName == null || newName.trim().isEmpty()) {
                return Result.error("新模板名称不能为空");
            }
            
            Long newTemplateId = printTemplateService.copyTemplate(id, newName);
            
            Map<String, Object> result = new HashMap<>();
            result.put("sourceId", id);
            result.put("newId", newTemplateId);
            result.put("newName", newName);
            
            return Result.success(result, "复制模板成功");
        } catch (Exception e) {
            return Result.error("复制模板失败：" + e.getMessage());
        }
    }
    
    /**
     * 批量更新模板状态
     * @param request 请求参数
     * @return 更新结果
     */
    @PutMapping("/batch-status")
    public Result<Map<String, Object>> batchUpdateStatus(@RequestBody Map<String, Object> request) {
        try {
            @SuppressWarnings("unchecked")
            List<Long> templateIds = (List<Long>) request.get("templateIds");
            Boolean isEnabled = (Boolean) request.get("isEnabled");
            
            if (templateIds == null || templateIds.isEmpty()) {
                return Result.error("模板ID列表不能为空");
            }
            if (isEnabled == null) {
                return Result.error("状态参数不能为空");
            }
            
            int affectedRows = printTemplateService.batchUpdateStatus(templateIds, isEnabled);
            
            Map<String, Object> result = new HashMap<>();
            result.put("affectedRows", affectedRows);
            result.put("templateIds", templateIds);
            result.put("isEnabled", isEnabled);
            
            return Result.success(result, "批量更新模板状态成功");
        } catch (Exception e) {
            return Result.error("批量更新模板状态失败：" + e.getMessage());
        }
    }
    
    /**
     * 获取模板使用统计
     * @param id 模板ID
     * @param dateStart 开始日期（可选）
     * @param dateEnd 结束日期（可选）
     * @return 使用统计
     */
    @GetMapping("/{id}/usage-stats")
    public Result<Map<String, Object>> getTemplateUsageStats(
            @PathVariable("id") Long id,
            @RequestParam(value = "dateStart", required = false) String dateStart,
            @RequestParam(value = "dateEnd", required = false) String dateEnd) {
        try {
            Map<String, Object> stats = printTemplateService.getTemplateUsageStats(id, dateStart, dateEnd);
            return Result.success(stats, "获取模板使用统计成功");
        } catch (Exception e) {
            return Result.error("获取模板使用统计失败：" + e.getMessage());
        }
    }
    
    /**
     * 验证模板内容
     * @param request 请求参数
     * @return 验证结果
     */
    @PostMapping("/validate")
    public Result<Map<String, Object>> validateTemplate(@RequestBody Map<String, Object> request) {
        try {
            String content = (String) request.get("content");
            String type = (String) request.get("type");
            
            if (content == null || content.trim().isEmpty()) {
                return Result.error("模板内容不能为空");
            }
            if (type == null || type.trim().isEmpty()) {
                return Result.error("模板类型不能为空");
            }
            
            Map<String, Object> result = printTemplateService.validateTemplate(content, type);
            return Result.success(result, "模板验证完成");
        } catch (Exception e) {
            return Result.error("模板验证失败：" + e.getMessage());
        }
    }
    
    /**
     * 获取模板类型列表
     * @return 类型列表
     */
    @GetMapping("/types")
    public Result<List<Map<String, Object>>> getTemplateTypes() {
        try {
            List<Map<String, Object>> types = List.of(
                Map.of("value", "order", "label", "订单小票", "description", "用于打印订单详情的小票"),
                Map.of("value", "receipt", "label", "收据", "description", "用于打印支付收据"),
                Map.of("value", "label", "label", "标签", "description", "用于打印菜品或其他标签")
            );
            return Result.success(types, "获取模板类型成功");
        } catch (Exception e) {
            return Result.error("获取模板类型失败：" + e.getMessage());
        }
    }
    
    /**
     * 获取纸张大小列表
     * @return 纸张大小列表
     */
    @GetMapping("/paper-sizes")
    public Result<List<Map<String, Object>>> getPaperSizes() {
        try {
            List<Map<String, Object>> sizes = List.of(
                Map.of("value", "58mm", "label", "58mm", "description", "热敏打印机常用尺寸"),
                Map.of("value", "80mm", "label", "80mm", "description", "热敏打印机常用尺寸"),
                Map.of("value", "A4", "label", "A4", "description", "标准A4纸张"),
                Map.of("value", "A5", "label", "A5", "description", "标准A5纸张")
            );
            return Result.success(sizes, "获取纸张大小成功");
        } catch (Exception e) {
            return Result.error("获取纸张大小失败：" + e.getMessage());
        }
    }
    
    /**
     * 获取打印机类型列表
     * @return 打印机类型列表
     */
    @GetMapping("/printer-types")
    public Result<List<Map<String, Object>>> getPrinterTypes() {
        try {
            List<Map<String, Object>> types = List.of(
                Map.of("value", "thermal", "label", "热敏打印机", "description", "适用于小票打印"),
                Map.of("value", "inkjet", "label", "喷墨打印机", "description", "适用于彩色打印"),
                Map.of("value", "laser", "label", "激光打印机", "description", "适用于高质量文档打印")
            );
            return Result.success(types, "获取打印机类型成功");
        } catch (Exception e) {
            return Result.error("获取打印机类型失败：" + e.getMessage());
        }
    }
} 