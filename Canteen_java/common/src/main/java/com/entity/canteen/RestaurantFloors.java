package com.entity.canteen;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/**
 * 楼层表
 * @TableName restaurant_floors
 */
@TableName(value ="restaurant_floors")
@Data
public class RestaurantFloors {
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
     * 楼层名称
     */
    private String name;

    /**
     * 楼层级别
     */
    private Integer level;

    /**
     * 楼层描述
     */
    private String description;

    /**
     * 容纳人数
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
     * 创建时间
     */
    private Date createdAt;

    /**
     * 更新时间
     */
    private Date updatedAt;

    /**
     * 删除时间
     */
    private Date deletedAt;
} 