package com.example.demo03.controller;

import com.example.demo03.constant.ImagePathConstants;
import com.example.demo03.dto.WindowUpdateDTO;
import com.example.demo03.entity.Window;
import com.example.demo03.service.WindowService;
import com.example.demo03.service.WindowInfoService;
import com.example.demo03.util.MinioImageUploadUtil;
import com.minio.service.FileStorageService;
import com.minio.vo.FileUploadResult;
import com.result.Result;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.*;

/**
 * 移动端窗口管理控制器
 * 移植admin模块的完整功能
 */
@RestController
@RequestMapping("/api/mobile/windows")
@CrossOrigin(origins = "*")
@Tag(name = "移动端窗口管理", description = "窗口管理相关接口")
public class MobileWindowController {
    
    @Autowired
    private WindowService windowService;
    
    @Autowired
    private WindowInfoService windowInfoService;
    
    @Autowired
    private FileStorageService fileStorageService;
    
    @Autowired
    private MinioImageUploadUtil imageUploadUtil;
    
    private ObjectMapper objectMapper = new ObjectMapper();
    
    /**
     * 根据ID获取窗口详情
     * @param id 窗口ID
     * @return 窗口详情
     */
    @GetMapping("/{id}")
    public Result<Map<String, Object>> getWindowDetail(@PathVariable("id") Long id) {
        try {
            Map<String, Object> window = windowService.getWindowDetail(id);
            return Result.success(window, "获取窗口详情成功");
        } catch (Exception e) {
            return Result.error("获取窗口详情失败：" + e.getMessage());
        }
    }
    
    /**
     * 获取窗口完整信息（包含余额统计）
     * @param id 窗口ID
     * @return 窗口完整信息
     */
    @GetMapping("/{id}/full-info")
    public Result<Map<String, Object>> getWindowFullInfo(@PathVariable("id") Long id) {
        try {
            return windowInfoService.getWindowFullInfo(id);
        } catch (Exception e) {
            return Result.error("获取窗口完整信息失败：" + e.getMessage());
        }
    }
    
    /**
     * 获取窗口今日统计
     * @param id 窗口ID
     * @return 今日统计
     */
    @GetMapping("/{id}/today-stats")
    public Result<Map<String, Object>> getWindowTodayStats(@PathVariable("id") Long id) {
        try {
            Map<String, Object> stats = windowService.getWindowTodayStats(id);
            return Result.success(stats, "获取窗口今日统计成功");
        } catch (Exception e) {
            return Result.error("获取窗口今日统计失败：" + e.getMessage());
        }
    }
    
    /**
     * 获取窗口订单状态统计
     * @param id 窗口ID
     * @return 状态统计
     */
    @GetMapping("/{id}/status-count")
    public Result<List<Map<String, Object>>> getWindowOrderStatusCount(@PathVariable("id") Long id) {
        try {
            List<Map<String, Object>> statusCount = windowService.getWindowOrderStatusCount(id);
            return Result.success(statusCount, "获取窗口订单状态统计成功");
        } catch (Exception e) {
            return Result.error("获取窗口订单状态统计失败：" + e.getMessage());
        }
    }
    
    /**
     * 更新窗口信息
     * @param id 窗口ID
     * @param request 更新请求
     * @return 更新结果
     */
    @PutMapping("/{id}")
    public Result<String> updateWindow(@PathVariable("id") Long id, @RequestBody Map<String, Object> request) {
        try {
            String name = (String) request.get("name");
            String windowType = (String) request.get("windowType");
            String position = (String) request.get("position");
            String contactPhone = (String) request.get("contactPhone");
            String operatingHours = (String) request.get("operatingHours");
            String description = (String) request.get("description");
            
            boolean success = windowService.updateWindowComprehensive(id, name, windowType, position,
                    contactPhone, operatingHours, description);
            
            if (success) {
                return Result.success("更新窗口信息成功");
            } else {
                return Result.error("更新窗口信息失败");
            }
        } catch (Exception e) {
            return Result.error("更新窗口信息失败：" + e.getMessage());
        }
    }
    
