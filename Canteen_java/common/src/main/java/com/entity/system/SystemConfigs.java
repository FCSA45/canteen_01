package com.entity.system;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/**
 * 系统配置表
 * @TableName system_configs
 */
@TableName(value ="system_configs")
@Data
public class SystemConfigs {
    /**
     * 
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 配置键
     */
    private String key;

    /**
     * 配置值
     */
    private String value;

    /**
     * 配置描述
     */
    private String description;

    /**
     * 数据类型：string, number, boolean, json
     */
    private String type;

    /**
     * 配置分类
     */
    private String category;

    /**
     * 是否公开配置
     */
    private Integer isPublic;

    /**
     * 
     */
    private Date createdAt;

    /**
     * 
     */
    private Date updatedAt;
} 