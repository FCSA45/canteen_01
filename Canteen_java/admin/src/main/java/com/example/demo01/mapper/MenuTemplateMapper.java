package com.example.demo01.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.entity.menu.MenuTemplates;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 菜单模板Mapper接口
 */
@Mapper
public interface MenuTemplateMapper extends BaseMapper<MenuTemplates> {

    /**
     * 根据餐次类型获取模板
     * @param mealType 餐次类型
     * @return 模板列表
     */
    List<MenuTemplates> selectByMealType(@Param("mealType") String mealType);

    /**
     * 增加使用次数
     * @param id 模板ID
     */
    void incrementUsageCount(@Param("id") Long id);
} 