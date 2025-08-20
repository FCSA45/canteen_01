package com.example.demo01.controller;

import com.example.demo01.dto.NotificationDTO;
import com.example.demo01.service.NotificationsService;
import com.result.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.HashMap;

/**
 * 管理员通知系统Controller - 重构版本
 * 仅负责参数验证和结果返回，业务逻辑全部在Service层处理
 * 
 * @author Admin
 * @since 2025-01-21
 */
@Slf4j
@Tag(name = "管理员通知管理", description = "管理员端通知系统CRUD功能，支持全部类型系统公告管理")
@RestController
@RequestMapping("/admin/notifications")
@Validated
public class NotificationsController {

    @Autowired
    private NotificationsService notificationsService;
    
    // 模拟管理员用户ID - 实际项目中应从认证上下文获取
    private static final Long ADMIN_USER_ID = 1L;

    /**
     * 获取通知列表（支持分页和筛选）
     */
    @Operation(summary = "获取通知列表", description = "支持分页查询和多维度条件筛选")
    @GetMapping("/list")
    public Result<Map<String, Object>> getNotificationList(
            @Parameter(description = "用户类型，为空时查询所有") @RequestParam(required = false) String userType,
            @Parameter(description = "通知状态") @RequestParam(required = false) String status,
            @Parameter(description = "通知类型") @RequestParam(required = false) String type,
            @Parameter(description = "搜索关键词") @RequestParam(required = false) String keyword,
            @Parameter(description = "页码，从1开始") @RequestParam(defaultValue = "1") @Positive Integer page,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "10") @Positive Integer size) {
        
        try {
            List<NotificationDTO> notifications = notificationsService.getNotificationList(
                    null, userType, status, type, page, size);
            
            Integer total = notificationsService.countNotifications(userType, status, type);
            
            Map<String, Object> result = new HashMap<>();
            result.put("list", notifications);
            result.put("total", total);
            result.put("current", page);
            result.put("size", size);
            result.put("pages", (int) Math.ceil((double) total / size));
            
            return Result.success(result);
            
        } catch (Exception e) {
            log.error("获取通知列表失败，参数: userType={}, status={}, type={}, page={}, size={}", 
                    userType, status, type, page, size, e);
            return Result.error("获取通知列表失败: " + e.getMessage());
        }
    }

    /**
     * 管理员获取所有通知（不限用户类型）
     */
    @Operation(summary = "管理员获取所有通知", description = "管理员查看所有用户类型的通知，支持完整的查询和筛选")
    @GetMapping("/admin/all")
    public Result<Map<String, Object>> getAllNotificationsForAdmin(
            @Parameter(description = "用户类型") @RequestParam(required = false) String userType,
            @Parameter(description = "通知状态") @RequestParam(required = false) String status,
            @Parameter(description = "通知类型") @RequestParam(required = false) String type,
            @Parameter(description = "搜索关键词") @RequestParam(required = false) String keyword,
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") @Positive Integer page,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "10") @Positive Integer size) {
        
        try {
            Map<String, Object> params = new HashMap<>();
            params.put("userType", userType);
            params.put("status", status);
            params.put("type", type);
            params.put("keyword", keyword);
            
            if (page != null && size != null) {
                int offset = (page - 1) * size;
                params.put("offset", offset);
                params.put("limit", size);
            }
            
            List<NotificationDTO> notifications = notificationsService.getAllNotificationsForAdmin(params);
            Integer total = notificationsService.countNotifications(userType, status, type);
            
            Map<String, Object> result = new HashMap<>();
            result.put("list", notifications);
            result.put("total", total);
            result.put("current", page);
            result.put("size", size);
            result.put("pages", (int) Math.ceil((double) total / size));
            
            return Result.success(result);
            
        } catch (Exception e) {
            log.error("管理员获取所有通知失败", e);
            return Result.error("获取通知失败: " + e.getMessage());
        }
    }

    /**
     * 获取最近通知
     */
    @Operation(summary = "获取最近通知", description = "按时间倒序获取最近的通知")
    @GetMapping("/recent")
    public Result<List<NotificationDTO>> getRecentNotifications(
            @Parameter(description = "用户类型") @RequestParam(required = false) String userType,
            @Parameter(description = "限制数量") @RequestParam(defaultValue = "5") @Positive Integer limit) {
        
        try {
            List<NotificationDTO> notifications = notificationsService.getRecentNotifications(
                    null, userType, limit);
            
            return Result.success(notifications);
            
        } catch (Exception e) {
            log.error("获取最近通知失败，参数: userType={}, limit={}", userType, limit, e);
            return Result.error("获取最近通知失败: " + e.getMessage());
        }
    }

    /**
     * 获取未读通知
     */
    @Operation(summary = "获取未读通知", description = "获取未读状态的通知列表")
    @GetMapping("/unread")
    public Result<List<NotificationDTO>> getUnreadNotifications(
            @Parameter(description = "用户类型") @RequestParam(required = false) String userType) {
        
        try {
            List<NotificationDTO> notifications = notificationsService.getUnreadNotifications(
                    null, userType);
            
            return Result.success(notifications);
            
        } catch (Exception e) {
            log.error("获取未读通知失败，参数: userType={}", userType, e);
            return Result.error("获取未读通知失败: " + e.getMessage());
        }
    }

    /**
     * 获取未读通知数量
     */
    @Operation(summary = "获取未读通知数量", description = "统计未读通知数量")
    @GetMapping("/unread/count")
    public Result<Integer> getUnreadCount(
            @Parameter(description = "用户类型") @RequestParam(required = false) String userType,
            @Parameter(description = "通知类型") @RequestParam(required = false) String type) {
        
        try {
            Integer count = notificationsService.getUnreadCount(null, userType, type);
            
            return Result.success(count);
            
        } catch (Exception e) {
            log.error("获取未读通知数量失败，参数: userType={}, type={}", userType, type, e);
            return Result.error("获取未读通知数量失败: " + e.getMessage());
        }
    }

    /**
     * 获取通知详情
     */
    @Operation(summary = "获取通知详情", description = "根据ID获取通知的详细信息")
    @GetMapping("/{id}")
    public Result<NotificationDTO> getNotificationDetail(
            @Parameter(description = "通知ID") @PathVariable @NotNull @Positive Long id) {
        
        try {
            NotificationDTO notification = notificationsService.getNotificationDetail(id, ADMIN_USER_ID);
            
            if (notification == null) {
                return Result.error("通知不存在");
            }
            
            return Result.success(notification);
            
        } catch (Exception e) {
            log.error("获取通知详情失败，ID: {}", id, e);
            return Result.error("获取通知详情失败: " + e.getMessage());
        }
    }

    /**
     * 创建通知 - 匹配前端简化字段
     * 前端保留字段: title(标题), content(内容), userType(目标用户), type(类型), status(状态)
     * 后端自动处理: priority(优先级), isRead(阅读状态), data/image/linkId/linkType(清理空值)
     */
    @Operation(summary = "创建通知", description = "创建新的通知公告，支持简化字段输入")
    @PostMapping
    public Result<NotificationDTO> createNotification(
            @Parameter(description = "通知数据，包含title、content、userType、type、status等核心字段") 
            @RequestBody @Valid NotificationDTO notificationDTO) {
        
        try {
            // 记录接收到的字段用于调试
            log.debug("接收到的通知数据 - 标题: {}, 用户类型: {}, 通知类型: {}, 状态: {}", 
                     notificationDTO.getTitle(), 
                     notificationDTO.getUserType(), 
                     notificationDTO.getType(), 
                     notificationDTO.getStatus());
            
            NotificationDTO createdNotification = notificationsService.createNotification(
                    notificationDTO, ADMIN_USER_ID);
            
            return Result.success(createdNotification, "创建通知成功");
            
        } catch (Exception e) {
            log.error("创建通知失败，数据: {}", notificationDTO, e);
            return Result.error("创建通知失败: " + e.getMessage());
        }
    }

    /**
     * 更新通知 - 匹配前端简化字段
     * 前端保留字段: title(标题), content(内容), userType(目标用户), type(类型), status(状态)
     * 后端自动处理: priority(优先级), isRead(阅读状态), data/image/linkId/linkType(清理空值)
     */
    @Operation(summary = "更新通知", description = "根据ID更新通知信息，支持简化字段输入")
    @PutMapping("/{id}")
    public Result<NotificationDTO> updateNotification(
            @Parameter(description = "通知ID") @PathVariable @NotNull @Positive Long id,
            @Parameter(description = "通知数据，包含title、content、userType、type、status等核心字段") 
            @RequestBody @Valid NotificationDTO notificationDTO) {
        
        try {
            // 记录接收到的字段用于调试
            log.debug("更新通知 ID: {}, 数据 - 标题: {}, 用户类型: {}, 通知类型: {}, 状态: {}", 
                     id,
                     notificationDTO.getTitle(), 
                     notificationDTO.getUserType(), 
                     notificationDTO.getType(), 
                     notificationDTO.getStatus());
            
            NotificationDTO updatedNotification = notificationsService.updateNotification(
                    id, notificationDTO, ADMIN_USER_ID);
            
            return Result.success(updatedNotification, "更新通知成功");
            
        } catch (Exception e) {
            log.error("更新通知失败，ID: {}", id, e);
            return Result.error("更新通知失败: " + e.getMessage());
        }
    }

    /**
     * 删除通知
     */
    @Operation(summary = "删除通知", description = "根据ID删除通知")
    @DeleteMapping("/{id}")
    public Result<Void> deleteNotification(
            @Parameter(description = "通知ID") @PathVariable @NotNull @Positive Long id) {
        
        try {
            boolean success = notificationsService.deleteNotification(id, ADMIN_USER_ID);
            
            if (success) {
                return Result.success(null, "删除通知成功");
            } else {
                return Result.error("删除通知失败");
            }
            
        } catch (Exception e) {
            log.error("删除通知失败，ID: {}", id, e);
            return Result.error("删除通知失败: " + e.getMessage());
        }
    }

    /**
     * 批量删除通知
     */
    @Operation(summary = "批量删除通知", description = "根据ID列表批量删除通知")
    @DeleteMapping("/batch")
    public Result<Map<String, Object>> batchDeleteNotifications(
            @Parameter(description = "通知ID列表") @RequestBody List<Long> ids) {
        
        try {
            if (ids == null || ids.isEmpty()) {
                return Result.error("请选择要删除的通知");
            }
            
            int deletedCount = notificationsService.batchDeleteNotifications(ids, ADMIN_USER_ID);
            
            Map<String, Object> result = new HashMap<>();
            result.put("deletedCount", deletedCount);
            result.put("totalRequested", ids.size());
            
            return Result.success(result, "批量删除完成，成功删除 " + deletedCount + " 条通知");
            
        } catch (Exception e) {
            log.error("批量删除通知失败", e);
            return Result.error("批量删除通知失败: " + e.getMessage());
        }
    }

    /**
     * 标记通知已读
     */
    @Operation(summary = "标记通知已读", description = "将指定通知标记为已读状态")
    @PutMapping("/{id}/read")
    public Result<Void> markAsRead(
            @Parameter(description = "通知ID") @PathVariable @NotNull @Positive Long id) {
        
        try {
            boolean success = notificationsService.markAsRead(id, ADMIN_USER_ID);
            
            if (success) {
                return Result.success(null, "标记已读成功");
            } else {
                return Result.error("标记已读失败");
            }
            
        } catch (Exception e) {
            log.error("标记通知已读失败，ID: {}", id, e);
            return Result.error("标记已读失败: " + e.getMessage());
        }
    }

    /**
     * 批量标记已读
     */
    @Operation(summary = "批量标记已读", description = "批量将通知标记为已读")
    @PutMapping("/batch/read")
    public Result<Map<String, Object>> batchMarkAsRead(
            @Parameter(description = "通知ID列表") @RequestBody List<Long> ids) {
        
        try {
            if (ids == null || ids.isEmpty()) {
                return Result.error("请选择要标记的通知");
            }
            
            int markedCount = notificationsService.batchMarkAsRead(ids, ADMIN_USER_ID);
            
            Map<String, Object> result = new HashMap<>();
            result.put("markedCount", markedCount);
            result.put("totalRequested", ids.size());
            
            return Result.success(result, "批量标记完成，成功标记 " + markedCount + " 条通知为已读");
            
        } catch (Exception e) {
            log.error("批量标记已读失败", e);
            return Result.error("批量标记已读失败: " + e.getMessage());
        }
    }

    /**
     * 发布通知
     */
    @Operation(summary = "发布通知", description = "将草稿状态的通知发布为正式通知")
    @PutMapping("/{id}/publish")
    public Result<Void> publishNotification(
            @Parameter(description = "通知ID") @PathVariable @NotNull @Positive Long id) {
        
        try {
            boolean success = notificationsService.publishNotification(id, ADMIN_USER_ID);
            
            if (success) {
                return Result.success(null, "发布通知成功");
            } else {
                return Result.error("发布通知失败");
            }
            
        } catch (Exception e) {
            log.error("发布通知失败，ID: {}", id, e);
            return Result.error("发布通知失败: " + e.getMessage());
        }
    }

    /**
     * 归档通知
     */
    @Operation(summary = "归档通知", description = "将通知状态设置为已归档")
    @PutMapping("/{id}/archive")
    public Result<Void> archiveNotification(
            @Parameter(description = "通知ID") @PathVariable @NotNull @Positive Long id) {
        
        try {
            boolean success = notificationsService.archiveNotification(id, ADMIN_USER_ID);
            
            if (success) {
                return Result.success(null, "归档通知成功");
            } else {
                return Result.error("归档通知失败");
            }
            
        } catch (Exception e) {
            log.error("归档通知失败，ID: {}", id, e);
            return Result.error("归档通知失败: " + e.getMessage());
        }
    }

    /**
     * 创建系统广播通知
     */
    @Operation(summary = "创建系统广播通知", description = "向指定用户类型发送系统广播通知")
    @PostMapping("/broadcast")
    public Result<List<NotificationDTO>> createSystemBroadcast(
            @Parameter(description = "通知标题") @RequestParam String title,
            @Parameter(description = "通知内容") @RequestParam String content,
            @Parameter(description = "通知类型") @RequestParam(defaultValue = "system") String type,
            @Parameter(description = "目标用户类型列表") @RequestParam List<String> targetUserTypes,
            @Parameter(description = "优先级(1-3)") @RequestParam(defaultValue = "2") Integer priority,
            @Parameter(description = "附加数据") @RequestBody(required = false) Object data) {
        
        try {
            List<NotificationDTO> createdNotifications = notificationsService.createSystemBroadcast(
                    title, content, type, targetUserTypes, priority, data, ADMIN_USER_ID);
            
            return Result.success(createdNotifications, 
                    "系统广播创建成功，共创建 " + createdNotifications.size() + " 条通知");
            
        } catch (Exception e) {
            log.error("创建系统广播失败，标题: {}", title, e);
            return Result.error("创建系统广播失败: " + e.getMessage());
        }
    }

    /**
     * 获取通知统计概览
     */
    @Operation(summary = "获取通知统计概览", description = "获取通知系统的整体统计数据")
    @GetMapping("/statistics")
    public Result<Map<String, Object>> getNotificationStatistics(
            @Parameter(description = "用户类型") @RequestParam(required = false) String userType,
            @Parameter(description = "开始日期 yyyy-MM-dd") @RequestParam(required = false) String startDate,
            @Parameter(description = "结束日期 yyyy-MM-dd") @RequestParam(required = false) String endDate) {
        
        try {
            Map<String, Object> statistics = notificationsService.getNotificationStatistics(userType, startDate, endDate);
            
            return Result.success(statistics);
            
        } catch (Exception e) {
            log.error("获取通知统计概览失败", e);
            return Result.error("获取统计数据失败: " + e.getMessage());
        }
    }

    /**
     * 按类型统计通知数量
     */
    @Operation(summary = "按类型统计通知数量", description = "获取不同类型通知的数量统计")
    @GetMapping("/statistics/type")
    public Result<Map<String, Integer>> countNotificationsByType(
            @Parameter(description = "用户类型") @RequestParam(required = false) String userType,
            @Parameter(description = "通知状态") @RequestParam(required = false) String status) {
        
        try {
            Map<String, Integer> statistics = notificationsService.countNotificationsByType(userType, status);
            
            return Result.success(statistics);
            
        } catch (Exception e) {
            log.error("按类型统计通知数量失败", e);
            return Result.error("统计失败: " + e.getMessage());
        }
    }

    /**
     * 按用户类型统计通知数量
     */
    @Operation(summary = "按用户类型统计通知数量", description = "获取不同用户类型的通知数量统计")
    @GetMapping("/statistics/userType")
    public Result<Map<String, Integer>> countNotificationsByUserType(
            @Parameter(description = "通知类型") @RequestParam(required = false) String type,
            @Parameter(description = "通知状态") @RequestParam(required = false) String status) {
        
        try {
            Map<String, Integer> statistics = notificationsService.countNotificationsByUserType(type, status);
            
            return Result.success(statistics);
            
        } catch (Exception e) {
            log.error("按用户类型统计通知数量失败", e);
            return Result.error("统计失败: " + e.getMessage());
        }
    }

    /**
     * 按状态统计通知数量
     */
    @Operation(summary = "按状态统计通知数量", description = "获取不同状态通知的数量统计")
    @GetMapping("/statistics/status")
    public Result<Map<String, Integer>> countNotificationsByStatus(
            @Parameter(description = "用户类型") @RequestParam(required = false) String userType,
            @Parameter(description = "通知类型") @RequestParam(required = false) String type) {
        
        try {
            Map<String, Integer> statistics = notificationsService.countNotificationsByStatus(userType, type);
            
            return Result.success(statistics);
            
        } catch (Exception e) {
            log.error("按状态统计通知数量失败", e);
            return Result.error("统计失败: " + e.getMessage());
        }
    }

    /**
     * 批量发布通知
     */
    @Operation(summary = "批量发布通知", description = "将多个草稿状态的通知批量发布")
    @PutMapping("/batch/publish")
    public Result<Map<String, Object>> batchPublishNotifications(
            @Parameter(description = "通知ID列表") @RequestBody List<Long> ids) {
        
        try {
            if (ids == null || ids.isEmpty()) {
                return Result.error("请选择要发布的通知");
            }
            
            int publishedCount = notificationsService.batchPublishNotifications(ids, ADMIN_USER_ID);
            
            Map<String, Object> result = new HashMap<>();
            result.put("publishedCount", publishedCount);
            result.put("totalRequested", ids.size());
            
            return Result.success(result, "批量发布完成，成功发布 " + publishedCount + " 条通知");
            
        } catch (Exception e) {
            log.error("批量发布通知失败", e);
            return Result.error("批量发布通知失败: " + e.getMessage());
        }
    }

    /**
     * 批量归档通知
     */
    @Operation(summary = "批量归档通知", description = "将多个通知批量设置为归档状态")
    @PutMapping("/batch/archive")
    public Result<Map<String, Object>> batchArchiveNotifications(
            @Parameter(description = "通知ID列表") @RequestBody List<Long> ids) {
        
        try {
            if (ids == null || ids.isEmpty()) {
                return Result.error("请选择要归档的通知");
            }
            
            int archivedCount = notificationsService.batchArchiveNotifications(ids, ADMIN_USER_ID);
            
            Map<String, Object> result = new HashMap<>();
            result.put("archivedCount", archivedCount);
            result.put("totalRequested", ids.size());
            
            return Result.success(result, "批量归档完成，成功归档 " + archivedCount + " 条通知");
            
        } catch (Exception e) {
            log.error("批量归档通知失败", e);
            return Result.error("批量归档通知失败: " + e.getMessage());
        }
    }


    /**
     * 清理过期通知
     */
    @Operation(summary = "清理过期通知", description = "清理指定天数前的已归档通知")
    @DeleteMapping("/cleanup")
    public Result<Map<String, Object>> cleanupExpiredNotifications(
            @Parameter(description = "保留天数") @RequestParam(defaultValue = "30") Integer daysToKeep) {
        
        try {
            int cleanedCount = notificationsService.cleanupExpiredNotifications(daysToKeep);
            
            Map<String, Object> result = new HashMap<>();
            result.put("cleanedCount", cleanedCount);
            result.put("daysToKeep", daysToKeep);
            
            return Result.success(result, "清理完成，删除了 " + cleanedCount + " 条过期通知");
            
        } catch (Exception e) {
            log.error("清理过期通知失败", e);
            return Result.error("清理失败: " + e.getMessage());
        }
    }

    /**
     * 处理CORS预检请求
     */
    @Operation(summary = "处理预检请求", description = "处理CORS预检请求")
    @RequestMapping(value = "/**", method = RequestMethod.OPTIONS)
    public Result<Void> handleOptionsRequest() {
        return Result.success(null, "OK");
    }

    /**
     * 获取餐厅列表（供通知发布使用）
     */
    @Operation(summary = "获取餐厅列表", description = "获取所有可用餐厅列表，供通知发布时选择餐厅使用")
    @GetMapping("/restaurants")
    public Result<List<Map<String, Object>>> getRestaurantsForNotification() {
        try {
            // 获取所有活跃状态的餐厅
            List<Map<String, Object>> restaurants = notificationsService.getRestaurantsForNotification();
            
            return Result.success(restaurants, "获取餐厅列表成功");
            
        } catch (Exception e) {
            log.error("获取餐厅列表失败", e);
            return Result.error("获取餐厅列表失败: " + e.getMessage());
        }
    }
} 