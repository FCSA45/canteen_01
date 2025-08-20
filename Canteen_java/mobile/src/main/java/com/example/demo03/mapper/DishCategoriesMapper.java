package com.example.demo03.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.entity.dish.DishCategories;
import org.apache.ibatis.annotations.Mapper;

/**
 * 菜品分类Mapper接口
 */
@Mapper
public interface DishCategoriesMapper extends BaseMapper<DishCategories> {
} 