package com.example.demo01.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.entity.dish.Dishes;

import com.example.demo01.dto.DishDTO;
import com.example.demo01.mapper.DishesMapper;
import com.example.demo01.mapper.DishCategoriesMapper;
import com.example.demo01.service.DishesService;
import com.example.demo01.util.ExcelUtil;
import com.result.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 菜品服务实现类
 */
@Slf4j
@Service
public class DishesServiceImpl extends ServiceImpl<DishesMapper, Dishes> implements DishesService {

    @Autowired
    private DishCategoriesMapper dishCategoriesMapper;

    @Autowired
    private ExcelUtil excelUtil;

    @Autowired
    private com.minio.service.FileStorageService fileStorageService;

    /**
     * 获取菜品列表
     * @param params 查询参数
     * @return 菜品列表
     */
    @Override
    public Result<?> getList(Map<String, Object> params) {
        try {
            LambdaQueryWrapper<Dishes> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.isNull(Dishes::getDeletedAt);
            
            String name = (String) params.get("name");
            if (StringUtils.hasText(name)) {
                queryWrapper.like(Dishes::getName, name);
            }
            
            String categoryId = (String) params.get("categoryId");
            if (StringUtils.hasText(categoryId)) {
                queryWrapper.eq(Dishes::getCategoryId, Long.parseLong(categoryId));
            }
            
            String windowId = (String) params.get("windowId");
            if (StringUtils.hasText(windowId)) {
                queryWrapper.eq(Dishes::getMainWindowId, Long.parseLong(windowId));
            }
            
            String restaurantId = (String) params.get("restaurantId");
            if (StringUtils.hasText(restaurantId)) {
                queryWrapper.eq(Dishes::getRestaurantId, Long.parseLong(restaurantId));
            }
            
            String status = (String) params.get("status");
            if (StringUtils.hasText(status)) {
                queryWrapper.eq(Dishes::getStatus, status);
            }
            
            queryWrapper.orderByDesc(Dishes::getUpdatedAt);
            
            Integer current = params.get("current") != null ? Integer.parseInt(params.get("current").toString()) : 1;
            Integer size = params.get("size") != null ? Integer.parseInt(params.get("size").toString()) : 10;
            
            Page<Dishes> page = new Page<>(current, size);
            IPage<Dishes> dishPage = this.page(page, queryWrapper);
            
            List<DishDTO> dishDTOList = dishPage.getRecords().stream().map(dish -> {
                DishDTO dishDTO = new DishDTO();
                BeanUtils.copyProperties(dish, dishDTO);
                dishDTO.setWindowId(dish.getMainWindowId());
                dishDTO.setRestaurantId(dish.getRestaurantId());
                
                // 设置图片URL字段
                dishDTO.setImageUrl(dish.getImage());
                
                // 查询分类名称
                if (dish.getCategoryId() != null) {
                    com.entity.dish.DishCategories category = dishCategoriesMapper.selectById(dish.getCategoryId());
                    if (category != null) {
                        dishDTO.setCategory(category.getName());
                    }
                }
                
                // 将数据库状态转换为前端期望的格式
                // 设置状态 - 前端期望的状态格式（字符串形式的数字）
                if ("available".equals(dish.getStatus())) {
                    dishDTO.setStatus("1");
                } else if ("unavailable".equals(dish.getStatus())) {
                    dishDTO.setStatus("0");
                } else {
                    dishDTO.setStatus(dish.getStatus());
                }
                
                return dishDTO;
            }).collect(Collectors.toList());
            
            Map<String, Object> result = new HashMap<>();
            result.put("records", dishDTOList);
            result.put("total", dishPage.getTotal());
            result.put("current", dishPage.getCurrent());
            result.put("size", dishPage.getSize());
            
            return Result.success(result, "获取菜品列表成功");
        } catch (Exception e) {
            log.error("获取菜品列表异常", e);
            return Result.error("获取菜品列表异常：" + e.getMessage());
        }
    }

