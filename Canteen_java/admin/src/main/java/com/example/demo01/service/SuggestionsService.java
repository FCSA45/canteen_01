package com.example.demo01.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.demo01.pojo.Suggestions;

import java.util.List;
import java.util.Map;

/**
 * 建议业务服务接口
 * 
 * @author AI Assistant
 * @since 2024-12-19
 */
public interface SuggestionsService extends IService<Suggestions> {

    // ==================== 基础CRUD操作 ====================

    /**
     * 分页查询建议列表
     * @param current 当前页
     * @param size 每页大小
     * @param params 查询参数
     * @return 分页结果
     */
    IPage<Suggestions> getSuggestionsPage(Integer current, Integer size, Map<String, Object> params);

    /**
     * 根据ID查询建议详情
     * @param suggestionId 建议ID
     * @return 建议详情
     */
    Suggestions getSuggestionDetail(Long suggestionId);

    /**
     * 根据ID查询建议详情（别名方法）
     * @param suggestionId 建议ID
     * @return 建议详情
     */
    Suggestions getSuggestionById(Long suggestionId);

    /**
     * 创建建议
     * @param suggestion 建议对象
     * @return 是否成功
     */
    Boolean createSuggestion(Suggestions suggestion);

    /**
     * 更新建议
     * @param suggestionId 建议ID
     * @param suggestion 建议对象
     * @return 是否成功
     */
    Boolean updateSuggestion(Long suggestionId, Suggestions suggestion);

    /**
     * 删除建议
     * @param suggestionId 建议ID
     * @return 是否成功
     */
    Boolean deleteSuggestion(Long suggestionId);

    /**
     * 批量删除建议
     * @param suggestionIds 建议ID列表
     * @return 是否成功
     */
    Boolean batchDeleteSuggestions(List<Long> suggestionIds);

    // ==================== 状态管理 ====================

    /**
     * 更新建议状态
     * @param suggestionId 建议ID
     * @param status 新状态
     * @param adminReply 管理员回复
     * @param adminId 管理员ID
     * @return 是否成功
     */
    Boolean updateSuggestionStatus(Long suggestionId, String status, String adminReply, Long adminId);

    /**
     * 批量更新建议状态
     * @param suggestionIds 建议ID列表
     * @param status 状态
     * @param adminId 管理员ID
     * @return 是否成功
     */
    Boolean batchUpdateSuggestionStatus(List<Long> suggestionIds, String status, Long adminId);

    /**
     * 开始处理建议
     * @param suggestionId 建议ID
     * @param adminId 管理员ID
     * @return 是否成功
     */
    Boolean startProcessingSuggestion(Long suggestionId, Long adminId);

    /**
     * 解决建议
     * @param suggestionId 建议ID
     * @param adminReply 解决方案
     * @param adminId 管理员ID
     * @return 是否成功
     */
    Boolean resolveSuggestion(Long suggestionId, String adminReply, Long adminId);

    /**
     * 拒绝建议
     * @param suggestionId 建议ID
     * @param reason 拒绝原因
     * @param adminId 管理员ID
     * @return 是否成功
     */
    Boolean rejectSuggestion(Long suggestionId, String reason, Long adminId);

    // ==================== 优先级管理 ====================

    /**
     * 更新建议优先级
     * @param suggestionId 建议ID
     * @param priority 优先级
     * @return 是否成功
     */
    Boolean updateSuggestionPriority(Long suggestionId, Integer priority);

    /**
     * 批量更新建议优先级
     * @param suggestionIds 建议ID列表
     * @param priority 优先级
     * @return 是否成功
     */
    Boolean batchUpdateSuggestionPriority(List<Long> suggestionIds, Integer priority);

    /**
     * 设置建议优先级（包含管理员ID）
     * @param suggestionId 建议ID
     * @param priority 优先级
     * @param adminId 管理员ID
     * @return 是否成功
     */
    Boolean setSuggestionPriority(Long suggestionId, Integer priority, Long adminId);

    /**
     * 批量设置建议优先级（包含管理员ID）
     * @param suggestionIds 建议ID列表
     * @param priority 优先级
     * @param adminId 管理员ID
     * @return 是否成功
     */
    Boolean batchSetSuggestionPriority(List<Long> suggestionIds, Integer priority, Long adminId);

    // ==================== 查询功能 ====================

    /**
     * 根据用户ID查询建议列表
     * @param userId 用户ID
     * @param limit 限制数量
     * @return 建议列表
     */
    List<Suggestions> getSuggestionsByUserId(Long userId, Integer limit);

    /**
     * 根据餐厅ID查询建议列表
     * @param restaurantId 餐厅ID
     * @param limit 限制数量
     * @return 建议列表
     */
    List<Suggestions> getSuggestionsByRestaurantId(Long restaurantId, Integer limit);

    /**
     * 根据状态查询建议列表
     * @param status 状态
     * @param limit 限制数量
     * @return 建议列表
     */
    List<Suggestions> getSuggestionsByStatus(String status, Integer limit);

    /**
     * 根据类型查询建议列表
     * @param type 类型
     * @param limit 限制数量
     * @return 建议列表
     */
    List<Suggestions> getSuggestionsByType(String type, Integer limit);

    /**
     * 根据优先级查询建议列表
     * @param priority 优先级
     * @param limit 限制数量
     * @return 建议列表
     */
    List<Suggestions> getSuggestionsByPriority(Integer priority, Integer limit);

