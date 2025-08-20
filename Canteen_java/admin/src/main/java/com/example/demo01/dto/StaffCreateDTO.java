package com.example.demo01.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 员工创建DTO
 * 
 * @author Admin
 * @since 2024-12-19
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class StaffCreateDTO {

    /**
     * 用户名（可选，系统会自动生成）
     */
    private String username;

    /**
     * 密码（可选，默认123456）
     */
    private String password;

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
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;

    /**
     * 邮箱
     */
    @Email(message = "邮箱格式不正确")
    private String email;

    /**
     * 工号（可选，系统会自动生成）
     */
    private String staffId;

    /**
     * 真实姓名（必填）
     */
    @NotBlank(message = "真实姓名不能为空")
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
     * 窗口ID
     */
    private Long windowId;

    /**
     * 餐厅ID
     */
    private Long restaurantId;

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
     * 职位
     */
    private String position;

    /**
     * 工作状态（1:在职 0:禁用）
     */
    private Integer status;

} 