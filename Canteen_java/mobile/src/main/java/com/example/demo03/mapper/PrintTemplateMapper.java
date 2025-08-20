package com.example.demo03.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.demo03.entity.PrintTemplate;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;
import java.util.Map;

/**
 * 打印模板数据访问层接口
 */
@Mapper
public interface PrintTemplateMapper extends BaseMapper<PrintTemplate> {
    
    /**
     * 根据类型查询启用的模板列表
     * @param type 模板类型
     * @return 模板列表
     */
    @Select("SELECT * FROM print_templates WHERE type = #{type} AND is_enabled = 1 AND deleted_at IS NULL ORDER BY sort ASC, id ASC")
    List<PrintTemplate> findByType(@Param("type") String type);
    
    /**
     * 根据餐厅ID查询模板列表
     * @param restaurantId 餐厅ID
     * @return 模板列表
     */
    @Select("SELECT * FROM print_templates WHERE (restaurant_id = #{restaurantId} OR restaurant_id IS NULL) AND is_enabled = 1 AND deleted_at IS NULL ORDER BY sort ASC, id ASC")
    List<PrintTemplate> findByRestaurantId(@Param("restaurantId") Long restaurantId);
    
    /**
     * 根据窗口ID查询模板列表
     * @param windowId 窗口ID
     * @return 模板列表
     */
    @Select("SELECT * FROM print_templates WHERE (window_id = #{windowId} OR window_id IS NULL) AND is_enabled = 1 AND deleted_at IS NULL ORDER BY sort ASC, id ASC")
    List<PrintTemplate> findByWindowId(@Param("windowId") Long windowId);
    
    /**
     * 获取默认模板
     * @param type 模板类型
     * @return 默认模板
     */
    @Select("SELECT * FROM print_templates WHERE type = #{type} AND is_default = 1 AND is_enabled = 1 AND deleted_at IS NULL LIMIT 1")
    PrintTemplate findDefaultByType(@Param("type") String type);
    
    /**
     * 清除指定类型的所有默认标记
     * @param type 模板类型
     * @return 影响行数
     */
    @Update("UPDATE print_templates SET is_default = 0 WHERE type = #{type} AND deleted_at IS NULL")
    int clearDefaultByType(@Param("type") String type);
    
    /**
     * 设置默认模板
     * @param id 模板ID
     * @return 影响行数
     */
    @Update("UPDATE print_templates SET is_default = 1, updated_at = NOW() WHERE id = #{id}")
    int setAsDefault(@Param("id") Long id);
    
    /**
     * 更新模板状态
     * @param id 模板ID
     * @param isEnabled 是否启用
     * @return 影响行数
     */
    @Update("UPDATE print_templates SET is_enabled = #{isEnabled}, updated_at = NOW() WHERE id = #{id}")
    int updateStatus(@Param("id") Long id, @Param("isEnabled") Boolean isEnabled);
    
    /**
     * 检查模板名称是否重复
     * @param name 模板名称
     * @param excludeId 排除的模板ID
     * @return 数量
     */
    @Select("SELECT COUNT(*) FROM print_templates WHERE name = #{name} AND deleted_at IS NULL AND (#{excludeId} IS NULL OR id != #{excludeId})")
    int countByName(@Param("name") String name, @Param("excludeId") Long excludeId);
    
    // ============= XML文件中定义的方法 =============
    
    /**
     * 查询模板列表（带筛选条件）
     * @param type 模板类型
     * @param restaurantId 餐厅ID
     * @param windowId 窗口ID
     * @param isEnabled 是否启用
     * @param keyword 关键词
     * @return 模板列表
     */
    List<Map<String, Object>> selectTemplateList(@Param("type") String type,
                                                 @Param("restaurantId") Long restaurantId,
                                                 @Param("windowId") Long windowId,
                                                 @Param("isEnabled") Boolean isEnabled,
                                                 @Param("keyword") String keyword);
    
    /**
     * 查询模板详情（包含使用统计）
     * @param templateId 模板ID
     * @return 模板详情
     */
    Map<String, Object> selectTemplateDetail(@Param("templateId") Long templateId);
    
    /**
     * 获取模板使用统计
     * @param templateId 模板ID
     * @param dateStart 开始日期
     * @param dateEnd 结束日期
     * @return 使用统计
     */
    Map<String, Object> selectTemplateUsageStats(@Param("templateId") Long templateId,
                                                 @Param("dateStart") String dateStart,
                                                 @Param("dateEnd") String dateEnd);
    
    /**
     * 复制模板
     * @param sourceId 源模板ID
     * @param newName 新模板名称
     * @return 影响行数
     */
    int copyTemplate(@Param("sourceId") Long sourceId, @Param("newName") String newName);
    
    /**
     * 批量更新模板状态
     * @param templateIds 模板ID列表
     * @param isEnabled 是否启用
     * @return 影响行数
     */
    int batchUpdateStatus(@Param("templateIds") List<Long> templateIds, @Param("isEnabled") Boolean isEnabled);
} 