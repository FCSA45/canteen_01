package com.example.demo01.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * Admin端积分兑换管理Mapper接口
 */
@Mapper
public interface PointsExchangeAdminMapper {
    
    /**
     * 获取兑换码信息（Admin端）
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
     * 获取兑换记录列表（Admin端）
     */
    List<Map<String, Object>> getExchangeRecordsForAdmin(@Param("status") String status,
                                                         @Param("category") String category,
                                                         @Param("username") String username,
                                                         @Param("startDate") String startDate,
                                                         @Param("endDate") String endDate,
                                                         @Param("offset") Integer offset,
                                                         @Param("size") Integer size);
    
    /**
     * 统计兑换记录总数（Admin端）
     */
    Long countExchangeRecordsForAdmin(@Param("status") String status,
                                     @Param("category") String category,
                                     @Param("username") String username,
                                     @Param("startDate") String startDate,
                                     @Param("endDate") String endDate);
    
    /**
     * 获取兑换物品列表（Admin端）
     */
    List<Map<String, Object>> getExchangeItemsForAdmin(@Param("category") String category,
                                                       @Param("status") String status,
                                                       @Param("orderBy") String orderBy,
                                                       @Param("offset") Integer offset,
                                                       @Param("size") Integer size);
    
    /**
     * 统计兑换物品总数（Admin端）
     */
    Long countExchangeItemsForAdmin(@Param("category") String category,
                                   @Param("status") String status);
    
    /**
     * 根据ID获取兑换物品详情（Admin端）
     */
    Map<String, Object> getExchangeItemByIdForAdmin(@Param("itemId") Long itemId);
    
    /**
     * 插入兑换物品
     */
    int insertExchangeItem(@Param("itemData") Map<String, Object> itemData,
                          @Param("code") String code,
                          @Param("staffId") Long staffId);
    
    /**
     * 更新兑换物品
     */
    int updateExchangeItem(@Param("itemId") Long itemId,
                          @Param("itemData") Map<String, Object> itemData,
                          @Param("staffId") Long staffId);
    
    /**
     * 更新物品状态
     */
    int updateItemStatus(@Param("itemId") Long itemId,
                        @Param("status") String status,
                        @Param("staffId") Long staffId);
    
    /**
     * 更新物品库存
     */
    int updateItemStock(@Param("itemId") Long itemId,
                       @Param("stock") Integer stock,
                       @Param("operation") String operation,
                       @Param("staffId") Long staffId);
    
    /**
     * 获取兑换统计概览
     */
    Map<String, Object> getExchangeStatisticsOverview(@Param("days") Integer days);
    
    /**
     * 获取物品统计
     */
    List<Map<String, Object>> getItemStatistics(@Param("days") Integer days,
                                               @Param("orderBy") String orderBy,
                                               @Param("limit") Integer limit);

    /** 统计与物品相关的兑换记录数量 */
    Long countRecordsByItemId(@Param("itemId") Long itemId);

    /** 物理删除兑换物品 */
    int deleteExchangeItem(@Param("itemId") Long itemId);
} 