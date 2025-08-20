package com.example.demo03.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;



/**
 * 窗口更新数据传输对象
 */
@Data
public class WindowUpdateDTO {
    
    /**
     * 窗口名称
     */
    @NotBlank(message = "窗口名称不能为空")
    @Size(max = 100, message = "窗口名称长度不能超过100个字符")
    private String name;
    
    /**
     * 窗口编码
     */
    @Size(max = 20, message = "窗口编码长度不能超过20个字符")
    private String code;
    
    /**
     * 窗口描述
     */
    @Size(max = 500, message = "窗口描述长度不能超过500个字符")
    private String description;
    
    /**
     * 位置描述
     */
    @Size(max = 50, message = "位置描述长度不能超过50个字符")
    private String position;
    
    /**
     * 窗口类型
     */
    @Size(max = 50, message = "窗口类型长度不能超过50个字符")
    private String windowType;
    
    /**
     * 窗口图片URL
     */
    private String image;
    
    /**
     * 营业时间(JSON格式)
     */
    private String businessHours;
    
    /**
     * 联系电话
     */
    @Size(max = 20, message = "联系电话长度不能超过20个字符")
    private String contactPhone;
    
    /**
     * 服务容量
     */
    private Integer capacity;
    
    /**
     * 是否为热门窗口
     */
    private Boolean isPopular;
    
    /**
     * 排序
     */
    private Integer sort;
} 