package com.example.demo01.service;

import com.example.demo01.entity.ExchangeLocation;

import java.util.List;
import java.util.Map;

/**
 * 兑换地点Service接口
 */
public interface ExchangeLocationService {

    /**
     * 分页查询地点列表
     */
    Map<String, Object> getLocationPage(Map<String, Object> params);

    /**
     * 根据ID查询地点详情
     */
    ExchangeLocation getLocationById(Long id);

    /**
     * 添加兑换地点
     */
    boolean addLocation(ExchangeLocation location);

    /**
     * 更新兑换地点
     */
    boolean updateLocation(ExchangeLocation location);

    /**
     * 删除兑换地点
     */
    boolean deleteLocation(Long id);

    /**
     * 批量删除兑换地点
     */
    boolean batchDeleteLocations(List<Long> ids);

    /**
     * 更新地点状态
     */
    boolean updateLocationStatus(Long id, String status);

    /**
     * 根据物品ID查询可用的兑换地点列表
     */
    List<Map<String, Object>> getLocationsByItemId(Long itemId);

    /**
     * 查询所有可用的地点（用于选择列表）
     */
    List<Map<String, Object>> getActiveLocations();

    /**
     * 根据地点类型查询地点列表
     */
    List<Map<String, Object>> getLocationsByType(String locationType);

    /**
     * 为物品设置兑换地点
     */
    boolean setItemLocations(Long itemId, List<Long> locationIds, Long defaultLocationId);

    /**
     * 校验地点编码是否唯一
     */
    boolean checkLocationCodeUnique(String code, Long excludeId);
} 