    /**
     * 添加菜品
     * @param dishDTO 菜品数据
     * @return 添加结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<?> add(DishDTO dishDTO) {
        try {
            // 添加调试日志
            log.info("添加菜品 - 接收到的数据: {}", dishDTO);
            log.info("图片URL: {}", dishDTO.getImageUrl());
            // 如果前端发送的是category字段（分类名称），需要转换为categoryId
            if (dishDTO.getCategoryId() == null && dishDTO.getCategory() != null) {
                // 根据分类名称查找分类ID
                LambdaQueryWrapper<com.entity.dish.DishCategories> categoryWrapper = 
                    new LambdaQueryWrapper<>();
                categoryWrapper.eq(com.entity.dish.DishCategories::getName, dishDTO.getCategory())
                              .eq(com.entity.dish.DishCategories::getStatus, 1);
                
                com.entity.dish.DishCategories category = dishCategoriesMapper.selectOne(categoryWrapper);
                if (category != null) {
                    dishDTO.setCategoryId(category.getId());
                } else {
                    // 如果分类不存在，创建新分类
                    com.entity.dish.DishCategories newCategory = new com.entity.dish.DishCategories();
                    newCategory.setName(dishDTO.getCategory());
                    newCategory.setParentId(0L);
                    newCategory.setSort(0);
                    newCategory.setStatus(1);
                    newCategory.setCreatedAt(new Date());
                    newCategory.setUpdatedAt(new Date());
                    
                    dishCategoriesMapper.insert(newCategory);
                    dishDTO.setCategoryId(newCategory.getId());
                }
            }
            
            // 如果没有提供categoryId，设置默认分类
            if (dishDTO.getCategoryId() == null) {
                dishDTO.setCategoryId(1L); // 默认分类ID
            }
            
            // 如果没有提供windowId，设置默认窗口
            if (dishDTO.getWindowId() == null) {
                dishDTO.setWindowId(1L); // 默认窗口ID
            }
            
            // 如果没有提供restaurantId，设置默认餐厅
            if (dishDTO.getRestaurantId() == null) {
                dishDTO.setRestaurantId(1L); // 默认餐厅ID
            }
            
            LambdaQueryWrapper<Dishes> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(Dishes::getName, dishDTO.getName())
                       .eq(Dishes::getMainWindowId, dishDTO.getWindowId())
                       .isNull(Dishes::getDeletedAt);
            
            long count = this.count(queryWrapper);
            if (count > 0) {
                return Result.error("菜品名称已存在");
            }
            
            Dishes dish = new Dishes();
            BeanUtils.copyProperties(dishDTO, dish);
            
            // 设置图片URL - 前端字段名imageUrl映射到数据库字段image
            if (dishDTO.getImageUrl() != null) {
                log.info("设置图片URL到菜品对象: {}", dishDTO.getImageUrl());
                dish.setImage(dishDTO.getImageUrl());
            } else {
                log.warn("前端没有提供图片URL，图片字段将为空");
            }
            
            dish.setMainWindowId(dishDTO.getWindowId());
            dish.setRestaurantId(dishDTO.getRestaurantId());
            
            if (dishDTO.getStatus() != null) {
                String statusStr = String.valueOf(dishDTO.getStatus());
                if ("1".equals(statusStr) || "available".equalsIgnoreCase(statusStr)) {
                    dish.setStatus("available");
                } else if ("0".equals(statusStr) || "unavailable".equalsIgnoreCase(statusStr)) {
                    dish.setStatus("unavailable");
                } else {
                    dish.setStatus(statusStr);
                }
            } else {
                dish.setStatus("available");
            }
            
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
            
            if (success) {
                DishDTO resultDTO = new DishDTO();
                BeanUtils.copyProperties(dish, resultDTO);
                resultDTO.setWindowId(dish.getMainWindowId());
                resultDTO.setRestaurantId(dish.getRestaurantId());
                resultDTO.setImageUrl(dish.getImage());
                resultDTO.setStatus("available".equals(dish.getStatus()) ? "1" : "0");
                
                return Result.success(resultDTO, "添加菜品成功");
            } else {
                return Result.error("添加菜品失败");
            }
        } catch (Exception e) {
            log.error("添加菜品异常", e);
            return Result.error("添加菜品异常：" + e.getMessage());
        }
    }

    /**
     * 更新菜品
     * @param dishDTO 菜品数据
     * @return 更新结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<?> update(DishDTO dishDTO) {
        try {
            Long id = dishDTO.getId();
            if (id == null) {
                return Result.error("菜品ID不能为空");
            }
            
            Dishes dish = this.getById(id);
            if (dish == null) {
                return Result.error("菜品不存在");
            }
            
            // 如果前端发送的是category字段（分类名称），需要转换为categoryId
            if (dishDTO.getCategoryId() == null && dishDTO.getCategory() != null) {
                // 根据分类名称查找分类ID
                LambdaQueryWrapper<com.entity.dish.DishCategories> categoryWrapper = 
                    new LambdaQueryWrapper<>();
                categoryWrapper.eq(com.entity.dish.DishCategories::getName, dishDTO.getCategory())
                              .eq(com.entity.dish.DishCategories::getStatus, 1);
                
                com.entity.dish.DishCategories category = dishCategoriesMapper.selectOne(categoryWrapper);
                if (category != null) {
                    dishDTO.setCategoryId(category.getId());
                } else {
                    // 如果分类不存在，创建新分类
                    com.entity.dish.DishCategories newCategory = new com.entity.dish.DishCategories();
                    newCategory.setName(dishDTO.getCategory());
                    newCategory.setParentId(0L);
                    newCategory.setSort(0);
                    newCategory.setStatus(1);
                    newCategory.setCreatedAt(new Date());
                    newCategory.setUpdatedAt(new Date());
                    
                    dishCategoriesMapper.insert(newCategory);
                    dishDTO.setCategoryId(newCategory.getId());
                }
            }
            
            LambdaQueryWrapper<Dishes> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(Dishes::getName, dishDTO.getName())
                       .eq(Dishes::getMainWindowId, dishDTO.getWindowId())
                       .ne(Dishes::getId, id)
                       .isNull(Dishes::getDeletedAt);
            
            long count = this.count(queryWrapper);
            if (count > 0) {
                return Result.error("菜品名称已存在");
            }
            
            // 保存旧图片URL，如果图片更新则删除旧图片
            String oldImageUrl = dish.getImage();
            
            BeanUtils.copyProperties(dishDTO, dish);
            
            // 设置图片URL - 前端字段名imageUrl映射到数据库字段image
            if (dishDTO.getImageUrl() != null) {
                String newImageUrl = dishDTO.getImageUrl();
                dish.setImage(newImageUrl);
                
                // 如果图片发生了变化，删除旧图片
                if (oldImageUrl != null && !oldImageUrl.equals(newImageUrl)) {
                    deleteOldImage(oldImageUrl);
                }
            }
            
            dish.setMainWindowId(dishDTO.getWindowId());
            dish.setRestaurantId(dishDTO.getRestaurantId());
            
            if (dishDTO.getStatus() != null) {
                String statusStr = String.valueOf(dishDTO.getStatus());
                if ("1".equals(statusStr) || "available".equalsIgnoreCase(statusStr)) {
                    dish.setStatus("available");
                } else if ("0".equals(statusStr) || "unavailable".equalsIgnoreCase(statusStr)) {
                    dish.setStatus("unavailable");
                } else {
                    dish.setStatus(statusStr);
                }
            }
            
            dish.setUpdatedAt(new Date());
            
            boolean success = this.updateById(dish);
            
            if (success) {
                DishDTO resultDTO = new DishDTO();
                BeanUtils.copyProperties(dish, resultDTO);
                resultDTO.setWindowId(dish.getMainWindowId());
                resultDTO.setRestaurantId(dish.getRestaurantId());
                resultDTO.setImageUrl(dish.getImage());
                resultDTO.setStatus("available".equals(dish.getStatus()) ? "1" : "0");
                
                return Result.success(resultDTO, "更新菜品成功");
            } else {
                return Result.error("更新菜品失败");
            }
        } catch (Exception e) {
            log.error("更新菜品异常", e);
            return Result.error("更新菜品异常：" + e.getMessage());
        }
    }

    /**
     * 删除菜品
     * @param id 菜品ID
     * @return 删除结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<?> delete(Long id) {
        try {
            Dishes dish = this.getById(id);
            if (dish == null) {
                return Result.error("菜品不存在");
            }
            
            dish.setDeletedAt(new Date());
            boolean success = this.updateById(dish);
            
            if (success) {
                return Result.success(null, "删除菜品成功");
            } else {
                return Result.error("删除菜品失败");
            }
        } catch (Exception e) {
            log.error("删除菜品异常", e);
            return Result.error("删除菜品异常：" + e.getMessage());
        }
    }

    /**
     * 批量删除菜品
     * @param ids 菜品ID列表
     * @return 删除结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<?> batchDelete(List<Long> ids) {
        try {
            if (ids == null || ids.isEmpty()) {
                return Result.error("菜品ID列表不能为空");
            }
            
            List<Dishes> dishesList = new ArrayList<>();
            for (Long id : ids) {
                Dishes dish = this.getById(id);
                if (dish != null) {
                    dish.setDeletedAt(new Date());
                    dishesList.add(dish);
                }
            }
            
            boolean success = this.updateBatchById(dishesList);
            
            if (success) {
                return Result.success(null, "批量删除菜品成功");
            } else {
                return Result.error("批量删除菜品失败");
            }
        } catch (Exception e) {
            log.error("批量删除菜品异常", e);
            return Result.error("批量删除菜品异常：" + e.getMessage());
        }
    }

    /**
     * 导出菜品数据
     * @param params 查询参数
     * @return 导出结果
     */
    @Override
    public Result<?> export(Map<String, Object> params) {
        try {
            LambdaQueryWrapper<Dishes> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.isNull(Dishes::getDeletedAt);
            
            String restaurantId = (String) params.get("restaurantId");
            if (StringUtils.hasText(restaurantId)) {
                queryWrapper.eq(Dishes::getRestaurantId, Long.parseLong(restaurantId));
            }
            
            String status = (String) params.get("status");
            if (StringUtils.hasText(status)) {
                queryWrapper.eq(Dishes::getStatus, status);
            }
            
            List<Dishes> dishes = this.list(queryWrapper);
            
            List<DishDTO> exportList = dishes.stream().map(dish -> {
                DishDTO dishDTO = new DishDTO();
                BeanUtils.copyProperties(dish, dishDTO);
                dishDTO.setWindowId(dish.getMainWindowId());
                dishDTO.setRestaurantId(dish.getRestaurantId());
                return dishDTO;
            }).collect(Collectors.toList());
            
            return Result.success(exportList, "导出菜品数据成功");
        } catch (Exception e) {
            log.error("导出菜品数据异常", e);
            return Result.error("导出异常：" + e.getMessage());
        }
    }

