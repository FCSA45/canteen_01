package com.example.demo01.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.demo01.entity.ExchangeItemLocation;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 物品兑换地点关联Mapper接口
 */
@Mapper
public interface ExchangeItemLocationMapper extends BaseMapper<ExchangeItemLocation> {

    /**
     * 批量插入物品地点关联关系
     */
    int batchInsert(@Param("relations") List<ExchangeItemLocation> relations);

    /**
     * 根据物品ID删除所有关联关系
     */
    int deleteByItemId(@Param("itemId") Long itemId);

    /**
     * 根据地点ID删除所有关联关系
     */
    int deleteByLocationId(@Param("locationId") Long locationId);

    /**
     * 更新物品的默认地点
     */
    int updateDefaultLocation(@Param("itemId") Long itemId, @Param("locationId") Long locationId);
} 