    /**
     * 综合更新窗口信息（包含文件上传）
     * @param id 窗口ID
     * @param name 窗口名称
     * @param windowType 窗口类型
     * @param position 位置
     * @param contactPhone 联系电话
     * @param operatingHours 营业时间
     * @param description 描述
     * @param file 图片文件
     * @return 更新结果
     */
    @PostMapping("/{id}/comprehensive")
    public Result<Map<String, Object>> updateWindowComprehensive(
            @PathVariable("id") Long id,
            @RequestParam(value = "name", required = false) String name,
            @RequestParam(value = "windowType", required = false) String windowType,
            @RequestParam(value = "position", required = false) String position,
            @RequestParam(value = "contactPhone", required = false) String contactPhone,
            @RequestParam(value = "operatingHours", required = false) String operatingHours,
            @RequestParam(value = "description", required = false) String description,
            @RequestParam(value = "file", required = false) MultipartFile file) {
        try {
            System.out.println("=== 综合更新窗口信息开始 ===");
            System.out.println("窗口ID: " + id);
            System.out.println("窗口名称: " + name);
            System.out.println("窗口类型: " + windowType);
            System.out.println("位置: " + position);
            System.out.println("联系电话: " + contactPhone);
            System.out.println("营业时间: " + operatingHours);
            System.out.println("描述: " + description);
            System.out.println("文件是否为空: " + (file == null ? "是" : "否"));
            if (file != null) {
                System.out.println("文件名: " + file.getOriginalFilename());
                System.out.println("文件大小: " + file.getSize());
                System.out.println("文件类型: " + file.getContentType());
            }
            
            Map<String, Object> result = new HashMap<>();
            
            // 更新窗口基本信息
            if (name != null || windowType != null || position != null || contactPhone != null ||
                operatingHours != null || description != null) {
                
                System.out.println("开始更新窗口基本信息...");
                boolean updateSuccess = windowService.updateWindowComprehensive(
                    id, name, windowType, position, contactPhone, operatingHours, description
                );
                
                System.out.println("窗口基本信息更新结果: " + updateSuccess);
                if (!updateSuccess) {
                    return Result.error("更新窗口信息失败");
                }
            }
            
            // 处理图片上传
            if (file != null && !file.isEmpty()) {
                try {
                    System.out.println("开始处理图片上传...");
                    
                    // 验证图片文件
                    imageUploadUtil.validateImageFile(file);
                    System.out.println("图片文件验证通过");
                    
                    // 生成文件名
                    String fileName = imageUploadUtil.generateUniqueFileName(file.getOriginalFilename(), "window");
                    String uploadPath = ImagePathConstants.WINDOW_IMAGES;
                    System.out.println("生成的文件名: " + fileName);
                    System.out.println("上传路径: " + uploadPath);
                    
                    // 上传到MinIO
                    FileUploadResult uploadResult = fileStorageService.uploadFile(file, uploadPath, fileName);
                    System.out.println("MinIO上传成功，文件URL: " + uploadResult.getFileUrl());
                    
                    // 更新窗口的图片URL到数据库
                    boolean imageUpdateSuccess = windowService.updateWindowImage(id, uploadResult.getFileUrl());
                    System.out.println("数据库更新结果: " + imageUpdateSuccess);
                    
                    if (!imageUpdateSuccess) {
                        System.out.println("数据库更新失败！");
                        return Result.error("图片上传成功但更新数据库失败");
                    }
                    
                    result.put("imageUrl", uploadResult.getFileUrl());
                    result.put("fileName", uploadResult.getFileName());
                    result.put("fileSize", uploadResult.getFileSize());
                    System.out.println("图片上传完成，返回URL: " + uploadResult.getFileUrl());
                    
                } catch (Exception e) {
                    System.out.println("图片上传失败: " + e.getMessage());
                    e.printStackTrace();
                    return Result.error("图片上传失败：" + e.getMessage());
                }
            } else {
                System.out.println("没有选择文件，跳过图片上传");
            }
            
            System.out.println("=== 综合更新窗口信息完成 ===");
            return Result.success(result, "更新成功");
            
        } catch (Exception e) {
            System.out.println("综合更新失败: " + e.getMessage());
            e.printStackTrace();
            return Result.error("综合更新失败：" + e.getMessage());
        }
    }
    