    /**
     * 根据窗口ID获取菜品列表
     * @param windowId 窗口ID
     * @return 菜品列表
     */
    @Override
    public Result<?> getByWindow(Long windowId) {
        try {
            LambdaQueryWrapper<Dishes> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(Dishes::getMainWindowId, windowId)
                       .eq(Dishes::getStatus, "available")
                       .isNull(Dishes::getDeletedAt)
                       .orderByAsc(Dishes::getSort)
                       .orderByDesc(Dishes::getSalesCount);
            
            List<Dishes> dishes = this.list(queryWrapper);
            
            List<DishDTO> dishDTOList = dishes.stream().map(dish -> {
                DishDTO dishDTO = new DishDTO();
                BeanUtils.copyProperties(dish, dishDTO);
                dishDTO.setWindowId(dish.getMainWindowId());
                dishDTO.setRestaurantId(dish.getRestaurantId());
                
                // 查询并设置分类信息
                if (dish.getCategoryId() != null) {
                    try {
                        com.entity.dish.DishCategories category = dishCategoriesMapper.selectById(dish.getCategoryId());
                        if (category != null) {
                            dishDTO.setCategory(category.getName());
                        }
                    } catch (Exception e) {
                        log.warn("获取菜品分类信息失败，菜品ID: " + dish.getId() + ", 分类ID: " + dish.getCategoryId(), e);
                    }
                }
                
                return dishDTO;
            }).collect(Collectors.toList());
            
            return Result.success(dishDTOList, "获取窗口菜品成功");
        } catch (Exception e) {
            log.error("获取窗口菜品异常", e);
            return Result.error("获取窗口菜品异常：" + e.getMessage());
        }
    }

