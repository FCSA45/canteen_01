package com.example.demo02.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalTime;
import java.util.Date;

/**
 * 餐厅实体类
 */
@Data
@TableName("restaurants")
public class Restaurant {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 餐厅名称
     */
    private String name;
    
    /**
     * 餐厅位置
     */
    private String location;
    
    /**
     * 楼层数
     */
    private Integer floors;
    
    /**
     * 餐厅描述
     */
    private String description;
    
    /**
     * 餐厅图片(多张图片的JSON)
     */
    private Object images;
    
    /**
     * 餐厅主图片URL (对应数据库字段image_url)
     */
    private String imageUrl;
    
    /**
     * 营业时间描述(JSON格式，对应数据库字段business_hours)
     */
    private Object businessHours;
    
    /**
     * 开始营业时间
     */
    private LocalTime openTime;
    
    /**
     * 结束营业时间
     */
    private LocalTime closeTime;
    
    /**
     * 容纳人数
     */
    private Integer capacity;
    
    /**
     * 联系电话
     */
    private String phone;
    
    /**
     * 负责人ID
     */
    private Long managerId;
    
    /**
     * 负责人姓名
     */
    private String managerName;
    
    /**
     * 状态(open:营业中, closed:暂停营业, renovation:装修中)
     */
    private String status;
    
    /**
     * 排序值
     */
    private Integer sort;
    
    /**
     * 软删除时间
     */
    private Date deletedAt;
    
    /**
     * 创建时间
     */
    private Date createdAt;
    
    /**
     * 更新时间
     */
    private Date updatedAt;
} 