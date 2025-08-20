package com.example.demo01.service;

import com.example.demo01.utils.ApiResult;

import java.util.List;
import java.util.Map;

/**
 * Admin端积分兑换管理服务接口
 */
public interface PointsExchangeAdminService {
    
    /**
     * 验证兑换码并确认领取
     * @param exchangeCode 兑换码
     * @param staffId 工作人员ID
     * @param claimLocation 领取地点
     * @return 验证结果
     */
    ApiResult<Map<String, Object>> verifyExchangeCode(String exchangeCode, Long staffId, String claimLocation);
    
    /**
     * 查询兑换码信息
     * @param exchangeCode 兑换码
     * @return 兑换码信息
     */
    ApiResult<Map<String, Object>> getExchangeCodeInfo(String exchangeCode);
    
    /**
     * 获取兑换记录列表（Admin端）
     * @param status 状态筛选
     * @param category 分类筛选
     * @param username 用户名搜索
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @param page 页码
     * @param size 每页大小
     * @return 兑换记录列表
     */
    ApiResult<Map<String, Object>> getExchangeRecords(String status, String category, String username, 
                                                      String startDate, String endDate, Integer page, Integer size);
    
    /**
     * 获取兑换物品管理列表
     * @param category 分类筛选
     * @param status 状态筛选
     * @param orderBy 排序方式
     * @param page 页码
     * @param size 每页大小
     * @return 物品列表
     */
    ApiResult<Map<String, Object>> getExchangeItemsForAdmin(String category, String status, String orderBy, 
                                                           Integer page, Integer size);
    
    /**
     * 添加兑换物品
     * @param itemData 物品数据
     * @param staffId 操作员ID
     * @return 添加结果
     */
    ApiResult<String> addExchangeItem(Map<String, Object> itemData, Long staffId);
    
    /**
     * 更新兑换物品
     * @param itemId 物品ID
     * @param itemData 物品数据
     * @param staffId 操作员ID
     * @return 更新结果
     */
    ApiResult<String> updateExchangeItem(Long itemId, Map<String, Object> itemData, Long staffId);
    
    /**
     * 更新物品状态
     * @param itemId 物品ID
     * @param status 状态
     * @param staffId 操作员ID
     * @return 更新结果
     */
    ApiResult<String> updateItemStatus(Long itemId, String status, Long staffId);
    
    /**
     * 更新物品库存
     * @param itemId 物品ID
     * @param stock 库存数量
     * @param operation 操作类型（set/add/subtract）
     * @param staffId 操作员ID
     * @return 更新结果
     */
    ApiResult<String> updateItemStock(Long itemId, Integer stock, String operation, Long staffId);

    /**
     * 删除兑换物品（软删除或安全删除）
     */
    ApiResult<String> deleteExchangeItem(Long itemId, Long staffId);
    
    /**
     * 获取兑换统计概览
     * @param days 统计天数
     * @return 统计数据
     */
    ApiResult<Map<String, Object>> getExchangeStatisticsOverview(Integer days);
    
    /**
     * 获取物品统计
     * @param days 统计天数
     * @param orderBy 排序方式
     * @param limit 限制数量
     * @return 物品统计
     */
    ApiResult<List<Map<String, Object>>> getItemStatistics(Integer days, String orderBy, Integer limit);
} 