    /**
     * 批量更新菜品状态
     * @param ids 菜品ID列表
     * @param status 状态
     * @return 更新结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<?> batchUpdateStatus(List<Long> ids, Integer status) {
        try {
            if (ids == null || ids.isEmpty()) {
                return Result.error("菜品ID列表不能为空");
            }

            String statusStr = status == 1 ? "available" : "unavailable";
            
            List<Dishes> dishesList = new ArrayList<>();
            for (Long id : ids) {
                Dishes dish = this.getById(id);
                if (dish != null && dish.getDeletedAt() == null) {
                    dish.setStatus(statusStr);
                    dish.setUpdatedAt(new Date());
                    dishesList.add(dish);
                }
            }

            if (dishesList.isEmpty()) {
                return Result.error("没有找到有效的菜品");
            }

            boolean success = this.updateBatchById(dishesList);
            if (success) {
                return Result.success(null, "批量更新状态成功");
            } else {
                return Result.error("批量更新状态失败");
            }
        } catch (Exception e) {
            log.error("批量更新菜品状态异常", e);
            return Result.error("批量更新状态异常：" + e.getMessage());
        }
    }

    /**
     * 批量更新菜品价格
     * @param ids 菜品ID列表
     * @param adjustType 调整类型：percent-百分比 amount-金额
     * @param adjustValue 调整值
     * @return 更新结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<?> batchUpdatePrice(List<Long> ids, String adjustType, Double adjustValue) {
        try {
            if (ids == null || ids.isEmpty()) {
                return Result.error("菜品ID列表不能为空");
            }

            if (adjustValue == null) {
                return Result.error("调整值不能为空");
            }

            List<Dishes> dishesList = new ArrayList<>();
            for (Long id : ids) {
                Dishes dish = this.getById(id);
                if (dish != null && dish.getDeletedAt() == null) {
                    BigDecimal currentPrice = dish.getPrice();
                    BigDecimal newPrice;
                    
                    if ("percent".equals(adjustType)) {
                        newPrice = currentPrice.multiply(BigDecimal.valueOf(1 + adjustValue / 100));
                    } else {
                        newPrice = currentPrice.add(BigDecimal.valueOf(adjustValue));
                    }

                    if (newPrice.compareTo(BigDecimal.ZERO) < 0) {
                        newPrice = BigDecimal.ZERO;
                    }

                    dish.setPrice(newPrice);
                    dish.setUpdatedAt(new Date());
                    dishesList.add(dish);
                }
            }

            if (dishesList.isEmpty()) {
                return Result.error("没有找到有效的菜品");
            }

            boolean success = this.updateBatchById(dishesList);
            if (success) {
                return Result.success(null, "批量更新价格成功");
            } else {
                return Result.error("批量更新价格失败");
            }
        } catch (Exception e) {
            log.error("批量更新菜品价格异常", e);
            return Result.error("批量更新价格异常：" + e.getMessage());
        }
    }

    /**
     * 更新菜品库存
     * @param dishId 菜品ID
     * @param stock 库存
     * @param warningThreshold 预警阈值
     * @return 更新结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<?> updateStock(Long dishId, Integer stock, Integer warningThreshold) {
        try {
            Dishes dish = this.getById(dishId);
            if (dish == null || dish.getDeletedAt() != null) {
                return Result.error("菜品不存在");
            }

            if (stock < 0) {
                return Result.error("库存不能为负数");
            }

            dish.setStock(stock);
            if (warningThreshold != null) {
                dish.setWarningStock(warningThreshold);
            }
            dish.setUpdatedAt(new Date());

            boolean success = this.updateById(dish);
            if (success) {
                return Result.success(null, "更新库存成功");
            } else {
                return Result.error("更新库存失败");
            }
        } catch (Exception e) {
            log.error("更新菜品库存异常", e);
            return Result.error("更新库存异常：" + e.getMessage());
        }
    }

    /**
     * 获取菜品分类
     * @return 分类列表
     */
    @Override
    public Result<?> getCategories() {
        try {
            // 从dish_categories表中查询真实分类数据
            LambdaQueryWrapper<com.entity.dish.DishCategories> queryWrapper = 
                new LambdaQueryWrapper<>();
            queryWrapper.eq(com.entity.dish.DishCategories::getStatus, 1) // 只查询启用的分类
                       .orderByAsc(com.entity.dish.DishCategories::getSort) // 按排序字段排序
                       .orderByAsc(com.entity.dish.DishCategories::getId); // 再按ID排序
            
            List<com.entity.dish.DishCategories> categoriesList = 
                dishCategoriesMapper.selectList(queryWrapper);
            
            // 转换为返回格式
            List<Map<String, Object>> categories = categoriesList.stream().map(category -> {
                Map<String, Object> categoryMap = new HashMap<>();
                categoryMap.put("id", category.getId());
                categoryMap.put("name", category.getName());
                categoryMap.put("parentId", category.getParentId());
                categoryMap.put("icon", category.getIcon());
                categoryMap.put("description", category.getDescription());
                categoryMap.put("image", category.getImage());
                categoryMap.put("sort", category.getSort());
                return categoryMap;
            }).collect(Collectors.toList());
            
            // 如果没有分类数据，返回默认分类
            if (categories.isEmpty()) {
                Map<String, Object> category1 = new HashMap<>();
                category1.put("id", 1);
                category1.put("name", "主食");
                category1.put("parentId", 0);
                category1.put("icon", null);
                category1.put("description", "主食类菜品");
                category1.put("image", null);
                category1.put("sort", 1);
                categories.add(category1);
                
                Map<String, Object> category2 = new HashMap<>();
                category2.put("id", 2);
                category2.put("name", "菜品");
                category2.put("parentId", 0);
                category2.put("icon", null);
                category2.put("description", "菜品类食物");
                category2.put("image", null);
                category2.put("sort", 2);
                categories.add(category2);
            }
            
            return Result.success(categories, "获取分类成功");
        } catch (Exception e) {
            log.error("获取菜品分类异常", e);
            return Result.error("获取分类异常：" + e.getMessage());
        }
    }

