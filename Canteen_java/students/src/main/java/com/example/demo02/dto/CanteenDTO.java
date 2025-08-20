package com.example.demo02.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 食堂数据传输对象
 */
@Data
public class CanteenDTO {
    
    /**
     * 食堂ID
     */
    private Long id;
    
    /**
     * 食堂名称
     */
    private String name;
    
    /**
     * 食堂编码
     */
    private String code;
    
    /**
     * 食堂描述
     */
    private String description;
    
    /**
     * 食堂地址
     */
    private String address;
    
    /**
     * 纬度
     */
    private BigDecimal latitude;
    
    /**
     * 经度
     */
    private BigDecimal longitude;
    
    /**
     * 联系电话
     */
    private String phone;
    
    /**
     * 负责人姓名
     */
    private String managerName;
    
    /**
     * 负责人电话
     */
    private String managerPhone;
    
    /**
     * 食堂图片列表
     */
    private List<String> images;
    
    /**
     * 营业时间信息
     */
    private Object businessHours;
    
    /**
     * 楼层数
     */
    private Integer floorCount;
    
    /**
     * 容纳人数
     */
    private Integer capacity;
    
    /**
     * 评分
     */
    private BigDecimal rating;
    
    /**
     * 评分人数
     */
    private Integer ratingCount;
    
    /**
     * 状态：open, closed, renovation
     */
    private String status;
    
    /**
     * 排序
     */
    private Integer sort;
    
    /**
     * 创建时间
     */
    private Date createdAt;
    
    /**
     * 更新时间
     */
    private Date updatedAt;
    
    /**
     * 拥挤程度类型（动态字段）
     */
    private String crowdLevelType;
    
    /**
     * 拥挤程度文本（动态字段）
     */
    private String crowdLevelText;
    
    /**
     * 是否营业中（动态字段）
     */
    private Boolean isOpen;
    
    /**
     * 楼层信息列表（关联数据）
     */
    private List<FloorDTO> floors;
    
    /**
     * 楼层信息内部类
     */
    @Data
    public static class FloorDTO {
        private Integer floorNumber;
        private String floorName;
        private List<WindowDTO> windows;
    }
} 