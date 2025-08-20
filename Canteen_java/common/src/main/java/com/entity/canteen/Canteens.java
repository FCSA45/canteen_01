package com.entity.canteen;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 食堂表
 * @TableName canteens
 */
@TableName(value ="canteens")
@Data
public class Canteens {
    /**
     * 
     */
    @TableId(type = IdType.AUTO)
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
     * 负责人用户ID（关联admin_users表）
     */
    private Long managerId;

    /**
     * 负责人姓名
     */
    private String managerName;

    /**
     * 负责人电话
     */
    private String managerPhone;

    /**
     * 食堂图片
     */
    private Object images;

    /**
     * 营业时间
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
     * 软删除时间
     */
    private Date deletedAt;

    /**
     * 
     */
    private Date createdAt;

    /**
     * 
     */
    private Date updatedAt;
} 