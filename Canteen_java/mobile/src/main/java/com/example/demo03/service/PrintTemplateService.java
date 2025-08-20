package com.example.demo03.service;

import com.example.demo03.entity.PrintTemplate;

import java.util.List;
import java.util.Map;

/**
 * 打印模板服务接口
 */
public interface PrintTemplateService {
    
    /**
     * 根据ID获取模板
     * @param id 模板ID
     * @return 模板信息
     */
    PrintTemplate getById(Long id);
    
    /**
     * 根据类型获取启用的模板列表
     * @param type 模板类型
     * @return 模板列表
     */
    List<PrintTemplate> getByType(String type);
    
    /**
     * 根据餐厅ID获取模板列表
     * @param restaurantId 餐厅ID
     * @return 模板列表
     */
    List<PrintTemplate> getByRestaurantId(Long restaurantId);
    
    /**
     * 根据窗口ID获取模板列表
     * @param windowId 窗口ID
     * @return 模板列表
     */
    List<PrintTemplate> getByWindowId(Long windowId);
    
    /**
     * 获取默认模板
     * @param type 模板类型
     * @return 默认模板
     */
    PrintTemplate getDefaultByType(String type);
    
    /**
     * 查询模板列表（带筛选条件）
     * @param type 模板类型
     * @param restaurantId 餐厅ID
     * @param windowId 窗口ID
     * @param isEnabled 是否启用
     * @param keyword 关键词
     * @return 模板列表
     */
    List<Map<String, Object>> getTemplateList(String type, Long restaurantId, Long windowId, Boolean isEnabled, String keyword);
    
    /**
     * 获取模板详情（包含使用统计）
     * @param templateId 模板ID
     * @return 模板详情
     */
    Map<String, Object> getTemplateDetail(Long templateId);
    
    /**
     * 创建模板
     * @param template 模板信息
     * @return 创建的模板
     */
    PrintTemplate createTemplate(PrintTemplate template);
    
    /**
     * 更新模板
     * @param id 模板ID
     * @param template 更新数据
     * @return 更新后的模板
     */
    PrintTemplate updateTemplate(Long id, PrintTemplate template);
    
    /**
     * 删除模板
     * @param id 模板ID
     * @return 是否成功
     */
    boolean deleteTemplate(Long id);
    
    /**
     * 设置默认模板
     * @param id 模板ID
     * @param type 模板类型
     * @return 是否成功
     */
    boolean setAsDefault(Long id, String type);
    
    /**
     * 更新模板状态
     * @param id 模板ID
     * @param isEnabled 是否启用
     * @return 是否成功
     */
    boolean updateStatus(Long id, Boolean isEnabled);
    
    /**
     * 复制模板
     * @param sourceId 源模板ID
     * @param newName 新模板名称
     * @return 复制的模板ID
     */
    Long copyTemplate(Long sourceId, String newName);
    
    /**
     * 批量更新模板状态
     * @param templateIds 模板ID列表
     * @param isEnabled 是否启用
     * @return 影响的行数
     */
    int batchUpdateStatus(List<Long> templateIds, Boolean isEnabled);
    
    /**
     * 获取模板使用统计
     * @param templateId 模板ID
     * @param dateStart 开始日期
     * @param dateEnd 结束日期
     * @return 使用统计
     */
    Map<String, Object> getTemplateUsageStats(Long templateId, String dateStart, String dateEnd);
    
    /**
     * 验证模板内容
     * @param content 模板内容
     * @param type 模板类型
     * @return 验证结果
     */
    Map<String, Object> validateTemplate(String content, String type);
} 