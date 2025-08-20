package com.example.demo02.service.impl;

import com.example.demo02.dto.UpdateUserInfoDto;
import com.example.demo02.mapper.UserMapper;
import com.example.demo02.pojo.User;
import com.example.demo02.service.UserInfoService;
import com.example.demo02.Vo.UserInfoVo;
import com.minio.service.FileStorageService;
import com.minio.vo.FileUploadResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;

/**
 * 用户信息服务实现类
 */
@Service
public class UserInfoServiceImpl implements UserInfoService {
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private FileStorageService fileStorageService;
    
    @Override
    public UserInfoVo getUserInfo(Long userId) {
        // 根据用户ID查询用户信息
        User user = userMapper.findById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        
        // 转换为VO对象
        UserInfoVo userInfoVo = new UserInfoVo();
        userInfoVo.setId(user.getId());
        userInfoVo.setStudentId(user.getStudentId());
        userInfoVo.setName(user.getName());
        userInfoVo.setPhone(user.getPhone());
        userInfoVo.setEmail(user.getEmail());
        userInfoVo.setBio(user.getBio());
        userInfoVo.setAvatar(user.getAvatar());
        userInfoVo.setBalance(user.getBalance());
        userInfoVo.setPoints(user.getPoints() != null ? user.getPoints() : 0);
        
        // 格式化注册日期 - 确保总是有值
        if (user.getCreatedAt() != null) {
            userInfoVo.setRegistrationDate(user.getCreatedAtLocal());
        } else {
            // 如果没有创建时间，设置为当前时间作为默认值
            userInfoVo.setRegistrationDate(LocalDateTime.now());
        }
        
        return userInfoVo;
    }
    
    @Override
    public void updateUserInfo(Long userId, UpdateUserInfoDto updateDto) {
        // 验证用户是否存在
        User existingUser = userMapper.findById(userId);
        if (existingUser == null) {
            throw new RuntimeException("用户不存在");
        }
        
        // 检查手机号是否被其他用户使用（仅当提供了手机号时）
        if (updateDto.getPhone() != null && !updateDto.getPhone().trim().isEmpty()) {
            if (!updateDto.getPhone().equals(existingUser.getPhone())) {
                User phoneUser = userMapper.findByPhone(updateDto.getPhone());
                if (phoneUser != null && !phoneUser.getId().equals(userId)) {
                    throw new RuntimeException("该手机号已被其他用户使用");
                }
            }
        }
        
        // 检查邮箱是否被其他用户使用（仅当提供了邮箱时）
        if (updateDto.getEmail() != null && !updateDto.getEmail().trim().isEmpty()) {
            if (!updateDto.getEmail().equals(existingUser.getEmail())) {
                User emailUser = userMapper.findByEmail(updateDto.getEmail());
                if (emailUser != null && !emailUser.getId().equals(userId)) {
                    throw new RuntimeException("该邮箱已被其他用户使用");
                }
            }
        }
        
        // 更新用户信息（只更新非空字段）
        User user = new User();
        user.setId(userId);
        
        // 只设置提供的非空字段
        if (updateDto.getName() != null && !updateDto.getName().trim().isEmpty()) {
            user.setName(updateDto.getName().trim());
        }
        if (updateDto.getPhone() != null && !updateDto.getPhone().trim().isEmpty()) {
            user.setPhone(updateDto.getPhone().trim());
        }
        if (updateDto.getEmail() != null && !updateDto.getEmail().trim().isEmpty()) {
            user.setEmail(updateDto.getEmail().trim());
        }
        if (updateDto.getBio() != null) {
            user.setBio(updateDto.getBio().trim());
        }
        if (updateDto.getAvatar() != null && !updateDto.getAvatar().trim().isEmpty()) {
            user.setAvatar(updateDto.getAvatar().trim());
        }
        
        user.setUpdatedAtLocal(LocalDateTime.now());
        
        // 执行更新
        int result = userMapper.updateUserInfo(user);
        if (result == 0) {
            throw new RuntimeException("更新用户信息失败");
        }
    }
    
    @Override
    public String uploadAvatar(Long userId, MultipartFile file) {
        try {
            // 验证用户是否存在
            User user = userMapper.findById(userId);
            if (user == null) {
                throw new RuntimeException("用户不存在");
            }
            
            // 获取旧头像URL，准备删除
            String oldAvatarUrl = user.getAvatar();
            
            // 生成有意义的文件名：用户ID_时间戳.扩展名
            String originalFilename = file.getOriginalFilename();
            String extension = "";
            if (originalFilename != null && originalFilename.contains(".")) {
                extension = originalFilename.substring(originalFilename.lastIndexOf("."));
            }
            String fileName = userId + "_" + System.currentTimeMillis() + extension;
            
            // 使用Minio上传头像到student/avatars文件夹，指定文件名
            FileUploadResult uploadResult = fileStorageService.uploadFile(file, "student/avatars", fileName);
            String newAvatarUrl = uploadResult.getFileUrl();
            
            // 更新用户头像URL
            User updateUser = new User();
            updateUser.setId(userId);
            updateUser.setAvatar(newAvatarUrl);
            updateUser.setUpdatedAtLocal(LocalDateTime.now());
            userMapper.updateUserInfo(updateUser);
            
            // 删除旧头像文件（如果存在且不为空）
            if (oldAvatarUrl != null && !oldAvatarUrl.isEmpty()) {
                try {
                    // 从URL中提取文件路径，格式：http://host:port/bucket/path
                    // 例如：http://192.168.192.101:9000/guet/student/avatars/xxx.jpg
                    // 提取：student/avatars/xxx.jpg
                    String[] urlParts = oldAvatarUrl.split("/guet/");
                    if (urlParts.length > 1) {
                        String objectName = urlParts[1]; // student/avatars/xxx.jpg
                        fileStorageService.deleteFile(objectName);
                        System.out.println("已删除旧头像文件: " + objectName);
                    }
                } catch (Exception e) {
                    // 删除旧文件失败不影响上传操作
                    System.err.println("删除旧头像文件失败: " + e.getMessage());
                }
            }
            
            return newAvatarUrl;
            
        } catch (Exception e) {
            throw new RuntimeException("头像上传失败: " + e.getMessage());
        }
    }
} 