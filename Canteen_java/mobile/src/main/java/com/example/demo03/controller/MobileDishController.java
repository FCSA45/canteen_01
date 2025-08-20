package com.example.demo03.controller;


import com.example.demo03.service.DishesService;
import com.example.demo03.service.DishCategoriesService;
import com.example.demo03.constant.ImagePathConstants;
import com.example.demo03.util.MinioImageUploadUtil;
import com.minio.service.FileStorageService;
import com.minio.vo.FileUploadResult;
import com.result.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 移动端菜品管理控制器
 * 提供菜品的增删改查、状态管理、分类管理等功能
 * 
 * @author AI Assistant
 * @since 2024-12-20
 */
@Slf4j
@RestController
@RequestMapping("/api/mobile/dish")
@Tag(name = "移动端菜品管理", description = "窗口端菜品管理接口")
@CrossOrigin(origins = "*")
public class MobileDishController {

    @Autowired
    private DishesService dishesService;

    @Autowired
    private DishCategoriesService dishCategoriesService;

    @Autowired
    private FileStorageService fileStorageService;

    @Autowired
    private MinioImageUploadUtil imageUploadUtil;

    // ==================== 菜品图片管理接口 ====================

    /**
     * 上传菜品图片
     * @param file 图片文件
     * @param dishName 菜品名称（可选，用于指定文件名）
     * @return 上传结果
     */
    @PostMapping("/upload-image")
    @Operation(summary = "上传菜品图片", description = "上传菜品图片到MinIO，路径与admin端保持一致")
    public Result<Map<String, Object>> uploadDishImage(
            @Parameter(description = "图片文件")
            @RequestParam("file") MultipartFile file,
            @Parameter(description = "菜品名称（可选，用于指定文件名）")
            @RequestParam(value = "dishName", required = false) String dishName) {
        try {
            // 验证图片文件
            imageUploadUtil.validateImageFile(file);
            
            // 生成唯一文件名
            String fileName;
            if (dishName != null && !dishName.trim().isEmpty()) {
                // 如果提供了菜品名称，使用菜品名称作为前缀
                fileName = imageUploadUtil.generateUniqueFileName(file.getOriginalFilename(), 
                    dishName.replaceAll("[^a-zA-Z0-9\\u4e00-\\u9fa5]", "_"));
            } else {
                // 否则使用默认前缀
                fileName = imageUploadUtil.generateUniqueFileName(file.getOriginalFilename(), "dish");
            }
            
            // 上传到MinIO的菜品图片目录（与admin端路径一致）
            FileUploadResult result = fileStorageService.uploadFile(file, ImagePathConstants.DISH_IMAGES, fileName);
            
            // 构建返回数据
            Map<String, Object> data = new HashMap<>();
            data.put("url", result.getFileUrl());
            data.put("fileName", result.getFileName());
            data.put("originalName", result.getOriginalName());
            data.put("fileSize", result.getFileSize());
            data.put("objectName", result.getObjectName());
            
            log.info("移动端菜品图片上传成功 - 文件名: {}, URL: {}", fileName, result.getFileUrl());
            return Result.success(data, "菜品图片上传成功");
        } catch (Exception e) {
            log.error("移动端菜品图片上传失败", e);
            return Result.error("菜品图片上传失败：" + e.getMessage());
        }
    }

    /**
     * 删除菜品图片
     * @param imageUrl 图片URL
     * @return 删除结果
     */
    @DeleteMapping("/delete-image")
    @Operation(summary = "删除菜品图片", description = "从MinIO删除菜品图片")
    public Result<String> deleteDishImage(
            @Parameter(description = "图片URL")
            @RequestParam("imageUrl") String imageUrl) {
        try {
            // 从URL中提取object name
            String objectName = imageUploadUtil.extractObjectNameFromUrl(imageUrl);
            if (objectName == null) {
                return Result.error("无效的图片URL");
            }
            
            // 删除文件
            boolean success = fileStorageService.deleteFile(objectName);
            if (success) {
                log.info("移动端菜品图片删除成功 - Object: {}", objectName);
                return Result.success("菜品图片删除成功");
            } else {
                log.warn("移动端菜品图片删除失败 - Object: {}", objectName);
                return Result.error("菜品图片删除失败：文件不存在或删除失败");
            }
        } catch (Exception e) {
            log.error("移动端菜品图片删除失败", e);
            return Result.error("菜品图片删除失败：" + e.getMessage());
        }
    }

    // ==================== 菜品管理接口 ====================