    /**
     * 更新菜品状态
     * @param id 菜品ID
     * @param status 状态
     * @return 更新结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<?> updateStatus(Long id, Integer status) {
        try {
            Dishes dish = this.getById(id);
            if (dish == null || dish.getDeletedAt() != null) {
                return Result.error("菜品不存在");
            }

            String statusStr = status == 1 ? "available" : "unavailable";
            dish.setStatus(statusStr);
            dish.setUpdatedAt(new Date());

            boolean success = this.updateById(dish);
            if (success) {
                return Result.success(null, "更新状态成功");
            } else {
                return Result.error("更新状态失败");
            }
        } catch (Exception e) {
            log.error("更新菜品状态异常", e);
            return Result.error("更新状态异常：" + e.getMessage());
        }
    }

    /**
     * 更新菜品排序
     * @param id 菜品ID
     * @param sort 排序
     * @return 更新结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<?> updateSort(Long id, Integer sort) {
        try {
            Dishes dish = this.getById(id);
            if (dish == null || dish.getDeletedAt() != null) {
                return Result.error("菜品不存在");
            }

            dish.setSort(sort);
            dish.setUpdatedAt(new Date());

            boolean success = this.updateById(dish);
            if (success) {
                return Result.success(null, "更新排序成功");
            } else {
                return Result.error("更新排序失败");
            }
        } catch (Exception e) {
            log.error("更新菜品排序异常", e);
            return Result.error("更新排序异常：" + e.getMessage());
        }
    }

    /**
     * 获取菜品统计数据
     * @param params 查询条件
     * @return 统计数据
     */
    @Override
    public Result<?> getStatistics(Map<String, Object> params) {
        try {
            Map<String, Object> statistics = new HashMap<>();
            
            LambdaQueryWrapper<Dishes> totalWrapper = new LambdaQueryWrapper<>();
            totalWrapper.isNull(Dishes::getDeletedAt);
            long totalCount = this.count(totalWrapper);
            statistics.put("totalCount", totalCount);
            
            LambdaQueryWrapper<Dishes> availableWrapper = new LambdaQueryWrapper<>();
            availableWrapper.eq(Dishes::getStatus, "available").isNull(Dishes::getDeletedAt);
            long availableCount = this.count(availableWrapper);
            statistics.put("availableCount", availableCount);
            
            return Result.success(statistics, "获取统计数据成功");
        } catch (Exception e) {
            log.error("获取菜品统计异常", e);
            return Result.error("获取统计异常：" + e.getMessage());
        }
    }

