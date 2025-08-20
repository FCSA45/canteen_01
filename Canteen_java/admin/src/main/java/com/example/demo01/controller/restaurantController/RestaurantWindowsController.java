package com.example.demo01.controller.restaurantController;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.demo01.service.WindowsService;
import com.example.demo01.service.WindowStaffUsersService;
import com.example.demo01.constant.ImagePathConstants;
import com.example.demo01.util.MinioImageUploadUtil;
import com.minio.service.FileStorageService;
import com.minio.vo.FileUploadResult;
import com.entity.canteen.Windows;
import com.entity.user.WindowStaffUsers;
import com.result.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * 餐厅窗口管理控制器
 * 
 * @author Admin
 * @since 2024-12-19
 */
@RestController
@RequestMapping("/admin/restaurants")
public class RestaurantWindowsController {

    @Autowired
    private WindowsService windowsService;
    
    @Autowired
    private WindowStaffUsersService windowStaffUsersService;
    
    @Autowired
    private FileStorageService fileStorageService;
    
    @Autowired
    private MinioImageUploadUtil imageUploadUtil;
    
    private ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 获取指定餐厅的窗口列表
     */
    @GetMapping("/{restaurantId}/windows")
    public Result<List<Windows>> getWindows(@PathVariable("restaurantId") Long restaurantId) {
        try {
            QueryWrapper<Windows> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("restaurant_id", restaurantId)
                       .orderByAsc("sort", "id");
            
            List<Windows> windows = windowsService.list(queryWrapper);
            
            // 处理每个窗口的营业时间显示
            for (Windows window : windows) {
                parseBusinessHours(window);
            }
            
            return Result.success(windows);
        } catch (Exception e) {
            return Result.error("获取窗口列表失败: " + e.getMessage());
        }
    }

    /**
     * 获取窗口详情
     */
    @GetMapping("/{restaurantId}/windows/{windowId}")
    public Result<Windows> getWindow(@PathVariable("restaurantId") Long restaurantId, @PathVariable("windowId") Long windowId) {
        try {
            Windows window = windowsService.getById(windowId);
            if (window == null || !window.getRestaurantId().equals(restaurantId)) {
                return Result.error("窗口不存在");
            }
            
            // 解析营业时间
            parseBusinessHours(window);
            
            return Result.success(window);
        } catch (Exception e) {
            return Result.error("获取窗口详情失败: " + e.getMessage());
        }
    }

    /**
     * 创建窗口
     */
    @PostMapping("/{restaurantId}/windows")
    public Result<Windows> createWindow(@PathVariable("restaurantId") Long restaurantId, @RequestBody Windows window) {
        try {
            window.setRestaurantId(restaurantId);
            window.setCreatedAt(new Date());
            window.setUpdatedAt(new Date());
            
            // 处理营业时间
            processBusinessHours(window);
            
            boolean success = windowsService.save(window);
            if (success) {
                return Result.success(window);
            } else {
                return Result.error("创建窗口失败");
            }
        } catch (Exception e) {
            return Result.error("创建窗口失败: " + e.getMessage());
        }
    }

    /**
     * 更新窗口信息
     */
    @PutMapping("/{restaurantId}/windows/{windowId}")
    public Result<Windows> updateWindow(@PathVariable("restaurantId") Long restaurantId, 
                                       @PathVariable("windowId") Long windowId, 
                                       @RequestBody Windows window) {
        try {
            Windows existingWindow = windowsService.getById(windowId);
            if (existingWindow == null || !existingWindow.getRestaurantId().equals(restaurantId)) {
                return Result.error("窗口不存在");
            }

            window.setId(windowId);
            window.setRestaurantId(restaurantId);
            window.setUpdatedAt(new Date());
            window.setCreatedAt(existingWindow.getCreatedAt()); // 保持原创建时间

            // 处理营业时间
            processBusinessHours(window);

            boolean success = windowsService.updateById(window);
            if (success) {
                return Result.success(window);
            } else {
                return Result.error("更新窗口失败");
            }
        } catch (Exception e) {
            return Result.error("更新窗口失败: " + e.getMessage());
        }
    }

