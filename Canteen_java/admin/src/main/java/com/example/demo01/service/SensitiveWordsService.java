package com.example.demo01.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.demo01.pojo.SensitiveWords;

import java.util.List;
import java.util.Map;

/**
 * 敏感词业务服务接口
 * 
 * @author AI Assistant
 * @since 2024-12-19
 */
public interface SensitiveWordsService extends IService<SensitiveWords> {

    // ==================== 基础CRUD操作 ====================

    /**
     * 分页查询敏感词列表
     * @param current 当前页
     * @param size 每页大小
     * @param params 查询参数
     * @return 分页结果
     */
    IPage<SensitiveWords> getSensitiveWordsPage(Integer current, Integer size, Map<String, Object> params);

    /**
     * 根据ID查询敏感词详情
     * @param wordId 敏感词ID
     * @return 敏感词详情
     */
    SensitiveWords getSensitiveWordById(Long wordId);

    /**
     * 创建敏感词
     * @param sensitiveWord 敏感词对象
     * @param createdBy 创建人ID
     * @return 是否成功
     */
    Boolean createSensitiveWord(SensitiveWords sensitiveWord, Long createdBy);

    /**
     * 更新敏感词
     * @param wordId 敏感词ID
     * @param sensitiveWord 敏感词对象
     * @return 是否成功
     */
    Boolean updateSensitiveWord(Long wordId, SensitiveWords sensitiveWord);

    /**
     * 删除敏感词
     * @param wordId 敏感词ID
     * @return 是否成功
     */
    Boolean deleteSensitiveWord(Long wordId);

    /**
     * 批量删除敏感词
     * @param wordIds 敏感词ID列表
     * @return 是否成功
     */
    Boolean batchDeleteSensitiveWords(List<Long> wordIds);

    // ==================== 状态管理 ====================

    /**
     * 更新敏感词状态
     * @param wordId 敏感词ID
     * @param status 状态（1-启用，0-禁用）
     * @return 是否成功
     */
    Boolean updateWordStatus(Long wordId, Integer status);

    /**
     * 批量更新敏感词状态
     * @param wordIds 敏感词ID列表
     * @param status 状态
     * @return 是否成功
     */
    Boolean batchUpdateWordStatus(List<Long> wordIds, Integer status);

    // ==================== 敏感词检测与过滤 ====================

    /**
     * 检测文本中的敏感词
     * @param content 文本内容
     * @return 检测到的敏感词列表
     */
    List<String> detectSensitiveWords(String content);

    /**
     * 过滤文本中的敏感词
     * @param content 原文本
     * @return 过滤后的文本
     */
    String filterSensitiveWords(String content);

    /**
     * 检查文本是否包含敏感词
     * @param content 文本内容
     * @return 是否包含敏感词
     */
    Boolean containsSensitiveWords(String content);

    /**
     * 获取敏感词过滤结果
     * @param content 原文本
     * @return 过滤结果（包含过滤后文本和检测到的敏感词）
     */
    Map<String, Object> getFilterResult(String content);

    // ==================== 批量导入功能 ====================

    /**
     * 批量导入敏感词
     * @param sensitiveWords 敏感词列表
     * @param createdBy 创建人ID
     * @return 导入结果
     */
    Map<String, Object> batchImportSensitiveWords(List<SensitiveWords> sensitiveWords, Long createdBy);

    /**
     * 从文本内容批量导入敏感词
     * @param content 文本内容（每行一个敏感词）
     * @param type 类型
     * @param severity 严重程度
     * @param action 处理方式
     * @param createdBy 创建人ID
     * @return 导入结果
     */
    Map<String, Object> importFromText(String content, String type, Integer severity, String action, Long createdBy);

    /**
     * 解析Excel文件内容并导入
     * @param excelData Excel数据
     * @param createdBy 创建人ID
     * @return 导入结果
     */
    Map<String, Object> importFromExcel(List<Map<String, Object>> excelData, Long createdBy);

    // ==================== 查询与搜索 ====================

    /**
     * 根据类型查询敏感词
     * @param type 类型
     * @param status 状态
     * @return 敏感词列表
     */
    List<SensitiveWords> getSensitiveWordsByType(String type, Integer status);

    /**
     * 搜索敏感词
     * @param keyword 关键词
     * @param limit 限制数量
     * @return 敏感词列表
     */
    List<SensitiveWords> searchSensitiveWords(String keyword, Integer limit);

    /**
     * 查找相似敏感词
     * @param word 词汇
     * @param limit 限制数量
     * @return 相似敏感词列表
     */
    List<SensitiveWords> findSimilarWords(String word, Integer limit);

    /**
     * 获取启用的敏感词列表
     * @return 启用的敏感词列表
     */
    List<SensitiveWords> getEnabledSensitiveWords();

    // ==================== 统计分析 ====================

    /**
     * 获取敏感词统计信息
     * @param params 查询参数
     * @return 统计数据
     */
    Map<String, Object> getSensitiveWordStatistics(Map<String, Object> params);

    /**
     * 获取敏感词概览统计
     * @return 概览统计
     */
    Map<String, Object> getWordOverviewStats();

    /**
     * 按类型统计敏感词数量
     * @return 类型统计
     */
    Map<String, Long> getWordCountByType();

    /**
     * 按严重程度统计敏感词数量
     * @return 严重程度统计
     */
    Map<String, Long> getWordCountBySeverity();

    /**
     * 获取今日新增敏感词数量
     * @return 今日新增数量
     */
    Long getTodayAddedCount();

    // ==================== 数据验证 ====================

    /**
     * 检查敏感词是否已存在
     * @param word 词汇
     * @param excludeId 排除的ID（用于更新检查）
     * @return 是否存在
     */
    Boolean checkWordExists(String word, Long excludeId);

    /**
     * 验证敏感词数据
     * @param sensitiveWord 敏感词对象
     * @return 验证结果
     */
    Map<String, Object> validateSensitiveWord(SensitiveWords sensitiveWord);

    /**
     * 验证批量导入数据
     * @param sensitiveWords 敏感词列表
     * @return 验证结果
     */
    Map<String, Object> validateBatchImport(List<SensitiveWords> sensitiveWords);

    // ==================== 缓存管理 ====================

    /**
     * 刷新敏感词缓存
     * @return 是否成功
     */
    Boolean refreshSensitiveWordsCache();

    /**
     * 预热敏感词缓存
     * @return 是否成功
     */
    Boolean warmUpSensitiveWordsCache();

    /**
     * 清除敏感词缓存
     * @return 是否成功
     */
    Boolean clearSensitiveWordsCache();
} 