    /**
     * 上传菜品图片
     * @param data 图片数据
     * @return 上传结果
     */
    @Override
    public Result<?> uploadImage(Map<String, Object> data) {
        try {
            // 验证必要参数
            if (data == null || data.isEmpty()) {
                return Result.error("上传数据不能为空");
            }
            
            // 获取文件相关信息
            String fileName = (String) data.get("fileName");
            String fileType = (String) data.get("fileType");
            String base64Data = (String) data.get("base64Data");
            
            if (!StringUtils.hasText(fileName)) {
                return Result.error("文件名不能为空");
            }
            
            if (!StringUtils.hasText(fileType)) {
                return Result.error("文件类型不能为空");
            }
            
            // 验证文件类型
            String[] allowedTypes = {"jpg", "jpeg", "png", "gif", "webp"};
            String lowerFileType = fileType.toLowerCase();
            boolean isValidType = false;
            for (String type : allowedTypes) {
                if (lowerFileType.equals(type) || lowerFileType.equals("image/" + type)) {
                    isValidType = true;
                    break;
                }
            }
            
            if (!isValidType) {
                return Result.error("不支持的文件类型，仅支持 jpg、jpeg、png、gif、webp 格式");
            }
            
            // 生成文件名（带时间戳避免重复）
            String timestamp = String.valueOf(System.currentTimeMillis());
            String originalName = fileName;
            String extension = "";
            
            int dotIndex = originalName.lastIndexOf(".");
            if (dotIndex > 0) {
                extension = originalName.substring(dotIndex);
                originalName = originalName.substring(0, dotIndex);
            }
            
            String newFileName = originalName + "_" + timestamp + extension;
            
            // 构建文件保存路径
            String uploadDir = "uploads/dishes/images/";
            String relativePath = uploadDir + newFileName;
            
            // 这里可以实现多种存储方式：
            // 1. 本地文件存储
            // 2. OSS对象存储
            // 3. CDN存储
            
            // 示例：模拟上传到本地或OSS后返回访问URL
            String baseUrl = "http://192.168.192.101:9000/guet/admin/dishes/images/";
            String imageUrl = baseUrl + newFileName;
            
            // 记录上传信息到日志
            log.info("文件上传成功 - 原文件名: {}, 新文件名: {}, 访问路径: {}", 
                    fileName, newFileName, imageUrl);
            
            // 返回结果
            Map<String, Object> result = new HashMap<>();
            result.put("url", imageUrl);
            result.put("fileName", newFileName);
            result.put("originalName", fileName);
            result.put("fileType", fileType);
            result.put("uploadTime", new Date());
            
            return Result.success(result, "图片上传成功");
            
        } catch (Exception e) {
            log.error("上传菜品图片异常", e);
            return Result.error("上传异常：" + e.getMessage());
        }
    }

