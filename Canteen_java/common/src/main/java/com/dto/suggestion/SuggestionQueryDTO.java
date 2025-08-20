package com.dto.suggestion;

import lombok.Data;

/**
 * 查询建议数据传输对象
 * 
 * @author AI Assistant
 * @since 2025-01-27
 */
@Data
public class SuggestionQueryDTO {
    
    /**
     * 用户ID（可选，用于查询指定用户的建议）
     */
    private Long userId;
    
    /**
     * 建议类型（可选）
     */
    private String type;
    
    /**
     * 建议状态（可选）
     */
    private String status;
    
    /**
     * 关联餐厅ID（可选）
     */
    private Long restaurantId;
    
    /**
     * 优先级（可选）
     */
    private Integer priority;
    
    /**
     * 搜索关键字（可选，模糊匹配标题和内容）
     */
    private String keyword;
    
    /**
     * 页码（默认为1）
     */
    private Integer page = 1;
    
    /**
     * 每页大小（默认为20）
     */
    private Integer size = 20;
    
    /**
     * 排序字段（可选，默认按创建时间降序）
     */
    private String orderBy = "created_at";
    
    /**
     * 排序方向（可选，asc/desc，默认desc）
     */
    private String orderDirection = "desc";
    
    /**
     * 开始时间（可选，格式：yyyy-MM-dd HH:mm:ss）
     */
    private String startTime;
    
    /**
     * 结束时间（可选，格式：yyyy-MM-dd HH:mm:ss）
     */
    private String endTime;
} 