package com.example.demo02.service;

import com.result.Result;

import java.util.List;
import java.util.Map;

/**
 * GUET特色积分兑换服务接口
 */
public interface PointsExchangeService {
    
    /**
     * 获取GUET特色兑换物品列表
     * @param category 分类筛选 (all, memorial, study, life, digital)
     * @param orderBy 排序方式 (sort, points_asc, points_desc, sales_desc, new)
     * @param page 页码
     * @param size 每页大小
     * @return 兑换物品列表
     */
    Result<Map<String, Object>> getExchangeItems(String category, String orderBy, Integer page, Integer size);
    
    /**
     * 获取GUET特色物品分类
     * @return 分类列表
     */
    Result<List<Map<String, Object>>> getExchangeCategories();
    
    /**
     * 兑换GUET特色物品
     * @param userId 用户ID
     * @param itemId 物品ID
     * @param quantity 兑换数量
     * @return 兑换结果，包含兑换码
     */
    Result<Map<String, Object>> redeemItem(Long userId, Long itemId, Integer quantity);
    
    /**
     * 获取兑换记录
     * @param userId 用户ID
     * @param status 状态筛选 (pending, claimed, expired, cancelled)
     * @param page 页码
     * @param size 每页大小
     * @return 兑换记录列表
     */
    Result<Map<String, Object>> getExchangeRecords(Long userId, String status, Integer page, Integer size);
    
    /**
     * 根据ID获取兑换物品详情
     * @param itemId 物品ID
     * @return 物品信息
     */
    Map<String, Object> getExchangeItemById(Long itemId);
    
    /**
     * 获取兑换码详情
     * @param userId 用户ID
     * @param exchangeCode 兑换码
     * @return 兑换码详情
     */
    Result<Map<String, Object>> getExchangeCodeDetail(Long userId, String exchangeCode);
    
    /**
     * 取消兑换
     * @param userId 用户ID
     * @param recordId 兑换记录ID
     * @return 取消结果
     */
    Result<String> cancelExchange(Long userId, Long recordId);
    
    /**
     * 获取兑换统计
     * @param userId 用户ID
     * @return 统计信息
     */
    Result<Map<String, Object>> getExchangeStats(Long userId);
    
    /**
     * 获取可用兑换地点列表
     * @return 地点列表
     */
    Result<List<Map<String, Object>>> getAvailableExchangeLocations();
    
    /**
     * 根据物品ID获取可用兑换地点
     * @param itemId 物品ID
     * @return 该物品的可用兑换地点列表
     */
    Result<List<Map<String, Object>>> getLocationsByItemId(Long itemId);
    
    /**
     * 兑换GUET特色物品（带地点选择）
     * @param userId 用户ID
     * @param itemId 物品ID
     * @param quantity 兑换数量
     * @param locationId 兑换地点ID
     * @return 兑换结果，包含兑换码
     */
    Result<Map<String, Object>> redeemItemWithLocation(Long userId, Long itemId, Integer quantity, Long locationId);
    
    /**
     * 生成兑换码
     * @return 8位兑换码
     */
    String generateExchangeCode();
    
    /**
     * 验证兑换码（Admin端使用）
     * @param exchangeCode 兑换码
     * @param staffId 工作人员ID
     * @param claimLocation 领取地点
     * @return 验证结果
     */
    Result<Map<String, Object>> verifyExchangeCode(String exchangeCode, Long staffId, String claimLocation);
} 