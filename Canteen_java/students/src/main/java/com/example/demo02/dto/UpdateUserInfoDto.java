package com.example.demo02.dto;


import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 更新用户信息DTO
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class UpdateUserInfoDto {
    
    @Size(min = 2, max = 20, message = "姓名长度应在2-20个字符之间")
    private String name;
    
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "请输入正确的手机号码")
    private String phone;
    
    @Email(message = "请输入正确的邮箱地址")
    private String email;
    
    @Size(max = 200, message = "个人简介不能超过200个字符")
    private String bio;
    
    /**
     * 用户头像URL - 完整的Minio存储访问地址
     * 示例: http://192.168.192.101:9000/guet/student/avatars/uuid.jpg
     */
    private String avatar;


} 