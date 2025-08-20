package com.example.demo02.service.impl;

import com.example.demo02.mapper.PointsExchangeMapper;
import com.example.demo02.service.PointsExchangeService;
import com.example.demo02.service.UserPointsService;
import com.result.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

/**
 * GUET特色积分兑换服务实现
 */
@Service
@Slf4j
public class PointsExchangeServiceImpl implements PointsExchangeService {
    
    @Autowired
    private PointsExchangeMapper pointsExchangeMapper;
    
    @Autowired
    private UserPointsService userPointsService;
    
    @Override
    public Result<Map<String, Object>> getExchangeItems(String category, String orderBy, Integer page, Integer size) {
        try {
            // 计算offset
            int offset = (page - 1) * size;
            
            // 查询GUET特色兑换物品
            List<Map<String, Object>> items = pointsExchangeMapper.getExchangeItems(category, orderBy, offset, size);
            
            // 查询总数
            Long total = pointsExchangeMapper.countExchangeItems(category);
            
            // 组装返回结果
            Map<String, Object> result = new HashMap<>();
            result.put("items", items);
            result.put("total", total);
            result.put("page", page);
            result.put("size", size);
            result.put("totalPages", (total + size - 1) / size);
            
            return Result.success(result);
        } catch (Exception e) {
            log.error("获取GUET特色兑换物品列表异常，分类: {}", category, e);
            return Result.error("获取兑换物品列表失败");
        }
    }
    
    @Override
    public Result<List<Map<String, Object>>> getExchangeCategories() {
        try {
            List<Map<String, Object>> categories = new ArrayList<>();
            
            // 全部
            Map<String, Object> all = new HashMap<>();
            all.put("id", "all");
            all.put("name", "全部");
            all.put("description", "所有GUET特色物品");
            all.put("icon", "🛍️");
            categories.add(all);
            
            // 校园纪念品
            Map<String, Object> memorial = new HashMap<>();
            memorial.put("id", "memorial");
            memorial.put("name", "校园纪念品");
            memorial.put("description", "GUET专属纪念品，传承校园文化");
            memorial.put("icon", "🎓");
            categories.add(memorial);
            
            // 学习用品
            Map<String, Object> study = new HashMap<>();
            study.put("id", "study");
            study.put("name", "学习用品");
            study.put("description", "学霸必备，提升学习效率");
            study.put("icon", "📚");
            categories.add(study);
            
            // 生活用品
            Map<String, Object> life = new HashMap<>();
            life.put("id", "life");
            life.put("name", "生活用品");
            life.put("description", "实用生活好物，品质生活");
            life.put("icon", "🏠");
            categories.add(life);
            
            // 数码配件
            Map<String, Object> digital = new HashMap<>();
            digital.put("id", "digital");
            digital.put("name", "数码配件");
            digital.put("description", "科技数码，智慧生活");
            digital.put("icon", "📱");
            categories.add(digital);
            
            return Result.success(categories);
        } catch (Exception e) {
            log.error("获取GUET特色物品分类异常", e);
            return Result.error("获取兑换分类失败");
        }
    }
    
