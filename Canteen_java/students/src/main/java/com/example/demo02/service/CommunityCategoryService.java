package com.example.demo02.service;

import com.result.Result;
import com.entity.community.CommunityCategory;

import java.util.List;

/**
 * 社区分类服务接口
 */
public interface CommunityCategoryService {

    /**
     * 获取所有分类
     * @return 分类列表
     */
    Result<List<CommunityCategory>> getAllCategories();

    /**
     * 获取热门分类
     * @param limit 限制数量
     * @return 热门分类列表
     */
    Result<List<CommunityCategory>> getHotCategories(Integer limit);

    /**
     * 获取分类统计信息
     * @param categoryId 分类ID
     * @return 统计信息
     */
    Result<Object> getCategoryStats(Long categoryId);

    /**
     * 根据ID获取分类
     * @param categoryId 分类ID
     * @return 分类信息
     */
    Result<CommunityCategory> getCategoryById(Long categoryId);
}