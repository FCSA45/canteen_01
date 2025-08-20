package com.example.demo03.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.demo03.entity.PrintTemplate;
import com.example.demo03.mapper.PrintTemplateMapper;
import com.example.demo03.service.PrintTemplateService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.*;

/**
 * 打印模板服务实现类
 */
@Service
public class PrintTemplateServiceImpl implements PrintTemplateService {
    
    private static final Logger log = LoggerFactory.getLogger(PrintTemplateServiceImpl.class);
    
    @Autowired
    private PrintTemplateMapper printTemplateMapper;
    
    @Override
    public PrintTemplate getById(Long id) {
        try {
            if (id == null) {
                throw new IllegalArgumentException("模板ID不能为空");
            }
            
            PrintTemplate template = printTemplateMapper.selectById(id);
            if (template == null) {
                throw new RuntimeException("模板不存在");
            }
            
            return template;
        } catch (Exception e) {
            log.error("获取模板失败", e);
            throw new RuntimeException("获取模板失败：" + e.getMessage());
        }
    }
    
    @Override
    public List<PrintTemplate> getByType(String type) {
        try {
            if (!StringUtils.hasText(type)) {
                throw new IllegalArgumentException("模板类型不能为空");
            }
            
            return printTemplateMapper.findByType(type);
        } catch (Exception e) {
            log.error("根据类型获取模板失败", e);
            throw new RuntimeException("根据类型获取模板失败：" + e.getMessage());
        }
    }
    
    @Override
    public List<PrintTemplate> getByRestaurantId(Long restaurantId) {
        try {
            if (restaurantId == null) {
                throw new IllegalArgumentException("餐厅ID不能为空");
            }
            
            return printTemplateMapper.findByRestaurantId(restaurantId);
        } catch (Exception e) {
            log.error("根据餐厅ID获取模板失败", e);
            throw new RuntimeException("根据餐厅ID获取模板失败：" + e.getMessage());
        }
    }
    
    @Override
    public List<PrintTemplate> getByWindowId(Long windowId) {
        try {
            if (windowId == null) {
                throw new IllegalArgumentException("窗口ID不能为空");
            }
            
            return printTemplateMapper.findByWindowId(windowId);
        } catch (Exception e) {
            log.error("根据窗口ID获取模板失败", e);
            throw new RuntimeException("根据窗口ID获取模板失败：" + e.getMessage());
        }
    }
    
    @Override
    public PrintTemplate getDefaultByType(String type) {
        try {
            if (!StringUtils.hasText(type)) {
                throw new IllegalArgumentException("模板类型不能为空");
            }
            
            return printTemplateMapper.findDefaultByType(type);
        } catch (Exception e) {
            log.error("获取默认模板失败", e);
            throw new RuntimeException("获取默认模板失败：" + e.getMessage());
        }
    }
    
    @Override
    public List<Map<String, Object>> getTemplateList(String type, Long restaurantId, Long windowId, Boolean isEnabled, String keyword) {
        try {
            return printTemplateMapper.selectTemplateList(type, restaurantId, windowId, isEnabled, keyword);
        } catch (Exception e) {
            log.error("查询模板列表失败", e);
            throw new RuntimeException("查询模板列表失败：" + e.getMessage());
        }
    }
    
    @Override
    public Map<String, Object> getTemplateDetail(Long templateId) {
        try {
            if (templateId == null) {
                throw new IllegalArgumentException("模板ID不能为空");
            }
            
            Map<String, Object> detail = printTemplateMapper.selectTemplateDetail(templateId);
            if (detail == null || detail.isEmpty()) {
                throw new RuntimeException("模板不存在");
            }
            
            return detail;
        } catch (Exception e) {
            log.error("获取模板详情失败", e);
            throw new RuntimeException("获取模板详情失败：" + e.getMessage());
        }
    }
    
