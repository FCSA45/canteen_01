package com.example.demo01.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.demo01.mapper.SensitiveWordsMapper;
import com.example.demo01.pojo.SensitiveWords;
import com.example.demo01.service.SensitiveWordsService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * 敏感词业务服务实现类
 * 
 * @author AI Assistant
 * @since 2024-12-19
 */
@Slf4j
@Service
public class SensitiveWordsServiceImpl extends ServiceImpl<SensitiveWordsMapper, SensitiveWords> 
        implements SensitiveWordsService {

    @Autowired
    private SensitiveWordsMapper sensitiveWordsMapper;

    // 敏感词缓存（实际项目中应使用Redis）
    private Map<String, SensitiveWords> sensitiveWordsCache = new HashMap<>();
    private Set<String> enabledWordsCache = new HashSet<>();
    private long lastCacheUpdate = 0;
    private static final long CACHE_EXPIRE_TIME = 5 * 60 * 1000; // 5分钟缓存

    // ==================== 基础CRUD操作 ====================

    @Override
    public IPage<SensitiveWords> getSensitiveWordsPage(Integer current, Integer size, Map<String, Object> params) {
        log.info("分页查询敏感词列表，current: {}, size: {}, params: {}", current, size, params);
        try {
            Page<SensitiveWords> page = new Page<>(current, size);
            return sensitiveWordsMapper.selectSensitiveWordsPage(page, params);
        } catch (Exception e) {
            log.error("分页查询敏感词列表失败", e);
            throw new RuntimeException("查询敏感词列表失败");
        }
    }

    @Override
    public SensitiveWords getSensitiveWordById(Long wordId) {
        log.info("根据ID查询敏感词详情，wordId: {}", wordId);
        try {
            return sensitiveWordsMapper.selectById(wordId);
        } catch (Exception e) {
            log.error("查询敏感词详情失败", e);
            throw new RuntimeException("查询敏感词详情失败");
        }
    }

    @Override
    @Transactional
    public Boolean createSensitiveWord(SensitiveWords sensitiveWord, Long createdBy) {
        log.info("创建敏感词，word: {}, createdBy: {}", sensitiveWord.getWord(), createdBy);
        try {
            // 检查敏感词是否已存在
            if (checkWordExists(sensitiveWord.getWord(), null)) {
                throw new RuntimeException("敏感词已存在");
            }

            // 设置创建信息
            sensitiveWord.setCreatedBy(createdBy);
            sensitiveWord.setCreatedAt(LocalDateTime.now());
            sensitiveWord.setUpdatedAt(LocalDateTime.now());

            // 设置默认值
            if (sensitiveWord.getType() == null) {
                sensitiveWord.setType("general");
            }
            if (sensitiveWord.getSeverity() == null) {
                sensitiveWord.setSeverity(1);
            }
            if (sensitiveWord.getAction() == null) {
                sensitiveWord.setAction("replace");
            }
            if (sensitiveWord.getReplacement() == null) {
                sensitiveWord.setReplacement("***");
            }
            if (sensitiveWord.getStatus() == null) {
                sensitiveWord.setStatus(1);
            }

            int result = sensitiveWordsMapper.insert(sensitiveWord);
            
            // 刷新缓存
            if (result > 0) {
                refreshSensitiveWordsCache();
                log.info("敏感词创建成功，ID: {}", sensitiveWord.getId());
                return true;
            }
            return false;
        } catch (Exception e) {
            log.error("创建敏感词失败", e);
            throw new RuntimeException("创建敏感词失败：" + e.getMessage());
        }
    }

    @Override
    @Transactional
    public Boolean updateSensitiveWord(Long wordId, SensitiveWords sensitiveWord) {
        log.info("更新敏感词，wordId: {}", wordId);
        try {
            // 检查敏感词是否存在
            SensitiveWords existingWord = sensitiveWordsMapper.selectById(wordId);
            if (existingWord == null) {
                throw new RuntimeException("敏感词不存在");
            }

            // 检查词汇是否重复（排除自己）
            if (!existingWord.getWord().equals(sensitiveWord.getWord()) && 
                checkWordExists(sensitiveWord.getWord(), wordId)) {
                throw new RuntimeException("敏感词已存在");
            }

            // 更新字段
            sensitiveWord.setId(wordId);
            sensitiveWord.setUpdatedAt(LocalDateTime.now());

            int result = sensitiveWordsMapper.updateById(sensitiveWord);
            
            // 刷新缓存
            if (result > 0) {
                refreshSensitiveWordsCache();
                log.info("敏感词更新成功，ID: {}", wordId);
                return true;
            }
            return false;
        } catch (Exception e) {
            log.error("更新敏感词失败", e);
            throw new RuntimeException("更新敏感词失败：" + e.getMessage());
        }
    }

    @Override
    @Transactional
    public Boolean deleteSensitiveWord(Long wordId) {
        log.info("删除敏感词，wordId: {}", wordId);
        try {
            int result = sensitiveWordsMapper.deleteById(wordId);
            
            // 刷新缓存
            if (result > 0) {
                refreshSensitiveWordsCache();
                log.info("敏感词删除成功，ID: {}", wordId);
                return true;
            }
            return false;
        } catch (Exception e) {
            log.error("删除敏感词失败", e);
            throw new RuntimeException("删除敏感词失败");
        }
    }

    @Override
    @Transactional
    public Boolean batchDeleteSensitiveWords(List<Long> wordIds) {
        log.info("批量删除敏感词，wordIds: {}", wordIds);
        try {
            if (wordIds == null || wordIds.isEmpty()) {
                return false;
            }

            Integer result = sensitiveWordsMapper.batchDeleteByIds(wordIds);
            
            // 刷新缓存
            if (result > 0) {
                refreshSensitiveWordsCache();
                log.info("批量删除敏感词成功，删除数量: {}", result);
                return true;
            }
            return false;
        } catch (Exception e) {
            log.error("批量删除敏感词失败", e);
            throw new RuntimeException("批量删除敏感词失败");
        }
    }

    // ==================== 状态管理 ====================

    @Override
    @Transactional
    public Boolean updateWordStatus(Long wordId, Integer status) {
        log.info("更新敏感词状态，wordId: {}, status: {}", wordId, status);
        try {
            List<Long> wordIds = Arrays.asList(wordId);
            Integer result = sensitiveWordsMapper.batchUpdateStatus(wordIds, status, LocalDateTime.now());
            
            // 刷新缓存
            if (result > 0) {
                refreshSensitiveWordsCache();
                log.info("敏感词状态更新成功，ID: {}", wordId);
                return true;
            }
            return false;
        } catch (Exception e) {
            log.error("更新敏感词状态失败", e);
            throw new RuntimeException("更新敏感词状态失败");
        }
    }

    @Override
    @Transactional
    public Boolean batchUpdateWordStatus(List<Long> wordIds, Integer status) {
        log.info("批量更新敏感词状态，wordIds: {}, status: {}", wordIds, status);
        try {
            if (wordIds == null || wordIds.isEmpty()) {
                return false;
            }

            Integer result = sensitiveWordsMapper.batchUpdateStatus(wordIds, status, LocalDateTime.now());
            
            // 刷新缓存
            if (result > 0) {
                refreshSensitiveWordsCache();
                log.info("批量更新敏感词状态成功，更新数量: {}", result);
                return true;
            }
            return false;
        } catch (Exception e) {
            log.error("批量更新敏感词状态失败", e);
            throw new RuntimeException("批量更新敏感词状态失败");
        }
    }

    // ==================== 敏感词检测与过滤 ====================

    @Override
    public List<String> detectSensitiveWords(String content) {
        if (!StringUtils.hasText(content)) {
            return new ArrayList<>();
        }

        log.debug("检测文本中的敏感词，content length: {}", content.length());
        try {
            ensureCacheUpdated();
            
            List<String> detectedWords = new ArrayList<>();
            String lowerContent = content.toLowerCase();
            
            for (String word : enabledWordsCache) {
                if (lowerContent.contains(word.toLowerCase())) {
                    detectedWords.add(word);
                }
            }
            
            log.debug("检测到敏感词数量: {}", detectedWords.size());
            return detectedWords;
        } catch (Exception e) {
            log.error("检测敏感词失败", e);
            return new ArrayList<>();
        }
    }

    @Override
    public String filterSensitiveWords(String content) {
        if (!StringUtils.hasText(content)) {
            return content;
        }

        log.debug("过滤文本中的敏感词，content length: {}", content.length());
        try {
            ensureCacheUpdated();
            
            String filteredContent = content;
            
            for (Map.Entry<String, SensitiveWords> entry : sensitiveWordsCache.entrySet()) {
                SensitiveWords word = entry.getValue();
                if (word.isEnabled()) {
                    String pattern = Pattern.quote(word.getWord());
                    String replacement = word.getReplacement() != null ? word.getReplacement() : "***";
                    filteredContent = filteredContent.replaceAll("(?i)" + pattern, replacement);
                }
            }
            
            log.debug("敏感词过滤完成");
            return filteredContent;
        } catch (Exception e) {
            log.error("过滤敏感词失败", e);
            return content;
        }
    }

    @Override
    public Boolean containsSensitiveWords(String content) {
        if (!StringUtils.hasText(content)) {
            return false;
        }

        try {
            List<String> detectedWords = detectSensitiveWords(content);
            return !detectedWords.isEmpty();
        } catch (Exception e) {
            log.error("检查敏感词失败", e);
            return false;
        }
    }

    @Override
    public Map<String, Object> getFilterResult(String content) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            List<String> detectedWords = detectSensitiveWords(content);
            String filteredContent = filterSensitiveWords(content);
            
            result.put("originalContent", content);
            result.put("filteredContent", filteredContent);
            result.put("detectedWords", detectedWords);
            result.put("hasSensitiveWords", !detectedWords.isEmpty());
            result.put("wordCount", detectedWords.size());
            
        } catch (Exception e) {
            log.error("获取过滤结果失败", e);
            result.put("error", "处理失败：" + e.getMessage());
        }
        
        return result;
    }

    // ==================== 批量导入功能 ====================

    @Override
    @Transactional
    public Map<String, Object> batchImportSensitiveWords(List<SensitiveWords> sensitiveWords, Long createdBy) {
        log.info("批量导入敏感词，数量: {}, createdBy: {}", sensitiveWords.size(), createdBy);
        
        Map<String, Object> result = new HashMap<>();
        int successCount = 0;
        int skipCount = 0;
        List<String> errors = new ArrayList<>();
        
        try {
            for (SensitiveWords word : sensitiveWords) {
                try {
                    // 检查是否已存在
                    if (checkWordExists(word.getWord(), null)) {
                        skipCount++;
                        continue;
                    }
                    
                    // 设置默认值
                    word.setCreatedBy(createdBy);
                    word.setCreatedAt(LocalDateTime.now());
                    word.setUpdatedAt(LocalDateTime.now());
                    
                    if (word.getType() == null) word.setType("general");
                    if (word.getSeverity() == null) word.setSeverity(1);
                    if (word.getAction() == null) word.setAction("replace");
                    if (word.getReplacement() == null) word.setReplacement("***");
                    if (word.getStatus() == null) word.setStatus(1);
                    
                    int insertResult = sensitiveWordsMapper.insert(word);
                    if (insertResult > 0) {
                        successCount++;
                    }
                } catch (Exception e) {
                    errors.add("词汇 '" + word.getWord() + "' 导入失败：" + e.getMessage());
                }
            }
            
            // 刷新缓存
            if (successCount > 0) {
                refreshSensitiveWordsCache();
            }
            
            result.put("totalCount", sensitiveWords.size());
            result.put("successCount", successCount);
            result.put("skipCount", skipCount);
            result.put("errorCount", errors.size());
            result.put("errors", errors);
            
            log.info("批量导入敏感词完成，成功: {}, 跳过: {}, 错误: {}", successCount, skipCount, errors.size());
            
        } catch (Exception e) {
            log.error("批量导入敏感词失败", e);
            result.put("error", "批量导入失败：" + e.getMessage());
        }
        
        return result;
    }

    @Override
    @Transactional
    public Map<String, Object> importFromText(String content, String type, Integer severity, String action, Long createdBy) {
        log.info("从文本导入敏感词，createdBy: {}", createdBy);
        
        try {
            if (!StringUtils.hasText(content)) {
                throw new RuntimeException("导入内容不能为空");
            }
            
            String[] lines = content.split("\\r?\\n");
            List<SensitiveWords> sensitiveWords = new ArrayList<>();
            
            for (String line : lines) {
                String word = line.trim();
                if (StringUtils.hasText(word)) {
                    SensitiveWords sensitiveWord = SensitiveWords.createSensitiveWord(
                        word, type, severity, action, "***", createdBy);
                    sensitiveWords.add(sensitiveWord);
                }
            }
            
            return batchImportSensitiveWords(sensitiveWords, createdBy);
        } catch (Exception e) {
            log.error("从文本导入敏感词失败", e);
            Map<String, Object> result = new HashMap<>();
            result.put("error", "导入失败：" + e.getMessage());
            return result;
        }
    }

    @Override
    @Transactional
    public Map<String, Object> importFromExcel(List<Map<String, Object>> excelData, Long createdBy) {
        log.info("从Excel导入敏感词，数据行数: {}, createdBy: {}", excelData.size(), createdBy);
        
        try {
            List<SensitiveWords> sensitiveWords = new ArrayList<>();
            
            for (Map<String, Object> row : excelData) {
                String word = (String) row.get("word");
                String type = (String) row.getOrDefault("type", "general");
                Integer severity = (Integer) row.getOrDefault("severity", 1);
                String action = (String) row.getOrDefault("action", "replace");
                String replacement = (String) row.getOrDefault("replacement", "***");
                
                if (StringUtils.hasText(word)) {
                    SensitiveWords sensitiveWord = SensitiveWords.createSensitiveWord(
                        word, type, severity, action, replacement, createdBy);
                    sensitiveWords.add(sensitiveWord);
                }
            }
            
            return batchImportSensitiveWords(sensitiveWords, createdBy);
        } catch (Exception e) {
            log.error("从Excel导入敏感词失败", e);
            Map<String, Object> result = new HashMap<>();
            result.put("error", "导入失败：" + e.getMessage());
            return result;
        }
    }

    // ==================== 查询与搜索 ====================

    @Override
    public List<SensitiveWords> getSensitiveWordsByType(String type, Integer status) {
        log.info("根据类型查询敏感词，type: {}, status: {}", type, status);
        try {
            return sensitiveWordsMapper.selectByType(type, status);
        } catch (Exception e) {
            log.error("根据类型查询敏感词失败", e);
            return new ArrayList<>();
        }
    }

    @Override
    public List<SensitiveWords> searchSensitiveWords(String keyword, Integer limit) {
        log.info("搜索敏感词，keyword: {}, limit: {}", keyword, limit);
        try {
            return sensitiveWordsMapper.searchByKeyword(keyword, limit);
        } catch (Exception e) {
            log.error("搜索敏感词失败", e);
            return new ArrayList<>();
        }
    }

    @Override
    public List<SensitiveWords> findSimilarWords(String word, Integer limit) {
        log.info("查找相似敏感词，word: {}, limit: {}", word, limit);
        try {
            return sensitiveWordsMapper.findSimilarWords(word, limit);
        } catch (Exception e) {
            log.error("查找相似敏感词失败", e);
            return new ArrayList<>();
        }
    }

    @Override
    public List<SensitiveWords> getEnabledSensitiveWords() {
        log.info("获取启用的敏感词列表");
        try {
            return sensitiveWordsMapper.selectEnabledWords();
        } catch (Exception e) {
            log.error("获取启用的敏感词列表失败", e);
            return new ArrayList<>();
        }
    }

    // ==================== 统计分析 ====================

    @Override
    public Map<String, Object> getSensitiveWordStatistics(Map<String, Object> params) {
        log.info("获取敏感词统计信息，params: {}", params);
        try {
            return sensitiveWordsMapper.selectStatistics(params);
        } catch (Exception e) {
            log.error("获取敏感词统计信息失败", e);
            return new HashMap<>();
        }
    }

    @Override
    public Map<String, Object> getWordOverviewStats() {
        log.info("获取敏感词概览统计");
        try {
            Map<String, Long> stats = sensitiveWordsMapper.selectWordStatistics();
            
            Map<String, Object> overview = new HashMap<>();
            overview.put("totalWords", stats.getOrDefault("total", 0L));
            overview.put("activeWords", stats.getOrDefault("active", 0L));
            overview.put("generalWords", stats.getOrDefault("general", 0L));
            overview.put("profanityWords", stats.getOrDefault("profanity", 0L));
            overview.put("spamWords", stats.getOrDefault("spam", 0L));
            overview.put("highSeverity", sensitiveWordsMapper.countBySeverity(3));
            overview.put("todayAdded", getTodayAddedCount());
            
            return overview;
        } catch (Exception e) {
            log.error("获取敏感词概览统计失败", e);
            return new HashMap<>();
        }
    }

    @Override
    public Map<String, Long> getWordCountByType() {
        log.info("按类型统计敏感词数量");
        try {
            Map<String, Long> result = new HashMap<>();
            result.put("general", (long) getSensitiveWordsByType("general", 1).size());
            result.put("profanity", (long) getSensitiveWordsByType("profanity", 1).size());
            result.put("spam", (long) getSensitiveWordsByType("spam", 1).size());
            return result;
        } catch (Exception e) {
            log.error("按类型统计敏感词数量失败", e);
            return new HashMap<>();
        }
    }

    @Override
    public Map<String, Long> getWordCountBySeverity() {
        log.info("按严重程度统计敏感词数量");
        try {
            Map<String, Long> result = new HashMap<>();
            result.put("mild", sensitiveWordsMapper.countBySeverity(1));
            result.put("moderate", sensitiveWordsMapper.countBySeverity(2));
            result.put("severe", sensitiveWordsMapper.countBySeverity(3));
            return result;
        } catch (Exception e) {
            log.error("按严重程度统计敏感词数量失败", e);
            return new HashMap<>();
        }
    }

    @Override
    public Long getTodayAddedCount() {
        log.info("获取今日新增敏感词数量");
        try {
            String today = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
            return sensitiveWordsMapper.countTodayAdded(today);
        } catch (Exception e) {
            log.error("获取今日新增敏感词数量失败", e);
            return 0L;
        }
    }

    // ==================== 数据验证 ====================

    @Override
    public Boolean checkWordExists(String word, Long excludeId) {
        try {
            return sensitiveWordsMapper.checkWordExists(word, excludeId);
        } catch (Exception e) {
            log.error("检查敏感词是否存在失败", e);
            return false;
        }
    }

    @Override
    public Map<String, Object> validateSensitiveWord(SensitiveWords sensitiveWord) {
        Map<String, Object> result = new HashMap<>();
        List<String> errors = new ArrayList<>();
        
        try {
            if (!StringUtils.hasText(sensitiveWord.getWord())) {
                errors.add("敏感词不能为空");
            } else if (sensitiveWord.getWord().length() > 50) {
                errors.add("敏感词长度不能超过50字符");
            }
            
            if (!Arrays.asList("general", "profanity", "spam").contains(sensitiveWord.getType())) {
                errors.add("敏感词类型无效");
            }
            
            if (sensitiveWord.getSeverity() < 1 || sensitiveWord.getSeverity() > 3) {
                errors.add("严重程度必须在1-3之间");
            }
            
            if (!Arrays.asList("replace", "block", "review").contains(sensitiveWord.getAction())) {
                errors.add("处理方式无效");
            }
            
            if ("replace".equals(sensitiveWord.getAction()) && !StringUtils.hasText(sensitiveWord.getReplacement())) {
                errors.add("替换方式必须提供替换文本");
            }
            
            result.put("valid", errors.isEmpty());
            result.put("errors", errors);
            
        } catch (Exception e) {
            log.error("验证敏感词数据失败", e);
            result.put("valid", false);
            result.put("errors", Arrays.asList("验证失败：" + e.getMessage()));
        }
        
        return result;
    }

    @Override
    public Map<String, Object> validateBatchImport(List<SensitiveWords> sensitiveWords) {
        Map<String, Object> result = new HashMap<>();
        List<String> errors = new ArrayList<>();
        int validCount = 0;
        
        try {
            for (int i = 0; i < sensitiveWords.size(); i++) {
                SensitiveWords word = sensitiveWords.get(i);
                Map<String, Object> validResult = validateSensitiveWord(word);
                
                if ((Boolean) validResult.get("valid")) {
                    validCount++;
                } else {
                    List<String> wordErrors = (List<String>) validResult.get("errors");
                    for (String error : wordErrors) {
                        errors.add("第" + (i + 1) + "行：" + error);
                    }
                }
            }
            
            result.put("totalCount", sensitiveWords.size());
            result.put("validCount", validCount);
            result.put("errorCount", errors.size());
            result.put("errors", errors);
            result.put("valid", errors.isEmpty());
            
        } catch (Exception e) {
            log.error("批量验证敏感词数据失败", e);
            result.put("valid", false);
            result.put("errors", Arrays.asList("批量验证失败：" + e.getMessage()));
        }
        
        return result;
    }

    // ==================== 缓存管理 ====================

    @Override
    public Boolean refreshSensitiveWordsCache() {
        log.info("刷新敏感词缓存");
        try {
            List<SensitiveWords> words = getEnabledSensitiveWords();
            
            sensitiveWordsCache.clear();
            enabledWordsCache.clear();
            
            for (SensitiveWords word : words) {
                sensitiveWordsCache.put(word.getWord(), word);
                if (word.isEnabled()) {
                    enabledWordsCache.add(word.getWord());
                }
            }
            
            lastCacheUpdate = System.currentTimeMillis();
            log.info("敏感词缓存刷新成功，缓存数量: {}", enabledWordsCache.size());
            return true;
        } catch (Exception e) {
            log.error("刷新敏感词缓存失败", e);
            return false;
        }
    }

    @Override
    public Boolean warmUpSensitiveWordsCache() {
        log.info("预热敏感词缓存");
        return refreshSensitiveWordsCache();
    }

    @Override
    public Boolean clearSensitiveWordsCache() {
        log.info("清除敏感词缓存");
        try {
            sensitiveWordsCache.clear();
            enabledWordsCache.clear();
            lastCacheUpdate = 0;
            log.info("敏感词缓存清除成功");
            return true;
        } catch (Exception e) {
            log.error("清除敏感词缓存失败", e);
            return false;
        }
    }

    // ==================== 私有辅助方法 ====================

    /**
     * 确保缓存是最新的
     */
    private void ensureCacheUpdated() {
        long currentTime = System.currentTimeMillis();
        if (lastCacheUpdate == 0 || (currentTime - lastCacheUpdate) > CACHE_EXPIRE_TIME || enabledWordsCache.isEmpty()) {
            refreshSensitiveWordsCache();
        }
    }
} 