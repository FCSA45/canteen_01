package com.example.demo01.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.entity.user.WindowStaffUsers;
import org.apache.ibatis.annotations.Mapper;

/**
* @author 35112
* @description 针对表【window_staff_users(窗口员工用户表)】的数据库操作Mapper
* @createDate 2025-05-30 00:26:50
* @Entity com.entity.user.WindowStaffUsers
*/
@Mapper
public interface WindowStaffUsersMapper extends BaseMapper<WindowStaffUsers> {

} 