    @Override
    @Transactional
    public PrintTemplate createTemplate(PrintTemplate template) {
        try {
            // 验证模板信息
            validateTemplateInfo(template);
            
            // 检查名称是否重复
            int count = printTemplateMapper.countByName(template.getName(), null);
            if (count > 0) {
                throw new RuntimeException("模板名称已存在");
            }
            
            // 设置默认值
            if (template.getIsDefault() == null) {
                template.setIsDefault(false);
            }
            if (template.getIsEnabled() == null) {
                template.setIsEnabled(true);
            }
            if (template.getSort() == null) {
                template.setSort(0);
            }
            
            // 如果设置为默认模板，先清除同类型的默认标记
            if (template.getIsDefault()) {
                printTemplateMapper.clearDefaultByType(template.getType());
            }
            
            template.setCreatedAt(LocalDateTime.now());
            template.setUpdatedAt(LocalDateTime.now());
            
            int result = printTemplateMapper.insert(template);
            if (result <= 0) {
                throw new RuntimeException("创建模板失败");
            }
            
            log.info("创建模板成功，ID: {}, 名称: {}", template.getId(), template.getName());
            return template;
        } catch (Exception e) {
            log.error("创建模板失败", e);
            throw new RuntimeException("创建模板失败：" + e.getMessage());
        }
    }
    
    @Override
    @Transactional
    public PrintTemplate updateTemplate(Long id, PrintTemplate template) {
        try {
            if (id == null) {
                throw new IllegalArgumentException("模板ID不能为空");
            }
            
            // 检查模板是否存在
            PrintTemplate existingTemplate = printTemplateMapper.selectById(id);
            if (existingTemplate == null) {
                throw new RuntimeException("模板不存在");
            }
            
            // 验证模板信息
            validateTemplateInfo(template);
            
            // 检查名称是否重复（排除当前模板）
            int count = printTemplateMapper.countByName(template.getName(), id);
            if (count > 0) {
                throw new RuntimeException("模板名称已存在");
            }
            
            // 如果设置为默认模板，先清除同类型的默认标记
            if (template.getIsDefault() != null && template.getIsDefault() && 
                (!existingTemplate.getIsDefault() || !template.getType().equals(existingTemplate.getType()))) {
                printTemplateMapper.clearDefaultByType(template.getType());
            }
            
            template.setId(id);
            template.setUpdatedAt(LocalDateTime.now());
            
            int result = printTemplateMapper.updateById(template);
            if (result <= 0) {
                throw new RuntimeException("更新模板失败");
            }
            
            log.info("更新模板成功，ID: {}, 名称: {}", id, template.getName());
            return printTemplateMapper.selectById(id);
        } catch (Exception e) {
            log.error("更新模板失败", e);
            throw new RuntimeException("更新模板失败：" + e.getMessage());
        }
    }
    
    @Override
    @Transactional
    public boolean deleteTemplate(Long id) {
        try {
            if (id == null) {
                throw new IllegalArgumentException("模板ID不能为空");
            }
            
            // 检查模板是否存在
            PrintTemplate template = printTemplateMapper.selectById(id);
            if (template == null) {
                throw new RuntimeException("模板不存在");
            }
            
            // 不能删除默认模板
            if (template.getIsDefault()) {
                throw new RuntimeException("不能删除默认模板");
            }
            
            int result = printTemplateMapper.deleteById(id);
            if (result <= 0) {
                throw new RuntimeException("删除模板失败");
            }
            
            log.info("删除模板成功，ID: {}, 名称: {}", id, template.getName());
            return true;
        } catch (Exception e) {
            log.error("删除模板失败", e);
            throw new RuntimeException("删除模板失败：" + e.getMessage());
        }
    }
    
    @Override
    @Transactional
    public boolean setAsDefault(Long id, String type) {
        try {
            if (id == null) {
                throw new IllegalArgumentException("模板ID不能为空");
            }
            if (!StringUtils.hasText(type)) {
                throw new IllegalArgumentException("模板类型不能为空");
            }
            
            // 检查模板是否存在
            PrintTemplate template = printTemplateMapper.selectById(id);
            if (template == null) {
                throw new RuntimeException("模板不存在");
            }
            
            // 检查类型是否匹配
            if (!type.equals(template.getType())) {
                throw new RuntimeException("模板类型不匹配");
            }
            
            // 先清除同类型的默认标记
            printTemplateMapper.clearDefaultByType(type);
            
            // 设置为默认
            int result = printTemplateMapper.setAsDefault(id);
            if (result <= 0) {
                throw new RuntimeException("设置默认模板失败");
            }
            
            log.info("设置默认模板成功，ID: {}, 类型: {}", id, type);
            return true;
        } catch (Exception e) {
            log.error("设置默认模板失败", e);
            throw new RuntimeException("设置默认模板失败：" + e.getMessage());
        }
    }
    