    /**
     * 获取待处理建议列表
     * @param limit 限制数量
     * @return 待处理建议列表
     */
    List<Suggestions> getPendingSuggestions(Integer limit);

    /**
     * 获取高优先级建议列表
     * @param limit 限制数量
     * @return 高优先级建议列表
     */
    List<Suggestions> getHighPrioritySuggestions(Integer limit);

    /**
     * 分页查询待处理建议
     * @param current 当前页
     * @param size 每页大小
     * @param params 查询参数
     * @return 分页结果
     */
    IPage<Suggestions> getPendingSuggestionsPage(Integer current, Integer size, Map<String, Object> params);

    /**
     * 分页查询处理中建议
     * @param current 当前页
     * @param size 每页大小
     * @param params 查询参数
     * @return 分页结果
     */
    IPage<Suggestions> getProcessingSuggestionsPage(Integer current, Integer size, Map<String, Object> params);

    /**
     * 分页查询已解决建议
     * @param current 当前页
     * @param size 每页大小
     * @param params 查询参数
     * @return 分页结果
     */
    IPage<Suggestions> getResolvedSuggestionsPage(Integer current, Integer size, Map<String, Object> params);

    /**
     * 分页查询餐厅建议
     * @param restaurantId 餐厅ID
     * @param current 当前页
     * @param size 每页大小
     * @param params 查询参数
     * @return 分页结果
     */
    IPage<Suggestions> getSuggestionsByRestaurantPage(Long restaurantId, Integer current, Integer size, Map<String, Object> params);

    // ==================== 搜索功能 ====================

    /**
     * 根据关键词搜索建议
     * @param keyword 关键词
     * @param limit 限制数量
     * @return 建议列表
     */
    List<Suggestions> searchSuggestions(String keyword, Integer limit);

    /**
     * 高级搜索建议
     * @param params 搜索参数
     * @param limit 限制数量
     * @return 建议列表
     */
    List<Suggestions> advancedSearchSuggestions(Map<String, Object> params, Integer limit);

    /**
     * 高级搜索建议（分页版本）
     * @param params 搜索参数
     * @param current 当前页
     * @param size 每页大小
     * @return 分页结果
     */
    IPage<Suggestions> advancedSearchSuggestions(Map<String, Object> params, Integer current, Integer size);

    // ==================== 数据验证 ====================

    /**
     * 验证建议数据
     * @param suggestion 建议对象
     * @return 验证结果
     */
    Map<String, Object> validateSuggestion(Suggestions suggestion);

    /**
     * 检查用户是否可以提交建议
     * @param userId 用户ID
     * @return 是否可以提交
     */
    Boolean canUserSubmitSuggestion(Long userId);

    /**
     * 检查建议是否存在
     * @param suggestionId 建议ID
     * @return 是否存在
     */
    Boolean checkSuggestionExists(Long suggestionId);

    // ==================== 通知功能 ====================

    /**
     * 发送建议处理通知
     * @param suggestionId 建议ID
     * @param notificationType 通知类型
     * @return 是否成功
     */
    Boolean sendSuggestionNotification(Long suggestionId, String notificationType);

    /**
     * 批量发送建议处理通知
     * @param suggestionIds 建议ID列表
     * @param notificationType 通知类型
     * @return 是否成功
     */
    Boolean batchSendSuggestionNotifications(List<Long> suggestionIds, String notificationType);

    // ==================== 导出功能 ====================

    /**
     * 导出建议数据
     * @param params 查询参数
     * @param format 导出格式（excel, csv）
     * @return 导出结果
     */
    Map<String, Object> exportSuggestions(Map<String, Object> params, String format);

    /**
     * 生成建议报告
     * @param params 查询参数
     * @return 报告数据
     */
    Map<String, Object> generateSuggestionReport(Map<String, Object> params);

    // ==================== 回复功能 ====================

    /**
     * 回复建议
     * @param suggestionId 建议ID
     * @param adminId 管理员ID
     * @param reply 回复内容
     * @return 是否成功
     */
    Boolean replySuggestion(Long suggestionId, Long adminId, String reply);

    /**
     * 更新建议回复
     * @param suggestionId 建议ID
     * @param adminId 管理员ID
     * @param newReply 新回复内容
     * @return 是否成功
     */
    Boolean updateSuggestionReply(Long suggestionId, Long adminId, String newReply);

    // ==================== 标签管理 ====================

    /**
     * 为建议添加标签
     * @param suggestionId 建议ID
     * @param tags 标签列表
     * @param adminId 管理员ID
     * @return 是否成功
     */
    Boolean addSuggestionTags(Long suggestionId, List<String> tags, Long adminId);

    /**
     * 删除建议标签
     * @param suggestionId 建议ID
     * @param tags 标签列表
     * @param adminId 管理员ID
     * @return 是否成功
     */
    Boolean removeSuggestionTags(Long suggestionId, List<String> tags, Long adminId);

    /**
     * 获取热门标签
     * @param limit 限制数量
     * @return 热门标签列表
     */
    List<Map<String, Object>> getPopularTags(Integer limit);

    // ==================== 用户通知 ====================

    /**
     * 通知用户
     * @param suggestionId 建议ID
     * @param notificationType 通知类型
     * @param message 通知内容
     * @param adminId 管理员ID
     * @return 是否成功
     */
    Boolean notifyUser(Long suggestionId, String notificationType, String message, Long adminId);
}