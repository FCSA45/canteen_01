package com.example.demo02.service.impl;

import com.example.demo02.dto.DishCategoryDTO;
import com.example.demo02.mapper.DishCategoryMapper;
import com.example.demo02.service.DishCategoryService;
import com.entity.dish.DishCategories;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 菜品分类业务服务实现类
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class DishCategoryServiceImpl implements DishCategoryService {

    private final DishCategoryMapper dishCategoryMapper;

    @Override
    public List<DishCategoryDTO> getAllCategories() {
        try {
            List<DishCategories> categories = dishCategoryMapper.selectAvailableCategories();
            return categories.stream()
                    .map(this::convertToDishCategoryDTO)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("获取所有分类失败", e);
            throw new RuntimeException("获取分类列表失败");
        }
    }

    @Override
    public List<DishCategoryDTO> getTopLevelCategories() {
        try {
            List<DishCategories> categories = dishCategoryMapper.selectTopLevelCategories();
            return categories.stream()
                    .map(this::convertToDishCategoryDTO)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("获取顶级分类失败", e);
            throw new RuntimeException("获取顶级分类失败");
        }
    }

    @Override
    public List<DishCategoryDTO> getCategoriesByParent(Long parentId) {
        try {
            List<DishCategories> categories = dishCategoryMapper.selectCategoriesByParentId(parentId);
            return categories.stream()
                    .map(this::convertToDishCategoryDTO)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("获取子分类失败，parentId: {}", parentId, e);
            throw new RuntimeException("获取子分类失败");
        }
    }

    @Override
    public DishCategoryDTO getCategoryDetail(Long categoryId) {
        try {
            DishCategories category = dishCategoryMapper.selectCategoryDetailById(categoryId);
            if (category == null) {
                throw new RuntimeException("分类不存在");
            }
            return convertToDishCategoryDTO(category);
        } catch (Exception e) {
            log.error("获取分类详情失败，categoryId: {}", categoryId, e);
            throw new RuntimeException("获取分类详情失败");
        }
    }

    @Override
    public List<DishCategoryDTO> getCategoriesByLevel(Integer level) {
        try {
            List<DishCategories> categories = dishCategoryMapper.selectCategoriesByLevel(level);
            return categories.stream()
                    .map(this::convertToDishCategoryDTO)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("根据层级获取分类失败，level: {}", level, e);
            throw new RuntimeException("根据层级获取分类失败");
        }
    }

    @Override
    public List<DishCategoryDTO> searchCategories(String keyword) {
        try {
            List<DishCategories> categories = dishCategoryMapper.selectCategoriesByNameLike(keyword);
            return categories.stream()
                    .map(this::convertToDishCategoryDTO)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("搜索分类失败，keyword: {}", keyword, e);
            throw new RuntimeException("搜索分类失败");
        }
    }

    @Override
    public List<DishCategoryDTO> getCategoriesWithDishCount() {
        try {
            List<DishCategories> categories = dishCategoryMapper.selectCategoriesWithDishCount();
            return categories.stream()
                    .map(this::convertToDishCategoryDTO)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("获取分类及菜品数量失败", e);
            throw new RuntimeException("获取分类及菜品数量失败");
        }
    }

    @Override
    public List<DishCategoryDTO> getCategoryTree() {
        try {
            List<DishCategories> categories = dishCategoryMapper.selectCategoryTree();
            return categories.stream()
                    .map(this::convertToDishCategoryDTO)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("获取分类树失败", e);
            throw new RuntimeException("获取分类树失败");
        }
    }

    @Override
    public List<DishCategoryDTO> getAllSubCategories(Long parentId) {
        try {
            List<DishCategories> categories = dishCategoryMapper.selectAllSubCategories(parentId);
            return categories.stream()
                    .map(this::convertToDishCategoryDTO)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("获取所有子分类失败，parentId: {}", parentId, e);
            throw new RuntimeException("获取所有子分类失败");
        }
    }

    @Override
    public DishCategoryDTO getCategoryByCode(String code) {
        try {
            DishCategories category = dishCategoryMapper.selectCategoryByCode(code);
            return category != null ? convertToDishCategoryDTO(category) : null;
        } catch (Exception e) {
            log.error("根据编码获取分类失败，code: {}", code, e);
            throw new RuntimeException("根据编码获取分类失败");
        }
    }

    @Override
    public List<DishCategoryDTO> getCategoryPath(Long categoryId) {
        try {
            List<DishCategories> categories = dishCategoryMapper.selectCategoryPath(categoryId);
            return categories.stream()
                    .map(this::convertToDishCategoryDTO)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("获取分类路径失败，categoryId: {}", categoryId, e);
            throw new RuntimeException("获取分类路径失败");
        }
    }

    @Override
    public List<DishCategoryDTO> getPopularCategories(Integer limit) {
        try {
            List<DishCategories> categories = dishCategoryMapper.selectPopularCategories(limit != null ? limit : 10);
            return categories.stream()
                    .map(this::convertToDishCategoryDTO)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("获取热门分类失败，limit: {}", limit, e);
            throw new RuntimeException("获取热门分类失败");
        }
    }

    @Override
    public Long countDishesByCategory(Long categoryId) {
        try {
            return dishCategoryMapper.countDishesByCategoryId(categoryId);
        } catch (Exception e) {
            log.error("统计分类菜品数量失败，categoryId: {}", categoryId, e);
            throw new RuntimeException("统计分类菜品数量失败");
        }
    }

    @Override
    public Long countDishesInCategoryTree(Long categoryId) {
        try {
            return dishCategoryMapper.countDishesInCategoryTree(categoryId);
        } catch (Exception e) {
            log.error("统计分类树菜品数量失败，categoryId: {}", categoryId, e);
            throw new RuntimeException("统计分类树菜品数量失败");
        }
    }

    @Override
    public Boolean hasSubCategories(Long categoryId) {
        try {
            List<DishCategories> subCategories = dishCategoryMapper.selectCategoriesByParentId(categoryId);
            return !subCategories.isEmpty();
        } catch (Exception e) {
            log.error("检查子分类失败，categoryId: {}", categoryId, e);
            return false;
        }
    }

    @Override
    public Boolean hasDishes(Long categoryId) {
        try {
            Long count = dishCategoryMapper.countDishesByCategoryId(categoryId);
            return count != null && count > 0;
        } catch (Exception e) {
            log.error("检查分类菜品失败，categoryId: {}", categoryId, e);
            return false;
        }
    }

    @Override
    public Integer getCategoryDepth(Long categoryId) {
        try {
            // 通过分类路径计算深度
            List<DishCategories> path = dishCategoryMapper.selectCategoryPath(categoryId);
            return path.size();
        } catch (Exception e) {
            log.error("获取分类深度失败，categoryId: {}", categoryId, e);
            return 0;
        }
    }

    @Override
    public DishCategoryDTO getTopLevelCategory(Long categoryId) {
        try {
            List<DishCategories> path = dishCategoryMapper.selectCategoryPath(categoryId);
            if (!path.isEmpty()) {
                // 路径中的第一个是顶级分类
                return convertToDishCategoryDTO(path.get(0));
            }
            return null;
        } catch (Exception e) {
            log.error("获取顶级分类失败，categoryId: {}", categoryId, e);
            throw new RuntimeException("获取顶级分类失败");
        }
    }

    @Override
    public Boolean isTopLevelCategory(Long categoryId) {
        try {
            DishCategories category = dishCategoryMapper.selectById(categoryId);
            return category != null && (category.getParentId() == null || category.getParentId() == 0);
        } catch (Exception e) {
            log.error("检查是否顶级分类失败，categoryId: {}", categoryId, e);
            return false;
        }
    }

    @Override
    public Integer getSubCategoryCount(Long categoryId) {
        try {
            List<DishCategories> subCategories = dishCategoryMapper.selectCategoriesByParentId(categoryId);
            return subCategories.size();
        } catch (Exception e) {
            log.error("获取子分类数量失败，categoryId: {}", categoryId, e);
            return 0;
        }
    }

    /**
     * 将DishCategories实体转换为DishCategoryDTO
     */
    private DishCategoryDTO convertToDishCategoryDTO(DishCategories category) {
        DishCategoryDTO dto = new DishCategoryDTO();
        dto.setId(category.getId());
        dto.setName(category.getName());

        dto.setDescription(category.getDescription());
        dto.setIcon(category.getIcon());
        dto.setImage(category.getImage());
        dto.setParentId(category.getParentId());

        dto.setSort(category.getSort());

        dto.setCreatedAt(category.getCreatedAt());
        dto.setUpdatedAt(category.getUpdatedAt());
        
        // 设置菜品数量（如果有的话）
        try {
            Long dishCount = dishCategoryMapper.countDishesByCategoryId(category.getId());
            dto.setDishCount(dishCount != null ? dishCount.intValue() : 0);
        } catch (Exception e) {
            dto.setDishCount(0);
        }
        
        return dto;
    }
}