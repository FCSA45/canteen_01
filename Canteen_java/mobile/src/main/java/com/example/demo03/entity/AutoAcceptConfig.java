package com.example.demo03.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 自动接单配置实体类
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("auto_accept_config")
public class AutoAcceptConfig implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 窗口ID
     */
    @TableField("window_id")
    private Long windowId;

    /**
     * 是否启用自动接单 0-禁用 1-启用
     */
    @TableField("enabled")
    private Boolean enabled;

    /**
     * 默认预计制作时间（分钟）
     */
    @TableField("default_estimated_time")
    private Integer defaultEstimatedTime;

    /**
     * 自动接单延迟时间（秒）
     */
    @TableField("auto_accept_delay")
    private Integer autoAcceptDelay;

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

    public AutoAcceptConfig() {
        // 设置默认值
        this.enabled = false;
        this.defaultEstimatedTime = 15;
        this.autoAcceptDelay = 30;
    }

    public AutoAcceptConfig(Long windowId) {
        this();
        this.windowId = windowId;
    }

    /**
     * 构造函数，用于创建完整配置
     */
    public AutoAcceptConfig(Long windowId, Boolean enabled, Integer defaultEstimatedTime, Integer autoAcceptDelay) {
        this.windowId = windowId;
        this.enabled = enabled != null ? enabled : false;
        this.defaultEstimatedTime = defaultEstimatedTime != null ? defaultEstimatedTime : 15;
        this.autoAcceptDelay = autoAcceptDelay != null ? autoAcceptDelay : 30;
    }

    /**
     * 验证配置参数有效性
     */
    public boolean isValid() {
        return windowId != null && windowId > 0 
               && defaultEstimatedTime != null && defaultEstimatedTime >= 5 && defaultEstimatedTime <= 120
               && autoAcceptDelay != null && autoAcceptDelay >= 5 && autoAcceptDelay <= 300;
    }

    /**
     * 转换为描述字符串
     */
    @Override
    public String toString() {
        return String.format("AutoAcceptConfig{windowId=%d, enabled=%s, defaultTime=%dmin, delay=%dsec}", 
                           windowId, enabled, defaultEstimatedTime, autoAcceptDelay);
    }
} 