package com.example.demo01.service.impl;

import com.example.demo01.mapper.PointsExchangeAdminMapper;
import com.example.demo01.service.PointsExchangeAdminService;
import com.example.demo01.utils.ApiResult;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Admin端积分兑换管理服务实现
 */
@Service
@Slf4j
public class PointsExchangeAdminServiceImpl implements PointsExchangeAdminService {
    
    @Autowired
    private PointsExchangeAdminMapper pointsExchangeAdminMapper;
    
    @Override
    @Transactional
    public ApiResult<Map<String, Object>> verifyExchangeCode(String exchangeCode, Long staffId, String claimLocation) {
        try {
            // 查询兑换码信息
            Map<String, Object> codeInfo = pointsExchangeAdminMapper.getExchangeCodeInfo(exchangeCode);
            if (codeInfo == null) {
                return ApiResult.error("兑换码不存在");
            }
            
            String status = (String) codeInfo.get("status");
            if ("claimed".equals(status)) {
                return ApiResult.error("该兑换码已被使用");
            }
            
            if ("cancelled".equals(status)) {
                return ApiResult.error("该兑换码已被取消");
            }
            
            // 检查是否过期
            String currentStatus = (String) codeInfo.get("current_status");
            if ("expired".equals(currentStatus)) {
                return ApiResult.error("该兑换码已过期");
            }
            
            // 更新兑换记录为已领取
            Long recordId = ((Number) codeInfo.get("record_id")).longValue();
            int updateResult = pointsExchangeAdminMapper.claimExchangeRecord(recordId, staffId, claimLocation);
            
            if (updateResult > 0) {
                // 更新兑换码验证次数
                pointsExchangeAdminMapper.updateExchangeCodeVerification(exchangeCode);
                
                // 准备返回结果
                Map<String, Object> result = new HashMap<>();
                result.put("success", true);
                result.put("itemName", codeInfo.get("item_name"));
                result.put("itemCategory", codeInfo.get("item_category"));
                result.put("quantity", codeInfo.get("quantity"));
                result.put("pointsUsed", codeInfo.get("points_used"));
                result.put("userName", codeInfo.get("username"));
                result.put("userNickname", codeInfo.get("nickname"));
                result.put("exchangeCode", exchangeCode);
                result.put("claimTime", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
                result.put("claimLocation", claimLocation);
                
                log.info("兑换码验证成功，兑换码: {}, 工作人员ID: {}, 地点: {}", exchangeCode, staffId, claimLocation);
                return ApiResult.success(result, "兑换码验证成功，物品已确认领取");
            } else {
                return ApiResult.error("兑换码使用失败");
            }
            
        } catch (Exception e) {
            log.error("验证兑换码异常，兑换码: {}", exchangeCode, e);
            return ApiResult.error("验证兑换码失败");
        }
    }
    
    @Override
    public ApiResult<Map<String, Object>> getExchangeCodeInfo(String exchangeCode) {
        try {
            Map<String, Object> codeInfo = pointsExchangeAdminMapper.getExchangeCodeInfo(exchangeCode);
            if (codeInfo == null) {
                return ApiResult.error("兑换码不存在");
            }
            
            return ApiResult.success(codeInfo);
        } catch (Exception e) {
            log.error("查询兑换码信息异常，兑换码: {}", exchangeCode, e);
            return ApiResult.error("查询兑换码信息失败");
        }
    }
    
    @Override
    public ApiResult<Map<String, Object>> getExchangeRecords(String status, String category, String username, 
                                                            String startDate, String endDate, Integer page, Integer size) {
        try {
            // 计算offset
            int offset = (page - 1) * size;
            
            // 查询兑换记录
            List<Map<String, Object>> records = pointsExchangeAdminMapper.getExchangeRecordsForAdmin(
                status, category, username, startDate, endDate, offset, size);
            
            // 查询总数
            Long total = pointsExchangeAdminMapper.countExchangeRecordsForAdmin(
                status, category, username, startDate, endDate);
            
            // 组装返回结果
            Map<String, Object> result = new HashMap<>();
            result.put("records", records);
            result.put("total", total);
            result.put("page", page);
            result.put("size", size);
            result.put("totalPages", (total + size - 1) / size);
            
            return ApiResult.success(result);
        } catch (Exception e) {
            log.error("获取兑换记录列表异常", e);
            return ApiResult.error("获取兑换记录列表失败");
        }
    }
    
    @Override
    public ApiResult<Map<String, Object>> getExchangeItemsForAdmin(String category, String status, String orderBy, 
                                                                  Integer page, Integer size) {
        try {
            // 计算offset
            int offset = (page - 1) * size;
            
            // 查询兑换物品（Admin视角，包含所有状态）
            List<Map<String, Object>> items = pointsExchangeAdminMapper.getExchangeItemsForAdmin(
                category, status, orderBy, offset, size);
            
            // 查询总数
            Long total = pointsExchangeAdminMapper.countExchangeItemsForAdmin(category, status);
            
            // 组装返回结果
            Map<String, Object> result = new HashMap<>();
            result.put("items", items);
            result.put("total", total);
            result.put("page", page);
            result.put("size", size);
            result.put("totalPages", (total + size - 1) / size);
            
            return ApiResult.success(result);
        } catch (Exception e) {
            log.error("获取兑换物品管理列表异常，分类: {}", category, e);
            return ApiResult.error("获取兑换物品管理列表失败");
        }
    }
    
    @Override
    @Transactional
    public ApiResult<String> addExchangeItem(Map<String, Object> itemData, Long staffId) {
        try {
            // 验证必需字段
            String name = (String) itemData.get("name");
            String category = (String) itemData.get("category");
            Integer pointsRequired = (Integer) itemData.get("pointsRequired");
            
            if (name == null || name.trim().isEmpty()) {
                return ApiResult.paramError("物品名称不能为空");
            }
            if (category == null || !isValidCategory(category)) {
                return ApiResult.paramError("物品分类无效");
            }
            if (pointsRequired == null || pointsRequired <= 0) {
                return ApiResult.paramError("所需积分必须大于0");
            }
            
            // 生成物品编码
            String code = generateItemCode(category);
            
            // 规范化可选/JSON字段，避免空串导致 JSON 列报错
            normalizeItemPayload(itemData);

            // 插入物品
            int result = pointsExchangeAdminMapper.insertExchangeItem(itemData, code, staffId);
            
            if (result > 0) {
                log.info("添加兑换物品成功，物品名称: {}, 操作员ID: {}", name, staffId);
                return ApiResult.success("添加兑换物品成功");
            } else {
                return ApiResult.error("添加兑换物品失败");
            }
            
        } catch (Exception e) {
            log.error("添加兑换物品异常", e);
            return ApiResult.error("添加兑换物品失败");
        }
    }
    
    @Override
    @Transactional
    public ApiResult<String> updateExchangeItem(Long itemId, Map<String, Object> itemData, Long staffId) {
        try {
            // 检查物品是否存在
            Map<String, Object> existingItem = pointsExchangeAdminMapper.getExchangeItemByIdForAdmin(itemId);
            if (existingItem == null) {
                return ApiResult.notFound("兑换物品不存在");
            }
            
            // 规范化可选/JSON字段
            normalizeItemPayload(itemData);

            // 更新物品
            int result = pointsExchangeAdminMapper.updateExchangeItem(itemId, itemData, staffId);
            
            if (result > 0) {
                String itemName = (String) itemData.get("name");
                log.info("更新兑换物品成功，物品ID: {}, 物品名称: {}, 操作员ID: {}", itemId, itemName, staffId);
                return ApiResult.success("更新兑换物品成功");
            } else {
                return ApiResult.error("更新兑换物品失败");
            }
            
        } catch (Exception e) {
            log.error("更新兑换物品异常，物品ID: {}", itemId, e);
            return ApiResult.error("更新兑换物品失败");
        }
    }
    
    @Override
    @Transactional
    public ApiResult<String> updateItemStatus(Long itemId, String status, Long staffId) {
        try {
            // 验证状态值
            if (!isValidStatus(status)) {
                return ApiResult.paramError("无效的状态值");
            }
            
            // 检查物品是否存在
            Map<String, Object> existingItem = pointsExchangeAdminMapper.getExchangeItemByIdForAdmin(itemId);
            if (existingItem == null) {
                return ApiResult.notFound("兑换物品不存在");
            }
            
            // 更新状态
            int result = pointsExchangeAdminMapper.updateItemStatus(itemId, status, staffId);
            
            if (result > 0) {
                String itemName = (String) existingItem.get("name");
                log.info("更新物品状态成功，物品ID: {}, 物品名称: {}, 状态: {}, 操作员ID: {}", 
                        itemId, itemName, status, staffId);
                return ApiResult.success("更新物品状态成功");
            } else {
                return ApiResult.error("更新物品状态失败");
            }
            
        } catch (Exception e) {
            log.error("更新物品状态异常，物品ID: {}", itemId, e);
            return ApiResult.error("更新物品状态失败");
        }
    }
    
    @Override
    @Transactional
    public ApiResult<String> updateItemStock(Long itemId, Integer stock, String operation, Long staffId) {
        try {
            // 验证参数
            if (stock == null || stock < 0) {
                return ApiResult.paramError("库存数量不能为负数");
            }
            
            if (!Arrays.asList("set", "add", "subtract").contains(operation)) {
                return ApiResult.paramError("无效的操作类型");
            }
            
            // 检查物品是否存在
            Map<String, Object> existingItem = pointsExchangeAdminMapper.getExchangeItemByIdForAdmin(itemId);
            if (existingItem == null) {
                return ApiResult.notFound("兑换物品不存在");
            }
            
            // 更新库存
            int result = pointsExchangeAdminMapper.updateItemStock(itemId, stock, operation, staffId);
            
            if (result > 0) {
                String itemName = (String) existingItem.get("name");
                log.info("更新物品库存成功，物品ID: {}, 物品名称: {}, 库存: {}, 操作: {}, 操作员ID: {}", 
                        itemId, itemName, stock, operation, staffId);
                return ApiResult.success("更新物品库存成功");
            } else {
                return ApiResult.error("更新物品库存失败");
            }
            
        } catch (Exception e) {
            log.error("更新物品库存异常，物品ID: {}", itemId, e);
            return ApiResult.error("更新物品库存失败");
        }
    }
    
    @Override
    public ApiResult<Map<String, Object>> getExchangeStatisticsOverview(Integer days) {
        try {
            Map<String, Object> overview = pointsExchangeAdminMapper.getExchangeStatisticsOverview(days);
            return ApiResult.success(overview);
        } catch (Exception e) {
            log.error("获取兑换统计概览异常，天数: {}", days, e);
            return ApiResult.error("获取兑换统计概览失败");
        }
    }
    
    @Override
    public ApiResult<List<Map<String, Object>>> getItemStatistics(Integer days, String orderBy, Integer limit) {
        try {
            List<Map<String, Object>> statistics = pointsExchangeAdminMapper.getItemStatistics(days, orderBy, limit);
            return ApiResult.success(statistics);
        } catch (Exception e) {
            log.error("获取物品统计异常，天数: {}", days, e);
            return ApiResult.error("获取物品统计失败");
        }
    }

    @Override
    @Transactional
    public ApiResult<String> deleteExchangeItem(Long itemId, Long staffId) {
        try {
            Map<String, Object> existingItem = pointsExchangeAdminMapper.getExchangeItemByIdForAdmin(itemId);
            if (existingItem == null) {
                return ApiResult.notFound("兑换物品不存在");
            }

            // 如存在历史兑换记录，则不直接物理删除，改为下架
            Long recordCount = pointsExchangeAdminMapper.countRecordsByItemId(itemId);
            if (recordCount != null && recordCount > 0) {
                int r = pointsExchangeAdminMapper.updateItemStatus(itemId, "inactive", staffId);
                if (r > 0) {
                    return ApiResult.success("该物品已有兑换记录，已改为下架");
                }
                return ApiResult.error("更新物品状态失败");
            }

            // 无关联记录，执行安全删除
            int del = pointsExchangeAdminMapper.deleteExchangeItem(itemId);
            if (del > 0) {
                log.info("删除兑换物品成功，物品ID: {}, 操作员ID: {}", itemId, staffId);
                return ApiResult.success("删除成功");
            }
            return ApiResult.error("删除失败");
        } catch (Exception e) {
            log.error("删除兑换物品异常，物品ID: {}", itemId, e);
            return ApiResult.error("删除兑换物品失败");
        }
    }
    
    /**
     * 验证分类是否有效
     */
    private boolean isValidCategory(String category) {
        return Arrays.asList("memorial", "study", "life", "digital").contains(category);
    }
    
    /**
     * 验证状态是否有效
     */
    private boolean isValidStatus(String status) {
        return Arrays.asList("active", "inactive", "sold_out").contains(status);
    }
    
    /**
     * 生成物品编码
     */
    private String generateItemCode(String category) {
        String prefix = switch (category) {
            case "memorial" -> "GUET_MEM_";
            case "study" -> "GUET_STU_";
            case "life" -> "GUET_LIF_";
            case "digital" -> "GUET_DIG_";
            default -> "GUET_ITM_";
        };
        
        // 生成时间戳后缀
        String timestamp = String.valueOf(System.currentTimeMillis() % 100000);
        return prefix + timestamp;
    }

    /**
     * 规范化入库负载：
     * - specifications: Map/List/空串 -> 合法 JSON 字符串或 null
     * - images: List/空串 -> 合法 JSON 字符串或 null
     * - tags: List -> 以逗号拼接的字符串；空串 -> null
     * - 布尔位: 保持为 0/1 兼容（MyBatis 会转换 Boolean），若前端传 null 则不处理
     */
    private void normalizeItemPayload(Map<String, Object> itemData) {
        ObjectMapper mapper = new ObjectMapper();

        // specifications -> JSON String or null
        Object specs = itemData.get("specifications");
        itemData.put("specifications", toJsonOrNull(specs, mapper));

        // images -> JSON String or null
        Object images = itemData.get("images");
        itemData.put("images", toJsonOrNull(images, mapper));

        // tags: if array -> comma string; if blank -> null
        Object tags = itemData.get("tags");
        if (tags instanceof Collection<?> col) {
            String s = String.join(",", col.stream().filter(Objects::nonNull).map(Object::toString).toList());
            itemData.put("tags", s.isBlank() ? null : s);
        } else if (tags instanceof String s) {
            itemData.put("tags", s.isBlank() ? null : s);
        }

        // image: blank -> null
        Object image = itemData.get("image");
        if (image instanceof String s && s.isBlank()) {
            itemData.put("image", null);
        }

        // patternImage: blank -> null
        Object patternImage = itemData.get("patternImage");
        if (patternImage instanceof String s && s.isBlank()) {
            itemData.put("patternImage", null);
        }

        // brand: blank -> null
        Object brand = itemData.get("brand");
        if (brand instanceof String s && s.isBlank()) {
            itemData.put("brand", null);
        }

        // remark: blank -> null
        Object remark = itemData.get("remark");
        if (remark instanceof String s && s.isBlank()) {
            itemData.put("remark", null);
        }
    }

    private String toJsonOrNull(Object value, ObjectMapper mapper) {
        if (value == null) return null;
        if (value instanceof String s) {
            return s.isBlank() ? null : s; // 假设前端已传 JSON 字符串
        }
        if (value instanceof Map || value instanceof Collection) {
            try {
                return mapper.writeValueAsString(value);
            } catch (JsonProcessingException e) {
                log.warn("序列化为JSON失败，将置为null: {}", value, e);
                return null;
            }
        }
        // 其他类型：直接 toString，若为空白则 null
        String s = String.valueOf(value);
        return s.isBlank() ? null : s;
    }
} 