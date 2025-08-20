package com.example.demo01.controller;

import com.example.demo01.dto.InventoryDTO;
import com.example.demo01.dto.RestockDTO;
import com.example.demo01.service.InventoryService;
import com.result.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
@RequestMapping("/admin/inventory")
@RequiredArgsConstructor
@Tag(name = "库存管理", description = "库存物料的增删改查和出入库操作")
public class InventoryController {

    private final InventoryService inventoryService;

    @GetMapping
    @Operation(summary = "获取库存列表", description = "获取库存列表，支持分页和条件筛选")
    public Result getList(
            @RequestParam(value = "page", defaultValue = "1") Integer page,
            @RequestParam(value = "limit", defaultValue = "10") Integer limit,
            @RequestParam(value = "name", required = false) String name,
            @RequestParam(value = "category", required = false) String category,
            @RequestParam(value = "status", required = false) String status,
            @RequestParam(value = "restaurantId", required = false) Long restaurantId) {
        return inventoryService.getInventoryList(page, limit, name, category, status, restaurantId);
    }

    @PostMapping
    @Operation(summary = "添加物料", description = "添加新的物料到库存")
    public Result add(@RequestBody @Valid InventoryDTO inventoryDTO) {
        return inventoryService.addInventory(inventoryDTO);
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新物料", description = "更新已有物料的信息")
    public Result update(@PathVariable Long id, @RequestBody @Valid InventoryDTO inventoryDTO) {
        inventoryDTO.setId(id);
        return inventoryService.updateInventory(inventoryDTO);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除物料", description = "从库存中删除物料")
    public Result delete(@PathVariable Long id) {
        return inventoryService.deleteInventory(id);
    }
    
    @DeleteMapping("/batch-delete")
    @Operation(summary = "批量删除物料", description = "批量删除选中的物料")
    public Result batchDelete(@RequestBody Long[] ids) {
        return inventoryService.batchDeleteInventory(ids);
    }

    @PostMapping("/{id}/restock")
    @Operation(summary = "物料补货", description = "物料入库补货操作")
    public Result restock(@PathVariable Long id, @RequestBody @Valid RestockDTO restockDTO) {
        return inventoryService.restockInventory(id, restockDTO);
    }

    @PostMapping("/{id}/stock-out")
    @Operation(summary = "物料出库", description = "物料出库操作")
    public Result stockOut(@PathVariable Long id, @RequestBody Map<String, Object> params) {
        Double quantity = Double.parseDouble(params.get("quantity").toString());
        String remark = params.getOrDefault("remark", "").toString();
        return inventoryService.stockOutInventory(id, quantity, remark);
    }

    @PostMapping("/batch-import")
    @Operation(summary = "批量导入", description = "通过Excel批量导入物料数据")
    public Result batchImport(@RequestParam("file") MultipartFile file) {
        return inventoryService.importInventory(file);
    }

    @GetMapping("/template")
    @Operation(summary = "下载导入模板", description = "下载库存物料批量导入的Excel模板文件")
    public void downloadTemplate(HttpServletResponse response) {
        try {
            inventoryService.downloadTemplate(response);
        } catch (Exception e) {
            throw new RuntimeException("下载模板失败: " + e.getMessage());
        }
    }

    @GetMapping("/export")
    @Operation(summary = "导出数据", description = "导出库存数据为Excel")
    public ResponseEntity<Resource> export(
            @RequestParam(value = "all", required = false) Boolean all,
            @RequestParam(value = "name", required = false) String name,
            @RequestParam(value = "category", required = false) String category,
            @RequestParam(value = "status", required = false) String status) {
        
        Resource resource = inventoryService.exportInventory(all, name, category, status);
        
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=inventory_data.xlsx")
                .contentType(MediaType.parseMediaType("application/vnd.ms-excel"))
                .body(resource);
    }

    @GetMapping("/{id}/records")
    @Operation(summary = "获取物料记录", description = "获取物料的出入库历史记录")
    public Result getRecords(
            @PathVariable Long id,
            @RequestParam(value = "page", defaultValue = "1") Integer page,
            @RequestParam(value = "limit", defaultValue = "10") Integer limit) {
        return inventoryService.getInventoryRecords(id, page, limit);
    }

    @GetMapping("/alert-settings")
    @Operation(summary = "获取预警设置", description = "获取库存预警设置")
    public Result getAlertSettings() {
        return inventoryService.getAlertSettings();
    }

    @PutMapping("/alert-settings")
    @Operation(summary = "更新预警设置", description = "更新库存预警设置")
    public Result updateAlertSettings(@RequestBody Map<String, Object> settings) {
        return inventoryService.updateAlertSettings(settings);
    }
    
    @GetMapping("/types")
    @Operation(summary = "获取物料类型字典", description = "获取物料类型字典数据")
    public Result getMaterialTypes() {
        return inventoryService.getMaterialTypes();
    }
    
    @GetMapping("/status-options")
    @Operation(summary = "获取库存状态字典", description = "获取库存状态字典数据") 
    public Result getStatusOptions() {
        return inventoryService.getStatusOptions();
    }
    
    @GetMapping("/restaurants")
    @Operation(summary = "获取餐厅列表", description = "获取所有营业中的餐厅列表")
    public Result getRestaurants() {
        return inventoryService.getRestaurantList();
    }
} 