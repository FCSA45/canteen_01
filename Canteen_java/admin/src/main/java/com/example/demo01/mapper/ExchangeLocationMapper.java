package com.example.demo01.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.demo01.entity.ExchangeLocation;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 兑换地点Mapper接口
 */
@Mapper
public interface ExchangeLocationMapper extends BaseMapper<ExchangeLocation> {

    /**
     * 根据条件分页查询地点列表
     */
    List<Map<String, Object>> selectLocationPage(@Param("params") Map<String, Object> params);

    /**
     * 统计符合条件的地点数量
     */
    Long countLocations(@Param("params") Map<String, Object> params);

    /**
     * 根据物品ID查询可用的兑换地点列表
     */
    List<Map<String, Object>> selectLocationsByItemId(@Param("itemId") Long itemId);

    /**
     * 查询所有可用的地点（用于选择列表）
     */
    List<Map<String, Object>> selectActiveLocations();

    /**
     * 根据地点类型查询地点列表
     */
    List<Map<String, Object>> selectLocationsByType(@Param("locationType") String locationType);
} 