package com.example.demo02.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 学生使用账号密码登录DTO
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class LoginDto {
    
    /**
     * 学号
     */
    @NotBlank(message = "学号不能为空")
        private String studentId;
    
    /**
     * 密码
     */
    @NotBlank(message = "密码不能为空")
        private String password;
    
    /**
     * 记住我
     */
        private boolean remember;
}
