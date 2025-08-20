package com.example.demo02.Vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 用户信息视图对象
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserInfoVo {
    
    private Long id;
    private String studentId;
    private String name;
    private String phone;
    private String email;
    private String bio;
    private String avatar;
    private BigDecimal balance;
    private Integer points;
    private LocalDateTime registrationDate;

    @Override
    public String toString() {
        return "UserInfoVo{" +
                "id=" + id +
                ", studentId='" + studentId + '\'' +
                ", name='" + name + '\'' +
                ", phone='" + phone + '\'' +
                ", email='" + email + '\'' +
                ", bio='" + bio + '\'' +
                ", avatar='" + avatar + '\'' +
                ", balance=" + balance +
                ", points=" + points +
                ", registrationDate=" + registrationDate +
                '}';
    }
} 