    /**
     * 根据餐厅和楼层获取窗口列表
     * @param restaurantId 餐厅ID
     * @param floor 楼层
     * @return 窗口列表
     */
    @GetMapping("/restaurant/{restaurantId}/floor/{floor}")
    public Result<List<Map<String, Object>>> getWindowsByRestaurantAndFloor(
            @PathVariable("restaurantId") Long restaurantId,
            @PathVariable("floor") Integer floor) {
        try {
            List<Map<String, Object>> windows = windowService.getWindowsByRestaurantAndFloor(restaurantId, floor);
            return Result.success(windows, "获取餐厅楼层窗口列表成功");
        } catch (Exception e) {
            return Result.error("获取餐厅楼层窗口列表失败：" + e.getMessage());
        }
    }
    
    /**
     * 获取热门窗口列表
     * @param limit 限制数量
     * @return 热门窗口列表
     */
    @GetMapping("/popular")
    public Result<List<Map<String, Object>>> getPopularWindows(
            @RequestParam(value = "limit", defaultValue = "10") Integer limit) {
        try {
            List<Map<String, Object>> windows = windowService.getPopularWindows(limit);
            return Result.success(windows, "获取热门窗口列表成功");
        } catch (Exception e) {
            return Result.error("获取热门窗口列表失败：" + e.getMessage());
        }
    }
    
    /**
     * 获取活跃窗口列表
     * @return 活跃窗口列表
     */
    @GetMapping("/active")
    public Result<List<Map<String, Object>>> getActiveWindows() {
        try {
            List<Map<String, Object>> windows = windowService.getActiveWindowsWithStats();
            return Result.success(windows, "获取活跃窗口列表成功");
        } catch (Exception e) {
            return Result.error("获取活跃窗口列表失败：" + e.getMessage());
        }
    }
    
    /**
     * 更新窗口状态
     * @param id 窗口ID
     * @param request 状态更新请求
     * @return 更新结果
     */
    @PutMapping("/{id}/status")
    public Result<String> updateWindowStatus(@PathVariable("id") Long id, @RequestBody Map<String, Object> request) {
        try {
            String status = (String) request.get("status");
            if (status == null || status.trim().isEmpty()) {
                return Result.error("状态不能为空");
            }
            
            boolean success = windowService.updateStatus(id, status);
            if (success) {
                return Result.success("更新窗口状态成功");
            } else {
                return Result.error("更新窗口状态失败");
            }
        } catch (Exception e) {
            return Result.error("更新窗口状态失败：" + e.getMessage());
        }
    }
    