    /**
     * 获取菜品列表
     * @param windowId 窗口ID
     * @param page 页码
     * @param size 每页大小
     * @param keyword 搜索关键词
     * @param categoryId 分类ID
     * @param isAvailable 是否在售
     * @return 菜品列表
     */
    @GetMapping("/dishes")
    @Operation(summary = "获取菜品列表", description = "分页获取指定窗口的菜品列表，支持搜索和筛选")
    public Result<Map<String, Object>> getDishes(
            @Parameter(description = "窗口ID") 
            @RequestParam("window_id") Long windowId,
            @Parameter(description = "页码，从1开始") 
            @RequestParam(value = "page", defaultValue = "1") Integer page,
            @Parameter(description = "每页大小") 
            @RequestParam(value = "size", defaultValue = "20") Integer size,
            @Parameter(description = "搜索关键词") 
            @RequestParam(value = "keyword", required = false) String keyword,
            @Parameter(description = "分类ID") 
            @RequestParam(value = "category_id", required = false) Long categoryId,
            @Parameter(description = "是否在售") 
            @RequestParam(value = "is_available", required = false) String isAvailable) {
        
        try {
            Map<String, Object> params = new HashMap<>();
            params.put("window_id", windowId);
            params.put("page", page);
            params.put("size", size);
            params.put("keyword", keyword);
            params.put("category_id", categoryId);
            params.put("is_available", isAvailable);
            
            Map<String, Object> result = dishesService.getDishesWithPagination(params);
            
            return Result.success(result, "获取菜品列表成功");
        } catch (Exception e) {
            log.error("获取菜品列表失败", e);
            return Result.error("获取菜品列表失败：" + e.getMessage());
        }
    }

    /**
     * 创建新菜品
     * @param dishData 菜品数据
     * @return 创建结果
     */
    @PostMapping("/dishes")
    @Operation(summary = "创建菜品", description = "添加新的菜品")
    public Result<Map<String, Object>> createDish(@RequestBody Map<String, Object> dishData) {
        try {
            Map<String, Object> result = dishesService.createDish(dishData);
            return Result.success(result, "创建菜品成功");
        } catch (Exception e) {
            log.error("创建菜品失败", e);
            return Result.error("创建菜品失败：" + e.getMessage());
        }
    }

    /**
     * 更新菜品信息
     * @param dishId 菜品ID
     * @param dishData 菜品数据
     * @return 更新结果
     */
    @PutMapping("/dishes/{dishId}")
    @Operation(summary = "更新菜品", description = "更新指定菜品的信息")
    public Result<Map<String, Object>> updateDish(
            @Parameter(description = "菜品ID") 
            @PathVariable("dishId") Long dishId,
            @RequestBody Map<String, Object> dishData) {
        
        try {
            dishData.put("id", dishId);
            Map<String, Object> result = dishesService.updateDish(dishData);
            return Result.success(result, "更新菜品成功");
        } catch (Exception e) {
            log.error("更新菜品失败", e);
            return Result.error("更新菜品失败：" + e.getMessage());
        }
    }

    /**
     * 删除菜品
     * @param dishId 菜品ID
     * @return 删除结果
     */
    @DeleteMapping("/dishes/{dishId}")
    @Operation(summary = "删除菜品", description = "删除指定的菜品")
    public Result<Map<String, Object>> deleteDish(
            @Parameter(description = "菜品ID") 
            @PathVariable("dishId") Long dishId) {
        
        try {
            dishesService.deleteDish(dishId);
            return Result.success(Map.of("id", dishId), "删除菜品成功");
        } catch (Exception e) {
            log.error("删除菜品失败", e);
            return Result.error("删除菜品失败：" + e.getMessage());
        }
    }

    /**
     * 获取菜品详情
     * @param dishId 菜品ID
     * @return 菜品详情
     */
    @GetMapping("/dishes/{dishId}")
    @Operation(summary = "获取菜品详情", description = "获取指定菜品的详细信息")
    public Result<Map<String, Object>> getDishDetail(
            @Parameter(description = "菜品ID") 
            @PathVariable("dishId") Long dishId) {
        
        try {
            Map<String, Object> dish = dishesService.getDishDetail(dishId);
            return Result.success(dish, "获取菜品详情成功");
        } catch (Exception e) {
            log.error("获取菜品详情失败", e);
            return Result.error("获取菜品详情失败：" + e.getMessage());
        }
    }

    /**
     * 更新菜品状态
     * @param dishId 菜品ID
     * @param statusData 状态数据
     * @return 更新结果
     */
    @PutMapping("/dishes/{dishId}/status")
    @Operation(summary = "更新菜品状态", description = "更新菜品的在售状态")
    public Result<Map<String, Object>> updateDishStatus(
            @Parameter(description = "菜品ID") 
            @PathVariable("dishId") Long dishId,
            @RequestBody Map<String, Object> statusData) {
        
        try {
            Boolean isAvailable = (Boolean) statusData.get("is_available");
            Map<String, Object> result = dishesService.updateDishStatus(dishId, isAvailable);
            return Result.success(result, "更新菜品状态成功");
        } catch (Exception e) {
            log.error("更新菜品状态失败", e);
            return Result.error("更新菜品状态失败：" + e.getMessage());
        }
    }

