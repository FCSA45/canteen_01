package com.example.demo01.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.entity.menu.MenuTemplates;
import com.example.demo01.mapper.MenuTemplateMapper;
import com.example.demo01.service.MenuTemplateService;
import com.result.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 菜单模板服务实现类
 */
@Service
@Slf4j
public class MenuTemplateServiceImpl extends ServiceImpl<MenuTemplateMapper, MenuTemplates> implements MenuTemplateService {

    @Autowired
    private MenuTemplateMapper menuTemplateMapper;

    @Override
    public Result<?> getMenuTemplates() {
        try {
            List<MenuTemplates> templates = this.list(new QueryWrapper<MenuTemplates>()
                    .orderByDesc("created_at"));
            return Result.success(templates);
        } catch (Exception e) {
            log.error("获取菜单模板列表失败", e);
            return Result.error("获取菜单模板列表失败");
        }
    }

    @Override
    public Result<?> getMenuTemplate(Long id) {
        try {
            MenuTemplates template = this.getById(id);
            if (template == null) {
                return Result.error("菜单模板不存在");
            }
            return Result.success(template);
        } catch (Exception e) {
            log.error("获取菜单模板详情失败", e);
            return Result.error("获取菜单模板详情失败");
        }
    }

    @Override
    public Result<?> createMenuTemplate(Map<String, Object> data) {
        try {
            MenuTemplates template = new MenuTemplates();
            template.setName((String) data.get("name"));
            template.setDescription((String) data.get("description"));
            template.setMealType((String) data.get("mealType"));
            template.setDishes((String) data.get("dishes"));
            
            Boolean isDefault = (Boolean) data.get("isDefault");
            template.setIsDefault(isDefault != null ? isDefault : false);
            
            template.setUsageCount(0);
            template.setCreatedAt(new Date());
            template.setUpdatedAt(new Date());
            
            // 如果设置为默认模板，先取消其他默认模板
            if (template.getIsDefault()) {
                this.update(new UpdateWrapper<MenuTemplates>()
                        .eq("meal_type", template.getMealType())
                        .eq("is_default", true)
                        .set("is_default", false));
            }
            
            boolean success = this.save(template);
            if (success) {
                return Result.success(template, "菜单模板创建成功");
            } else {
                return Result.error("菜单模板创建失败");
            }
        } catch (Exception e) {
            log.error("创建菜单模板失败", e);
            return Result.error("创建菜单模板失败: " + e.getMessage());
        }
    }

    @Override
    public Result<?> updateMenuTemplate(Long id, Map<String, Object> data) {
        try {
            MenuTemplates template = this.getById(id);
            if (template == null) {
                return Result.error("菜单模板不存在");
            }
            
            if (data.containsKey("name")) {
                template.setName((String) data.get("name"));
            }
            if (data.containsKey("description")) {
                template.setDescription((String) data.get("description"));
            }
            if (data.containsKey("mealType")) {
                template.setMealType((String) data.get("mealType"));
            }
            if (data.containsKey("dishes")) {
                template.setDishes((String) data.get("dishes"));
            }
            if (data.containsKey("isDefault")) {
                Boolean isDefault = (Boolean) data.get("isDefault");
                template.setIsDefault(isDefault);
                
                // 如果设置为默认模板，先取消其他默认模板
                if (isDefault) {
                    this.update(new UpdateWrapper<MenuTemplates>()
                            .eq("meal_type", template.getMealType())
                            .ne("id", id)
                            .eq("is_default", true)
                            .set("is_default", false));
                }
            }
            
            template.setUpdatedAt(new Date());
            
            boolean success = this.updateById(template);
            if (success) {
                return Result.success(template, "菜单模板更新成功");
            } else {
                return Result.error("菜单模板更新失败");
            }
        } catch (Exception e) {
            log.error("更新菜单模板失败", e);
            return Result.error("更新菜单模板失败: " + e.getMessage());
        }
    }

    @Override
    public Result<?> deleteMenuTemplate(Long id) {
        try {
            MenuTemplates template = this.getById(id);
            if (template == null) {
                return Result.error("菜单模板不存在");
            }
            
            boolean success = this.removeById(id);
            if (success) {
                return Result.success("菜单模板删除成功");
            } else {
                return Result.error("菜单模板删除失败");
            }
        } catch (Exception e) {
            log.error("删除菜单模板失败", e);
            return Result.error("删除菜单模板失败: " + e.getMessage());
        }
    }

    @Override
    public Result<?> getTemplatesByMealType(String mealType) {
        try {
            List<MenuTemplates> templates = menuTemplateMapper.selectByMealType(mealType);
            return Result.success(templates);
        } catch (Exception e) {
            log.error("根据餐次类型获取模板失败", e);
            return Result.error("根据餐次类型获取模板失败");
        }
    }
} 