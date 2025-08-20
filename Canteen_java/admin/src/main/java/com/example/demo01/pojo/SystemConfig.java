package com.example.demo01.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 系统配置实体类
 */
@Data
@TableName("system_configs")
public class SystemConfig {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 配置键
     */
    @TableField("`key`")  // key是关键字，需要转义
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
    private Boolean isPublic;
    
    /**
     * 创建时间
     */
    private LocalDateTime createdAt;
    
    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;
} 