package com.entity.user;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.util.Date;
import lombok.Data;

/**
 * 后台管理员用户表
 * @TableName admin_users
 */
@TableName(value ="admin_users")
@Data
public class AdminUsers {
    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 用户名
     */
    private String username;

    /**
     * 密码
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
    private String phone;

    /**
     * 邮箱
     */
    private String email;

    /**
     * 管理员工号
     */
    private String adminId;

    /**
     * 真实姓名
     */
    private String realName;

    /**
     * 性别 1-男 2-女
     */
    private Integer gender;

    /**
     * 生日
     */
    private Date birthday;

    /**
     * 身份证号
     */
    private String idCard;

    /**
     * 所属部门
     */
    private String department;

    /**
     * 职位
     */
    private String position;

    /**
     * 角色：super_admin, admin, operator
     */
    private String role;

    /**
     * 管理权限（JSON格式）
     */
    private String adminPermissions;

    /**
     * 食堂权限（可管理的食堂ID列表，JSON格式）
     */
    private String canteenPermissions;

    /**
     * 状态 1-正常 0-禁用
     */
    private Integer status;

    /**
     * 最后登录时间
     */
    private Date lastLoginAt;

    /**
     * 最后登录IP
     */
    private String lastLoginIp;

    /**
     * 登录次数
     */
    private Integer loginCount;

    /**
     * 入职日期
     */
    private Date hireDate;

    /**
     * 软删除时间
     */
    private Date deletedAt;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 更新时间
     */
    private Date updatedAt;
} 