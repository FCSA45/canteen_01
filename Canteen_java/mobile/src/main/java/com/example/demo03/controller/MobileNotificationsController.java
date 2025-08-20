package com.example.demo03.controller;

import com.example.demo03.service.NotificationService;
import com.result.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 移动端通知管理控制器
 * 为窗口阿姨端提供通知接收和管理功能
 *
 * @author System
 * @since 2025-01-21
 */
@Slf4j
@RestController
@RequestMapping("/api/mobile/notifications")
@Tag(name = "移动端通知管理", description = "窗口端通知接收和管理接口")
@CrossOrigin(origins = "*")
public class MobileNotificationsController {

    @Autowired
    private NotificationService notificationService;

    /**
     * 获取通知列表
     * @param windowId 窗口ID
     * @param page 页码
     * @param limit 每页数量
     * @param status 读取状态
     * @param type 通知类型
     * @return 通知列表
     */
    @GetMapping("/list")
    @Operation(summary = "获取通知列表", description = "获取窗口的通知列表")
    public Result<Map<String, Object>> getNotificationList(
            @Parameter(description = "窗口ID") 
            @RequestParam("windowId") Long windowId,
            @Parameter(description = "页码") 
            @RequestParam(value = "page", defaultValue = "1") Integer page,
            @Parameter(description = "每页数量") 
            @RequestParam(value = "limit", defaultValue = "20") Integer limit,
            @Parameter(description = "读取状态：all, read, unread") 
            @RequestParam(value = "status", defaultValue = "all") String status,
            @Parameter(description = "通知类型：system, order, inventory, promotion") 
            @RequestParam(value = "type", required = false) String type) {
        
        try {
            log.info("获取通知列表，窗口ID: {}, 页码: {}, 状态: {}", windowId, page, status);
            
            Map<String, Object> result = notificationService.getNotificationList(windowId, page, limit, status, type);
            
            if (result.containsKey("error")) {
                return Result.error(result.get("message").toString());
            }
            
            return Result.success(result, "获取通知列表成功");
            
        } catch (Exception e) {
            log.error("获取通知列表失败，窗口ID: {}", windowId, e);
            return Result.error("获取通知列表失败：" + e.getMessage());
        }
    }

    /**
     * 获取未读通知
     * @param windowId 窗口ID
     * @param limit 数量限制
     * @return 未读通知
     */
    @GetMapping("/unread")
    @Operation(summary = "获取未读通知", description = "获取窗口的未读通知")
    public Result<Map<String, Object>> getUnreadNotifications(
            @Parameter(description = "窗口ID") 
            @RequestParam("windowId") Long windowId,
            @Parameter(description = "数量限制") 
            @RequestParam(value = "limit", defaultValue = "10") Integer limit) {
        
        try {
            log.info("获取未读通知，窗口ID: {}, 限制: {}", windowId, limit);
            
            Map<String, Object> result = notificationService.getUnreadNotifications(windowId, limit);
            
            if (result.containsKey("error")) {
                return Result.error(result.get("message").toString());
            }
            
            return Result.success(result, "获取未读通知成功");
            
        } catch (Exception e) {
            log.error("获取未读通知失败，窗口ID: {}", windowId, e);
            return Result.error("获取未读通知失败：" + e.getMessage());
        }
    }

    /**
     * 获取最新通知
     * @param windowId 窗口ID
     * @param limit 数量限制
     * @return 最新通知
     */
    @GetMapping("/recent")
    @Operation(summary = "获取最新通知", description = "获取窗口的最新通知")
    public Result<Map<String, Object>> getRecentNotifications(
            @Parameter(description = "窗口ID") 
            @RequestParam("windowId") Long windowId,
            @Parameter(description = "数量限制") 
            @RequestParam(value = "limit", defaultValue = "5") Integer limit) {
        
        try {
            log.info("获取最新通知，窗口ID: {}, 限制: {}", windowId, limit);
            
            Map<String, Object> result = notificationService.getRecentNotifications(windowId, limit);
            
            if (result.containsKey("error")) {
                return Result.error(result.get("message").toString());
            }
            
            return Result.success(result, "获取最新通知成功");
            
        } catch (Exception e) {
            log.error("获取最新通知失败，窗口ID: {}", windowId, e);
            return Result.error("获取最新通知失败：" + e.getMessage());
        }
    }

