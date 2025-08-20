package com.example.demo03.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.entity.dish.Dishes;
import com.entity.dish.DishCategories;
import com.example.demo03.mapper.DishesMapper;
import com.example.demo03.mapper.DishCategoriesMapper;
import com.example.demo03.service.DishesService;
import com.example.demo03.util.MinioImageUploadUtil;
import com.minio.service.FileStorageService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 菜品服务实现类
 * 提供移动端菜品管理的完整功能
 * 
 * @author AI Assistant
 * @since 2024-12-20
 */
@Slf4j
@Service
public class DishesServiceImpl extends ServiceImpl<DishesMapper, Dishes> implements DishesService {

    @Autowired
    private DishCategoriesMapper dishCategoriesMapper;

    @Autowired
    private FileStorageService fileStorageService;

    @Autowired
    private MinioImageUploadUtil imageUploadUtil;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public Map<String, Object> getDishesWithPagination(Map<String, Object> params) {
        try {
            log.info("分页获取菜品列表，参数: {}", params);

            LambdaQueryWrapper<Dishes> queryWrapper = new LambdaQueryWrapper<>();
            
            // 基础查询条件
            queryWrapper.isNull(Dishes::getDeletedAt);

            // 窗口ID筛选
            Object windowIdObj = params.get("window_id");
            if (windowIdObj != null) {
                Long windowId = Long.valueOf(windowIdObj.toString());
                queryWrapper.eq(Dishes::getMainWindowId, windowId);
            }

            // 关键词搜索
            Object keywordObj = params.get("keyword");
            if (keywordObj != null && StringUtils.hasText(keywordObj.toString())) {
                String keyword = keywordObj.toString();
                queryWrapper.like(Dishes::getName, keyword);
            }

            // 分类筛选
            Object categoryIdObj = params.get("category_id");
            if (categoryIdObj != null && StringUtils.hasText(categoryIdObj.toString())) {
                Long categoryId = Long.valueOf(categoryIdObj.toString());
                queryWrapper.eq(Dishes::getCategoryId, categoryId);
            }

            // 状态筛选
            Object isAvailableObj = params.get("is_available");
            if (isAvailableObj != null && StringUtils.hasText(isAvailableObj.toString())) {
                String isAvailable = isAvailableObj.toString();
                if ("1".equals(isAvailable)) {
                    queryWrapper.eq(Dishes::getStatus, "available");
                } else if ("0".equals(isAvailable)) {
                    queryWrapper.eq(Dishes::getStatus, "unavailable");
                }
            }

            // 排序
            queryWrapper.orderByAsc(Dishes::getSort)
                       .orderByDesc(Dishes::getSalesCount)
                       .orderByDesc(Dishes::getUpdatedAt);

            // 分页处理
            Integer page = Integer.valueOf(params.getOrDefault("page", 1).toString());
            Integer size = Integer.valueOf(params.getOrDefault("size", 20).toString());
            
            Page<Dishes> dishPage = new Page<>(page, size);
            IPage<Dishes> result = this.page(dishPage, queryWrapper);

            // 转换为前端需要的格式
            List<Map<String, Object>> items = result.getRecords().stream().map(dish -> {
                Map<String, Object> dishMap = convertDishToMap(dish);
                // 查询分类信息
                if (dish.getCategoryId() != null) {
                    DishCategories category = dishCategoriesMapper.selectById(dish.getCategoryId());
                    if (category != null) {
                        dishMap.put("category_name", category.getName());
                    }
                }
                return dishMap;
            }).collect(Collectors.toList());

            Map<String, Object> pageResult = new HashMap<>();
            pageResult.put("items", items);
            pageResult.put("total", result.getTotal());
            pageResult.put("page", result.getCurrent());
            pageResult.put("size", result.getSize());
            pageResult.put("pages", result.getPages());

            return pageResult;
        } catch (Exception e) {
            log.error("分页获取菜品列表失败", e);
            throw new RuntimeException("获取菜品列表失败：" + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> createDish(Map<String, Object> dishData) {
        try {
            log.info("创建菜品，数据: {}", dishData);

            // 数据验证
            String name = (String) dishData.get("name");
            if (!StringUtils.hasText(name)) {
                throw new RuntimeException("菜品名称不能为空");
            }

            Long windowId = Long.valueOf(dishData.get("window_id").toString());
            
            // 检查菜品名称是否重复
            LambdaQueryWrapper<Dishes> checkWrapper = new LambdaQueryWrapper<>();
            checkWrapper.eq(Dishes::getName, name)
                       .eq(Dishes::getMainWindowId, windowId)
                       .isNull(Dishes::getDeletedAt);
            long count = this.count(checkWrapper);
            if (count > 0) {
                throw new RuntimeException("菜品名称已存在");
            }

            // 创建菜品对象
            Dishes dish = new Dishes();
            dish.setName(name);
            dish.setMainWindowId(windowId);
            
            // 设置其他字段
            if (dishData.get("category_id") != null) {
                dish.setCategoryId(Long.valueOf(dishData.get("category_id").toString()));
            }
            if (dishData.get("price") != null) {
                dish.setPrice(new BigDecimal(dishData.get("price").toString()));
            }
            if (dishData.get("stock") != null) {
                dish.setStock(Integer.valueOf(dishData.get("stock").toString()));
            }
            if (dishData.get("image") != null) {
                dish.setImage((String) dishData.get("image"));
            }
            if (dishData.get("description") != null) {
                dish.setDescription((String) dishData.get("description"));
            }

            if (dishData.get("taste_tags") != null) {
                dish.setTasteTags((String) dishData.get("taste_tags"));
            }

            // 设置状态
            Boolean isAvailable = (Boolean) dishData.getOrDefault("is_available", true);
            dish.setStatus(isAvailable ? "available" : "unavailable");
            
            // 设置默认值
            if (dish.getStock() == null) {
                dish.setStock(100);
            }
            if (dish.getSalesCount() == null) {
                dish.setSalesCount(0);
            }
            if (dish.getSort() == null) {
                dish.setSort(0);
            }

            dish.setCreatedAt(new Date());
            dish.setUpdatedAt(new Date());

            boolean success = this.save(dish);
            if (!success) {
                throw new RuntimeException("保存菜品失败");
            }

            Map<String, Object> result = convertDishToMap(dish);
            return result;
        } catch (Exception e) {
            log.error("创建菜品失败", e);
            throw new RuntimeException("创建菜品失败：" + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> updateDish(Map<String, Object> dishData) {
        try {
            log.info("更新菜品，数据: {}", dishData);

            Long dishId = Long.valueOf(dishData.get("id").toString());
            Dishes dish = this.getById(dishId);
            if (dish == null || dish.getDeletedAt() != null) {
                throw new RuntimeException("菜品不存在");
            }

            // 记录旧的图片URL，用于清理
            String oldImageUrl = dish.getImage();
            String oldImagesJson = dish.getImages() != null ? dish.getImages().toString() : null;

            // 检查名称重复
            String name = (String) dishData.get("name");
            if (StringUtils.hasText(name) && !name.equals(dish.getName())) {
                LambdaQueryWrapper<Dishes> checkWrapper = new LambdaQueryWrapper<>();
                checkWrapper.eq(Dishes::getName, name)
                           .eq(Dishes::getMainWindowId, dish.getMainWindowId())
                           .ne(Dishes::getId, dishId)
                           .isNull(Dishes::getDeletedAt);
                long count = this.count(checkWrapper);
                if (count > 0) {
                    throw new RuntimeException("菜品名称已存在");
                }
                dish.setName(name);
            }

            // 更新字段
            if (dishData.get("category_id") != null) {
                dish.setCategoryId(Long.valueOf(dishData.get("category_id").toString()));
            }
            if (dishData.get("price") != null) {
                dish.setPrice(new BigDecimal(dishData.get("price").toString()));
            }
            if (dishData.get("stock") != null) {
                dish.setStock(Integer.valueOf(dishData.get("stock").toString()));
            }
            if (dishData.get("image") != null) {
                dish.setImage((String) dishData.get("image"));
            }
            if (dishData.get("description") != null) {
                dish.setDescription((String) dishData.get("description"));
            }

            if (dishData.get("taste_tags") != null) {
                dish.setTasteTags((String) dishData.get("taste_tags"));
            }
            if (dishData.get("is_available") != null) {
                Boolean isAvailable = (Boolean) dishData.get("is_available");
                dish.setStatus(isAvailable ? "available" : "unavailable");
            }

            // 更新多张图片
            if (dishData.containsKey("images")) {
                try {
                    String newImagesJson = objectMapper.writeValueAsString(dishData.get("images"));
                    dish.setImages(newImagesJson);
                } catch (Exception e) {
                    log.warn("序列化图片列表失败: {}", e.getMessage());
                }
            }

            dish.setUpdatedAt(new Date());

            boolean success = this.updateById(dish);
            if (!success) {
                throw new RuntimeException("更新菜品失败");
            }

            // 删除旧图片
            deleteAllDishImages(dish);

            Map<String, Object> result = convertDishToMap(dish);
            return result;
        } catch (Exception e) {
            log.error("更新菜品失败", e);
            throw new RuntimeException("更新菜品失败：" + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> deleteDish(Long dishId) {
        try {
            log.info("删除菜品，ID: {}", dishId);

            Dishes dish = this.getById(dishId);
            if (dish == null || dish.getDeletedAt() != null) {
                throw new RuntimeException("菜品不存在");
            }

            // 逻辑删除
            dish.setDeletedAt(new Date());
            boolean success = this.updateById(dish);
            if (!success) {
                throw new RuntimeException("删除菜品失败");
            }

            // 删除所有关联图片
            deleteAllDishImages(dish);

            Map<String, Object> result = new HashMap<>();
            result.put("id", dishId);
            result.put("deleted", true);
            return result;
        } catch (Exception e) {
            log.error("删除菜品失败", e);
            throw new RuntimeException("删除菜品失败：" + e.getMessage());
        }
    }

    @Override
    public Map<String, Object> getDishDetail(Long dishId) {
        try {
            log.info("获取菜品详情，ID: {}", dishId);

            Dishes dish = this.getById(dishId);
            if (dish == null || dish.getDeletedAt() != null) {
                throw new RuntimeException("菜品不存在");
            }

            Map<String, Object> result = convertDishToMap(dish);
            
            // 添加分类信息
            if (dish.getCategoryId() != null) {
                DishCategories category = dishCategoriesMapper.selectById(dish.getCategoryId());
                if (category != null) {
                    result.put("category_name", category.getName());
                }
            }

            return result;
        } catch (Exception e) {
            log.error("获取菜品详情失败", e);
            throw new RuntimeException("获取菜品详情失败：" + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> updateDishStatus(Long dishId, Boolean isAvailable) {
        try {
            log.info("更新菜品状态，ID: {}, 状态: {}", dishId, isAvailable);

            Dishes dish = this.getById(dishId);
            if (dish == null || dish.getDeletedAt() != null) {
                throw new RuntimeException("菜品不存在");
            }

            dish.setStatus(isAvailable ? "available" : "unavailable");
            dish.setUpdatedAt(new Date());

            boolean success = this.updateById(dish);
            if (!success) {
                throw new RuntimeException("更新菜品状态失败");
            }

            Map<String, Object> result = convertDishToMap(dish);
            return result;
        } catch (Exception e) {
            log.error("更新菜品状态失败", e);
            throw new RuntimeException("更新菜品状态失败：" + e.getMessage());
        }
    }

    @Override
    public Map<String, Object> getDishStatistics(Long dishId) {
        try {
            log.info("获取菜品统计，ID: {}", dishId);

            Dishes dish = this.getById(dishId);
            if (dish == null || dish.getDeletedAt() != null) {
                throw new RuntimeException("菜品不存在");
            }

            // TODO: 这里应该从订单表等相关表计算真实数据，现在返回模拟数据
            Map<String, Object> stats = new HashMap<>();
            stats.put("total_sales", dish.getSalesCount() != null ? dish.getSalesCount() : 0);
            stats.put("total_revenue", dish.getSalesCount() != null && dish.getPrice() != null 
                ? dish.getSalesCount() * dish.getPrice().doubleValue() : 0.0);
            stats.put("avg_rating", 4.5); // 模拟评分
            stats.put("review_count", 28); // 模拟评价数量

            return stats;
        } catch (Exception e) {
            log.error("获取菜品统计失败", e);
            throw new RuntimeException("获取菜品统计失败：" + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> batchUpdateDishes(List<Map<String, Object>> dishes) {
        try {
            log.info("批量更新菜品，数量: {}", dishes.size());

            int successCount = 0;
            List<String> errors = new ArrayList<>();

            for (Map<String, Object> dishData : dishes) {
                try {
                    updateDish(dishData);
                    successCount++;
                } catch (Exception e) {
                    errors.add("菜品ID " + dishData.get("id") + ": " + e.getMessage());
                }
            }

            Map<String, Object> result = new HashMap<>();
            result.put("total", dishes.size());
            result.put("success", successCount);
            result.put("failed", dishes.size() - successCount);
            if (!errors.isEmpty()) {
                result.put("errors", errors);
            }

            return result;
        } catch (Exception e) {
            log.error("批量更新菜品失败", e);
            throw new RuntimeException("批量更新菜品失败：" + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> batchDeleteDishes(List<Long> dishIds) {
        try {
            log.info("批量删除菜品，IDs: {}", dishIds);

            int successCount = 0;
            List<String> errors = new ArrayList<>();

            for (Long dishId : dishIds) {
                try {
                    deleteDish(dishId);
                    successCount++;
                } catch (Exception e) {
                    errors.add("菜品ID " + dishId + ": " + e.getMessage());
                }
            }

            Map<String, Object> result = new HashMap<>();
            result.put("total", dishIds.size());
            result.put("success", successCount);
            result.put("failed", dishIds.size() - successCount);
            if (!errors.isEmpty()) {
                result.put("errors", errors);
            }

            return result;
        } catch (Exception e) {
            log.error("批量删除菜品失败", e);
            throw new RuntimeException("批量删除菜品失败：" + e.getMessage());
        }
    }

    @Override
    public List<Map<String, Object>> getAvailableDishesForMenu(Long windowId) {
        try {
            log.info("获取窗口可用菜品，窗口ID: {}", windowId);

            LambdaQueryWrapper<Dishes> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(Dishes::getMainWindowId, windowId)
                       .eq(Dishes::getStatus, "available")
                       .isNull(Dishes::getDeletedAt)
                       .orderByAsc(Dishes::getSort)
                       .orderByDesc(Dishes::getSalesCount);

            List<Dishes> dishes = this.list(queryWrapper);
            
            return dishes.stream().map(this::convertDishToMap).collect(Collectors.toList());
        } catch (Exception e) {
            log.error("获取窗口可用菜品失败", e);
            throw new RuntimeException("获取窗口可用菜品失败：" + e.getMessage());
        }
    }

    /**
     * 将菜品对象转换为Map格式
     */
    private Map<String, Object> convertDishToMap(Dishes dish) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", dish.getId());
        map.put("name", dish.getName());
        map.put("category_id", dish.getCategoryId());
        map.put("price", dish.getPrice());
        map.put("stock", dish.getStock());
        map.put("image", dish.getImage());
        map.put("description", dish.getDescription());

        map.put("taste_tags", dish.getTasteTags());
        map.put("is_available", "available".equals(dish.getStatus()));
        map.put("status", dish.getStatus());
        map.put("sales_count", dish.getSalesCount());
        map.put("sort", dish.getSort());
        map.put("created_at", dish.getCreatedAt());
        map.put("updated_at", dish.getUpdatedAt());
        return map;
    }

    /**
     * 删除菜品的所有关联图片
     */
    private void deleteAllDishImages(Dishes dish) {
        try {
            // 删除主图
            if (StringUtils.hasText(dish.getImage())) {
                deleteOldImage(dish.getImage());
            }

            // 删除图片列表中的图片
            Object imagesObj = dish.getImages();
            if (imagesObj != null && StringUtils.hasText(imagesObj.toString())) {
                try {
                    String imagesJson = imagesObj.toString();
                    List<String> imageUrls = objectMapper.readValue(imagesJson, new TypeReference<List<String>>() {});
                    for (String imageUrl : imageUrls) {
                        if (StringUtils.hasText(imageUrl)) {
                            deleteOldImage(imageUrl);
                        }
                    }
                } catch (Exception e) {
                    log.warn("解析图片列表失败: {}", e.getMessage());
                }
            }
        } catch (Exception e) {
            log.error("删除菜品图片失败", e);
            // 不抛出异常，避免影响主要的删除功能
        }
    }

    /**
     * 删除旧图片文件
     */
    private void deleteOldImage(String imageUrl) {
        try {
            if (!StringUtils.hasText(imageUrl)) {
                return;
            }

            String objectName = imageUploadUtil.extractObjectNameFromUrl(imageUrl);
            if (objectName != null) {
                boolean deleted = fileStorageService.deleteFile(objectName);
                if (deleted) {
                    log.info("成功删除旧图片: {}", objectName);
                } else {
                    log.warn("删除旧图片失败: {}", objectName);
                }
            } else {
                log.warn("无法从URL提取object name: {}", imageUrl);
            }
        } catch (Exception e) {
            log.error("删除旧图片异常: {}", imageUrl, e);
            // 不抛出异常，避免影响主要功能
        }
    }
} 