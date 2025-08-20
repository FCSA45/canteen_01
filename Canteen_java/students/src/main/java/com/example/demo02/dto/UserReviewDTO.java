package com.example.demo02.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 用户评价DTO
 */
@Data
public class UserReviewDTO {
    
    /**
     * 评价ID
     */
    private Long id;
    
    /**
     * 用户ID
     */
    private Long userId;
    
    /**
     * 菜品ID
     */
    private Long dishId;
    
    /**
     * 菜品名称
     */
    private String dishName;
    
    /**
     * 菜品图片
     */
    private String dishImage;
    
    /**
     * 餐厅ID
     */
    private Long canteenId;
    
    /**
     * 餐厅名称
     */
    private String canteenName;
    
    /**
     * 窗口ID
     */
    private Long windowId;
    
    /**
     * 窗口名称
     */
    private String windowName;
    
    /**
     * 评分 (1-5星)
     */
    private BigDecimal rating;
    
    /**
     * 评价内容
     */
    private String content;
    
    /**
     * 评价图片
     */
    private List<String> images;
    
    /**
     * 点赞数
     */
    private Integer likeCount;
    
    /**
     * 是否已点赞
     */
    private Boolean liked;
    
    /**
     * 状态 (published-已发布, hidden-已隐藏, deleted-已删除)
     */
    private String status;
    
    /**
     * 管理员回复
     */
    private String adminReply;
    
    /**
     * 回复时间
     */
    private LocalDateTime replyTime;
    
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
    
    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
} 