    /**
     * 根据餐厅ID获取窗口列表
     * @param restaurantId 餐厅ID
     * @return 窗口列表
     */
    @GetMapping("/restaurant/{restaurantId}")
    public Result<List<Window>> getWindowsByRestaurantId(@PathVariable("restaurantId") Long restaurantId) {
        try {
            List<Window> windows = windowService.getByRestaurantId(restaurantId);
            // 处理每个窗口的营业时间显示
            for (Window window : windows) {
                parseBusinessHours(window);
            }
            return Result.success(windows, "获取窗口列表成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 获取所有窗口列表（带查询条件）
     * @param restaurantId 餐厅ID（可选）
     * @param status 状态（可选）
     * @param windowType 窗口类型（可选）
     * @param keyword 关键词搜索（可选）
     * @return 窗口列表
     */
    @GetMapping
    public Result<List<Window>> getAllWindows(
            @RequestParam(value = "restaurantId", required = false) Long restaurantId,
            @RequestParam(value = "status", required = false) String status,
            @RequestParam(value = "windowType", required = false) String windowType,
            @RequestParam(value = "keyword", required = false) String keyword) {
        try {
            Map<String, Object> params = new HashMap<>();
            if (restaurantId != null) params.put("restaurant_id", restaurantId);
            if (status != null) params.put("status", status);
            if (windowType != null) params.put("window_type", windowType);
            if (keyword != null) params.put("keyword", keyword);
            
            List<Window> windows = windowService.getAllWindows(params);
            // 处理每个窗口的营业时间显示
            for (Window window : windows) {
                parseBusinessHours(window);
            }
            return Result.success(windows, "获取窗口列表成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 获取活跃窗口列表（状态为open的窗口）
     * @param restaurantId 餐厅ID
     * @return 活跃窗口列表
     */
    @GetMapping("/restaurant/{restaurantId}/active")
    public Result<List<Window>> getActiveWindows(@PathVariable("restaurantId") Long restaurantId) {
        try {
            List<Window> activeWindows = windowService.getActiveWindows(restaurantId);
            // 处理每个窗口的营业时间显示
            for (Window window : activeWindows) {
                parseBusinessHours(window);
            }
            return Result.success(activeWindows, "获取活跃窗口列表成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 获取窗口状态统计
     * @param restaurantId 餐厅ID
     * @return 统计数据
     */
    @GetMapping("/restaurant/{restaurantId}/statistics")
    public Result<Map<String, Object>> getWindowStatistics(@PathVariable("restaurantId") Long restaurantId) {
        try {
            Map<String, Long> statusStats = windowService.getWindowStatusStatistics(restaurantId);
            Map<String, Object> result = new HashMap<>(statusStats);
            return Result.success(result, "获取窗口状态统计成功");
        } catch (Exception e) {
            return Result.error("获取窗口状态统计失败：" + e.getMessage());
        }
    }
    
    /**
     * 获取窗口容量统计
     * @param restaurantId 餐厅ID
     * @return 容量统计数据
     */
    @GetMapping("/restaurant/{restaurantId}/capacity")
    public Result<Map<String, Object>> getCapacityStatistics(@PathVariable("restaurantId") Long restaurantId) {
        try {
            Map<String, Object> capacityStats = windowService.getCapacityStatistics(restaurantId);
            return Result.success(capacityStats, "获取容量统计成功");
        } catch (Exception e) {
            return Result.error("获取容量统计失败：" + e.getMessage());
        }
    }
    
    /**
     * 检查窗口编码是否可用
     * @param code 窗口编码
     * @param excludeId 排除的窗口ID
     * @return 检查结果
     */
    @GetMapping("/check-code")
    public Result<Boolean> checkCodeAvailability(
            @RequestParam("code") String code,
            @RequestParam(value = "excludeId", required = false) Long excludeId) {
        try {
            boolean available = windowService.isCodeAvailable(code, excludeId);
            String message = available ? "窗口编码可用" : "窗口编码已存在";
            return Result.success(available, message);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 获取窗口类型列表
     * @return 窗口类型列表
     */
    @GetMapping("/types")
    public Result<List<Map<String, String>>> getWindowTypes() {
        try {
            List<Map<String, String>> types = new ArrayList<>();
            
            // 定义窗口类型
            String[] typeValues = {
                "中式快餐", "西式快餐", "面食窗口", "饮品窗口", 
                "小吃窗口", "清真窗口", "素食窗口", "其他"
            };
            
            for (String type : typeValues) {
                Map<String, String> typeMap = new HashMap<>();
                typeMap.put("label", type);
                typeMap.put("value", type);
                types.add(typeMap);
            }
            
            return Result.success(types, "获取窗口类型列表成功");
        } catch (Exception e) {
            return Result.error("获取窗口类型列表失败：" + e.getMessage());
        }
    }
    
    /**
     * 上传窗口图片
     * @param id 窗口ID
     * @param file 图片文件
     * @return 上传结果
     */
    @PostMapping(value = "/{id}/image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Result<Map<String, Object>> uploadWindowImage(
            @PathVariable("id") Long id,
            @RequestParam("file") MultipartFile file) {
        try {
            System.out.println("=== 开始上传窗口图片 ===");
            System.out.println("窗口ID: " + id);
            System.out.println("文件名: " + file.getOriginalFilename());
            System.out.println("文件大小: " + file.getSize());
            System.out.println("文件类型: " + file.getContentType());
            
            // 验证图片文件
            imageUploadUtil.validateImageFile(file);
            System.out.println("图片文件验证通过");
            
            // 生成文件名
            String fileName = imageUploadUtil.generateUniqueFileName(file.getOriginalFilename(), "window");
            String uploadPath = ImagePathConstants.WINDOW_IMAGES;
            System.out.println("生成的文件名: " + fileName);
            System.out.println("上传路径: " + uploadPath);
            
            // 上传到MinIO
            FileUploadResult uploadResult = fileStorageService.uploadFile(file, uploadPath, fileName);
            System.out.println("MinIO上传成功，文件URL: " + uploadResult.getFileUrl());
            
            // 更新窗口的图片URL到数据库
            boolean imageUpdateSuccess = windowService.updateWindowImage(id, uploadResult.getFileUrl());
            System.out.println("数据库更新结果: " + imageUpdateSuccess);
            
            if (!imageUpdateSuccess) {
                System.out.println("数据库更新失败！");
                return Result.error("图片上传成功但更新数据库失败");
            }
            
            // 构建返回数据
            Map<String, Object> result = new HashMap<>();
            result.put("imageUrl", uploadResult.getFileUrl());
            result.put("fileName", uploadResult.getFileName());
            result.put("fileSize", uploadResult.getFileSize());
            result.put("originalName", uploadResult.getOriginalName());
            
            System.out.println("=== 窗口图片上传完成 ===");
            return Result.success(result, "窗口图片上传成功");
            
        } catch (Exception e) {
            System.out.println("图片上传失败: " + e.getMessage());
            e.printStackTrace();
            return Result.error("图片上传失败：" + e.getMessage());
        }
    }
    
    // ==================== 私有辅助方法 ====================
    
    /**
     * 处理营业时间：将openTime和closeTime转换为businessHours
     */
    private void processBusinessHours(Window window) {
        try {
            if (window.getOpenTime() != null || window.getCloseTime() != null) {
                Map<String, String> businessHours = new HashMap<>();
                businessHours.put("openTime", window.getOpenTime());
                businessHours.put("closeTime", window.getCloseTime());
                
                // 将Map转换为JSON字符串存储到businessHours字段
                String jsonString = objectMapper.writeValueAsString(businessHours);
                window.setBusinessHours(jsonString);
            }
        } catch (Exception e) {
            // 如果转换失败，保持原值
            System.err.println("处理营业时间失败: " + e.getMessage());
        }
    }
    
    /**
     * 解析营业时间：将businessHours转换为openTime和closeTime
     */
    private void parseBusinessHours(Window window) {
        try {
            if (window.getBusinessHours() != null) {
                String businessHoursStr = window.getBusinessHours().toString();
                if (businessHoursStr != null && !businessHoursStr.isEmpty()) {
                    @SuppressWarnings("unchecked")
                    Map<String, Object> businessHours = objectMapper.readValue(businessHoursStr, Map.class);
                    
                    // 处理新格式：{"periods": [{"startTime": "10:00", "endTime": "13:30"}]}
                    if (businessHours.containsKey("periods")) {
                        @SuppressWarnings("unchecked")
                        List<Map<String, String>> periods = (List<Map<String, String>>) businessHours.get("periods");
                        if (periods != null && !periods.isEmpty()) {
                            Map<String, String> firstPeriod = periods.get(0);
                            window.setOpenTime(firstPeriod.get("startTime"));
                            window.setCloseTime(firstPeriod.get("endTime"));
                            return;
                        }
                    }
                    
                    // 处理旧格式：{"openTime": "10:00", "closeTime": "13:30"}
                    if (businessHours.containsKey("openTime") && businessHours.containsKey("closeTime")) {
                        window.setOpenTime((String) businessHours.get("openTime"));
                        window.setCloseTime((String) businessHours.get("closeTime"));
                        return;
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("解析营业时间失败: " + e.getMessage());
            e.printStackTrace();
        }
        
        // 如果解析失败，设置为null
        window.setOpenTime(null);
        window.setCloseTime(null);
    }
} 