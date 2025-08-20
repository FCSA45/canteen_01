package com.example.demo01.controller.MaterialRecords;

import com.example.demo01.service.InventoryService;
import com.result.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 库存记录操作controller
 */
@RestController
@RequestMapping("/admin/material-records")
@RequiredArgsConstructor
@Tag(name = "库存操作记录", description = "物料入库、出库等操作记录")
public class MaterialRecordsController {
    
    private final InventoryService inventoryService;
    
    @GetMapping("/{materialId}")
    @Operation(summary = "获取物料操作记录", description = "获取指定物料的操作记录")
    public Result getMaterialRecords(
            @PathVariable Long materialId,
            @RequestParam(value = "page", defaultValue = "1") Integer page,
            @RequestParam(value = "limit", defaultValue = "10") Integer limit) {
        return inventoryService.getInventoryRecords(materialId, page, limit);
    }
}
