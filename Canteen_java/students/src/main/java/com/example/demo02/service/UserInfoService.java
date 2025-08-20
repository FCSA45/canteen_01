package com.example.demo02.service;

import com.example.demo02.dto.UpdateUserInfoDto;
import com.example.demo02.Vo.UserInfoVo;
import org.springframework.web.multipart.MultipartFile;

/**
 * 用户信息服务接口
 */
public interface UserInfoService {
    
    /**
     * 根据用户ID获取用户信息
     * @param userId 用户ID
     * @return 用户信息VO
     */
    UserInfoVo getUserInfo(Long userId);
    
    /**
     * 更新用户信息
     * @param userId 用户ID
     * @param updateDto 更新数据
     */
    void updateUserInfo(Long userId, UpdateUserInfoDto updateDto);
    
    /**
     * 上传头像
     * @param userId 用户ID
     * @param file 头像文件
     * @return 头像URL
     */
    String uploadAvatar(Long userId, MultipartFile file);
} 