package com.example.demo01.controller;

import com.result.Result;
import com.example.demo01.entity.ExchangeLocation;
import com.example.demo01.service.ExchangeLocationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;


import java.util.List;
import java.util.Map;
import java.util.HashMap;

/**
 * 兑换地点管理Controller
 */
@Slf4j
@RestController
@RequestMapping("/api/admin/exchange/locations")
@Tag(name = "兑换地点管理", description = "兑换地点的增删改查和关联管理")
@Validated
public class ExchangeLocationController {

    @Autowired
    private ExchangeLocationService exchangeLocationService;

    /**
     * 分页查询兑换地点列表
     */
    @GetMapping
    @Operation(summary = "分页查询兑换地点列表", description = "根据条件分页查询兑换地点列表")
    public Result<Map<String, Object>> getLocationPage(
            @Parameter(description = "地点名称", example = "中央食堂") @RequestParam(required = false) String name,
            @Parameter(description = "地点类型", example = "canteen") @RequestParam(required = false) String locationType,
            @Parameter(description = "状态", example = "active") @RequestParam(required = false) String status,
            @Parameter(description = "关联食堂ID") @RequestParam(required = false) Long canteenId,
            @Parameter(description = "页码", example = "1") @RequestParam(defaultValue = "1") Integer page,
            @Parameter(description = "每页大小", example = "20") @RequestParam(defaultValue = "20") Integer size) {
        
        try {
            Map<String, Object> params = new HashMap<>();
            params.put("name", name != null ? name : "");
            params.put("locationType", locationType != null ? locationType : "");
            params.put("status", status != null ? status : "");
            params.put("canteenId", canteenId);
            params.put("page", page);
            params.put("size", size);

            Map<String, Object> result = exchangeLocationService.getLocationPage(params);
            return Result.success(result);
        } catch (Exception e) {
            log.error("查询兑换地点列表失败", e);
            return Result.error("查询兑换地点列表失败: " + e.getMessage());
        }
    }

    /**
     * 根据ID查询兑换地点详情
     */
    @GetMapping("/{id}")
    @Operation(summary = "查询兑换地点详情", description = "根据ID查询兑换地点详情信息")
    public Result<ExchangeLocation> getLocationById(
            @Parameter(description = "地点ID", required = true) @PathVariable @NotNull Long id) {
        
        try {
            ExchangeLocation location = exchangeLocationService.getLocationById(id);
            if (location == null) {
                return Result.error("兑换地点不存在");
            }
            return Result.success(location);
        } catch (Exception e) {
            log.error("查询兑换地点详情失败: {}", id, e);
            return Result.error("查询兑换地点详情失败: " + e.getMessage());
        }
    }

    /**
     * 添加兑换地点
     */
    @PostMapping
    @Operation(summary = "添加兑换地点", description = "添加新的兑换地点")
    public Result<String> addLocation(@Parameter(description = "兑换地点信息") @RequestBody @Valid ExchangeLocation location) {
        try {
            boolean success = exchangeLocationService.addLocation(location);
            if (success) {
                return Result.success("添加兑换地点成功");
            } else {
                return Result.error("添加兑换地点失败");
            }
        } catch (Exception e) {
            log.error("添加兑换地点失败", e);
            return Result.error("添加兑换地点失败: " + e.getMessage());
        }
    }

    /**
     * 更新兑换地点
     */
    @PutMapping("/{id}")
    @Operation(summary = "更新兑换地点", description = "更新兑换地点信息")
    public Result<String> updateLocation(
            @Parameter(description = "地点ID", required = true) @PathVariable @NotNull Long id,
            @Parameter(description = "兑换地点信息") @RequestBody @Valid ExchangeLocation location) {
        
        try {
            location.setId(id);
            boolean success = exchangeLocationService.updateLocation(location);
            if (success) {
                return Result.success("更新兑换地点成功");
            } else {
                return Result.error("更新兑换地点失败");
            }
        } catch (Exception e) {
            log.error("更新兑换地点失败: {}", id, e);
            return Result.error("更新兑换地点失败: " + e.getMessage());
        }
    }

    /**
     * 删除兑换地点
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "删除兑换地点", description = "删除指定的兑换地点")
    public Result<String> deleteLocation(
            @Parameter(description = "地点ID", required = true) @PathVariable @NotNull Long id) {
        
        try {
            boolean success = exchangeLocationService.deleteLocation(id);
            if (success) {
                return Result.success("删除兑换地点成功");
            } else {
                return Result.error("删除兑换地点失败");
            }
        } catch (Exception e) {
            log.error("删除兑换地点失败: {}", id, e);
            return Result.error("删除兑换地点失败: " + e.getMessage());
        }
    }

    /**
     * 批量删除兑换地点
     */
    @DeleteMapping("/batch")
    @Operation(summary = "批量删除兑换地点", description = "批量删除多个兑换地点")
    public Result<String> batchDeleteLocations(
            @Parameter(description = "地点ID列表") @RequestBody @NotEmpty List<Long> ids) {
        
        try {
            boolean success = exchangeLocationService.batchDeleteLocations(ids);
            if (success) {
                return Result.success("批量删除兑换地点成功");
            } else {
                return Result.error("批量删除兑换地点失败");
            }
        } catch (Exception e) {
            log.error("批量删除兑换地点失败", e);
            return Result.error("批量删除兑换地点失败: " + e.getMessage());
        }
    }

