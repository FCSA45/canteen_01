package com.example.demo03.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.entity.dish.DishCategories;
import com.entity.dish.Dishes;
import com.example.demo03.mapper.DishCategoriesMapper;
import com.example.demo03.mapper.DishesMapper;
import com.example.demo03.service.DishCategoriesService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.ArrayList;
import java.util.Set;
import java.util.Objects;

/**
 * 菜品分类服务实现类
 * 
 * @author AI Assistant
 * @since 2024-12-20
 */
@Slf4j
@Service
public class DishCategoriesServiceImpl extends ServiceImpl<DishCategoriesMapper, DishCategories> 
        implements DishCategoriesService {

    @Autowired
    private DishesMapper dishesMapper;

    @Override
    public List<Map<String, Object>> getCategoriesByWindow(Long windowId) {
        try {
            log.info("获取分类列表，窗口ID: {}", windowId);

            if (windowId != null) {
                // 如果指定了窗口ID，则通过窗口菜品关联表查询该窗口的分类
                return getCategoriesByWindowFromDishes(windowId);
            } else {
                // 如果没有指定窗口ID，返回所有启用的分类
                LambdaQueryWrapper<DishCategories> queryWrapper = new LambdaQueryWrapper<>();
                queryWrapper.eq(DishCategories::getStatus, 1); // 只查询启用的分类
                queryWrapper.orderByAsc(DishCategories::getSort)
                           .orderByDesc(DishCategories::getCreatedAt);

                List<DishCategories> categories = this.list(queryWrapper);
                return categories.stream().map(this::convertCategoryToMap).collect(Collectors.toList());
            }
        } catch (Exception e) {
            log.error("获取分类列表失败", e);
            throw new RuntimeException("获取分类列表失败：" + e.getMessage());
        }
    }

    /**
     * 通过窗口菜品关联查询窗口相关的分类
     */
    private List<Map<String, Object>> getCategoriesByWindowFromDishes(Long windowId) {
        try {
            // 先查询该窗口的所有菜品分类ID
            LambdaQueryWrapper<Dishes> dishWrapper = new LambdaQueryWrapper<>();
            dishWrapper.eq(Dishes::getMainWindowId, windowId)
                      .eq(Dishes::getStatus, "available")
                      .isNull(Dishes::getDeletedAt)
                      .select(Dishes::getCategoryId);
            
            List<Dishes> dishes = dishesMapper.selectList(dishWrapper);
            
            if (dishes.isEmpty()) {
                return new ArrayList<>();
            }
            
            // 提取分类ID集合
            Set<Long> categoryIds = dishes.stream()
                .map(Dishes::getCategoryId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
            
            if (categoryIds.isEmpty()) {
                return new ArrayList<>();
            }
            
            // 查询对应的分类信息
            LambdaQueryWrapper<DishCategories> categoryWrapper = new LambdaQueryWrapper<>();
            categoryWrapper.in(DishCategories::getId, categoryIds)
                          .eq(DishCategories::getStatus, 1) // 只查询启用的分类
                          .orderByAsc(DishCategories::getSort)
                          .orderByDesc(DishCategories::getCreatedAt);
            
            List<DishCategories> categories = this.list(categoryWrapper);
            return categories.stream().map(this::convertCategoryToMap).collect(Collectors.toList());
        } catch (Exception e) {
            log.error("通过窗口查询分类失败", e);
            throw new RuntimeException("通过窗口查询分类失败：" + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> createCategory(Map<String, Object> categoryData) {
        try {
            log.info("创建分类，数据: {}", categoryData);

            // 数据验证
            String name = (String) categoryData.get("name");
            if (!StringUtils.hasText(name)) {
                throw new RuntimeException("分类名称不能为空");
            }

            // 检查分类名称是否重复
            LambdaQueryWrapper<DishCategories> checkWrapper = new LambdaQueryWrapper<>();
            checkWrapper.eq(DishCategories::getName, name)
                       .eq(DishCategories::getStatus, 1); // 只检查启用的分类
            
            long count = this.count(checkWrapper);
            if (count > 0) {
                throw new RuntimeException("分类名称已存在");
            }

            // 创建分类对象
            DishCategories category = new DishCategories();
            category.setName(name);
            category.setStatus(1); // 默认启用
            
            if (categoryData.get("description") != null) {
                category.setDescription((String) categoryData.get("description"));
            }
            if (categoryData.get("sort") != null) {
                category.setSort(Integer.valueOf(categoryData.get("sort").toString()));
            } else {
                category.setSort(0);
            }

            category.setCreatedAt(new Date());
            category.setUpdatedAt(new Date());

            boolean success = this.save(category);
            if (!success) {
                throw new RuntimeException("保存分类失败");
            }

            Map<String, Object> result = convertCategoryToMap(category);
            return result;
        } catch (Exception e) {
            log.error("创建分类失败", e);
            throw new RuntimeException("创建分类失败：" + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> updateCategory(Map<String, Object> categoryData) {
        try {
            log.info("更新分类，数据: {}", categoryData);

            Long categoryId = Long.valueOf(categoryData.get("id").toString());
            DishCategories category = this.getById(categoryId);
            if (category == null || category.getStatus() == 0) {
                throw new RuntimeException("分类不存在或已禁用");
            }

            // 检查名称重复
            String name = (String) categoryData.get("name");
            if (StringUtils.hasText(name) && !name.equals(category.getName())) {
                LambdaQueryWrapper<DishCategories> checkWrapper = new LambdaQueryWrapper<>();
                checkWrapper.eq(DishCategories::getName, name)
                           .ne(DishCategories::getId, categoryId)
                           .eq(DishCategories::getStatus, 1); // 只检查启用的分类

                long count = this.count(checkWrapper);
                if (count > 0) {
                    throw new RuntimeException("分类名称已存在");
                }
                category.setName(name);
            }

            // 更新字段
            if (categoryData.get("description") != null) {
                category.setDescription((String) categoryData.get("description"));
            }
            if (categoryData.get("sort") != null) {
                category.setSort(Integer.valueOf(categoryData.get("sort").toString()));
            }

            category.setUpdatedAt(new Date());

            boolean success = this.updateById(category);
            if (!success) {
                throw new RuntimeException("更新分类失败");
            }

            Map<String, Object> result = convertCategoryToMap(category);
            return result;
        } catch (Exception e) {
            log.error("更新分类失败", e);
            throw new RuntimeException("更新分类失败：" + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> deleteCategory(Long categoryId) {
        try {
            log.info("删除分类，ID: {}", categoryId);

            DishCategories category = this.getById(categoryId);
            if (category == null || category.getStatus() == 0) {
                throw new RuntimeException("分类不存在或已禁用");
            }

            // 检查是否有菜品使用该分类
            LambdaQueryWrapper<Dishes> dishWrapper = new LambdaQueryWrapper<>();
            dishWrapper.eq(Dishes::getCategoryId, categoryId)
                      .isNull(Dishes::getDeletedAt)
                      .eq(Dishes::getStatus, "available");
            long dishCount = dishesMapper.selectCount(dishWrapper);
            if (dishCount > 0) {
                throw new RuntimeException("该分类下还有菜品，无法删除");
            }

            // 逻辑删除：设置状态为禁用
            category.setStatus(0);
            category.setUpdatedAt(new Date());
            boolean success = this.updateById(category);
            if (!success) {
                throw new RuntimeException("删除分类失败");
            }

            Map<String, Object> result = new HashMap<>();
            result.put("id", categoryId);
            result.put("deleted", true);
            return result;
        } catch (Exception e) {
            log.error("删除分类失败", e);
            throw new RuntimeException("删除分类失败：" + e.getMessage());
        }
    }

    /**
     * 将分类对象转换为Map格式
     */
    private Map<String, Object> convertCategoryToMap(DishCategories category) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", category.getId());
        map.put("name", category.getName());
        map.put("parent_id", category.getParentId());
        map.put("icon", category.getIcon());
        map.put("description", category.getDescription());
        map.put("image", category.getImage());
        map.put("sort", category.getSort());
        map.put("status", category.getStatus());
        map.put("created_at", category.getCreatedAt());
        map.put("updated_at", category.getUpdatedAt());
        return map;
    }
} 