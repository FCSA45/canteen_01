package com.example.demo02.service.impl;

import com.example.demo02.mapper.CommunityCategoryMapper;
import com.example.demo02.service.CommunityCategoryService;
import com.entity.community.CommunityCategory;
import com.result.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.time.LocalDateTime;

/**
 * 社区分类服务实现类
 */
@Slf4j
@Service
public class CommunityCategoryServiceImpl implements CommunityCategoryService {

    @Autowired
    private CommunityCategoryMapper communityCategoryMapper;

    @Override
    public Result<List<CommunityCategory>> getAllCategories() {
        try {
            List<CommunityCategory> categories = communityCategoryMapper.selectActiveCategories();
            // 目标默认分类集合
            String[][] defaults = new String[][]{
                {"综合", "默认分类", "📝"},
                {"美食", "饭堂/美食分享", "🍜"},
                {"学习", "课程/考试/资料", "📚"},
                {"求助", "提问与互助", "🆘"},
                {"通知", "公告/活动", "📣"}
            };

            boolean seeded = false;

            if (categories == null || categories.isEmpty()) {
                // 没有任何分类：直接插入默认全集
                int sort = 0;
                for (String[] item : defaults) {
                    try {
                        CommunityCategory c = new CommunityCategory();
                        c.setName(item[0]);
                        c.setDescription(item[1]);
                        c.setIcon(item[2]);
                        c.setColor("#409EFF");
                        c.setParentId(0L);
                        c.setSort(sort++);
                        c.setPostCount(0);
                        c.setStatus(true);
                        c.setCreatedAt(LocalDateTime.now());
                        c.setUpdatedAt(LocalDateTime.now());
                        communityCategoryMapper.insert(c);
                        seeded = true;
                    } catch (Exception ignore) { }
                }
            } else if (categories.size() < defaults.length) {
                // 已有部分分类：补齐缺失的默认项
                java.util.Set<String> exists = new java.util.HashSet<>();
                for (CommunityCategory cc : categories) {
                    if (cc.getName() != null) exists.add(cc.getName());
                }
                int baseSort = categories.size();
                for (String[] item : defaults) {
                    if (!exists.contains(item[0])) {
                        try {
                            CommunityCategory c = new CommunityCategory();
                            c.setName(item[0]);
                            c.setDescription(item[1]);
                            c.setIcon(item[2]);
                            c.setColor("#409EFF");
                            c.setParentId(0L);
                            c.setSort(baseSort++);
                            c.setPostCount(0);
                            c.setStatus(true);
                            c.setCreatedAt(LocalDateTime.now());
                            c.setUpdatedAt(LocalDateTime.now());
                            communityCategoryMapper.insert(c);
                            seeded = true;
                        } catch (Exception ignore) { }
                    }
                }
            }

            if (seeded) {
                categories = communityCategoryMapper.selectActiveCategories();
            }
            return Result.success(categories);
        } catch (Exception e) {
            log.error("获取分类列表失败", e);
            return Result.error("获取分类列表失败");
        }
    }

    @Override
    public Result<List<CommunityCategory>> getHotCategories(Integer limit) {
        try {
            if (limit == null || limit <= 0) {
                limit = 10;
            }
            List<CommunityCategory> categories = communityCategoryMapper.selectHotCategories(limit);
            return Result.success(categories);
        } catch (Exception e) {
            log.error("获取热门分类失败", e);
            return Result.error("获取热门分类失败");
        }
    }

    @Override
    public Result<Object> getCategoryStats(Long categoryId) {
        try {
            CommunityCategory category = communityCategoryMapper.selectCategoryStats(categoryId);
            if (category == null) {
                return Result.error("分类不存在");
            }

            Map<String, Object> stats = new HashMap<>();
            stats.put("id", category.getId());
            stats.put("name", category.getName());
            stats.put("postCount", category.getPostCount());
            stats.put("description", category.getDescription());

            return Result.success(stats);
        } catch (Exception e) {
            log.error("获取分类统计失败", e);
            return Result.error("获取分类统计失败");
        }
    }

    @Override
    public Result<CommunityCategory> getCategoryById(Long categoryId) {
        try {
            CommunityCategory category = communityCategoryMapper.selectById(categoryId);
            if (category == null) {
                return Result.error("分类不存在");
            }
            return Result.success(category);
        } catch (Exception e) {
            log.error("获取分类信息失败", e);
            return Result.error("获取分类信息失败");
        }
    }
}
