package com.example.demo02.Vo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 食堂详情视图对象
 * 用于前端食堂详情展示
 */
@Data
public class CanteenDetailVO {
    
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
     * 拥挤程度类型：success, warning, danger, info
     */
    private String crowdLevelType;
    
    /**
     * 拥挤程度文本：空闲, 较拥挤, 拥挤, 已打烊
     */
    private String crowdLevelText;
    
    /**
     * 是否营业中
     */
    private Boolean isOpen;
    
    /**
     * 距离用户的距离（米）
     */
    private Double distance;
    
    /**
     * 楼层信息列表
     */
    private List<FloorVO> floors;
    
    /**
     * 公告信息
     */
    private List<AnnouncementVO> announcements;
    
    /**
     * 楼层信息视图对象
     */
    @Data
    public static class FloorVO {
        private Integer floorNumber;
        private String floorName;
        private List<WindowSummaryVO> windows;
    }
    
    /**
     * 窗口摘要视图对象
     */
    @Data
    public static class WindowSummaryVO {
        private Long id;
        private String name;
        private String status;
        private Boolean isOpen;
        private Integer queueCount;
        private Integer dishCount;
    }
    
    /**
     * 公告视图对象
     */
    @Data
    public static class AnnouncementVO {
        private Long id;
        private String title;
        private String content;
        private String type;
        private String publishTime;
    }
} 