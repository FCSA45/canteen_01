package com.entity.canteen;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;
import java.util.Map;
import java.util.HashMap;

/**
 * 窗口表
 * @TableName windows
 */
@TableName(value ="windows")
@Data
public class Windows {
    /**
     * 
     */
    @TableId(type = IdType.AUTO)
    private Long id;



    /**
     * 餐厅ID
     */
    private Long restaurantId;

    /**
     * 楼层ID
     */
    private Long floorId;

    /**
     * 窗口名称
     */
    private String name;

    /**
     * 窗口编码
     */
    private String code;

    /**
     * 窗口描述
     */
    private String description;

    /**
     * 所在楼层
     */
    private Integer floor;

    /**
     * 位置描述
     */
    private String position;

    /**
     * 窗口类型（自定义）
     */
    private String windowType;

    /**
     * 是否为热门窗口
     */
    private Boolean isPopular;

    /**
     * 窗口图片
     */
    private String image;

    /**
     * 营业时间
     */
    private Object businessHours;

    /**
     * 开始营业时间 (前端字段，不存储到数据库)
     */
    @TableField(exist = false)
    private String openTime;

    /**
     * 结束营业时间 (前端字段，不存储到数据库)
     */
    @TableField(exist = false)
    private String closeTime;

    /**
     * 联系电话
     */
    private String contactPhone;

    /**
     * 负责人窗口员工ID（关联window_staff_users表）
     */
    private Long managerId;

    /**
     * 评分
     */
    private BigDecimal rating;

    /**
     * 评分人数
     */
    private Integer ratingCount;

    /**
     * 排队人数
     */
    private Integer queueCount;

    /**
     * 平均等待时间(分钟)
     */
    private Integer avgWaitTime;

    /**
     * 服务容量
     */
    private Integer capacity;

    /**
     * 状态：open, closed, maintenance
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