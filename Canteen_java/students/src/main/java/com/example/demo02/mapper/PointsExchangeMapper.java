package com.example.demo02.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * GUET特色积分兑换Mapper接口
 */
@Mapper
public interface PointsExchangeMapper {
    
    /**
     * 获取GUET特色兑换物品列表
     */
    List<Map<String, Object>> getExchangeItems(@Param("category") String category,
                                              @Param("orderBy") String orderBy,
                                              @Param("offset") Integer offset,
                                              @Param("size") Integer size);
    
    /**
     * 统计GUET特色兑换物品总数
     */
    Long countExchangeItems(@Param("category") String category);
    
    /**
     * 根据ID获取兑换物品详情
     */
    Map<String, Object> getExchangeItemById(@Param("itemId") Long itemId);
    
    /**
     * 插入兑换记录
     */
    int insertExchangeRecord(@Param("userId") Long userId,
                           @Param("itemId") Long itemId,
                           @Param("quantity") Integer quantity,
                           @Param("pointsUsed") Integer pointsUsed,
                           @Param("exchangeCode") String exchangeCode,
                           @Param("expiresAt") LocalDateTime expiresAt);
    
    /**
     * 根据兑换码获取兑换记录ID
     */
    Long getExchangeRecordIdByCode(@Param("exchangeCode") String exchangeCode);
    
    /**
     * 插入兑换码记录
     */
    int insertExchangeCode(@Param("exchangeCode") String exchangeCode,
                          @Param("recordId") Long recordId);
    
    /**
     * 更新物品库存和销量
     */
    int updateItemStockAndSales(@Param("itemId") Long itemId,
                               @Param("quantity") Integer quantity);
    
    /**
     * 获取兑换记录列表
     */
    List<Map<String, Object>> getExchangeRecords(@Param("userId") Long userId,
                                                @Param("status") String status,
                                                @Param("offset") Integer offset,
                                                @Param("size") Integer size);
    
    /**
     * 统计兑换记录总数
     */
    Long countExchangeRecords(@Param("userId") Long userId,
                             @Param("status") String status);
    
    /**
     * 获取兑换码详情
     */
    Map<String, Object> getExchangeCodeDetail(@Param("userId") Long userId,
                                             @Param("exchangeCode") String exchangeCode);
    
    /**
     * 根据ID获取兑换记录
     */
    Map<String, Object> getExchangeRecordById(@Param("recordId") Long recordId);
    
    /**
     * 更新兑换记录状态
     */
    int updateExchangeRecordStatus(@Param("recordId") Long recordId,
                                  @Param("status") String status);
    
    /**
     * 恢复物品库存
     */
    int restoreItemStock(@Param("itemId") Long itemId,
                        @Param("quantity") Integer quantity);
    
    /**
     * 获取兑换统计
     */
    Map<String, Object> getExchangeStats(@Param("userId") Long userId);
    
    /**
     * 获取兑换码信息（Admin端使用）
     */
    Map<String, Object> getExchangeCodeInfo(@Param("exchangeCode") String exchangeCode);
    
    /**
     * 确认兑换记录（领取物品）
     */
    int claimExchangeRecord(@Param("recordId") Long recordId,
                           @Param("staffId") Long staffId,
                           @Param("claimLocation") String claimLocation);
    
    /**
     * 更新兑换码验证次数
     */
    int updateExchangeCodeVerification(@Param("exchangeCode") String exchangeCode);
    
    /**
     * 获取可用兑换地点列表
     */
    List<Map<String, Object>> getAvailableExchangeLocations();
    
    /**
     * 根据物品ID获取可用兑换地点
     */
    List<Map<String, Object>> getLocationsByItemId(@Param("itemId") Long itemId);
    
    /**
     * 根据ID获取兑换地点详情
     */
    Map<String, Object> getExchangeLocationById(@Param("locationId") Long locationId);
    
    /**
     * 插入兑换记录（包含地点信息）
     */
    int insertExchangeRecordWithLocation(@Param("userId") Long userId,
                                        @Param("itemId") Long itemId,
                                        @Param("quantity") Integer quantity,
                                        @Param("pointsUsed") Integer pointsUsed,
                                        @Param("exchangeCode") String exchangeCode,
                                        @Param("expiresAt") LocalDateTime expiresAt,
                                        @Param("locationId") Long locationId);
} 