    /**
     * 删除窗口
     */
    @DeleteMapping("/{restaurantId}/windows/{windowId}")
    public Result<String> deleteWindow(@PathVariable("restaurantId") Long restaurantId, @PathVariable("windowId") Long windowId) {
        try {
            Windows window = windowsService.getById(windowId);
            if (window == null || !window.getRestaurantId().equals(restaurantId)) {
                return Result.error("窗口不存在");
            }

            boolean success = windowsService.removeById(windowId);
            if (success) {
                return Result.success("删除成功");
            } else {
                return Result.error("删除失败");
            }
        } catch (Exception e) {
            return Result.error("删除窗口失败: " + e.getMessage());
        }
    }

    /**
     * 更新窗口状态
     */
    @PatchMapping("/{restaurantId}/windows/{windowId}/status")
    public Result<String> updateWindowStatus(@PathVariable("restaurantId") Long restaurantId, 
                                           @PathVariable("windowId") Long windowId, 
                                           @RequestBody Windows statusUpdate) {
        try {
            Windows window = windowsService.getById(windowId);
            if (window == null || !window.getRestaurantId().equals(restaurantId)) {
                return Result.error("窗口不存在");
            }

            window.setStatus(statusUpdate.getStatus());
            window.setUpdatedAt(new Date());

            boolean success = windowsService.updateById(window);
            if (success) {
                return Result.success("状态更新成功");
            } else {
                return Result.error("状态更新失败");
            }
        } catch (Exception e) {
            return Result.error("状态更新失败: " + e.getMessage());
        }
    }

    /**
     * 获取窗口状态统计
     */
    @GetMapping("/{restaurantId}/windows/statistics")
    public Result<?> getWindowStatistics(@PathVariable("restaurantId") Long restaurantId) {
        try {
            return Result.success(windowsService.getWindowStatusStatistics(restaurantId));
        } catch (Exception e) {
            return Result.error("获取窗口统计失败: " + e.getMessage());
        }
    }

    /**
     * 获取窗口容量统计
     */
    @GetMapping("/{restaurantId}/windows/capacity")
    public Result<?> getWindowCapacity(@PathVariable("restaurantId") Long restaurantId) {
        try {
            return Result.success(windowsService.getCapacityStatistics(restaurantId));
        } catch (Exception e) {
            return Result.error("获取容量统计失败: " + e.getMessage());
        }
    }

    /**
     * 更新窗口排队信息
     */
    @PatchMapping("/{restaurantId}/windows/{windowId}/queue")
    public Result<String> updateQueueInfo(@PathVariable("restaurantId") Long restaurantId, 
                                         @PathVariable("windowId") Long windowId, 
                                         @RequestBody Windows queueUpdate) {
        try {
            Windows window = windowsService.getById(windowId);
            if (window == null || !window.getRestaurantId().equals(restaurantId)) {
                return Result.error("窗口不存在");
            }

            boolean success = windowsService.updateQueueInfo(windowId, 
                queueUpdate.getQueueCount(), queueUpdate.getAvgWaitTime());
            
            if (success) {
                return Result.success("排队信息更新成功");
            } else {
                return Result.error("排队信息更新失败");
            }
        } catch (Exception e) {
            return Result.error("排队信息更新失败: " + e.getMessage());
        }
    }

    /**
     * 获取活跃窗口列表
     */
    @GetMapping("/{restaurantId}/windows/active")
    public Result<?> getActiveWindows(@PathVariable("restaurantId") Long restaurantId) {
        try {
            return Result.success(windowsService.getActiveWindows(restaurantId));
        } catch (Exception e) {
            return Result.error("获取活跃窗口失败: " + e.getMessage());
        }
    }
    