    /**
     * 获取通知详情
     * @param id 通知ID
     * @param windowId 窗口ID
     * @return 通知详情
     */
    @GetMapping("/{id}")
    @Operation(summary = "获取通知详情", description = "获取指定通知的详细信息")
    public Result<Map<String, Object>> getNotificationDetail(
            @Parameter(description = "通知ID") 
            @PathVariable("id") Long id,
            @Parameter(description = "窗口ID") 
            @RequestParam("windowId") Long windowId) {
        
        try {
            log.info("获取通知详情，通知ID: {}, 窗口ID: {}", id, windowId);
            
            Map<String, Object> notification = notificationService.getNotificationDetail(id, windowId);
            
            if (notification.containsKey("error")) {
                return Result.error(notification.get("message").toString());
            }
            
            return Result.success(notification, "获取通知详情成功");
            
        } catch (Exception e) {
            log.error("获取通知详情失败，通知ID: {}", id, e);
            return Result.error("获取通知详情失败：" + e.getMessage());
        }
    }

    /**
     * 标记通知已读
     * @param id 通知ID
     * @param request 请求参数
     * @return 标记结果
     */
    @PutMapping("/{id}/read")
    @Operation(summary = "标记通知已读", description = "标记指定通知为已读状态")
    public Result<Map<String, Object>> markAsRead(
            @Parameter(description = "通知ID") 
            @PathVariable("id") Long id,
            @RequestBody Map<String, Object> request) {
        
        try {
            Long windowId = Long.valueOf(request.get("windowId").toString());
            log.info("标记通知已读，通知ID: {}, 窗口ID: {}", id, windowId);
            
            Map<String, Object> result = notificationService.markAsRead(id, windowId);
            
            if (result.containsKey("error")) {
                return Result.error(result.get("message").toString());
            }
            
            return Result.success(result, "标记已读成功");
            
        } catch (Exception e) {
            log.error("标记通知已读失败，通知ID: {}", id, e);
            return Result.error("标记已读失败：" + e.getMessage());
        }
    }

    /**
     * 批量标记已读
     * @param request 批量请求
     * @return 标记结果
     */
    @PutMapping("/batch-read")
    @Operation(summary = "批量标记已读", description = "批量标记多个通知为已读状态")
    public Result<Map<String, Object>> batchMarkAsRead(
            @RequestBody Map<String, Object> request) {
        
        try {
            Long windowId = Long.valueOf(request.get("windowId").toString());
            @SuppressWarnings("unchecked")
            List<Long> notificationIds = (List<Long>) request.get("notificationIds");
            
            log.info("批量标记通知已读，窗口ID: {}, 通知数量: {}", windowId, notificationIds.size());
            
            Map<String, Object> result = notificationService.batchMarkAsRead(windowId, notificationIds);
            
            if (result.containsKey("error")) {
                return Result.error(result.get("message").toString());
            }
            
            return Result.success(result, "批量标记已读成功");
            
        } catch (Exception e) {
            log.error("批量标记通知已读失败", e);
            return Result.error("批量标记已读失败：" + e.getMessage());
        }
    }

    /**
     * 删除通知
     * @param id 通知ID
     * @param request 请求参数
     * @return 删除结果
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "删除通知", description = "删除指定的通知")
    public Result<String> deleteNotification(
            @Parameter(description = "通知ID") 
            @PathVariable("id") Long id,
            @RequestBody Map<String, Object> request) {
        
        try {
            Long windowId = Long.valueOf(request.get("windowId").toString());
            log.info("删除通知，通知ID: {}, 窗口ID: {}", id, windowId);
            
            boolean success = notificationService.deleteNotification(id, windowId);
            
            if (success) {
                return Result.success("删除通知成功");
            } else {
                return Result.error("删除通知失败");
            }
            
        } catch (Exception e) {
            log.error("删除通知失败，通知ID: {}", id, e);
            return Result.error("删除通知失败：" + e.getMessage());
        }
    }

    /**
     * 批量删除通知
     * @param request 批量删除请求
     * @return 删除结果
     */
    @DeleteMapping("/batch")
    @Operation(summary = "批量删除通知", description = "批量删除多个通知")
    public Result<Map<String, Object>> batchDeleteNotifications(
            @RequestBody Map<String, Object> request) {
        
        try {
            Long windowId = Long.valueOf(request.get("windowId").toString());
            @SuppressWarnings("unchecked")
            List<Long> notificationIds = (List<Long>) request.get("notificationIds");
            
            log.info("批量删除通知，窗口ID: {}, 通知数量: {}", windowId, notificationIds.size());
            
            Map<String, Object> result = notificationService.batchDeleteNotifications(windowId, notificationIds);
            
            if (result.containsKey("error")) {
                return Result.error(result.get("message").toString());
            }
            
            return Result.success(result, "批量删除通知成功");
            
        } catch (Exception e) {
            log.error("批量删除通知失败", e);
            return Result.error("批量删除通知失败：" + e.getMessage());
        }
    }

