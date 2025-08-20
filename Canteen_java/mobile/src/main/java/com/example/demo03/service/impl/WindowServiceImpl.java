package com.example.demo03.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.demo03.constant.ImagePathConstants;
import com.example.demo03.dto.WindowUpdateDTO;
import com.example.demo03.entity.Window;
import com.example.demo03.mapper.WindowMapper;
import com.example.demo03.mapper.RestaurantMapper;
import com.example.demo03.service.WindowService;
import com.entity.canteen.Restaurants;
import com.minio.service.FileStorageService;
import com.minio.vo.FileUploadResult;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 窗口服务实现类
 * 移植admin模块的完整功能
 */
@Service
public class WindowServiceImpl implements WindowService {
    
    private static final Logger log = LoggerFactory.getLogger(WindowServiceImpl.class);
    
    @Autowired
    private WindowMapper windowMapper;
    
    @Autowired
    private RestaurantMapper restaurantMapper;
    
    @Autowired
    private FileStorageService fileStorageService;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    @Override
    public Window getById(Long id) {
        if (id == null) {
            throw new RuntimeException("窗口ID不能为空");
        }
        Window window = windowMapper.selectById(id);
        if (window == null) {
            throw new RuntimeException("窗口不存在");
        }
        return window;
    }
    
    @Override
    public List<Window> getByRestaurantId(Long restaurantId) {
        if (restaurantId == null) {
            throw new RuntimeException("餐厅ID不能为空");
        }
        return windowMapper.findByRestaurantId(restaurantId);
    }
    
    @Override
    public List<Window> getAllWindows(Map<String, Object> params) {
        QueryWrapper<Window> queryWrapper = new QueryWrapper<>();
        queryWrapper.isNull("deleted_at");
        
        // 添加查询条件
        if (params != null) {
            // 按餐厅ID筛选
            if (params.containsKey("restaurant_id") && params.get("restaurant_id") != null) {
                queryWrapper.eq("restaurant_id", params.get("restaurant_id"));
            }
            
            // 按楼层ID筛选
            if (params.containsKey("floor_id") && params.get("floor_id") != null) {
                queryWrapper.eq("floor_id", params.get("floor_id"));
            }
            
            // 按状态筛选
            if (params.containsKey("status") && params.get("status") != null) {
                queryWrapper.eq("status", params.get("status"));
            }
            
            // 按窗口类型筛选
            if (params.containsKey("window_type") && params.get("window_type") != null) {
                queryWrapper.eq("window_type", params.get("window_type"));
            }
            
            // 按关键词搜索（窗口名称）
            if (params.containsKey("keyword") && params.get("keyword") != null) {
                String keyword = params.get("keyword").toString();
                queryWrapper.like("name", keyword);
            }
        }
        
        // 默认排序：按排序字段和ID升序
        queryWrapper.orderByAsc("sort", "id");
        
        return windowMapper.selectList(queryWrapper);
    }
    
    @Override
    public List<Window> getActiveWindows(Long restaurantId) {
        if (restaurantId == null) {
            throw new RuntimeException("餐厅ID不能为空");
        }
        
        QueryWrapper<Window> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("restaurant_id", restaurantId)
                   .eq("status", "open")
                   .isNull("deleted_at")
                   .orderByAsc("sort", "id");
        
        return windowMapper.selectList(queryWrapper);
    }
    
    @Override
    public Window updateWindow(Long id, WindowUpdateDTO updateDTO) {
        if (id == null) {
            throw new RuntimeException("窗口ID不能为空");
        }
        if (updateDTO == null) {
            throw new RuntimeException("更新数据不能为空");
        }
        
        // 检查窗口是否存在
        Window existingWindow = windowMapper.selectById(id);
        if (existingWindow == null) {
            throw new RuntimeException("窗口不存在");
        }
        
        // 检查窗口编码唯一性
        if (StringUtils.hasText(updateDTO.getCode())) {
            if (windowMapper.countByCode(updateDTO.getCode(), id) > 0) {
                throw new RuntimeException("窗口编码已存在");
            }
        }
        
        // 复制属性
        BeanUtils.copyProperties(updateDTO, existingWindow, "id", "restaurantId", "floorId", 
                "createdAt", "updatedAt", "deletedAt");
        
        // 保存更新
        int result = windowMapper.updateById(existingWindow);
        if (result <= 0) {
            throw new RuntimeException("更新窗口信息失败");
        }
        
        return windowMapper.selectById(id);
    }
    
