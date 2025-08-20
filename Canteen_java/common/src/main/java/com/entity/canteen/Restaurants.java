package com.entity.canteen;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableLogic;
import lombok.Data;

import java.sql.Time;
import java.time.LocalDateTime;

/**
 * 餐厅表（顶级实体）
 * @TableName restaurants
 */
@TableName(value ="restaurants")
@Data
public class Restaurants {
    /**
     * 餐厅ID
     */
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
     * 餐厅图片URL
     */
    private String imageUrl;

    /**
     * 餐厅图片（JSON格式，兼容原有字段）
     */
    private Object images;

    /**
     * 开始营业时间
     */
    private Time openTime;

    /**
     * 结束营业时间
     */
    private Time closeTime;

    /**
     * 营业时间（JSON格式，兼容原有字段）
     */
    private Object businessHours;

    /**
     * 容纳人数
     */
    private Integer capacity;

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
     * 状态：open-正常营业, closed-临时关闭, renovation-装修中
     */
    private String status;

    /**
     * 排序
     */
    private Integer sort;

    /**
     * 软删除时间
     */
    @TableLogic(value = "NULL", delval = "NOW()")
    private LocalDateTime deletedAt;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;
} 