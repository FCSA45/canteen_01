package com.example.demo02.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.entity.community.CommunityCategory;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 社区分类Mapper接口
 */
@Mapper
public interface CommunityCategoryMapper extends BaseMapper<CommunityCategory> {

    /**
     * 获取所有活跃的分类
     * @return 分类列表
     */
    List<CommunityCategory> selectActiveCategories();

    /**
     * 获取热门分类
     * @param limit 限制数量
     * @return 热门分类列表
     */
    List<CommunityCategory> selectHotCategories(@Param("limit") Integer limit);

    /**
     * 获取分类统计信息
     * @param categoryId 分类ID
     * @return 统计信息
     */
    CommunityCategory selectCategoryStats(@Param("categoryId") Long categoryId);

    /**
     * 更新分类帖子数量
     * @param categoryId 分类ID
     * @param increment 增量
     * @return 更新数量
     */
    int updatePostCount(@Param("categoryId") Long categoryId, @Param("increment") Integer increment);
}