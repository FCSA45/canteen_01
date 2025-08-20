package com.example.demo01.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.entity.user.CampusUsers;
import com.example.demo01.mapper.UsersMapper;
import com.example.demo01.service.UsersService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;

/**
* @author 35112
* @description 针对表【campus_users(学生/教师用户表)】的数据库操作Service实现
* @createDate 2025-05-30 00:26:52
*/
@Service
public class UsersServiceImpl extends ServiceImpl<UsersMapper, CampusUsers>
    implements UsersService {

    /**
     * 根据用户名查询用户
     *
     * @param username 用户名
     * @return 用户对象
     */
    @Override
    public CampusUsers findByUsername(String username) {
        LambdaQueryWrapper<CampusUsers> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(CampusUsers::getUsername, username);
        return getOne(queryWrapper);
    }

    /**
     * 根据手机号查询用户
     *
     * @param phone 手机号
     * @return 用户对象
     */
    @Override
    public CampusUsers findByPhone(String phone) {
        LambdaQueryWrapper<CampusUsers> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(CampusUsers::getPhone, phone);
        return getOne(queryWrapper);
    }

    /**
     * 注册用户
     *
     * @param user 用户信息
     * @return 注册结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean register(CampusUsers user) {
        // 设置默认值
        if (user.getStatus() == null) {
            user.setStatus(1); // 1表示正常状态
        }
        // 移除nickname默认设置为username的逻辑，让用户在个人中心自己设置交流昵称
        user.setCreatedAt(new Date());
        user.setUpdatedAt(new Date());
        return save(user);
    }

    /**
     * 更新最后登录信息
     *
     * @param userId 用户ID
     * @param ip     登录IP
     */
    @Override
    public void updateLoginInfo(Long userId, String ip) {
        CampusUsers user = getById(userId);
        if (user != null) {
            user.setLastLoginAt(new Date());
            user.setLastLoginIp(ip);
            user.setLoginCount(user.getLoginCount() == null ? 1 : user.getLoginCount() + 1);
            updateById(user);
        }
    }
}




