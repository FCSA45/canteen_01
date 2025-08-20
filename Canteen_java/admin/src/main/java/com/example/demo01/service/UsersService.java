package com.example.demo01.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.entity.user.CampusUsers;

/**
* @author 35112
* @description 针对表【campus_users(学生/教师用户表)】的数据库操作Service
* @createDate 2025-05-30 00:26:52
*/
public interface UsersService extends IService<CampusUsers> {
    
    /**
     * 根据用户名查询用户
     * @param username 用户名
     * @return 用户对象
     */
    CampusUsers findByUsername(String username);
    
    /**
     * 根据手机号查询用户
     * @param phone 手机号
     * @return 用户对象
     */
    CampusUsers findByPhone(String phone);
    
    /**
     * 注册用户
     * @param user 用户信息
     * @return 注册结果
     */
    boolean register(CampusUsers user);
    
    /**
     * 更新最后登录信息
     * @param userId 用户ID
     * @param ip 登录IP
     */
    void updateLoginInfo(Long userId, String ip);
}
