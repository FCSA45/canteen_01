package com.example.demo03.dto;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * 提现记录分页查询DTO
 */
@Data
public class WithdrawPageQueryDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 当前页码，默认为1
     */
    private Integer page = 1;

    /**
     * 每页记录数，默认为10
     */
    private Integer pageSize = 10;
    
    /**
     * 提现状态
     */
    private String status;
    
    /**
     * 开始日期
     */
    private LocalDate beginDate;
    
    /**
     * 结束日期
     */
    private LocalDate endDate;
} 