    /**
     * 更新地点状态
     */
    @PutMapping("/{id}/status")
    @Operation(summary = "更新地点状态", description = "更新兑换地点的状态")
    public Result<String> updateLocationStatus(
            @Parameter(description = "地点ID", required = true) @PathVariable @NotNull Long id,
            @Parameter(description = "新状态", required = true, example = "active") @RequestParam @NotEmpty String status) {
        
        try {
            boolean success = exchangeLocationService.updateLocationStatus(id, status);
            if (success) {
                return Result.success("更新地点状态成功");
            } else {
                return Result.error("更新地点状态失败");
            }
        } catch (Exception e) {
            log.error("更新地点状态失败: {}", id, e);
            return Result.error("更新地点状态失败: " + e.getMessage());
        }
    }

    /**
     * 查询所有可用的地点（用于选择列表）
     */
    @GetMapping("/active")
    @Operation(summary = "查询可用地点列表", description = "查询所有状态为active的地点，用于下拉选择")
    public Result<List<Map<String, Object>>> getActiveLocations() {
        try {
            List<Map<String, Object>> locations = exchangeLocationService.getActiveLocations();
            return Result.success(locations);
        } catch (Exception e) {
            log.error("查询可用地点列表失败", e);
            return Result.error("查询可用地点列表失败: " + e.getMessage());
        }
    }

    /**
     * 根据地点类型查询地点列表
     */
    @GetMapping("/type/{locationType}")
    @Operation(summary = "根据类型查询地点", description = "根据地点类型查询地点列表")
    public Result<List<Map<String, Object>>> getLocationsByType(
            @Parameter(description = "地点类型", required = true) @PathVariable @NotEmpty String locationType) {
        
        try {
            List<Map<String, Object>> locations = exchangeLocationService.getLocationsByType(locationType);
            return Result.success(locations);
        } catch (Exception e) {
            log.error("根据类型查询地点失败: {}", locationType, e);
            return Result.error("查询地点失败: " + e.getMessage());
        }
    }

    /**
     * 为物品设置兑换地点
     */
    @PostMapping("/item/{itemId}")
    @Operation(summary = "设置物品兑换地点", description = "为指定物品设置可兑换的地点列表")
    public Result<String> setItemLocations(
            @Parameter(description = "物品ID", required = true) @PathVariable @NotNull Long itemId,
            @Parameter(description = "地点ID列表") @RequestParam @NotEmpty List<Long> locationIds,
            @Parameter(description = "默认地点ID") @RequestParam(required = false) Long defaultLocationId) {
        
        try {
            boolean success = exchangeLocationService.setItemLocations(itemId, locationIds, defaultLocationId);
            if (success) {
                return Result.success("设置物品兑换地点成功");
            } else {
                return Result.error("设置物品兑换地点失败");
            }
        } catch (Exception e) {
            log.error("设置物品兑换地点失败: {}", itemId, e);
            return Result.error("设置物品兑换地点失败: " + e.getMessage());
        }
    }

    /**
     * 根据物品ID查询可用的兑换地点列表
     */
    @GetMapping("/item/{itemId}")
    @Operation(summary = "查询物品兑换地点", description = "查询指定物品的可兑换地点列表")
    public Result<List<Map<String, Object>>> getLocationsByItemId(
            @Parameter(description = "物品ID", required = true) @PathVariable @NotNull Long itemId) {
        
        try {
            List<Map<String, Object>> locations = exchangeLocationService.getLocationsByItemId(itemId);
            return Result.success(locations);
        } catch (Exception e) {
            log.error("查询物品兑换地点失败: {}", itemId, e);
            return Result.error("查询物品兑换地点失败: " + e.getMessage());
        }
    }

    /**
     * 校验地点编码是否唯一
     */
    @GetMapping("/check-code")
    @Operation(summary = "校验地点编码", description = "校验地点编码是否唯一")
    public Result<Boolean> checkLocationCodeUnique(
            @Parameter(description = "地点编码", required = true) @RequestParam @NotEmpty String code,
            @Parameter(description = "排除的地点ID") @RequestParam(required = false) Long excludeId) {
        
        try {
            boolean isUnique = exchangeLocationService.checkLocationCodeUnique(code, excludeId);
            return Result.success(isUnique);
        } catch (Exception e) {
            log.error("校验地点编码失败: {}", code, e);
            return Result.error("校验地点编码失败: " + e.getMessage());
        }
    }
} 