    @Override
    public String uploadWindowImage(Long id, MultipartFile file) {
        if (id == null) {
            throw new RuntimeException("窗口ID不能为空");
        }
        if (file == null || file.isEmpty()) {
            throw new RuntimeException("上传文件不能为空");
        }
        
        // 检查窗口是否存在
        Window window = windowMapper.selectById(id);
        if (window == null) {
            throw new RuntimeException("窗口不存在");
        }
        
        // 验证文件类型
        String originalFilename = file.getOriginalFilename();
        if (!isImageFile(originalFilename)) {
            throw new RuntimeException("只支持上传图片文件(jpg, jpeg, png, gif)");
        }
        
        try {
            // 使用minio服务上传文件，使用与admin模块一致的路径
            FileUploadResult uploadResult = fileStorageService.uploadFile(file, ImagePathConstants.WINDOW_IMAGES);
            String imageUrl = uploadResult.getFileUrl();
            
            // 更新数据库中的图片URL - 使用XML中定义的方法
            int result = windowMapper.updateWindowImage(id, imageUrl);
            if (result <= 0) {
                throw new RuntimeException("更新窗口图片失败");
            }
            
            return imageUrl;
        } catch (Exception e) {
            throw new RuntimeException("图片上传失败: " + e.getMessage());
        }
    }
    
    @Override
    public boolean updateStatus(Long id, String status) {
        if (id == null) {
            throw new RuntimeException("窗口ID不能为空");
        }
        if (!StringUtils.hasText(status)) {
            throw new RuntimeException("窗口状态不能为空");
        }
        
        // 验证状态值
        if (!"open".equals(status) && !"closed".equals(status) && !"maintenance".equals(status)) {
            throw new RuntimeException("无效的窗口状态");
        }
        
        int result = windowMapper.updateStatus(id, status);
        return result > 0;
    }
    
    @Override
    public boolean batchUpdateStatus(List<Long> windowIds, String status) {
        if (windowIds == null || windowIds.isEmpty()) {
            throw new RuntimeException("窗口ID列表不能为空");
        }
        if (!StringUtils.hasText(status)) {
            throw new RuntimeException("窗口状态不能为空");
        }
        
        // 验证状态值
        if (!"open".equals(status) && !"closed".equals(status) && !"maintenance".equals(status)) {
            throw new RuntimeException("无效的窗口状态");
        }
        
        // 批量更新
        QueryWrapper<Window> queryWrapper = new QueryWrapper<>();
        queryWrapper.in("id", windowIds);
        
        Window updateWindow = new Window();
        updateWindow.setStatus(status);
        
        int result = windowMapper.update(updateWindow, queryWrapper);
        return result > 0;
    }
    
    @Override
    public Map<String, Long> getWindowStatusStatistics(Long restaurantId) {
        QueryWrapper<Window> queryWrapper = new QueryWrapper<>();
        if (restaurantId != null) {
            queryWrapper.eq("restaurant_id", restaurantId);
        }
        queryWrapper.isNull("deleted_at");
        
        List<Window> windows = windowMapper.selectList(queryWrapper);
        
        Map<String, Long> statistics = new HashMap<>();
        statistics.put("total", (long) windows.size());
        statistics.put("open", windows.stream().filter(w -> "open".equals(w.getStatus())).count());
        statistics.put("closed", windows.stream().filter(w -> "closed".equals(w.getStatus())).count());
        statistics.put("maintenance", windows.stream().filter(w -> "maintenance".equals(w.getStatus())).count());
        
        return statistics;
    }
    
