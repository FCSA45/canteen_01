package com.example.demo02.mapper;

import com.entity.suggestion.Suggestion;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 学生端建议反馈Mapper接口
 */
@Mapper
public interface SuggestionMapper {
    
    /**
     * 插入建议（使用实体类）
     */
    int insertSuggestion(Suggestion suggestion);
    
    /**
     * 插入建议（旧版本兼容）
     */
    int insertSuggestion(@Param("userId") Long userId,
                        @Param("type") String type,
                        @Param("title") String title,
                        @Param("content") String content,
                        @Param("isPublic") Boolean isPublic);
    
    /**
     * 根据查询条件获取建议列表
     */
    List<Suggestion> getSuggestionsByQuery(@Param("params") Map<String, Object> params);
    
    /**
     * 根据查询条件统计建议数量
     */
    Long countSuggestionsByQuery(@Param("params") Map<String, Object> params);
    
    /**
     * 根据ID获取建议详情（返回实体类）
     */
    Suggestion getSuggestionDetailById(@Param("id") Long id);
    
    /**
     * 根据ID获取建议（返回实体类）
     */
    Suggestion getSuggestionById(@Param("id") Long id);
    
    /**
     * 获取用户建议统计
     */

    
    /**
     * 根据ID删除建议
     */
    int deleteSuggestionById(@Param("id") Long id);
    
    // ==================== 以下为旧版本兼容方法 ====================
    
    /**
     * 创建建议/反馈（旧版本兼容）
     */
    int createSuggestion(@Param("userId") Long userId,
                        @Param("type") String type,
                        @Param("title") String title,
                        @Param("content") String content,
                        @Param("contactInfo") String contactInfo,
                        @Param("anonymous") Boolean anonymous);
    
    /**
     * 分页查询用户建议（旧版本）
     */
    List<Map<String, Object>> getUserSuggestions(@Param("userId") Long userId,
                                                @Param("status") String status,
                                                @Param("offset") Integer offset,
                                                @Param("size") Integer size);
    
    /**
     * 统计用户建议总数（旧版本）
     */
    Long countUserSuggestions(@Param("userId") Long userId, @Param("status") String status);
    
    /**
     * 分页查询公开建议（旧版本）
     */
    List<Map<String, Object>> getPublicSuggestions(@Param("type") String type,
                                                  @Param("status") String status,
                                                  @Param("offset") Integer offset,
                                                  @Param("size") Integer size);
    
    /**
     * 统计公开建议总数（旧版本）
     */
    Long countPublicSuggestions(@Param("type") String type, @Param("status") String status);
    
    /**
     * 根据ID获取建议详情（旧版本）
     */
    Map<String, Object> getSuggestionByIdOld(@Param("id") Long id);
    
    /**
     * 插入建议支持记录
     */
    int insertSuggestionSupport(@Param("suggestionId") Long suggestionId, @Param("userId") Long userId);
    
    /**
     * 检查用户是否已支持建议
     */
    Long checkUserSupport(@Param("suggestionId") Long suggestionId, @Param("userId") Long userId);
    
    /**
     * 获取建议支持统计（旧版本）
     */
    Map<String, Object> getSuggestionStats(@Param("userId") Long userId);
    
    /**
     * 更新建议状态
     */
    int updateSuggestionStatus(@Param("id") Long id, @Param("status") String status);
    
    /**
     * 管理员回复建议
     */
    int replySuggestion(@Param("id") Long id, @Param("adminReply") String adminReply, @Param("adminId") Long adminId);
} 