    @Override
    public boolean updateStatus(Long id, Boolean isEnabled) {
        try {
            if (id == null) {
                throw new IllegalArgumentException("模板ID不能为空");
            }
            if (isEnabled == null) {
                throw new IllegalArgumentException("状态不能为空");
            }
            
            // 检查模板是否存在
            PrintTemplate template = printTemplateMapper.selectById(id);
            if (template == null) {
                throw new RuntimeException("模板不存在");
            }
            
            // 不能禁用默认模板
            if (template.getIsDefault() && !isEnabled) {
                throw new RuntimeException("不能禁用默认模板");
            }
            
            int result = printTemplateMapper.updateStatus(id, isEnabled);
            if (result <= 0) {
                throw new RuntimeException("更新模板状态失败");
            }
            
            log.info("更新模板状态成功，ID: {}, 状态: {}", id, isEnabled);
            return true;
        } catch (Exception e) {
            log.error("更新模板状态失败", e);
            throw new RuntimeException("更新模板状态失败：" + e.getMessage());
        }
    }
    
    @Override
    @Transactional
    public Long copyTemplate(Long sourceId, String newName) {
        try {
            if (sourceId == null) {
                throw new IllegalArgumentException("源模板ID不能为空");
            }
            if (!StringUtils.hasText(newName)) {
                throw new IllegalArgumentException("新模板名称不能为空");
            }
            
            // 检查源模板是否存在
            PrintTemplate sourceTemplate = printTemplateMapper.selectById(sourceId);
            if (sourceTemplate == null) {
                throw new RuntimeException("源模板不存在");
            }
            
            // 检查新名称是否重复
            int count = printTemplateMapper.countByName(newName, null);
            if (count > 0) {
                throw new RuntimeException("模板名称已存在");
            }
            
            // 复制模板
            int result = printTemplateMapper.copyTemplate(sourceId, newName);
            if (result <= 0) {
                throw new RuntimeException("复制模板失败");
            }
            
            // 获取新创建的模板ID
            LambdaQueryWrapper<PrintTemplate> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(PrintTemplate::getName, newName)
                   .orderByDesc(PrintTemplate::getCreatedAt)
                   .last("LIMIT 1");
            PrintTemplate newTemplate = printTemplateMapper.selectOne(wrapper);
            
            if (newTemplate == null) {
                throw new RuntimeException("获取复制的模板失败");
            }
            
            log.info("复制模板成功，源ID: {}, 新ID: {}, 新名称: {}", sourceId, newTemplate.getId(), newName);
            return newTemplate.getId();
        } catch (Exception e) {
            log.error("复制模板失败", e);
            throw new RuntimeException("复制模板失败：" + e.getMessage());
        }
    }
    
    @Override
    @Transactional
    public int batchUpdateStatus(List<Long> templateIds, Boolean isEnabled) {
        try {
            if (templateIds == null || templateIds.isEmpty()) {
                throw new IllegalArgumentException("模板ID列表不能为空");
            }
            if (isEnabled == null) {
                throw new IllegalArgumentException("状态不能为空");
            }
            
            // 如果是禁用操作，检查是否包含默认模板
            if (!isEnabled) {
                LambdaQueryWrapper<PrintTemplate> wrapper = new LambdaQueryWrapper<>();
                wrapper.in(PrintTemplate::getId, templateIds)
                       .eq(PrintTemplate::getIsDefault, true);
                List<PrintTemplate> defaultTemplates = printTemplateMapper.selectList(wrapper);
                
                if (!defaultTemplates.isEmpty()) {
                    throw new RuntimeException("不能批量禁用默认模板");
                }
            }
            
            int result = printTemplateMapper.batchUpdateStatus(templateIds, isEnabled);
            
            log.info("批量更新模板状态成功，影响行数: {}, 状态: {}", result, isEnabled);
            return result;
        } catch (Exception e) {
            log.error("批量更新模板状态失败", e);
            throw new RuntimeException("批量更新模板状态失败：" + e.getMessage());
        }
    }
    
