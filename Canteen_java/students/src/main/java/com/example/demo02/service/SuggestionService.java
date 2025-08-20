package com.example.demo02.service;

import com.result.Result;
import com.dto.suggestion.SuggestionSubmitDTO;
import com.dto.suggestion.SuggestionQueryDTO;
import com.entity.suggestion.Suggestion;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

/**
 * 学生端建议反馈服务接口
 */
public interface SuggestionService {
    
    /**
     * 提交建议
     * @param userId 用户ID
     * @param submitDTO 提交建议数据
     * @return 提交结果和建议对象
     */
    Result<Suggestion> submitSuggestion(Long userId, SuggestionSubmitDTO submitDTO);
    
    /**
     * 上传建议图片
     * @param file 图片文件
     * @param userId 用户ID
     * @return 图片URL
     */
    Result<String> uploadImage(MultipartFile file, Long userId);
    
    /**
     * 获取建议列表
     * @param queryDTO 查询条件
     * @return 分页建议列表
     */
    Result<Map<String, Object>> getSuggestions(SuggestionQueryDTO queryDTO);
    
    /**
     * 获取建议详情
     * @param suggestionId 建议ID
     * @param userId 用户ID（用于权限验证）
     * @return 建议详情
     */
    Result<Suggestion> getSuggestionDetail(Long suggestionId, Long userId);
    
    /**
     * 获取建议分类
     * @return 建议分类列表
     */
    Result<List<Map<String, Object>>> getSuggestionCategories();
    

    
    /**
     * 删除建议（仅限用户删除自己未被处理的建议）
     * @param suggestionId 建议ID
     * @param userId 用户ID
     * @return 删除结果
     */
    Result<String> deleteSuggestion(Long suggestionId, Long userId);
} 