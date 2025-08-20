package com.example.demo01.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 字典项数据传输对象
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "字典项")
public class DictionaryItemDTO {
    
    @Schema(description = "字典项值")
    private String value;
    
    @Schema(description = "字典项标签")
    private String label;
    
    @Schema(description = "字典项标签类型，用于前端展示样式")
    private String tagType;
    
    public DictionaryItemDTO(String value, String label) {
        this.value = value;
        this.label = label;
        this.tagType = "";
    }
} 