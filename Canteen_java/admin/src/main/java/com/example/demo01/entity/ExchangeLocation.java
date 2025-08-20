package com.example.demo01.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 兑换地点实体类
 */
@Data
@Accessors(chain = true)
@TableName("exchange_locations")
public class ExchangeLocation implements Serializable {
    
    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 地点名称
     */
    @TableField("name")
    private String name;

    /**
     * 地点编码
     */
    @TableField("code")
    private String code;

    /**
     * 详细地址
     */
    @TableField("address")
    private String address;

    /**
     * 联系人
     */
    @TableField("contact_person")
    private String contactPerson;

    /**
     * 联系电话
     */
    @TableField("contact_phone")
    private String contactPhone;

    /**
     * 工作时间
     */
    @TableField("working_hours")
    private String workingHours;

    /**
     * 地点类型：canteen(食堂), office(办公室), store(商店), other(其他)
     */
    @TableField("location_type")
    private String locationType;

    /**
     * 关联食堂ID（如果是食堂地点）
     */
    @TableField("canteen_id")
    private Long canteenId;

    /**
     * 日处理能力
     */
    @TableField("capacity")
    private Integer capacity;

    /**
     * 经度
     */
    @TableField("longitude")
    private BigDecimal longitude;

    /**
     * 纬度
     */
    @TableField("latitude")
    private BigDecimal latitude;

    /**
     * 地点描述
     */
    @TableField("description")
    private String description;

    /**
     * 领取须知
     */
    @TableField("notice")
    private String notice;

    /**
     * 排序权重
     */
    @TableField("sort")
    private Integer sort;

    /**
     * 状态：active(正常), inactive(暂停), maintenance(维护中)
     */
    @TableField("status")
    private String status;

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
} 