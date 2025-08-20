package com.example.demo01.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 员工查询条件DTO
 * 
 * @author Admin
 * @since 2024-12-19
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class StaffQueryDTO {

    /**
     * 页码，从1开始
     */
    private Integer page = 1;

    /**
     * 每页大小
     */
    private Integer limit = 10;

    /**
     * 搜索关键词（姓名、工号、手机号）
     */
    private String keyword;

    /**
     * 员工状态（0:禁用 1:启用）
     */
    private Integer status;

    /**
     * 窗口ID
     */
    private Long windowId;

    /**
     * 餐厅ID
     */
    private Long restaurantId;

    /**
     * 性别（1:男 2:女）
     */
    private Integer gender;

    /**
     * 邮箱地址（模糊搜索）
     */
    private String email;

    /**
     * 是否导出全部（true:导出全部，false:按条件导出）
     */
    private Boolean exportAll = false;

    /**
     * 最小薪资
     */
    private java.math.BigDecimal minSalary;

    /**
     * 最大薪资
     */
    private java.math.BigDecimal maxSalary;

} 