    /**
     * 处理营业时间：将openTime和closeTime转换为businessHours
     */
    private void processBusinessHours(Windows window) {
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
    private void parseBusinessHours(Windows window) {
        try {
            if (window.getBusinessHours() != null) {
                String businessHoursStr = window.getBusinessHours().toString();
                if (businessHoursStr != null && !businessHoursStr.isEmpty()) {
                    Map<String, String> businessHours = objectMapper.readValue(businessHoursStr, Map.class);
                    window.setOpenTime(businessHours.get("openTime"));
                    window.setCloseTime(businessHours.get("closeTime"));
                }
            }
        } catch (Exception e) {
            // 如果解析失败，设置为null
            window.setOpenTime(null);
            window.setCloseTime(null);
        }
    }
    
    // ==================== 员工管理相关API ====================
    
    /**
     * 获取餐厅的所有员工
     */
    @GetMapping("/{restaurantId}/staff")
    public Result<List<WindowStaffUsers>> getRestaurantStaff(@PathVariable("restaurantId") Long restaurantId) {
        try {
            List<WindowStaffUsers> staffList = windowStaffUsersService.getStaffByRestaurantId(restaurantId);
            return Result.success(staffList);
        } catch (Exception e) {
            return Result.error("获取员工列表失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取窗口的员工
     */
    @GetMapping("/{restaurantId}/windows/{windowId}/staff")
    public Result<List<WindowStaffUsers>> getWindowStaff(@PathVariable("restaurantId") Long restaurantId, 
                                                        @PathVariable("windowId") Long windowId) {
        try {
            List<WindowStaffUsers> staffList = windowStaffUsersService.getStaffByWindowId(windowId);
            return Result.success(staffList);
        } catch (Exception e) {
            return Result.error("获取窗口员工失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取餐厅内未分配窗口的员工
     */
    @GetMapping("/{restaurantId}/staff/unassigned")
    public Result<List<WindowStaffUsers>> getUnassignedStaff(@PathVariable("restaurantId") Long restaurantId) {
        try {
            List<WindowStaffUsers> staffList = windowStaffUsersService.getUnassignedStaffByRestaurant(restaurantId);
            return Result.success(staffList);
        } catch (Exception e) {
            return Result.error("获取未分配员工失败: " + e.getMessage());
        }
    }
    
    /**
     * 将员工分配到窗口
     */
    @PostMapping("/{restaurantId}/windows/{windowId}/staff/{staffId}")
    public Result<String> assignStaffToWindow(@PathVariable("restaurantId") Long restaurantId,
                                             @PathVariable("windowId") Long windowId,
                                             @PathVariable("staffId") Long staffId) {
        try {
            // 检查窗口是否存在且属于该餐厅
            Windows window = windowsService.getById(windowId);
            if (window == null || !window.getRestaurantId().equals(restaurantId)) {
                return Result.error("窗口不存在或不属于该餐厅");
            }
            
            boolean success = windowStaffUsersService.assignStaffToWindow(staffId, windowId, restaurantId);
            if (success) {
                return Result.success("员工分配成功");
            } else {
                return Result.error("员工分配失败，可能员工已分配到其他窗口或员工状态异常");
            }
        } catch (Exception e) {
            return Result.error("分配员工失败: " + e.getMessage());
        }
    }
    
    /**
     * 取消员工的窗口分配
     */
    @DeleteMapping("/{restaurantId}/windows/{windowId}/staff/{staffId}")
    public Result<String> unassignStaffFromWindow(@PathVariable("restaurantId") Long restaurantId,
                                                 @PathVariable("windowId") Long windowId,
                                                 @PathVariable("staffId") Long staffId) {
        try {
            boolean success = windowStaffUsersService.unassignStaffFromWindow(staffId);
            if (success) {
                return Result.success("取消分配成功");
            } else {
                return Result.error("取消分配失败");
            }
        } catch (Exception e) {
            return Result.error("取消员工分配失败: " + e.getMessage());
        }
    }
    
    /**
     * 创建员工
     */
    @PostMapping("/{restaurantId}/staff")
    public Result<WindowStaffUsers> createStaff(@PathVariable("restaurantId") Long restaurantId,
                                               @RequestBody WindowStaffUsers staff) {
        try {
            staff.setRestaurantId(restaurantId);
            boolean success = windowStaffUsersService.createStaff(staff);
            if (success) {
                return Result.success(staff);
            } else {
                return Result.error("创建员工失败");
            }
        } catch (Exception e) {
            return Result.error("创建员工失败: " + e.getMessage());
        }
    }
    
    /**
     * 更新员工信息
     */
    @PutMapping("/{restaurantId}/staff/{staffId}")
    public Result<WindowStaffUsers> updateStaff(@PathVariable("restaurantId") Long restaurantId,
                                               @PathVariable("staffId") Long staffId,
                                               @RequestBody WindowStaffUsers staff) {
        try {
            staff.setId(staffId);
            staff.setRestaurantId(restaurantId);
            boolean success = windowStaffUsersService.updateStaff(staff);
            if (success) {
                return Result.success(staff);
            } else {
                return Result.error("更新员工失败");
            }
        } catch (Exception e) {
            return Result.error("更新员工失败: " + e.getMessage());
        }
    }
    
    /**
     * 删除员工（软删除）
     */
    @DeleteMapping("/{restaurantId}/staff/{staffId}")
    public Result<String> deleteStaff(@PathVariable("restaurantId") Long restaurantId,
                                     @PathVariable("staffId") Long staffId) {
        try {
            boolean success = windowStaffUsersService.deleteStaff(staffId);
            if (success) {
                return Result.success("删除员工成功");
            } else {
                return Result.error("删除员工失败");
            }
        } catch (Exception e) {
            return Result.error("删除员工失败: " + e.getMessage());
        }
    }

    /**
     * 上传窗口图片
     * @param restaurantId 餐厅ID
     * @param windowId 窗口ID
     * @param file 图片文件
     * @return 上传结果
     */
    @PostMapping("/{restaurantId}/windows/{windowId}/image")
    public Result<Map<String, Object>> uploadWindowImage(
            @PathVariable("restaurantId") Long restaurantId,
            @PathVariable("windowId") Long windowId,
            @RequestParam("file") MultipartFile file) {
        try {
            // 验证窗口是否存在且属于指定餐厅
            Windows window = windowsService.getById(windowId);
            if (window == null || !window.getRestaurantId().equals(restaurantId)) {
                return Result.error("窗口不存在");
            }

            // 验证图片文件
            imageUploadUtil.validateImageFile(file);
            
            // 获取窗口图片上传路径
            String uploadPath = ImagePathConstants.getImagePath("window");
            
            // 生成文件名：窗口名称_时间戳
            String windowName = window.getName();
            if (windowName != null && !windowName.trim().isEmpty()) {
                // 处理窗口名称，移除特殊字符
                String safeName = windowName.trim()
                        .replaceAll("[\\s　]+", "_") // 替换空格为下划线
                        .replaceAll("[\\\\/:*?\"<>|]", ""); // 移除文件名不允许的字符
                
                String extension = imageUploadUtil.getFileExtension(file.getOriginalFilename());
                String fileName = safeName + "_" + System.currentTimeMillis() + "." + extension;
                
                // 上传到MinIO
                FileUploadResult result = fileStorageService.uploadFile(file, uploadPath, fileName);
                
                // 更新窗口图片信息
                window.setImage(result.getFileUrl());
                window.setUpdatedAt(new Date());
                boolean updateSuccess = windowsService.updateById(window);
                
                if (!updateSuccess) {
                    // 如果更新失败，删除已上传的文件
                    fileStorageService.deleteFile(result.getObjectName());
                    return Result.error("更新窗口图片信息失败");
                }
                
                // 构建返回数据
                Map<String, Object> data = new HashMap<>();
                data.put("url", result.getFileUrl());
                data.put("fileName", result.getFileName());
                data.put("originalName", result.getOriginalName());
                data.put("fileSize", result.getFileSize());
                data.put("objectName", result.getObjectName());
                
                return Result.success(data, "窗口图片上传成功");
            } else {
                // 使用默认文件名生成方式
                String fileName = imageUploadUtil.generateUniqueFileName(file.getOriginalFilename(), "window");
                
                // 上传到MinIO
                FileUploadResult result = fileStorageService.uploadFile(file, uploadPath, fileName);
                
                // 更新窗口图片信息
                window.setImage(result.getFileUrl());
                window.setUpdatedAt(new Date());
                boolean updateSuccess = windowsService.updateById(window);
                
                if (!updateSuccess) {
                    // 如果更新失败，删除已上传的文件
                    fileStorageService.deleteFile(result.getObjectName());
                    return Result.error("更新窗口图片信息失败");
                }
                
                // 构建返回数据
                Map<String, Object> data = new HashMap<>();
                data.put("url", result.getFileUrl());
                data.put("fileName", result.getFileName());
                data.put("originalName", result.getOriginalName());
                data.put("fileSize", result.getFileSize());
                data.put("objectName", result.getObjectName());
                
                return Result.success(data, "窗口图片上传成功");
            }
        } catch (Exception e) {
            return Result.error("窗口图片上传失败：" + e.getMessage());
        }
    }

    /**
     * 更新窗口图片URL
     * @param restaurantId 餐厅ID
     * @param windowId 窗口ID
     * @param imageData 包含图片URL的数据
     * @return 更新结果
     */
    @PutMapping("/{restaurantId}/windows/{windowId}/image")
    public Result<String> updateWindowImage(
            @PathVariable("restaurantId") Long restaurantId,
            @PathVariable("windowId") Long windowId,
            @RequestBody Map<String, String> imageData) {
        try {
            // 验证窗口是否存在且属于指定餐厅
            Windows window = windowsService.getById(windowId);
            if (window == null || !window.getRestaurantId().equals(restaurantId)) {
                return Result.error("窗口不存在");
            }

            String imageUrl = imageData.get("imageUrl");
            if (imageUrl == null) {
                return Result.error("图片URL不能为空");
            }

            // 更新窗口图片
            window.setImage(imageUrl);
            window.setUpdatedAt(new Date());
            
            boolean success = windowsService.updateById(window);
            if (success) {
                return Result.success("窗口图片更新成功");
            } else {
                return Result.error("窗口图片更新失败");
            }
        } catch (Exception e) {
            return Result.error("窗口图片更新失败：" + e.getMessage());
        }
    }

    /**
     * 删除窗口图片
     * @param restaurantId 餐厅ID
     * @param windowId 窗口ID
     * @return 删除结果
     */
    @DeleteMapping("/{restaurantId}/windows/{windowId}/image")
    public Result<String> deleteWindowImage(
            @PathVariable("restaurantId") Long restaurantId,
            @PathVariable("windowId") Long windowId) {
        try {
            // 验证窗口是否存在且属于指定餐厅
            Windows window = windowsService.getById(windowId);
            if (window == null || !window.getRestaurantId().equals(restaurantId)) {
                return Result.error("窗口不存在");
            }

            // 获取当前图片URL，尝试删除MinIO中的文件
            String currentImageUrl = window.getImage();
            if (currentImageUrl != null && !currentImageUrl.trim().isEmpty()) {
                try {
                    String objectName = imageUploadUtil.extractObjectNameFromUrl(currentImageUrl);
                    if (objectName != null) {
                        fileStorageService.deleteFile(objectName);
                    }
                } catch (Exception e) {
                    // 删除文件失败，记录日志但继续执行
                    System.err.println("删除MinIO文件失败: " + e.getMessage());
                }
            }

            // 清空窗口图片字段
            window.setImage(null);
            window.setUpdatedAt(new Date());
            
            boolean success = windowsService.updateById(window);
            if (success) {
                return Result.success("窗口图片删除成功");
            } else {
                return Result.error("窗口图片删除失败");
            }
        } catch (Exception e) {
            return Result.error("窗口图片删除失败：" + e.getMessage());
        }
    }
} 