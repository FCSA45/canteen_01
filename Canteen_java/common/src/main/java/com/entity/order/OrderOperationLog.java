package com.entity.order;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 订单操作日志实体类
 * @TableName order_operation_logs
 */
@TableName(value = "order_operation_logs")
@Data
public class OrderOperationLog implements Serializable {
    
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 订单ID
     */
    @TableField("order_id")
    private Long orderId;

    /**
     * 操作员ID
     */
    @TableField("operator_id")
    private Long operatorId;

    /**
     * 操作员类型：admin, window_staff, system
     */
    @TableField("operator_type")
    private String operatorType;

    /**
     * 操作类型：status_update, cancel, refund, note_add, priority_update等
     */
    @TableField("operation_type")
    private String operationType;

    /**
     * 操作描述
     */
    @TableField("operation_desc")
    private String operationDesc;

    /**
     * 操作前的值（JSON格式）
     */
    @TableField("old_value")
    private String oldValue;

    /**
     * 操作后的值（JSON格式）
     */
    @TableField("new_value")
    private String newValue;

    /**
     * 备注说明
     */
    @TableField("remark")
    private String remark;

    /**
     * 操作IP地址
     */
    @TableField("ip_address")
    private String ipAddress;

    /**
     * 用户代理
     */
    @TableField("user_agent")
    private String userAgent;

    /**
     * 创建时间
     */
    @TableField("created_at")
    private LocalDateTime createdAt;
} 