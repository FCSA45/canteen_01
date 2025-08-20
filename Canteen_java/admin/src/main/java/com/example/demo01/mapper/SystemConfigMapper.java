package com.example.demo01.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.demo01.pojo.SystemConfig;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 系统配置Mapper接口
 */
@Mapper
public interface SystemConfigMapper extends BaseMapper<SystemConfig> {
    
    /**
     * 根据分类查询配置
     * 
     * @param category 配置分类
     * @return 配置列表
     */
    List<SystemConfig> selectByCategory(@Param("category") String category);
    
    /**
     * 根据键查询配置
     * 
     * @param key 配置键
     * @return 配置对象
     */
    SystemConfig selectByKey(@Param("key") String key);
} 