    @Override
    public Map<String, Object> getCapacityStatistics(Long restaurantId) {
        QueryWrapper<Window> queryWrapper = new QueryWrapper<>();
        if (restaurantId != null) {
            queryWrapper.eq("restaurant_id", restaurantId);
        }
        queryWrapper.isNull("deleted_at");
        
        List<Window> windows = windowMapper.selectList(queryWrapper);
        
        Map<String, Object> statistics = new HashMap<>();
        
        // 计算总容量
        int totalCapacity = windows.stream()
                .filter(w -> w.getCapacity() != null)
                .mapToInt(Window::getCapacity)
                .sum();
        
        // 计算平均容量
        double avgCapacity = windows.stream()
                .filter(w -> w.getCapacity() != null)
                .mapToInt(Window::getCapacity)
                .average()
                .orElse(0.0);
        
        // 找出最大和最小容量
        int maxCapacity = windows.stream()
                .filter(w -> w.getCapacity() != null)
                .mapToInt(Window::getCapacity)
                .max()
                .orElse(0);
        
        int minCapacity = windows.stream()
                .filter(w -> w.getCapacity() != null)
                .mapToInt(Window::getCapacity)
                .min()
                .orElse(0);
        
        // 计算当前排队总人数
        int totalQueueCount = windows.stream()
                .filter(w -> w.getQueueCount() != null)
                .mapToInt(Window::getQueueCount)
                .sum();
        
        statistics.put("totalWindows", windows.size());
        statistics.put("totalCapacity", totalCapacity);
        statistics.put("avgCapacity", BigDecimal.valueOf(avgCapacity).setScale(2, RoundingMode.HALF_UP));
        statistics.put("maxCapacity", maxCapacity);
        statistics.put("minCapacity", minCapacity);
        statistics.put("totalQueueCount", totalQueueCount);
        
        return statistics;
    }
    

    
    @Override
    public boolean isCodeAvailable(String code, Long excludeId) {
        if (!StringUtils.hasText(code)) {
            return false;
        }
        return windowMapper.countByCode(code, excludeId) == 0;
    }
    
    /**
     * 检查是否为图片文件
     * @param filename 文件名
     * @return 是否为图片
     */
    private boolean isImageFile(String filename) {
        if (!StringUtils.hasText(filename)) {
            return false;
        }
        String extension = filename.substring(filename.lastIndexOf(".") + 1).toLowerCase();
        return "jpg".equals(extension) || "jpeg".equals(extension) || 
               "png".equals(extension) || "gif".equals(extension);
    }
    
    // ============= 新增的移动端方法实现 =============
    
    @Override
    public Map<String, Object> getWindowDetail(Long windowId) {
        if (windowId == null) {
            throw new RuntimeException("窗口ID不能为空");
        }
        
        try {
            Map<String, Object> detail = windowMapper.selectWindowDetail(windowId);
            if (detail == null) {
                throw new RuntimeException("窗口不存在");
            }
            
            // 解析营业时间
            parseBusinessHoursForMap(detail);
            
            return detail;
        } catch (Exception e) {
            throw new RuntimeException("获取窗口详情失败：" + e.getMessage(), e);
        }
    }
    