    @Override
    public Map<String, Object> getTemplateUsageStats(Long templateId, String dateStart, String dateEnd) {
        try {
            if (templateId == null) {
                throw new IllegalArgumentException("模板ID不能为空");
            }
            
            return printTemplateMapper.selectTemplateUsageStats(templateId, dateStart, dateEnd);
        } catch (Exception e) {
            log.error("获取模板使用统计失败", e);
            throw new RuntimeException("获取模板使用统计失败：" + e.getMessage());
        }
    }
    
    @Override
    public Map<String, Object> validateTemplate(String content, String type) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            if (!StringUtils.hasText(content)) {
                result.put("valid", false);
                result.put("message", "模板内容不能为空");
                return result;
            }
            
            if (!StringUtils.hasText(type)) {
                result.put("valid", false);
                result.put("message", "模板类型不能为空");
                return result;
            }
            
            // 基本HTML结构验证
            if (!content.contains("<div") && !content.contains("<table")) {
                result.put("valid", false);
                result.put("message", "模板内容必须包含基本的HTML结构");
                return result;
            }
            
            // 根据类型进行特定验证
            List<String> missingFields = new ArrayList<>();
            switch (type) {
                case "order":
                    // 订单模板必须包含的字段
                    if (!content.contains("{{order_no}}")) missingFields.add("订单号");
                    if (!content.contains("{{total_amount}}")) missingFields.add("总金额");
                    break;
                case "receipt":
                    // 收据模板必须包含的字段
                    if (!content.contains("{{payment_time}}")) missingFields.add("支付时间");
                    if (!content.contains("{{amount}}")) missingFields.add("金额");
                    break;
                case "label":
                    // 标签模板必须包含的字段
                    if (!content.contains("{{dish_name}}")) missingFields.add("菜品名称");
                    break;
            }
            
            if (!missingFields.isEmpty()) {
                result.put("valid", false);
                result.put("message", "模板缺少必要字段：" + String.join(", ", missingFields));
                return result;
            }
            
            result.put("valid", true);
            result.put("message", "模板验证通过");
            
        } catch (Exception e) {
            log.error("验证模板失败", e);
            result.put("valid", false);
            result.put("message", "模板验证失败：" + e.getMessage());
        }
        
        return result;
    }
    
    /**
     * 验证模板基本信息
     * @param template 模板信息
     */
    private void validateTemplateInfo(PrintTemplate template) {
        if (template == null) {
            throw new IllegalArgumentException("模板信息不能为空");
        }
        
        if (!StringUtils.hasText(template.getName())) {
            throw new IllegalArgumentException("模板名称不能为空");
        }
        
        if (!StringUtils.hasText(template.getType())) {
            throw new IllegalArgumentException("模板类型不能为空");
        }
        
        if (!StringUtils.hasText(template.getContent())) {
            throw new IllegalArgumentException("模板内容不能为空");
        }
        
        // 验证模板类型
        List<String> validTypes = Arrays.asList("order", "receipt", "label");
        if (!validTypes.contains(template.getType())) {
            throw new IllegalArgumentException("无效的模板类型");
        }
        
        // 验证纸张大小
        if (StringUtils.hasText(template.getPaperSize())) {
            List<String> validSizes = Arrays.asList("58mm", "80mm", "A4", "A5");
            if (!validSizes.contains(template.getPaperSize())) {
                throw new IllegalArgumentException("无效的纸张大小");
            }
        }
        
        // 验证打印机类型
        if (StringUtils.hasText(template.getPrinterType())) {
            List<String> validPrinters = Arrays.asList("thermal", "inkjet", "laser");
            if (!validPrinters.contains(template.getPrinterType())) {
                throw new IllegalArgumentException("无效的打印机类型");
            }
        }
    }
} 