package com.example.demo01.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.demo01.mapper.SuggestionsMapper;
import com.example.demo01.pojo.Suggestions;
import com.example.demo01.service.SuggestionsService;
import com.example.demo01.service.EmailService;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.io.FileOutputStream;
import java.io.FileWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * 建议业务服务实现类
 * 
 * @author AI Assistant
 * @since 2024-12-19
 */
@Slf4j
@Service
public class SuggestionsServiceImpl extends ServiceImpl<SuggestionsMapper, Suggestions> 
        implements SuggestionsService {

    @Autowired
    private SuggestionsMapper suggestionsMapper;

    @Autowired
    private EmailService emailService;

    // ==================== 基础CRUD操作 ====================

    @Override
    public IPage<Suggestions> getSuggestionsPage(Integer current, Integer size, Map<String, Object> params) {
        log.info("分页查询建议列表，current: {}, size: {}, params: {}", current, size, params);
        try {
            Page<Suggestions> page = new Page<>(current, size);
            IPage<Suggestions> result = suggestionsMapper.selectSuggestionsPage(page, params);
            
            // 为返回数据添加默认值处理
            if (result.getRecords() != null) {
                result.getRecords().forEach(suggestion -> {
                    if (suggestion.getUserType() == null || suggestion.getUserType().trim().isEmpty()) {
                        suggestion.setUserType("campus"); // 设置默认用户类型
                    }
                });
            }
            
            return result;
        } catch (Exception e) {
            log.error("分页查询建议列表失败", e);
            throw new RuntimeException("查询建议列表失败");
        }
    }

    @Override
    public Suggestions getSuggestionDetail(Long suggestionId) {
        log.info("根据ID查询建议详情，suggestionId: {}", suggestionId);
        try {
            return suggestionsMapper.selectSuggestionDetail(suggestionId);
        } catch (Exception e) {
            log.error("查询建议详情失败", e);
            throw new RuntimeException("查询建议详情失败");
        }
    }

    @Override
    public Suggestions getSuggestionById(Long suggestionId) {
        // 别名方法，直接调用 getSuggestionDetail
        return getSuggestionDetail(suggestionId);
    }

    @Override
    @Transactional
    public Boolean createSuggestion(Suggestions suggestion) {
        log.info("创建建议，title: {}, userId: {}", suggestion.getTitle(), suggestion.getUserId());
        try {
            // 设置默认值
            if (suggestion.getUserType() == null) {
                suggestion.setUserType("campus");
            }
            if (suggestion.getPriority() == null) {
                suggestion.setPriority(2);
            }
            if (suggestion.getStatus() == null) {
                suggestion.setStatus("pending");
            }
            
            suggestion.setCreatedAt(LocalDateTime.now());
            suggestion.setUpdatedAt(LocalDateTime.now());

            int result = suggestionsMapper.insert(suggestion);
            
            if (result > 0) {
                log.info("建议创建成功，ID: {}", suggestion.getId());
                return true;
            }
            return false;
        } catch (Exception e) {
            log.error("创建建议失败", e);
            throw new RuntimeException("创建建议失败：" + e.getMessage());
        }
    }

    @Override
    @Transactional
    public Boolean updateSuggestion(Long suggestionId, Suggestions suggestion) {
        log.info("更新建议，suggestionId: {}", suggestionId);
        try {
            // 检查建议是否存在
            Suggestions existingSuggestion = suggestionsMapper.selectById(suggestionId);
            if (existingSuggestion == null) {
                throw new RuntimeException("建议不存在");
            }

            // 更新字段
            suggestion.setId(suggestionId);
            suggestion.setUpdatedAt(LocalDateTime.now());

            int result = suggestionsMapper.updateById(suggestion);
            
            if (result > 0) {
                log.info("建议更新成功，ID: {}", suggestionId);
                return true;
            }
            return false;
        } catch (Exception e) {
            log.error("更新建议失败", e);
            throw new RuntimeException("更新建议失败：" + e.getMessage());
        }
    }

    @Override
    @Transactional
    public Boolean deleteSuggestion(Long suggestionId) {
        log.info("删除建议，suggestionId: {}", suggestionId);
        try {
            int result = suggestionsMapper.deleteById(suggestionId);
            
            if (result > 0) {
                log.info("建议删除成功，ID: {}", suggestionId);
                return true;
            }
            return false;
        } catch (Exception e) {
            log.error("删除建议失败", e);
            throw new RuntimeException("删除建议失败");
        }
    }

    @Override
    @Transactional
    public Boolean batchDeleteSuggestions(List<Long> suggestionIds) {
        log.info("批量删除建议，suggestionIds: {}", suggestionIds);
        try {
            if (suggestionIds == null || suggestionIds.isEmpty()) {
                return false;
            }

            Integer result = suggestionsMapper.softDeleteByIds(suggestionIds, LocalDateTime.now());
            
            if (result > 0) {
                log.info("批量删除建议成功，删除数量: {}", result);
                return true;
            }
            return false;
        } catch (Exception e) {
            log.error("批量删除建议失败", e);
            throw new RuntimeException("批量删除建议失败");
        }
    }

    // ==================== 状态管理 ====================

    @Override
    @Transactional
    public Boolean updateSuggestionStatus(Long suggestionId, String status, String adminReply, Long adminId) {
        log.info("更新建议状态，suggestionId: {}, status: {}, adminId: {}", suggestionId, status, adminId);
        try {
            LocalDateTime now = LocalDateTime.now();
            Integer result = suggestionsMapper.updateSuggestionStatus(
                suggestionId, status, adminReply, adminId, now, now);
            
            if (result > 0) {
                log.info("建议状态更新成功，ID: {}", suggestionId);
                return true;
            }
            return false;
        } catch (Exception e) {
            log.error("更新建议状态失败", e);
            throw new RuntimeException("更新建议状态失败");
        }
    }

    @Override
    @Transactional
    public Boolean batchUpdateSuggestionStatus(List<Long> suggestionIds, String status, Long adminId) {
        log.info("批量更新建议状态，suggestionIds: {}, status: {}, adminId: {}", suggestionIds, status, adminId);
        try {
            if (suggestionIds == null || suggestionIds.isEmpty()) {
                return false;
            }

            Integer result = suggestionsMapper.batchUpdateStatus(suggestionIds, status, adminId, LocalDateTime.now());
            
            if (result > 0) {
                log.info("批量更新建议状态成功，更新数量: {}", result);
                return true;
            }
            return false;
        } catch (Exception e) {
            log.error("批量更新建议状态失败", e);
            throw new RuntimeException("批量更新建议状态失败");
        }
    }

    @Override
    @Transactional
    public Boolean startProcessingSuggestion(Long suggestionId, Long adminId) {
        log.info("开始处理建议，suggestionId: {}, adminId: {}", suggestionId, adminId);
        try {
            return updateSuggestionStatus(suggestionId, "processing", "管理员已开始处理此建议", adminId);
        } catch (Exception e) {
            log.error("开始处理建议失败", e);
            throw new RuntimeException("开始处理建议失败");
        }
    }

    @Override
    @Transactional
    public Boolean resolveSuggestion(Long suggestionId, String adminReply, Long adminId) {
        log.info("解决建议，suggestionId: {}, adminId: {}", suggestionId, adminId);
        try {
            return updateSuggestionStatus(suggestionId, "resolved", adminReply, adminId);
        } catch (Exception e) {
            log.error("解决建议失败", e);
            throw new RuntimeException("解决建议失败");
        }
    }

    @Override
    @Transactional
    public Boolean rejectSuggestion(Long suggestionId, String reason, Long adminId) {
        log.info("拒绝建议，suggestionId: {}, adminId: {}", suggestionId, adminId);
        try {
            return updateSuggestionStatus(suggestionId, "rejected", reason, adminId);
        } catch (Exception e) {
            log.error("拒绝建议失败", e);
            throw new RuntimeException("拒绝建议失败");
        }
    }

    // ==================== 优先级管理 ====================

    @Override
    @Transactional
    public Boolean updateSuggestionPriority(Long suggestionId, Integer priority) {
        log.info("更新建议优先级，suggestionId: {}, priority: {}", suggestionId, priority);
        try {
            Integer result = suggestionsMapper.updatePriority(suggestionId, priority, LocalDateTime.now());
            
            if (result > 0) {
                log.info("建议优先级更新成功，ID: {}", suggestionId);
                return true;
            }
            return false;
        } catch (Exception e) {
            log.error("更新建议优先级失败", e);
            throw new RuntimeException("更新建议优先级失败");
        }
    }

    @Override
    @Transactional
    public Boolean batchUpdateSuggestionPriority(List<Long> suggestionIds, Integer priority) {
        log.info("批量更新建议优先级，suggestionIds: {}, priority: {}", suggestionIds, priority);
        try {
            if (suggestionIds == null || suggestionIds.isEmpty()) {
                return false;
            }

            int successCount = 0;
            for (Long suggestionId : suggestionIds) {
                if (updateSuggestionPriority(suggestionId, priority)) {
                    successCount++;
                }
            }
            
            log.info("批量更新建议优先级完成，成功数量: {}", successCount);
            return successCount > 0;
        } catch (Exception e) {
            log.error("批量更新建议优先级失败", e);
            throw new RuntimeException("批量更新建议优先级失败");
        }
    }

    @Override
    @Transactional
    public Boolean setSuggestionPriority(Long suggestionId, Integer priority, Long adminId) {
        log.info("设置建议优先级，suggestionId: {}, priority: {}, adminId: {}", suggestionId, priority, adminId);
        // 调用现有方法，adminId用于日志记录
        return updateSuggestionPriority(suggestionId, priority);
    }

    @Override
    @Transactional
    public Boolean batchSetSuggestionPriority(List<Long> suggestionIds, Integer priority, Long adminId) {
        log.info("批量设置建议优先级，suggestionIds: {}, priority: {}, adminId: {}", suggestionIds, priority, adminId);
        // 调用现有批量方法，adminId用于日志记录
        return batchUpdateSuggestionPriority(suggestionIds, priority);
    }

    // ==================== 查询功能 ====================

    @Override
    public List<Suggestions> getSuggestionsByUserId(Long userId, Integer limit) {
        log.info("根据用户ID查询建议列表，userId: {}, limit: {}", userId, limit);
        try {
            return suggestionsMapper.selectByUserId(userId, limit);
        } catch (Exception e) {
            log.error("根据用户ID查询建议列表失败", e);
            return new ArrayList<>();
        }
    }

    @Override
    public List<Suggestions> getSuggestionsByRestaurantId(Long restaurantId, Integer limit) {
        log.info("根据餐厅ID查询建议列表，restaurantId: {}, limit: {}", restaurantId, limit);
        try {
            return suggestionsMapper.selectByRestaurantId(restaurantId, limit);
        } catch (Exception e) {
            log.error("根据餐厅ID查询建议列表失败", e);
            return new ArrayList<>();
        }
    }

    @Override
    public List<Suggestions> getSuggestionsByStatus(String status, Integer limit) {
        log.info("根据状态查询建议列表，status: {}, limit: {}", status, limit);
        try {
            return suggestionsMapper.selectByStatus(status, limit);
        } catch (Exception e) {
            log.error("根据状态查询建议列表失败", e);
            return new ArrayList<>();
        }
    }

    @Override
    public List<Suggestions> getSuggestionsByType(String type, Integer limit) {
        log.info("根据类型查询建议列表，type: {}, limit: {}", type, limit);
        try {
            return suggestionsMapper.selectByType(type, limit);
        } catch (Exception e) {
            log.error("根据类型查询建议列表失败", e);
            return new ArrayList<>();
        }
    }

    @Override
    public List<Suggestions> getSuggestionsByPriority(Integer priority, Integer limit) {
        log.info("根据优先级查询建议列表，priority: {}, limit: {}", priority, limit);
        try {
            return suggestionsMapper.selectByPriority(priority, limit);
        } catch (Exception e) {
            log.error("根据优先级查询建议列表失败", e);
            return new ArrayList<>();
        }
    }

    @Override
    public List<Suggestions> getPendingSuggestions(Integer limit) {
        log.info("获取待处理建议列表，limit: {}", limit);
        try {
            return getSuggestionsByStatus("pending", limit);
        } catch (Exception e) {
            log.error("获取待处理建议列表失败", e);
            return new ArrayList<>();
        }
    }

    @Override
    public List<Suggestions> getHighPrioritySuggestions(Integer limit) {
        log.info("获取高优先级建议列表，limit: {}", limit);
        try {
            return getSuggestionsByPriority(3, limit);
        } catch (Exception e) {
            log.error("获取高优先级建议列表失败", e);
            return new ArrayList<>();
        }
    }

    @Override
    public IPage<Suggestions> getPendingSuggestionsPage(Integer current, Integer size, Map<String, Object> params) {
        log.info("分页查询待处理建议，current: {}, size: {}, params: {}", current, size, params);
        try {
            if (params == null) {
                params = new HashMap<>();
            }
            params.put("status", "pending");
            return getSuggestionsPage(current, size, params);
        } catch (Exception e) {
            log.error("分页查询待处理建议失败", e);
            return new Page<>(current, size);
        }
    }

    @Override
    public IPage<Suggestions> getProcessingSuggestionsPage(Integer current, Integer size, Map<String, Object> params) {
        log.info("分页查询处理中建议，current: {}, size: {}, params: {}", current, size, params);
        try {
            if (params == null) {
                params = new HashMap<>();
            }
            params.put("status", "processing");
            return getSuggestionsPage(current, size, params);
        } catch (Exception e) {
            log.error("分页查询处理中建议失败", e);
            return new Page<>(current, size);
        }
    }

    @Override
    public IPage<Suggestions> getResolvedSuggestionsPage(Integer current, Integer size, Map<String, Object> params) {
        log.info("分页查询已解决建议，current: {}, size: {}, params: {}", current, size, params);
        try {
            if (params == null) {
                params = new HashMap<>();
            }
            params.put("status", "resolved");
            return getSuggestionsPage(current, size, params);
        } catch (Exception e) {
            log.error("分页查询已解决建议失败", e);
            return new Page<>(current, size);
        }
    }

    @Override
    public IPage<Suggestions> getSuggestionsByRestaurantPage(Long restaurantId, Integer current, Integer size, Map<String, Object> params) {
        log.info("分页查询餐厅建议，restaurantId: {}, current: {}, size: {}, params: {}", restaurantId, current, size, params);
        try {
            if (params == null) {
                params = new HashMap<>();
            }
            params.put("restaurantId", restaurantId);
            return getSuggestionsPage(current, size, params);
        } catch (Exception e) {
            log.error("分页查询餐厅建议失败", e);
            return new Page<>(current, size);
        }
    }

    // ==================== 搜索功能 ====================

    @Override
    public List<Suggestions> searchSuggestions(String keyword, Integer limit) {
        log.info("根据关键词搜索建议，keyword: {}, limit: {}", keyword, limit);
        try {
            return suggestionsMapper.searchByKeyword(keyword, limit);
        } catch (Exception e) {
            log.error("搜索建议失败", e);
            return new ArrayList<>();
        }
    }

    @Override
    public List<Suggestions> advancedSearchSuggestions(Map<String, Object> params, Integer limit) {
        log.info("高级搜索建议，params: {}, limit: {}", params, limit);
        try {
            // 这里可以根据具体需求实现高级搜索逻辑
            String keyword = (String) params.get("keyword");
            if (StringUtils.hasText(keyword)) {
                return searchSuggestions(keyword, limit);
            }
            return new ArrayList<>();
        } catch (Exception e) {
            log.error("高级搜索建议失败", e);
            return new ArrayList<>();
        }
    }

    @Override
    public IPage<Suggestions> advancedSearchSuggestions(Map<String, Object> params, Integer current, Integer size) {
        log.info("高级搜索建议（分页），params: {}, current: {}, size: {}", params, current, size);
        try {
            return getSuggestionsPage(current, size, params);
        } catch (Exception e) {
            log.error("高级搜索建议（分页）失败", e);
            return new Page<>(current, size);
        }
    }







    // ==================== 数据验证 ====================

    @Override
    public Map<String, Object> validateSuggestion(Suggestions suggestion) {
        Map<String, Object> result = new HashMap<>();
        List<String> errors = new ArrayList<>();
        
        try {
            if (suggestion.getUserId() == null) {
                errors.add("用户ID不能为空");
            }
            
            if (!StringUtils.hasText(suggestion.getType())) {
                errors.add("建议类型不能为空");
            } else if (!Arrays.asList("service", "food", "environment", "facility", "other").contains(suggestion.getType())) {
                errors.add("建议类型无效");
            }
            
            if (!StringUtils.hasText(suggestion.getTitle())) {
                errors.add("建议标题不能为空");
            } else if (suggestion.getTitle().length() > 200) {
                errors.add("建议标题长度不能超过200字符");
            }
            
            if (!StringUtils.hasText(suggestion.getContent())) {
                errors.add("建议内容不能为空");
            }
            
            if (suggestion.getPriority() != null && (suggestion.getPriority() < 1 || suggestion.getPriority() > 3)) {
                errors.add("优先级必须在1-3之间");
            }
            
            if (suggestion.getContactInfo() != null && suggestion.getContactInfo().length() > 100) {
                errors.add("联系方式长度不能超过100字符");
            }
            
            result.put("valid", errors.isEmpty());
            result.put("errors", errors);
            
        } catch (Exception e) {
            log.error("验证建议数据失败", e);
            result.put("valid", false);
            result.put("errors", Arrays.asList("验证失败：" + e.getMessage()));
        }
        
        return result;
    }

    @Override
    public Boolean canUserSubmitSuggestion(Long userId) {
        log.info("检查用户是否可以提交建议，userId: {}", userId);
        try {
            // 检查用户在最近15分钟内是否已提交建议（防止频繁提交）
            return suggestionsMapper.canUserSubmitSuggestion(userId, 15);
        } catch (Exception e) {
            log.error("检查用户是否可以提交建议失败", e);
            return true; // 出错时允许提交
        }
    }

    @Override
    public Boolean checkSuggestionExists(Long suggestionId) {
        try {
            return suggestionsMapper.selectById(suggestionId) != null;
        } catch (Exception e) {
            log.error("检查建议是否存在失败", e);
            return false;
        }
    }

    // ==================== 通知功能 ====================

    @Override
    public Boolean sendSuggestionNotification(Long suggestionId, String notificationType) {
        log.info("发送建议处理通知，suggestionId: {}, notificationType: {}", suggestionId, notificationType);
        try {
            Suggestions suggestion = suggestionsMapper.selectById(suggestionId);
            if (suggestion == null) {
                log.warn("建议不存在，无法发送通知，suggestionId: {}", suggestionId);
                return false;
            }
            
            // 根据通知类型发送相应通知
            switch (notificationType) {
                case "processing":
                    sendProcessingNotification(suggestion);
                    break;
                case "resolved":
                    sendResolvedNotification(suggestion);
                    break;
                case "rejected":
                    sendRejectedNotification(suggestion);
                    break;
                default:
                    log.warn("未知的通知类型: {}", notificationType);
                    return false;
            }
            
            log.info("建议处理通知发送成功");
            return true;
        } catch (Exception e) {
            log.error("发送建议处理通知失败", e);
            return false;
        }
    }

    /**
     * 发送处理中通知
     */
    private void sendProcessingNotification(Suggestions suggestion) {
        log.info("发送处理中通知，建议ID: {}, 用户ID: {}", suggestion.getId(), suggestion.getUserId());
        try {
            // 获取用户邮箱 - 在实际项目中需要从用户表获取
            String userEmail = getUserEmailById(suggestion.getUserId());
            if (userEmail != null) {
                emailService.sendSuggestionStatusChangeNotification(
                    userEmail, 
                    suggestion.getTitle(), 
                    "pending", 
                    "processing", 
                    "您的建议已被管理员接受，正在处理中，请耐心等待。"
                );
            }
        } catch (Exception e) {
            log.error("发送处理中通知失败", e);
        }
    }

    /**
     * 发送已解决通知
     */
    private void sendResolvedNotification(Suggestions suggestion) {
        log.info("发送已解决通知，建议ID: {}, 用户ID: {}", suggestion.getId(), suggestion.getUserId());
        try {
            // 获取用户邮箱 - 在实际项目中需要从用户表获取
            String userEmail = getUserEmailById(suggestion.getUserId());
            if (userEmail != null) {
                emailService.sendSuggestionReplyNotification(
                    userEmail, 
                    suggestion.getTitle(), 
                    suggestion.getAdminReply() != null ? suggestion.getAdminReply() : "您的建议已得到妥善处理。", 
                    "resolved"
                );
            }
        } catch (Exception e) {
            log.error("发送已解决通知失败", e);
        }
    }

    /**
     * 发送已拒绝通知
     */
    private void sendRejectedNotification(Suggestions suggestion) {
        log.info("发送已拒绝通知，建议ID: {}, 用户ID: {}", suggestion.getId(), suggestion.getUserId());
        try {
            // 获取用户邮箱 - 在实际项目中需要从用户表获取
            String userEmail = getUserEmailById(suggestion.getUserId());
            if (userEmail != null) {
                emailService.sendSuggestionReplyNotification(
                    userEmail, 
                    suggestion.getTitle(), 
                    suggestion.getAdminReply() != null ? suggestion.getAdminReply() : "很抱歉，您的建议暂时无法采纳。", 
                    "rejected"
                );
            }
        } catch (Exception e) {
            log.error("发送已拒绝通知失败", e);
        }
    }

    /**
     * 根据用户ID获取用户邮箱
     * 在实际项目中需要查询用户表
     */
    private String getUserEmailById(Long userId) {
        // TODO: 实际项目中需要查询用户表获取邮箱
        // 示例：return userMapper.selectEmailById(userId);
        log.info("获取用户邮箱，用户ID: {}", userId);
        
        // 临时返回测试邮箱，实际项目中需要从数据库获取
        return "2380567063@qq.com";
    }

    @Override
    public Boolean batchSendSuggestionNotifications(List<Long> suggestionIds, String notificationType) {
        log.info("批量发送建议处理通知，suggestionIds: {}, notificationType: {}", suggestionIds, notificationType);
        try {
            if (suggestionIds == null || suggestionIds.isEmpty()) {
                return false;
            }

            int successCount = 0;
            for (Long suggestionId : suggestionIds) {
                if (sendSuggestionNotification(suggestionId, notificationType)) {
                    successCount++;
                }
            }
            
            log.info("批量发送建议处理通知完成，成功数量: {}", successCount);
            return successCount > 0;
        } catch (Exception e) {
            log.error("批量发送建议处理通知失败", e);
            return false;
        }
    }

    // ==================== 导出功能 ====================

    @Override
    public Map<String, Object> exportSuggestions(Map<String, Object> params, String format) {
        log.info("导出建议数据，params: {}, format: {}", params, format);
        Map<String, Object> result = new HashMap<>();
        
        try {
            // 获取要导出的建议数据
            List<Suggestions> suggestions = suggestionsMapper.selectExportSuggestions(params);
            
            // 生成文件名
            String fileName = "suggestions_export_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            
            if ("csv".equalsIgnoreCase(format)) {
                // 导出CSV格式
                String csvFilePath = generateSuggestionsCsvFile(suggestions, fileName);
                result.put("fileUrl", csvFilePath);
                result.put("fileName", fileName + ".csv");
            } else if ("excel".equalsIgnoreCase(format)) {
                // 导出Excel格式
                String excelFilePath = generateSuggestionsExcelFile(suggestions, fileName);
                result.put("fileUrl", excelFilePath);
                result.put("fileName", fileName + ".xlsx");
            } else {
                throw new IllegalArgumentException("不支持的导出格式: " + format);
            }
            
            result.put("success", true);
            result.put("message", "导出成功");
            result.put("recordCount", suggestions.size());
            result.put("exportTime", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            
        } catch (Exception e) {
            log.error("导出建议数据失败", e);
            result.put("success", false);
            result.put("message", "导出失败：" + e.getMessage());
        }
        
        return result;
    }

    @Override
    public Map<String, Object> generateSuggestionReport(Map<String, Object> params) {
        log.info("生成建议报告，params: {}", params);
        Map<String, Object> result = new HashMap<>();
        
        try {
            // 基础统计信息
            Map<String, Object> statistics = suggestionsMapper.selectSuggestionStatistics(params);
            result.put("statistics", statistics);
            
            // 按状态统计
            List<Map<String, Object>> statusStats = suggestionsMapper.countByStatus();
            result.put("statusDistribution", statusStats);
            
            // 按类型统计
            List<Map<String, Object>> typeStats = suggestionsMapper.countByType();
            result.put("typeDistribution", typeStats);
            
            // 按优先级统计
            List<Map<String, Object>> priorityStats = suggestionsMapper.countByPriority();
            result.put("priorityDistribution", priorityStats);
            
            // 按餐厅统计（前10名）
            List<Map<String, Object>> restaurantStats = suggestionsMapper.countByRestaurant(10);
            result.put("restaurantRanking", restaurantStats);
            
            // 处理时效统计
            Map<String, Object> timeStats = suggestionsMapper.selectProcessingTimeStats(params);
            result.put("processingTimeStats", timeStats);
            
            // 用户满意度统计
            Map<String, Object> satisfactionStats = suggestionsMapper.selectSatisfactionStats(params);
            result.put("satisfactionStats", satisfactionStats);
            
            // 趋势数据（最近30天）
            if (params.get("startDate") == null) {
                params.put("startDate", LocalDateTime.now().minusDays(30).format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
            }
            if (params.get("endDate") == null) {
                params.put("endDate", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
            }
            List<Map<String, Object>> trendStats = suggestionsMapper.selectSuggestionTrends(params);
            result.put("trendData", trendStats);
            
            result.put("generatedAt", LocalDateTime.now());
            result.put("success", true);
            result.put("message", "报告生成成功");
            
        } catch (Exception e) {
            log.error("生成建议报告失败", e);
            result.put("success", false);
            result.put("message", "生成报告失败：" + e.getMessage());
        }
        
        return result;
    }

    /**
     * 生成建议数据CSV文件
     */
    private String generateSuggestionsCsvFile(List<Suggestions> suggestions, String fileName) {
        try {
            // 创建导出目录
            String exportDir = System.getProperty("java.io.tmpdir") + "/canteen_exports/";
            java.io.File dir = new java.io.File(exportDir);
            if (!dir.exists()) {
                dir.mkdirs();
            }
            
            String filePath = exportDir + fileName + ".csv";
            
            try (FileWriter writer = new FileWriter(filePath, java.nio.charset.StandardCharsets.UTF_8)) {
                // CSV表头
                writer.write("建议ID,用户ID,餐厅ID,类型,标题,内容,优先级,状态,管理员回复,创建时间,更新时间\n");
                
                // 数据行
                for (Suggestions suggestion : suggestions) {
                    String title = suggestion.getTitle() != null ? suggestion.getTitle().replace("\"", "\"\"") : "";
                    String content = suggestion.getContent() != null ? suggestion.getContent().replace("\"", "\"\"") : "";
                    String adminReply = suggestion.getAdminReply() != null ? suggestion.getAdminReply().replace("\"", "\"\"") : "";
                    
                    writer.write(String.format("%s,%s,%s,%s,\"%s\",\"%s\",%s,%s,\"%s\",%s,%s\n",
                        suggestion.getId() != null ? suggestion.getId() : "",
                        suggestion.getUserId() != null ? suggestion.getUserId() : "",
                        suggestion.getRestaurantId() != null ? suggestion.getRestaurantId() : "",
                        suggestion.getType() != null ? suggestion.getType() : "",
                        title,
                        content,
                        suggestion.getPriority() != null ? suggestion.getPriority() : "",
                        suggestion.getStatus() != null ? suggestion.getStatus() : "",
                        adminReply,
                        suggestion.getCreatedAt() != null ? suggestion.getCreatedAt() : "",
                        suggestion.getUpdatedAt() != null ? suggestion.getUpdatedAt() : ""
                    ));
                }
            }
            
            log.info("建议数据CSV文件生成成功，路径: {}, 数据量: {}", filePath, suggestions.size());
            return filePath;
        } catch (Exception e) {
            log.error("生成建议数据CSV文件失败", e);
            throw new RuntimeException("生成建议数据CSV文件失败: " + e.getMessage());
        }
    }

    /**
     * 生成建议数据Excel文件
     */
    private String generateSuggestionsExcelFile(List<Suggestions> suggestions, String fileName) {
        try {
            // 创建导出目录
            String exportDir = System.getProperty("java.io.tmpdir") + "/canteen_exports/";
            java.io.File dir = new java.io.File(exportDir);
            if (!dir.exists()) {
                dir.mkdirs();
            }
            
            String filePath = exportDir + fileName + ".xlsx";
            
            // 创建工作簿和工作表
            try (Workbook workbook = new XSSFWorkbook()) {
                Sheet sheet = workbook.createSheet("建议数据");
                
                // 创建标题样式
                CellStyle headerStyle = workbook.createCellStyle();
                Font headerFont = workbook.createFont();
                headerFont.setBold(true);
                headerFont.setFontHeightInPoints((short) 12);
                headerStyle.setFont(headerFont);
                headerStyle.setFillForegroundColor(IndexedColors.LIGHT_GREEN.getIndex());
                headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
                headerStyle.setBorderBottom(BorderStyle.THIN);
                headerStyle.setBorderTop(BorderStyle.THIN);
                headerStyle.setBorderRight(BorderStyle.THIN);
                headerStyle.setBorderLeft(BorderStyle.THIN);
                
                // 创建数据样式
                CellStyle dataStyle = workbook.createCellStyle();
                dataStyle.setBorderBottom(BorderStyle.THIN);
                dataStyle.setBorderTop(BorderStyle.THIN);
                dataStyle.setBorderRight(BorderStyle.THIN);
                dataStyle.setBorderLeft(BorderStyle.THIN);
                dataStyle.setWrapText(true);
                
                // 创建状态样式
                CellStyle statusStyle = workbook.createCellStyle();
                statusStyle.cloneStyleFrom(dataStyle);
                statusStyle.setAlignment(HorizontalAlignment.CENTER);
                
                // 创建表头
                Row headerRow = sheet.createRow(0);
                String[] headers = {"建议ID", "用户ID", "餐厅ID", "类型", "标题", "内容", "优先级", "状态", "管理员回复", "创建时间", "更新时间"};
                
                for (int i = 0; i < headers.length; i++) {
                    Cell cell = headerRow.createCell(i);
                    cell.setCellValue(headers[i]);
                    cell.setCellStyle(headerStyle);
                }
                
                // 填充数据
                int rowNum = 1;
                for (Suggestions suggestion : suggestions) {
                    Row dataRow = sheet.createRow(rowNum++);
                    
                    // 建议ID
                    Cell cell0 = dataRow.createCell(0);
                    cell0.setCellValue(suggestion.getId() != null ? suggestion.getId().toString() : "");
                    cell0.setCellStyle(dataStyle);
                    
                    // 用户ID
                    Cell cell1 = dataRow.createCell(1);
                    cell1.setCellValue(suggestion.getUserId() != null ? suggestion.getUserId().toString() : "");
                    cell1.setCellStyle(dataStyle);
                    
                    // 餐厅ID
                    Cell cell2 = dataRow.createCell(2);
                    cell2.setCellValue(suggestion.getRestaurantId() != null ? suggestion.getRestaurantId().toString() : "");
                    cell2.setCellStyle(dataStyle);
                    
                    // 类型
                    Cell cell3 = dataRow.createCell(3);
                    cell3.setCellValue(suggestion.getType() != null ? suggestion.getType() : "");
                    cell3.setCellStyle(dataStyle);
                    
                    // 标题
                    Cell cell4 = dataRow.createCell(4);
                    cell4.setCellValue(suggestion.getTitle() != null ? suggestion.getTitle() : "");
                    cell4.setCellStyle(dataStyle);
                    
                    // 内容
                    Cell cell5 = dataRow.createCell(5);
                    cell5.setCellValue(suggestion.getContent() != null ? suggestion.getContent() : "");
                    cell5.setCellStyle(dataStyle);
                    
                    // 优先级
                    Cell cell6 = dataRow.createCell(6);
                    if (suggestion.getPriority() != null) {
                        cell6.setCellValue(suggestion.getPriority());
                    }
                    cell6.setCellStyle(statusStyle);
                    
                    // 状态
                    Cell cell7 = dataRow.createCell(7);
                    cell7.setCellValue(suggestion.getStatus() != null ? suggestion.getStatus() : "");
                    cell7.setCellStyle(statusStyle);
                    
                    // 管理员回复
                    Cell cell8 = dataRow.createCell(8);
                    cell8.setCellValue(suggestion.getAdminReply() != null ? suggestion.getAdminReply() : "");
                    cell8.setCellStyle(dataStyle);
                    
                    // 创建时间
                    Cell cell9 = dataRow.createCell(9);
                    cell9.setCellValue(suggestion.getCreatedAt() != null ? suggestion.getCreatedAt().toString() : "");
                    cell9.setCellStyle(dataStyle);
                    
                    // 更新时间
                    Cell cell10 = dataRow.createCell(10);
                    cell10.setCellValue(suggestion.getUpdatedAt() != null ? suggestion.getUpdatedAt().toString() : "");
                    cell10.setCellStyle(dataStyle);
                }
                
                // 自动调整列宽
                for (int i = 0; i < headers.length; i++) {
                    sheet.autoSizeColumn(i);
                    // 设置最小列宽
                    if (sheet.getColumnWidth(i) < 2000) {
                        sheet.setColumnWidth(i, 2000);
                    }
                    // 设置最大列宽（内容列和回复列需要更宽）
                    if (i == 5 || i == 8) { // 内容和管理员回复列
                        sheet.setColumnWidth(i, 20000);
                    } else if (sheet.getColumnWidth(i) > 12000) {
                        sheet.setColumnWidth(i, 12000);
                    }
                }
                
                // 冻结首行
                sheet.createFreezePane(0, 1);
                
                // 保存文件
                try (FileOutputStream outputStream = new FileOutputStream(filePath)) {
                    workbook.write(outputStream);
                }
            }
            
            log.info("建议数据Excel文件生成成功，路径: {}, 数据量: {}", filePath, suggestions.size());
            return filePath;
        } catch (Exception e) {
            log.error("生成建议数据Excel文件失败", e);
            throw new RuntimeException("生成建议数据Excel文件失败: " + e.getMessage());
        }
    }

    // ==================== 回复功能 ====================

    @Override
    @Transactional
    public Boolean replySuggestion(Long suggestionId, Long adminId, String reply) {
        log.info("回复建议，suggestionId: {}, adminId: {}, reply: {}", suggestionId, adminId, reply);
        try {
            return updateSuggestionStatus(suggestionId, "resolved", reply, adminId);
        } catch (Exception e) {
            log.error("回复建议失败", e);
            throw new RuntimeException("回复建议失败");
        }
    }

    @Override
    @Transactional
    public Boolean updateSuggestionReply(Long suggestionId, Long adminId, String newReply) {
        log.info("更新建议回复，suggestionId: {}, adminId: {}, newReply: {}", suggestionId, adminId, newReply);
        try {
            return updateSuggestionStatus(suggestionId, "resolved", newReply, adminId);
        } catch (Exception e) {
            log.error("更新建议回复失败", e);
            throw new RuntimeException("更新建议回复失败");
        }
    }

    // ==================== 标签管理 ====================

    @Override
    @Transactional
    public Boolean addSuggestionTags(Long suggestionId, List<String> tags, Long adminId) {
        log.info("为建议添加标签，suggestionId: {}, tags: {}, adminId: {}", suggestionId, tags, adminId);
        try {
            // 在实际项目中，这里需要实现标签的数据库操作
            // 目前返回成功，表示功能预留
            log.info("标签添加功能预留，建议ID: {}, 标签: {}", suggestionId, tags);
            return true;
        } catch (Exception e) {
            log.error("添加建议标签失败", e);
            throw new RuntimeException("添加建议标签失败");
        }
    }

    @Override
    @Transactional
    public Boolean removeSuggestionTags(Long suggestionId, List<String> tags, Long adminId) {
        log.info("删除建议标签，suggestionId: {}, tags: {}, adminId: {}", suggestionId, tags, adminId);
        try {
            // 在实际项目中，这里需要实现标签的数据库操作
            // 目前返回成功，表示功能预留
            log.info("标签删除功能预留，建议ID: {}, 标签: {}", suggestionId, tags);
            return true;
        } catch (Exception e) {
            log.error("删除建议标签失败", e);
            throw new RuntimeException("删除建议标签失败");
        }
    }

    @Override
    public List<Map<String, Object>> getPopularTags(Integer limit) {
        log.info("获取热门标签，limit: {}", limit);
        try {
            // 在实际项目中，这里需要查询标签使用统计
            // 目前返回空列表，表示功能预留
            List<Map<String, Object>> result = new ArrayList<>();
            log.info("热门标签功能预留，limit: {}", limit);
            return result;
        } catch (Exception e) {
            log.error("获取热门标签失败", e);
            return new ArrayList<>();
        }
    }

    // ==================== 用户通知 ====================

    @Override
    public Boolean notifyUser(Long suggestionId, String notificationType, String message, Long adminId) {
        log.info("通知用户，suggestionId: {}, notificationType: {}, message: {}, adminId: {}", 
                 suggestionId, notificationType, message, adminId);
        try {
            // 调用现有的通知方法
            return sendSuggestionNotification(suggestionId, notificationType);
        } catch (Exception e) {
            log.error("通知用户失败", e);
            return false;
        }
    }
} 