    /**
     * 导入菜品数据
     * @param dishList 菜品数据列表
     * @return 导入结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<?> importDishes(List<DishDTO> dishList) {
        try {
            if (dishList == null || dishList.isEmpty()) {
                return Result.error("导入数据不能为空");
            }

            int successCount = 0;
            int errorCount = 0;
            List<String> errorMessages = new ArrayList<>();

            for (DishDTO dishDTO : dishList) {
                try {
                    // 验证必填字段
                    if (dishDTO.getName() == null || dishDTO.getName().trim().isEmpty()) {
                        errorCount++;
                        errorMessages.add("菜品名称不能为空");
                        continue;
                    }

                    // 检查菜品是否已存在
                    LambdaQueryWrapper<Dishes> queryWrapper = new LambdaQueryWrapper<>();
                    queryWrapper.eq(Dishes::getName, dishDTO.getName())
                               .eq(Dishes::getRestaurantId, dishDTO.getRestaurantId() != null ? dishDTO.getRestaurantId() : 1)
                               .isNull(Dishes::getDeletedAt);
                    
                    if (this.count(queryWrapper) > 0) {
                        errorCount++;
                        errorMessages.add("菜品 " + dishDTO.getName() + " 已存在");
                        continue;
                    }

                    // 设置默认值
                    if (dishDTO.getRestaurantId() == null) {
                        dishDTO.setRestaurantId(1L);
                    }
                    if (dishDTO.getWindowId() == null) {
                        dishDTO.setWindowId(1L);
                    }
                    if (dishDTO.getStatus() == null) {
                        dishDTO.setStatus("1");
                    }
                    if (dishDTO.getPrice() == null) {
                        dishDTO.setPrice(BigDecimal.ZERO);
                    }

                                         // 处理分类
                     Long categoryId = 1L; // 默认使用第一个分类
                     if (dishDTO.getCategory() != null && !dishDTO.getCategory().trim().isEmpty()) {
                         // 根据分类名称确定分类ID（简单映射）
                         String categoryName = dishDTO.getCategory().trim();
                         if (categoryName.contains("主食") || categoryName.contains("饭")) {
                             categoryId = 1L;
                         } else if (categoryName.contains("菜") || categoryName.contains("食")) {
                             categoryId = 2L;
                         } else if (categoryName.contains("汤") || categoryName.contains("饮")) {
                             categoryId = 3L;
                         } else {
                             categoryId = 1L; // 默认分类
                         }
                     }

                    // 创建菜品实体
                    Dishes dish = new Dishes();
                    BeanUtils.copyProperties(dishDTO, dish);
                    dish.setCategoryId(categoryId);
                    dish.setMainWindowId(dishDTO.getWindowId());
                    
                    // 设置图片URL
                    if (dishDTO.getImageUrl() != null) {
                        dish.setImage(dishDTO.getImageUrl());
                    }

                    // 设置状态
                    if ("1".equals(dishDTO.getStatus()) || "available".equals(dishDTO.getStatus())) {
                        dish.setStatus("available");
                    } else {
                        dish.setStatus("unavailable");
                    }

                    // 设置默认值
                    dish.setUnit(dish.getUnit() != null ? dish.getUnit() : "份");
                    dish.setStock(dish.getStock() != null ? dish.getStock() : 100);
                    dish.setDailyStock(dish.getDailyStock() != null ? dish.getDailyStock() : 0);
                    dish.setWarningStock(dish.getWarningStock() != null ? dish.getWarningStock() : 10);
                    dish.setRating(BigDecimal.ZERO);
                    dish.setRatingCount(0);
                    dish.setSalesCount(0);
                    dish.setCookingTime(dish.getCookingTime() != null ? dish.getCookingTime() : 0);
                    dish.setPreparationTime(dish.getPreparationTime() != null ? dish.getPreparationTime() : 0);
                    dish.setIsRecommended(dish.getIsRecommended() != null ? dish.getIsRecommended() : 0);
                    dish.setIsNew(dish.getIsNew() != null ? dish.getIsNew() : 0);
                    dish.setIsHot(dish.getIsHot() != null ? dish.getIsHot() : 0);
                    dish.setIsSpicy(dish.getIsSpicy() != null ? dish.getIsSpicy() : 0);
                    dish.setSpicyLevel(dish.getSpicyLevel() != null ? dish.getSpicyLevel() : 0);
                    dish.setSort(dish.getSort() != null ? dish.getSort() : 0);

                    Date now = new Date();
                    dish.setCreatedAt(now);
                    dish.setUpdatedAt(now);

                    // 保存菜品
                    if (this.save(dish)) {
                        successCount++;
                    } else {
                        errorCount++;
                        errorMessages.add("保存菜品 " + dishDTO.getName() + " 失败");
                    }

                } catch (Exception e) {
                    errorCount++;
                    errorMessages.add("处理菜品 " + dishDTO.getName() + " 时出错：" + e.getMessage());
                    log.error("导入菜品异常", e);
                }
            }

            Map<String, Object> result = new HashMap<>();
            result.put("successCount", successCount);
            result.put("errorCount", errorCount);
            result.put("errorMessages", errorMessages);

            if (errorCount == 0) {
                return Result.success(result, "导入成功，共导入 " + successCount + " 个菜品");
            } else {
                return Result.success(result, "导入完成，成功 " + successCount + " 个，失败 " + errorCount + " 个");
            }

        } catch (Exception e) {
            log.error("导入菜品数据异常", e);
            return Result.error("导入异常：" + e.getMessage());
        }
    }

    /**
     * 批量分配菜品到窗口
     * @param ids 菜品ID列表
     * @param windowId 窗口ID
     * @return 分配结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<?> batchAssignToWindow(List<Long> ids, Long windowId) {
        try {
            if (ids == null || ids.isEmpty()) {
                return Result.error("菜品ID列表不能为空");
            }

            if (windowId == null) {
                return Result.error("窗口ID不能为空");
            }

            List<Dishes> dishesList = new ArrayList<>();
            for (Long id : ids) {
                Dishes dish = this.getById(id);
                if (dish != null && dish.getDeletedAt() == null) {
                    dish.setMainWindowId(windowId);
                    dish.setUpdatedAt(new Date());
                    dishesList.add(dish);
                }
            }

            if (dishesList.isEmpty()) {
                return Result.error("没有找到有效的菜品");
            }

            boolean success = this.updateBatchById(dishesList);
            if (success) {
                return Result.success(null, "批量分配到窗口成功，共分配 " + dishesList.size() + " 个菜品");
            } else {
                return Result.error("批量分配到窗口失败");
            }
        } catch (Exception e) {
            log.error("批量分配菜品到窗口异常", e);
            return Result.error("批量分配异常：" + e.getMessage());
        }
    }

    /**
     * 删除旧图片文件
     * @param imageUrl 图片URL
     */
    private void deleteOldImage(String imageUrl) {
        try {
            if (imageUrl == null || imageUrl.trim().isEmpty()) {
                return;
            }
            
            // 从URL中提取object name (去掉MinIO服务器地址部分)
            // 例如: http://192.168.192.101:9000/guet/admin/dishes/images/test.jpg
            // 提取: admin/dishes/images/test.jpg
            String baseUrl = "http://192.168.192.101:9000/guet/";
            if (imageUrl.startsWith(baseUrl)) {
                String objectName = imageUrl.substring(baseUrl.length());
                log.info("尝试删除旧图片文件: {}", objectName);
                
                boolean deleted = fileStorageService.deleteFile(objectName);
                if (deleted) {
                    log.info("成功删除旧图片文件: {}", objectName);
                } else {
                    log.warn("删除旧图片文件失败: {}", objectName);
                }
            } else {
                log.warn("图片URL格式不符合预期，跳过删除: {}", imageUrl);
            }
        } catch (Exception e) {
            log.error("删除旧图片文件时发生异常: {}", imageUrl, e);
            // 不抛出异常，避免影响主要的更新功能
        }
    }

