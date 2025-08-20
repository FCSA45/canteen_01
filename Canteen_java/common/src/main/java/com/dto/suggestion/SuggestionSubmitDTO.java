package com.dto.suggestion;

import lombok.Data;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;

/**
 * 提交建议数据传输对象
 * 
 * @author AI Assistant
 * @since 2025-01-27
 */
@Data
public class SuggestionSubmitDTO {
    
    /**
     * 建议类型：service-服务，food-菜品，environment-环境，facility-设施，other-其他
     */
    @NotBlank(message = "建议类型不能为空")
    private String type;
    
    /**
     * 建议标题
     */
    @NotBlank(message = "建议标题不能为空")
    @Size(max = 200, message = "建议标题长度不能超过200字符")
    private String title;
    
    /**
     * 建议内容
     */
    @NotBlank(message = "建议内容不能为空")
    @Size(max = 1000, message = "建议内容长度不能超过1000字符")
    private String content;
    
    /**
     * 联系方式（可选）
     */
    @Size(max = 100, message = "联系方式长度不能超过100字符")
    private String contactInfo;
    
    /**
     * 关联餐厅ID（可选）
     */
    private Long restaurantId;
    
    /**
     * 图片列表（可选）
     */
    private List<String> images;
    
    /**
     * 优先级：1-低，2-中，3-高（可选，默认为2）
     */
    private Integer priority;
    
    /**
     * 标签列表（可选）
     */
    private List<String> tags;
} 