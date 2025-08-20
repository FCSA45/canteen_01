package com.example.demo03.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 窗口实体类
 * 对应数据库windows表
 */
@Data
@TableName("windows")
public class Window {
    
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    
    /**
     * 餐厅ID
     */
    @TableField("restaurant_id")
    private Long restaurantId;
    
    /**
     * 楼层ID
     */
    @TableField("floor_id")
    private Long floorId;
    
    /**
     * 窗口名称
     */
    @TableField("name")
    private String name;
    
    /**
     * 窗口编码
     */
    @TableField("code")
    private String code;
    
    /**
     * 窗口描述
     */
    @TableField("description")
    private String description;
    
    /**
     * 所在楼层
     */
    @TableField("floor")
    private Integer floor;
    
    /**
     * 位置描述
     */
    @TableField("position")
    private String position;
    
    /**
     * 窗口类型
     */
    @TableField("window_type")
    private String windowType;
    
    /**
     * 窗口图片URL
     */
    @TableField("image")
    private String image;
    
    /**
     * 是否为热门窗口
     */
    @TableField("is_popular")
    private Boolean isPopular;
    
    /**
     * 营业时间(JSON格式)
     */
    @TableField("business_hours")
    private String businessHours;
    
    /**
     * 联系电话
     */
    @TableField("contact_phone")
    private String contactPhone;
    
    /**
     * 负责人窗口员工ID
     */
    @TableField("manager_id")
    private Long managerId;
    
    /**
     * 评分
     */
    @TableField("rating")
    private BigDecimal rating;
    
    /**
     * 评分人数
     */
    @TableField("rating_count")
    private Integer ratingCount;
    
    /**
     * 排队人数
     */
    @TableField("queue_count")
    private Integer queueCount;
    
    /**
     * 平均等待时间(分钟)
     */
    @TableField("avg_wait_time")
    private Integer avgWaitTime;
    
    /**
     * 服务容量
     */
    @TableField("capacity")
    private Integer capacity;
    
    /**
     * 状态：open, closed, maintenance
     */
    @TableField("status")
    private String status;
    
    /**
     * 排序
     */
    @TableField("sort")
    private Integer sort;
    
    /**
     * 软删除时间
     */
    @TableField("deleted_at")
    @TableLogic(value = "NULL", delval = "NOW()")
    private LocalDateTime deletedAt;
    
    /**
     * 创建时间
     */
    @TableField(value = "created_at", fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
    
    /**
     * 更新时间
     */
    @TableField(value = "updated_at", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
    
    // ==================== 前端显示字段 ====================
    
    /**
     * 开始营业时间（前端显示用，不映射到数据库）
     */
    @TableField(exist = false)
    private String openTime;
    
    /**
     * 结束营业时间（前端显示用，不映射到数据库）
     */
    @TableField(exist = false)
    private String closeTime;

    // =============== 兼容性方法 ===============
    
    /**
     * 获取窗口类型
     */
    public String getType() {
        return this.windowType;
    }
    
    /**
     * 获取营业时间
     */
    public String getOperatingHours() {
        return this.businessHours;
    }
    
    /**
     * 获取当前排队人数
     */
    public Integer getCurrentQueue() {
        return this.queueCount;
    }
} 