    /**
     * 为Map对象解析营业时间
     */
    private void parseBusinessHoursForMap(Map<String, Object> windowMap) {
        try {
            Object businessHoursObj = windowMap.get("business_hours");
            if (businessHoursObj != null) {
                String businessHoursStr = businessHoursObj.toString();
                if (businessHoursStr != null && !businessHoursStr.isEmpty()) {
                    @SuppressWarnings("unchecked")
                    Map<String, Object> businessHours = objectMapper.readValue(businessHoursStr, Map.class);
                    
                    // 处理新格式：{"periods": [{"startTime": "10:00", "endTime": "13:30"}, {"startTime": "17:00", "endTime": "20:30"}]}
                    if (businessHours.containsKey("periods")) {
                        @SuppressWarnings("unchecked")
                        List<Map<String, Object>> periods = (List<Map<String, Object>>) businessHours.get("periods");
                        if (periods != null && !periods.isEmpty()) {
                            // 处理多个时间段
                            StringBuilder timeRanges = new StringBuilder();
                            for (int i = 0; i < periods.size(); i++) {
                                Map<String, Object> period = periods.get(i);
                                String startTime = (String) period.get("startTime");
                                String endTime = (String) period.get("endTime");
                                
                                if (startTime != null && endTime != null) {
                                    if (i > 0) {
                                        timeRanges.append(", ");
                                    }
                                    timeRanges.append(startTime).append("-").append(endTime);
                                }
                            }
                            
                            if (timeRanges.length() > 0) {
                                // 设置第一个时间段的开始和结束时间（兼容旧逻辑）
                                Map<String, Object> firstPeriod = periods.get(0);
                                windowMap.put("openTime", firstPeriod.get("startTime"));
                                windowMap.put("closeTime", firstPeriod.get("endTime"));
                                
                                // 设置完整的营业时间字符串（支持多时间段显示）
                                windowMap.put("businessHoursFormatted", timeRanges.toString());
                            }
                        }
                    }
                    // 处理旧格式：{"openTime": "10:00", "closeTime": "13:30"}
                    else if (businessHours.containsKey("openTime") && businessHours.containsKey("closeTime")) {
                        windowMap.put("openTime", businessHours.get("openTime"));
                        windowMap.put("closeTime", businessHours.get("closeTime"));
                        windowMap.put("businessHoursFormatted", businessHours.get("openTime") + "-" + businessHours.get("closeTime"));
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("解析营业时间失败: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    @Override
    public Map<String, Object> getWindowTodayStats(Long windowId) {
        if (windowId == null) {
            throw new RuntimeException("窗口ID不能为空");
        }
        
        try {
            return windowMapper.selectWindowTodayStats(windowId);
        } catch (Exception e) {
            throw new RuntimeException("获取窗口今日统计失败：" + e.getMessage(), e);
        }
    }
    
    @Override
    public List<Map<String, Object>> getWindowOrderStatusCount(Long windowId) {
        if (windowId == null) {
            throw new RuntimeException("窗口ID不能为空");
        }
        
        try {
            return windowMapper.selectWindowOrderStatusCount(windowId);
        } catch (Exception e) {
            throw new RuntimeException("获取窗口订单状态统计失败：" + e.getMessage(), e);
        }
    }
    
    @Override
    public boolean updateWindowComprehensive(Long id, String name, String windowType, String position,
                                             String contactPhone, String operatingHours, String description) {
        if (id == null) {
            throw new RuntimeException("窗口ID不能为空");
        }
        
        try {
            // 将字符串格式的营业时间转换为JSON格式
            String businessHoursJson = null;
            if (operatingHours != null && !operatingHours.trim().isEmpty()) {
                try {
                    // 解析字符串格式：如 "10:00-13:30, 17:00-19:30"
                    String[] periods = operatingHours.split(",");
                    StringBuilder jsonBuilder = new StringBuilder();
                    jsonBuilder.append("{\"periods\":[");
                    
                    for (int i = 0; i < periods.length; i++) {
                        String period = periods[i].trim();
                        if (period.contains("-")) {
                            String[] times = period.split("-");
                            if (times.length == 2) {
                                if (i > 0) jsonBuilder.append(",");
                                jsonBuilder.append("{")
                                    .append("\"startTime\":\"").append(times[0].trim()).append("\",")
                                    .append("\"endTime\":\"").append(times[1].trim()).append("\"")
                                    .append("}");
                            }
                        }
                    }
                    jsonBuilder.append("]}");
                    businessHoursJson = jsonBuilder.toString();
                    
                    System.out.println("转换营业时间：" + operatingHours + " -> " + businessHoursJson);
                } catch (Exception e) {
                    System.out.println("营业时间格式转换失败，使用原始值：" + e.getMessage());
                    // 如果转换失败，尝试构建一个简单的JSON
                    businessHoursJson = "{\"raw\":\"" + operatingHours.replace("\"", "\\\"") + "\"}";
                }
            }
            
            int result = windowMapper.updateWindowComprehensive(id, name, windowType, position,
                    contactPhone, businessHoursJson, description);
            return result > 0;
        } catch (Exception e) {
            throw new RuntimeException("更新窗口综合信息失败：" + e.getMessage(), e);
        }
    }
    
    @Override
    public List<Map<String, Object>> getWindowsByRestaurantAndFloor(Long restaurantId, Integer floor) {
        if (restaurantId == null) {
            throw new RuntimeException("餐厅ID不能为空");
        }
        if (floor == null) {
            throw new RuntimeException("楼层不能为空");
        }
        
        try {
            return windowMapper.selectWindowsByRestaurantAndFloor(restaurantId, floor);
        } catch (Exception e) {
            throw new RuntimeException("获取餐厅楼层窗口列表失败：" + e.getMessage(), e);
        }
    }
    
    @Override
    public List<Map<String, Object>> getPopularWindows(Integer limit) {
        if (limit == null || limit <= 0) {
            limit = 10; // 默认返回10个
        }
        
        try {
            return windowMapper.selectPopularWindows(limit);
        } catch (Exception e) {
            throw new RuntimeException("获取热门窗口列表失败：" + e.getMessage(), e);
        }
    }
    
    @Override
    public List<Map<String, Object>> getActiveWindowsWithStats() {
        try {
            return windowMapper.selectActiveWindows();
        } catch (Exception e) {
            throw new RuntimeException("获取活跃窗口列表失败：" + e.getMessage(), e);
        }
    }
    
    @Override
    public boolean updateWindowImage(Long id, String imageUrl) {
        if (id == null) {
            throw new RuntimeException("窗口ID不能为空");
        }
        
        try {
            int result = windowMapper.updateWindowImage(id, imageUrl);
            return result > 0;
        } catch (Exception e) {
            throw new RuntimeException("更新窗口图片失败：" + e.getMessage(), e);
        }
    }
    
    @Override
    public Map<String, Object> getWindowInfo(Long windowId) {
        try {
            // 使用手动查询以避免逻辑删除问题
            QueryWrapper<Window> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("id", windowId)
                       .isNull("deleted_at");
            Window window = windowMapper.selectOne(queryWrapper);
            
            if (window == null) {
                return null;
            }
            
            Map<String, Object> windowInfo = new HashMap<>();
            windowInfo.put("id", window.getId());
            windowInfo.put("name", window.getName());
            windowInfo.put("code", window.getCode());
            windowInfo.put("type", window.getType());
            windowInfo.put("restaurant_id", window.getRestaurantId());
            windowInfo.put("position", window.getPosition());
            windowInfo.put("floor", window.getFloor());
            windowInfo.put("status", window.getStatus());
            windowInfo.put("operating_hours", window.getOperatingHours());
            windowInfo.put("contact_phone", window.getContactPhone());
            windowInfo.put("capacity", window.getCapacity());
            windowInfo.put("current_queue", window.getCurrentQueue());
            windowInfo.put("avg_wait_time", window.getAvgWaitTime());
            windowInfo.put("image", window.getImage());
            
            // 从数据库实际获取餐厅信息
            if (window.getRestaurantId() != null) {
                try {
                    Restaurants restaurant = restaurantMapper.selectById(window.getRestaurantId());
                    if (restaurant != null) {
                        windowInfo.put("restaurant_name", restaurant.getName());
                        windowInfo.put("restaurant_location", restaurant.getLocation());
                    } else {
                        log.warn("未找到餐厅信息，餐厅ID: {}", window.getRestaurantId());
                        windowInfo.put("restaurant_name", "未知餐厅");
                        windowInfo.put("restaurant_location", "未知位置");
                    }
                } catch (Exception e) {
                    log.error("获取餐厅信息失败，餐厅ID: {}, 错误: {}", window.getRestaurantId(), e.getMessage());
                    windowInfo.put("restaurant_name", "获取餐厅信息失败");
                    windowInfo.put("restaurant_location", "未知位置");
                }
            } else {
                windowInfo.put("restaurant_name", "未关联餐厅");
                windowInfo.put("restaurant_location", "未知位置");
            }
            
            return windowInfo;
        } catch (Exception e) {
            log.error("获取窗口信息失败", e);
            throw new RuntimeException("获取窗口信息失败：" + e.getMessage());
        }
    }
} 