    /**
     * 获取通知统计
     * @param windowId 窗口ID
     * @return 统计数据
     */
    @GetMapping("/stats")
    @Operation(summary = "获取通知统计", description = "获取窗口的通知统计数据")
    public Result<Map<String, Object>> getNotificationStats(
            @Parameter(description = "窗口ID") 
            @RequestParam("windowId") Long windowId) {
        
        try {
            log.info("获取通知统计，窗口ID: {}", windowId);
            
            Map<String, Object> stats = notificationService.getNotificationStats(windowId);
            
            if (stats.containsKey("error")) {
                return Result.error(stats.get("message").toString());
            }
            
            return Result.success(stats, "获取通知统计成功");
            
        } catch (Exception e) {
            log.error("获取通知统计失败，窗口ID: {}", windowId, e);
            return Result.error("获取通知统计失败：" + e.getMessage());
        }
    }

    /**
     * 设置通知偏好
     * @param request 偏好设置请求
     * @return 设置结果
     */
    @PostMapping("/preferences")
    @Operation(summary = "设置通知偏好", description = "设置窗口的通知接收偏好")
    public Result<Map<String, Object>> setNotificationPreferences(
            @RequestBody Map<String, Object> request) {
        
        try {
            Long windowId = Long.valueOf(request.get("windowId").toString());
            Boolean enableSystem = (Boolean) request.getOrDefault("enableSystem", true);
            Boolean enableOrder = (Boolean) request.getOrDefault("enableOrder", true);
            Boolean enableInventory = (Boolean) request.getOrDefault("enableInventory", true);
            Boolean enablePromotion = (Boolean) request.getOrDefault("enablePromotion", false);
            
            log.info("设置通知偏好，窗口ID: {}", windowId);
            
            Map<String, Object> result = notificationService.setNotificationPreferences(windowId, request);
            
            if (result.containsKey("error")) {
                return Result.error(result.get("message").toString());
            }
            
            return Result.success(result, "通知偏好设置成功");
            
        } catch (Exception e) {
            log.error("设置通知偏好失败", e);
            return Result.error("设置通知偏好失败：" + e.getMessage());
        }
    }

    /**
     * 获取通知偏好
     * @param windowId 窗口ID
     * @return 偏好设置
     */
    @GetMapping("/preferences")
    @Operation(summary = "获取通知偏好", description = "获取窗口的通知接收偏好设置")
    public Result<Map<String, Object>> getNotificationPreferences(
            @Parameter(description = "窗口ID") 
            @RequestParam("windowId") Long windowId) {
        
        try {
            log.info("获取通知偏好，窗口ID: {}", windowId);
            
            Map<String, Object> preferences = notificationService.getNotificationPreferences(windowId);
            
            if (preferences.containsKey("error")) {
                return Result.error(preferences.get("message").toString());
            }
            
            return Result.success(preferences, "获取通知偏好成功");
            
        } catch (Exception e) {
            log.error("获取通知偏好失败，窗口ID: {}", windowId, e);
            return Result.error("获取通知偏好失败：" + e.getMessage());
        }
    }

    /**
     * 清空所有通知
     * @param request 清空请求
     * @return 清空结果
     */
    @DeleteMapping("/clear-all")
    @Operation(summary = "清空所有通知", description = "清空窗口的所有通知")
    public Result<Map<String, Object>> clearAllNotifications(
            @RequestBody Map<String, Object> request) {
        
        try {
            Long windowId = Long.valueOf(request.get("windowId").toString());
            Boolean onlyRead = (Boolean) request.getOrDefault("onlyRead", false);
            
            log.info("清空所有通知，窗口ID: {}, 仅清空已读: {}", windowId, onlyRead);
            
            Map<String, Object> result = notificationService.clearAllNotifications(windowId, onlyRead);
            
            if (result.containsKey("error")) {
                return Result.error(result.get("message").toString());
            }
            
            return Result.success(result, "清空通知成功");
            
        } catch (Exception e) {
            log.error("清空所有通知失败", e);
            return Result.error("清空通知失败：" + e.getMessage());
        }
    }
} 