    @Override
    @Transactional
    public Result<Map<String, Object>> redeemItem(Long userId, Long itemId, Integer quantity) {
        try {
            // 获取兑换物品信息
            Map<String, Object> item = getExchangeItemById(itemId);
            if (item == null) {
                return Result.error("兑换物品不存在");
            }
            
            Integer pointsRequired = (Integer) item.get("points_required");
            Integer stock = (Integer) item.get("stock");
            String itemName = (String) item.get("name");
            Integer validDays = (Integer) item.get("valid_days");
            String status = (String) item.get("status");
            
            // 检查物品状态
            if (!"active".equals(status)) {
                return Result.error("该物品暂时无法兑换");
            }
            
            // 检查库存
            if (stock != null && stock < quantity) {
                return Result.error("库存不足，当前库存：" + stock);
            }
            
            // 计算所需积分
            Integer totalPoints = pointsRequired * quantity;
            
            // 检查积分是否充足
            if (!userPointsService.checkPointsSufficient(userId, totalPoints)) {
                Integer currentPoints = userPointsService.getCurrentPoints(userId);
                return Result.error("积分不足，当前积分：" + currentPoints + "，需要积分：" + totalPoints);
            }
            
            // 生成兑换码
            String exchangeCode = generateExchangeCode();
            
            // 计算过期时间
            LocalDateTime expiresAt = LocalDateTime.now().plusDays(validDays);
            
            // 获取用户当前积分
            Integer balanceBefore = userPointsService.getCurrentPoints(userId);
            
            // 消费积分
            String reason = String.format("兑换%s x%d", itemName, quantity);
            Result<String> consumeResult = userPointsService.consumePoints(userId, totalPoints, reason, "exchange", itemId);
            if (!consumeResult.isSuccess()) {
                return Result.error("积分扣除失败：" + consumeResult.getMessage());
            }
            
            // 记录兑换记录
            int recordResult = pointsExchangeMapper.insertExchangeRecord(
                userId, itemId, quantity, totalPoints, exchangeCode, expiresAt);
            
            if (recordResult <= 0) {
                return Result.error("兑换记录创建失败");
            }
            
            // 获取兑换记录ID
            Long recordId = pointsExchangeMapper.getExchangeRecordIdByCode(exchangeCode);
            
            // 创建兑换码记录
            pointsExchangeMapper.insertExchangeCode(exchangeCode, recordId);
            
            // 更新物品库存和销量
            pointsExchangeMapper.updateItemStockAndSales(itemId, quantity);
            
            // 组装返回结果
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("itemName", itemName);
            result.put("quantity", quantity);
            result.put("pointsUsed", totalPoints);
            result.put("remainingPoints", balanceBefore - totalPoints);
            result.put("exchangeCode", exchangeCode);
            result.put("expiresAt", expiresAt.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            result.put("exchangeLocation", item.get("exchange_location"));
            result.put("remark", item.get("remark"));
            result.put("exchangeTime", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            
            log.info("用户兑换成功，用户ID: {}, 物品: {}, 数量: {}, 消费积分: {}, 兑换码: {}", 
                    userId, itemName, quantity, totalPoints, exchangeCode);
            
            return Result.success(result);
        } catch (Exception e) {
            log.error("兑换物品异常，用户ID: {}, 物品ID: {}", userId, itemId, e);
            return Result.error("兑换失败");
        }
    }
    
    @Override
    public Result<Map<String, Object>> getExchangeRecords(Long userId, String status, Integer page, Integer size) {
        try {
            // 计算offset
            int offset = (page - 1) * size;
            
            // 查询兑换记录
            List<Map<String, Object>> records = pointsExchangeMapper.getExchangeRecords(userId, status, offset, size);
            
            // 查询总数
            Long total = pointsExchangeMapper.countExchangeRecords(userId, status);
            
            // 组装返回结果
            Map<String, Object> result = new HashMap<>();
            result.put("records", records);
            result.put("total", total);
            result.put("page", page);
            result.put("size", size);
            result.put("totalPages", (total + size - 1) / size);
            
            return Result.success(result);
        } catch (Exception e) {
            log.error("获取兑换记录异常，用户ID: {}", userId, e);
            return Result.error("获取兑换记录失败");
        }
    }
    
    @Override
    public Map<String, Object> getExchangeItemById(Long itemId) {
        try {
            return pointsExchangeMapper.getExchangeItemById(itemId);
        } catch (Exception e) {
            log.error("获取兑换物品异常，物品ID: {}", itemId, e);
            return null;
        }
    }
    
    @Override
    public Result<Map<String, Object>> getExchangeCodeDetail(Long userId, String exchangeCode) {
        try {
            Map<String, Object> codeDetail = pointsExchangeMapper.getExchangeCodeDetail(userId, exchangeCode);
            if (codeDetail == null) {
                return Result.error("兑换码不存在或不属于当前用户");
            }
            
            return Result.success(codeDetail);
        } catch (Exception e) {
            log.error("获取兑换码详情异常，用户ID: {}, 兑换码: {}", userId, exchangeCode, e);
            return Result.error("获取兑换码详情失败");
        }
    }
    
    @Override
    @Transactional
    public Result<String> cancelExchange(Long userId, Long recordId) {
        try {
            // 获取兑换记录
            Map<String, Object> record = pointsExchangeMapper.getExchangeRecordById(recordId);
            if (record == null) {
                return Result.error("兑换记录不存在");
            }
            
            // 检查记录是否属于当前用户
            Long recordUserId = ((Number) record.get("user_id")).longValue();
            if (!userId.equals(recordUserId)) {
                return Result.error("无权操作此兑换记录");
            }
            
            // 检查记录状态
            String status = (String) record.get("status");
            if (!"pending".equals(status)) {
                return Result.error("只能取消待领取的兑换记录");
            }
            
            // 获取积分信息
            Integer pointsUsed = (Integer) record.get("points_used");
            String itemName = (String) record.get("item_name");
            Integer quantity = (Integer) record.get("quantity");
            Long itemId = ((Number) record.get("item_id")).longValue();
            
            // 更新兑换记录状态
            int updateResult = pointsExchangeMapper.updateExchangeRecordStatus(recordId, "cancelled");
            if (updateResult <= 0) {
                return Result.error("取消兑换失败");
            }
            
            // 退还积分
            String reason = String.format("取消兑换%s x%d", itemName, quantity);
            Result<String> addResult = userPointsService.addPoints(userId, pointsUsed, reason, "cancel_exchange", recordId);
            if (!addResult.isSuccess()) {
                return Result.error("积分退还失败：" + addResult.getMessage());
            }
            
            // 恢复库存
            pointsExchangeMapper.restoreItemStock(itemId, quantity);
            
            log.info("用户取消兑换成功，用户ID: {}, 记录ID: {}, 退还积分: {}", userId, recordId, pointsUsed);
            
            return Result.success("取消兑换成功，积分已退还");
            
        } catch (Exception e) {
            log.error("取消兑换异常，用户ID: {}, 记录ID: {}", userId, recordId, e);
            return Result.error("取消兑换失败");
        }
    }
    
    @Override
    public Result<Map<String, Object>> getExchangeStats(Long userId) {
        try {
            Map<String, Object> stats = pointsExchangeMapper.getExchangeStats(userId);
            return Result.success(stats);
        } catch (Exception e) {
            log.error("获取兑换统计异常，用户ID: {}", userId, e);
            return Result.error("获取兑换统计失败");
        }
    }
    
    @Override
    public Result<List<Map<String, Object>>> getAvailableExchangeLocations() {
        try {
            List<Map<String, Object>> locations = pointsExchangeMapper.getAvailableExchangeLocations();
            return Result.success(locations);
        } catch (Exception e) {
            log.error("获取可用兑换地点异常", e);
            return Result.error("获取兑换地点失败");
        }
    }
    
    @Override
    public Result<List<Map<String, Object>>> getLocationsByItemId(Long itemId) {
        try {
            List<Map<String, Object>> locations = pointsExchangeMapper.getLocationsByItemId(itemId);
            return Result.success(locations);
        } catch (Exception e) {
            log.error("获取物品可用兑换地点异常，物品ID: {}", itemId, e);
            return Result.error("获取物品兑换地点失败");
        }
    }
    
    @Override
    @Transactional
    public Result<Map<String, Object>> redeemItemWithLocation(Long userId, Long itemId, Integer quantity, Long locationId) {
        try {
            // 获取兑换物品信息
            Map<String, Object> item = getExchangeItemById(itemId);
            if (item == null) {
                return Result.error("兑换物品不存在");
            }
            
            // 验证地点是否可用
            List<Map<String, Object>> availableLocations = pointsExchangeMapper.getLocationsByItemId(itemId);
            boolean locationValid = availableLocations.stream()
                .anyMatch(loc -> locationId.equals(((Number) loc.get("id")).longValue()));
            
            if (!locationValid) {
                return Result.error("选择的兑换地点不可用");
            }
            
            // 获取地点信息
            Map<String, Object> location = pointsExchangeMapper.getExchangeLocationById(locationId);
            if (location == null || !"active".equals(location.get("status"))) {
                return Result.error("选择的兑换地点暂时不可用");
            }
            
            Integer pointsRequired = (Integer) item.get("points_required");
            Integer stock = (Integer) item.get("stock");
            String itemName = (String) item.get("name");
            Integer validDays = (Integer) item.get("valid_days");
            String status = (String) item.get("status");
            
            // 检查物品状态
            if (!"active".equals(status)) {
                return Result.error("该物品暂时无法兑换");
            }
            
            // 检查库存
            if (stock != null && stock < quantity) {
                return Result.error("库存不足，当前库存：" + stock);
            }
            
            // 计算所需积分
            Integer totalPoints = pointsRequired * quantity;
            
            // 检查积分是否充足
            if (!userPointsService.checkPointsSufficient(userId, totalPoints)) {
                Integer currentPoints = userPointsService.getCurrentPoints(userId);
                return Result.error("积分不足，当前积分：" + currentPoints + "，需要积分：" + totalPoints);
            }
            
            // 生成兑换码
            String exchangeCode = generateExchangeCode();
            
            // 计算过期时间
            LocalDateTime expiresAt = LocalDateTime.now().plusDays(validDays);
            
            // 获取用户当前积分
            Integer balanceBefore = userPointsService.getCurrentPoints(userId);
            
            // 消费积分
            String reason = String.format("兑换%s x%d", itemName, quantity);
            Result<String> consumeResult = userPointsService.consumePoints(userId, totalPoints, reason, "exchange", itemId);
            if (!consumeResult.isSuccess()) {
                return Result.error("积分扣除失败：" + consumeResult.getMessage());
            }
            
            // 记录兑换记录（包含地点信息）
            int recordResult = pointsExchangeMapper.insertExchangeRecordWithLocation(
                userId, itemId, quantity, totalPoints, exchangeCode, expiresAt, locationId);
            
            if (recordResult <= 0) {
                return Result.error("兑换记录创建失败");
            }
            
            // 获取兑换记录ID
            Long recordId = pointsExchangeMapper.getExchangeRecordIdByCode(exchangeCode);
            
            // 创建兑换码记录
            pointsExchangeMapper.insertExchangeCode(exchangeCode, recordId);
            
            // 更新物品库存和销量
            pointsExchangeMapper.updateItemStockAndSales(itemId, quantity);
            
            // 组装返回结果
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("itemName", itemName);
            result.put("quantity", quantity);
            result.put("pointsUsed", totalPoints);
            result.put("remainingPoints", balanceBefore - totalPoints);
            result.put("exchangeCode", exchangeCode);
            result.put("expiresAt", expiresAt.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            result.put("locationInfo", location);
            result.put("remark", item.get("remark"));
            result.put("exchangeTime", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            
            log.info("用户兑换成功，用户ID: {}, 物品: {}, 数量: {}, 消费积分: {}, 兑换码: {}, 地点: {}", 
                    userId, itemName, quantity, totalPoints, exchangeCode, location.get("name"));
            
            return Result.success(result);
        } catch (Exception e) {
            log.error("兑换物品异常，用户ID: {}, 物品ID: {}, 地点ID: {}", userId, itemId, locationId, e);
            return Result.error("兑换失败");
        }
    }
    
    @Override
    public String generateExchangeCode() {
        // 生成8位兑换码：4位字母 + 4位数字
        String letters = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
        String numbers = "0123456789";
        StringBuilder code = new StringBuilder();
        
        // 前4位字母
        for (int i = 0; i < 4; i++) {
            code.append(letters.charAt(ThreadLocalRandom.current().nextInt(letters.length())));
        }
        
        // 后4位数字
        for (int i = 0; i < 4; i++) {
            code.append(numbers.charAt(ThreadLocalRandom.current().nextInt(numbers.length())));
        }
        
        return code.toString();
    }
    
    @Override
    @Transactional
    public Result<Map<String, Object>> verifyExchangeCode(String exchangeCode, Long staffId, String claimLocation) {
        try {
            // 查询兑换码信息
            Map<String, Object> codeInfo = pointsExchangeMapper.getExchangeCodeInfo(exchangeCode);
            if (codeInfo == null) {
                return Result.error("兑换码不存在");
            }
            
            String status = (String) codeInfo.get("status");
            if ("claimed".equals(status)) {
                return Result.error("该兑换码已被使用");
            }
            
            if ("expired".equals(status)) {
                return Result.error("该兑换码已过期");
            }
            
            if ("cancelled".equals(status)) {
                return Result.error("该兑换码已被取消");
            }
            
            // 更新兑换记录为已领取
            Long recordId = ((Number) codeInfo.get("record_id")).longValue();
            int updateResult = pointsExchangeMapper.claimExchangeRecord(recordId, staffId, claimLocation);
            
            if (updateResult > 0) {
                // 更新兑换码验证次数
                pointsExchangeMapper.updateExchangeCodeVerification(exchangeCode);
                
                log.info("兑换码验证成功，兑换码: {}, 工作人员ID: {}, 地点: {}", exchangeCode, staffId, claimLocation);
                return Result.success(codeInfo);
            } else {
                return Result.error("兑换码使用失败");
            }
            
        } catch (Exception e) {
            log.error("验证兑换码异常，兑换码: {}", exchangeCode, e);
            return Result.error("验证兑换码失败");
        }
    }
} 