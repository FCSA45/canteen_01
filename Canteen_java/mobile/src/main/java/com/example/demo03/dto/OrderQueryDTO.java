package com.example.demo03.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 订单查询DTO
 * 用于封装订单查询的参数
 */
@Data
public class OrderQueryDTO {

    /**
     * 页码
     */
    private Integer page = 1;

    /**
     * 每页数量
     */
    private Integer limit = 20;

    /**
     * 搜索关键词(订单号/用户手机号)
     */
    private String keyword;

    /**
     * 订单状态
     */
    private String status;

    /**
     * 支付状态
     */
    private String paymentStatus;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 窗口ID
     */
    private Long windowId;

    /**
     * 餐厅ID
     */
    private Long restaurantId;

    /**
     * 开始日期
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate dateStart;

    /**
     * 结束日期
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate dateEnd;

    /**
     * 最低金额
     */
    private BigDecimal amountMin;

    /**
     * 最高金额
     */
    private BigDecimal amountMax;

    /**
     * 支付方式
     */
    private String paymentMethod;

    /**
     * 就餐方式
     */
    private String mealType;

    /**
     * 排序字段
     */
    private String sort = "created_at";

    /**
     * 排序方式
     */
    private String order = "desc";
} 