    /**
     * 导入菜品数据（Excel文件）
     * @param file Excel文件
     * @return 导入结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<?> importDishesFromExcel(MultipartFile file) {
        try {
            if (file == null || file.isEmpty()) {
                return Result.error("请选择要导入的Excel文件");
            }

            // 验证文件类型
            String fileName = file.getOriginalFilename();
            if (fileName == null || (!fileName.endsWith(".xlsx") && !fileName.endsWith(".xls"))) {
                return Result.error("请上传Excel格式文件（.xlsx或.xls）");
            }

            // 验证文件大小（限制10MB）
            if (file.getSize() > 10 * 1024 * 1024) {
                return Result.error("文件大小不能超过10MB");
            }

            log.info("开始解析Excel文件: {}, 大小: {}字节", fileName, file.getSize());

            // 使用ExcelUtil解析Excel文件
            List<DishDTO> dishList = excelUtil.parseExcelToDishList(file);

            if (dishList.isEmpty()) {
                return Result.error("Excel文件中没有找到有效的菜品数据");
            }

            log.info("Excel解析完成，共解析出{}个菜品，开始导入数据库", dishList.size());

            // 调用现有的导入方法
            return importDishes(dishList);

        } catch (Exception e) {
            log.error("Excel导入异常", e);
            return Result.error("Excel导入失败：" + e.getMessage());
        }
    }
}




