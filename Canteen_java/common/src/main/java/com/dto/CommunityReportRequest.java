package com.dto;

import lombok.Data;

/**
 * 社区举报请求数据传输对象
 */
@Data
public class CommunityReportRequest {
    
    /**
     * 举报原因
     */
    private String reason;
    
    /**
     * 举报类型
     */
    private String type;
    
    /**
     * 详细描述（可选）
     */
    private String description;
} 