package com.example.demo01.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 员工更新DTO
 * 
 * @author Admin
 * @since 2024-12-19
 */
@Data

@NoArgsConstructor
@AllArgsConstructor
public class StaffUpdateDTO {

    /**
     * 昵称
     */
    private String nickname;

    /**
     * 头像
     */
    private String avatar;

    /**
     * 手机号
     */
    private String phone;

    /**
     * 邮箱
     */
    private String email;

    /**
     * 真实姓名
     */
    private String realName;

    /**
     * 性别（1:男 2:女）
     */
    private Integer gender;

    /**
     * 生日
     */
    private String birthday;

    /**
     * 身份证号
     */
    private String idCard;

    /**
     * 工作班次
     */
    private String workShifts;

    /**
     * 入职日期
     */
    private String hireDate;

    /**
     * 月薪
     */
    private java.math.BigDecimal salary;

    /**
     * 窗口ID
     */
    private Long windowId;

    /**
     * 餐厅ID
     */
    private Long restaurantId;

    /**
     * 职位
     */
    private String position;

    /**
     * 工作状态（1:在职 0:禁用）
     */
    private Integer status;

} 