    /**
     * 获取菜品统计信息
     * @param dishId 菜品ID
     * @return 统计信息
     */
    @GetMapping("/dishes/{dishId}/stats")
    @Operation(summary = "获取菜品统计", description = "获取指定菜品的销售统计信息")
    public Result<Map<String, Object>> getDishStats(
            @Parameter(description = "菜品ID") 
            @PathVariable("dishId") Long dishId) {
        
        try {
            Map<String, Object> stats = dishesService.getDishStatistics(dishId);
            return Result.success(stats, "获取菜品统计成功");
        } catch (Exception e) {
            log.error("获取菜品统计失败", e);
            return Result.error("获取菜品统计失败：" + e.getMessage());
        }
    }

    /**
     * 批量更新菜品
     * @param request 批量更新请求
     * @return 更新结果
     */
    @PutMapping("/dishes/batch-update")
    @Operation(summary = "批量更新菜品", description = "批量更新多个菜品的信息")
    public Result<Map<String, Object>> batchUpdateDishes(@RequestBody Map<String, Object> request) {
        try {
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> dishes = (List<Map<String, Object>>) request.get("dishes");
            Map<String, Object> result = dishesService.batchUpdateDishes(dishes);
            return Result.success(result, "批量更新菜品成功");
        } catch (Exception e) {
            log.error("批量更新菜品失败", e);
            return Result.error("批量更新菜品失败：" + e.getMessage());
        }
    }

    /**
     * 批量删除菜品
     * @param request 批量删除请求
     * @return 删除结果
     */
    @DeleteMapping("/dishes/batch-delete")
    @Operation(summary = "批量删除菜品", description = "批量删除多个菜品")
    public Result<Map<String, Object>> batchDeleteDishes(@RequestBody Map<String, Object> request) {
        try {
            @SuppressWarnings("unchecked")
            List<Long> dishIds = (List<Long>) request.get("dish_ids");
            Map<String, Object> result = dishesService.batchDeleteDishes(dishIds);
            return Result.success(result, "批量删除菜品成功");
        } catch (Exception e) {
            log.error("批量删除菜品失败", e);
            return Result.error("批量删除菜品失败：" + e.getMessage());
        }
    }

    // ==================== 菜品分类管理接口 ====================

    /**
     * 获取菜品分类列表
     * @param windowId 窗口ID
     * @return 分类列表
     */
    @GetMapping("/categories")
    @Operation(summary = "获取菜品分类", description = "获取指定窗口的菜品分类列表")
    public Result<List<Map<String, Object>>> getCategories(
            @Parameter(description = "窗口ID，可选参数") 
            @RequestParam(value = "window_id", required = false) Long windowId) {
        
        try {
            List<Map<String, Object>> categories = dishCategoriesService.getCategoriesByWindow(windowId);
            return Result.success(categories, "获取菜品分类成功");
        } catch (Exception e) {
            log.error("获取菜品分类失败", e);
            return Result.error("获取菜品分类失败：" + e.getMessage());
        }
    }

    /**
     * 创建菜品分类
     * @param categoryData 分类数据
     * @return 创建结果
     */
    @PostMapping("/categories")
    @Operation(summary = "创建菜品分类", description = "添加新的菜品分类")
    public Result<Map<String, Object>> createCategory(@RequestBody Map<String, Object> categoryData) {
        try {
            Map<String, Object> result = dishCategoriesService.createCategory(categoryData);
            return Result.success(result, "创建菜品分类成功");
        } catch (Exception e) {
            log.error("创建菜品分类失败", e);
            return Result.error("创建菜品分类失败：" + e.getMessage());
        }
    }

    /**
     * 更新菜品分类
     * @param categoryId 分类ID
     * @param categoryData 分类数据
     * @return 更新结果
     */
    @PutMapping("/categories/{categoryId}")
    @Operation(summary = "更新菜品分类", description = "更新指定菜品分类的信息")
    public Result<Map<String, Object>> updateCategory(
            @Parameter(description = "分类ID") 
            @PathVariable("categoryId") Long categoryId,
            @RequestBody Map<String, Object> categoryData) {
        
        try {
            categoryData.put("id", categoryId);
            Map<String, Object> result = dishCategoriesService.updateCategory(categoryData);
            return Result.success(result, "更新菜品分类成功");
        } catch (Exception e) {
            log.error("更新菜品分类失败", e);
            return Result.error("更新菜品分类失败：" + e.getMessage());
        }
    }

    /**
     * 删除菜品分类
     * @param categoryId 分类ID
     * @return 删除结果
     */
    @DeleteMapping("/categories/{categoryId}")
    @Operation(summary = "删除菜品分类", description = "删除指定的菜品分类")
    public Result<Map<String, Object>> deleteCategory(
            @Parameter(description = "分类ID") 
            @PathVariable("categoryId") Long categoryId) {
        
        try {
            dishCategoriesService.deleteCategory(categoryId);
            return Result.success(Map.of("id", categoryId), "删除菜品分类成功");
        } catch (Exception e) {
            log.error("删除菜品分类失败", e);
            return Result.error("删除菜品分类失败：" + e.getMessage());
        }
    }
}
