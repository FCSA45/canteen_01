package com.example.demo01.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.demo01.pojo.SensitiveWords;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 敏感词数据访问层
 * 
 * @author AI Assistant
 * @since 2024-12-19
 */
@Mapper
public interface SensitiveWordsMapper extends BaseMapper<SensitiveWords> {

    /**
     * 分页查询敏感词列表
     * @param page 分页参数
     * @param params 查询参数
     * @return 分页结果
     */
    IPage<SensitiveWords> selectSensitiveWordsPage(Page<SensitiveWords> page, @Param("params") Map<String, Object> params);

    /**
     * 根据词汇查询敏感词
     * @param word 词汇
     * @return 敏感词对象
     */
    SensitiveWords selectByWord(@Param("word") String word);

    /**
     * 查询启用的敏感词列表
     * @return 敏感词列表
     */
    List<SensitiveWords> selectEnabledWords();

    /**
     * 根据类型查询敏感词列表
     * @param type 类型
     * @param status 状态
     * @return 敏感词列表
     */
    List<SensitiveWords> selectByType(@Param("type") String type, @Param("status") Integer status);

    /**
     * 批量插入敏感词
     * @param sensitiveWords 敏感词列表
     * @return 影响行数
     */
    Integer batchInsert(@Param("list") List<SensitiveWords> sensitiveWords);

    /**
     * 批量删除敏感词
     * @param ids ID列表
     * @return 影响行数
     */
    Integer batchDeleteByIds(@Param("ids") List<Long> ids);

    /**
     * 批量更新状态
     * @param ids ID列表
     * @param status 状态
     * @param updateTime 更新时间
     * @return 影响行数
     */
    Integer batchUpdateStatus(@Param("ids") List<Long> ids, 
                             @Param("status") Integer status, 
                             @Param("updateTime") LocalDateTime updateTime);

    /**
     * 检查敏感词是否存在
     * @param word 词汇
     * @param excludeId 排除的ID（用于更新时检查）
     * @return 是否存在
     */
    Boolean checkWordExists(@Param("word") String word, @Param("excludeId") Long excludeId);

    /**
     * 统计敏感词数量
     * @param params 查询参数
     * @return 统计信息
     */
    Map<String, Object> selectStatistics(@Param("params") Map<String, Object> params);

    /**
     * 查询敏感词统计信息
     * @return 统计数据
     */
    Map<String, Long> selectWordStatistics();

    /**
     * 根据严重程度查询敏感词数量
     * @param severity 严重程度
     * @return 数量
     */
    Long countBySeverity(@Param("severity") Integer severity);

    /**
     * 查询今日新增敏感词数量
     * @param date 日期
     * @return 数量
     */
    Long countTodayAdded(@Param("date") String date);

    /**
     * 根据关键词搜索敏感词
     * @param keyword 关键词
     * @param limit 限制数量
     * @return 敏感词列表
     */
    List<SensitiveWords> searchByKeyword(@Param("keyword") String keyword, @Param("limit") Integer limit);

    /**
     * 查询相似敏感词
     * @param word 词汇
     * @param limit 限制数量
     * @return 敏感词列表
     */
    List<SensitiveWords> findSimilarWords(@Param("word") String word, @Param("limit") Integer limit);

    /**
     * 更新敏感词使用次数（如果有这个功能）
     * @param wordId 敏感词ID
     * @return 影响行数
     */
    Integer incrementUsageCount(@Param("wordId") Long wordId);

    /**
     * 软删除敏感词
     * @param ids ID列表
     * @param updateTime 更新时间
     * @return 影响行数
     */
    Integer softDeleteByIds(@Param("ids") List<Long> ids, @Param("updateTime") LocalDateTime updateTime);

    /**
     * 恢复软删除的敏感词
     * @param ids ID列表
     * @param updateTime 更新时间
     * @return 影响行数
     */
    Integer restoreByIds(@Param("ids") List<Long> ids, @Param("updateTime") LocalDateTime updateTime);
} 